package com.example.rentail_conteo.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EmpleadosViewModelTest {
    private  lateinit var viewModel: EmpleadosViewModel

    @Before
    fun preparar() {
        viewModel = EmpleadosViewModel()
    }

    @Test
    fun onGuardar_conCamposObligatoriosVacios_muestraTodosLosErrores() {
        viewModel.prepararFormulario(null)

        viewModel.onGuardar()

        val estado = viewModel.uiState.value
        assertEquals("El nombre es obligatorio", estado.errorNombres)
        assertEquals("El apellido paterno es obligatorio", estado.errorApellidoPaterno)
        assertEquals("El RUT es obligatorio", estado.errorRut)
        assertEquals("El cargo es obligatorio", estado.errorCargo)
        assertEquals("Elige el rol", estado.errorRol)
        assertEquals("El correo personal es obligatorio", estado.errorCorreoPersonal)
        assertNull(estado.errorApellidoMaterno)
    }

    @Test
    fun onGuardar_conMultiplesCamposInvalidos_muestraErroresSimultaneos() {
        viewModel.prepararFormulario(null)
        viewModel.onNombresCambia("Ana123")
        viewModel.onApellidoPaternoCambia("Pérez")
        viewModel.onRutCambia("123")
        viewModel.onCargoCambia("Vendedor")
        viewModel.onCorreoPersonalCambia("correo-no-valido")

        viewModel.onGuardar()

        val estado = viewModel.uiState.value
        assertEquals("Solo letras y espacios", estado.errorNombres)
        assertNull(estado.errorApellidoPaterno)
        assertEquals("RUT inválido, revisa el dígito verificador", estado.errorRut)
        assertNull(estado.errorCargo)
        assertEquals("Ingresa un correo válido", estado.errorCorreoPersonal)
        assertEquals("Elige el rol", estado.errorRol)
    }

    @Test
    fun onNombresYApellidoCambia_enCreacion_generaCorreoSugerido() {
        viewModel.prepararFormulario(null)
        viewModel.onNombresCambia("Camila Andrea")
        viewModel.onApellidoPaternoCambia("Soto")

        assertTrue(viewModel.uiState.value.correoEmpresaSugerido.isNotBlank())
    }

    @Test
    fun onNombresCambia_luegoDeError_limpiaSoloErrorNombres() {
        viewModel.prepararFormulario(null)
        viewModel.onGuardar()
        viewModel.onNombresCambia("Camila")

        val estado = viewModel.uiState.value
        assertNull(estado.errorNombres)
        assertEquals("El correo personal es obligatorio", estado.errorCorreoPersonal)
    }
}