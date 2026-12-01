package com.example.proyectomartini.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectomartini.ui.theme.VerdePino

@Composable
internal fun CocinaGuiada(
    receta: RecetaMartini,
    ingredientes: List<String>
) {
    var abierto by rememberSaveable(receta.id) {
        mutableStateOf(false)
    }

    var paso by rememberSaveable(receta.id) {
        mutableStateOf(0)
    }

    var verIngredientes by rememberSaveable(receta.id) {
        mutableStateOf(false)
    }

    val total = receta.pasos.size

    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Modo cocina guiado",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = VerdePino
            )

            if (!abierto) {
                Button(
                    enabled = total > 0,
                    onClick = {
                        paso = 0
                        abierto = true
                    }
                ) {
                    Text("Comenzar a cocinar")
                }
            } else {
                TextButton(onClick = { abierto = false }) {
                    Text("Salir del modo cocina")
                }

                if (paso >= total) {
                    Text(
                        "Preparacion completada",
                        fontSize = 24.sp,
                        color = VerdePino,
                        fontWeight = FontWeight.Bold
                    )

                    Text("$total de $total pasos completados")

                    Button(onClick = { paso = 0 }) {
                        Text("Volver a comenzar")
                    }
                } else {
                    Text(
                        "Paso ${paso + 1} de $total",
                        fontWeight = FontWeight.Bold
                    )

                    LinearProgressIndicator(
                        progress = {
                            paso.toFloat() / total
                        },
                        modifier = Modifier.fillMaxWidth(),
                        color = VerdePino
                    )

                    Text(
                        receta.pasos[paso],
                        fontSize = 20.sp
                    )

                    TextButton(
                        onClick = {
                            verIngredientes = !verIngredientes
                        }
                    ) {
                        Text(
                            if (verIngredientes)
                                "Ocultar ingredientes"
                            else "Ver ingredientes"
                        )
                    }

                    if (verIngredientes) {
                        ingredientes.forEach {
                            Text("- $it")
                        }
                    }

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            enabled = paso > 0,
                            onClick = { paso-- }
                        ) {
                            Text("Anterior")
                        }

                        Button(onClick = { paso++ }) {
                            Text(
                                if (paso == total - 1)
                                    "Finalizar"
                                else "Siguiente"
                            )
                        }
                    }
                }
            }
        }
    }
}