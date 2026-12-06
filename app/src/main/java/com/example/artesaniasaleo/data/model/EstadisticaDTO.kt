package com.example.artesaniasaleo.data.model

import com.google.gson.annotations.SerializedName

// GET /estadistica: un día del resumen. fecha llega como "2026-12-03"
data class EstadisticaDTO(
    @SerializedName("fecha") val fecha: String,
    @SerializedName("ventas") val ventas: Int,
    @SerializedName("visitas") val visitas: Int
)
