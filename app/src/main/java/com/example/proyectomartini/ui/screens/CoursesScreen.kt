package com.example.proyectomartini.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalContext
import com.example.proyectomartini.data.remote.*
import com.example.proyectomartini.data.repository.AuthRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectomartini.ui.theme.*

data class LeccionMartini(
    val titulo: String,
    val descripcion: String,
    val indice: Int
)

data class CursoMartini(
    val id: String,
    val titulo: String,
    val categoria: String,
    val nivel: String,
    val descripcion: String,
    val lecciones: List<LeccionMartini>
)

@Composable
fun CoursesScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val auth = remember { AuthRepository(context) }
    val api = remember { RetrofitClient.crear { auth.obtenerToken() }.create(MartiniApi::class.java) }
    val scope = rememberCoroutineScope()
    var cursosMartini by remember { mutableStateOf<List<CursoMartini>>(emptyList()) }
    var progreso by remember { mutableStateOf<Set<String>>(emptySet()) }
    var error by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    var recarga by remember { mutableIntStateOf(0) }
    LaunchedEffect(recarga) {
        ocupado = true
        error = null
        try {
            val catalogo = api.cursos()
            progreso = api.progreso().lecciones
            cursosMartini = catalogo.map { c -> CursoMartini(c.id, c.titulo, c.categoria, nivelVisible(c.nivel), c.descripcion, c.lecciones.map { LeccionMartini(it.titulo, it.descripcion, it.indice) }) }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { error = "No se pudieron cargar los cursos. Reintenta." }
        finally { ocupado = false }
    }
    var cursoSeleccionado by remember {
        mutableStateOf<CursoMartini?>(null)
    }

    var leccionSeleccionada by remember {
        mutableStateOf<LeccionMartini?>(null)
    }

    fun volver() {
        when {
            leccionSeleccionada != null -> leccionSeleccionada = null
            cursoSeleccionado != null -> cursoSeleccionado = null
            else -> onBackClick()
        }
    }

    BackHandler {
        volver()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NieveBrillante)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VerdePino)
                .padding(16.dp)
        ) {
            TextButton(onClick = { volver() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        leccionSeleccionada != null -> "Volver al curso"
                        cursoSeleccionado != null -> "Volver a Cursos"
                        else -> "Volver a Inicio"
                    },
                    color = Color.White
                )
            }

            Text(
                text = leccionSeleccionada?.titulo
                    ?: cursoSeleccionado?.titulo
                    ?: "Cursos Master Martini",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            if (cursoSeleccionado == null) {
                Text(
                    "Aprende con nuestras lecciones",
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        if (ocupado) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = { recarga++ }) { Text("Reintentar") } }
        when {
            leccionSeleccionada != null -> {
                val leccion = leccionSeleccionada!!

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Text(
                        text = leccion.titulo,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdePino
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = leccion.descripcion,
                        fontSize = 16.sp,
                        lineHeight = 25.sp,
                        color = GrisTexto
                    )

                    Spacer(Modifier.height(25.dp))

                    val clave = "${cursoSeleccionado!!.id}:${leccion.indice}"
                    Button(enabled = !ocupado && clave !in progreso, onClick = {
                        scope.launch {
                            ocupado = true
                            error = null
                            try { progreso = api.progreso(ProgresoDto(setOf(clave))).lecciones }
                            catch (e: CancellationException) { throw e }
                            catch (e: Exception) { error = "No se pudo guardar el progreso." }
                            finally { ocupado = false }
                        }
                    }) { Text(if (clave in progreso) "Lección completada" else "Marcar como completada") }
                    Button(
                        onClick = {
                            leccionSeleccionada = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdePino
                        )
                    ) {
                        Text("Volver al curso")
                    }
                }
            }

            cursoSeleccionado != null -> {
                val curso = cursoSeleccionado!!

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = curso.descripcion,
                            fontSize = 15.sp,
                            color = GrisTexto
                        )

                        Spacer(Modifier.height(16.dp))

                        Text(
                            text = "Lecciones",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerdePino
                        )
                    }

                    items(curso.lecciones) { leccion ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    leccionSeleccionada = leccion
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Blanco
                            )
                        ) {
                            Text(
                                text = leccion.titulo + if ("${curso.id}:${leccion.indice}" in progreso) " ✓" else "",
                                modifier = Modifier.padding(18.dp),
                                fontWeight = FontWeight.Bold,
                                color = VerdePino
                            )
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!ocupado && error == null && cursosMartini.isNotEmpty()) {
                        item {
                            MedallasScreen(
                                cursos = cursosMartini,
                                progreso = progreso
                            )
                        }
                    }

                    items(cursosMartini) { curso ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    cursoSeleccionado = curso
                                },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Blanco
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = null,
                                    tint = VerdePino,
                                    modifier = Modifier.size(34.dp)
                                )

                                Spacer(Modifier.width(14.dp))

                                Column {
                                    Text(
                                        text = curso.titulo,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VerdePino
                                    )

                                    Spacer(Modifier.height(5.dp))

                                    Text(
                                        text = "${curso.categoria} • ${curso.nivel}",
                                        fontSize = 13.sp,
                                        color = GrisTexto
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        text = curso.descripcion,
                                        fontSize = 13.sp,
                                        color = GrisTexto
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        text = "${curso.lecciones.count { "${curso.id}:${it.indice}" in progreso }}/${curso.lecciones.size} lecciones • Ver curso",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VerdePino
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
