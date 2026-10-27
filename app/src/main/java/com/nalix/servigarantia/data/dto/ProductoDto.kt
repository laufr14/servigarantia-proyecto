package com.nalix.servigarantia.data.dto

data class ProductoDto(
    val id: String = "",
    val marca: String = "",
    val modelo: String ="",
    val numeroSerie: String = "",
    val fechaCompra: Long = 0L
)
