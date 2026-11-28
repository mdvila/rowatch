package dev.rowatch.app.core.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val pollIntervalKey = intPreferencesKey("poll_interval_minutes")

    // 15 is the WorkManager floor; the UI only offers 15/30/60.
    val pollIntervalMinutes: Flow<Int> = context.dataStore.data
        .map { it[pollIntervalKey] ?: DEFAULT_POLL_MINUTES }

    suspend fun setPollIntervalMinutes(minutes: Int) {
        context.dataStore.edit { it[pollIntervalKey] = minutes }
    }

    companion object {
        const val DEFAULT_POLL_MINUTES = 30
        val POLL_CHOICES = listOf(15, 30, 60)
    }
}
