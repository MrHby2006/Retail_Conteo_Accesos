package com.example.rentail_conteo.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import com.example.rentail_conteo.model.HorarioUIState
import com.example.rentail_conteo.model.Turno
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HorarioViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: HorarioViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(testDispatcher)
        viewModel = HorarioViewModel()
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun onSemanaElegida_porDefectoSeleccionaLaSemanaActual() {
        assertFalse(viewModel.uiState.value.esProximaSemana)
    }

    @Test
    fun onSemanaElegida_conProximaSemanaTrue_actualizaEstadoAProximaSemana() {
        viewModel.onSemanaElegida(proxima = true)

        assertTrue(viewModel.uiState.value.esProximaSemana)
    }

    @Test
    fun visibles_paraUnTrabajador_dejaSoloSusTurnos() {
        val turnos = listOf(
            Turno(1, 5, "Tamara Rojas", "2026-12-07", "Mañana", "CAJA"),
            Turno(2, 6, "Felipe Ibarra", "2026-12-07", "Tarde", "A1")
        )

        val visibles = HorarioUIState.visibles(turnos, idUsuario = 5, soloMisTurnos = true)

        assertEquals(listOf(1L), visibles.map { it.id })
    }

    @Test
    fun visibles_paraSupervisorOAdmin_muestraTodos() {
        val turnos = listOf(
            Turno(1, 5, "Tamara Rojas", "2026-12-07", "Mañana", "CAJA"),
            Turno(2, 6, "Felipe Ibarra", "2026-12-07", "Tarde", "A1")
        )

        val visibles = HorarioUIState.visibles(turnos, idUsuario = 3, soloMisTurnos = false)

        assertEquals(2, visibles.size)
    }
}