package com.example.artesaniasaleo.data.model

import com.google.gson.annotations.SerializedName

// GET /categoria. Al crear o renombrar se envía solo el nombre (el id lo pone el backend)
data class CategoriaDTO(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nombre") val nombre: String
)

// GET /producto: el producto llega con su categoría y sus fotos
data class ProductoDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("categoria") val categoria: CategoriaDTO,
    @SerializedName("titulo") val titulo: String,
    @SerializedName("descripcion") val descripcion: String?,
    @SerializedName("precio") val precio: Int,
    @SerializedName("stock") val stock: Int,
    @SerializedName("estado") val estado: String, // "activo" o "inactivo"
    @SerializedName("imagenes") val imagenes: List<ImagenDTO>?
)

// url es una ruta dentro del backend, por ejemplo "/imagenes/abc.jpg"
data class ImagenDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("url") val url: String,
    @SerializedName("orden") val orden: Int
)

// POST y PUT /producto: lo que envía el admin. La categoría va como id y las fotos
// como las rutas que devolvió POST /imagen
data class ProductoEnvioDTO(
    @SerializedName("categoriaId") val categoriaId: Int,
    @SerializedName("titulo") val titulo: String,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("precio") val precio: Int,
    @SerializedName("stock") val stock: Int,
    @SerializedName("estado") val estado: String,
    @SerializedName("imagenes") val imagenes: List<String>
)
