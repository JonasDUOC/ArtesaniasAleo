package com.example.artesaniasaleo

import com.example.artesaniasaleo.data.local.entity.Usuario
import com.example.artesaniasaleo.data.remote.ApiException
import com.example.artesaniasaleo.model.EstadoOperacion
import com.example.artesaniasaleo.repository.UsuarioRepository
import com.example.artesaniasaleo.viewmodel.LoginViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

// Guía 15: prueba del ViewModel con Kotest + MockK + kotlinx-coroutines-test.
// viewModelScope trabaja en el hilo principal de Android (Dispatchers.Main), que no existe en una prueba
// del computador. setMain lo reemplaza por un despachador de prueba que ejecuta las corrutinas de inmediato,
// así al volver de iniciarSesion() el estado ya es el final.
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "con un correo mal escrito muestra el error y no consulta al repository" {
        val repository = mockk<UsuarioRepository>()
        val viewModel = LoginViewModel(repository)
        viewModel.onCorreoChange("correo-sin-arroba")
        viewModel.onContrasenaChange("123456")

        viewModel.iniciarSesion()

        viewModel.uiState.value.errorCorreo shouldBe "Ingresa un correo válido"
        coVerify(exactly = 0) { repository.login(any(), any()) }
    }

    "con credenciales correctas la operación termina en Exito" {
        val repository = mockk<UsuarioRepository>()
        coEvery { repository.login("ana@mail.com", "123456") } returns
            Usuario(id = 2, correo = "ana@mail.com", contrasenia = "", rol = "cliente")
        val viewModel = LoginViewModel(repository)
        viewModel.onCorreoChange("ana@mail.com")
        viewModel.onContrasenaChange("123456")

        viewModel.iniciarSesion()

        viewModel.operacion.value shouldBe EstadoOperacion.Exito
    }

    "si el backend rechaza las credenciales la operación termina en Error con su mensaje" {
        val repository = mockk<UsuarioRepository>()
        coEvery { repository.login(any(), any()) } throws ApiException("Correo o contraseña incorrectos", 401)
        val viewModel = LoginViewModel(repository)
        viewModel.onCorreoChange("ana@mail.com")
        viewModel.onContrasenaChange("clave-mala")

        viewModel.iniciarSesion()

        viewModel.operacion.value shouldBe EstadoOperacion.Error("Correo o contraseña incorrectos")
    }
})
