package com.example.rentail_conteo.model

data class HorarioUIState(
    val esProximaSemana: Boolean = false,
    val soloMisTurnos: Boolean = false,
    val diasSemana: List<String> = emptyList(),
    val turnos: List<Turno> = emptyList(),
    val error: String? = null
) {
    fun turnosDe(dia: String): List<Turno> =
        turnos.filter { it.fecha == dia }

    companion object {
        fun visibles(turnos: List<Turno>, idUsuario: Long, soloMisTurnos: Boolean): List<Turno> =
            if (soloMisTurnos) turnos.filter { it.idUsuario == idUsuario } else turnos
    }
}
