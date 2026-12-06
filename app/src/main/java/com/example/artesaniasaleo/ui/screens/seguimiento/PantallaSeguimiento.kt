package com.example.artesaniasaleo.ui.screens.seguimiento

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.artesaniasaleo.model.EstadoPedido
import com.example.artesaniasaleo.model.PEDIDOS_DEMO
import com.example.artesaniasaleo.model.PedidoUi
import com.example.artesaniasaleo.ui.components.BarraSuperior
import com.example.artesaniasaleo.ui.components.Etiqueta
import com.example.artesaniasaleo.ui.components.FilaLista
import com.example.artesaniasaleo.ui.components.TonoEtiqueta
import com.example.artesaniasaleo.ui.components.formatearPrecio
import com.example.artesaniasaleo.ui.theme.ArtesaniasAleoTheme

// Lista de pedidos del cliente con su estado
@Composable
fun PantallaSeguimiento(
    pedidos: List<PedidoUi>,
    onPedidoClick: (Int) -> Unit,
    onInicio: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior(titulo = "Seguimiento", esPantallaRaiz = true, onIconoIzquierdo = onInicio, onMenu = onMenu) }
    ) { espacioBarra ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(espacioBarra)
                .padding(horizontal = 16.dp)
        ) {
            if (pedidos.isEmpty()) {
                Text(
                    "No tienes pedidos realizados.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            pedidos.forEach { pedido ->
                FilaLista(texto = "Pedido #${pedido.id}", onClick = { onPedidoClick(pedido.id) }) {
                    Etiqueta(pedido.estado.etiqueta, tono = tonoDe(pedido.estado))
                }
            }
        }
    }
}

// Detalle del pedido: los 3 estados como puntos y el resumen de productos
@Composable
fun PantallaPedido(
    pedido: PedidoUi,
    onVolver: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior(titulo = "Pedido #${pedido.id}", esPantallaRaiz = false, onIconoIzquierdo = onVolver, onMenu = onMenu) }
    ) { espacioBarra ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(espacioBarra)
                .padding(16.dp)
        ) {
            LineaEstados(pedido.estado)
            Text(
                text = pedido.lineas.joinToString { "${it.nombre} x${it.cantidad}" } +
                        " — Total ${formatearPrecio(pedido.total)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Mismos colores de etiqueta que el mockup según el estado
private fun tonoDe(estado: EstadoPedido) = when (estado) {
    EstadoPedido.CONFIRMACION_PAGO -> TonoEtiqueta.Fuerte
    EstadoPedido.EN_PREPARACION -> TonoEtiqueta.Suave
    EstadoPedido.ENVIADO -> TonoEtiqueta.Exito
}

// Estados anteriores en verde salvia, el actual en terracota y los siguientes en gris.
// Animación: al entrar los puntos parten grises y se rellenan; el actual crece (Guía 12)
@Composable
private fun LineaEstados(actual: EstadoPedido) {
    var listo by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { listo = true }
    val colorLinea = MaterialTheme.colorScheme.outline
    val cantidad = EstadoPedido.entries.size

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .drawBehind {
                // Línea que une el centro del primer punto con el del último
                val y = 8.dp.toPx()
                drawLine(
                    color = colorLinea,
                    start = Offset(size.width / (2 * cantidad), y),
                    end = Offset(size.width * (1 - 1f / (2 * cantidad)), y),
                    strokeWidth = 2.dp.toPx()
                )
            },
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        EstadoPedido.entries.forEach { estado ->
            val colorFinal = when {
                !listo -> MaterialTheme.colorScheme.outline
                estado.ordinal < actual.ordinal -> MaterialTheme.colorScheme.secondary
                estado == actual -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outline
            }
            val color by animateColorAsState(colorFinal, tween(600), label = "colorEstado")
            val tamano by animateDpAsState(
                targetValue = if (listo && estado == actual) 16.dp else 10.dp,
                animationSpec = tween(600),
                label = "tamanoEstado"
            )
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.height(16.dp), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(tamano)
                            .background(color, CircleShape)
                    )
                }
                Text(
                    estado.etiqueta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Preview(name = "Seguimiento", showBackground = true)
@Composable
private fun VistaSeguimiento() {
    ArtesaniasAleoTheme {
        PantallaSeguimiento(pedidos = PEDIDOS_DEMO, onPedidoClick = {}, onInicio = {}, onMenu = {})
    }
}

@Preview(name = "Pedido", showBackground = true)
@Composable
private fun VistaPedido() {
    ArtesaniasAleoTheme {
        PantallaPedido(pedido = PEDIDOS_DEMO[1], onVolver = {}, onMenu = {})
    }
}
