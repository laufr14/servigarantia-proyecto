
package com.nalix.servigarantia.dominio.casouso

import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.modelo.EventoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.repositorio.RepositorioGarantia
import com.nalix.servigarantia.dominio.repositorio.RepositorioUsuario

class CrearExpedienteCasoUso(
    private val repositorioGarantia: RepositorioGarantia,
    private val repositorioUsuario: RepositorioUsuario
) {

    suspend operator fun invoke(
        clienteId: String,
        productoId: String,
        descripcion: String,
        usuarioId: String,
        ubicacionInicialId: String,
        prioridad: String = "Media",
        fechaApertura: Long = System.currentTimeMillis()
    ): Result<ExpedienteGarantia> {

        if (clienteId.isBlank()) {
            return Result.failure(
                IllegalArgumentException("El cliente es obligatorio.")
            )
        }

        if (productoId.isBlank()) {
            return Result.failure(
                IllegalArgumentException("El producto es obligatorio.")
            )
        }

        if (descripcion.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    "La descripción de la incidencia es obligatoria."
                )
            )
        }

        if (usuarioId.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    "No se ha podido identificar al usuario."
                )
            )
        }

        if (ubicacionInicialId.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    "La ubicación inicial es obligatoria."
                )
            )
        }

        if (prioridad !in setOf("Alta", "Media", "Baja")) {
            return Result.failure(
                IllegalArgumentException(
                    "Selecciona una prioridad válida."
                )
            )
        }

        if (fechaApertura <= 0L) {
            return Result.failure(
                IllegalArgumentException(
                    "La fecha de apertura no es válida."
                )
            )
        }

        // Resolver al técnico configurado antes de crear el expediente.
        // Si no se encuentra, no se crea un expediente sin asignación.
        val tecnico = repositorioUsuario
            .obtenerTecnicoConfigurado()
            .getOrElse { error ->
                return Result.failure(error)
            }

        if (tecnico.id.isBlank()) {
            return Result.failure(
                IllegalStateException(
                    "El técnico configurado no tiene un identificador válido."
                )
            )
        }

        val ahora = System.currentTimeMillis()

        val expediente = ExpedienteGarantia(
            clienteId = clienteId,
            productoId = productoId,
            estado = EstadoGarantia.RECEIVED,
            ubicacionActualId = ubicacionInicialId,
            servicioTecnicoId = null,
            tecnicoAsignadoId = tecnico.id,
            descripcion = descripcion.trim(),
            prioridad = prioridad,
            fechaApertura = fechaApertura,
            fechaActualizacion = ahora
        )

        val eventoInicial = EventoGarantia(
            estado = EstadoGarantia.RECEIVED,
            usuarioId = usuarioId,
            ubicacionId = ubicacionInicialId,
            observacion =
                "Recepción del producto y apertura del expediente.",
            fechaHora = ahora
        )

        return repositorioGarantia.crearExpediente(
            expediente = expediente,
            eventoInicial = eventoInicial
        )
    }
}
