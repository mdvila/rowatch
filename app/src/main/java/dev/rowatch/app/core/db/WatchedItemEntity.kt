package dev.rowatch.app.core.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watched_items")
data class WatchedItemEntity(
    @PrimaryKey val assetId: Long,
    val itemType: String,
    val name: String,
    val thumbnailUrl: String?,
    val watchRestock: Boolean,
    val watchPriceDrop: Boolean,
    // Notify when price <= threshold; null means notify on any drop.
    val priceThreshold: Long?,
    val addedAtMillis: Long,
    // Last-seen state, diffed against fresh API data by the M1 alert worker.
    val lastPrice: Long?,
    val lastLowestResalePrice: Long?,
    val lastUnitsAvailable: Long?,
    val lastIsOffSale: Boolean?,
    val lastCheckedAtMillis: Long?,
)
