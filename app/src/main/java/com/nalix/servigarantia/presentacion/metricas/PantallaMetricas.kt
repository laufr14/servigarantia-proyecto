package com.nalix.servigarantia.presentacion.metricas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteSinActividad
import com.nalix.servigarantia.ui.componentes.EtiquetaEstadoGarantia
import com.nalix.servigarantia.ui.componentes.nombreEstadoGarantia
import com.nalix.servigarantia.ui.theme.AmbarAviso
import com.nalix.servigarantia.ui.theme.AmbarAvisoOscuro
import com.nalix.servigarantia.ui.theme.BordeSutil
import com.nalix.servigarantia.ui.theme.BordeSutilOscuro
import com.nalix.servigarantia.ui.theme.MentaClara
import com.nalix.servigarantia.ui.theme.RojoContenedor
import com.nalix.servigarantia.ui.theme.RojoContenedorOscuro
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMetricas(
    viewModel: MetricasViewModel,
    alVolver: () -> Unit,
    alVerExpediente: (String) -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val resumen = estado.resumen

    LaunchedEffect(Unit) {
        viewModel.cargarMetricas()
    }

    val colores = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colores.background,
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Métricas",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Panel de gestión",
                            style = MaterialTheme.typography.bodySmall,
                            color = colores.onSurfaceVariant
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
                actions = {
                    IconButton(
                        onClick = { viewModel.cargarMetricas() },
                        enabled = !estado.cargando
                    ) {
                        if (estado.cargando && resumen != null) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Actualizar métricas",
                                tint = colores.primary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colores.background
                )
            )
        }
    ) { padding ->
        when {
            estado.cargando && resumen == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Cargando métricas…",
                            color = colores.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            resumen == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CardSuperficie(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "No se han podido cargar las métricas",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = estado.error
                                    ?: "Comprueba la conexión e inténtalo de nuevo.",
                                color = colores.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = {
                                    viewModel.limpiarError()
                                    viewModel.cargarMetricas()
                                },
                                enabled = !estado.cargando,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
            }

            else -> {
                val datos = resumen
                val maximoEstado = maxOf(
                    1,
                    datos.expedientesPorEstado.values.maxOrNull() ?: 0
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (estado.error != null) {
                        item {
                            Surface(
                                color = colores.errorContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = estado.error.orEmpty(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    color = colores.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Resumen de actividad",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TarjetaIndicador(
                                titulo = "Expedientes totales",
                                valor = datos.totalExpedientes.toString(),
                                detalle = "Registrados",
                                icono = Icons.Outlined.Assessment,
                                modifier = Modifier.weight(1f)
                            )
                            TarjetaIndicador(
                                titulo = "Abiertos",
                                valor = datos.expedientesAbiertos.toString(),
                                detalle = "En curso",
                                icono = Icons.Outlined.AccessTime,
                                modifier = Modifier.weight(1f),
                                acentoAviso = true
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TarjetaIndicador(
                                titulo = "Cerrados",
                                valor = datos.expedientesCerrados.toString(),
                                detalle = "Finalizados",
                                icono = Icons.Outlined.CheckCircle,
                                modifier = Modifier.weight(1f),
                                acentoExito = true
                            )
                            TarjetaIndicador(
                                titulo = "Requieren atención",
                                valor = datos.expedientesSinActividad.size.toString(),
                                detalle = "Más de 48 h",
                                icono = Icons.Outlined.WarningAmber,
                                modifier = Modifier.weight(1f),
                                acentoCritico = datos.expedientesSinActividad.isNotEmpty()
                            )
                        }
                    }

                    item {
                        EncabezadoSeccion(
                            titulo = "Tiempos medios",
                            subtitulo = "Duración promedio de las etapas"
                        )
                        CardSuperficie(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(
                                    horizontal = 16.dp,
                                    vertical = 4.dp
                                )
                            ) {
                                FilaDuracion(
                                    titulo = "Tramitación total",
                                    duracionMs = datos.tiempoMedioTramitacionMs,
                                    destacar = true
                                )
                                SeparadorSuave()
                                FilaDuracion(
                                    titulo = "Hasta la revisión",
                                    duracionMs = datos.tiempoMedioHastaRevisionMs
                                )
                                SeparadorSuave()
                                FilaDuracion(
                                    titulo = "Hasta el envío al SAT",
                                    duracionMs = datos.tiempoMedioHastaSatMs
                                )
                                SeparadorSuave()
                                FilaDuracion(
                                    titulo = "Tiempo en el SAT",
                                    duracionMs = datos.tiempoMedioEnSatMs
                                )
                                SeparadorSuave()
                                FilaDuracion(
                                    titulo = "Tiempo de reparación",
                                    duracionMs = datos.tiempoMedioReparacionMs
                                )
                                SeparadorSuave()
                                FilaDuracion(
                                    titulo = "Tiempo de espera",
                                    duracionMs = datos.tiempoMedioEsperaMs
                                )
                            }
                        }
                    }

                    item {
                        EncabezadoSeccion(
                            titulo = "Distribución por estado",
                            subtitulo = "Expedientes registrados en cada etapa"
                        )
                        CardSuperficie(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(13.dp)
                            ) {
                                EstadoGarantia.entries.forEach { estadoGarantia ->
                                    FilaEstado(
                                        estado = estadoGarantia,
                                        cantidad = datos.expedientesPorEstado[estadoGarantia] ?: 0,
                                        maximo = maximoEstado
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Requieren atención",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Expedientes abiertos con más de 48 horas sin actividad.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colores.onSurfaceVariant
                                )
                            }
                            ContadorAtencion(datos.expedientesSinActividad.size)
                        }
                    }

                    if (datos.expedientesSinActividad.isEmpty()) {
                        item {
                            CardSuperficie(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "Todo al día",
                                        color = colores.tertiary,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "No hay expedientes abiertos que superen las 48 horas sin actividad.",
                                        color = colores.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    } else {
                        items(
                            items = datos.expedientesSinActividad,
                            key = { it.expediente.id }
                        ) { sinActividad ->
                            TarjetaSinActividad(
                                expedienteSinActividad = sinActividad,
                                alPulsar = { alVerExpediente(sinActividad.expediente.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardSuperficie(
    modifier: Modifier = Modifier,
    alPulsar: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val colores = MaterialTheme.colorScheme
    Card(
        modifier = modifier.then(
            if (alPulsar == null) Modifier
            else Modifier.clickable(onClick = alPulsar)
        ),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = colores.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, colores.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = contenido
        )
    }
}

@Composable
private fun EncabezadoSeccion(
    titulo: String,
    subtitulo: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitulo,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TarjetaIndicador(
    titulo: String,
    valor: String,
    detalle: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    acentoAviso: Boolean = false,
    acentoExito: Boolean = false,
    acentoCritico: Boolean = false
) {
    val colores = MaterialTheme.colorScheme
    val acento = when {
        acentoCritico -> colores.error
        acentoExito -> colores.tertiary
        acentoAviso -> colorAviso()
        else -> colores.primary
    }
    val fondoIcono = when {
        acentoCritico -> if (isSystemInDarkTheme()) RojoContenedorOscuro else RojoContenedor
        acentoExito -> colores.tertiaryContainer
        acentoAviso -> if (isSystemInDarkTheme()) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        }
        else -> MentaClara
    }

    CardSuperficie(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(fondoIcono),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = acento,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = valor,
                color = colores.onSurface,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = titulo,
                color = colores.onSurface,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = detalle,
                color = colores.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun FilaDuracion(
    titulo: String,
    duracionMs: Long?,
    destacar: Boolean = false
) {
    val colores = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = titulo,
            modifier = Modifier.weight(1f),
            color = if (destacar) colores.onSurface else colores.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (destacar) FontWeight.SemiBold else FontWeight.Normal
        )
        Text(
            text = formatearDuracion(duracionMs),
            color = if (duracionMs == null) colores.onSurfaceVariant else colores.primary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SeparadorSuave() {
    val borde = if (isSystemInDarkTheme()) BordeSutilOscuro else BordeSutil
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(borde)
    )
}

@Composable
private fun FilaEstado(
    estado: EstadoGarantia,
    cantidad: Int,
    maximo: Int
) {
    val colores = MaterialTheme.colorScheme
    val acento = colorEstado(estado)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = nombreEstadoGarantia(estado),
            modifier = Modifier.width(112.dp),
            color = colores.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(CircleShape)
                .background(colores.surfaceVariant)
        ) {
            if (cantidad > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((cantidad.toFloat() / maximo).coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(acento)
                )
            }
        }
        Text(
            text = cantidad.toString(),
            modifier = Modifier.width(24.dp),
            color = colores.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun colorEstado(estado: EstadoGarantia): Color {
    val colores = MaterialTheme.colorScheme
    return when (estado) {
        EstadoGarantia.REJECTED -> colores.error
        EstadoGarantia.WAITING,
        EstadoGarantia.DIAGNOSIS,
        EstadoGarantia.IN_REPAIR -> colorAviso()
        EstadoGarantia.APPROVED,
        EstadoGarantia.REPAIRED,
        EstadoGarantia.REPLACED,
        EstadoGarantia.RETURNED_TO_STORE,
        EstadoGarantia.CLOSED -> colores.tertiary
        else -> colores.primary
    }
}

@Composable
private fun colorAviso(): Color =
    if (isSystemInDarkTheme()) AmbarAvisoOscuro else AmbarAviso

@Composable
private fun ContadorAtencion(cantidad: Int) {
    val oscuro = isSystemInDarkTheme()
    val colores = MaterialTheme.colorScheme
    val fondo = when {
        cantidad == 0 -> colores.tertiaryContainer
        cantidad >= 3 -> if (oscuro) RojoContenedorOscuro else RojoContenedor
        else -> colores.secondaryContainer
    }
    val texto = when {
        cantidad == 0 -> colores.onTertiaryContainer
        cantidad >= 3 -> colores.onErrorContainer
        else -> colores.onSecondaryContainer
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = fondo,
        contentColor = texto
    ) {
        Text(
            text = "$cantidad casos",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TarjetaSinActividad(
    expedienteSinActividad: ExpedienteSinActividad,
    alPulsar: () -> Unit
) {
    val expediente = expedienteSinActividad.expediente
    val colores = MaterialTheme.colorScheme
    val oscuro = isSystemInDarkTheme()
    val horas = expedienteSinActividad.horasSinActividad
    val fondoAlerta = if (horas >= 72L) {
        if (oscuro) RojoContenedorOscuro else RojoContenedor
    } else {
        colores.secondaryContainer
    }
    val textoAlerta = if (horas >= 72L) {
        colores.onErrorContainer
    } else {
        colores.onSecondaryContainer
    }

    CardSuperficie(
        modifier = Modifier.fillMaxWidth(),
        alPulsar = alPulsar
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(if (oscuro) colores.errorContainer else RojoContenedor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccessTime,
                    contentDescription = "Inactividad",
                    tint = colores.error,
                    modifier = Modifier.size(19.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Expediente ${expediente.id}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colores.onSurface
                        )
                        Text(
                            text = "Cliente · ${expediente.clienteId.ifBlank { "No disponible" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colores.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = fondoAlerta,
                        contentColor = textoAlerta
                    ) {
                        Text(
                            text = "${formatearHoras(horas)} sin actividad",
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EtiquetaEstadoGarantia(
                        estado = expediente.estado,
                        compacta = true,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = "Último evento · ${formatearFecha(expedienteSinActividad.fechaUltimoEvento)}",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FilaReferencia(
                    etiqueta = "Producto",
                    valor = expediente.productoId
                )
                FilaReferencia(
                    etiqueta = "Ubicación",
                    valor = expediente.ubicacionActualId,
                    iconoUbicacion = true
                )

                if (expediente.descripcion.isNotBlank()) {
                    Text(
                        text = expediente.descripcion,
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaReferencia(
    etiqueta: String,
    valor: String,
    iconoUbicacion: Boolean = false
) {
    val colores = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconoUbicacion) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = colores.onSurfaceVariant
            )
        }
        Text(
            text = "$etiqueta · ${valor.ifBlank { "No disponible" }}",
            style = MaterialTheme.typography.bodySmall,
            color = colores.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatearDuracion(milisegundos: Long?): String {
    if (milisegundos == null) return "Sin datos"

    val minutosTotales = (milisegundos / 60_000L).coerceAtLeast(0L)
    val dias = minutosTotales / 1_440L
    val horas = (minutosTotales % 1_440L) / 60L
    val minutos = minutosTotales % 60L

    return when {
        dias > 0L -> "${dias} d ${horas} h"
        horas > 0L -> "${horas} h ${minutos} min"
        else -> "${minutos} min"
    }
}

private fun formatearHoras(horasTotales: Long): String {
    val dias = horasTotales / 24L
    val horas = horasTotales % 24L

    return if (dias > 0L) "${dias} d ${horas} h" else "${horasTotales} h"
}

private fun formatearFecha(timestamp: Long): String =
    SimpleDateFormat(
        "dd/MM/yyyy '·' HH:mm",
        Locale("es", "ES")
    ).format(Date(timestamp))