
package com.example.proyectomartini.ui.screens

import android.media.MediaMetadataRetriever
import android.net.Uri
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MiniaturaVideoLocal(
    videoId: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val bitmap by produceState<android.graphics.Bitmap?>(
        initialValue = null,
        key1 = videoId
    ) {
        value = withContext(Dispatchers.IO) {
            val nombre = videoId.lowercase().replace("-", "_")

            val rawId = context.resources.getIdentifier(
                nombre,
                "raw",
                context.packageName
            )

            if (rawId == 0) {
                null
            } else {
                val retriever = MediaMetadataRetriever()

                try {
                    val uri = Uri.parse(
                        "android.resource://${context.packageName}/$rawId"
                    )

                    retriever.setDataSource(context, uri)

                    retriever.getFrameAtTime(
                        1_000_000L,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                    )
                } catch (_: Exception) {
                    null
                } finally {
                    retriever.release()
                }
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFE9DCC4)),
        contentAlignment = Alignment.Center
    ) {
        bitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = "Miniatura del video",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Icon(
            imageVector = Icons.Default.PlayCircle,
            contentDescription = "Reproducir video",
            tint = Color.White,
            modifier = Modifier.size(35.dp)
        )
    }
}
