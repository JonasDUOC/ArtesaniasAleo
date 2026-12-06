package com.example.artesaniasaleo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artesaniasaleo.model.EstadoSesion
import com.example.artesaniasaleo.repository.EstadisticaRepository
import com.example.artesaniasaleo.repository.SincronizacionRepository
import com.example.artesaniasaleo.repository.UsuarioRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Fuente única de verdad de la sesión para toda la app: quién está conectado y si es admin.
// Vive mientras vive la Activity (se crea en AppNavegacion, fuera del NavHost).
class SesionViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val sincronizacionRepository: SincronizacionRepository,
    private val estadisticaRepository: EstadisticaRepository
) : ViewModel() {

    // Unidad 3: mientras haya una sesión, se traen los datos del backend a Room cada cierto tiempo.
    // Así el cliente ve los cambios de stock y de estado de sus pedidos, y la administradora
    // recibe los pedidos nuevos (aviso de pago confirmado), aunque se hayan hecho desde otro celular.
    init {
        viewModelScope.launch {
            // collectLatest: si cambia el usuario (login, logout), se cancela el ciclo anterior y parte otro
            usuarioRepository.usuarioIdSesion.distinctUntilChanged().collectLatest { usuarioId ->
                if (usuarioId != null) {
                    while (true) {
                        sincronizar()
                        delay(INTERVALO_SINCRONIZACION) // delay no bloquea: suspende la corrutina
                    }
                }
            }
        }
    }

    // Una visita por cada vez que se abre la app (este ViewModel se crea una sola vez, no al rotar)
    init {
        viewModelScope.launch {
            try {
                estadisticaRepository.registrarVisita()
            } catch (e: Exception) {
                // Sin conexión: esa visita no se cuenta
            }
        }
    }

    private suspend fun sincronizar() {
        try {
            sincronizacionRepository.sincronizarTodo()
        } catch (e: Exception) {
            // Sin conexión o backend apagado: la app sigue mostrando la copia guardada en Room
            // y lo vuelve a intentar en el próximo ciclo
        }
    }

    // usuarioActual = DataStore (id) + Room (usuario). Cada vez que cambia el id guardado
    // o el usuario en la BD (ej.: el admin le cambia el rol), llega un valor nuevo.
    val estado: StateFlow<EstadoSesion> = usuarioRepository.usuarioActual
        .map { usuario ->
            if (usuario == null || usuario.estado == "bloqueado") EstadoSesion.SinSesion
            else EstadoSesion.Activa(usuarioId = usuario.id, esAdmin = usuario.rol == "admin")
        }
        // stateIn convierte el Flow de Room en un StateFlow que la pantalla puede observar.
        // Valor inicial Verificando: aún no se lee DataStore.
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EstadoSesion.Verificando
        )

    fun cerrarSesion() {
        viewModelScope.launch { usuarioRepository.cerrarSesion() }
    }

    companion object {
        const val INTERVALO_SINCRONIZACION = 30_000L // milisegundos
    }
}
