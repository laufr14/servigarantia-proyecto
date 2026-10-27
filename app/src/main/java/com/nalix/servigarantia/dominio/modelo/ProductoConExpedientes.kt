package com.nalix.servigarantia.dominio.modelo

data class ProductoConExpedientes(
    val producto: Producto,
    val expedientes: List<ExpedienteGarantia>,
    val ubicaciones: List<Ubicacion>
)
