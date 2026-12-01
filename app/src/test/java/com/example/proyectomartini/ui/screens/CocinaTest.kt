package com.example.proyectomartini.ui.screens

import com.example.proyectomartini.notifications.CuentaCocina
import org.junit.Assert.*
import org.junit.Test

class CocinaTest {

    @Test
    fun cincoMinutos() {
        assertEquals(300000L, duracionCocina("5", "0")!!)
    }

    @Test
    fun treintaSegundos() {
        assertEquals(30000L, duracionCocina("0", "30")!!)
    }

    @Test
    fun minutosYSegundos() {
        assertEquals(90000L, duracionCocina("1", "30")!!)
    }

    @Test
    fun duracionMinima() {
        assertEquals(1000L, duracionCocina("0", "1")!!)
    }

    @Test
    fun duracionMaxima() {
        assertEquals(43259000L, duracionCocina("720", "59")!!)
    }

    @Test
    fun rechazarDuracionCero() {
        assertNull(duracionCocina("0", "0"))
    }

    @Test
    fun rechazarMinutosNegativos() {
        assertNull(duracionCocina("-1", "0"))
    }

    @Test
    fun rechazarSegundosNegativos() {
        assertNull(duracionCocina("1", "-1"))
    }

    @Test
    fun rechazarSesentaSegundos() {
        assertNull(duracionCocina("1", "60"))
    }

    @Test
    fun rechazarExcesoMinutos() {
        assertNull(duracionCocina("721", "0"))
    }

    @Test
    fun rechazarTexto() {
        assertNull(duracionCocina("abc", "0"))
    }

    @Test
    fun rechazarCampoVacio() {
        assertNull(duracionCocina("", "10"))
    }

    @Test
    fun formatoCincoMinutos() {
        assertEquals("05:00", formatoTemporizador(300000))
    }

    @Test
    fun formatoTreintaSegundos() {
        assertEquals("00:30", formatoTemporizador(30000))
    }

    @Test
    fun formatoTiempoAgotado() {
        assertEquals("00:00", formatoTemporizador(0))
    }

    @Test
    fun formatoRedondeoSuperior() {
        assertEquals("00:02", formatoTemporizador(1001))
    }

    @Test
    fun tiempoRestanteActivo() {
        val estado = CuentaCocina(fin = 10000L)
        assertEquals(6000L, estado.restante(4000L))
    }

    @Test
    fun tiempoRestantePausado() {
        val estado = CuentaCocina(pausa = 5000L)
        assertEquals(5000L, estado.restante(10000L))
    }

    @Test
    fun tiempoRestanteAgotado() {
        val estado = CuentaCocina(fin = 10000L)
        assertEquals(0L, estado.restante(15000L))
    }

    @Test
    fun temporizadorCancelado() {
        val estado = CuentaCocina()
        assertEquals(0L, estado.restante(10000L))
        assertFalse(estado.terminado)
    }
}