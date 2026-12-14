
package com.example.cloromonitor

import com.example.cloromonitor.data.remote.JsonPlaceholderApiService
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiServiceIntegrationTest {

    @Test
    fun `obtener usuarios desde respuesta JSON`() = runTest {
        val server = MockWebServer()
        server.start()

        try {
            val json = """
                [
                    {
                        "id": 1,
                        "name": "Juan Perez",
                        "username": "juan",
                        "email": "juan@gmail.com"
                    },
                    {
                        "id": 2,
                        "name": "Maria Lopez",
                        "username": "maria",
                        "email": "maria@gmail.com"
                    }
                ]
            """.trimIndent()

            server.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "application/json")
                    .setBody(json)
            )

            val api = Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(JsonPlaceholderApiService::class.java)

            val usuarios = api.obtenerUsuarios()

            usuarios.size shouldBe 2
            usuarios[0].name shouldBe "Juan Perez"
            usuarios[1].name shouldBe "Maria Lopez"

            val request = server.takeRequest()
            request.path shouldBe "/users"
            request.method shouldBe "GET"

        } finally {
            server.shutdown()
        }
    }
}
