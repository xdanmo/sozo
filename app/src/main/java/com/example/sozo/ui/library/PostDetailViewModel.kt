package com.example.sozo.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sozo.data.db.IdeaEntity
import com.example.sozo.data.db.PostEntity
import com.example.sozo.data.repo.PostRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class PostDetailUiState(
    val post: PostEntity? = null,
    val ideas: List<IdeaEntity> = emptyList(),
    val isLoading: Boolean = true,
)

class PostDetailViewModel(
    private val repository: PostRepository,
    private val postId: String,
) : ViewModel() {

    private val _post = MutableStateFlow<PostEntity?>(null)

    val uiState: StateFlow<PostDetailUiState> = combine(
        _post,
        repository.getIdeasForPost(postId),
    ) { post, ideas ->
        PostDetailUiState(
            post = post,
            ideas = ideas,
            isLoading = post == null,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PostDetailUiState(),
    )

    init {
        viewModelScope.launch {
            _post.value = repository.getPostById(postId)
        }
    }

    fun addIdea(content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.addIdea(postId, content.trim())
            // Refresh post (updatedAt changed)
            _post.value = repository.getPostById(postId)
        }
    }

    fun deleteIdea(idea: IdeaEntity) {
        viewModelScope.launch {
            repository.deleteIdea(idea)
        }
    }

    fun updatePost(title: String, description: String) {
        viewModelScope.launch {
            _post.value?.let { current ->
                val updated = current.copy(title = title, description = description)
                repository.updatePost(updated)
                _post.value = repository.getPostById(postId)
            }
        }
    }

    fun deletePost(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _post.value?.let { repository.deletePost(it) }
            onDeleted()
        }
    }

    class Factory(
        private val repository: PostRepository,
        private val postId: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            PostDetailViewModel(repository, postId) as T
    }
}
