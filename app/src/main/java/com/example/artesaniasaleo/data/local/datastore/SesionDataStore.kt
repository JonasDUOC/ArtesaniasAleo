package com.example.artesaniasaleo.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.sesionDataStore: DataStore<Preferences> by preferencesDataStore(name = "sesion")

class SesionDataStore(private val context: Context) {

    private object Claves {
        val USUARIO_ID = intPreferencesKey("usuario_id")
        // Unidad 3: el token JWT que entrega el backend al iniciar sesión
        val TOKEN = stringPreferencesKey("token")
    }

    // Lectura común: si el archivo no se puede leer, se sigue como si no hubiera sesión
    private val preferencias: Flow<Preferences> = context.sesionDataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }

    val usuarioId: Flow<Int?> = preferencias.map { it[Claves.USUARIO_ID] }

    val token: Flow<String?> = preferencias.map { it[Claves.TOKEN] }

    // El id dice QUIÉN inició sesión; el token es la "credencial" que el backend pide en cada petición
    suspend fun guardarSesion(id: Int, token: String) {
        context.sesionDataStore.edit { preferencias ->
            preferencias[Claves.USUARIO_ID] = id
            preferencias[Claves.TOKEN] = token
        }
    }

    suspend fun cerrarSesion() {
        context.sesionDataStore.edit { preferencias ->
            preferencias.remove(Claves.USUARIO_ID)
            preferencias.remove(Claves.TOKEN)
        }
    }

    // Valor del encabezado "Authorization" para las peticiones que exigen sesión.
    // first() toma el valor actual del Flow y deja de escuchar
    suspend fun autorizacion(): String {
        val guardado = token.first() ?: throw IllegalStateException("Tu sesión terminó. Inicia sesión otra vez")
        return "Bearer $guardado"
    }
}