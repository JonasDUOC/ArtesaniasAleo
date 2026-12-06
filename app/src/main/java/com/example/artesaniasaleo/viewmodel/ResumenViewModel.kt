package com.example.artesaniasaleo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artesaniasaleo.model.DiaResumen
import com.example.artesaniasaleo.model.ResumenEstado
import com.example.artesaniasaleo.repository.EstadisticaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// CU-40: resumen del administrador
class ResumenViewModel(
    private val estadisticaRepository: EstadisticaRepository
) : ViewModel() {

    private val _estado = MutableStateFlow<ResumenEstado>(ResumenEstado.Cargando)
    val estado: StateFlow<ResumenEstado> = _estado.asStateFlow()

    // Mensaje para un Toast; null = nada que mostrar
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun mensajeMostrado() {
        _mensaje.value = null
    }

    fun cargar() {
        viewModelScope.launch { traerDias() }
    }

    fun restaurarDemo() {
        viewModelScope.launch {
            _mensaje.value = try {
                estadisticaRepository.restaurarDemo()
                "Datos de demostración restaurados"
            } catch (e: Exception) {
                e.message ?: "No se pudo restaurar"
            }
            traerDias()
        }
    }

    private suspend fun traerDias() {
        _estado.value = try {
            val dias = estadisticaRepository.ultimosDias().map {
                // "2026-12-03" -> "03/12"
                DiaResumen(it.fecha.substring(8, 10) + "/" + it.fecha.substring(5, 7), it.ventas, it.visitas)
            }
            ResumenEstado.Exito(dias)
        } catch (e: Exception) {
            ResumenEstado.Error(e.message ?: "No se pudo cargar el resumen")
        }
    }
}
