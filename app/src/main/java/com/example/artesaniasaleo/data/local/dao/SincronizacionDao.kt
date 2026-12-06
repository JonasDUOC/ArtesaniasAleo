package com.example.artesaniasaleo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.artesaniasaleo.data.local.entity.Categoria
import com.example.artesaniasaleo.data.local.entity.Direccion
import com.example.artesaniasaleo.data.local.entity.ImagenProducto
import com.example.artesaniasaleo.data.local.entity.Pedido
import com.example.artesaniasaleo.data.local.entity.PedidoDetalle
import com.example.artesaniasaleo.data.local.entity.PerfilUsuario
import com.example.artesaniasaleo.data.local.entity.Producto
import com.example.artesaniasaleo.data.local.entity.Usuario

// Unidad 3: Room pasa a ser la COPIA LOCAL (caché) de lo que tiene el backend.
// Este DAO guarda en Room lo que llega de la API. Las pantallas siguen leyendo Room con Flow,
// así que al guardar aquí se actualizan solas.
//
// @Upsert = "insertar o actualizar": si el id no existe lo inserta; si existe, actualiza la fila.
// No se usa OnConflictStrategy.REPLACE porque REPLACE borra la fila y la vuelve a crear, y ese
// borrado dispararía los ON DELETE CASCADE (se vaciarían el carrito y los favoritos).
//
// Cada "reemplazar..." es una @Transaction: o queda todo sincronizado o no cambia nada.
@Dao
interface SincronizacionDao {

    // ---------- Usuarios ----------

    @Query("SELECT * FROM usuario WHERE id = :id")
    suspend fun buscarUsuario(id: Int): Usuario?

    @Query("SELECT id FROM usuario")
    suspend fun idsDeUsuarios(): List<Int>

    @Upsert
    suspend fun guardarUsuarioFila(usuario: Usuario)

    @Upsert
    suspend fun guardarPerfilFila(perfil: PerfilUsuario)

    @Upsert
    suspend fun guardarDireccionFila(direccion: Direccion)

    // El correo es único: si quedó en otra fila (copia antigua), esa fila se quita antes de guardar
    @Query("DELETE FROM pedido WHERE usuarioId IN (SELECT id FROM usuario WHERE correo = :correo AND id != :id)")
    suspend fun borrarPedidosDeCorreoRepetido(correo: String, id: Int)

    @Query("DELETE FROM usuario WHERE correo = :correo AND id != :id")
    suspend fun borrarCorreoRepetido(correo: String, id: Int)

    @Query("DELETE FROM pedido WHERE usuarioId NOT IN (:ids)")
    suspend fun borrarPedidosDeUsuariosAusentes(ids: List<Int>)

    @Query("DELETE FROM usuario WHERE id NOT IN (:ids)")
    suspend fun borrarUsuariosAusentes(ids: List<Int>)

    // Guarda un usuario con su perfil y dirección. Devuelve la fila que quedó en Room
    @Transaction
    suspend fun guardarUsuario(usuario: Usuario, perfil: PerfilUsuario?, direccion: Direccion?): Usuario {
        borrarPedidosDeCorreoRepetido(usuario.correo, usuario.id)
        borrarCorreoRepetido(usuario.correo, usuario.id)
        // El backend no envía la fecha de registro: se conserva la que ya tenía la copia local
        val anterior = buscarUsuario(usuario.id)
        val fila = usuario.copy(fechaRegistro = anterior?.fechaRegistro ?: usuario.fechaRegistro)
        guardarUsuarioFila(fila)
        if (perfil != null) guardarPerfilFila(perfil)
        if (direccion != null) guardarDireccionFila(direccion)
        return fila
    }

    // Control de usuarios (admin): la lista completa. Los que ya no existen en el backend se quitan
    @Transaction
    suspend fun reemplazarUsuarios(usuarios: List<Usuario>, perfiles: List<PerfilUsuario>, direcciones: List<Direccion>) {
        val ids = usuarios.map { it.id }
        borrarPedidosDeUsuariosAusentes(ids)
        borrarUsuariosAusentes(ids)
        usuarios.forEach { usuario ->
            guardarUsuario(
                usuario,
                perfiles.firstOrNull { it.usuarioId == usuario.id },
                direcciones.firstOrNull { it.usuarioId == usuario.id }
            )
        }
    }

