package dev.rowatch.app.feature.alerts.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.rowatch.app.feature.alerts.data.CatalogListItem
import dev.rowatch.app.feature.alerts.data.CatalogRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val items: List<CatalogListItem> = emptyList(),
    val nextCursor: String? = null,
    val loading: Boolean = false,
    val loadingMore: Boolean = false,
    val error: Boolean = false,
    // False until the first search runs, so the empty state can invite instead of apologize.
    val searched: Boolean = false,
)

@HiltViewModel
class CatalogSearchViewModel @Inject constructor(
    private val repository: CatalogRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
    }

    fun search() {
        val keyword = _state.value.query.trim()
        if (keyword.isEmpty()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _state.update {
                it.copy(loading = true, error = false, items = emptyList(), nextCursor = null)
            }
            try {
                val page = repository.searchPage(keyword, cursor = null)
                _state.update {
                    it.copy(
                        loading = false,
                        searched = true,
                        items = page.items,
                        nextCursor = page.nextCursor,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, searched = true, error = true) }
            }
        }
    }

    fun loadMore() {
        val current = _state.value
        val cursor = current.nextCursor ?: return
        if (current.loading || current.loadingMore) return
        val keyword = current.query.trim()
        viewModelScope.launch {
            _state.update { it.copy(loadingMore = true) }
            try {
                val page = repository.searchPage(keyword, cursor = cursor)
                _state.update {
                    it.copy(
                        loadingMore = false,
                        items = it.items + page.items,
                        nextCursor = page.nextCursor,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Keep what we have; stop paging quietly. A retry re-triggers via scroll.
                _state.update { it.copy(loadingMore = false) }
            }
        }
    }
}