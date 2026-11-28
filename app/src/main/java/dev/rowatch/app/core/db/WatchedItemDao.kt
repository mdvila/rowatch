package dev.rowatch.app.core.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchedItemDao {

    @Query("SELECT * FROM watched_items ORDER BY addedAtMillis DESC")
    fun observeAll(): Flow<List<WatchedItemEntity>>

    @Query("SELECT * FROM watched_items")
    suspend fun getAll(): List<WatchedItemEntity>

    @Query("SELECT * FROM watched_items WHERE assetId = :assetId")
    fun observeById(assetId: Long): Flow<WatchedItemEntity?>

    @Upsert
    suspend fun upsert(item: WatchedItemEntity)

    @Upsert
    suspend fun upsertAll(items: List<WatchedItemEntity>)

    @Query("DELETE FROM watched_items WHERE assetId = :assetId")
    suspend fun delete(assetId: Long)

    // Update only the last-seen state — never the user's alert config — so a poll that
    // overlaps a config edit can't clobber the just-saved threshold/toggles.
    @Query(
        """
        UPDATE watched_items SET
            lastPrice = :lastPrice,
            lastLowestResalePrice = :lastLowestResalePrice,
            lastUnitsAvailable = :lastUnitsAvailable,
            lastIsOffSale = :lastIsOffSale,
            lastCheckedAtMillis = :lastCheckedAtMillis
        WHERE assetId = :assetId
        """,
    )
    suspend fun updateLastSeen(
        assetId: Long,
        lastPrice: Long?,
        lastLowestResalePrice: Long?,
        lastUnitsAvailable: Long?,
        lastIsOffSale: Boolean?,
        lastCheckedAtMillis: Long,
    )
}
