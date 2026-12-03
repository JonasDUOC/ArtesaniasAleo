package com.example.artesaniasaleo

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.artesaniasaleo.model.EstadoOperacion
import com.example.artesaniasaleo.model.LoginUiState
import com.example.artesaniasaleo.ui.screens.login.PantallaLogin
import com.example.artesaniasaleo.ui.theme.ArtesaniasAleoTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Guía 15: prueba de UI con JUnit + Compose UI Test. Va en src/androidTest porque necesita
// un emulador o celular para dibujar la pantalla.
// PantallaLogin no tiene estado propio (recibe el estado y avisa los eventos), así que se prueba
// sin ViewModel, backend ni base de datos: se le entrega un estado y se revisa lo que dibuja.
class PantallaLoginTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun el_error_del_backend_aparece_en_pantalla() {
        composeRule.setContent {
            ArtesaniasAleoTheme {
                PantallaLogin(
                    estado = LoginUiState(correo = "ana@mail.com", contrasena = "clave-mala"),
                    operacion = EstadoOperacion.Error("Correo o contraseña incorrectos"),
                    onCorreoChange = {},
                    onContrasenaChange = {},
                    onIniciarSesion = {},
                    onCrearCuenta = {},
                    onOlvideContrasena = {}
                )
            }
        }

        composeRule.onNodeWithText("Correo o contraseña incorrectos").assertIsDisplayed()
    }

    @Test
    fun al_tocar_iniciar_sesion_se_avisa_el_evento() {
        var tocado = false
        composeRule.setContent {
            ArtesaniasAleoTheme {
                PantallaLogin(
                    estado = LoginUiState(correo = "ana@mail.com", contrasena = "123456"),
                    operacion = EstadoOperacion.Inactivo,
                    onCorreoChange = {},
                    onContrasenaChange = {},
                    onIniciarSesion = { tocado = true },
                    onCrearCuenta = {},
                    onOlvideContrasena = {}
                )
            }
        }

        composeRule.onNodeWithText("Iniciar sesión").performClick()

        assertTrue(tocado)
    }

    @Test
    fun mientras_carga_el_boton_dice_ingresando() {
        composeRule.setContent {
            ArtesaniasAleoTheme {
                PantallaLogin(
                    estado = LoginUiState(correo = "ana@mail.com", contrasena = "123456"),
                    operacion = EstadoOperacion.Cargando,
                    onCorreoChange = {},
                    onContrasenaChange = {},
                    onIniciarSesion = {},
                    onCrearCuenta = {},
                    onOlvideContrasena = {}
                )
            }
        }

        composeRule.onNodeWithText("Ingresando...").assertIsDisplayed()
    }
}
