package com.example.artesaniasaleo.repository

import com.example.artesaniasaleo.data.local.dao.CategoriaDao
import com.example.artesaniasaleo.data.local.datastore.SesionDataStore
import com.example.artesaniasaleo.data.local.entity.Categoria
import com.example.artesaniasaleo.data.model.CategoriaDTO
import com.example.artesaniasaleo.data.remote.ApiService
import com.example.artesaniasaleo.data.remote.pedir
import com.example.artesaniasaleo.data.remote.pedirDatos
import kotlinx.coroutines.flow.Flow

// Unidad 3: las categorías se crean, renombran y eliminan en el backend (CU-28 a CU-30).
// Después de cada cambio se vuelve a traer el catálogo para que Room quede igual que el servidor.
class CategoriaRepository(
    private val categoriaDao: CategoriaDao,
    private val sesionDataStore: SesionDataStore,
    private val api: ApiService,
    private val sincronizacion: SincronizacionRepository
) {

    // Lectura: desde Room (la pantalla se actualiza sola cuando la sincronización guarda cambios)
    fun observarTodas(): Flow<List<Categoria>> = categoriaDao.observarTodas()

    suspend fun crear(nombre: String): Int {
        val limpio = nombreValido(nombre)
        // El backend revisa que no exista otra categoría con ese nombre y asigna el id
        val creada = pedirDatos { api.crearCategoria(sesionDataStore.autorizacion(), CategoriaDTO(nombre = limpio)) }
        sincronizacion.sincronizarCatalogo()
        return creada.id
    }

    suspend fun renombrar(categoria: Categoria, nuevoNombre: String) {
        val limpio = nombreValido(nuevoNombre)
        pedirDatos {
            api.actualizarCategoria(sesionDataStore.autorizacion(), categoria.id, CategoriaDTO(categoria.id, limpio))
        }
        sincronizacion.sincronizarCatalogo()
    }

    // El backend no deja eliminar una categoría que todavía tiene productos
    suspend fun eliminar(categoria: Categoria) {
        pedir { api.eliminarCategoria(sesionDataStore.autorizacion(), categoria.id) }
        sincronizacion.sincronizarCatalogo()
    }

    // Validación rápida en la app: evita una petición que el backend rechazaría de todas formas
    private fun nombreValido(nombre: String): String {
        val limpio = nombre.trim()
        if (limpio.isBlank()) {
            throw IllegalArgumentException("El nombre de la categoría es obligatorio")
        }
        return limpio
    }
}
