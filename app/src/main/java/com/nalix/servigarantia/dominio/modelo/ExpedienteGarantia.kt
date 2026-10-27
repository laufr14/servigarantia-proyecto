package com.nalix.servigarantia.dominio.modelo

data class ExpedienteGarantia(
    val id: String = "",
    val clienteId: String = "",
    val productoId: String = "",
    val estado: EstadoGarantia = EstadoGarantia.RECEIVED,
    val ubicacionActualId: String = "",
    val servicioTecnicoId: String? = null,
    val tecnicoAsignadoId: String? = null,
    val descripcion: String = "",
    val prioridad: String = "Media",
    val fechaApertura: Long = 0L,
    val fechaActualizacion: Long = 0L
)
