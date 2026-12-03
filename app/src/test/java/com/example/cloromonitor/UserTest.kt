package com.example.cloromonitor

import com.example.cloromonitor.data.model.User
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class UserTest {

    @Test
    fun `crear usuario con datos correctos`() {

        val user = User(
            id = 1,
            name = "Juan Perez",
            username = "juan",
            email = "juan@gmail.com"
        )

        user.id shouldBe 1
        user.name shouldBe "Juan Perez"
        user.email shouldBe "juan@gmail.com"
    }
}