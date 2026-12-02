
package com.example.proyectomartini.ui.screens

import android.content.Context
import android.content.SharedPreferences

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

import com.example.proyectomartini.R
import com.example.proyectomartini.data.repository.AuthRepository
import com.example.proyectomartini.utils.IdentidadLocal

import kotlinx.coroutines.delay

internal fun preferenciasVideos(context: Context): SharedPreferences {
    return context.getSharedPreferences(
        "video_martini_" +
                IdentidadLocal.clave(
                    AuthRepository(context).correoSesion()
                ),
        Context.MODE_PRIVATE
    )
}

private fun recursoVideo(id: String): Int {
    return when (id) {
        "arroz_con_leche" -> R.raw.arroz_con_leche
        "crema_brocoli" -> R.raw.crema_brocoli
        "fetuccini_setas" -> R.raw.fetuccini_setas
        "gratin_papas" -> R.raw.gratin_papas
        "helado_avellana" -> R.raw.helado_avellana
        "helado_frutos_bosque" -> R.raw.helado_frutos_bosque
        "leche_asada" -> R.raw.leche_asada
        "lomo_strogonoff" -> R.raw.lomo_strogonoff
        "panna_cotta" -> R.raw.panna_cotta
        "pudin_chia" -> R.raw.pudin_chia
        "torta_chocolate_avellana" -> R.raw.torta_chocolate_avellana
        else -> 0
    }
}

internal fun marcarVideoVisto(
    prefs: SharedPreferences,
    id: String
) {
    val vistos = prefs.getStringSet(
        "videos_vistos",
        emptySet()
    )?.toMutableSet() ?: mutableSetOf()

    if (vistos.add(id)) {
        prefs.edit()
            .putStringSet("videos_vistos", vistos)
            .apply()
    }
}

private fun formatoTiempo(ms: Long): String {
    val segundos = (ms.coerceAtLeast(0L) / 1000L)
    return "%d:%02d".format(
        segundos / 60,
        segundos % 60
    )
}

