
package com.example.cloromonitor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cloromonitor.data.model.Post
import com.example.cloromonitor.data.repository.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PostUiState(
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class PostViewModel(
    private val repository: PostRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostUiState())
    val uiState = _uiState.asStateFlow()

    fun cargarPosts() {
        viewModelScope.launch {
            _uiState.value = PostUiState(isLoading = true)

            try {
                val resultado = repository.getPosts()

                _uiState.value = PostUiState(
                    posts = resultado
                )
            } catch (e: Exception) {
                _uiState.value = PostUiState(
                    error = "No fue posible cargar las publicaciones"
                )
            }
        }
    }
}
