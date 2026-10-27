package com.nalix.servigarantia.dominio.casouso

import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.modelo.EventoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.repositorio.RepositorioGarantia

class GestionarExpedienteCasoUso(
    private val repositorioGarantia: RepositorioGarantia
) {

    suspend operator fun invoke(
        expediente: ExpedienteGarantia,
        nuevoEstado: EstadoGarantia,
        usuarioId: String,
        ubicacionId: String,
        observacion: String
    ): Result<ExpedienteGarantia> {

        if (expediente.id.isBlank()) {
            return Result.failure(
                IllegalArgumentException("El expediente no es válido.")
            )
        }

        if (usuarioId.isBlank()) {
            return Result.failure(
                IllegalArgumentException("El usuario no es válido.")
            )
        }

        if (ubicacionId.isBlank()) {
            return Result.failure(
                IllegalArgumentException("La ubicación no es válida.")
            )
        }

        if (observacion.isBlank()) {
            return Result.failure(
                IllegalArgumentException("La observación es obligatoria.")
            )
        }

        if (!transicionValida(
                estadoActual = expediente.estado,
                nuevoEstado = nuevoEstado
            )
        ) {
            return Result.failure(
                IllegalStateException(
                    "No se puede pasar de ${expediente.estado} a $nuevoEstado."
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

    private fun transicionValida(
        estadoActual: EstadoGarantia,
        nuevoEstado: EstadoGarantia
    ): Boolean {

        return when (estadoActual) {

            EstadoGarantia.RECEIVED ->
                nuevoEstado == EstadoGarantia.UNDER_REVIEW

            EstadoGarantia.UNDER_REVIEW ->
                nuevoEstado == EstadoGarantia.APPROVED ||
                        nuevoEstado == EstadoGarantia.REJECTED

            EstadoGarantia.APPROVED ->
                nuevoEstado == EstadoGarantia.SENT_TO_SERVICE

            EstadoGarantia.SENT_TO_SERVICE ->
                nuevoEstado == EstadoGarantia.RECEIVED_BY_SERVICE

            else -> false
        }
    }
}