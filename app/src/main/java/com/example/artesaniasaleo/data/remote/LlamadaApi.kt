package com.example.artesaniasaleo.data.remote

import com.example.artesaniasaleo.data.model.RespuestaDTO
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import retrofit2.HttpException
import java.io.IOException

// Error de una llamada al backend, con el mensaje listo para mostrar al usuario.
// codigo = código HTTP (401 sin sesión, 403 sin permiso, 404 no existe...); 0 si ni siquiera hubo conexión
class ApiException(mensaje: String, val codigo: Int = 0) : Exception(mensaje)

// Ejecuta una llamada de ApiService y traduce sus fallas (control de errores con try/catch):
// - HttpException: el backend respondió 4xx o 5xx. Su cuerpo trae {estado, mensaje, datos} y de ahí
//   se saca el mensaje del caso de uso ("Correo o contraseña incorrectos", "Stock insuficiente...")
// - IOException: no se pudo llegar al backend (sin wifi, servidor apagado, URL mal escrita)
// En ambos casos se lanza ApiException y el ViewModel la muestra como EstadoOperacion.Error
suspend fun <T> pedir(peticion: suspend () -> RespuestaDTO<T>): RespuestaDTO<T> {
    try {
        return peticion()
    } catch (e: HttpException) {
        throw ApiException(mensajeDeError(e), e.code())
    } catch (e: IOException) {
        throw ApiException("No se pudo conectar con el servidor. Revisa la conexión e inténtalo de nuevo")
    }
}

// Igual que pedir(), pero devuelve directamente "datos" cuando la respuesta debe traerlos
suspend fun <T> pedirDatos(peticion: suspend () -> RespuestaDTO<T>): T {
    return pedir(peticion).datos ?: throw ApiException("El servidor no envió los datos esperados")
}

// Solo el campo "mensaje" de una respuesta de error
private data class ErrorDTO(@SerializedName("mensaje") val mensaje: String?)

private fun mensajeDeError(e: HttpException): String {
    val porDefecto = "El servidor respondió con un error (${e.code()})"
    return try {
        val cuerpo = e.response()?.errorBody()?.string()
        Gson().fromJson(cuerpo, ErrorDTO::class.java)?.mensaje ?: porDefecto
    } catch (ex: Exception) {
        porDefecto // el cuerpo no era JSON
    }
}
