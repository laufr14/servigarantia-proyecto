package com.nalix.servigarantia.presentacion.garantias

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.modelo.EventoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.modelo.RolUsuario
import com.nalix.servigarantia.ui.componentes.EtiquetaEstadoGarantia
import com.nalix.servigarantia.ui.componentes.TarjetaServi
import com.nalix.servigarantia.ui.componentes.nombreEstadoGarantia
import com.nalix.servigarantia.ui.theme.AmbarContenedor
import com.nalix.servigarantia.ui.theme.AmbarSobreContenedor
import com.nalix.servigarantia.ui.theme.BordeSutil
import com.nalix.servigarantia.ui.theme.MentaClara
import com.nalix.servigarantia.ui.theme.SuperficieAlternativa
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalleGarantia(
    viewModel: GarantiaViewModel,
    usuarioId: String,
    rol: RolUsuario,
    expedienteId: String,
    alVolver: () -> Unit,
    alVerProducto: (String) -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    var pestana by remember { mutableIntStateOf(0) }
    var mostrarGestionInline by remember(expedienteId) { mutableStateOf(false) }
    var cargaInicialCompletada by remember(expedienteId) { mutableStateOf(false) }

    LaunchedEffect(expedienteId) {
        viewModel.cargarDatosGestion()
        val estadoCargado = viewModel.estado.first { !it.cargando }
        cargaInicialCompletada = true
        if (estadoCargado.expedientes.any { it.id == expedienteId }) {
            viewModel.cargarHistorial(expedienteId)
        }
    }
    LaunchedEffect(expedienteId, pestana) {
        if (
            pestana == 1 &&
            !estado.cargando &&
            estado.eventosHistorial.isEmpty()
        ) {
            viewModel.cargarHistorial(expedienteId)
        }
    }
    LaunchedEffect(
        estado.expedienteActualizado?.id,
        estado.expedienteActualizado?.fechaActualizacion
    ) {
        if (estado.expedienteActualizado?.id == expedienteId) {
            viewModel.cargarHistorial(expedienteId)
        }
    }

    val expediente = estado.expedientes.firstOrNull { it.id == expedienteId }
    val cliente = expediente?.let { caso ->
        estado.clientes.firstOrNull { it.id == caso.clienteId }
    }
    val producto = expediente?.let { caso ->
        estado.productos.firstOrNull { it.id == caso.productoId }
    }
    val ubicacion = expediente?.let { caso ->
        estado.ubicaciones.firstOrNull { it.id == caso.ubicacionActualId }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("#${expediente?.id ?: expedienteId}")
                        Text(
                            text = listOfNotNull(producto?.marca, producto?.modelo)
                                .joinToString(" ").ifBlank { "Detalle del expediente" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        },
        bottomBar = {
            if (expediente != null && rol == RolUsuario.TECNICO) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            pestana = 0
                            mostrarGestionInline = !mostrarGestionInline
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !estado.cargando
                    ) {
                        Text(if (mostrarGestionInline) "Ocultar gestión" else "Gestionar expediente")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                expediente == null && (!cargaInicialCompletada || estado.cargando) -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Cargando expediente…",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                expediente == null -> {
                    Text(
                        text = estado.error ?: "No se ha encontrado el expediente.",
                        modifier = Modifier.padding(24.dp),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                else -> {
                    PrimaryTabRow(selectedTabIndex = pestana) {
                        listOf("Información", "Historial").forEachIndexed { index, titulo ->
                            val icono = when (index) {
                                0 -> Icons.Outlined.Info
                                else -> Icons.Outlined.History
                            }
                            Tab(
                                selected = pestana == index,
                                onClick = { pestana = index },
                                text = { Text(titulo, maxLines = 1) },
                                icon = { Icon(icono, contentDescription = null) }
                            )
                        }
                    }
                    if (estado.error != null) {
                        Text(
                            text = estado.error.orEmpty(),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (estado.expedienteActualizado?.id == expediente.id) {
                        Text(
                            text = "Expediente actualizado correctamente.",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    when (pestana) {
                        0 -> InformacionExpediente(
                            expediente = expediente,
                            clienteNombre = cliente?.nombre,
                            clienteTelefono = cliente?.telefono,
                            clienteCorreo = cliente?.correo,
                            marca = producto?.marca,
                            modelo = producto?.modelo,
                            numeroSerie = producto?.numeroSerie,
                            ubicacion = ubicacion?.nombre,
                            ubicaciones = estado.ubicaciones,
                            usuarioId = usuarioId,
                            viewModel = viewModel,
                            cargando = estado.cargando,
                            eventos = estado.eventosHistorial,
                            mostrarGestion = mostrarGestionInline && rol == RolUsuario.TECNICO,
                            alVerProducto = {
                                producto?.id?.takeIf(String::isNotBlank)?.let(alVerProducto)
                            }
                        )
                        else -> HistorialExpediente(
                            eventos = estado.eventosHistorial,
                            cargando = estado.cargando,
                            error = estado.error
                        )
                    }
                }
            }
        }
    }

}

@Composable
private fun InformacionExpediente(
    expediente: ExpedienteGarantia,
    clienteNombre: String?,
    clienteTelefono: String?,
    clienteCorreo: String?,
    marca: String?,
    modelo: String?,
    numeroSerie: String?,
    ubicacion: String?,
    ubicaciones: List<com.nalix.servigarantia.dominio.modelo.Ubicacion>,
    usuarioId: String,
    viewModel: GarantiaViewModel,
    cargando: Boolean,
    eventos: List<EventoGarantia>,
    mostrarGestion: Boolean,
    alVerProducto: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TarjetaServi(contenidoInterior = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MentaClara),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Inventory2, null, tint = MaterialTheme.colorScheme.primary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        listOfNotNull(marca, modelo).joinToString(" ")
                            .ifBlank { "Producto no disponible" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Serie · ${numeroSerie?.takeIf(String::isNotBlank) ?: "No registrada"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                EtiquetaEstadoGarantia(expediente.estado)
            }
            androidx.compose.material3.HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = BordeSutil
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Person, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Text(clienteNombre?.takeIf(String::isNotBlank) ?: "Cliente no disponible")
            }
        }

        TarjetaServi(contenidoInterior = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("ESTADO ACTUAL", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(color = AmbarContenedor, shape = CircleShape) {
                    Text("Prioridad ${expediente.prioridad}", modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = AmbarSobreContenedor, style = MaterialTheme.typography.labelSmall)
                }
            }
            Text(nombreEstadoGarantia(expediente.estado), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp, bottom = 14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ColumnaDato("UBICACIÓN", ubicacion ?: "No disponible", Icons.Outlined.LocationOn, Modifier.weight(1f))
                ColumnaDato("ÚLTIMA ACTUALIZACIÓN", fechaExpediente(expediente.fechaActualizacion), Icons.Outlined.AccessTime, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                ColumnaDato("RESPONSABLE", expediente.tecnicoAsignadoId?.takeIf(String::isNotBlank) ?: "Sin asignar", Icons.Outlined.Person, Modifier.weight(1f))
                ColumnaDato("APERTURA", fechaExpediente(expediente.fechaApertura), Icons.Outlined.Build, Modifier.weight(1f))
            }
        }

        TarjetaServi(contenidoInterior = PaddingValues(16.dp)) {
            Text("CICLO DE VIDA", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            CicloVidaExpediente(expediente.estado, eventos)
        }

        if (mostrarGestion) {
            PanelGestionInline(
                expediente = expediente,
                usuarioId = usuarioId,
                ubicaciones = ubicaciones,
                cargando = cargando,
                viewModel = viewModel
            )
        }

        TarjetaServi(contenidoInterior = PaddingValues(16.dp)) {
            Text("UBICACIÓN ACTUAL", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.LocationOn, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Text(ubicacion ?: "Ubicación no disponible", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(8.dp))
            Surface(color = SuperficieAlternativa, shape = CircleShape) {
                Text(ubicacion ?: "Ubicación no disponible", modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }

        TarjetaServi(contenidoInterior = PaddingValues(16.dp)) {
            Text("CLIENTE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            FilaDatoExpediente("Nombre", clienteNombre ?: "No disponible")
            FilaDatoExpediente("Teléfono", clienteTelefono ?: "No disponible")
            FilaDatoExpediente("Email", clienteCorreo ?: "No disponible")
        }

        TarjetaServi(
            alPulsar = alVerProducto,
            contenidoInterior = PaddingValues(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Inventory2, null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Detalle del producto", fontWeight = FontWeight.SemiBold)
                    Text(listOfNotNull(marca, modelo).joinToString(" ").ifBlank { "Abrir producto" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun FilaDatoExpediente(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(etiqueta, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}

@Composable
private fun ColumnaDato(etiqueta: String, valor: String, icono: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icono, null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        Text(valor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun CicloVidaExpediente(estado: EstadoGarantia, eventos: List<EventoGarantia>) {
    val etapas = (eventos.sortedBy { it.fechaHora }.map { it.estado } + estado).distinct()
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.Top
    ) {
        etapas.forEachIndexed { index, etapa ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(76.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    if (index > 0) androidx.compose.material3.HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, thickness = 2.dp)
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✓", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelSmall)
                    }
                    if (index < etapas.lastIndex) androidx.compose.material3.HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, thickness = 2.dp)
                }
                Text(nombreEstadoGarantia(etapa), modifier = Modifier.padding(top = 5.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}

@Composable
private fun PanelGestionInline(
    expediente: ExpedienteGarantia,
    usuarioId: String,
    ubicaciones: List<com.nalix.servigarantia.dominio.modelo.Ubicacion>,
    cargando: Boolean,
    viewModel: GarantiaViewModel
) {
    var observacion by remember(expediente.id, expediente.estado) { mutableStateOf("") }
    var ubicacionId by remember(expediente.id, expediente.estado) {
        mutableStateOf(expediente.ubicacionActualId)
    }
    val ejecutarCambio: (EstadoGarantia) -> Unit = { nuevoEstado ->
        viewModel.cambiarEstado(
            expediente = expediente,
            nuevoEstado = nuevoEstado,
            usuarioId = usuarioId,
            ubicacionId = ubicacionId,
            observacion = observacion
        )
    }

    val titulo = when (expediente.estado) {
        EstadoGarantia.RECEIVED -> "Iniciar revisión"
        EstadoGarantia.UNDER_REVIEW -> "Resolver revisión"
        EstadoGarantia.APPROVED -> "Enviar al servicio técnico"
        EstadoGarantia.SENT_TO_SERVICE -> "Confirmar recepción en SAT"
        EstadoGarantia.RECEIVED_BY_SERVICE -> "Registrar diagnóstico"
        EstadoGarantia.DIAGNOSIS -> "Elegir resolución"
        EstadoGarantia.IN_REPAIR -> "Marcar como reparado"
        EstadoGarantia.REPAIRED, EstadoGarantia.REPLACED -> "Enviar a tienda"
        EstadoGarantia.RETURNED_TO_STORE -> "Registrar notificación al cliente"
        EstadoGarantia.CUSTOMER_NOTIFIED -> "Cerrar expediente"
        EstadoGarantia.WAITING -> "Expediente en espera"
        EstadoGarantia.REJECTED -> "Expediente rechazado"
        EstadoGarantia.CLOSED -> "Expediente cerrado"
    }

    TarjetaServi(contenidoInterior = PaddingValues(16.dp)) {
        Text("GESTIÓN DEL EXPEDIENTE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))

        when (expediente.estado) {
            EstadoGarantia.RECEIVED,
            EstadoGarantia.UNDER_REVIEW,
            EstadoGarantia.APPROVED,
            EstadoGarantia.SENT_TO_SERVICE,
            EstadoGarantia.RECEIVED_BY_SERVICE,
            EstadoGarantia.DIAGNOSIS,
            EstadoGarantia.IN_REPAIR,
            EstadoGarantia.REPAIRED,
            EstadoGarantia.REPLACED,
            EstadoGarantia.RETURNED_TO_STORE,
            EstadoGarantia.CUSTOMER_NOTIFIED -> {
                if (expediente.estado in setOf(
                        EstadoGarantia.RECEIVED,
                        EstadoGarantia.UNDER_REVIEW,
                        EstadoGarantia.APPROVED,
                        EstadoGarantia.SENT_TO_SERVICE,
                        EstadoGarantia.RECEIVED_BY_SERVICE,
                        EstadoGarantia.REPAIRED,
                        EstadoGarantia.REPLACED
                    )
                ) {
                    Spacer(Modifier.height(8.dp))
                    SelectorUbicacionInline(ubicaciones, ubicacionId) { ubicacionId = it }
                }

                Spacer(Modifier.height(8.dp))
                if (expediente.estado == EstadoGarantia.RETURNED_TO_STORE) {
                    Text(
                        "Se registrará en el expediente y aparecerá como aviso para Atención al cliente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = observacion,
                    onValueChange = { observacion = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (expediente.estado == EstadoGarantia.RECEIVED_BY_SERVICE) "Diagnóstico" else "Observación") },
                    minLines = 2,
                    enabled = !cargando
                )

                Spacer(Modifier.height(10.dp))
                when (expediente.estado) {
                    EstadoGarantia.UNDER_REVIEW -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { ejecutarCambio(EstadoGarantia.REJECTED) },
                            enabled = !cargando && observacion.isNotBlank() && ubicacionId.isNotBlank(),
                            modifier = Modifier.weight(1f)
                        ) { Text("Rechazar") }
                        Button(
                            onClick = { ejecutarCambio(EstadoGarantia.APPROVED) },
                            enabled = !cargando && observacion.isNotBlank() && ubicacionId.isNotBlank(),
                            modifier = Modifier.weight(1f)
                        ) { Text("Aprobar") }
                    }
                    EstadoGarantia.DIAGNOSIS -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                viewModel.registrarSustitucion(expediente, usuarioId, ubicacionId, observacion)
                            },
                            enabled = !cargando && observacion.isNotBlank() && ubicacionId.isNotBlank(),
                            modifier = Modifier.weight(1f)
                        ) { Text("Sustituir") }
                        Button(
                            onClick = {
                                viewModel.iniciarReparacion(expediente, usuarioId, ubicacionId, observacion)
                            },
                            enabled = !cargando && observacion.isNotBlank() && ubicacionId.isNotBlank(),
                            modifier = Modifier.weight(1f)
                        ) { Text("Iniciar reparación") }
                    }
                    else -> Button(
                        onClick = {
                            when (expediente.estado) {
                                EstadoGarantia.RECEIVED -> ejecutarCambio(EstadoGarantia.UNDER_REVIEW)
                                EstadoGarantia.APPROVED -> ejecutarCambio(EstadoGarantia.SENT_TO_SERVICE)
                                EstadoGarantia.SENT_TO_SERVICE -> ejecutarCambio(EstadoGarantia.RECEIVED_BY_SERVICE)
                                EstadoGarantia.RECEIVED_BY_SERVICE -> viewModel.registrarDiagnostico(expediente, usuarioId, ubicacionId, observacion)
                                EstadoGarantia.IN_REPAIR -> viewModel.marcarComoReparado(expediente, usuarioId, ubicacionId, observacion)
                                EstadoGarantia.REPAIRED, EstadoGarantia.REPLACED -> viewModel.registrarDevolucion(expediente, usuarioId, ubicacionId, observacion)
                                EstadoGarantia.RETURNED_TO_STORE -> viewModel.notificarCliente(expediente, usuarioId, observacion)
                                EstadoGarantia.CUSTOMER_NOTIFIED -> viewModel.cerrarGarantia(expediente, usuarioId, observacion)
                            }
                        },
                        enabled = !cargando && observacion.isNotBlank() &&
                            (ubicacionId.isNotBlank() || expediente.estado in setOf(EstadoGarantia.RETURNED_TO_STORE, EstadoGarantia.CUSTOMER_NOTIFIED)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (cargando) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        else Text(titulo)
                    }
                }
            }
            EstadoGarantia.WAITING -> Text("El expediente permanece en espera. No hay una transición de reanudación configurada.", modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            EstadoGarantia.REJECTED -> Text("Este expediente no tiene una transición operativa posterior configurada.", modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            EstadoGarantia.CLOSED -> Text("El ciclo de vida de este expediente ha finalizado.", modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SelectorUbicacionInline(
    ubicaciones: List<com.nalix.servigarantia.dominio.modelo.Ubicacion>,
    ubicacionId: String,
    alSeleccionar: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expandido = true }, modifier = Modifier.fillMaxWidth()) {
            Text(ubicaciones.firstOrNull { it.id == ubicacionId }?.nombre ?: "Seleccionar ubicación")
        }
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            ubicaciones.forEach { ubicacion ->
                DropdownMenuItem(
                    text = { Text(ubicacion.nombre) },
                    onClick = {
                        alSeleccionar(ubicacion.id)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
private fun HistorialExpediente(
    eventos: List<EventoGarantia>,
    cargando: Boolean,
    error: String?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when {
            cargando && eventos.isEmpty() -> CircularProgressIndicator()
            error != null && eventos.isEmpty() -> Text(error, color = MaterialTheme.colorScheme.error)
            eventos.isEmpty() -> Text("No hay eventos registrados.")
            else -> eventos.sortedByDescending { it.fechaHora }.forEach { evento ->
                TarjetaServi(contenidoInterior = PaddingValues(14.dp)) {
                    Text(nombreEstadoGarantia(evento.estado), fontWeight = FontWeight.SemiBold)
                    Text(fechaExpediente(evento.fechaHora), style = MaterialTheme.typography.bodySmall)
                    if (evento.observacion.isNotBlank()) Text(evento.observacion)
                    Text("Ubicación · ${evento.ubicacionId}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

private fun fechaExpediente(fecha: Long): String =
    if (fecha <= 0L) "No disponible"
    else SimpleDateFormat("dd MMM, HH:mm", Locale.forLanguageTag("es-ES"))
        .format(Date(fecha))
