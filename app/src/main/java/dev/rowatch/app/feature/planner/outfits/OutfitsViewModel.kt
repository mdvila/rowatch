package dev.rowatch.app.feature.planner.outfits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.rowatch.app.core.db.OutfitDao
import dev.rowatch.app.core.db.OutfitWithItems
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OutfitsViewModel @Inject constructor(
    private val dao: OutfitDao,
) : ViewModel() {

    val outfits: StateFlow<List<OutfitWithItems>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun deleteOutfit(outfitId: Long) {
        viewModelScope.launch { dao.deleteOutfit(outfitId) }
    }
}
