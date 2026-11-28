package dev.rowatch.app.feature.alerts.work

import dev.rowatch.app.core.db.WatchedItemEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiffEngineTest {

    private fun watched(
        watchRestock: Boolean = true,
        watchPriceDrop: Boolean = true,
        priceThreshold: Long? = null,
        lastPrice: Long? = null,
        lastLowestResalePrice: Long? = null,
        lastUnitsAvailable: Long? = null,
        lastIsOffSale: Boolean? = null,
    ) = WatchedItemEntity(
        assetId = 1L,
        itemType = "Asset",
        name = "Test Item",
        thumbnailUrl = null,
        watchRestock = watchRestock,
        watchPriceDrop = watchPriceDrop,
        priceThreshold = priceThreshold,
        addedAtMillis = 0L,
        lastPrice = lastPrice,
        lastLowestResalePrice = lastLowestResalePrice,
        lastUnitsAvailable = lastUnitsAvailable,
        lastIsOffSale = lastIsOffSale,
        lastCheckedAtMillis = null,
    )

    private fun snapshot(
        price: Long? = null,
        lowestResalePrice: Long? = null,
        unitsAvailable: Long? = null,
        isOffSale: Boolean? = null,
    ) = ItemSnapshot(price, lowestResalePrice, unitsAvailable, isOffSale)

    // --- restock ---

    @Test
    fun `off-sale to on-sale fires restock`() {
        val events = DiffEngine.diff(
            watched(lastIsOffSale = true),
            snapshot(isOffSale = false),
        )
        assertEquals(1, events.size)
        assertTrue(events[0] is AlertEvent.Restock)
    }

    @Test
    fun `zero units to positive units fires restock`() {
        val events = DiffEngine.diff(
            watched(lastUnitsAvailable = 0L),
            snapshot(unitsAvailable = 5L),
        )
        assertEquals(1, events.size)
        assertTrue(events[0] is AlertEvent.Restock)
    }

    @Test
    fun `restock not fired when restock watching disabled`() {
        val events = DiffEngine.diff(
            watched(watchRestock = false, lastIsOffSale = true),
            snapshot(isOffSale = false),
        )
        assertTrue(events.isEmpty())
    }

    @Test
    fun `still off-sale fires nothing`() {
        val events = DiffEngine.diff(
            watched(lastIsOffSale = true),
            snapshot(isOffSale = true),
        )
        assertTrue(events.isEmpty())
    }

    @Test
    fun `no baseline off-sale state fires nothing even when on sale`() {
        val events = DiffEngine.diff(
            watched(lastIsOffSale = null),
            snapshot(isOffSale = false),
        )
        assertTrue(events.isEmpty())
    }

    // Conservative by design: a null units baseline (common for limiteds in batch details)
    // must not fire a restock just because a number later appears — that would false-alert.
    @Test
    fun `null baseline units does not fire restock when units appear`() {
        val events = DiffEngine.diff(
            watched(lastUnitsAvailable = null),
            snapshot(unitsAvailable = 5L),
        )
        assertTrue(events.isEmpty())
    }

    // --- price drop ---

    @Test
    fun `lower price fires price drop with old and new`() {
        val events = DiffEngine.diff(
            watched(lastPrice = 100L),
            snapshot(price = 80L),
        )
        assertEquals(1, events.size)
        val drop = events[0] as AlertEvent.PriceDrop
        assertEquals(100L, drop.oldPrice)
        assertEquals(80L, drop.newPrice)
    }

    @Test
    fun `higher price fires nothing`() {
        assertTrue(DiffEngine.diff(watched(lastPrice = 100L), snapshot(price = 120L)).isEmpty())
    }

    @Test
    fun `equal price fires nothing`() {
        assertTrue(DiffEngine.diff(watched(lastPrice = 100L), snapshot(price = 100L)).isEmpty())
    }

    @Test
    fun `first check with no baseline price fires nothing`() {
        assertTrue(DiffEngine.diff(watched(lastPrice = null), snapshot(price = 50L)).isEmpty())
    }

    @Test
    fun `drop above threshold fires nothing`() {
        val events = DiffEngine.diff(
            watched(lastPrice = 100L, priceThreshold = 50L),
            snapshot(price = 80L),
        )
        assertTrue(events.isEmpty())
    }

    @Test
    fun `drop to exactly threshold fires`() {
        val events = DiffEngine.diff(
            watched(lastPrice = 100L, priceThreshold = 80L),
            snapshot(price = 80L),
        )
        assertEquals(1, events.size)
        assertTrue(events[0] is AlertEvent.PriceDrop)
    }

    @Test
    fun `price drop not fired when price watching disabled`() {
        val events = DiffEngine.diff(
            watched(watchPriceDrop = false, lastPrice = 100L),
            snapshot(price = 10L),
        )
        assertTrue(events.isEmpty())
    }

    // --- resale low ---

    @Test
    fun `lower resale price fires resale low`() {
        val events = DiffEngine.diff(
            watched(lastLowestResalePrice = 1000L),
            snapshot(lowestResalePrice = 900L),
        )
        assertEquals(1, events.size)
        val low = events[0] as AlertEvent.ResaleLow
        assertEquals(1000L, low.oldPrice)
        assertEquals(900L, low.newPrice)
    }

    @Test
    fun `resale low respects threshold`() {
        val events = DiffEngine.diff(
            watched(lastLowestResalePrice = 1000L, priceThreshold = 500L),
            snapshot(lowestResalePrice = 900L),
        )
        assertTrue(events.isEmpty())
    }

    // --- combinations ---

    @Test
    fun `restock and price drop can fire together`() {
        val events = DiffEngine.diff(
            watched(lastIsOffSale = true, lastPrice = 100L),
            snapshot(isOffSale = false, price = 50L),
        )
        assertEquals(2, events.size)
        assertTrue(events.any { it is AlertEvent.Restock })
        assertTrue(events.any { it is AlertEvent.PriceDrop })
    }

    // --- updatedEntity ---

    @Test
    fun `updatedEntity copies fresh state and check time`() {
        val updated = DiffEngine.updatedEntity(
            watched(lastPrice = 100L, lastIsOffSale = true),
            snapshot(price = 80L, lowestResalePrice = 70L, unitsAvailable = 3L, isOffSale = false),
            nowMillis = 42L,
        )
        assertEquals(80L, updated.lastPrice)
        assertEquals(70L, updated.lastLowestResalePrice)
        assertEquals(3L, updated.lastUnitsAvailable)
        assertEquals(false, updated.lastIsOffSale)
        assertEquals(42L, updated.lastCheckedAtMillis)
    }

    @Test
    fun `updatedEntity keeps config and identity`() {
        val original = watched(priceThreshold = 500L)
        val updated = DiffEngine.updatedEntity(original, snapshot(price = 80L), 42L)
        assertEquals(original.assetId, updated.assetId)
        assertEquals(original.priceThreshold, updated.priceThreshold)
        assertEquals(original.watchRestock, updated.watchRestock)
        assertEquals(original.addedAtMillis, updated.addedAtMillis)
    }
}