@Composable
internal fun ReproductorOficial(
    videoId: String,
    prefs: SharedPreferences,
    onProgress: (Int) -> Unit = {},
    onCompleted: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    val rawId = recursoVideo(videoId)
    val clave = "local_$videoId"

    if (rawId == 0) {
        Text(
            "No se encontró el archivo de este video.",
            color = MaterialTheme.colorScheme.error
        )
        return
    }

    var listo by remember(videoId) {
        mutableStateOf(false)
    }

    var error by remember(videoId) {
        mutableStateOf<String?>(null)
    }

    var reproduciendo by remember(videoId) {
        mutableStateOf(false)
    }

    var duracion by remember(videoId) {
        mutableLongStateOf(0L)
    }

    var posicion by remember(videoId) {
        mutableLongStateOf(
            prefs.getInt(clave, 0).toLong()
        )
    }

    val player = remember(context, videoId) {
        ExoPlayer.Builder(context).build().apply {
            val uri = RawResourceDataSource.buildRawResourceUri(rawId)

            setMediaItem(MediaItem.fromUri(uri))

            playWhenReady = false

            seekTo(posicion)

            prepare()
        }
    }

    DisposableEffect(player, videoId) {

        val listener = object : Player.Listener {

            override fun onPlaybackStateChanged(state: Int) {

                listo = state == Player.STATE_READY ||
                        state == Player.STATE_ENDED

                if (state == Player.STATE_READY) {
                    duracion = player.duration
                        .takeIf { it != C.TIME_UNSET }
                        ?.coerceAtLeast(0L) ?: 0L
                }

                if (state == Player.STATE_ENDED) {
                    reproduciendo = false

                    prefs.edit()
                        .remove(clave)
                        .apply()

                    posicion = 0L
                    onProgress(0)
                    marcarVideoVisto(prefs, videoId)
                    onCompleted()
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                reproduciendo = isPlaying
            }

            override fun onPlayerError(
                playbackException: androidx.media3.common.PlaybackException
            ) {
                error = playbackException.message
                    ?: "No se pudo reproducir el video."

                reproduciendo = false
                listo = false
            }
        }

        player.addListener(listener)

        onDispose {
            posicion = player.currentPosition.coerceAtLeast(0L)

            prefs.edit()
                .putInt(clave, posicion.toInt())
                .apply()

            player.removeListener(listener)
            player.release()
        }
    }

    DisposableEffect(lifecycle, player) {

        val observer = LifecycleEventObserver { _, event ->

            if (event == Lifecycle.Event.ON_PAUSE) {

                posicion = player.currentPosition.coerceAtLeast(0L)

                prefs.edit()
                    .putInt(clave, posicion.toInt())
                    .apply()

                player.pause()
            }
        }

        lifecycle.addObserver(observer)

        onDispose {
            lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(player) {

        while (true) {

            posicion = player.currentPosition.coerceAtLeast(0L)

            reproduciendo = player.isPlaying

            if (duracion > 0L && posicion > 0L) {

                prefs.edit()
                    .putInt(clave, posicion.toInt())
                    .apply()

                onProgress(posicion.toInt())

                if (posicion >= 10_000L) {
                    marcarVideoVisto(prefs, videoId)
                }
            }

            delay(700)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(15.dp))
                .background(MaterialTheme.colorScheme.surface),

            factory = { ctx ->

                PlayerView(ctx).apply {

                    this.player = player

                    useController = false

                    resizeMode =
                        AspectRatioFrameLayout.RESIZE_MODE_FIT

                    setShowBuffering(
                        PlayerView.SHOW_BUFFERING_WHEN_PLAYING
                    )

                    setKeepContentOnPlayerReset(true)
                }
            },

            update = { view ->
                view.player = player
            }
        )

        if (error != null) {

            Text(
                error ?: "Error de reproducción",
                color = MaterialTheme.colorScheme.error
            )

            OutlinedButton(
                onClick = {
                    error = null
                    listo = false
                    player.prepare()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reintentar video")
            }

        } else if (!listo) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                "Preparando video...",
                style = MaterialTheme.typography.bodySmall
            )
        }

        Slider(
            value = posicion.toFloat().coerceIn(
                0f,
                duracion.coerceAtLeast(1L).toFloat()
            ),
            onValueChange = {
                posicion = it.toLong()
            },
            onValueChangeFinished = {
                player.seekTo(posicion.coerceIn(0L, duracion))
            },
            valueRange = 0f..duracion.coerceAtLeast(1L).toFloat(),
            enabled = listo && error == null && duracion > 0L,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formatoTiempo(posicion))
            Text(formatoTiempo(duracion))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            IconButton(
                onClick = {
                    player.seekTo(
                        (player.currentPosition - 10_000L)
                            .coerceAtLeast(0L)
                    )
                },
                enabled = listo && error == null
            ) {
                Icon(
                    Icons.Default.Replay10,
                    contentDescription = "Retroceder 10 segundos"
                )
            }

            FilledTonalButton(
                onClick = {
                    if (player.isPlaying) {
                        player.pause()
                    } else {
                        player.play()
                    }
                },
                enabled = listo && error == null
            ) {
                Icon(
                    if (reproduciendo)
                        Icons.Default.Pause
                    else
                        Icons.Default.PlayArrow,
                    contentDescription = null
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    if (reproduciendo) "Pausar"
                    else "Reproducir"
                )
            }

            IconButton(
                onClick = {
                    player.seekTo(
                        (player.currentPosition + 10_000L)
                            .coerceAtMost(duracion)
                    )
                },
                enabled = listo && error == null
            ) {
                Icon(
                    Icons.Default.Forward10,
                    contentDescription = "Avanzar 10 segundos"
                )
            }
        }

        OutlinedButton(
            onClick = {
                player.seekTo(0L)
                posicion = 0L
                player.play()
            },
            enabled = listo && error == null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                Icons.Default.Replay,
                contentDescription = null
            )

            Spacer(Modifier.width(8.dp))

            Text("Reproducir desde el inicio")
        }
    }
}
