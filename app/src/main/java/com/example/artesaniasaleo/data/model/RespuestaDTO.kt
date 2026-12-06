package com.example.artesaniasaleo.data.model

import com.google.gson.annotations.SerializedName

// Formato común de TODAS las respuestas del backend (RespuestaDTO de Spring Boot):
//   { "estado": "ok" | "error", "mensaje": "...", "datos": ... }
// T es el tipo de "datos": un usuario, una lista de productos, etc.
// @SerializedName: nombre del campo en el JSON. Gson llena la data class con él y, además,
// el nombre se conserva aunque el APK firmado (release) acorte los nombres del código.
data class RespuestaDTO<T>(
    @SerializedName("estado") val estado: String,
    @SerializedName("mensaje") val mensaje: String,
    @SerializedName("datos") val datos: T? // null cuando la respuesta no trae datos (ej.: eliminar)
)
