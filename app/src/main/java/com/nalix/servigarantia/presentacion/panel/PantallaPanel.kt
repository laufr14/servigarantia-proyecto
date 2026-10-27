package com.nalix.servigarantia.presentacion.panel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nalix.servigarantia.R
import com.nalix.servigarantia.dominio.modelo.Cliente
import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.modelo.Producto
import com.nalix.servigarantia.dominio.modelo.RolUsuario
import com.nalix.servigarantia.dominio.modelo.Ubicacion
import com.nalix.servigarantia.ui.componentes.EtiquetaEstadoGarantia
import com.nalix.servigarantia.ui.componentes.nombreEstadoGarantia
import com.nalix.servigarantia.ui.theme.AmbarContenedor
import com.nalix.servigarantia.ui.theme.AmbarSobreContenedor
import com.nalix.servigarantia.ui.theme.FormaContenedorIcono
import com.nalix.servigarantia.ui.theme.FormaEtiqueta
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PantallaPanel(
    viewModel: PanelViewModel,
    usuarioId: String,
    rol: RolUsuario?,
    alCrearGarantia: () -> Unit,
    alGestionarGarantias: () -> Unit,
    alVerMetricas: () -> Unit,
    alVerDetalleGarantia: (String) -> Unit,
    alContinuarIntervencion: (String) -> Unit,
    alCerrarSesion: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val colores = MaterialTheme.colorScheme
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, usuarioId, rol) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && usuarioId.isNotBlank()) {
                viewModel.cargarPanel(usuarioId, rol)
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        containerColor = colores.background
    ) { paddingValues ->
        when {
            estado.cargando && (rol == RolUsuario.TECNICO || estado.resumen == null) -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            estado.error != null && (rol == RolUsuario.TECNICO || estado.resumen == null) -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    TarjetaSimple {
                        Text(
                            text = "No se ha podido cargar el panel",
                            style = MaterialTheme.typography.titleMedium,
                            color = colores.onSurface,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = estado.error.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colores.onSurfaceVariant
                        )
                    }
                }
            }

            else -> {
                val resumen = estado.resumen
                val usuario = estado.usuario
                val nombreUsuario = usuario?.nombre?.takeIf { it.isNotBlank() } ?: "Usuario"
                val iniciales = iniciales(nombreUsuario)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(
                        start = 22.dp,
                        end = 22.dp,
                        top = 26.dp,
                        bottom = 112.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (rol == RolUsuario.TECNICO) {
                        val trabajo = estado.trabajoAsignado
                        item {
                            EncabezadoTrabajoTecnico(
                                nombre = usuario?.nombre.orEmpty(),
                                alCerrarSesion = alCerrarSesion
                            )
                        }
                        item {
                            EncabezadoSeccion(
                                titulo = "Trabajo actual",
                                accion = "${trabajo.size} asignados",
                                accionColor = colores.primary
                            )
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TarjetaMetrica(
                                    valor = trabajo.count {
                                        it.estado == EstadoGarantia.RECEIVED_BY_SERVICE
                                    }.toString(),
                                    etiqueta = "Pendientes de diagnóstico",
                                    icono = Icons.Default.AccessTime,
                                    colorIcono = colores.primary,
                                    colorFondoIcono = colores.primaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TarjetaMetrica(
                                    valor = trabajo.count {
                                        it.estado == EstadoGarantia.IN_REPAIR
                                    }.toString(),
                                    etiqueta = "En reparación",
                                    icono = Icons.Default.VerifiedUser,
                                    colorIcono = colores.tertiary,
                                    colorFondoIcono = colores.tertiaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (trabajo.isEmpty()) {
                            item {
                                TarjetaSimple {
                                    Text(
                                        text = "No tienes expedientes asignados.",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colores.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Cuando se te asigne un expediente, aparecerá aquí.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colores.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(trabajo, key = { "tecnico-${it.id}" }) { expediente ->
                                TarjetaTrabajoTecnico(
                                    expediente = expediente,
                                    producto = estado.productos.firstOrNull {
                                        it.id == expediente.productoId
                                    },
                                    ubicacion = estado.ubicaciones.firstOrNull {
                                        it.id == expediente.ubicacionActualId
                                    },
                                    alVerDetalle = {
                                        alVerDetalleGarantia(expediente.id)
                                    },
                                    alContinuar = {
                                        alContinuarIntervencion(expediente.id)
                                    }
                                )
                            }
                        }
                    } else {
                    item {
                        EncabezadoDashboard(
                            nombreUsuario = nombreUsuario,
                            iniciales = iniciales,
                            rol = rol,
                            alCerrarSesion = alCerrarSesion
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            TarjetaMetrica(
                                valor = resumen?.expedientesAbiertos?.toString() ?: "0",
                                etiqueta = "Expedientes abiertos",
                                icono = Icons.Default.AccessTime,
                                colorIcono = colores.primary,
                                colorFondoIcono = colores.primaryContainer,
                                modifier = Modifier.weight(1f)
                            )

                            TarjetaMetrica(
                                valor = resumen?.expedientesCerrados?.toString() ?: "0",
                                etiqueta = "Expedientes cerrados",
                                icono = Icons.Default.CheckCircle,
                                colorIcono = colores.tertiary,
                                colorFondoIcono = colores.tertiaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            TarjetaMetrica(
                                valor = estado.casosRequierenAtencion.toString(),
                                etiqueta = "Requieren atención",
                                icono = Icons.Default.Warning,
                                colorIcono = colores.error,
                                colorFondoIcono = colores.errorContainer,
                                modifier = Modifier.weight(1f)
                            )

                            TarjetaMetrica(
                                valor = resumen?.expedientesSinActividad?.size?.toString() ?: "0",
                                etiqueta = "Sin actividad (+48h)",
                                icono = Icons.Default.Inbox,
                                colorIcono = colores.onSurfaceVariant,
                                colorFondoIcono = colores.surfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        if (rol == RolUsuario.ATENCION_CLIENTE) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                AccionRapida(
                                    titulo = "Nueva garantía",
                                    descripcion = "Crear expediente",
                                    icono = Icons.Default.Add,
                                    alPulsar = alCrearGarantia,
                                    modifier = Modifier.weight(1f)
                                )
                                AccionRapida(
                                    titulo = "Buscar expedientes",
                                    descripcion = "Ver todos los casos",
                                    icono = Icons.Default.Search,
                                    alPulsar = alGestionarGarantias,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            AccionRapida(
                                titulo = "Buscar expedientes",
                                descripcion = "Ver todos los casos",
                                icono = Icons.Default.Search,
                                alPulsar = alGestionarGarantias,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (
                        rol == RolUsuario.ATENCION_CLIENTE &&
                        estado.expedientesClienteNotificado.isNotEmpty()
                    ) {
                        item {
                            EncabezadoSeccion(
                                titulo = "Avisos de seguimiento",
                                accion = "${estado.expedientesClienteNotificado.size} casos",
                                accionColor = colores.primary
                            )
                        }

                        item {
                            TarjetaSimple {
                                Text(
                                    text = "El cliente ya fue notificado. Estos expedientes requieren seguimiento de Atención al cliente.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colores.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "La notificación no registra la entrega física del producto.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colores.onSurfaceVariant
                                )
                            }
                        }

                        items(
                            items = estado.expedientesClienteNotificado,
                            key = { "cliente-notificado-${it.id}" }
                        ) { expediente ->
                            TarjetaExpediente(
                                expediente = expediente,
                                clientes = estado.clientes,
                                productos = estado.productos,
                                ubicaciones = estado.ubicaciones,
                                alPulsar = {
                                    alVerDetalleGarantia(expediente.id)
                                }
                            )
                        }
                    }

                    if (rol == RolUsuario.RESPONSABLE) {
                        item {
                            AccionAncha(
                                titulo = "Consultar métricas",
                                descripcion = "Ver actividad, tiempos medios y alertas",
                                icono = Icons.Default.VerifiedUser,
                                alPulsar = alVerMetricas
                            )
                        }
                    }

                    val alertas = resumen?.expedientesSinActividad.orEmpty().take(2)

                    item {
                        EncabezadoSeccion(
                            titulo = "Requiere atención",
                            accion = if (alertas.isNotEmpty()) "${alertas.size} casos" else "0 casos",
                            accionColor = if (alertas.isNotEmpty()) colores.error else colores.onSurfaceVariant
                        )
                    }

                    if (alertas.isEmpty()) {
                        item {
                            TarjetaSimple {
                                Text(
                                    text = "Todo al día",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colores.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "No hay expedientes abiertos con más de 48 horas sin actividad.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colores.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(
                            items = alertas,
                            key = { "alerta-${it.expediente.id}" }
                        ) { alerta ->
                            TarjetaAlerta(
                                expediente = alerta.expediente,
                                horasSinActividad = alerta.horasSinActividad,
                                productos = estado.productos,
                                ubicaciones = estado.ubicaciones,
                                alPulsar = alGestionarGarantias
                            )
                        }
                    }

                    item {
                        EncabezadoSeccion(
                            titulo = "Expedientes recientes",
                            accion = "Ver todos",
                            accionColor = colores.primary,
                            alPulsarAccion = alGestionarGarantias
                        )
                    }

                    if (estado.expedientesRecientes.isEmpty()) {
                        item {
                            TarjetaSimple {
                                Text(
                                    text = "No hay expedientes recientes.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colores.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(
                            items = estado.expedientesRecientes,
                            key = { "reciente-${it.id}" }
                        ) { expediente ->
                            TarjetaExpediente(
                                expediente = expediente,
                                clientes = estado.clientes,
                                productos = estado.productos,
                                ubicaciones = estado.ubicaciones,
                                alPulsar = alGestionarGarantias
                            )
                        }
                    }
                    }
                }
            }
        }
    }
}

@Composable
private fun EncabezadoTrabajoTecnico(
    nombre: String,
    alCerrarSesion: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Mi trabajo",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Consulta tus tareas y continúa donde lo dejaste.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (nombre.isNotBlank()) {
                Text(
                    text = nombre,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        AccesoCuenta(
            iniciales = iniciales(nombre),
            alCerrarSesion = alCerrarSesion
        )
    }
}

@Composable
private fun TarjetaTrabajoTecnico(
    expediente: ExpedienteGarantia,
    producto: Producto?,
    ubicacion: Ubicacion?,
    alVerDetalle: () -> Unit,
    alContinuar: () -> Unit
) {
    TarjetaSimple {
        Text(
            text = producto?.nombreVisible() ?: "Producto sin identificar",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = expediente.id,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        EtiquetaEstadoGarantia(estado = expediente.estado, compacta = true)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = expediente.descripcion.ifBlank { "Sin descripción del problema." },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Prioridad ${expediente.prioridad} · ${ubicacion?.nombre ?: "Ubicación sin registrar"}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Actualizado ${formatearFecha(expediente.fechaActualizacion)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = alVerDetalle) { Text("Ver detalle") }
            Button(onClick = alContinuar) { Text("Continuar intervención") }
        }
    }
}

@Composable
private fun EncabezadoDashboard(
    nombreUsuario: String,
    iniciales: String,
    rol: RolUsuario?,
    alCerrarSesion: () -> Unit
) {
    val colores = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Image(
            painter = painterResource(id = R.drawable.icono_original),
            contentDescription = "ServiGarantía",
            modifier = Modifier.size(46.dp),
            contentScale = ContentScale.Fit
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Buenas tardes,",
                style = MaterialTheme.typography.bodyMedium,
                color = colores.onSurfaceVariant
            )

            Text(
                text = nombreUsuario,
                style = MaterialTheme.typography.headlineSmall,
                color = colores.onBackground,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Surface(
                shape = FormaEtiqueta,
                color = colores.primaryContainer,
                contentColor = colores.primary
            ) {
                Text(
                    text = nombreRol(rol),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        AccesoCuenta(
            iniciales = iniciales,
            alCerrarSesion = alCerrarSesion
        )
    }
}

@Composable
private fun AccesoCuenta(
    iniciales: String,
    alCerrarSesion: () -> Unit
) {
    var menuVisible by remember { mutableStateOf(false) }
    var confirmarCierre by remember { mutableStateOf(false) }

    Box {
        Surface(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .clickable { menuVisible = true },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = iniciales,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        DropdownMenu(
            expanded = menuVisible,
            onDismissRequest = { menuVisible = false }
        ) {
            DropdownMenuItem(
                text = { Text("Cerrar sesión") },
                onClick = {
                    menuVisible = false
                    confirmarCierre = true
                }
            )
        }
    }

    if (confirmarCierre) {
        AlertDialog(
            onDismissRequest = { confirmarCierre = false },
            title = { Text("¿Cerrar sesión?") },
            text = {
                Text("Tendrás que volver a iniciar sesión para acceder a la aplicación.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarCierre = false
                        alCerrarSesion()
                    }
                ) {
                    Text("Cerrar sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCierre = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaMetrica(
    valor: String,
    etiqueta: String,
    icono: ImageVector,
    colorIcono: Color,
    colorFondoIcono: Color,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.height(146.dp),
        shape = MaterialTheme.shapes.large,
        color = colores.surface,
        border = BorderStroke(1.dp, colores.outlineVariant),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = FormaContenedorIcono,
                color = colorFondoIcono,
                contentColor = colorIcono
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icono,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column {
                Text(
                    text = valor,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colores.onSurface,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = etiqueta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colores.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AccionRapida(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme

    Surface(
        modifier = modifier
            .height(76.dp)
            .clickable(onClick = alPulsar),
        shape = MaterialTheme.shapes.large,
        color = colores.surface,
        border = BorderStroke(1.dp, colores.outlineVariant),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = FormaContenedorIcono,
                color = colores.primaryContainer,
                contentColor = colores.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icono,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleSmall,
                    color = colores.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = colores.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AccionAncha(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    alPulsar: () -> Unit
) {
    val colores = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = alPulsar),
        shape = MaterialTheme.shapes.large,
        color = colores.surface,
        border = BorderStroke(1.dp, colores.outlineVariant),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = FormaContenedorIcono,
                color = colores.primaryContainer,
                contentColor = colores.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icono,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleSmall,
                    color = colores.onSurface,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = colores.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = colores.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EncabezadoSeccion(
    titulo: String,
    accion: String,
    accionColor: Color,
    alPulsarAccion: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = accion,
            modifier = if (alPulsarAccion != null) {
                Modifier.clickable(onClick = alPulsarAccion)
            } else {
                Modifier
            },
            style = MaterialTheme.typography.bodyMedium,
            color = accionColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun TarjetaAlerta(
    expediente: ExpedienteGarantia,
    horasSinActividad: Long,
    productos: List<Producto>,
    ubicaciones: List<Ubicacion>,
    alPulsar: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    val producto = productos.firstOrNull { it.id == expediente.productoId }
    val ubicacion = ubicaciones.firstOrNull { it.id == expediente.ubicacionActualId }
    val nombreProducto = producto?.nombreVisible() ?: expediente.productoId

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = alPulsar),
        shape = MaterialTheme.shapes.large,
        color = colores.surface,
        border = BorderStroke(1.dp, colores.outlineVariant),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = FormaContenedorIcono,
                color = colores.errorContainer,
                contentColor = colores.error
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = nombreProducto,
                        style = MaterialTheme.typography.titleSmall,
                        color = colores.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "hace ${formatearDias(horasSinActividad)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colores.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = expediente.id,
                    style = MaterialTheme.typography.bodySmall,
                    color = colores.onSurfaceVariant,
                    maxLines = 1
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = colores.onSurfaceVariant
                    )

                    Text(
                        text = ubicacion?.nombre ?: expediente.ubicacionActualId,
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            EtiquetaEstadoGarantia(
                estado = expediente.estado,
                compacta = true
            )

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = colores.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TarjetaExpediente(
    expediente: ExpedienteGarantia,
    clientes: List<Cliente>,
    productos: List<Producto>,
    ubicaciones: List<Ubicacion>,
    alPulsar: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    val cliente = clientes.firstOrNull { it.id == expediente.clienteId }
    val producto = productos.firstOrNull { it.id == expediente.productoId }
    val ubicacion = ubicaciones.firstOrNull { it.id == expediente.ubicacionActualId }
    val nombreProducto = producto?.nombreVisible() ?: expediente.productoId
    val inicialesProducto = producto?.inicialesProducto() ?: expediente.productoId.take(2).uppercase()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = alPulsar),
        shape = MaterialTheme.shapes.large,
        color = colores.surface,
        border = BorderStroke(1.dp, colores.outlineVariant),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                modifier = Modifier.size(54.dp),
                shape = FormaContenedorIcono,
                color = colores.primaryContainer,
                contentColor = colores.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = inicialesProducto,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = nombreProducto,
                            style = MaterialTheme.typography.titleSmall,
                            color = colores.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = cliente?.nombre ?: expediente.clienteId,
                            style = MaterialTheme.typography.bodySmall,
                            color = colores.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colores.onSurfaceVariant
                    )
                }

                EtiquetaEstadoGarantia(
                    estado = expediente.estado,
                    compacta = true
                )

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colores.outlineVariant)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = colores.onSurfaceVariant
                    )

                    Text(
                        text = ubicacion?.nombre ?: expediente.ubicacionActualId,
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "${expediente.id} · ${formatearFecha(expediente.fechaActualizacion)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaSimple(
    contenido: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = contenido
        )
    }
}

private fun nombreRol(rol: RolUsuario?): String {
    return when (rol) {
        RolUsuario.ATENCION_CLIENTE -> "Atención al cliente"
        RolUsuario.TECNICO -> "Área técnica"
        RolUsuario.RESPONSABLE -> "Responsable"
        null -> "Sin rol"
    }
}

private fun iniciales(nombre: String): String {
    return nombre
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "SG" }
}

private fun Producto.nombreVisible(): String {
    return listOf(marca, modelo)
        .filter { it.isNotBlank() }
        .joinToString(" ")
        .ifBlank { id }
}

private fun Producto.inicialesProducto(): String {
    val base = if (marca.isNotBlank()) marca else modelo
    return base
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .take(2)
        .ifBlank { "PR" }
}

private fun formatearDias(horas: Long): String {
    val dias = horas / 24L
    return if (dias > 0L) "${dias}d" else "${horas}h"
}

private fun formatearFecha(timestamp: Long): String {
    if (timestamp <= 0L) return "Sin fecha"

    return SimpleDateFormat(
        "dd MMM, HH:mm",
        Locale("es", "ES")
    ).format(Date(timestamp))
}
