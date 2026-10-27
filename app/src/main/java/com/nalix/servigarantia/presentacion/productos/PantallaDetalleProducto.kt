package com.nalix.servigarantia.presentacion.productos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.modelo.Producto
import com.nalix.servigarantia.dominio.modelo.Ubicacion
import com.nalix.servigarantia.ui.componentes.EtiquetaEstadoGarantia
import com.nalix.servigarantia.ui.componentes.TarjetaServi
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalleProducto(
    viewModel: ProductoDetalleViewModel,
    productoId: String,
    alVolver: () -> Unit,
    alVerHistorial: (String) -> Unit
) {
    val estado by viewModel.estado.collectAsState()

    LaunchedEffect(productoId) {
        viewModel.cargarDetalle(productoId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del producto") },
                navigationIcon = {
                    TextButton(onClick = alVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when {
            estado.cargando -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            estado.error != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = estado.error ?: "No se pudo cargar el producto.",
                        color = MaterialTheme.colorScheme.error
                    )
                    TextButton(onClick = { viewModel.cargarDetalle(productoId) }) {
                        Text("Reintentar")
                    }
                }
            }

            estado.detalle != null -> {
                val detalle = estado.detalle!!
                val abiertos = detalle.expedientes.filter {
                    it.estado != EstadoGarantia.CLOSED &&
                            it.estado != EstadoGarantia.REJECTED
                }
                val finalizados = detalle.expedientes.filter {
                    it.estado == EstadoGarantia.CLOSED ||
                            it.estado == EstadoGarantia.REJECTED
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(
                        horizontal = 20.dp,
                        vertical = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        ResumenProducto(detalle.producto)
                    }

                    item {
                        InformacionProducto(detalle.producto)
                    }

                    item {
                        Text(
                            text = "Garantías relacionadas",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (detalle.expedientes.isEmpty()) {
                        item {
                            TarjetaServi {
                                Text(
                                    text = "No hay expedientes de garantía vinculados a este producto.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        if (abiertos.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Activos",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            items(abiertos, key = { it.id }) { expediente ->
                                TarjetaExpedienteRelacionado(
                                    expediente = expediente,
                                    ubicaciones = detalle.ubicaciones,
                                    alVerHistorial = {
                                        alVerHistorial(expediente.id)
                                    }
                                )
                            }
                        }

                        if (finalizados.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Finalizados",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            items(finalizados, key = { it.id }) { expediente ->
                                TarjetaExpedienteRelacionado(
                                    expediente = expediente,
                                    ubicaciones = detalle.ubicaciones,
                                    alVerHistorial = {
                                        alVerHistorial(expediente.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No se encontró el producto solicitado.")
                }
            }
        }
    }
}

@Composable
private fun ResumenProducto(producto: Producto) {
    val nombre = listOf(producto.marca, producto.modelo)
        .filter(String::isNotBlank)
        .joinToString(" ")
        .ifBlank { "Producto sin nombre" }

    TarjetaServi {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Inventory2,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            Text(nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InformacionProducto(producto: Producto) {
    TarjetaServi {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Información del producto",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            FilaDato("Marca", producto.marca.ifBlank { "No registrada" })
            FilaDato("Modelo", producto.modelo.ifBlank { "No registrado" })
            FilaDato("Número de serie", producto.numeroSerie.ifBlank { "No registrado" })
            FilaDato(
                "Fecha de compra",
                producto.fechaCompra.takeIf { it > 0L }?.let(::formatearFecha)
                    ?: "No registrada"
            )
        }
    }
}

@Composable
private fun TarjetaExpedienteRelacionado(
    expediente: ExpedienteGarantia,
    ubicaciones: List<Ubicacion>,
    alVerHistorial: () -> Unit
) {
    val ubicacion = ubicaciones
        .firstOrNull { it.id == expediente.ubicacionActualId }
        ?.nombre
        ?.takeIf(String::isNotBlank)
        ?: expediente.ubicacionActualId.takeIf(String::isNotBlank)
        ?: "No registrada"

    TarjetaServi {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Expediente #${expediente.id}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            EtiquetaEstadoGarantia(expediente.estado)
            FilaDato(
                "Apertura",
                expediente.fechaApertura.takeIf { it > 0L }?.let(::formatearFecha)
                    ?: "No registrada"
            )
            FilaDato("Ubicación del expediente", ubicacion)
            Button(
                onClick = alVerHistorial,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ver historial")
            }
        }
    }
}

@Composable
private fun FilaDato(
    etiqueta: String,
    valor: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = etiqueta,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valor,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}

private fun formatearFecha(fecha: Long): String {
    return SimpleDateFormat("dd/MM/yyyy", Locale("es", "ES"))
        .format(Date(fecha))
}
