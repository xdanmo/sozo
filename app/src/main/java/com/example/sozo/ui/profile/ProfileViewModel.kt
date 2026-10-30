package com.example.sozo.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sozo.data.repo.PostRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProfileUiState(
    val topicCount: Int = 0,
    val ideaCount: Int = 0,
    val showDeleteDialog: Boolean = false,
)

class ProfileViewModel(private val repository: PostRepository) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        repository.getPostCount(),
        repository.getTotalIdeaCount(),
    ) { topics, ideas ->
        ProfileUiState(topicCount = topics, ideaCount = ideas)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState(),
    )

    private val _showDeleteDialog = MutableStateFlow(false)

    fun showDeleteDialog() { _showDeleteDialog.value = true }
    fun hideDeleteDialog() { _showDeleteDialog.value = false }

    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAllPosts()
            _showDeleteDialog.value = false
        }
    }

    class Factory(private val repository: PostRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ProfileViewModel(repository) as T
    }
}
