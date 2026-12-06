package com.example.artesaniasaleo.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.artesaniasaleo.model.DiaResumen
import com.example.artesaniasaleo.model.ResumenEstado
import com.example.artesaniasaleo.ui.components.BarraSuperior
import com.example.artesaniasaleo.ui.components.Etiqueta
import com.example.artesaniasaleo.ui.components.FilaLista
import com.example.artesaniasaleo.ui.components.formatearPrecio
import com.example.artesaniasaleo.ui.theme.ArtesaniasAleoTheme

// Pantalla de inicio del administrador
@Composable
fun PantallaResumen(
    estado: ResumenEstado,
    pedidosPendientes: Int,
    onPendientes: () -> Unit,
    onRestaurar: () -> Unit,
    onInicio: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
    ventasHoy: Int? = null // total vendido hoy desde Room; null = no se muestra
) {
    var confirmarRestaurar by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior(titulo = "Resumen", esPantallaRaiz = true, onIconoIzquierdo = onInicio, onMenu = onMenu) }
    ) { espacioBarra ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(espacioBarra)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text("Últimos 7 días", style = MaterialTheme.typography.titleLarge)
            if (ventasHoy != null) {
                Text(
                    text = "Total vendido hoy: ${formatearPrecio(ventasHoy)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            when (estado) {
                ResumenEstado.Cargando -> CircularProgressIndicator(Modifier.padding(16.dp))
                is ResumenEstado.Error -> Text(
                    estado.mensaje,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
                is ResumenEstado.Exito -> {
                    val etiquetas = estado.dias.map { it.etiqueta }
                    GraficoBarras("Visitas por día", etiquetas, estado.dias.map { it.visitas })
                    GraficoBarras("Ventas por día (pedidos)", etiquetas, estado.dias.map { it.ventas })
                }
            }
            FilaLista(texto = "Pedidos pendientes", onClick = onPendientes) {
                Etiqueta("$pedidosPendientes")
            }
            TextButton(
                onClick = { confirmarRestaurar = true },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 24.dp)
            ) {
                Text("Restaurar datos de demostración", style = MaterialTheme.typography.bodySmall)
            }
        }
    }

    if (confirmarRestaurar) {
        AlertDialog(
            onDismissRequest = { confirmarRestaurar = false },
            text = { Text("Se borrarán TODOS los pedidos, se devolverá su stock y se reiniciarán las estadísticas. ¿Continuar?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarRestaurar = false
                    onRestaurar()
                }) { Text("Restaurar") }
            },
            dismissButton = { TextButton(onClick = { confirmarRestaurar = false }) { Text("Cancelar") } }
        )
    }
}

// Gráfico simple: cada día es una columna con su valor, una barra proporcional al mayor y la fecha
@Composable
private fun GraficoBarras(titulo: String, etiquetas: List<String>, valores: List<Int>) {
    val maximo = (valores.maxOrNull() ?: 0).coerceAtLeast(1) // evita dividir por 0
    Text(
        titulo,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        valores.forEachIndexed { indice, valor ->
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$valor", style = MaterialTheme.typography.labelSmall)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((60 * valor / maximo).dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                )
                Text(etiquetas[indice], style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Preview(name = "Resumen", showBackground = true)
@Composable
private fun VistaResumen() {
    ArtesaniasAleoTheme {
        PantallaResumen(
            estado = ResumenEstado.Exito(listOf(DiaResumen("02/12", 7, 35), DiaResumen("03/12", 0, 0))),
            pedidosPendientes = 1,
            onPendientes = {},
            onRestaurar = {},
            onInicio = {},
            onMenu = {}
        )
    }
}
