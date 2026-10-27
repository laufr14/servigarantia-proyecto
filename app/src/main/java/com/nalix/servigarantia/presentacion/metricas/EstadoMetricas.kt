package com.nalix.servigarantia.presentacion.metricas

import com.nalix.servigarantia.dominio.modelo.ResumenMetricas

data class EstadoMetricas(
    val resumen: ResumenMetricas? = null,
    val cargando: Boolean = false,
    val error: String? = null
)

