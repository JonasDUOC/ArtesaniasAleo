package com.example.artesaniasaleo.data.remote

import com.example.artesaniasaleo.data.local.entity.Categoria
import com.example.artesaniasaleo.data.local.entity.Direccion
import com.example.artesaniasaleo.data.local.entity.ImagenProducto
import com.example.artesaniasaleo.data.local.entity.Pedido
import com.example.artesaniasaleo.data.local.entity.PedidoDetalle
import com.example.artesaniasaleo.data.local.entity.PerfilUsuario
import com.example.artesaniasaleo.data.local.entity.Producto
import com.example.artesaniasaleo.data.local.entity.Usuario
import com.example.artesaniasaleo.data.model.CategoriaDTO
import com.example.artesaniasaleo.data.model.PedidoDTO
import com.example.artesaniasaleo.data.model.ProductoDTO
import com.example.artesaniasaleo.data.model.ProductoEnvioDTO
import com.example.artesaniasaleo.data.model.UsuarioDTO
import com.example.artesaniasaleo.model.EstadoPedido
import java.time.LocalDateTime
import java.time.ZoneId

// Conversiones entre los DTO del backend (data/model) y las entidades de Room (data/local/entity).
// Son funciones puras (no usan Android ni la red): se prueban con pruebas unitarias (MapeosApiTest).
// Aquí se resuelven las diferencias de nombres y formatos entre el backend y la app.

// ---------- Usuario ----------

// La contraseña nunca llega del backend ni se guarda en el celular: queda vacía
fun UsuarioDTO.aUsuario(): Usuario =
    Usuario(id = id, correo = correo, contrasenia = "", rol = rol, estado = estado)

// El backend dice "nombres"; la app, "nombre". Un usuario sin perfil devuelve null
fun UsuarioDTO.aPerfil(): PerfilUsuario? {
    if (rut == null) return null
    return PerfilUsuario(
        usuarioId = id,
        rut = formatearRut(rut),
        nombre = nombres ?: "",
        apellido = apellido ?: "",
        telefono = telefono?.ifBlank { null }
    )
}

// La app maneja una dirección por usuario: se toma la primera. "depto" -> "departamento"
fun UsuarioDTO.aDireccion(): Direccion? {
    val primera = direcciones?.firstOrNull() ?: return null
    return Direccion(
        usuarioId = id,
        region = primera.region,
        comuna = primera.comuna,
        calle = primera.calle,
        numero = primera.numero,
        departamento = primera.depto?.ifBlank { null }
    )
}

// El backend guarda el RUT sin puntos ("12345678-5"); la app lo muestra y valida con puntos ("12.345.678-5")
fun formatearRut(rut: String): String {
    val limpio = rut.replace(".", "").trim()
    val partes = limpio.split("-")
    if (partes.size != 2 || partes[0].isEmpty()) return rut
    // Se agrupa de a 3 dígitos desde la derecha: "12345678" -> "876.543.21" -> "12.345.678"
    val cuerpo = partes[0].reversed().chunked(3).joinToString(".").reversed()
    return cuerpo + "-" + partes[1]
}

// ---------- Catálogo ----------

fun CategoriaDTO.aCategoria(): Categoria = Categoria(id = id, nombre = nombre)

fun ProductoDTO.aProducto(): Producto = Producto(
    id = id,
    categoriaId = categoria.id,
    titulo = titulo,
    descripcion = descripcion ?: "",
    precio = precio,
    estado = estado,
    stock = stock
)

// id = 0: Room le asigna su propio id local a cada foto. Se guarda la ruta tal como llega ("/imagenes/abc.jpg")
fun ProductoDTO.aImagenes(): List<ImagenProducto> =
    (imagenes ?: emptyList()).map { ImagenProducto(productoId = id, url = it.url, orden = it.orden) }

// Lo que el admin envía al crear o editar: el producto de la app más las rutas de sus fotos en el backend
fun Producto.aEnvio(rutasImagenes: List<String>): ProductoEnvioDTO = ProductoEnvioDTO(
    categoriaId = categoriaId,
    titulo = titulo.trim(),
    descripcion = descripcion,
    precio = precio,
    stock = stock,
    estado = estado,
    imagenes = rutasImagenes
)

// ---------- Pedidos ----------

fun PedidoDTO.aPedido(): Pedido = Pedido(
    id = id,
    usuarioId = usuarioId,
    estado = etiquetaDeEstado(estado),
    fecha = fechaAMilisegundos(fecha),
    total = total
)

// En Room la llave del detalle es (pedido, producto): si un producto viniera repetido, se suman sus cantidades
fun PedidoDTO.aDetalles(): List<PedidoDetalle> =
    (detalles ?: emptyList())
        .groupBy { it.productoId }
        .map { (productoId, lineas) ->
            PedidoDetalle(
                pedidoId = id,
                productoId = productoId,
                cantidad = lineas.sumOf { it.cantidad },
                precioUnitario = lineas.first().precioUnitario
            )
        }

// El backend envía el NOMBRE del enum ("EN_PREPARACION"); en Room se guarda su etiqueta ("En preparación"),
// que es lo que usan las consultas de PedidoDao y las pantallas
fun etiquetaDeEstado(estadoApi: String): String {
    val estado = EstadoPedido.entries.firstOrNull { it.name == estadoApi } ?: EstadoPedido.CONFIRMACION_PAGO
    return estado.etiqueta
}

// "2026-11-16T12:30:45.123" (LocalDateTime de Java) -> milisegundos, que es como Room guarda las fechas
fun fechaAMilisegundos(fechaIso: String): Long = try {
    LocalDateTime.parse(fechaIso).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
} catch (e: Exception) {
    System.currentTimeMillis() // formato inesperado: se usa la fecha actual en vez de fallar
}
