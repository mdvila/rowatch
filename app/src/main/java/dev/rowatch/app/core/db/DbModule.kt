package dev.rowatch.app.core.db

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DbModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RoWatchDatabase =
        Room.databaseBuilder(context, RoWatchDatabase::class.java, "rowatch.db").build()

    @Provides
    fun provideWatchedItemDao(db: RoWatchDatabase): WatchedItemDao = db.watchedItemDao()

    @Provides
    fun provideOutfitDao(db: RoWatchDatabase): OutfitDao = db.outfitDao()
}
