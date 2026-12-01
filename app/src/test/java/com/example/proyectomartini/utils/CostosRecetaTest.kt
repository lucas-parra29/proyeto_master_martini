package com.example.proyectomartini.utils

import org.junit.Assert.*
import org.junit.Test

class CostosRecetaTest {

    // AJUSTE DE PORCIONES

    @Test
    fun duplicarCantidad() {
        assertEquals(
            "1000 g de harina",
            CostosReceta.escalar("500 g de harina", 10, 20)
        )
    }

    @Test
    fun reducirCantidadMitad() {
        assertEquals(
            "250 g de harina",
            CostosReceta.escalar("500 g de harina", 10, 5)
        )
    }

    @Test
    fun triplicarCantidad() {
        assertEquals(
            "300 ml de leche",
            CostosReceta.escalar("100 ml de leche", 10, 30)
        )
    }

    @Test
    fun cantidadDecimalComa() {
        assertEquals(
            "3 kg de harina",
            CostosReceta.escalar("1,5 kg de harina", 10, 20)
        )
    }

    @Test
    fun cantidadDecimalPunto() {
        assertEquals(
            "3 kg de harina",
            CostosReceta.escalar("1.5 kg de harina", 10, 20)
        )
    }

    @Test
    fun ingredienteSinCantidad() {
        assertEquals(
            "Sal a gusto",
            CostosReceta.escalar("Sal a gusto", 10, 20)
        )
    }

    @Test
    fun mismasPorciones() {
        assertEquals(
            "500 g de harina",
            CostosReceta.escalar("500 g de harina", 10, 10)
        )
    }

    @Test
    fun redondearCantidad() {
        assertEquals(
            "0,33 g de sal",
            CostosReceta.escalar("1 g de sal", 3, 1)
        )
    }

    @Test
    fun cantidadCero() {
        assertEquals(
            "0 g de harina",
            CostosReceta.escalar("0 g de harina", 10, 20)
        )
    }

    @Test
    fun conservarFraccionNoReconocida() {
        assertEquals(
            "1/2 taza de leche",
            CostosReceta.escalar("1/2 taza de leche", 10, 20)
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun baseInvalida() {
        CostosReceta.escalar("500 g de harina", 0, 20)
    }

    @Test(expected = IllegalArgumentException::class)
    fun objetivoInvalido() {
        CostosReceta.escalar("500 g de harina", 10, 0)
    }

    // CALCULADORA DE COSTOS

    @Test
    fun costoTotalCorrecto() {
        val r = CostosReceta.calcular("8000", "2000", "30", 10)!!
        assertEquals(10000.0, r.lote.toDouble(), 0.001)
    }

    @Test
    fun costoPorPorcionCorrecto() {
        val r = CostosReceta.calcular("8000", "2000", "30", 10)!!
        assertEquals(1000.0, r.porcion.toDouble(), 0.001)
    }

    @Test
    fun precioVentaCorrecto() {
        val r = CostosReceta.calcular("8000", "2000", "30", 10)!!
        assertEquals(1429.0, r.precio.toDouble(), 0.001)
    }

    @Test
    fun margenCero() {
        val r = CostosReceta.calcular("10000", "0", "0", 10)!!
        assertEquals(1000.0, r.precio.toDouble(), 0.001)
    }

    @Test
    fun margenCincuenta() {
        val r = CostosReceta.calcular("10000", "0", "50", 10)!!
        assertEquals(2000.0, r.precio.toDouble(), 0.001)
    }

    @Test
    fun gastosVacios() {
        val r = CostosReceta.calcular("10000", "", "0", 10)!!
        assertEquals(10000.0, r.lote.toDouble(), 0.001)
    }

    @Test
    fun costosDecimales() {
        val r = CostosReceta.calcular("100,50", "20,50", "0", 1)!!
        assertEquals(121.0, r.lote.toDouble(), 0.001)
    }

    @Test
    fun rechazarCostoNegativo() {
        assertNull(
            CostosReceta.calcular("-1000", "0", "30", 10)
        )
    }

    @Test
    fun rechazarMargenCien() {
        assertNull(
            CostosReceta.calcular("10000", "0", "100", 10)
        )
    }

    @Test
    fun rechazarMargenNegativo() {
        assertNull(
            CostosReceta.calcular("10000", "0", "-10", 10)
        )
    }

    @Test
    fun rechazarPorcionesCero() {
        assertNull(
            CostosReceta.calcular("10000", "0", "30", 0)
        )
    }

    @Test
    fun rechazarTextoInvalido() {
        assertNull(
            CostosReceta.calcular("abc", "0", "30", 10)
        )
    }
}