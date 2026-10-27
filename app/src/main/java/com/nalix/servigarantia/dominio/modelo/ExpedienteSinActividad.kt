package com.nalix.servigarantia.dominio.modelo

data class ExpedienteSinActividad(
    val expediente: ExpedienteGarantia,
    val fechaUltimoEvento: Long,
    val horasSinActividad: Long
)
