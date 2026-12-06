package com.example.rentail_conteo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rentail_conteo.R
import com.example.rentail_conteo.model.EstadoDia
import com.example.rentail_conteo.model.Franjas
import com.example.rentail_conteo.model.Turno
import com.example.rentail_conteo.model.TurnosUIState
import com.example.rentail_conteo.model.Usuario
import com.example.rentail_conteo.ui.components.BarraSuperior
import com.example.rentail_conteo.ui.components.Boton
import com.example.rentail_conteo.ui.components.InterruptorConTexto
import com.example.rentail_conteo.ui.components.SaludoCumpleanos
import com.example.rentail_conteo.ui.components.SeleccionChips
import com.example.rentail_conteo.ui.theme.DiaCompleto
import com.example.rentail_conteo.ui.theme.DiaConTurnos
import com.example.rentail_conteo.ui.theme.Dimens
import com.example.rentail_conteo.ui.theme.NaranjaCobrizo
import com.example.rentail_conteo.ui.theme.TextoPrimarioClaro
import com.example.rentail_conteo.util.Fechas
import com.example.rentail_conteo.viewmodel.TurnosViewModel

@Composable
fun TurnosScreen(
    supervisor: Usuario,
    onVerHorario: () -> Unit,
    onPerfil: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: TurnosViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scroll = rememberScrollState()
    var posicionDia by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(uiState.diaElegido, uiState.turnoEnEdicion) {
        if (uiState.hayDiaElegido) scroll.animateScrollTo(posicionDia.toInt())
    }

    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    if (uiState.pidiendoPublicar) {
        AlertDialog(
            onDismissRequest = viewModel::onCancelarPublicar,
            title = { Text("Publicar semana") },
            text = {
                Text(
                    "Se publicarán ${uiState.borradoresSemana} turno(s) de la semana del " +
                            "${Fechas.diaCorto(uiState.diasSemana.first())}. Los trabajadores podrán verlos y " +
                            "después cualquier cambio necesitará que lo acepten."
                )
            },
            confirmButton = { TextButton(onClick = viewModel::onConfirmarPublicar) { Text("Publicar") } },
            dismissButton = { TextButton(onClick = viewModel::onCancelarPublicar) { Text("Cancelar") } }
        )
    }

    Scaffold(
        topBar = {
            BarraSuperior(titulo = "Turnos · ${supervisor.primerNombre()}", onCerrarSesion = onCerrarSesion, onPerfil = onPerfil)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (uiState.puedeAsignar) {
                val enEdicion = uiState.turnoEnEdicion
                ExtendedFloatingActionButton(
                    onClick = { viewModel.onGuardar(supervisor.id) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(
                        when {
                            enEdicion == null -> "Guardar turno"
                            enEdicion.esBorrador -> "Guardar cambios"
                            else -> "Enviar solicitud"
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scroll)
                .padding(Dimens.espacioPantalla),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
        ) {
            if (supervisor.esCumpleanosHoy()) SaludoCumpleanos(supervisor.primerNombre())

            TextButton(onClick = onVerHorario) { Text("Ver horario publicado") }

            Calendario(uiState = uiState, onDia = viewModel::onDiaElegido, onMes = viewModel::onMesCambia)
            Leyenda()
            PublicarSemana(uiState = uiState, onPublicar = viewModel::onPedirPublicar)

            HorizontalDivider()

            Column(
                modifier = Modifier.onGloballyPositioned { posicionDia = it.positionInParent().y },
                verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
            ) {
                if (!uiState.hayDiaElegido) {
                    Text(
                        "Toca un día del calendario para ver y asignar sus turnos.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    PanelDelDia(uiState = uiState, viewModel = viewModel)
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun Calendario(uiState: TurnosUIState, onDia: (String) -> Unit, onMes: (Int) -> Unit) {
    if (uiState.mesVisible.isBlank()) return
    val meses = uiState.mesesDelCalendario
    val hayAnterior = Fechas.sumarMeses(uiState.mesVisible, -1) in meses
    val haySiguiente = Fechas.sumarMeses(uiState.mesVisible, 1) in meses

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Dimens.espacioChico)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onMes(-1) }, enabled = hayAnterior) { Text("‹") }
                Text(
                    Fechas.nombreMes(uiState.mesVisible),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { onMes(1) }, enabled = haySiguiente) { Text("›") }
            }
            Row {
                listOf("Lu", "Ma", "Mi", "Ju", "Vi", "Sá", "Do").forEach {
                    Text(
                        it,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Fechas.celdasDelMes(uiState.mesVisible).chunked(7).forEach { semana ->
                Row {
                    semana.forEach { dia ->
                        Box(modifier = Modifier.weight(1f).aspectRatio(1f).padding(2.dp)) {
                            if (dia != null) CeldaDia(dia = dia, uiState = uiState, onDia = onDia)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CeldaDia(dia: String, uiState: TurnosUIState, onDia: (String) -> Unit) {
    val habilitado = dia in uiState.diasCalendario
    val elegido = dia == uiState.diaElegido
    val fondo = if (!habilitado) Color.Transparent else when (uiState.estadoDia(dia)) {
        EstadoDia.SIN_TURNOS -> Color.Transparent
        EstadoDia.INCOMPLETO -> DiaConTurnos
        EstadoDia.COMPLETO -> DiaCompleto
    }
    val colorTexto = when {
        !habilitado -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        fondo != Color.Transparent -> TextoPrimarioClaro
        else -> MaterialTheme.colorScheme.onSurface
    }
    val forma = RoundedCornerShape(8.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(fondo, forma)
            .border(if (elegido) 2.dp else 0.dp, if (elegido) NaranjaCobrizo else Color.Transparent, forma)
            .clickable(enabled = habilitado) { onDia(dia) }
    ) {
        Text(
            dia.takeLast(2).trimStart('0'),
            color = colorTexto,
            fontWeight = if (dia == Fechas.hoy() || elegido) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun Leyenda() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimens.espacioMedio),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ItemLeyenda(DiaConTurnos, "Con turnos, faltan puestos")
        ItemLeyenda(DiaCompleto, "Día completo")
    }
}

@Composable
private fun ItemLeyenda(color: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(14.dp).background(color, RoundedCornerShape(3.dp)))
        Text(" $texto", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun PublicarSemana(uiState: TurnosUIState, onPublicar: () -> Unit) {
    if (uiState.diasSemana.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.espacioMini)) {
        Text(
            "Próxima semana (${Fechas.diaCorto(uiState.diasSemana.first())} al ${Fechas.diaCorto(uiState.diasSemana.last())}): " +
                    "${uiState.diasCompletos} de ${uiState.diasSemana.size} días completos",
            style = MaterialTheme.typography.titleSmall
        )
        Text(
            if (uiState.semanaCompleta && uiState.borradoresSemana == 0) "La semana ya está publicada. Si cambias algo, vuelve a publicarla."
            else if (uiState.semanaCompleta) "La semana está completa. Ya puedes publicarla."
            else "Cada día necesita, en la mañana y en la tarde, al menos 1 persona en caja y 1 en cada puerta.",
            style = MaterialTheme.typography.bodySmall
        )
        Boton(
            texto = if (uiState.semanaCompleta) "Publicar semana (${uiState.borradoresSemana} en borrador)"
            else "Publicar semana (falta completarla)",
            onClick = onPublicar,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PanelDelDia(uiState: TurnosUIState, viewModel: TurnosViewModel) {
    val enEdicion = uiState.turnoEnEdicion
    val dia = uiState.diaElegido

    Text(
        Fechas.diaCorto(dia) + if (dia == Fechas.hoy()) " · Hoy" else "",
        style = MaterialTheme.typography.titleLarge
    )

    if (uiState.esProximaSemana) {
        val falta = uiState.faltaEn(dia)
        Text(
            if (falta.isEmpty()) "Este día tiene todos los puestos cubiertos."
            else "Falta: ${falta.joinToString("; ")}.",
            style = MaterialTheme.typography.bodyMedium
        )
    }

    if (enEdicion != null) {
        Text(
            "Modificando el turno de ${enEdicion.nombreTrabajador}",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            if (enEdicion.esBorrador) "Es un borrador: el cambio se guarda de inmediato."
            else "El turno ya está publicado: se enviará una solicitud y el cambio se aplica cuando los trabajadores la acepten.",
            style = MaterialTheme.typography.bodyMedium
        )
    }

    if (!uiState.puedeAsignar) {
        Text(
            "Esta semana ya está publicada. Si alguien no puede venir, toca Modificar en su turno: " +
                    "el cambio necesita que los trabajadores lo acepten. Los turnos en curso no se pueden modificar.",
            style = MaterialTheme.typography.bodyMedium
        )
    } else {
        SeleccionChips(
            titulo = "Horario",
            opciones = Franjas.todas,
            seleccionada = uiState.franjaElegida,
            onSeleccionar = viewModel::onFranjaElegida,
            textoDe = { "$it (${Franjas.horario(it)})" },
            error = uiState.errorFranja
        )
        SeleccionChips(
            titulo = "Puesto",
            opciones = uiState.puestos,
            seleccionada = uiState.puestoElegido,
            onSeleccionar = viewModel::onPuestoElegido,
            textoDe = { if (it == Turno.PUESTO_CAJA) "Caja" else "Puerta $it" },
            error = uiState.errorPuesto
        )
        ElegirTrabajador(uiState = uiState, viewModel = viewModel)

        if (enEdicion != null) {
            TextButton(onClick = viewModel::onCancelarModificacion, modifier = Modifier.fillMaxWidth()) {
                Text("Cancelar modificación")
            }
        }
        if (enEdicion == null && uiState.puedeCopiarDia) {
            Boton(
                texto = if (uiState.copiando) "Copiando..."
                else "Copiar ${Fechas.diaCorto(dia)} a los días vacíos (${uiState.diasVacios.size})",
                onClick = viewModel::onCopiarDia,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    HorizontalDivider()
    Text("Turnos del ${Fechas.diaCorto(dia)}", style = MaterialTheme.typography.titleMedium)
    if (uiState.turnosDelDia.isEmpty()) {
        Text("Todavía no hay turnos este día.", style = MaterialTheme.typography.bodyMedium)
    }
    uiState.turnosDelDia.forEach { turno ->
        TarjetaTurno(
            turno = turno,
            enEdicion = turno.id == enEdicion?.id,
            onModificar = { viewModel.onModificar(turno) },
            onQuitar = { viewModel.onQuitarBorrador(turno) }
        )
    }
}

@Composable
private fun ElegirTrabajador(uiState: TurnosUIState, viewModel: TurnosViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.espacioChico)) {
        OutlinedTextField(
            value = uiState.busquedaTrabajador,
            onValueChange = viewModel::onBusquedaTrabajador,
            label = { Text("Buscar trabajador por nombre o cargo") },
            leadingIcon = { Icon(painterResource(R.drawable.ic_buscar), contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        InterruptorConTexto(
            texto = "Solo los libres en ese horario",
            activado = uiState.soloDisponibles,
            onCambio = viewModel::onSoloDisponibles
        )
        val lista = uiState.trabajadoresFiltrados
        SeleccionChips(
            titulo = "Trabajador (${lista.size})",
            opciones = lista,
            seleccionada = uiState.trabajadorElegido,
            onSeleccionar = viewModel::onTrabajadorElegido,
            textoDe = { it.nombreCorto() },
            error = uiState.errorTrabajador
        )
        if (lista.isEmpty()) {
            Text("Nadie coincide con la búsqueda.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun TarjetaTurno(turno: Turno, enEdicion: Boolean, onModificar: () -> Unit, onQuitar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(Dimens.espacioMedio),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(turno.nombreTrabajador, fontWeight = FontWeight.Bold)
                Text(
                    "${turno.franja} (${Franjas.horario(turno.franja)}) · ${turno.puestoLegible()}",
                    style = MaterialTheme.typography.bodyMedium
                )
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            when {
                                turno.cambioPendiente -> "Cambio esperando respuesta"
                                turno.esBorrador -> "Borrador"
                                else -> "Publicado"
                            }
                        )
                    }
                )
            }
            when {
                enEdicion -> Text("Editando", style = MaterialTheme.typography.labelLarge)
                turno.yaTermino() -> Text("Terminado", style = MaterialTheme.typography.labelLarge)
                turno.yaEmpezo() -> Text("En curso", style = MaterialTheme.typography.labelLarge)
                turno.cambioPendiente -> Unit
                else -> Column(horizontalAlignment = Alignment.End) {
                    TextButton(onClick = onModificar) { Text("Modificar") }
                    if (turno.esBorrador) TextButton(onClick = onQuitar) { Text("Quitar") }
                }
            }
        }
    }
}
