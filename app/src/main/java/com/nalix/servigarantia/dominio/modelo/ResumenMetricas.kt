package com.nalix.servigarantia.dominio.modelo

data class ResumenMetricas(
    val totalExpedientes: Int = 0,

    val expedientesAbiertos: Int = 0,

    val expedientesCerrados: Int = 0,

    val expedientesPorEstado: Map<EstadoGarantia, Int> =
        emptyMap(),

    val tiempoMedioTramitacionMs: Long? = null,

    val tiempoMedioHastaRevisionMs: Long? = null,

    val tiempoMedioHastaSatMs: Long? = null,

    val tiempoMedioEnSatMs: Long? = null,

    val tiempoMedioReparacionMs: Long? = null,

    val tiempoMedioEsperaMs: Long? = null,

    val expedientesSinActividad: List<ExpedienteSinActividad> =
        emptyList()
)