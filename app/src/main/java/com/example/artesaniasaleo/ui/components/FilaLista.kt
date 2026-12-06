package com.example.artesaniasaleo.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Fila de lista del mockup: texto a la izquierda, algo a la derecha y línea inferior
@Composable
fun FilaLista(
    texto: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,           // null = la fila no se puede tocar
    derecha: @Composable () -> Unit = {}
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(texto, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            derecha()
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
    }
}

// Colores de la etiqueta en el mockup: terracota lleno, terracota claro y verde claro
enum class TonoEtiqueta { Fuerte, Suave, Exito }

// Etiqueta redondeada (badge del mockup), por ejemplo el estado de un pedido
@Composable
fun Etiqueta(texto: String, modifier: Modifier = Modifier, tono: TonoEtiqueta = TonoEtiqueta.Suave) {
    val colores = MaterialTheme.colorScheme
    val (fondo, letra) = when (tono) {
        TonoEtiqueta.Fuerte -> colores.primary to colores.onPrimary
        TonoEtiqueta.Suave -> colores.primaryContainer to colores.onPrimaryContainer
        TonoEtiqueta.Exito -> colores.secondaryContainer to colores.onSecondaryContainer
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = fondo
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelSmall,
            color = letra,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
