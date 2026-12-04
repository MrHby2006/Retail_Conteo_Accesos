package com.example.rentail_conteo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rentail_conteo.R
import com.example.rentail_conteo.model.EmpleadosUIState
import com.example.rentail_conteo.model.Rol
import com.example.rentail_conteo.model.Usuario
import com.example.rentail_conteo.ui.components.BarraSuperior
import com.example.rentail_conteo.ui.components.Boton
import com.example.rentail_conteo.ui.components.InterruptorConTexto
import com.example.rentail_conteo.ui.components.SeleccionChips
import com.example.rentail_conteo.ui.theme.Dimens
import com.example.rentail_conteo.viewmodel.EmpleadosViewModel

@Composable
fun EmpleadosScreen(
    admin: Usuario,
    onCrearEmpleado: () -> Unit,
    onEditar: (Usuario) -> Unit,
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: EmpleadosViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    uiState.cuentaCreada?.let { cuenta ->
        val estadoCorreo = if (cuenta.correoEnviado) {
            "La contraseña temporal se envió a ${cuenta.correoPersonal}. Solo esa persona puede verla."
        } else {
            "No se pudo enviar el correo a ${cuenta.correoPersonal}. Entrégale en persona esta contraseña temporal: " +
                    cuenta.contrasenaTemporal
        }
        AlertDialog(
            onDismissRequest = viewModel::onCerrarCuentaCreada,
            title = { Text(cuenta.titulo) },
            text = {
                Text(
                    "${cuenta.nombre}\n\nCorreo de empresa: ${cuenta.correoEmpresa}\n\n" +
                            "Ingresa con su RUT y al entrar deberá cambiar la contraseña.\n\n$estadoCorreo"
                )
            },
            confirmButton = { TextButton(onClick = viewModel::onCerrarCuentaCreada) { Text("Entendido") } }
        )
    }

    uiState.porDesactivar?.let { empleado ->
        AlertDialog(
            onDismissRequest = viewModel::onCancelarDesactivar,
            title = { Text("Desactivar empleado") },
            text = { Text("${empleado.nombre} ya no podrá ingresar a la app. Sus registros anteriores se mantienen.") },
            confirmButton = { TextButton(onClick = viewModel::onConfirmarDesactivar) { Text("Desactivar") } },
            dismissButton = { TextButton(onClick = viewModel::onCancelarDesactivar) { Text("Cancelar") } }
        )
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Empleados", onCerrarSesion = onCerrarSesion, onVolver = onVolver) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Dimens.espacioPantalla),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioChico)
        ) {
            item {
                Boton(
                    texto = "Nuevo empleado",
                    onClick = onCrearEmpleado,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Dimens.espacioMedio)
                )
            }
            item {
                FiltrosEmpleados(uiState, viewModel)
            }
            if (uiState.cargando) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }
            item {
                Text(
                    if (uiState.empleadosFiltrados.size == uiState.empleados.size) "${uiState.empleados.size} empleado(s) activos"
                    else "${uiState.empleadosFiltrados.size} de ${uiState.empleados.size} empleado(s)",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = Dimens.espacioMedio)
                )
            }
            if (uiState.empleados.isNotEmpty() && uiState.empleadosFiltrados.isEmpty()) {
                item {
                    Text("Ningún empleado coincide con los filtros.", style = MaterialTheme.typography.bodyMedium)
                }
            }
            items(uiState.empleadosFiltrados, key = { it.id }) { empleado ->
                TarjetaEmpleado(
                    empleado = empleado,
                    onEditar = { onEditar(empleado) },
                    onDesactivar = { viewModel.onPedirDesactivar(empleado, admin.id) }
                )
            }
        }
    }
}

@Composable
private fun FiltrosEmpleados(uiState: EmpleadosUIState, viewModel: EmpleadosViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.espacioChico)) {
        OutlinedTextField(
            value = uiState.busqueda,
            onValueChange = viewModel::onBusquedaCambia,
            label = { Text("Buscar por nombre, RUT, cargo o correo") },
            leadingIcon = { Icon(painterResource(R.drawable.ic_buscar), contentDescription = null) },
            trailingIcon = {
                if (uiState.busqueda.isNotEmpty()) {
                    TextButton(onClick = { viewModel.onBusquedaCambia("") }) { Text("Borrar") }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        SeleccionChips(
            titulo = "Rol",
            opciones = listOf<Long?>(null, Rol.ADMINISTRADOR, Rol.SUPERVISOR, Rol.TRABAJADOR),
            seleccionada = uiState.filtroRol,
            onSeleccionar = viewModel::onFiltroRol,
            textoDe = { if (it == null) "Todos" else Rol.nombre(it) }
        )
        InterruptorConTexto(
            texto = "Solo los que no han cambiado su contraseña temporal",
            activado = uiState.soloPendientes,
            onCambio = viewModel::onFiltroPendientes
        )
    }
}

@Composable
private fun TarjetaEmpleado(
    empleado: Usuario,
    onEditar: () -> Unit,
    onDesactivar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Dimens.espacioMedio)) {
            Text(empleado.nombre, fontWeight = FontWeight.Bold)
            Text("${Rol.nombre(empleado.rolId)} · ${empleado.cargo}", style = MaterialTheme.typography.bodySmall)
            Text(empleado.correo, style = MaterialTheme.typography.bodySmall)
            Text(
                empleado.correoPersonal?.let { "Personal: $it" } ?: "Sin correo personal",
                style = MaterialTheme.typography.bodySmall,
                color = if (empleado.correoPersonal == null) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurface
            )
            if (empleado.debeCambiarContrasena) {
                Text(
                    "Aún no cambia su contraseña temporal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onEditar) { Text("Editar") }
                if (empleado.rolId != Rol.ADMINISTRADOR) {
                    TextButton(onClick = onDesactivar) { Text("Desactivar") }
                }
            }
        }
    }
}
