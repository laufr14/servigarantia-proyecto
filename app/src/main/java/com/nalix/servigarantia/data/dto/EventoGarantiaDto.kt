package com.nalix.servigarantia.data.dto

data class EventoGarantiaDto(
    val id: String = "",
    val estado: String = "RECEIVED",
    val usuarioId: String = "",
    val ubicacionId: String = "",
    val observacion: String = "",
    val fechaHora: Long = 0L
)
