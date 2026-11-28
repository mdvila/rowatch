package dev.rowatch.app.core.db

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [WatchedItemEntity::class, OutfitEntity::class, OutfitItemEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class RoWatchDatabase : RoomDatabase() {
    abstract fun watchedItemDao(): WatchedItemDao
    abstract fun outfitDao(): OutfitDao
}
