package com.nalix.servigarantia.presentacion.productos

import com.nalix.servigarantia.dominio.modelo.Producto

data class EstadoProductos(
    val productos: List<Producto> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)
