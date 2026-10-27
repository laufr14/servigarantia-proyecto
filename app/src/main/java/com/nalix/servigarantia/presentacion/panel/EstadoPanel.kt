package com.nalix.servigarantia.presentacion.panel

import com.nalix.servigarantia.dominio.modelo.Cliente
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.modelo.Producto
import com.nalix.servigarantia.dominio.modelo.ResumenMetricas
import com.nalix.servigarantia.dominio.modelo.Ubicacion
import com.nalix.servigarantia.dominio.modelo.Usuario

data class EstadoPanel(
    val usuario: Usuario? = null,
    val resumen: ResumenMetricas? = null,
    val casosRequierenAtencion: Int = 0,
    val expedientesRecientes: List<ExpedienteGarantia> = emptyList(),
    val trabajoAsignado: List<ExpedienteGarantia> = emptyList(),
    val clientes: List<Cliente> = emptyList(),
    val productos: List<Producto> = emptyList(),
    val ubicaciones: List<Ubicacion> = emptyList(),
    val expedientesClienteNotificado: List<ExpedienteGarantia> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null

    )
