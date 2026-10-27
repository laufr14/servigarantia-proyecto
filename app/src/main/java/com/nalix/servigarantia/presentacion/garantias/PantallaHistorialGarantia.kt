package com.nalix.servigarantia.presentacion.garantias

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.modelo.EventoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.modelo.Ubicacion
import com.nalix.servigarantia.presentacion.garantias.GarantiaViewModel
import com.nalix.servigarantia.ui.componentes.EtiquetaEstadoGarantia
import com.nalix.servigarantia.ui.componentes.TarjetaServi
import com.nalix.servigarantia.ui.componentes.nombreEstadoGarantia
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaHistorialGarantia(
    viewModel: GarantiaViewModel,
    expedienteId: String,
    alVolver: () -> Unit,
    alVerDetalle: (String) -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    var expedienteExpandidoId by remember(expedienteId) {
        mutableStateOf<String?>(expedienteId)
    }

    LaunchedEffect(expedienteId) {
        viewModel.cargarDatosGestion()
        viewModel.cargarHistorialExpandido(expedienteId)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Historial de garantías",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Trazabilidad de expedientes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 12.dp,
                end = 16.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Expedientes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pulsa una tarjeta para consultar sus eventos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (estado.cargando && estado.expedientes.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Cargando expedientes…",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (estado.expedientes.isEmpty()) {
                item {
                    TarjetaServi(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = estado.error
                                ?: "Todavía no hay expedientes registrados.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (estado.error != null) {
                            Button(
                                onClick = viewModel::cargarDatosGestion,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
            } else {
                items(
                    items = estado.expedientes.sortedByDescending {
                        it.fechaActualizacion.takeIf { fecha -> fecha > 0L }
                            ?: it.fechaApertura
                    },
                    key = { it.id }
                ) { expediente ->
                    val expandido = expedienteExpandidoId == expediente.id

                    TarjetaExpedienteHistorial(
                        expediente = expediente,
                        clienteNombre = estado.clientes
                            .firstOrNull { it.id == expediente.clienteId }
                            ?.nombre
                            ?.takeIf(String::isNotBlank),
                        productoNombre = estado.productos
                            .firstOrNull { it.id == expediente.productoId }
                            ?.let { producto ->
                                listOf(producto.marca, producto.modelo)
                                    .filter(String::isNotBlank)
                                    .joinToString(" ")
                                    .takeIf(String::isNotBlank)
                            },
                        ubicacionNombre = estado.ubicaciones
                            .firstOrNull { it.id == expediente.ubicacionActualId }
                            ?.nombre
                            ?.takeIf(String::isNotBlank),
                        ubicaciones = estado.ubicaciones,
                        expandido = expandido,
                        eventos = estado.historialesPorExpediente[expediente.id],
                        cargandoHistorial = expediente.id in estado.historialesCargando,
                        errorHistorial = estado.erroresHistorialPorExpediente[expediente.id],
                        alAlternar = {
                            if (expandido) {
                                expedienteExpandidoId = null
                            } else {
                                expedienteExpandidoId = expediente.id
                                viewModel.cargarHistorialExpandido(expediente.id)
                            }
                        },
                        alReintentar = {
                            viewModel.cargarHistorialExpandido(expediente.id)
                        },
                        alVerDetalle = {
                            alVerDetalle(expediente.id)
                        }
                    )
                }

                if (
                    expedienteId.isNotBlank() &&
                    estado.expedientes.none { it.id == expedienteId } &&
                    !estado.cargando
                ) {
                    item {
                        Text(
                            text = "No se encontró el expediente solicitado ($expedienteId).",
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaExpedienteHistorial(
    expediente: ExpedienteGarantia,
    clienteNombre: String?,
    productoNombre: String?,
    ubicacionNombre: String?,
    ubicaciones: List<Ubicacion>,
    expandido: Boolean,
    eventos: List<EventoGarantia>?,
    cargandoHistorial: Boolean,
    errorHistorial: String?,
    alAlternar: () -> Unit,
    alReintentar: () -> Unit,
    alVerDetalle: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    val fecha = expediente.fechaActualizacion
        .takeIf { it > 0L }
        ?: expediente.fechaApertura

    TarjetaServi(
        modifier = Modifier.fillMaxWidth(),
        contenidoInterior = PaddingValues(0.dp),
        alPulsar = alAlternar
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = productoNombre ?: "Producto no disponible",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colores.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "#${expediente.id}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = clienteNombre ?: "Cliente no disponible",
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = if (expandido) {
                        Icons.Default.ExpandLess
                    } else {
                        Icons.Default.ExpandMore
                    },
                    contentDescription = if (expandido) {
                        "Contraer historial"
                    } else {
                        "Expandir historial"
                    },
                    tint = colores.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EtiquetaEstadoGarantia(
                    estado = expediente.estado,
                    compacta = true
                )
                Text(
                    text = fecha.takeIf { it > 0L }
                        ?.let(::formatearFechaHistorial)
                        ?: "Fecha no disponible",
                    style = MaterialTheme.typography.labelSmall,
                    color = colores.onSurfaceVariant
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = colores.onSurfaceVariant
                )
                Text(
                    text = ubicacionNombre ?: "Ubicación no disponible",
                    style = MaterialTheme.typography.bodySmall,
                    color = colores.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (expandido) {
                androidx.compose.material3.HorizontalDivider(
                    color = colores.outlineVariant
                )
                Text(
                    text = "Trazabilidad completa",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colores.onSurface
                )

                when {
                    cargandoHistorial -> Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Cargando eventos…",
                            style = MaterialTheme.typography.bodySmall,
                            color = colores.onSurfaceVariant
                        )
                    }

                    errorHistorial != null -> Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = errorHistorial,
                            color = colores.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(
                            onClick = alReintentar,
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Reintentar")
                        }
                    }

                    eventos.isNullOrEmpty() -> Text(
                        text = "No hay eventos registrados.",
                        modifier = Modifier.padding(vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant
                    )

                    else -> {
                        Text(
                            text = "${eventos.size} eventos registrados",
                            style = MaterialTheme.typography.bodySmall,
                            color = colores.onSurfaceVariant
                        )
                        eventos.forEachIndexed { index, evento ->
                            EventoHistorialCompacto(
                                evento = evento,
                                ubicacionNombre = ubicaciones
                                    .firstOrNull { it.id == evento.ubicacionId }
                                    ?.nombre
                                    ?.takeIf(String::isNotBlank)
                                    ?: "Ubicación no disponible",
                                ultimo = index == eventos.lastIndex
                            )
                        }
                    }
                }

                TextButton(
                    onClick = alVerDetalle,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Abrir expediente")
                }
            }
        }
    }
}

@Composable
private fun EventoHistorialCompacto(
    evento: EventoGarantia,
    ubicacionNombre: String,
    ultimo: Boolean
) {
    val colores = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                modifier = Modifier.size(28.dp),
                shape = CircleShape,
                color = colores.primaryContainer
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = null,
                    modifier = Modifier.padding(6.dp),
                    tint = colores.primary
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = evento.estado.nombreEstadoGarantiaHistorial(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colores.onSurface
                )
                Text(
                    text = evento.fechaHora
                        .takeIf { it > 0L }
                        ?.let(::formatearFechaHistorial)
                        ?: "Fecha no disponible",
                    style = MaterialTheme.typography.labelSmall,
                    color = colores.onSurfaceVariant
                )
                Text(
                    text = ubicacionNombre,
                    style = MaterialTheme.typography.bodySmall,
                    color = colores.onSurfaceVariant
                )
            }
        }

        if (evento.observacion.isNotBlank()) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = colores.surfaceVariant
            ) {
                Text(
                    text = evento.observacion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = colores.onSurfaceVariant
                )
            }
        }

        if (!ultimo) {
            androidx.compose.material3.HorizontalDivider(
                modifier = Modifier.padding(start = 37.dp, top = 4.dp),
                color = colores.outlineVariant.copy(alpha = 0.7f)
            )
        }
    }
}

private fun EstadoGarantia.nombreEstadoGarantiaHistorial(): String =
    when (this) {
        EstadoGarantia.RECEIVED -> "Recepción del producto"
        EstadoGarantia.UNDER_REVIEW -> "Revisión de garantía"
        EstadoGarantia.APPROVED -> "Garantía aprobada"
        EstadoGarantia.REJECTED -> "Garantía rechazada"
        EstadoGarantia.SENT_TO_SERVICE -> "Enviado al SAT"
        EstadoGarantia.RECEIVED_BY_SERVICE -> "Recepción por SAT"
        EstadoGarantia.DIAGNOSIS -> "Diagnóstico iniciado"
        EstadoGarantia.IN_REPAIR -> "Reparación iniciada"
        EstadoGarantia.WAITING -> "En espera"
        EstadoGarantia.REPAIRED -> "Reparación completada"
        EstadoGarantia.REPLACED -> "Producto sustituido"
        EstadoGarantia.RETURNED_TO_STORE -> "Devuelto a tienda"
        EstadoGarantia.CUSTOMER_NOTIFIED -> "Cliente notificado"
        EstadoGarantia.CLOSED -> "Expediente cerrado"
    }

private fun formatearFechaHistorial(timestamp: Long): String =
    SimpleDateFormat(
        "dd MMM yyyy · HH:mm",
        Locale.forLanguageTag("es-ES")
    ).format(Date(timestamp))
