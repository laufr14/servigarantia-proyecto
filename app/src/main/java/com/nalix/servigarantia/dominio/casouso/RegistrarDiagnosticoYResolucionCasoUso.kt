package com.nalix.servigarantia.dominio.casouso

import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.modelo.EventoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.repositorio.RepositorioGarantia

class RegistrarDiagnosticoYResolucionCasoUso(
    private val repositorioGarantia: RepositorioGarantia
) {

    suspend fun registrarDiagnostico(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        ubicacionId: String,
        diagnostico: String
    ): Result<ExpedienteGarantia> {

        return cambiarEstado(
            expediente = expediente,
            nuevoEstado = EstadoGarantia.DIAGNOSIS,
            usuarioId = usuarioId,
            ubicacionId = ubicacionId,
            observacion = diagnostico,
            estadoEsperado = EstadoGarantia.RECEIVED_BY_SERVICE
        )
    }

    suspend fun iniciarReparacion(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        ubicacionId: String,
        observacion: String
    ): Result<ExpedienteGarantia> {

        return cambiarEstado(
            expediente = expediente,
            nuevoEstado = EstadoGarantia.IN_REPAIR,
            usuarioId = usuarioId,
            ubicacionId = ubicacionId,
            observacion = observacion,
            estadoEsperado = EstadoGarantia.DIAGNOSIS
        )
    }

    suspend fun registrarSustitucion(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        ubicacionId: String,
        observacion: String
    ): Result<ExpedienteGarantia> {

        return cambiarEstado(
            expediente = expediente,
            nuevoEstado = EstadoGarantia.REPLACED,
            usuarioId = usuarioId,
            ubicacionId = ubicacionId,
            observacion = observacion,
            estadoEsperado = EstadoGarantia.DIAGNOSIS
        )
    }

    suspend fun marcarComoReparado(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        ubicacionId: String,
        observacion: String
    ): Result<ExpedienteGarantia> {

        return cambiarEstado(
            expediente = expediente,
            nuevoEstado = EstadoGarantia.REPAIRED,
            usuarioId = usuarioId,
            ubicacionId = ubicacionId,
            observacion = observacion,
            estadoEsperado = EstadoGarantia.IN_REPAIR
        )
    }

    private suspend fun cambiarEstado(
        expediente: ExpedienteGarantia,
        nuevoEstado: EstadoGarantia,
        usuarioId: String,
        ubicacionId: String,
        observacion: String,
        estadoEsperado: EstadoGarantia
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
                IllegalArgumentException("La información es obligatoria.")
            )
        }

        if (expediente.estado != estadoEsperado) {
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
}