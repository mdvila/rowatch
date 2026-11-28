package dev.rowatch.app.feature.planner.avatar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.rowatch.app.core.db.OutfitDao
import dev.rowatch.app.core.db.OutfitEntity
import dev.rowatch.app.core.db.OutfitItemEntity
import dev.rowatch.app.feature.planner.data.AvatarLook
import dev.rowatch.app.feature.planner.data.AvatarRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AvatarUiState {
    data object Loading : AvatarUiState
    data object NotFound : AvatarUiState
    data object Error : AvatarUiState
    data class Loaded(val look: AvatarLook, val savedAsOutfit: Boolean = false) : AvatarUiState
}

@HiltViewModel
class AvatarViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AvatarRepository,
    private val outfitDao: OutfitDao,
) : ViewModel() {

    val username: String = checkNotNull(savedStateHandle["username"])

    private val _state = MutableStateFlow<AvatarUiState>(AvatarUiState.Loading)
    val state: StateFlow<AvatarUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = AvatarUiState.Loading
            try {
                val user = repository.lookupUser(username)
                if (user == null) {
                    _state.value = AvatarUiState.NotFound
                    return@launch
                }
                _state.value = AvatarUiState.Loaded(repository.currentLook(user))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = AvatarUiState.Error
            }
        }
    }

    fun saveAsOutfit(name: String) {
        val loaded = _state.value as? AvatarUiState.Loaded ?: return
        viewModelScope.launch {
            val outfitId = outfitDao.insertOutfit(
                OutfitEntity(name = name, createdAtMillis = System.currentTimeMillis()),
            )
            outfitDao.upsertItems(
                loaded.look.items.map {
                    OutfitItemEntity(
                        outfitId = outfitId,
                        assetId = it.assetId,
                        name = it.name,
                        thumbnailUrl = it.thumbnailUrl,
                        price = it.price,
                    )
                },
            )
            _state.value = loaded.copy(savedAsOutfit = true)
        }
    }
}
