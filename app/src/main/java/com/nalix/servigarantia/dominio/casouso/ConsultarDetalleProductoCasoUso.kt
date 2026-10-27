package com.nalix.servigarantia.dominio.casouso

import com.nalix.servigarantia.dominio.modelo.ProductoConExpedientes
import com.nalix.servigarantia.dominio.repositorio.RepositorioGarantia
import com.nalix.servigarantia.dominio.repositorio.RepositorioProducto
import com.nalix.servigarantia.dominio.repositorio.RepositorioUbicacion

class ConsultarDetalleProductoCasoUso(
    private val repositorioProducto: RepositorioProducto,
    private val repositorioGarantia: RepositorioGarantia,
    private val repositorioUbicacion: RepositorioUbicacion
) {
    suspend operator fun invoke(
        productoId: String
    ): Result<ProductoConExpedientes> {
        if (productoId.isBlank()) {
            return Result.failure(
                IllegalArgumentException("El identificador del producto es obligatorio.")
            )
        }

        val resultadoProducto = repositorioProducto.obtenerProducto(productoId)
        if (resultadoProducto.isFailure) {
            return Result.failure(
                resultadoProducto.exceptionOrNull()
                    ?: IllegalStateException("No se pudo consultar el producto.")
            )
        }

        val producto = resultadoProducto.getOrNull()
            ?: return Result.failure(
                IllegalStateException("No se encontró el producto.")
            )

        val resultadoExpedientes =
            repositorioGarantia.obtenerExpedientesPorProducto(productoId)
        if (resultadoExpedientes.isFailure) {
            return Result.failure(
                resultadoExpedientes.exceptionOrNull()
                    ?: IllegalStateException("No se pudieron consultar sus expedientes.")
            )
        }

        val expedientes = resultadoExpedientes.getOrNull().orEmpty()
            .sortedWith(
                compareByDescending<com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia> {
                    it.fechaActualizacion
                }.thenByDescending {
                    it.fechaApertura
                }
            )

        val ubicaciones = if (expedientes.isEmpty()) {
            emptyList()
        } else {
            repositorioUbicacion.obtenerUbicaciones().getOrDefault(emptyList())
        }

        return Result.success(
            ProductoConExpedientes(
                producto = producto,
                expedientes = expedientes,
                ubicaciones = ubicaciones
            )
        )
    }
}