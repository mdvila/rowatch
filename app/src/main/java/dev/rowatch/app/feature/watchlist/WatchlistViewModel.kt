package dev.rowatch.app.feature.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.rowatch.app.core.db.WatchedItemDao
import dev.rowatch.app.core.db.WatchedItemEntity
import dev.rowatch.app.core.prefs.SettingsRepository
import dev.rowatch.app.feature.alerts.work.AlertScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WatchlistViewModel @Inject constructor(
    private val dao: WatchedItemDao,
    private val settings: SettingsRepository,
    private val scheduler: AlertScheduler,
) : ViewModel() {

    val items: StateFlow<List<WatchedItemEntity>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val pollIntervalMinutes: StateFlow<Int> = settings.pollIntervalMinutes
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            SettingsRepository.DEFAULT_POLL_MINUTES,
        )

    fun remove(assetId: Long) {
        viewModelScope.launch {
            dao.delete(assetId)
            if (dao.getAll().isEmpty()) scheduler.cancel()
        }
    }

    fun setPollInterval(minutes: Int) {
        viewModelScope.launch {
            settings.setPollIntervalMinutes(minutes)
            // Interval changed on purpose — replace the existing schedule.
            if (items.value.isNotEmpty()) scheduler.schedule(minutes, replace = true)
        }
    }
}
