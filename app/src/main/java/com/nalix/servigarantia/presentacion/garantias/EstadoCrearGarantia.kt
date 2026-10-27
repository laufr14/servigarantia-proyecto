package com.nalix.servigarantia.presentacion.garantias

import com.nalix.servigarantia.dominio.modelo.Cliente
import com.nalix.servigarantia.dominio.modelo.EventoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.modelo.Producto
import com.nalix.servigarantia.dominio.modelo.Ubicacion

data class EstadoCrearGarantia(
    val clientes: List<Cliente> = emptyList(),
    val productos: List<Producto> = emptyList(),
    val ubicaciones: List<Ubicacion> = emptyList(),
    val expedientes: List<ExpedienteGarantia> = emptyList(),

    val clienteSeleccionado: Cliente? = null,
    val productoSeleccionado: Producto? = null,
    val ubicacionSeleccionada: Ubicacion? = null,

    val descripcion: String = "",

    val cargando: Boolean = false,
    val error: String? = null,
    val expedienteCreado: Boolean = false,
    val expedienteCreadoId: String? = null,
    val expedienteActualizado: ExpedienteGarantia? = null,
    val expedienteSeleccionado: ExpedienteGarantia? = null,

    // Pantalla historial
    val eventosHistorial: List<EventoGarantia> = emptyList(),


    val historialesPorExpediente: Map<String, List<EventoGarantia>> = emptyMap(),
    val historialesCargando: Set<String> = emptySet(),
    val erroresHistorialPorExpediente: Map<String, String> = emptyMap()
)