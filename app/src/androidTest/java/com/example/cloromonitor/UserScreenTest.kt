package com.example.cloromonitor

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.cloromonitor.data.model.User
import com.example.cloromonitor.ui.screen.UserScreen
import com.example.cloromonitor.ui.viewmodel.UserUiState
import org.junit.Rule
import org.junit.Test

class UserScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun mostrarListadoDeUsuarios() {
        val users = listOf(
            User(1, "Juan Perez", "juan", "juan@gmail.com"),
            User(2, "Maria Lopez", "maria", "maria@gmail.com")
        )

        composeRule.setContent {
            MaterialTheme {
                UserScreen(
                    state = UserUiState(users = users),
                    onSearch = {},
                    onReload = {}
                )
            }
        }

        composeRule.onNodeWithText("Juan Perez").assertIsDisplayed()
        composeRule.onNodeWithText("Maria Lopez").assertIsDisplayed()
    }

    @Test
    fun botonRecargarEjecutaEvento() {
        var recargado = false

        composeRule.setContent {
            MaterialTheme {
                UserScreen(
                    state = UserUiState(),
                    onSearch = {},
                    onReload = { recargado = true }
                )
            }
        }

        composeRule.onNodeWithText("Recargar usuarios").performClick()

        composeRule.runOnIdle {
            assert(recargado)
        }
    }

    @Test
    fun ingresarTextoEnBusqueda() {
        var textoIngresado = ""

        composeRule.setContent {
            MaterialTheme {
                UserScreen(
                    state = UserUiState(),
                    onSearch = { textoIngresado = it },
                    onReload = {}
                )
            }
        }

        composeRule.onNodeWithText("Buscar usuario").performTextInput("Juan")

        composeRule.runOnIdle {
            assert(textoIngresado == "Juan")
        }
    }

    @Test
    fun mostrarMensajeDeError() {
        composeRule.setContent {
            MaterialTheme {
                UserScreen(
                    state = UserUiState(
                        error = "Error al cargar usuarios"
                    ),
                    onSearch = {},
                    onReload = {}
                )
            }
        }

        composeRule
            .onNodeWithText("Error al cargar usuarios")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Reintentar")
            .assertIsDisplayed()
    }

}