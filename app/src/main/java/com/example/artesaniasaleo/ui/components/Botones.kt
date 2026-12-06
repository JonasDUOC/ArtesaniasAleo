package com.example.artesaniasaleo.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.artesaniasaleo.ui.theme.ArtesaniasAleoTheme

// Animación: el botón se encoge un poco mientras se presiona
@Composable
private fun escalaAlPresionar(interaccion: MutableInteractionSource): Float {
    val presionado by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (presionado) 0.97f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "escalaBoton"
    )
    return escala
}

// Botón principal del mockup: relleno terracota, texto blanco, ancho completo, forma de píldora
@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true
) {
    val interaccion = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp).scale(escalaAlPresionar(interaccion)),
        enabled = habilitado,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            disabledContainerColor = MaterialTheme.colorScheme.outline,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        interactionSource = interaccion
    ) {
        Text(texto, fontWeight = FontWeight.SemiBold)
    }
}

// Botón secundario del mockup: fondo transparente, borde y texto terracota
@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true
) {
    val primario = MaterialTheme.colorScheme.primary
    // Deshabilitado: el borde se atenúa, como la opacidad 0.4 del mockup
    val colorBorde = if (habilitado) primario else primario.copy(alpha = 0.4f)

    val interaccion = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp).scale(escalaAlPresionar(interaccion)),
        enabled = habilitado,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, colorBorde),
        interactionSource = interaccion
    ) {
        Text(texto, fontWeight = FontWeight.SemiBold)
    }
}

@Preview(name = "Botones", showBackground = true)
@Composable
private fun VistaBotones() {
    ArtesaniasAleoTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BotonPrincipal(texto = "Iniciar sesión", onClick = {})
                BotonSecundario(texto = "Crear cuenta", onClick = {})
                BotonPrincipal(texto = "Guardar cambios", onClick = {}, habilitado = false)
            }
        }
    }
}