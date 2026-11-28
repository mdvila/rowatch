package dev.rowatch.app.feature.alerts.work

import dev.rowatch.app.core.db.WatchedItemEntity

// Fresh API state for one watched item, reduced to the fields the diff cares about.
data class ItemSnapshot(
    val price: Long?,
    val lowestResalePrice: Long?,
    val unitsAvailable: Long?,
    val isOffSale: Boolean?,
)

sealed interface AlertEvent {
    val item: WatchedItemEntity

    data class Restock(override val item: WatchedItemEntity) : AlertEvent
    data class PriceDrop(
        override val item: WatchedItemEntity,
        val oldPrice: Long,
        val newPrice: Long,
    ) : AlertEvent

    data class ResaleLow(
        override val item: WatchedItemEntity,
        val oldPrice: Long,
        val newPrice: Long,
    ) : AlertEvent
}

/**
 * Pure comparison of last-seen state vs fresh API state. No I/O, no clock —
 * fully unit-testable. A null last-seen value means "no baseline yet": the
 * first check only records state and never alerts.
 */
object DiffEngine {

    fun diff(watched: WatchedItemEntity, fresh: ItemSnapshot): List<AlertEvent> {
        val events = mutableListOf<AlertEvent>()

        if (watched.watchRestock && isRestock(watched, fresh)) {
            events += AlertEvent.Restock(watched)
        }

        if (watched.watchPriceDrop) {
            val oldPrice = watched.lastPrice
            val newPrice = fresh.price
            if (oldPrice != null && newPrice != null && newPrice < oldPrice &&
                meetsThreshold(watched.priceThreshold, newPrice)
            ) {
                events += AlertEvent.PriceDrop(watched, oldPrice, newPrice)
            }

            val oldResale = watched.lastLowestResalePrice
            val newResale = fresh.lowestResalePrice
            if (oldResale != null && newResale != null && newResale < oldResale &&
                meetsThreshold(watched.priceThreshold, newResale)
            ) {
                events += AlertEvent.ResaleLow(watched, oldResale, newResale)
            }
        }

        return events
    }

    fun updatedEntity(
        watched: WatchedItemEntity,
        fresh: ItemSnapshot,
        nowMillis: Long,
    ): WatchedItemEntity = watched.copy(
        lastPrice = fresh.price,
        lastLowestResalePrice = fresh.lowestResalePrice,
        lastUnitsAvailable = fresh.unitsAvailable,
        lastIsOffSale = fresh.isOffSale,
        lastCheckedAtMillis = nowMillis,
    )

    private fun isRestock(watched: WatchedItemEntity, fresh: ItemSnapshot): Boolean {
        val wasOffSale = watched.lastIsOffSale == true && fresh.isOffSale == false
        val wasSoldOut = watched.lastUnitsAvailable == 0L && (fresh.unitsAvailable ?: 0L) > 0L
        return wasOffSale || wasSoldOut
    }

    private fun meetsThreshold(threshold: Long?, price: Long): Boolean =
        threshold == null || price <= threshold
}