    // ---------- Catálogo ----------

    @Query("SELECT id FROM producto")
    suspend fun idsDeProductos(): List<Int>

    @Upsert
    suspend fun guardarCategorias(categorias: List<Categoria>)

    @Upsert
    suspend fun guardarProductos(productos: List<Producto>)

    @Insert
    suspend fun insertarImagenes(imagenes: List<ImagenProducto>)

    @Query("DELETE FROM imagen_producto WHERE productoId IN (:productoIds)")
    suspend fun borrarImagenesDe(productoIds: List<Int>)

    // Productos que ya no vienen del backend: si nunca se vendieron se borran...
    @Query("DELETE FROM producto WHERE id NOT IN (:ids) AND id NOT IN (SELECT productoId FROM pedido_detalle)")
    suspend fun borrarProductosAusentesSinVentas(ids: List<Int>)

    // ...y si aparecen en algún pedido quedan inactivos, para no perder el historial
    @Query("UPDATE producto SET estado = 'inactivo' WHERE id NOT IN (:ids)")
    suspend fun desactivarProductosAusentes(ids: List<Int>)

    @Query("DELETE FROM categoria WHERE id NOT IN (:ids) AND id NOT IN (SELECT categoriaId FROM producto)")
    suspend fun borrarCategoriasAusentesSinProductos(ids: List<Int>)

    // El orden importa por las llaves foráneas: primero se quita lo que sobra,
    // después categorías -> productos -> imágenes
    @Transaction
    suspend fun reemplazarCatalogo(categorias: List<Categoria>, productos: List<Producto>, imagenes: List<ImagenProducto>) {
        val idsProductos = productos.map { it.id }
        borrarProductosAusentesSinVentas(idsProductos)
        desactivarProductosAusentes(idsProductos)
        borrarCategoriasAusentesSinProductos(categorias.map { it.id })
        guardarCategorias(categorias)
        guardarProductos(productos)
        borrarImagenesDe(idsProductos)
        insertarImagenes(imagenes)
    }

    // Un solo producto con su categoría y fotos (ej.: un producto inactivo que aparece en un pedido antiguo)
    @Transaction
    suspend fun guardarProducto(categoria: Categoria, producto: Producto, imagenes: List<ImagenProducto>) {
        guardarCategorias(listOf(categoria))
        guardarProductos(listOf(producto))
        borrarImagenesDe(listOf(producto.id))
        insertarImagenes(imagenes)
    }

    // ---------- Pedidos ----------

    @Upsert
    suspend fun guardarPedidos(pedidos: List<Pedido>)

    @Insert
    suspend fun insertarDetalles(detalles: List<PedidoDetalle>)

    @Query("DELETE FROM pedido_detalle WHERE pedidoId IN (:pedidoIds)")
    suspend fun borrarDetallesDe(pedidoIds: List<Int>)

    @Query("DELETE FROM pedido WHERE id NOT IN (:ids)")
    suspend fun borrarPedidosAusentes(ids: List<Int>)

    @Query("DELETE FROM pedido WHERE usuarioId = :usuarioId AND id NOT IN (:ids)")
    suspend fun borrarPedidosAusentesDe(usuarioId: Int, ids: List<Int>)

    // soloDeUsuario = null: llegaron TODOS los pedidos (admin). Con un id: solo los de ese cliente.
    // Se guardan únicamente los pedidos y detalles cuyo usuario y producto ya están en Room,
    // porque una llave foránea sin su fila "padre" haría fallar toda la transacción
    @Transaction
    suspend fun reemplazarPedidos(pedidos: List<Pedido>, detalles: List<PedidoDetalle>, soloDeUsuario: Int?) {
        val ids = pedidos.map { it.id }
        if (soloDeUsuario == null) borrarPedidosAusentes(ids) else borrarPedidosAusentesDe(soloDeUsuario, ids)

        val usuarios = idsDeUsuarios()
        val guardables = pedidos.filter { it.usuarioId in usuarios }
        val idsGuardables = guardables.map { it.id }
        guardarPedidos(guardables)

        val productos = idsDeProductos()
        borrarDetallesDe(idsGuardables)
        insertarDetalles(detalles.filter { it.pedidoId in idsGuardables && it.productoId in productos })
    }
}
