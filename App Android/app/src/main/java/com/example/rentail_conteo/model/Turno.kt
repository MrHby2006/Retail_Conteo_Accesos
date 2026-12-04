package com.example.rentail_conteo.model

import com.example.rentail_conteo.util.Fechas

data class Turno(
    val id: Long,
    val idUsuario: Long,
    val nombreTrabajador: String,
    val fecha: String,
    val franja: String,
    val puesto: String,
    val estado: String = ESTADO_PUBLICADO,
    val cambioPendiente: Boolean = false
) {
    fun puestoLegible(): String = if (puesto == PUESTO_CAJA) "Caja" else "Puerta $puesto"

    fun yaTermino(): Boolean =
        Fechas.aMillisLocal("$fecha ${Franjas.horaFin(franja)}") <= System.currentTimeMillis()

    fun yaEmpezo(): Boolean =
        Fechas.aMillisLocal("$fecha ${Franjas.horaInicio(franja)}") <= System.currentTimeMillis()

    val esBorrador: Boolean get() = estado == ESTADO_BORRADOR

    companion object {
        const val PUESTO_CAJA = "CAJA"
        const val ESTADO_BORRADOR = "BORRADOR"
        const val ESTADO_PUBLICADO = "PUBLICADO"
    }
}

object Franjas {
    const val APERTURA = "10:00"
    const val CIERRE = "21:00"
    const val CAMBIO = "15:30"
    const val MANANA = "Mañana"
    const val TARDE = "Tarde"

    val todas = listOf(MANANA, TARDE)

    fun tiendaAbierta(hora: String): Boolean = hora >= APERTURA && hora < CIERRE

    fun horario(franja: String): String = if (franja == "Mañana") "10:00 a 15:30" else "15:30 a 21:00"

    fun horaInicio(franja: String): String = horario(franja).substringBefore(" a ")

    fun horaFin(franja: String): String = horario(franja).substringAfter(" a ")

    fun siguiente(franja: String): String? = if (franja == "Mañana") "Tarde" else null
}

enum class EstadoDia { SIN_TURNOS, INCOMPLETO, COMPLETO }

data class TurnosUIState(
    val diasSemana: List<String> = emptyList(),
    val diasCalendario: List<String> = emptyList(),
    val mesVisible: String = "",
    val diaElegido: String = "",
    val trabajadores: List<Usuario> = emptyList(),
    val trabajadorElegido: Usuario? = null,
    val busquedaTrabajador: String = "",
    val soloDisponibles: Boolean = true,
    val franjaElegida: String? = null,
    val puestos: List<String> = emptyList(),
    val puestoElegido: String? = null,
    val turnos: List<Turno> = emptyList(),
    val turnoEnEdicion: Turno? = null,
    val errorTrabajador: String? = null,
    val errorFranja: String? = null,
    val errorPuesto: String? = null,
    val pidiendoPublicar: Boolean = false,
    val copiando: Boolean = false,
    val mensaje: String? = null
) {
    val hayDiaElegido: Boolean get() = diaElegido.isNotBlank()

    val esProximaSemana: Boolean get() = diaElegido in diasSemana

    val puedeAsignar: Boolean get() = hayDiaElegido && (esProximaSemana || turnoEnEdicion != null)

    val turnosSemana: List<Turno> get() = turnos.filter { it.fecha in diasSemana }

    val turnosDelDia: List<Turno>
        get() = turnos.filter { it.fecha == diaElegido }
            .sortedWith(compareBy({ Franjas.todas.indexOf(it.franja) }, { it.puesto }))

    val borradoresSemana: Int get() = turnosSemana.count { it.esBorrador }

    val diasCompletos: Int get() = if (puestos.isEmpty()) 0 else diasSemana.count { faltaEn(it).isEmpty() }

    val semanaCompleta: Boolean get() = diasSemana.isNotEmpty() && diasCompletos == diasSemana.size

    val diasVacios: List<String> get() = diasSemana.filter { dia -> turnos.none { it.fecha == dia } }

    val puedeCopiarDia: Boolean
        get() = esProximaSemana && puestos.isNotEmpty() && faltaEn(diaElegido).isEmpty() && diasVacios.isNotEmpty()

    val mesesDelCalendario: List<String> get() = diasCalendario.map { it.take(7) }.distinct()

    val trabajadoresFiltrados: List<Usuario>
        get() {
            val texto = busquedaTrabajador.trim().lowercase()
            val ocupados = if (soloDisponibles && franjaElegida != null) {
                turnosDelDia.filter { it.franja == franjaElegida && it.id != turnoEnEdicion?.id }.map { it.idUsuario }
            } else emptyList()
            return trabajadores.filter { trabajador ->
                (texto.isEmpty() || trabajador.nombre.lowercase().contains(texto) || trabajador.cargo.lowercase().contains(texto)) &&
                        (trabajador.id !in ocupados || trabajador.id == trabajadorElegido?.id)
            }
        }

    fun estadoDia(dia: String): EstadoDia = when {
        turnos.none { it.fecha == dia } -> EstadoDia.SIN_TURNOS
        puestos.isNotEmpty() && faltaEn(dia).isEmpty() -> EstadoDia.COMPLETO
        else -> EstadoDia.INCOMPLETO
    }

    fun faltaEn(dia: String): List<String> = Franjas.todas.flatMap { franja ->
        val turnosFranja = turnos.filter { it.fecha == dia && it.franja == franja }
        buildList {
            val faltan = puestos.filter { puesto -> turnosFranja.none { it.puesto == puesto } }
                .map { if (it == Turno.PUESTO_CAJA) "caja" else it }
            if (faltan.isNotEmpty()) add("${faltan.joinToString(", ")} en la ${franja.lowercase()}")
        }
    }
}
