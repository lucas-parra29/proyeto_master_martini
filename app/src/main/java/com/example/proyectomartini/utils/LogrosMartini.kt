package com.example.proyectomartini.utils

data class MedallaMartini(
    val id: String,
    val icono: String,
    val nombre: String,
    val descripcion: String,
    val actual: Int,
    val objetivo: Int
) {
    val desbloqueada: Boolean
        get() = objetivo > 0 && actual >= objetivo

    val avance: Float
        get() = if (objetivo > 0)
            (actual.toFloat() / objetivo).coerceIn(0f, 1f)
        else 0f
}

object LogrosMartini {

    fun calcular(
        cursos: Map<String, Set<Int>>,
        progreso: Set<String>
    ): List<MedallaMartini> {

        val cursosValidos = cursos.filterValues {
            it.isNotEmpty()
        }

        val leccionesValidas = cursosValidos.flatMap {
            (curso, indices) ->
            indices.map { "$curso:$it" }
        }.toSet()

        val leccionesCompletadas =
            progreso.intersect(leccionesValidas).size

        val cursosCompletados = cursosValidos.count {
            (curso, indices) ->
            indices.all { "$curso:$it" in progreso }
        }

        return listOf(
            MedallaMartini(
                "primer_paso", "🌱", "Primer paso",
                "Completa 1 lección",
                leccionesCompletadas, 1
            ),
            MedallaMartini(
                "aprendiz", "📚", "Aprendiz dedicado",
                "Completa 5 lecciones",
                leccionesCompletadas, 5
            ),
            MedallaMartini(
                "avanzado", "⭐", "Aprendiz avanzado",
                "Completa 10 lecciones",
                leccionesCompletadas, 10
            ),
            MedallaMartini(
                "primer_curso", "🥉", "Primer curso",
                "Completa 1 curso",
                cursosCompletados, 1
            ),
            MedallaMartini(
                "experto", "🥈", "Experto en formación",
                "Completa 3 cursos",
                cursosCompletados, 3
            ),
            MedallaMartini(
                "maestro", "🏆", "Maestro Martini",
                "Completa todos los cursos",
                cursosCompletados, cursosValidos.size
            )
        )
    }
}