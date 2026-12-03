package com.example.cloromonitor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cloromonitor.data.model.User
import com.example.cloromonitor.data.repository.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UserUiState(
    val users: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class UserViewModel(
    private val repository: PostRepository
) : ViewModel() {

    private var allUsers: List<User> = emptyList()

    private val _uiState = MutableStateFlow(UserUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {

            _uiState.value = UserUiState(
                isLoading = true
            )

            try {
                val users = repository.getUsers()
                allUsers = users

                _uiState.value = UserUiState(
                    users = users
                )

            } catch (e: Exception) {
                _uiState.value = UserUiState(
                    error = "Error al cargar usuarios"
                )
            }
        }
    }

    fun searchUsers(query: String) {
        val filtered = allUsers.filter {
            it.name.contains(query, ignoreCase = true)
        }

        _uiState.value = _uiState.value.copy(
            users = filtered
        )
    }
}