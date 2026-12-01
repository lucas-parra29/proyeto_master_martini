package com.example.proyectomartini.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectomartini.ui.theme.*
import com.example.proyectomartini.utils.LogrosMartini

@Composable
fun MedallasScreen(
    cursos: List<CursoMartini>,
    progreso: Set<String>
) {
    var expandido by rememberSaveable {
        mutableStateOf(false)
    }

    val medallas = remember(cursos, progreso) {
        LogrosMartini.calcular(
            cursos.associate { curso ->
                curso.id to curso.lecciones.map {
                    it.indice
                }.toSet()
            },
            progreso
        )
    }

    val desbloqueadas = medallas.count {
        it.desbloqueada
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "🏆 Medallas y logros",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = VerdePino
            )

            Text(
                text = "$desbloqueadas de ${medallas.size} medallas desbloqueadas",
                color = GrisTexto
            )

            LinearProgressIndicator(
                progress = {
                    desbloqueadas.toFloat() / medallas.size
                },
                modifier = Modifier.fillMaxWidth(),
                color = VerdePino
            )

            OutlinedButton(
                onClick = { expandido = !expandido },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (expandido) "Ocultar medallas"
                    else "Ver mis medallas",
                    color = VerdePino
                )
            }

            if (expandido) {
                medallas.forEach { medalla ->

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = medalla.icono,
                            fontSize = 30.sp
                        )

                        Spacer(Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement =
                                Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = medalla.nombre,
                                fontWeight = FontWeight.Bold,
                                color = VerdePino
                            )

                            Text(
                                text = medalla.descripcion,
                                fontSize = 13.sp,
                                color = GrisTexto
                            )

                            LinearProgressIndicator(
                                progress = { medalla.avance },
                                modifier = Modifier.fillMaxWidth(),
                                color = VerdePino
                            )

                            Text(
                                text = if (medalla.desbloqueada)
                                    "✓ Desbloqueada"
                                else
                                    "🔒 ${medalla.actual.coerceAtMost(medalla.objetivo)}/${medalla.objetivo}",
                                fontSize = 12.sp,
                                color = if (medalla.desbloqueada)
                                    VerdePino else GrisTexto
                            )
                        }
                    }
                }
            }
        }
    }
}