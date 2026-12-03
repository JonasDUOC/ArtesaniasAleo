package com.example.artesaniasaleo.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.artesaniasaleo.data.local.dao.ProductoDao
import com.example.artesaniasaleo.data.local.datastore.SesionDataStore
import com.example.artesaniasaleo.data.local.entity.Producto
import com.example.artesaniasaleo.data.local.relation.ProductoConImagenes
import com.example.artesaniasaleo.data.remote.ApiService
import com.example.artesaniasaleo.data.remote.aEnvio
import com.example.artesaniasaleo.data.remote.pedir
import com.example.artesaniasaleo.data.remote.pedirDatos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.IOException

// Unidad 3: el catálogo se LEE desde Room (copia local) y se ESCRIBE en el backend (CU-25 a CU-27).
// Las fotos ya no se copian a una carpeta del celular: se suben al backend (POST /imagen) para que
// se vean en todos los celulares. En Room queda solo su ruta ("/imagenes/abc.jpg").
class ProductoRepository(
    private val productoDao: ProductoDao,
    private val context: Context,
    private val sesionDataStore: SesionDataStore,
    private val api: ApiService,
    private val sincronizacion: SincronizacionRepository
) {

    fun observarCatalogo(): Flow<List<ProductoConImagenes>> = productoDao.observarActivos()

    fun observarPorCategoria(categoriaId: Int, ascendente: Boolean): Flow<List<ProductoConImagenes>> =
        productoDao.observarPorCategoria(categoriaId, ascendente)

    fun buscar(texto: String): Flow<List<ProductoConImagenes>> = productoDao.buscar(texto.trim())

    fun observarDetalle(productoId: Int): Flow<ProductoConImagenes?> = productoDao.observarPorId(productoId)

    fun observarTodosAdmin(): Flow<List<ProductoConImagenes>> = productoDao.observarTodosAdmin()

    // Flujo al crear: 1) se sube cada foto  2) se crea el producto con las rutas de esas fotos
    //                 3) se vuelve a traer el catálogo para que Room quede igual que el backend
    suspend fun crear(producto: Producto, imagenes: List<Uri>): Int {
        validar(producto, imagenes)
        val autorizacion = sesionDataStore.autorizacion()
        val rutas = imagenes.map { rutaEnServidor(it, autorizacion) }
        val creado = pedirDatos { api.crearProducto(autorizacion, producto.aEnvio(rutas)) }
        sincronizacion.sincronizarCatalogo()
        return creado.id
    }

    suspend fun actualizar(producto: Producto, imagenes: List<Uri>) {
        validar(producto, imagenes)
        val autorizacion = sesionDataStore.autorizacion()
        val rutas = imagenes.map { rutaEnServidor(it, autorizacion) }
        pedirDatos { api.actualizarProducto(autorizacion, producto.id, producto.aEnvio(rutas)) }
        sincronizacion.sincronizarCatalogo()
    }

    // El backend decide: si el producto ya se vendió queda inactivo; si no, se borra con sus fotos
    suspend fun eliminar(producto: Producto) {
        pedir { api.eliminarProducto(sesionDataStore.autorizacion(), producto.id) }
        sincronizacion.sincronizarCatalogo()
    }

    // Reactivar: el backend no tiene un endpoint solo para el estado, así que se envía
    // el producto completo (como está en Room) con estado "activo"
    suspend fun activar(productoId: Int) {
        val actual = productoDao.observarPorId(productoId).first()
            ?: throw IllegalStateException("El producto no existe")
        val rutas = actual.imagenes.sortedBy { it.orden }.map { it.url }
        pedirDatos {
            api.actualizarProducto(
                sesionDataStore.autorizacion(),
                productoId,
                actual.producto.copy(estado = "activo").aEnvio(rutas)
            )
        }
        sincronizacion.sincronizarCatalogo()
    }

    private fun validar(producto: Producto, imagenes: List<Uri>) {
        if (producto.titulo.isBlank()) {
            throw IllegalArgumentException("El título es obligatorio")
        }
        if (producto.precio <= 0) {
            throw IllegalArgumentException("El precio debe ser mayor a 0")
        }
        if (producto.stock < 0) {
            throw IllegalArgumentException("El stock no puede ser negativo")
        }
        if (imagenes.isEmpty()) {
            throw IllegalArgumentException("Agrega al menos una imagen")
        }
    }

    // Devuelve la ruta de la foto en el backend.
    // - Foto que ya está en el servidor (al editar llega como http://.../imagenes/abc.jpg): se conserva su ruta
    // - Foto nueva de la galería o la cámara: se sube con POST /imagen
    private suspend fun rutaEnServidor(uri: Uri, autorizacion: String): String {
        if (uri.scheme == "http" || uri.scheme == "https") {
            return uri.path ?: uri.toString()
        }
        // Leer y comprimir la foto demora: se hace fuera del hilo principal
        val bytes = withContext(Dispatchers.IO) { leerComoJpeg(uri) }
        // La foto viaja como archivo (multipart), en la parte "archivo" que espera el backend
        val parte = MultipartBody.Part.createFormData(
            "archivo",
            "foto.jpg",
            bytes.toRequestBody("image/jpeg".toMediaType())
        )
        return pedirDatos { api.subirImagen(autorizacion, parte) }
    }

    // Una foto de cámara pesa varios MB: se lee reducida y se guarda como JPG antes de enviarla
    // (el backend acepta JPG, PNG o WEBP de hasta 5 MB)
    private fun leerComoJpeg(uri: Uri, ladoMaximo: Int = 1600): ByteArray {
        val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, medidas) }
        var escala = 1
        while (medidas.outWidth / escala > ladoMaximo || medidas.outHeight / escala > ladoMaximo) escala *= 2
        val opciones = BitmapFactory.Options().apply { inSampleSize = escala }
        val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
            ?: throw IOException("No se pudo leer la imagen")
        val salida = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, salida)
        return salida.toByteArray()
    }
}
