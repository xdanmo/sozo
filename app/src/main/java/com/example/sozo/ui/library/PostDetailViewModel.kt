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
    val activeEditingIdeaId: String? = null,
)

class PostDetailViewModel(
    private val repository: PostRepository,
    private val postId: String,
) : ViewModel() {

    private val _post = MutableStateFlow<PostEntity?>(null)
    private val _activeEditingIdeaId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PostDetailUiState> = combine(
        _post,
        repository.getIdeasForPost(postId),
        _activeEditingIdeaId,
    ) { post, ideas, activeId ->
        PostDetailUiState(
            post = post,
            ideas = ideas,
            isLoading = post == null,
            activeEditingIdeaId = activeId,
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

    fun addHeading(content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.addIdea(postId = postId, content = content.trim(), parentId = null)
            _post.value = repository.getPostById(postId)
        }
    }

    fun addIdea(content: String) = addHeading(content)

    fun addSubheading(parentId: String, content: String = "") {
        viewModelScope.launch {
            val idea = repository.addIdea(postId = postId, content = content, parentId = parentId)
            _activeEditingIdeaId.value = idea.id
            _post.value = repository.getPostById(postId)
        }
    }

    fun updateIdeaContent(idea: IdeaEntity, newContent: String) {
        viewModelScope.launch {
            repository.updateIdea(idea.copy(content = newContent))
        }
    }

    fun clearActiveEditingIdeaId() {
        _activeEditingIdeaId.value = null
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
