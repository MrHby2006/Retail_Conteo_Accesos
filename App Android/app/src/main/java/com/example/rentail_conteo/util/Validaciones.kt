package com.example.rentail_conteo.util

object Validaciones {
    private val FORMATO_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun esCorreo(texto: String): Boolean = FORMATO_CORREO.matches(texto)

    fun errores(vararg reglas: Pair<Boolean, String>): String? {
        val fallas = reglas.filter { it.first }.map { it.second }
        return if (fallas.isEmpty()) null else fallas.joinToString("\n")
    }
}
