package com.nalix.servigarantia.dominio.casouso

import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.modelo.EventoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.repositorio.RepositorioGarantia

class RegistrarDevolucionYCierreCasoUso(
    private val repositorioGarantia: RepositorioGarantia
) {

    suspend fun registrarDevolucion(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        ubicacionId: String,
        observacion: String
    ): Result<ExpedienteGarantia> {

        if (
            expediente.estado != EstadoGarantia.REPAIRED &&
            expediente.estado != EstadoGarantia.REPLACED
        ) {
            return Result.failure(
                IllegalStateException(
                    "El expediente no está preparado para la devolución."
                )
            )
        }

        return cambiarEstado(
            expediente = expediente,
            nuevoEstado = EstadoGarantia.RETURNED_TO_STORE,
            usuarioId = usuarioId,
            ubicacionId = ubicacionId,
            observacion = observacion
        )
    }

    suspend fun notificarCliente(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        observacion: String
    ): Result<ExpedienteGarantia> {

        if (expediente.estado != EstadoGarantia.RETURNED_TO_STORE) {
            return Result.failure(
                IllegalStateException(
                    "El expediente debe estar devuelto a la tienda antes de notificar al cliente."
                )
            )
        }

        return cambiarEstado(
            expediente = expediente,
            nuevoEstado = EstadoGarantia.CUSTOMER_NOTIFIED,
            usuarioId = usuarioId,
            ubicacionId = expediente.ubicacionActualId,
            observacion = observacion
        )
    }

    suspend fun cerrarGarantia(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        observacion: String
    ): Result<ExpedienteGarantia> {

        if (expediente.estado != EstadoGarantia.CUSTOMER_NOTIFIED) {
            return Result.failure(
                IllegalStateException(
                    "El expediente debe tener al cliente notificado antes de cerrarse."
                )
            )
        }

        return cambiarEstado(
            expediente = expediente,
            nuevoEstado = EstadoGarantia.CLOSED,
            usuarioId = usuarioId,
            ubicacionId = expediente.ubicacionActualId,
            observacion = observacion
        )
    }

    private suspend fun cambiarEstado(
        expediente: ExpedienteGarantia,
        nuevoEstado: EstadoGarantia,
        usuarioId: String,
        ubicacionId: String,
        observacion: String
    ): Result<ExpedienteGarantia> {

        if (expediente.id.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    "El expediente no es válido."
                )
            )
        }

        if (usuarioId.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    "El usuario no es válido."
                )
            )
        }

        if (ubicacionId.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    "La ubicación no es válida."
                )
            )
        }

        if (observacion.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    "La observación es obligatoria."
                )
            )
        }

        val ahora = System.currentTimeMillis()

        val expedienteActualizado = expediente.copy(
            estado = nuevoEstado,
            ubicacionActualId = ubicacionId,
            fechaActualizacion = ahora
        )

        val evento = EventoGarantia(
            estado = nuevoEstado,
            usuarioId = usuarioId,
            ubicacionId = ubicacionId,
            observacion = observacion.trim(),
            fechaHora = ahora
        )

        return repositorioGarantia
            .actualizarExpedienteConEvento(
                expediente = expedienteActualizado,
                evento = evento
            )
    }
}