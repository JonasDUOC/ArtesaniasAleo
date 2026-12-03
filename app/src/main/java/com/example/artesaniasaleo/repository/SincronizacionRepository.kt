package com.example.artesaniasaleo.repository

import com.example.artesaniasaleo.data.local.dao.SincronizacionDao
import com.example.artesaniasaleo.data.local.datastore.SesionDataStore
import com.example.artesaniasaleo.data.local.entity.Usuario
import com.example.artesaniasaleo.data.model.UsuarioDTO
import com.example.artesaniasaleo.data.remote.ApiException
import com.example.artesaniasaleo.data.remote.ApiService
import com.example.artesaniasaleo.data.remote.aCategoria
import com.example.artesaniasaleo.data.remote.aDetalles
import com.example.artesaniasaleo.data.remote.aDireccion
import com.example.artesaniasaleo.data.remote.aImagenes
import com.example.artesaniasaleo.data.remote.aPedido
import com.example.artesaniasaleo.data.remote.aPerfil
import com.example.artesaniasaleo.data.remote.aProducto
import com.example.artesaniasaleo.data.remote.aUsuario
import com.example.artesaniasaleo.data.remote.pedirDatos
import kotlinx.coroutines.flow.first

// Unidad 3. Trae los datos del backend y los guarda en Room (API -> Room).
//
//   Pantalla -> ViewModel -> Repository -> ApiService (Retrofit) -> backend Spring Boot -> MySQL
//                                 |
//                                 +-> SincronizacionDao -> Room   (copia local)
//   y de vuelta: Room avisa por Flow -> ViewModel (StateFlow) -> collectAsState() -> la pantalla se redibuja
//
// El backend es la fuente de verdad; Room es la copia que leen las pantallas. Por eso los ViewModel
// y las pantallas no cambiaron: siguen observando los mismos Flow de Room.
// Los demás repository escriben en la API y después llaman a estas funciones para refrescar la copia.
class SincronizacionRepository(
    private val api: ApiService,
    private val sesionDataStore: SesionDataStore,
    private val sincronizacionDao: SincronizacionDao
) {

    // Todo lo que necesita el usuario que inició sesión. La llama SesionViewModel cada cierto tiempo.
    // El orden importa por las llaves foráneas: usuarios -> catálogo -> pedidos
    suspend fun sincronizarTodo() {
        val usuarioId = sesionDataStore.usuarioId.first() ?: return // sin sesión no hay nada que traer
        // Sesión guardada por una versión anterior de la app (sin token): se cierra para pedir el login
        if (sesionDataStore.token.first() == null) {
            sesionDataStore.cerrarSesion()
            return
        }
        try {
            val usuario = sincronizarMiUsuario(usuarioId)
            if (usuario.rol == "admin") sincronizarUsuarios()
            sincronizarCatalogo()
            sincronizarPedidos()
        } catch (e: ApiException) {
            // 401: el token expiró o la cuenta fue bloqueada. Se cierra la sesión y la app vuelve al login
            if (e.codigo == 401) sesionDataStore.cerrarSesion()
            throw e
        }
    }

    // Mi cuenta: rol, estado, datos personales y dirección
    suspend fun sincronizarMiUsuario(usuarioId: Int): Usuario {
        val remoto = pedirDatos { api.obtenerUsuario(sesionDataStore.autorizacion(), usuarioId) }
        return guardarUsuario(remoto)
    }

    // Convierte el DTO a las entidades de Room y las guarda. La usan también login y editar perfil
    suspend fun guardarUsuario(remoto: UsuarioDTO): Usuario =
        sincronizacionDao.guardarUsuario(remoto.aUsuario(), remoto.aPerfil(), remoto.aDireccion())

    // Control de usuarios (CU-39): solo la administradora puede pedir la lista completa
    suspend fun sincronizarUsuarios() {
        val remotos = pedirDatos { api.listarUsuarios(sesionDataStore.autorizacion()) }
        sincronizacionDao.reemplazarUsuarios(
            usuarios = remotos.map { it.aUsuario() },
            perfiles = remotos.mapNotNull { it.aPerfil() },
            direcciones = remotos.mapNotNull { it.aDireccion() }
        )
    }

    // Categorías y productos. La administradora recibe también los inactivos (gestión de productos)
    suspend fun sincronizarCatalogo() {
        val admin = esAdmin()
        val autorizacion = if (admin) sesionDataStore.autorizacion() else null
        val categorias = pedirDatos { api.listarCategorias() }
        val productos = pedirDatos { api.listarProductos(autorizacion, incluirInactivos = admin) }
        // Se agregan las categorías que vienen dentro de cada producto, por si alguna se creó
        // entre una petición y la otra (un producto no puede guardarse sin su categoría)
        val todasLasCategorias = (categorias + productos.map { it.categoria }).distinctBy { it.id }
        sincronizacionDao.reemplazarCatalogo(
            categorias = todasLasCategorias.map { it.aCategoria() },
            productos = productos.map { it.aProducto() },
            imagenes = productos.flatMap { it.aImagenes() }
        )
    }

    // La administradora recibe todos los pedidos; un cliente, solo los suyos
    suspend fun sincronizarPedidos() {
        val usuarioId = sesionDataStore.usuarioId.first() ?: return
        val admin = esAdmin()
        val autorizacion = sesionDataStore.autorizacion()
        val pedidos = if (admin) pedirDatos { api.listarPedidos(autorizacion) }
        else pedirDatos { api.listarMisPedidos(autorizacion) }
        val detalles = pedidos.flatMap { it.aDetalles() }

        // Un pedido antiguo puede tener un producto que ya no está en el catálogo (inactivo):
        // se trae aparte para que el detalle del pedido tenga a qué producto apuntar
        val conocidos = sincronizacionDao.idsDeProductos()
        val faltantes = detalles.map { it.productoId }.distinct().filter { it !in conocidos }
        faltantes.forEach { productoId ->
            try {
                val producto = pedirDatos { api.obtenerProducto(productoId) }
                sincronizacionDao.guardarProducto(producto.categoria.aCategoria(), producto.aProducto(), producto.aImagenes())
            } catch (e: ApiException) {
                // Si ese producto no se puede traer, el pedido se guarda sin esa línea
            }
        }

        sincronizacionDao.reemplazarPedidos(
            pedidos = pedidos.map { it.aPedido() },
            detalles = detalles,
            soloDeUsuario = if (admin) null else usuarioId
        )
    }

    // El rol se lee de la copia local del usuario con sesión (sincronizarMiUsuario la mantiene al día)
    private suspend fun esAdmin(): Boolean {
        val usuarioId = sesionDataStore.usuarioId.first() ?: return false
        return sincronizacionDao.buscarUsuario(usuarioId)?.rol == "admin"
    }
}
