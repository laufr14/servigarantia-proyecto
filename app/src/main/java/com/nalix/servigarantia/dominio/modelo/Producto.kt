package com.nalix.servigarantia.dominio.modelo

data class Producto(
    val id: String = "",
    val marca: String = "",
    val modelo: String = "",
    val numeroSerie: String = "",
    val fechaCompra: Long = 0L //fecha en milisegundos
)
