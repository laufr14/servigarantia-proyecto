package com.nalix.servigarantia.presentacion.garantias


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.modelo.Ubicacion
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.nalix.servigarantia.dominio.modelo.Cliente
import com.nalix.servigarantia.dominio.modelo.Producto
import com.nalix.servigarantia.ui.componentes.EtiquetaEstadoGarantia
import com.nalix.servigarantia.ui.componentes.TarjetaServi
import com.nalix.servigarantia.ui.componentes.nombreEstadoGarantia
import java.text.SimpleDateFormat
import java.text.Normalizer
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaGestionarGarantias(
    viewModel: GarantiaViewModel,
    usuarioId: String,
    expedienteInicialId: String? = null,
    alVolver: () -> Unit,
    alVerDetalle: (String) -> Unit,
    alVerHistorial: (String) -> Unit
) {

    val estado by viewModel.estado.collectAsState()

    var busqueda by remember { mutableStateOf("") }
    var estadoFiltro by remember { mutableStateOf<EstadoGarantia?>(null) }

    val consulta = normalizarBusqueda(busqueda)
    val expedientesFiltrados = estado.expedientes
        .filter { expediente ->
            val cliente = estado.clientes.firstOrNull {
                it.id == expediente.clienteId
            }
            val producto = estado.productos.firstOrNull {
                it.id == expediente.productoId
            }
            val coincideEstado =
                estadoFiltro == null || expediente.estado == estadoFiltro
            val camposBusqueda = listOfNotNull(
                expediente.id,
                expediente.clienteId,
                expediente.productoId,
                cliente?.nombre,
                cliente?.correo,
                cliente?.telefono,
                producto?.marca,
                producto?.modelo,
                producto?.numeroSerie
            )
            val coincideBusqueda = consulta.isBlank() ||
                camposBusqueda.any { normalizarBusqueda(it).contains(consulta) }

            coincideEstado && coincideBusqueda
        }
        .sortedWith(
            compareByDescending<ExpedienteGarantia> { it.fechaActualizacion }
                .thenByDescending { it.fechaApertura }
        )

    var nuevoEstado by remember {
        mutableStateOf<EstadoGarantia?>(null)
    }

    var nuevaUbicacion by remember {
        mutableStateOf<Ubicacion?>(null)
    }

    var observacion by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {
        viewModel.cargarDatosGestion()
    }

    LaunchedEffect(estado.expedientes, expedienteInicialId) {
        val expedienteInicial = estado.expedientes.firstOrNull {
            it.id == expedienteInicialId
        }
        if (expedienteInicial != null) {
            viewModel.seleccionarExpediente(expedienteInicial)
        }
    }

    val expedienteSeleccionado = estado.expedienteSeleccionado?.takeIf { seleccionado ->
        expedientesFiltrados.any { it.id == seleccionado.id }
    }
    val puedeConfirmarCambio = expedienteSeleccionado?.estado in setOf(
        EstadoGarantia.RECEIVED,
        EstadoGarantia.UNDER_REVIEW,
        EstadoGarantia.APPROVED,
        EstadoGarantia.SENT_TO_SERVICE
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Gestionar expedientes")
                },
                navigationIcon = {
                    IconButton(
                        onClick = alVolver
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (puedeConfirmarCambio) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Button(
                        onClick = {
                            val expediente = expedienteSeleccionado ?: return@Button
                            val estadoDestino = nuevoEstado ?: return@Button
                            viewModel.cambiarEstado(
                                expediente = expediente,
                                nuevoEstado = estadoDestino,
                                usuarioId = usuarioId,
                                ubicacionId = nuevaUbicacion?.id
                                    ?: expediente.ubicacionActualId,
                                observacion = observacion
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        enabled = nuevoEstado != null &&
                            observacion.isNotBlank() &&
                            !estado.cargando
                    ) {
                        if (estado.cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Confirmar cambio")
                        }
                    }
                }
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Buscar garantías") },
                placeholder = { Text("Cliente, producto, serie o expediente") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = estadoFiltro == null,
                    onClick = { estadoFiltro = null },
                    label = { Text("Todos") }
                )

                EstadoGarantia.entries.forEach { opcion ->
                    FilterChip(
                        selected = estadoFiltro == opcion,
                        onClick = {
                            estadoFiltro =
                                if (estadoFiltro == opcion) null else opcion
                        },
                        label = { Text(nombreEstadoGarantia(opcion)) }
                    )
                }
            }

            if (estado.cargando) {

                CircularProgressIndicator()

            } else if (estado.expedientes.isEmpty()) {

                Text(
                    text = "No hay expedientes disponibles."
                )

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    if (expedientesFiltrados.isEmpty()) {
                        item {
                            Text(
                                text = "No hay garantías que coincidan con la búsqueda y el estado.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(
                            items = expedientesFiltrados,
                            key = { it.id }
                        ) { expediente ->
                            ExpedienteItem(
                                expediente = expediente,
                                cliente = estado.clientes.firstOrNull {
                                    it.id == expediente.clienteId
                                },
                                producto = estado.productos.firstOrNull {
                                    it.id == expediente.productoId
                                },
                                ubicacion = estado.ubicaciones.firstOrNull {
                                    it.id == expediente.ubicacionActualId
                                },
                                seleccionado =
                                    expediente.id ==
                                            estado.expedienteSeleccionado?.id,
                                alSeleccionar = {
                                    alVerDetalle(expediente.id)
                                }
                            )
                        }
                    }
                }

                val expediente = expedienteSeleccionado

                if (expediente != null) {

                    Text(
                        text = "Gestionar expediente"
                    )

                    Text(text = "Estado actual: ${nombreEstadoGarantia(expediente.estado)}")

                    Button(
                        onClick = {
                            alVerHistorial(expediente.id)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ver historial")
                    }

                    when (expediente.estado) {

                        // -------------------------------------------------
                        // REGISTRAR DIAGNÓSTICO
                        // RECEIVED_BY_SERVICE → DIAGNOSIS
                        // -------------------------------------------------

                        EstadoGarantia.RECEIVED_BY_SERVICE -> {

                            OutlinedTextField(
                                value = observacion,
                                onValueChange = {
                                    observacion = it
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Diagnóstico")
                                },
                                minLines = 4
                            )

                            Button(
                                onClick = {

                                    viewModel.registrarDiagnostico(
                                        expediente = expediente,
                                        usuarioId = usuarioId,
                                        ubicacionId =
                                            expediente.ubicacionActualId,
                                        diagnostico = observacion
                                    )

                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled =
                                    observacion.isNotBlank() &&
                                            !estado.cargando
                            ) {
                                Text("Registrar diagnóstico")
                            }
                        }

                        // -------------------------------------------------
                        // RESOLUCIÓN
                        // DIAGNOSIS → IN_REPAIR / REPLACED
                        // -------------------------------------------------

                        EstadoGarantia.DIAGNOSIS -> {

                            OutlinedTextField(
                                value = observacion,
                                onValueChange = {
                                    observacion = it
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Observación")
                                },
                                minLines = 3
                            )

                            Button(
                                onClick = {

                                    viewModel.iniciarReparacion(
                                        expediente = expediente,
                                        usuarioId = usuarioId,
                                        ubicacionId =
                                            expediente.ubicacionActualId,
                                        observacion = observacion
                                    )

                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled =
                                    observacion.isNotBlank() &&
                                            !estado.cargando
                            ) {
                                Text("Iniciar reparación")
                            }

                            Button(
                                onClick = {

                                    viewModel.registrarSustitucion(
                                        expediente = expediente,
                                        usuarioId = usuarioId,
                                        ubicacionId =
                                            expediente.ubicacionActualId,
                                        observacion = observacion
                                    )

                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled =
                                    observacion.isNotBlank() &&
                                            !estado.cargando
                            ) {
                                Text("Registrar sustitución")
                            }
                        }

                        EstadoGarantia.IN_REPAIR -> {

                            OutlinedTextField(
                                value = observacion,
                                onValueChange = {
                                    observacion = it
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Observación")
                                },
                                minLines = 3
                            )

                            Button(
                                onClick = {

                                    viewModel.marcarComoReparado(
                                        expediente = expediente,
                                        usuarioId = usuarioId,
                                        ubicacionId = expediente.ubicacionActualId,
                                        observacion = observacion
                                    )

                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled =
                                    observacion.isNotBlank() &&
                                            !estado.cargando
                            ) {
                                Text("Marcar como reparado")
                            }
                        }

                        EstadoGarantia.REPAIRED -> {

                            SelectorUbicacionGestion(
                                ubicaciones = estado.ubicaciones,
                                seleccionada = nuevaUbicacion,
                                alSeleccionar = {
                                    nuevaUbicacion = it
                                }
                            )

                            OutlinedTextField(
                                value = observacion,
                                onValueChange = {
                                    observacion = it
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Observación")
                                },
                                minLines = 3
                            )

                            Button(
                                onClick = {

                                    val ubicacionDestino = nuevaUbicacion

                                    if (ubicacionDestino != null) {

                                        viewModel.registrarDevolucion(
                                            expediente = expediente,
                                            usuarioId = usuarioId,
                                            ubicacionId = ubicacionDestino.id,
                                            observacion = observacion
                                        )
                                    }

                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled =
                                    nuevaUbicacion != null &&
                                            observacion.isNotBlank() &&
                                            !estado.cargando
                            ) {
                                Text("Registrar devolución")
                            }
                        }

                        EstadoGarantia.REPLACED -> {

                            SelectorUbicacionGestion(
                                ubicaciones = estado.ubicaciones,
                                seleccionada = nuevaUbicacion,
                                alSeleccionar = {
                                    nuevaUbicacion = it
                                }
                            )

                            OutlinedTextField(
                                value = observacion,
                                onValueChange = {
                                    observacion = it
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Observación")
                                },
                                minLines = 3
                            )

                            Button(
                                onClick = {

                                    val ubicacionDestino = nuevaUbicacion

                                    if (ubicacionDestino != null) {

                                        viewModel.registrarDevolucion(
                                            expediente = expediente,
                                            usuarioId = usuarioId,
                                            ubicacionId = ubicacionDestino.id,
                                            observacion = observacion
                                        )
                                    }

                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled =
                                    nuevaUbicacion != null &&
                                            observacion.isNotBlank() &&
                                            !estado.cargando
                            ) {
                                Text("Registrar devolución")
                            }
                        }

                        EstadoGarantia.RETURNED_TO_STORE -> {

                            OutlinedTextField(
                                value = observacion,
                                onValueChange = {
                                    observacion = it
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Observación")
                                },
                                minLines = 3
                            )

                            Button(
                                onClick = {

                                    viewModel.notificarCliente(
                                        expediente = expediente,
                                        usuarioId = usuarioId,
                                        observacion = observacion
                                    )

                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled =
                                    observacion.isNotBlank() &&
                                            !estado.cargando
                            ) {
                                Text("Registrar notificación")
                            }
                        }

                        EstadoGarantia.CUSTOMER_NOTIFIED -> {

                            OutlinedTextField(
                                value = observacion,
                                onValueChange = {
                                    observacion = it
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Observación")
                                },
                                minLines = 3
                            )

                            Button(
                                onClick = {

                                    viewModel.cerrarGarantia(
                                        expediente = expediente,
                                        usuarioId = usuarioId,
                                        observacion = observacion
                                    )

                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled =
                                    observacion.isNotBlank() &&
                                            !estado.cargando
                            ) {
                                Text("Cerrar garantía")
                            }
                        }

                        EstadoGarantia.CLOSED -> {

                            Text(
                                text = "El expediente está cerrado."
                            )

                            Text(
                                text = "No hay acciones pendientes."
                            )
                        }

                        // -------------------------------------------------
                        // RESTO DE ESTADOS
                        // Gestión general de CU_03
                        // -------------------------------------------------

                        else -> {

                            SelectorNuevoEstado(
                                estadoActual = expediente.estado,
                                seleccionado = nuevoEstado,
                                alSeleccionar = {
                                    nuevoEstado = it
                                }
                            )

                            SelectorUbicacionGestion(
                                ubicaciones = estado.ubicaciones,
                                seleccionada = nuevaUbicacion,
                                alSeleccionar = {
                                    nuevaUbicacion = it
                                }
                            )

                            OutlinedTextField(
                                value = observacion,
                                onValueChange = {
                                    observacion = it
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Observación")
                                },
                                minLines = 3
                            )

                        }
                    }

                    // -----------------------------------------------------
                    // MENSAJE DE ERROR
                    // -----------------------------------------------------

                    if (estado.error != null) {

                        Text(
                            text = estado.error ?: ""
                        )
                    }

                    // -----------------------------------------------------
                    // MENSAJE DE ÉXITO
                    // -----------------------------------------------------

                    if (estado.expedienteActualizado != null) {

                        Text(
                            text = "Operación realizada correctamente."
                        )
                    }
                }
            }
        }
    }
}

private fun normalizarBusqueda(valor: String): String = Normalizer
    .normalize(valor, Normalizer.Form.NFD)
    .replace("\\p{Mn}+".toRegex(), "")
    .lowercase(Locale.ROOT)
    .filter(Char::isLetterOrDigit)

@Composable
private fun ExpedienteItem(
    expediente: ExpedienteGarantia,
    cliente: Cliente?,
    producto: Producto?,
    ubicacion: Ubicacion?,
    seleccionado: Boolean,
    alSeleccionar: () -> Unit
) {
    val marca = producto?.marca.orEmpty()
    val modelo = producto?.modelo.orEmpty()
    val nombreProducto = listOf(marca, modelo)
        .filter(String::isNotBlank)
        .joinToString(" ")
        .ifBlank { "Producto no disponible" }
    val iniciales = listOf(marca, modelo)
        .mapNotNull { it.firstOrNull()?.uppercaseChar()?.toString() }
        .take(2)
        .joinToString("")
        .ifBlank { "P" }

    TarjetaServi(
        alPulsar = alSeleccionar,
        resaltada = seleccionado,
        contenidoInterior = androidx.compose.foundation.layout.PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = iniciales,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(nombreProducto, fontWeight = FontWeight.SemiBold)
                Text(
                    text = cliente?.nombre?.takeIf(String::isNotBlank)
                        ?: "Cliente no disponible",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                EtiquetaEstadoGarantia(expediente.estado)
                Text(
                    text = "Expediente #${expediente.id}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = ubicacion?.nombre?.takeIf(String::isNotBlank)
                        ?: "Ubicación no disponible",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (expediente.fechaApertura > 0L) {
                    Text(
                        text = "Apertura: ${SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-ES")).format(Date(expediente.fechaApertura))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectorNuevoEstado(
    estadoActual: EstadoGarantia,
    seleccionado: EstadoGarantia?,
    alSeleccionar: (EstadoGarantia) -> Unit
) {

    var abierto by remember {
        mutableStateOf(false)
    }

    val estadosDisponibles = when (estadoActual) {

        EstadoGarantia.RECEIVED ->
            listOf(
                EstadoGarantia.UNDER_REVIEW
            )

        EstadoGarantia.UNDER_REVIEW ->
            listOf(
                EstadoGarantia.APPROVED,
                EstadoGarantia.REJECTED
            )

        EstadoGarantia.APPROVED ->
            listOf(
                EstadoGarantia.SENT_TO_SERVICE
            )

        EstadoGarantia.SENT_TO_SERVICE ->
            listOf(
                EstadoGarantia.RECEIVED_BY_SERVICE
            )

        else ->
            emptyList()
    }

    Column {

        OutlinedTextField(
            value = seleccionado?.name ?: "",
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Nuevo estado")
            },
            readOnly = true,
            trailingIcon = {

                IconButton(
                    onClick = {
                        abierto = true
                    }
                ) {
                    Text("▼")
                }
            }
        )

        DropdownMenu(
            expanded = abierto,
            onDismissRequest = {
                abierto = false
            }
        ) {

            estadosDisponibles.forEach { estado ->

                DropdownMenuItem(
                    text = {
                        Text(estado.name)
                    },
                    onClick = {
                        alSeleccionar(estado)
                        abierto = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SelectorUbicacionGestion(
    ubicaciones: List<Ubicacion>,
    seleccionada: Ubicacion?,
    alSeleccionar: (Ubicacion) -> Unit
) {

    var abierto by remember {
        mutableStateOf(false)
    }

    Column {

        OutlinedTextField(
            value = seleccionada?.nombre ?: "",
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Nueva ubicación")
            },
            readOnly = true,
            trailingIcon = {

                IconButton(
                    onClick = {
                        abierto = true
                    }
                ) {
                    Text("▼")
                }
            }
        )

        DropdownMenu(
            expanded = abierto,
            onDismissRequest = {
                abierto = false
            }
        ) {

            ubicaciones.forEach { ubicacion ->

                DropdownMenuItem(
                    text = {
                        Text(ubicacion.nombre)
                    },
                    onClick = {
                        alSeleccionar(ubicacion)
                        abierto = false
                    }
                )
            }
        }
    }
}
