package com.example.artesaniasaleo.repository

import com.example.artesaniasaleo.data.local.datastore.SesionDataStore
import com.example.artesaniasaleo.data.model.EstadisticaDTO
import com.example.artesaniasaleo.data.remote.ApiService
import com.example.artesaniasaleo.data.remote.pedir
import com.example.artesaniasaleo.data.remote.pedirDatos
import kotlinx.coroutines.flow.first

// Resumen del administrador. No se copia a Room: es un reporte que solo tiene sentido actualizado
class EstadisticaRepository(
    private val api: ApiService,
    private val sesionDataStore: SesionDataStore,
    private val sincronizacion: SincronizacionRepository
) {

    suspend fun registrarVisita() {
        val token = sesionDataStore.token.first()
        pedir { api.registrarVisita(token?.let { "Bearer $it" }) }
    }

    suspend fun ultimosDias(): List<EstadisticaDTO> =
        pedirDatos { api.obtenerEstadisticas(sesionDataStore.autorizacion()) }

    // Después de restaurar se actualiza Room: los pedidos borrados desaparecen y vuelve el stock
    suspend fun restaurarDemo() {
        pedir { api.restaurarDemo(sesionDataStore.autorizacion()) }
        sincronizacion.sincronizarCatalogo()
        sincronizacion.sincronizarPedidos()
    }
}
