package com.example.sozo.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sozo.data.repo.PostRepository
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: PostRepository) : ViewModel() {

    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAllPosts()
        }
    }

    class Factory(private val repository: PostRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ProfileViewModel(repository) as T
    }
}
