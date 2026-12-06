package com.example.artesaniasaleo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.artesaniasaleo.ui.theme.ArtesaniasAleoTheme
import com.example.artesaniasaleo.ui.theme.FuenteTitulos
import java.text.NumberFormat
import java.util.Locale

// Tarjeta del catálogo: imagen, botón de favorito, nombre y precio
@Composable
fun TarjetaProducto(
    nombre: String,
    precio: Int,
    esFavorito: Boolean,
    onClick: () -> Unit,
    onFavoritoClick: () -> Unit,
    modifier: Modifier = Modifier,
    imagenUrl: String? = null // ruta de la primera foto; null = degradado provisional
) {
    // Animación del corazón: rebota al marcarlo (spring) y cambia de color (animateColorAsState)
    val escalaCorazon by animateFloatAsState(
        targetValue = if (esFavorito) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "escalaCorazon"
    )
    val fondoCorazon by animateColorAsState(
        targetValue = if (esFavorito) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.9f),
        animationSpec = tween(300),
        label = "fondoCorazon"
    )
    val colorCorazon by animateColorAsState(
        targetValue = if (esFavorito) Color.White else MaterialTheme.colorScheme.primary,
        animationSpec = tween(300),
        label = "colorCorazon"
    )
    val tituloSerif = MaterialTheme.typography.bodyMedium.copy(fontFamily = FuenteTitulos, fontWeight = FontWeight.Bold)

    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium, // definido en Shape.kt
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface // tarjeta blanca con borde, como el mockup
        )
    ) {
        Box {
            // Foto del producto; sin foto, el degradado terracota a salvia del mockup
            ImagenArtesania(
                imagen = rutaAUri(imagenUrl),
                descripcion = nombre,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )
            IconButton(
                onClick = onFavoritoClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(32.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = fondoCorazon
                )
            ) {
                Icon(
                    imageVector = if (esFavorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (esFavorito) "Quitar de favoritos" else "Agregar a favoritos",
                    tint = colorCorazon,
                    modifier = Modifier.size(18.dp).scale(escalaCorazon)
                )
            }
        }
        Text(
            text = nombre,
            style = tituloSerif,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp)
        )
        Text(
            text = formatearPrecio(precio),
            style = tituloSerif,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 12.dp)
        )
    }
}

// Formato de pesos chilenos: 12990 -> "$12.990"
fun formatearPrecio(precio: Int): String =
    "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(precio)

@Preview(name = "Tarjetas", showBackground = true, widthDp = 360)
@Composable
private fun VistaTarjetas() {
    ArtesaniasAleoTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TarjetaProducto(
                    nombre = "Cuenco de cerámica",
                    precio = 12990,
                    esFavorito = false,
                    onClick = {},
                    onFavoritoClick = {},
                    modifier = Modifier.weight(1f)
                )
                TarjetaProducto(
                    nombre = "Tapiz de lana tejido a mano",
                    precio = 34500,
                    esFavorito = true,
                    onClick = {},
                    onFavoritoClick = {},
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}