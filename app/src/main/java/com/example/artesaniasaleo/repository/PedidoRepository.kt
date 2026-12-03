package com.example.artesaniasaleo.repository

import com.example.artesaniasaleo.data.local.dao.PedidoDao
import com.example.artesaniasaleo.data.local.dao.UsuarioDao
import com.example.artesaniasaleo.data.local.datastore.SesionDataStore
import com.example.artesaniasaleo.data.local.entity.Pedido
import com.example.artesaniasaleo.data.local.relation.PedidoConDetalles
import com.example.artesaniasaleo.data.model.CompraDTO
import com.example.artesaniasaleo.data.model.EstadoDTO
import com.example.artesaniasaleo.data.model.ItemCompraDTO
import com.example.artesaniasaleo.data.remote.ApiService
import com.example.artesaniasaleo.data.remote.pedirDatos
import com.example.artesaniasaleo.model.EstadoPedido
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId

class SinTarjetaException : Exception("Agrega una tarjeta para continuar con la compra")

// Unidad 3: la compra se confirma en el backend (CU-20). Él revisa el stock, lo descuenta y crea el pedido
// en una sola transacción (@Transactional), igual que antes lo hacía PedidoDao.confirmarCompra en Room.
// El carrito y la tarjeta siguen en el celular (Room).
class PedidoRepository(
    private val pedidoDao: PedidoDao,
    private val usuarioDao: UsuarioDao,
    private val sesionDataStore: SesionDataStore,
    private val api: ApiService,
    private val sincronizacion: SincronizacionRepository
) {

    // Flujo de la compra:
    //   carrito (Room) -> POST /pedido {productoId, cantidad} -> el backend valida stock y crea el pedido
    //   -> se vacía el carrito local -> se traen de nuevo pedidos y catálogo (el stock cambió)
    suspend fun confirmarCompra(usuarioId: Int): Int {
        if (usuarioDao.obtenerTarjeta(usuarioId) == null) {
            throw SinTarjetaException()
        }
        val items = pedidoDao.obtenerItemsCarrito(usuarioId)
        if (items.isEmpty()) {
            throw IllegalStateException("El carrito está vacío")
        }
        // Solo viajan el producto y la cantidad: el precio y el usuario los pone el backend
        val compra = CompraDTO(items.map { ItemCompraDTO(it.productoId, it.cantidad) })
        // Si falta stock, el backend responde con error y pedirDatos lanza ApiException con su mensaje:
        // el carrito queda intacto
        val pedido = pedirDatos { api.crearPedido(sesionDataStore.autorizacion(), compra) }
        pedidoDao.vaciarCarrito(usuarioId)
        try {
            sincronizacion.sincronizarCatalogo()
            sincronizacion.sincronizarPedidos()
        } catch (e: Exception) {
            // La compra ya quedó hecha en el backend. Si esta actualización falla (se cortó la conexión),
            // la sincronización periódica de SesionViewModel traerá el pedido después
        }
        return pedido.id
    }

    fun observarMisPedidos(usuarioId: Int): Flow<List<PedidoConDetalles>> =
        pedidoDao.observarPedidosDeUsuario(usuarioId)

    fun observarTodos(): Flow<List<PedidoConDetalles>> = pedidoDao.observarTodos()

    fun observarDetalle(pedidoId: Int): Flow<PedidoConDetalles?> = pedidoDao.observarPorId(pedidoId)

    fun observarPendientes(): Flow<List<Pedido>> = pedidoDao.observarPendientes()

    // Solo admin. Se envía el NOMBRE del enum (EN_PREPARACION), que es lo que entiende el backend.
    // El backend solo deja avanzar al estado siguiente
    suspend fun cambiarEstado(pedidoId: Int, nuevo: EstadoPedido) {
        pedirDatos { api.cambiarEstadoPedido(sesionDataStore.autorizacion(), pedidoId, EstadoDTO(nuevo.name)) }
        sincronizacion.sincronizarPedidos()
    }

    fun observarVentasDeHoy(): Flow<Int> = pedidoDao.observarVentasDesde(inicioDelDia())

    fun observarPedidosDeHoy(): Flow<Int> = pedidoDao.observarCantidadPedidosDesde(inicioDelDia())

    private fun inicioDelDia(): Long =
        LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
