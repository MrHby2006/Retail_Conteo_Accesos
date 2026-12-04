package com.example.rentail_conteo.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Fechas {
    fun ahora(): String = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())

    fun hoy(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun manana(): String {
        val calendario = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 1) }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendario.time)
    }

    fun sumarDias(fecha: String, dias: Int): String {
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val calendario = Calendar.getInstance().apply {
            time = formato.parse(fecha) ?: Date()
            add(Calendar.DAY_OF_MONTH, dias)
        }
        return formato.format(calendario.time)
    }

    fun lunesDeLaSemana(semanasDesdeHoy: Int): String {
        val calendario = Calendar.getInstance()
        val diasDesdeLunes = (calendario.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val lunesDeEstaSemana = sumarDias(hoy(), -diasDesdeLunes)
        return sumarDias(lunesDeEstaSemana, 7 * semanasDesdeHoy)
    }

    fun diasDeLaSemana(lunes: String): List<String> = (0..6).map { sumarDias(lunes, it) }

    fun enMinutos(minutos: Int): String {
        val calendario = Calendar.getInstance().apply { add(Calendar.MINUTE, minutos) }
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(calendario.time)
    }

    fun edad(fechaNacimiento: String): Int {
        val hoy = hoy()
        val anios = hoy.take(4).toInt() - fechaNacimiento.take(4).toInt()
        return if (hoy.drop(5) < fechaNacimiento.drop(5)) anios - 1 else anios
    }

    fun haceAnios(anios: Int): String {
        val calendario = Calendar.getInstance().apply { add(Calendar.YEAR, -anios) }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendario.time)
    }

    fun legible(fecha: String): String = "${fecha.substring(8, 10)}/${fecha.substring(5, 7)}/${fecha.take(4)}"

    fun hora(fechaHora: String): String = fechaHora.drop(11).take(5)

    fun aMillisLocal(fechaHora: String): Long =
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse(fechaHora)?.time ?: 0L

    private fun formatoUtc() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun aMillisUtc(fecha: String): Long = formatoUtc().parse(fecha)?.time ?: 0L

    fun desdeMillisUtc(millis: Long): String = formatoUtc().format(Date(millis))

    fun mesDe(fecha: String): String = fecha.take(7)

    fun sumarMeses(mes: String, meses: Int): String {
        val formato = SimpleDateFormat("yyyy-MM", Locale.US)
        val calendario = Calendar.getInstance().apply {
            time = formato.parse(mes) ?: Date()
            add(Calendar.MONTH, meses)
        }
        return formato.format(calendario.time)
    }

    fun nombreMes(mes: String): String {
        val fecha = SimpleDateFormat("yyyy-MM", Locale.US).parse(mes) ?: return mes
        val nombre = SimpleDateFormat("MMMM yyyy", Locale("es", "CL")).format(fecha)
        return nombre.replaceFirstChar { it.uppercase() }
    }

    fun celdasDelMes(mes: String): List<String?> {
        val primerDia = "$mes-01"
        val calendario = Calendar.getInstance().apply {
            time = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(primerDia) ?: Date()
        }
        val huecosAntes = (calendario.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val diasDelMes = calendario.getActualMaximum(Calendar.DAY_OF_MONTH)
        val dias = (0 until diasDelMes).map { sumarDias(primerDia, it) }
        val celdas = List(huecosAntes) { null } + dias
        return celdas + List((7 - celdas.size % 7) % 7) { null }
    }

    fun diaCorto(fecha: String): String {
        val dia = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(fecha) ?: return fecha
        val nombre = SimpleDateFormat("EEE", Locale("es", "CL")).format(dia).replace(".", "")
        return "${nombre.replaceFirstChar { it.uppercase() }} ${fecha.substring(8, 10)}/${fecha.substring(5, 7)}"
    }
}
