package com.example.artesaniasaleo

import com.example.artesaniasaleo.data.model.CategoriaDTO
import com.example.artesaniasaleo.data.model.DetallePedidoDTO
import com.example.artesaniasaleo.data.model.DireccionDTO
import com.example.artesaniasaleo.data.model.ImagenDTO
import com.example.artesaniasaleo.data.model.PedidoDTO
import com.example.artesaniasaleo.data.model.ProductoDTO
import com.example.artesaniasaleo.data.model.UsuarioDTO
import com.example.artesaniasaleo.data.remote.aDetalles
import com.example.artesaniasaleo.data.remote.aDireccion
import com.example.artesaniasaleo.data.remote.aImagenes
import com.example.artesaniasaleo.data.remote.aPedido
import com.example.artesaniasaleo.data.remote.aPerfil
import com.example.artesaniasaleo.data.remote.aProducto
import com.example.artesaniasaleo.data.remote.aUsuario
import com.example.artesaniasaleo.data.remote.etiquetaDeEstado
import com.example.artesaniasaleo.data.remote.formatearRut
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

// Guía 15: pruebas de las conversiones entre los DTO del backend y las entidades de Room.
// Aquí están las diferencias entre los dos lados (nombres/nombre, depto/departamento, estados, RUT):
// si el backend cambia un formato, estas pruebas avisan antes de que falle una pantalla.
class MapeosApiTest : StringSpec({

    val usuarioDto = UsuarioDTO(
        id = 2, correo = "ana@mail.com", rol = "cliente", estado = "activo",
        rut = "12345678-5", nombres = "Ana", apellido = "Pérez", telefono = "",
        direcciones = listOf(DireccionDTO(7, "Región Metropolitana", "Ñuñoa", "Av. Irarrázaval", "1234", ""))
    )

    "el usuario del backend se guarda sin contraseña" {
        val usuario = usuarioDto.aUsuario()
        usuario.id shouldBe 2
        usuario.rol shouldBe "cliente"
        usuario.contrasenia shouldBe ""
    }

    "el perfil convierte nombres en nombre y le pone puntos al RUT" {
        val perfil = usuarioDto.aPerfil()!!
        perfil.usuarioId shouldBe 2
        perfil.nombre shouldBe "Ana"
        perfil.rut shouldBe "12.345.678-5"
        perfil.telefono shouldBe null // el teléfono vacío queda como "sin teléfono"
    }

    "un usuario sin datos personales no tiene perfil ni dirección" {
        val sinPerfil = usuarioDto.copy(rut = null, nombres = null, apellido = null, direcciones = emptyList())
        sinPerfil.aPerfil() shouldBe null
        sinPerfil.aDireccion() shouldBe null
    }

    "la dirección convierte depto en departamento" {
        val direccion = usuarioDto.aDireccion()!!
        direccion.usuarioId shouldBe 2
        direccion.comuna shouldBe "Ñuñoa"
        direccion.departamento shouldBe null
    }

    "formatearRut agrupa de a tres dígitos" {
        formatearRut("12345678-5") shouldBe "12.345.678-5"
        formatearRut("9876543-K") shouldBe "9.876.543-K"
        formatearRut("12.345.678-5") shouldBe "12.345.678-5" // si ya trae puntos, queda igual
    }

    "el producto toma el id de su categoría y la ruta de sus fotos" {
        val dto = ProductoDTO(
            id = 1, categoria = CategoriaDTO(3, "Madera"), titulo = "Tabla para picar", descripcion = null,
            precio = 14500, stock = 2, estado = "activo",
            imagenes = listOf(ImagenDTO(10, "/imagenes/producto_6.jpg", 0))
        )
        val producto = dto.aProducto()
        producto.categoriaId shouldBe 3
        producto.descripcion shouldBe ""
        dto.aImagenes().map { it.url } shouldContainExactly listOf("/imagenes/producto_6.jpg")
        dto.aImagenes().first().productoId shouldBe 1
    }

    "el estado del backend se guarda con la etiqueta que usa la app" {
        etiquetaDeEstado("CONFIRMACION_PAGO") shouldBe "Confirmación de pago"
        etiquetaDeEstado("EN_PREPARACION") shouldBe "En preparación"
        etiquetaDeEstado("ENVIADO") shouldBe "Enviado"
    }

    "el pedido suma las líneas repetidas del mismo producto" {
        val dto = PedidoDTO(
            id = 5, usuarioId = 2, fecha = "2026-11-16T12:30:45", estado = "ENVIADO", total = 23700,
            detalles = listOf(
                DetallePedidoDTO(1, productoId = 2, titulo = "Taza esmaltada", cantidad = 1, precioUnitario = 7900, subtotal = 7900),
                DetallePedidoDTO(2, productoId = 2, titulo = "Taza esmaltada", cantidad = 2, precioUnitario = 7900, subtotal = 15800)
            )
        )
        dto.aPedido().estado shouldBe "Enviado"
        val detalles = dto.aDetalles()
        detalles.size shouldBe 1
        detalles.first().pedidoId shouldBe 5
        detalles.first().cantidad shouldBe 3
    }
})
