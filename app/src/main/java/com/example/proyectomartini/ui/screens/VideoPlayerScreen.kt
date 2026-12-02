
package com.example.proyectomartini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.proyectomartini.data.local.FavoritoEntity
import com.example.proyectomartini.ui.theme.*
import com.example.proyectomartini.viewmodel.FavoritosViewModel

@Composable
fun VideoPlayerScreen(
    videoId: String,
    titulo: String,
    onBackClick: () -> Unit,
    onReceta: (String) -> Unit = {},
    onCurso: (String) -> Unit = {},
    favoritosViewModel: FavoritosViewModel = viewModel()
) {

    val context = LocalContext.current

    val tutorial = tutorialesMartini.find {
        it.id == videoId
    }

    val favoritos by favoritosViewModel
        .titulosFavoritos.collectAsState()

    val prefs = remember(context) {
        preferenciasVideos(context)
    }

    var avance by remember(videoId) {
        mutableIntStateOf(
            prefs.getInt("local_$videoId", 0)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Marfil)
            .verticalScroll(rememberScrollState())
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp)
                .background(VerdePino)
        ) {

            tutorial?.let {

                PortadaMartini(
                    it.categoria,
                    Modifier
                        .fillMaxHeight()
                        .width(160.dp)
                        .align(Alignment.CenterEnd)
                )
            }

            AccionCircular(
                Icons.Default.ArrowBack,
                "Volver",
                onBackClick,
                Modifier.padding(6.dp)
            )

            Text(
                "Videos técnicos",
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
                color = Blanco,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (tutorial == null) {

                Text(
                    "Este video no está disponible en el catálogo."
                )

                Button(onClick = onBackClick) {
                    Text("Volver")
                }

            } else {

                Text(
                    tutorial.titulo,
                    style = MaterialTheme.typography.headlineMedium,
                    color = VerdePino,
                    fontWeight = FontWeight.Bold
                )

                IndicadorEditorial(
                    Icons.Default.BarChart,
                    "Video técnico"
                )

                if (avance > 0) {
                    EtiquetaMartini(
                        "Continúa donde lo dejaste"
                    )
                }

                EtiquetaMartini(
                    "Video MP4 · Reproducción dentro de la aplicación"
                )

                // NUEVO REPRODUCTOR MEDIA3 EXOPLAYER

                ReproductorOficial(
                    videoId = tutorial.id,
                    prefs = prefs,
                    onProgress = {
                        avance = it
                    },
                    onCompleted = {
                        avance = 0
                    }
                )

                Text(
                    tutorial.objetivo,
                    style = MaterialTheme.typography.bodyLarge,
                    color = GrisTexto
                )

                val guardado = tutorial.titulo in favoritos

                OutlinedButton(
                    onClick = {
                        favoritosViewModel.alternar(
                            FavoritoEntity(
                                tutorial.titulo,
                                "VIDEO",
                                "Video MP4",
                                "Básico"
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Text(
                        if (guardado)
                            "Quitar de favoritos"
                        else
                            "Guardar video"
                    )
                }

                SeccionMartini("Producto relacionado") {

                    CatalogoInsumoFoto(
                        tutorial.categoria,
                        Modifier
                            .fillMaxWidth()
                            .height(94.dp)
                    )

                    Text(
                        tutorial.producto,
                        style = MaterialTheme.typography.bodyLarge,
                        color = VerdePino
                    )
                }

                val recetas = recetasMartini
                    .filter {
                        it.categoria == tutorial.categoria
                    }
                    .take(2)

                val curso = cursosMartini.firstOrNull {
                    it.categoria == tutorial.categoria
                }

                if (recetas.isNotEmpty() || curso != null) {

                    SeccionMartini("Sigue aprendiendo") {

                        recetas.forEach { receta ->

                            OutlinedButton(
                                onClick = {
                                    onReceta(receta.id)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(receta.titulo)
                            }
                        }

                        curso?.let {

                            OutlinedButton(
                                onClick = {
                                    onCurso(it.id)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(it.titulo)
                            }
                        }
                    }
                }

                SeccionMartini("Guía de la técnica") {

                    tutorial.pasos.forEachIndexed { index, paso ->

                        Text(
                            "${index + 1}. $paso",
                            style = MaterialTheme.typography.bodyLarge,
                            color = GrisTexto
                        )
                    }
                }

                Text(
                    "Consulta el video para observar el proceso de preparación. " +
                            "Para cantidades y especificaciones técnicas, " +
                            "revisa la ficha correspondiente del producto.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisTexto
                )
            }
        }
    }
}
