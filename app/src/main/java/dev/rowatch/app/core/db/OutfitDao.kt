package dev.rowatch.app.core.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface OutfitDao {

    @Transaction
    @Query("SELECT * FROM outfits ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<OutfitWithItems>>

    @Transaction
    @Query("SELECT * FROM outfits WHERE outfitId = :outfitId")
    fun observeById(outfitId: Long): Flow<OutfitWithItems?>

    @Query("SELECT * FROM outfits ORDER BY createdAtMillis DESC")
    suspend fun getAllOutfits(): List<OutfitEntity>

    @Insert
    suspend fun insertOutfit(outfit: OutfitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItems(items: List<OutfitItemEntity>)

    @Query("DELETE FROM outfits WHERE outfitId = :outfitId")
    suspend fun deleteOutfit(outfitId: Long)

    @Query("DELETE FROM outfit_items WHERE outfitId = :outfitId AND assetId = :assetId")
    suspend fun deleteItem(outfitId: Long, assetId: Long)
}
