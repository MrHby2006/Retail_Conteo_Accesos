package com.example.rentail_conteo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentail_conteo.data.TurnoRepository
import com.example.rentail_conteo.model.HorarioUIState
import com.example.rentail_conteo.util.Fechas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HorarioViewModel(
    private val idUsuario: Long = 0L,
    private val soloMisTurnos: Boolean = false,
    private val repositorio: TurnoRepository = TurnoRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HorarioUIState(soloMisTurnos = soloMisTurnos))
    val uiState: StateFlow<HorarioUIState> = _uiState.asStateFlow()

    init {
        onSemanaElegida(proxima = false)
    }

    fun onSemanaElegida(proxima: Boolean) {
        val dias = Fechas.diasDeLaSemana(Fechas.lunesDeLaSemana(if (proxima) 1 else 0))
        _uiState.update { it.copy(esProximaSemana = proxima, diasSemana = dias, turnos = emptyList(), error = null) }

        if (soloMisTurnos && idUsuario <= 0L) {
            _uiState.update { it.copy(error = "No hay una sesión activa.") }
            return
        }

        viewModelScope.launch {
            try {
                val turnosSemana = repositorio.semana(dias.first(), dias.last(), soloPublicados = true)
                _uiState.update { it.copy(turnos = HorarioUIState.visibles(turnosSemana, idUsuario, soloMisTurnos)) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}
