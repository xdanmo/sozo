package com.example.sozo.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sozo.data.repo.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddUiState(
    val title: String = "",
    val description: String = "",
    val isSaving: Boolean = false,
    val savedPostId: String? = null,
)

class AddViewModel(private val repository: PostRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AddUiState())
    val uiState: StateFlow<AddUiState> = _uiState.asStateFlow()

    fun onTitleChanged(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun onDescriptionChanged(description: String) {
        _uiState.value = _uiState.value.copy(description = description)
    }

    fun save(onSaved: (String) -> Unit) {
        val state = _uiState.value
        if (state.title.isBlank()) return

        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true)
            val post = repository.createPost(
                title = state.title.trim(),
                description = state.description.trim(),
            )
            _uiState.value = AddUiState() // Reset form
            onSaved(post.id)
        }
    }

    fun reset() {
        _uiState.value = AddUiState()
    }

    class Factory(private val repository: PostRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AddViewModel(repository) as T
    }
}
