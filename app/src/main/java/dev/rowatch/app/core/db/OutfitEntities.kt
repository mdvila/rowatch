package dev.rowatch.app.core.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "outfits")
data class OutfitEntity(
    @PrimaryKey(autoGenerate = true) val outfitId: Long = 0,
    val name: String,
    val createdAtMillis: Long,
)

@Entity(
    tableName = "outfit_items",
    primaryKeys = ["outfitId", "assetId"],
    foreignKeys = [
        ForeignKey(
            entity = OutfitEntity::class,
            parentColumns = ["outfitId"],
            childColumns = ["outfitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class OutfitItemEntity(
    val outfitId: Long,
    val assetId: Long,
    val name: String,
    val thumbnailUrl: String?,
    // Last price seen when the outfit was saved or refreshed; null = no known price.
    val price: Long?,
)

data class OutfitWithItems(
    @Embedded val outfit: OutfitEntity,
    @Relation(parentColumn = "outfitId", entityColumn = "outfitId")
    val items: List<OutfitItemEntity>,
) {
    val totalCost: Long get() = items.sumOf { it.price ?: 0L }
    val unpricedCount: Int get() = items.count { it.price == null }
}
