package com.example.proyectomartini.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectomartini.ui.theme.*
import com.example.proyectomartini.utils.CostosReceta
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AjustePorciones(
    base: String,
    objetivo: String,
    cambiarBase: (String) -> Unit,
    cambiarObjetivo: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Ajustar porciones",
                color = VerdePino,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Indica cuantas porciones rinde la receta original."
            )

            CampoNumerico(
                "Porciones originales",
                base,
                KeyboardType.Number,
                cambiarBase
            )

            CampoNumerico(
                "Porciones deseadas",
                objetivo,
                KeyboardType.Number,
                cambiarObjetivo
            )

            val b = base.toIntOrNull()
            val o = objetivo.toIntOrNull()

            if (b != null && o != null &&
                b in 1..1000 && o in 1..1000
            ) {
                Text(
                    "Cantidades ajustadas para $o porciones.",
                    color = VerdePino
                )
            } else {
                Text(
                    "Ingresa cantidades entre 1 y 1000.",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun CalculadoraReceta(porciones: Int?) {
    var insumos by rememberSaveable { mutableStateOf("") }
    var otros by rememberSaveable { mutableStateOf("") }
    var margen by rememberSaveable { mutableStateOf("30") }

    val formato = remember {
        NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("es-CL")
        ).apply {
            maximumFractionDigits = 0
        }
    }

    val resultado = porciones?.let {
        CostosReceta.calcular(insumos, otros, margen, it)
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Calculadora de costos",
                color = VerdePino,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Ingresa los costos del lote completo " +
                    "en pesos chilenos, sin separador de miles."
            )

            Text(
                "Porciones: ${porciones ?: "-"}",
                fontWeight = FontWeight.Bold
            )

            CampoNumerico(
                "Costo de ingredientes",
                insumos,
                KeyboardType.Decimal
            ) { insumos = it }

            CampoNumerico(
                "Energia, envases y otros gastos",
                otros,
                KeyboardType.Decimal
            ) { otros = it }

            CampoNumerico(
                "Margen de venta (%)",
                margen,
                KeyboardType.Decimal
            ) { margen = it }

            if (resultado != null) {
                HorizontalDivider()

                Text(
                    "Costo total: " +
                        formato.format(resultado.lote)
                )

                Text(
                    "Costo por porcion: " +
                        formato.format(resultado.porcion)
                )

                Text(
                    "Precio sugerido por porcion: " +
                        formato.format(resultado.precio),
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = VerdePino
                )

                val ganancia = resultado.precio
                    .multiply(porciones!!.toBigDecimal())
                    .subtract(resultado.lote)

                Text(
                    "Ganancia total estimada: " +
                        formato.format(ganancia)
                )
            } else if (insumos.isNotBlank()) {
                Text(
                    "Revisa los costos, las porciones y el margen. " +
                        "El margen debe ser inferior a 100%.",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun CampoNumerico(
    titulo: String,
    valor: String,
    tipo: KeyboardType,
    editar: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = {
            if (it.length <= 12) editar(it)
        },
        label = { Text(titulo) },
        keyboardOptions = KeyboardOptions(
            keyboardType = tipo
        ),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}