package com.example.artesaniasaleo.data.model

import com.google.gson.annotations.SerializedName

// POST /pedido (CU-20): la app envía solo qué productos y cuántos.
// El precio, el total y el usuario los pone el backend (el usuario sale del token)
data class CompraDTO(
    @SerializedName("items") val items: List<ItemCompraDTO>
)

data class ItemCompraDTO(
    @SerializedName("productoId") val productoId: Int,
    @SerializedName("cantidad") val cantidad: Int
)

// PUT /pedido/{id}/estado: CONFIRMACION_PAGO, EN_PREPARACION o ENVIADO
data class EstadoDTO(
    @SerializedName("estado") val estado: String
)

// Un pedido como lo devuelve el backend
data class PedidoDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("usuarioId") val usuarioId: Int,
    @SerializedName("fecha") val fecha: String,   // texto ISO: "2026-11-16T12:30:45.123"
    @SerializedName("estado") val estado: String, // nombre del enum EstadoPedido
    @SerializedName("total") val total: Int,
    @SerializedName("detalles") val detalles: List<DetallePedidoDTO>?
)

data class DetallePedidoDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("productoId") val productoId: Int,
    @SerializedName("titulo") val titulo: String,
    @SerializedName("cantidad") val cantidad: Int,
    @SerializedName("precioUnitario") val precioUnitario: Int,
    @SerializedName("subtotal") val subtotal: Int
)
