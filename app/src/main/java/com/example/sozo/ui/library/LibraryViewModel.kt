package com.example.sozo.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sozo.data.db.PostEntity
import com.example.sozo.data.repo.PostRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LibraryUiState(
    val posts: List<PostEntity> = emptyList(),
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModel(private val repository: PostRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")

    private val _posts: Flow<List<PostEntity>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.getAllPosts()
            } else {
                repository.searchPosts(query)
            }
        }

    val uiState: StateFlow<LibraryUiState> = combine(_searchQuery, _posts) { query, posts ->
        LibraryUiState(
            posts = posts,
            searchQuery = query,
            isSearchActive = query.isNotBlank(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LibraryUiState(),
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    class Factory(private val repository: PostRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LibraryViewModel(repository) as T
    }
}
