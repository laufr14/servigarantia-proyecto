package com.nalix.servigarantia.presentacion.productos

import com.nalix.servigarantia.dominio.modelo.ProductoConExpedientes

data class EstadoDetalleProducto(
    val productoIdSolicitado: String? = null,
    val detalle: ProductoConExpedientes? = null,
    val cargando: Boolean = false,
    val error: String? = null
)