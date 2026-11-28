package dev.rowatch.app.feature.planner.outfits

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.rowatch.app.core.api.ItemKey
import dev.rowatch.app.core.db.OutfitDao
import dev.rowatch.app.core.db.OutfitWithItems
import dev.rowatch.app.feature.alerts.data.CatalogRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OutfitDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val dao: OutfitDao,
    private val catalog: CatalogRepository,
) : ViewModel() {

    val outfitId: Long = checkNotNull(savedStateHandle.get<String>("outfitId")).toLong()

    val outfit: StateFlow<OutfitWithItems?> = dao.observeById(outfitId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        refreshPrices()
    }

    // Refresh stored prices from the live catalog so totals stay honest.
    private fun refreshPrices() {
        viewModelScope.launch {
            val current = dao.observeById(outfitId).first() ?: return@launch
            if (current.items.isEmpty()) return@launch
            try {
                val details = catalog
                    .batchItemDetails(current.items.map { ItemKey("Asset", it.assetId) })
                    .associateBy { it.id }
                val updated = current.items.mapNotNull { item ->
                    val fresh = details[item.assetId] ?: return@mapNotNull null
                    item.copy(price = fresh.price ?: fresh.lowestResalePrice)
                }
                if (updated.isNotEmpty()) dao.upsertItems(updated)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Offline — stored prices stay as-is.
            }
        }
    }

    fun removeItem(assetId: Long) {
        viewModelScope.launch { dao.deleteItem(outfitId, assetId) }
    }
}
