package com.example.artesaniasaleo.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.artesaniasaleo.data.remote.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL

// Muestra la foto de una artesanía (Guía 13: componente de imagen reutilizable).
// Sirve para fotos guardadas por la app (ruta de archivo) y para fotos recién elegidas
// de la galería o la cámara (Uri). Si no hay imagen, muestra el degradado del mockup.
@Composable
fun ImagenArtesania(
    imagen: Uri?,
    modifier: Modifier = Modifier,
    descripcion: String? = null
) {
    val contexto = LocalContext.current
    // Cargar una foto demora: se hace fuera del hilo principal y la pantalla se redibuja al terminar
    // Si la foto ya se cargó antes, se toma de la memoria (no se vuelve a descargar al hacer scroll)
    val bitmap by produceState<ImageBitmap?>(initialValue = imagen?.let { fotosEnMemoria.get(it.toString()) }, imagen) {
        value = imagen?.let { uri ->
            fotosEnMemoria.get(uri.toString())
                ?: withContext(Dispatchers.IO) { cargarImagen(contexto, uri) }?.also { fotosEnMemoria.put(uri.toString(), it) }
        }
    }
    val actual = bitmap
    if (actual != null) {
        Image(
            bitmap = actual,
            contentDescription = descripcion,
            contentScale = ContentScale.Crop, // llena el espacio recortando los bordes
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(
                Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))
            )
        )
    }
}

// Las fotos guardadas en la BD se convierten a Uri para mostrarlas. Hay dos tipos:
// - "android.resource://..." → foto de los datos semilla, viene dentro del APK (res/drawable-nodpi)
// - "/data/.../files/productos/x.jpg" → foto que el admin agregó (archivo copiado por ProductoRepository)
fun rutaAUri(ruta: String?): Uri? = when {
    ruta == null -> null
    // Unidad 3: foto guardada en el backend. En la BD está su ruta ("/imagenes/abc.jpg")
    // y aquí se le antepone la URL del servidor: http://10.0.2.2:8080/imagenes/abc.jpg
    ruta.startsWith("/imagenes/") -> Uri.parse(RetrofitInstance.urlBase.trimEnd('/') + ruta)
    ruta.startsWith("http") -> Uri.parse(ruta)
    ruta.startsWith("android.resource://") -> Uri.parse(ruta)
    else -> Uri.fromFile(File(ruta))
}

// Últimas fotos cargadas, para no leerlas ni descargarlas de nuevo en cada recomposición.
// LruCache guarda hasta 24 y descarta la que lleva más tiempo sin usarse
private val fotosEnMemoria = LruCache<String, ImageBitmap>(24)

// Lee la imagen reducida (las fotos de cámara pueden pesar varios MB y llenar la memoria).
// Una foto del backend (http) se descarga; las demás se leen del celular con contentResolver
private fun cargarImagen(contexto: Context, uri: Uri, ladoMaximo: Int = 800): ImageBitmap? = try {
    val esRemota = uri.scheme == "http" || uri.scheme == "https"
    val entrada = if (esRemota) URL(uri.toString()).openStream() else contexto.contentResolver.openInputStream(uri)
    // Se leen los bytes una sola vez (una foto remota no se descarga dos veces)
    val bytes = entrada?.use { it.readBytes() }
    if (bytes == null) {
        null
    } else {
        val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, medidas)
        var escala = 1
        while (medidas.outWidth / escala > ladoMaximo || medidas.outHeight / escala > ladoMaximo) escala *= 2
        val opciones = BitmapFactory.Options().apply { inSampleSize = escala }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opciones)?.asImageBitmap()
    }
} catch (e: Exception) {
    null // si el archivo no existe o no se puede leer o descargar, se muestra el degradado
}
