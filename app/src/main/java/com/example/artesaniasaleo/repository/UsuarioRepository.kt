package com.example.artesaniasaleo.repository

import com.example.artesaniasaleo.data.local.dao.UsuarioDao
import com.example.artesaniasaleo.data.local.datastore.SesionDataStore
import com.example.artesaniasaleo.data.local.entity.Direccion
import com.example.artesaniasaleo.data.local.entity.PerfilUsuario
import com.example.artesaniasaleo.data.local.entity.Tarjeta
import com.example.artesaniasaleo.data.local.entity.Usuario
import com.example.artesaniasaleo.data.local.relation.UsuarioConPerfil
import com.example.artesaniasaleo.data.model.AccesoDTO
import com.example.artesaniasaleo.data.model.LoginDTO
import com.example.artesaniasaleo.data.model.PerfilDTO
import com.example.artesaniasaleo.data.model.RecuperarDTO
import com.example.artesaniasaleo.data.model.RegistroDTO
import com.example.artesaniasaleo.data.remote.ApiService
import com.example.artesaniasaleo.data.remote.pedir
import com.example.artesaniasaleo.data.remote.pedirDatos
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

// Unidad 3: las reglas de usuarios (correo repetido, contraseña, cuenta bloqueada) ahora las decide
// el backend. Este repository:
//   - ESCRIBE en la API (login, registro, editar perfil, bloquear...) y guarda la respuesta en Room
//   - LEE desde Room con Flow, igual que antes (por eso los ViewModel no cambiaron)
// La tarjeta es la excepción: es un dato sintético que queda solo en el celular (Room).
class UsuarioRepository(
    private val usuarioDao: UsuarioDao,
    private val sesionDataStore: SesionDataStore,
    private val api: ApiService,
    private val sincronizacion: SincronizacionRepository
) {

    val usuarioIdSesion: Flow<Int?> = sesionDataStore.usuarioId

    @OptIn(ExperimentalCoroutinesApi::class)
    val usuarioActual: Flow<Usuario?> = sesionDataStore.usuarioId.flatMapLatest { id ->
        if (id == null) flowOf(null) else usuarioDao.observarPorId(id)
    }

    // CU-01: se pregunta al backend antes de pedir el código de verificación
    suspend fun correoDisponible(correo: String): Boolean {
        return pedirDatos { api.correoDisponible(normalizar(correo)) }
    }

    // CU-05. Flujo del login:
    //   1) POST /usuario/login -> el backend compara la contraseña (BCrypt) y entrega un token JWT
    //   2) GET /usuario/{id} con ese token -> los datos de la cuenta, que se copian a Room
    //   3) DataStore guarda id + token -> SesionViewModel se entera y la app cambia de pantalla
    // Si el correo o la contraseña están mal, pedirDatos lanza ApiException con el mensaje del backend
    suspend fun login(correo: String, contrasenia: String): Usuario {
        val sesion = pedirDatos { api.login(LoginDTO(normalizar(correo), contrasenia)) }
        val remoto = pedirDatos { api.obtenerUsuario("Bearer ${sesion.token}", sesion.usuarioId) }
        val usuario = sincronizacion.guardarUsuario(remoto)
        sesionDataStore.guardarSesion(usuario.id, sesion.token)
        return usuario
    }

    // CU-03: el backend crea usuario + perfil + dirección en una transacción.
    // Después se inicia sesión con la cuenta nueva (el registro no entrega token)
    suspend fun registrar(
        correo: String,
        contrasenia: String,
        perfil: PerfilUsuario,
        direccion: Direccion
    ): Int {
        pedirDatos {
            api.registrar(
                RegistroDTO(
                    correo = normalizar(correo),
                    contrasena = contrasenia,
                    rut = perfil.rut,
                    nombres = perfil.nombre,
                    apellido = perfil.apellido,
                    telefono = perfil.telefono,
                    region = direccion.region,
                    comuna = direccion.comuna,
                    calle = direccion.calle,
                    numero = direccion.numero,
                    depto = direccion.departamento
                )
            )
        }
        return login(correo, contrasenia).id
    }

    suspend fun cerrarSesion() {
        sesionDataStore.cerrarSesion()
    }

    // CU-07. El código de verificación es simulado: la pantalla ya lo comparó con CODIGO_DEMO
    // y el backend lo vuelve a revisar
    suspend fun recuperarContrasenia(correo: String, nuevaContrasenia: String) {
        pedir { api.recuperarContrasena(RecuperarDTO(normalizar(correo), CODIGO_VERIFICACION_DEMO, nuevaContrasenia)) }
    }

    fun observarPerfil(usuarioId: Int): Flow<PerfilUsuario?> = usuarioDao.observarPerfil(usuarioId)

    // CU-09: datos personales. telefono vacío ("") = borrar el teléfono
    suspend fun guardarPerfil(perfil: PerfilUsuario) {
        actualizarEnApi(
            perfil.usuarioId,
            PerfilDTO(nombres = perfil.nombre, apellido = perfil.apellido, telefono = perfil.telefono ?: "")
        )
    }

    fun observarDireccion(usuarioId: Int): Flow<Direccion?> = usuarioDao.observarDireccion(usuarioId)

    // CU-10: dirección de despacho
    suspend fun guardarDireccion(direccion: Direccion) {
        actualizarEnApi(
            direccion.usuarioId,
            PerfilDTO(
                region = direccion.region,
                comuna = direccion.comuna,
                calle = direccion.calle,
                numero = direccion.numero,
                depto = direccion.departamento ?: ""
            )
        )
    }

    // La tarjeta no viaja al backend: se guarda solo en Room
    fun observarTarjeta(usuarioId: Int): Flow<Tarjeta?> = usuarioDao.observarTarjeta(usuarioId)

    suspend fun guardarTarjeta(tarjeta: Tarjeta) = usuarioDao.guardarTarjeta(tarjeta)

    suspend fun eliminarTarjeta(usuarioId: Int) = usuarioDao.eliminarTarjeta(usuarioId)

    fun observarTodos(): Flow<List<Usuario>> = usuarioDao.observarTodos()

    fun observarTodosConPerfil(): Flow<List<UsuarioConPerfil>> = usuarioDao.observarTodosConPerfil()

    // CU-09: cambiar el correo. El backend avisa si ya lo usa otra cuenta
    suspend fun cambiarCorreo(usuarioId: Int, nuevoCorreo: String) {
        actualizarEnApi(usuarioId, PerfilDTO(correo = normalizar(nuevoCorreo)))
    }

    // CU-39 (solo admin): cambiar rol, bloquear y desbloquear
    suspend fun cambiarRol(usuarioId: Int, rol: String) = cambiarAcceso(usuarioId, AccesoDTO(rol = rol))

    suspend fun bloquear(usuarioId: Int) = cambiarAcceso(usuarioId, AccesoDTO(estado = "bloqueado"))

    suspend fun activar(usuarioId: Int) = cambiarAcceso(usuarioId, AccesoDTO(estado = "activo"))

    // PUT /usuario/{id}: el backend devuelve el usuario ya cambiado y esa respuesta se guarda en Room
    private suspend fun actualizarEnApi(usuarioId: Int, cambios: PerfilDTO) {
        val remoto = pedirDatos { api.actualizarPerfil(sesionDataStore.autorizacion(), usuarioId, cambios) }
        sincronizacion.guardarUsuario(remoto)
    }

    private suspend fun cambiarAcceso(usuarioId: Int, cambios: AccesoDTO) {
        val remoto = pedirDatos { api.cambiarAcceso(sesionDataStore.autorizacion(), usuarioId, cambios) }
        sincronizacion.guardarUsuario(remoto)
    }

    private fun normalizar(correo: String): String = correo.trim().lowercase()

    companion object {
        // Mismo código fijo que RegistroViewModel y RecuperarViewModel (MVP: no se envía un correo real)
        const val CODIGO_VERIFICACION_DEMO = "1234"
    }
}
