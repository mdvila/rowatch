package dev.rowatch.app.feature.alerts.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.rowatch.app.core.api.CatalogItem
import dev.rowatch.app.core.api.ResaleData
import dev.rowatch.app.core.db.OutfitDao
import dev.rowatch.app.core.db.OutfitEntity
import dev.rowatch.app.core.db.OutfitItemEntity
import dev.rowatch.app.core.db.WatchedItemDao
import dev.rowatch.app.core.db.WatchedItemEntity
import dev.rowatch.app.core.prefs.SettingsRepository
import dev.rowatch.app.feature.alerts.data.CatalogRepository
import dev.rowatch.app.feature.alerts.work.AlertScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data object Error : DetailUiState
    data class Loaded(
        val item: CatalogItem,
        val thumbnailUrl: String?,
        // Official first-party RAP data; null for non-limiteds or when the call fails.
        val resale: ResaleData?,
    ) : DetailUiState
}

@HiltViewModel
class ItemDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: CatalogRepository,
    private val dao: WatchedItemDao,
    private val outfitDao: OutfitDao,
    private val scheduler: AlertScheduler,
    private val settings: SettingsRepository,
) : ViewModel() {

    val itemType: String = checkNotNull(savedStateHandle["itemType"])
    val itemId: Long = checkNotNull(savedStateHandle.get<String>("id")).toLong()

    private val _state = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    val watched: StateFlow<WatchedItemEntity?> = dao.observeById(itemId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun saveWatch(watchRestock: Boolean, watchPriceDrop: Boolean, priceThreshold: Long?) {
        val loaded = _state.value as? DetailUiState.Loaded ?: return
        val existing = watched.value
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            dao.upsert(
                WatchedItemEntity(
                    assetId = itemId,
                    itemType = itemType,
                    name = loaded.item.name,
                    thumbnailUrl = loaded.thumbnailUrl,
                    watchRestock = watchRestock,
                    watchPriceDrop = watchPriceDrop,
                    priceThreshold = priceThreshold,
                    addedAtMillis = existing?.addedAtMillis ?: now,
                    // Current state becomes the baseline the alert worker diffs against.
                    lastPrice = loaded.item.price,
                    lastLowestResalePrice = loaded.item.lowestResalePrice,
                    lastUnitsAvailable = loaded.item.unitsAvailableForConsumption,
                    lastIsOffSale = loaded.item.isOffSale,
                    lastCheckedAtMillis = now,
                ),
            )
            scheduler.schedule(settings.pollIntervalMinutes.first())
        }
    }

    fun removeWatch() {
        viewModelScope.launch {
            dao.delete(itemId)
            if (dao.getAll().isEmpty()) scheduler.cancel()
        }
    }

    val outfits: StateFlow<List<OutfitEntity>> = outfitDao.observeAll()
        .map { list -> list.map { it.outfit } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addToOutfit(outfitId: Long) {
        val loaded = _state.value as? DetailUiState.Loaded ?: return
        viewModelScope.launch {
            outfitDao.upsertItems(listOf(loaded.toOutfitItem(outfitId)))
        }
    }

    fun addToNewOutfit(name: String) {
        val loaded = _state.value as? DetailUiState.Loaded ?: return
        viewModelScope.launch {
            val outfitId = outfitDao.insertOutfit(
                OutfitEntity(name = name, createdAtMillis = System.currentTimeMillis()),
            )
            outfitDao.upsertItems(listOf(loaded.toOutfitItem(outfitId)))
        }
    }

    private fun DetailUiState.Loaded.toOutfitItem(outfitId: Long) = OutfitItemEntity(
        outfitId = outfitId,
        assetId = itemId,
        name = item.name,
        thumbnailUrl = thumbnailUrl,
        price = item.price ?: item.lowestResalePrice,
    )

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = DetailUiState.Loading
            try {
                val item = repository.itemDetails(itemType, itemId)
                if (item == null) {
                    _state.value = DetailUiState.Error
                    return@launch
                }
                val thumb = if (itemType == "Asset") {
                    repository.assetThumbnails(listOf(itemId))[itemId]
                } else {
                    null
                }
                val resale = if (item.isLimited && itemType == "Asset") {
                    try {
                        repository.resaleData(itemId)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        null
                    }
                } else {
                    null
                }
                _state.value = DetailUiState.Loaded(item, thumb, resale)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = DetailUiState.Error
            }
        }
    }
}
