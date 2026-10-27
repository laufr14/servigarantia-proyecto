package com.nalix.servigarantia.dominio.repositorio

import com.nalix.servigarantia.dominio.modelo.Producto

interface RepositorioProducto {

    suspend fun obtenerProductos(): Result<List<Producto>>

    suspend fun obtenerProducto(productoId: String): Result<Producto>

    suspend fun crearProducto(producto: Producto): Result<Producto>
}