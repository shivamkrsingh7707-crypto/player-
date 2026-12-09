package com.velox.player.ui.library

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.velox.player.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LibraryUiState(
    val isLoading: Boolean = true,
    val videos: List<VideoItem> = emptyList(),
    val folders: List<VideoFolder> = emptyList(),
    val searchQuery: String = "",
    val activeFilter: LibraryFilter = LibraryFilter.ALL,
    val sortOption: SortOption = SortOption.DATE_DESC,
    val selectedFolderId: String? = null,
    val favoriteUris: Set<String> = emptySet()
)

class LibraryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MediaRepository(application)
    private val prefs = PlaybackPreferences(application)

    private val _rawVideos = MutableStateFlow<List<VideoItem>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    private val _searchQuery = MutableStateFlow("")
    private val _activeFilter = MutableStateFlow(LibraryFilter.ALL)
    private val _sortOption = MutableStateFlow(SortOption.DATE_DESC)
    private val _selectedFolderId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LibraryUiState> = combine(
        _rawVideos,
        _isLoading,
        _searchQuery,
        _activeFilter,
        _sortOption,
        _selectedFolderId,
        prefs.favoriteUrisFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val raw = values[0] as List<VideoItem>
        val loading = values[1] as Boolean
        val query = values[2] as String
        val filter = values[3] as LibraryFilter
        val sort = values[4] as SortOption
        val folderId = values[5] as String?
        @Suppress("UNCHECKED_CAST")
        val favorites = values[6] as Set<String>

        val enriched = raw.map { it.copy(isFavorite = favorites.contains(it.uri.toString())) }

        val folders = enriched
            .groupBy { it.folderId }
            .map { (id, items) ->
                VideoFolder(
                    id = id,
                    name = items.first().folderName,
                    videoCount = items.size,
                    totalSizeBytes = items.sumOf { it.sizeBytes },
                    previewUri = items.firstOrNull()?.uri
                )
            }
            .sortedByDescending { it.videoCount }

        val filtered = enriched.filter { video ->
            val matchesQuery = query.isBlank() ||
                video.displayName.contains(query, ignoreCase = true) ||
                video.folderName.contains(query, ignoreCase = true)

            val matchesFolder = folderId == null || video.folderId == folderId

            val matchesTab = when (filter) {
                LibraryFilter.ALL, LibraryFilter.FOLDERS -> true
                LibraryFilter.RECENT -> video.lastPositionMs > 1000L
                LibraryFilter.HD_4K -> video.height >= 720
                LibraryFilter.FAVORITES -> video.isFavorite
            }

            matchesQuery && matchesFolder && matchesTab
        }.let { list ->
            when (sort) {
                SortOption.DATE_DESC -> list.sortedByDescending { it.dateAddedSec }
                SortOption.NAME_ASC -> list.sortedBy { it.displayName.lowercase() }
                SortOption.SIZE_DESC -> list.sortedByDescending { it.sizeBytes }
                SortOption.DURATION_DESC -> list.sortedByDescending { it.durationMs }
            }
        }

        LibraryUiState(
            isLoading = loading,
            videos = filtered,
            folders = folders,
            searchQuery = query,
            activeFilter = filter,
            sortOption = sort,
            selectedFolderId = folderId,
            favoriteUris = favorites
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LibraryUiState())

    fun loadMedia() {
        viewModelScope.launch {
            _isLoading.value = true
            _rawVideos.value = repository.fetchAllVideos(prefs)
            _isLoading.value = false
        }
    }

    fun onSearchChange(q: String) { _searchQuery.value = q }
    fun onFilterChange(filter: LibraryFilter) {
        _activeFilter.value = filter
        if (filter != LibraryFilter.FOLDERS) _selectedFolderId.value = null
    }
    fun onSortChange(sort: SortOption) { _sortOption.value = sort }
    fun openFolder(folderId: String?) { _selectedFolderId.value = folderId }
    fun toggleFavorite(uriString: String) {
        viewModelScope.launch { prefs.toggleFavorite(uriString) }
    }
}
