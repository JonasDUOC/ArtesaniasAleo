package com.example.artesaniasaleo

import com.example.artesaniasaleo.data.local.dao.UsuarioDao
import com.example.artesaniasaleo.data.local.datastore.SesionDataStore
import com.example.artesaniasaleo.data.local.entity.Usuario
import com.example.artesaniasaleo.data.model.RespuestaDTO
import com.example.artesaniasaleo.data.model.SesionDTO
import com.example.artesaniasaleo.data.model.UsuarioDTO
import com.example.artesaniasaleo.data.remote.ApiException
import com.example.artesaniasaleo.data.remote.ApiService
import com.example.artesaniasaleo.repository.SincronizacionRepository
import com.example.artesaniasaleo.repository.UsuarioRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import java.io.IOException

// Guía 15: prueba del repository con Kotest + MockK.
// MockK crea objetos SIMULADOS (mocks) de las dependencias: no hay backend, Room ni DataStore reales.
// Así se prueba solo la lógica de UsuarioRepository.login:
//   - coEvery { ... } returns ...  -> qué responde el mock cuando se llama una función suspend
//   - coVerify { ... }             -> comprueba que el repository llamó (o no) a esa función
//   - runTest { ... }              -> permite llamar funciones suspend dentro de la prueba
class UsuarioRepositoryTest : StringSpec({

    val usuarioDao = mockk<UsuarioDao>(relaxed = true)
    val sesionDataStore = mockk<SesionDataStore>(relaxed = true)
    val api = mockk<ApiService>()
    val sincronizacion = mockk<SincronizacionRepository>()

    // El repository lee este Flow al crearse
    every { sesionDataStore.usuarioId } returns flowOf(null)

    val repository = UsuarioRepository(usuarioDao, sesionDataStore, api, sincronizacion)

    "login correcto guarda el id y el token de la sesión" {
        val usuarioRemoto = UsuarioDTO(2, "ana@mail.com", "cliente", "activo", "12345678-5", "Ana", "Pérez", null, emptyList())
        coEvery { api.login(any()) } returns
            RespuestaDTO("ok", "Sesión iniciada", SesionDTO("token-de-prueba", 2, "ana@mail.com", "cliente"))
        coEvery { api.obtenerUsuario("Bearer token-de-prueba", 2) } returns
            RespuestaDTO("ok", "Usuario encontrado", usuarioRemoto)
        coEvery { sincronizacion.guardarUsuario(usuarioRemoto) } returns
            Usuario(id = 2, correo = "ana@mail.com", contrasenia = "", rol = "cliente")

        runTest {
            val usuario = repository.login("  Ana@Mail.com ", "123456")

            usuario.id shouldBe 2
            // El token que entregó el backend debe quedar guardado junto al id
            coVerify { sesionDataStore.guardarSesion(2, "token-de-prueba") }
        }
    }

    "login sin conexión avisa con un mensaje y no guarda la sesión" {
        val apiSinConexion = mockk<ApiService>()
        val sesionVacia = mockk<SesionDataStore>(relaxed = true)
        every { sesionVacia.usuarioId } returns flowOf(null)
        coEvery { apiSinConexion.login(any()) } throws IOException("sin red")
        val repositorySinConexion = UsuarioRepository(usuarioDao, sesionVacia, apiSinConexion, sincronizacion)

        runTest {
            val error = shouldThrow<ApiException> {
                repositorySinConexion.login("ana@mail.com", "123456")
            }
            error.message!! shouldContain "No se pudo conectar"
            coVerify(exactly = 0) { sesionVacia.guardarSesion(any(), any()) }
        }
    }
})
