package com.example.artesaniasaleo.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.artesaniasaleo.data.local.database.AppDatabase
import com.example.artesaniasaleo.data.local.datastore.SesionDataStore
import com.example.artesaniasaleo.data.remote.RetrofitInstance
import com.example.artesaniasaleo.repository.CarritoRepository
import com.example.artesaniasaleo.repository.CategoriaRepository
import com.example.artesaniasaleo.repository.EstadisticaRepository
import com.example.artesaniasaleo.repository.FavoritoRepository
import com.example.artesaniasaleo.repository.PedidoRepository
import com.example.artesaniasaleo.repository.ProductoRepository
import com.example.artesaniasaleo.repository.SincronizacionRepository
import com.example.artesaniasaleo.repository.UsuarioRepository

// Crea los ViewModel con sus dependencias (sin Hilt).
// viewModel() sin Factory solo sabe crear ViewModel con constructor vacío;
// los nuestros necesitan un repository, así que esta clase sabe cómo armarlos.
class AppViewModelFactory(context: Context) : ViewModelProvider.Factory {

    // applicationContext vive lo mismo que la app; el de la Activity se destruye al rotar
    private val appContext = context.applicationContext

    // by lazy: se crean la primera vez que se usan y luego se reutiliza la misma instancia
    private val database by lazy { AppDatabase.getDatabase(appContext) }
    private val sesionDataStore by lazy { SesionDataStore(appContext) }

    // Unidad 3: el servicio de Retrofit (uno solo para toda la app) y el repository que copia
    // a Room lo que llega del backend. Los demás repository los reciben por constructor
    private val api by lazy { RetrofitInstance.api }
    private val sincronizacionRepository by lazy {
        SincronizacionRepository(api, sesionDataStore, database.sincronizacionDao())
    }

    private val estadisticaRepository by lazy {
        EstadisticaRepository(api, sesionDataStore, sincronizacionRepository)
    }
    private val usuarioRepository by lazy {
        UsuarioRepository(database.usuarioDao(), sesionDataStore, api, sincronizacionRepository)
    }
    private val categoriaRepository by lazy {
        CategoriaRepository(database.categoriaDao(), sesionDataStore, api, sincronizacionRepository)
    }
    // ProductoRepository necesita el contexto para leer las fotos elegidas antes de subirlas
    private val productoRepository by lazy {
        ProductoRepository(database.productoDao(), appContext, sesionDataStore, api, sincronizacionRepository)
    }
    private val favoritoRepository by lazy { FavoritoRepository(database.favoritoDao()) }
    private val carritoRepository by lazy { CarritoRepository(database.carritoDao()) }
    // PedidoRepository usa también UsuarioDao para revisar si hay tarjeta antes de comprar
    private val pedidoRepository by lazy {
        PedidoRepository(database.pedidoDao(), database.usuarioDao(), sesionDataStore, api, sincronizacionRepository)
    }

    // Android llama a create() cuando una pantalla pide un ViewModel con viewModel(factory = ...)
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(SesionViewModel::class.java) ->
                SesionViewModel(usuarioRepository, sincronizacionRepository, estadisticaRepository) as T
            modelClass.isAssignableFrom(ResumenViewModel::class.java) ->
                ResumenViewModel(estadisticaRepository) as T
            modelClass.isAssignableFrom(LoginViewModel::class.java) ->
                LoginViewModel(usuarioRepository) as T
            modelClass.isAssignableFrom(RegistroViewModel::class.java) ->
                RegistroViewModel(usuarioRepository) as T
            modelClass.isAssignableFrom(CatalogoViewModel::class.java) ->
                CatalogoViewModel(productoRepository, categoriaRepository, favoritoRepository, usuarioRepository) as T
            modelClass.isAssignableFrom(CarritoViewModel::class.java) ->
                CarritoViewModel(carritoRepository, pedidoRepository, usuarioRepository) as T
            modelClass.isAssignableFrom(PerfilViewModel::class.java) ->
                PerfilViewModel(usuarioRepository) as T
            modelClass.isAssignableFrom(PedidosViewModel::class.java) ->
                PedidosViewModel(pedidoRepository, usuarioRepository) as T
            modelClass.isAssignableFrom(AdminViewModel::class.java) ->
                AdminViewModel(categoriaRepository, productoRepository, usuarioRepository) as T
            modelClass.isAssignableFrom(RecuperarViewModel::class.java) ->
                RecuperarViewModel(usuarioRepository) as T
            else -> throw IllegalArgumentException(
                "ViewModel no registrado en AppViewModelFactory: ${modelClass.name}"
            )
        }
    }
}
