package com.example.rentail_conteo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentail_conteo.R
import com.example.rentail_conteo.model.Rol
import com.example.rentail_conteo.ui.components.BarraSuperior
import com.example.rentail_conteo.ui.components.Boton
import com.example.rentail_conteo.ui.components.SeleccionChips
import com.example.rentail_conteo.ui.theme.Dimens
import com.example.rentail_conteo.viewmodel.EmpleadosViewModel

@Composable
fun FormularioEmpleadoScreen(
    idEmpleado: Long?,
    onGuardadoExitoso: () -> Unit,
    onCancelar: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: EmpleadosViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val editado = uiState.enEdicion != null

    LaunchedEffect(idEmpleado) {
        viewModel.prepararFormulario(idEmpleado)
    }

    LaunchedEffect(uiState.mensaje, uiState.cuentaCreada) {
        val mensaje = uiState.mensaje
        if (mensaje != null && (mensaje.startsWith("Datos de ") || uiState.cuentaCreada != null)) {
            onGuardadoExitoso()
        } else if (mensaje != null) {
            snackbarHostState.showSnackbar(mensaje)
            viewModel.mensajeMostrado()
        }
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = if (editado) "Editar empleado" else "Nuevo empleado",
                onCerrarSesion = onCerrarSesion,
                onVolver = {
                    viewModel.onCancelarFormulario()
                    onCancelar()
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = Dimens.espacioPantalla, vertical = Dimens.espacioMedio),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioChico)
        ) {
            Text(
                if (editado) "Editar empleado" else "Nuevo empleado",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = uiState.nombres,
                onValueChange = viewModel::onNombresCambia,
                label = { Text("Nombres") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_persona), contentDescription = null) },
                isError = uiState.errorNombres != null,
                supportingText = { uiState.errorNombres?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.apellidoPaterno,
                onValueChange = viewModel::onApellidoPaternoCambia,
                label = { Text("Apellido paterno") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_persona), contentDescription = null) },
                isError = uiState.errorApellidoPaterno != null,
                supportingText = {
                    val errorApPat = uiState.errorApellidoPaterno
                    Text(
                        when {
                            errorApPat != null -> errorApPat
                            editado -> "Correo de empresa: ${uiState.enEdicion?.correo}"
                            uiState.correoEmpresaSugerido.isNotBlank() ->
                                "Correo de empresa: ${uiState.correoEmpresaSugerido} (si ya existe se le agrega un número)"
                            else -> ""
                        }
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.apellidoMaterno,
                onValueChange = viewModel::onApellidoMaternoCambia,
                label = { Text("Apellido materno (opcional)") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_persona), contentDescription = null) },
                isError = uiState.errorApellidoMaterno != null,
                supportingText = { uiState.errorApellidoMaterno?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.rut,
                onValueChange = viewModel::onRutCambia,
                label = { Text("RUT (ej: 15234871-1)") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_persona), contentDescription = null) },
                isError = uiState.errorRut != null,
                supportingText = {
                    Text(uiState.errorRut ?: if (editado) "El RUT no se puede cambiar" else "Con este RUT ingresará a la app")
                },
                enabled = !editado,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.cargo,
                onValueChange = viewModel::onCargoCambia,
                label = { Text("Cargo (ej: Vendedor, Deportes)") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_persona), contentDescription = null) },
                isError = uiState.errorCargo != null,
                supportingText = { uiState.errorCargo?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.correoPersonal,
                onValueChange = viewModel::onCorreoPersonalCambia,
                label = { Text("Correo personal") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_correo), contentDescription = null) },
                isError = uiState.errorCorreoPersonal != null,
                supportingText = { Text(uiState.errorCorreoPersonal ?: "Aquí le llegará su contraseña temporal") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            if (uiState.enEdicion?.rolId != Rol.ADMINISTRADOR) {
                SeleccionChips(
                    titulo = "Rol",
                    opciones = Rol.asignables,
                    seleccionada = uiState.rolElegido,
                    onSeleccionar = viewModel::onRolElegido,
                    textoDe = { Rol.nombre(it) },
                    error = uiState.errorRol
                )
            }
            Boton(
                texto = if (editado) "Guardar cambios" else "Crear cuenta y enviar correo",
                onClick = viewModel::onGuardar,
                modifier = Modifier.fillMaxWidth()
            )
            TextButton (
                onClick = {
                    viewModel.onCancelarFormulario()
                    onCancelar()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        }
    }
}