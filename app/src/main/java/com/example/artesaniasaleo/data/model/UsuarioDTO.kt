package com.example.artesaniasaleo.data.model

import com.google.gson.annotations.SerializedName

// DTO (Data Transfer Object): data class con la forma exacta del JSON que viaja entre la app y el backend.
// No son tablas de Room: cuando llegan, MapeosApi.kt las convierte a las entidades de data/local/entity.

// ----- Lo que ENVÍA la app -----

// POST /usuario/login
data class LoginDTO(
    @SerializedName("correo") val correo: String,
    @SerializedName("contrasena") val contrasena: String
)

// POST /usuario (CU-01 y CU-03)
data class RegistroDTO(
    @SerializedName("correo") val correo: String,
    @SerializedName("contrasena") val contrasena: String,
    @SerializedName("rut") val rut: String,
    @SerializedName("nombres") val nombres: String,
    @SerializedName("apellido") val apellido: String,
    @SerializedName("telefono") val telefono: String?,
    @SerializedName("region") val region: String,
    @SerializedName("comuna") val comuna: String,
    @SerializedName("calle") val calle: String,
    @SerializedName("numero") val numero: String,
    @SerializedName("depto") val depto: String?
)

// PUT /usuario/{id} (CU-09 y CU-10). Todo es opcional: Gson no envía los campos en null,
// y el backend cambia solo lo que llega
data class PerfilDTO(
    @SerializedName("correo") val correo: String? = null,
    @SerializedName("nombres") val nombres: String? = null,
    @SerializedName("apellido") val apellido: String? = null,
    @SerializedName("telefono") val telefono: String? = null,
    @SerializedName("region") val region: String? = null,
    @SerializedName("comuna") val comuna: String? = null,
    @SerializedName("calle") val calle: String? = null,
    @SerializedName("numero") val numero: String? = null,
    @SerializedName("depto") val depto: String? = null
)

// POST /usuario/recuperar (CU-07)
data class RecuperarDTO(
    @SerializedName("correo") val correo: String,
    @SerializedName("codigo") val codigo: String,
    @SerializedName("contrasena") val contrasena: String
)

// PUT /usuario/{id}/acceso (CU-39): cambiar rol o bloquear. Se envía solo el que cambia
data class AccesoDTO(
    @SerializedName("rol") val rol: String? = null,
    @SerializedName("estado") val estado: String? = null
)

// ----- Lo que RESPONDE el backend -----

// Respuesta del login: el token JWT y quién entró
data class SesionDTO(
    @SerializedName("token") val token: String,
    @SerializedName("usuarioId") val usuarioId: Int,
    @SerializedName("correo") val correo: String,
    @SerializedName("rol") val rol: String
)

// Un usuario con su perfil y sus direcciones (nunca trae la contraseña)
data class UsuarioDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("correo") val correo: String,
    @SerializedName("rol") val rol: String,       // "cliente" o "admin"
    @SerializedName("estado") val estado: String, // "activo" o "bloqueado"
    @SerializedName("rut") val rut: String?,
    @SerializedName("nombres") val nombres: String?,
    @SerializedName("apellido") val apellido: String?,
    @SerializedName("telefono") val telefono: String?,
    @SerializedName("direcciones") val direcciones: List<DireccionDTO>?
)

data class DireccionDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("region") val region: String,
    @SerializedName("comuna") val comuna: String,
    @SerializedName("calle") val calle: String,
    @SerializedName("numero") val numero: String,
    @SerializedName("depto") val depto: String?
)
