package com.example.cloromonitor

import com.example.cloromonitor.data.model.User
import com.example.cloromonitor.data.remote.JsonPlaceholderApiService
import com.example.cloromonitor.data.repository.PostRepository
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class UserRepositoryTest {

    private val api = mockk<JsonPlaceholderApiService>()

    private val repository = PostRepository(api)

    @Test
    fun `obtener usuarios correctamente`() = runTest {

        val users = listOf(
            User(
                1,
                "Juan Perez",
                "juan",
                "juan@gmail.com"
            ),
            User(
                2,
                "Maria Lopez",
                "maria",
                "maria@gmail.com"
            )
        )

        coEvery {
            api.obtenerUsuarios()
        } returns users

        val result = repository.getUsers()

        result.size shouldBe 2
        result[0].name shouldBe "Juan Perez"
        result[1].name shouldBe "Maria Lopez"
    }

    @Test
    fun `obtener lista vacia de usuarios`() = runTest {
        coEvery { api.obtenerUsuarios() } returns emptyList()

        val result = repository.getUsers()

        result shouldBe emptyList()
    }

    @Test
    fun `gestionar excepcion al obtener usuarios`() = runTest {
        coEvery { api.obtenerUsuarios() } throws RuntimeException("Error de conexión")

        try {
            repository.getUsers()
            throw AssertionError("Se esperaba una excepción")
        } catch (e: RuntimeException) {
            e.message shouldBe "Error de conexión"
        }
    }



}