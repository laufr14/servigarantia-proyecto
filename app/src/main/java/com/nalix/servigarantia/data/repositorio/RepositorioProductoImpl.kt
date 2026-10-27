
package com.nalix.servigarantia.data.repositorio

import com.nalix.servigarantia.data.dto.ProductoDto
import com.nalix.servigarantia.data.firebase.FuenteDatosFirestore
import com.nalix.servigarantia.dominio.modelo.Producto
import com.nalix.servigarantia.dominio.repositorio.RepositorioProducto

class RepositorioProductoImpl(
    private val fuenteDatosFirestore: FuenteDatosFirestore
) : RepositorioProducto {

    override suspend fun obtenerProductos(): Result<List<Producto>> {
        return fuenteDatosFirestore
            . obtenerProductos()
            .map { productos ->
                productos.map { it.toDominio() }
            }
    }

    // Obtener un producto concreto por su ID de Firestore.
    override suspend fun obtenerProducto(
        productoId: String
    ): Result<Producto> {
        return fuenteDatosFirestore
            .obtenerProducto(productoId)
            .map { it.toDominio() }
    }

    override suspend fun crearProducto(
        producto: Producto
    ): Result<Producto> {

        val productoDto = ProductoDto(
            id = producto.id,
            marca = producto.marca,
            modelo = producto.modelo,
            numeroSerie = producto.numeroSerie,
            fechaCompra = producto.fechaCompra
        )

        return fuenteDatosFirestore
            .crearProducto(productoDto)
            .map { it.toDominio() }
    }

    private fun ProductoDto.toDominio(): Producto {
        return Producto(
            id = id,
            marca = marca,
            modelo = modelo,
            numeroSerie = numeroSerie,
            fechaCompra = fechaCompra
        )
    }
}
