package com.example.cloromonitor

import com.example.cloromonitor.data.model.User
import com.example.cloromonitor.data.repository.PostRepository
import com.example.cloromonitor.ui.viewmodel.UserViewModel
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.Test


@OptIn(ExperimentalCoroutinesApi::class)
class UserViewModelTest {

    private val repository = mockk<PostRepository>()

    @Test
    fun `cargar usuarios correctamente`() = runTest {

        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        try {
            val users = listOf(
                User(
                    1,
                    "Juan Perez",
                    "juan",
                    "juan@gmail.com"
                )
            )

            coEvery {
                repository.getUsers()
            } returns users

            val viewModel = UserViewModel(repository)

            advanceUntilIdle()

            viewModel.uiState.value.users shouldBe users
            viewModel.uiState.value.isLoading shouldBe false
            viewModel.uiState.value.error shouldBe null

        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `mostrar error cuando falla la consulta`() = runTest {

        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        try {
            coEvery {
                repository.getUsers()
            } throws RuntimeException("Error de conexión")

            val viewModel = UserViewModel(repository)

            advanceUntilIdle()

            viewModel.uiState.value.error shouldBe
                    "Error al cargar usuarios"

            viewModel.uiState.value.isLoading shouldBe false

        } finally {
            Dispatchers.resetMain()
        }
    }
    @Test
    fun `filtrar usuarios por nombre`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val users = listOf(
                User(1, "Juan Perez", "juan", "juan@gmail.com"),
                User(2, "Maria Lopez", "maria", "maria@gmail.com")
            )

            coEvery { repository.getUsers() } returns users

            val viewModel = UserViewModel(repository)
            advanceUntilIdle()

            viewModel.searchUsers("Juan")

            viewModel.uiState.value.users.size shouldBe 1
            viewModel.uiState.value.users[0].name shouldBe "Juan Perez"
        } finally {
            Dispatchers.resetMain()
        }
    }
}