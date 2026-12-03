package com.example.artesaniasaleo.model

// Un día del gráfico. etiqueta = "03/12"
data class DiaResumen(
    val etiqueta: String,
    val ventas: Int,
    val visitas: Int
)

// Estados de la carga del resumen
sealed class ResumenEstado {
    data object Cargando : ResumenEstado()
    data class Exito(val dias: List<DiaResumen>) : ResumenEstado()
    data class Error(val mensaje: String) : ResumenEstado()
}
