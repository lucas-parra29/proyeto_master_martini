
package com.example.proyectomartini.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun MiniaturaVideoLocal(
    videoId: String,
    modifier: Modifier = Modifier,
    mostrarIcono: Boolean = true,
    contentScale: ContentScale = ContentScale.Fit,
    mostrarProducto: Boolean = false
) {
    val context = LocalContext.current

    val recurso = remember(context, videoId, mostrarProducto) {
        val nombre = videoId.lowercase().replace("-", "_")

        val candidatos = if (mostrarProducto) {
            listOf("video_producto_$nombre")
        } else {
            listOf(
                "video_$nombre",
                "video_miniatura_$nombre"
            )
        }

        candidatos.firstNotNullOfOrNull { candidato ->
            context.resources.getIdentifier(
                candidato,
                "drawable",
                context.packageName
            ).takeIf { it != 0 }
        } ?: 0
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFE9DCC4)),
        contentAlignment = Alignment.Center
    ) {
        if (recurso != 0) {
            Image(
                painter = painterResource(recurso),
                contentDescription = "Miniatura de $videoId",
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale
            )
        }

        if (mostrarIcono) {
            Icon(
                imageVector = Icons.Default.PlayCircle,
                contentDescription = "Reproducir video",
                tint = Color.White,
                modifier = Modifier.size(35.dp)
            )
        }
    }
}
