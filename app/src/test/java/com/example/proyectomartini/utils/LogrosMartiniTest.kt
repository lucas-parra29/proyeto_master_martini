package com.example.proyectomartini.utils

import org.junit.Assert.*
import org.junit.Test

class LogrosMartiniTest {

    private val cursos = (1..4).associate {
        "curso-$it" to setOf(0, 1, 2)
    }

    private val todas = cursos.flatMap { (id, indices) ->
        indices.map { "$id:$it" }
    }.toSet()

    private fun progreso(n: Int): Set<String> =
        todas.take(n).toSet()

    private fun medalla(
        id: String,
        completadas: Set<String>
    ): MedallaMartini =
        LogrosMartini.calcular(cursos, completadas)
            .first { it.id == id }

    @Test
    fun existenSeisMedallas() {
        assertEquals(6,
            LogrosMartini.calcular(cursos, emptySet()).size)
    }

    @Test
    fun identificadoresUnicos() {
        val ids = LogrosMartini.calcular(cursos, emptySet())
            .map { it.id }
        assertEquals(6, ids.toSet().size)
    }

    @Test
    fun sinProgreso() {
        assertTrue(
            LogrosMartini.calcular(cursos, emptySet())
                .none { it.desbloqueada }
        )
    }

    @Test
    fun primerPasoBloqueado() {
        assertFalse(medalla("primer_paso", emptySet()).desbloqueada)
    }

    @Test
    fun primerPasoDesbloqueado() {
        assertTrue(medalla("primer_paso", progreso(1)).desbloqueada)
    }

    @Test
    fun aprendizConCuatro() {
        assertFalse(medalla("aprendiz", progreso(4)).desbloqueada)
    }

    @Test
    fun aprendizConCinco() {
        assertTrue(medalla("aprendiz", progreso(5)).desbloqueada)
    }

    @Test
    fun aprendizConSeis() {
        assertTrue(medalla("aprendiz", progreso(6)).desbloqueada)
    }

    @Test
    fun avanzadoConNueve() {
        assertFalse(medalla("avanzado", progreso(9)).desbloqueada)
    }

    @Test
    fun avanzadoConDiez() {
        assertTrue(medalla("avanzado", progreso(10)).desbloqueada)
    }

    @Test
    fun cursoIncompleto() {
        assertFalse(medalla("primer_curso", progreso(2)).desbloqueada)
    }

    @Test
    fun primerCursoCompleto() {
        assertTrue(medalla("primer_curso", progreso(3)).desbloqueada)
    }

    @Test
    fun expertoConDosCursos() {
        assertFalse(medalla("experto", progreso(6)).desbloqueada)
    }

    @Test
    fun expertoConTresCursos() {
        assertTrue(medalla("experto", progreso(9)).desbloqueada)
    }

    @Test
    fun maestroConCursoPendiente() {
        assertFalse(medalla("maestro", progreso(11)).desbloqueada)
    }

    @Test
    fun maestroConTodosLosCursos() {
        assertTrue(medalla("maestro", todas).desbloqueada)
    }

    @Test
    fun todasLasMedallasDesbloqueadas() {
        assertTrue(
            LogrosMartini.calcular(cursos, todas)
                .all { it.desbloqueada }
        )
    }

    @Test
    fun ignorarLeccionInexistente() {
        assertEquals(0,
            medalla("primer_paso", setOf("curso-1:99")).actual)
    }

    @Test
    fun ignorarCursoInexistente() {
        assertEquals(0,
            medalla("primer_paso", setOf("falso:0")).actual)
    }

    @Test
    fun ignorarDuplicados() {
        val repetidas = listOf(
            "curso-1:0", "curso-1:0"
        ).toSet()
        assertEquals(1, medalla("primer_paso", repetidas).actual)
    }

    @Test
    fun catalogoVacio() {
        assertTrue(
            LogrosMartini.calcular(emptyMap(), todas)
                .none { it.desbloqueada }
        )
    }

    @Test
    fun cursoSinLeccionesNoCuenta() {
        val resultado = LogrosMartini.calcular(
            mapOf("vacio" to emptySet<Int>()),
            emptySet()
        )
        assertTrue(resultado.none { it.desbloqueada })
    }

    @Test
    fun avanceParcial() {
        assertEquals(
            0.4f,
            medalla("aprendiz", progreso(2)).avance,
            0.001f
        )
    }

    @Test
    fun avanceNoSuperaCienPorCiento() {
        assertEquals(
            1f,
            medalla("primer_paso", todas).avance,
            0.001f
        )
    }
}