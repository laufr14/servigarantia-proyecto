package com.nalix.servigarantia.data.repositorio

import com.nalix.servigarantia.data.dto.EventoGarantiaDto
import com.nalix.servigarantia.data.dto.ExpedienteGarantiaDto
import com.nalix.servigarantia.data.firebase.FuenteDatosFirestore
import com.nalix.servigarantia.dominio.modelo.EventoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.repositorio.RepositorioGarantia

class RepositorioGarantiaImpl(
    private val fuenteDatosFirestore: FuenteDatosFirestore
) : RepositorioGarantia {

    override suspend fun crearExpediente(
        expediente: ExpedienteGarantia,
        eventoInicial: EventoGarantia
    ): Result<ExpedienteGarantia> {

        val expedienteDto = ExpedienteGarantiaDto(
            id = expediente.id,
            clienteId = expediente.clienteId,
            productoId = expediente.productoId,
            estado = expediente.estado.name,
            ubicacionActualId = expediente.ubicacionActualId,
            servicioTecnicoId = expediente.servicioTecnicoId,
            tecnicoAsignadoId = expediente.tecnicoAsignadoId,
            descripcion = expediente.descripcion,
            prioridad = expediente.prioridad,
            fechaApertura = expediente.fechaApertura,
            fechaActualizacion = expediente.fechaActualizacion
        )

        val eventoDto = EventoGarantiaDto(
            id = eventoInicial.id,
            estado = eventoInicial.estado.name,
            usuarioId = eventoInicial.usuarioId,
            ubicacionId = eventoInicial.ubicacionId,
            observacion = eventoInicial.observacion,
            fechaHora = eventoInicial.fechaHora
        )

        return fuenteDatosFirestore
            .crearExpedienteConEvento(
                expediente = expedienteDto,
                evento = eventoDto
            )
            .map { it.toDominio() }
    }

    override suspend fun actualizarExpedienteConEvento(
        expediente: ExpedienteGarantia,
        evento: EventoGarantia
    ): Result<ExpedienteGarantia> {

        val expedienteDto = ExpedienteGarantiaDto(
            id = expediente.id,
            clienteId = expediente.clienteId,
            productoId = expediente.productoId,
            estado = expediente.estado.name,
            ubicacionActualId = expediente.ubicacionActualId,
            servicioTecnicoId = expediente.servicioTecnicoId,
            tecnicoAsignadoId = expediente.tecnicoAsignadoId,
            descripcion = expediente.descripcion,
            prioridad = expediente.prioridad,
            fechaApertura = expediente.fechaApertura,
            fechaActualizacion = expediente.fechaActualizacion
        )

        val eventoDto = EventoGarantiaDto(
            id = evento.id,
            estado = evento.estado.name,
            usuarioId = evento.usuarioId,
            ubicacionId = evento.ubicacionId,
            observacion = evento.observacion,
            fechaHora = evento.fechaHora
        )

        return fuenteDatosFirestore
            .actualizarExpedienteConEvento(
                expediente = expedienteDto,
                evento = eventoDto
            )
            .map { it.toDominio() }
    }

    override suspend fun obtenerExpedientes(): Result<List<ExpedienteGarantia>> {
        return fuenteDatosFirestore
            .obtenerExpedientes()
            .map { expedientesDto ->
                expedientesDto.map { expedienteDto ->
                    expedienteDto.toDominio()
                }
            }
    }

    override suspend fun obtenerExpedientesPorProducto(
        productoId: String
    ): Result<List<ExpedienteGarantia>> {
        return fuenteDatosFirestore
            .obtenerExpedientesPorProducto(productoId)
            .map { expedientes ->
                expedientes.map { it.toDominio() }
            }
    }

    override suspend fun obtenerEventos(
        expedienteId: String
    ): Result<List<EventoGarantia>> {
        return fuenteDatosFirestore
            .obtenerEventos(expedienteId)
            .map { eventosDto ->
                eventosDto.map { eventoDto ->
                    eventoDto.toDominio()
                }
            }
    }

    private fun ExpedienteGarantiaDto.toDominio(): ExpedienteGarantia {
        return ExpedienteGarantia(
            id = id,
            clienteId = clienteId,
            productoId = productoId,
            estado = EstadoGarantia.valueOf(estado),
            ubicacionActualId = ubicacionActualId,
            servicioTecnicoId = servicioTecnicoId,
            tecnicoAsignadoId = tecnicoAsignadoId,
            descripcion = descripcion,
            prioridad = prioridad,
            fechaApertura = fechaApertura,
            fechaActualizacion = fechaActualizacion
        )
    }

    private fun EventoGarantiaDto.toDominio(): EventoGarantia {
        return EventoGarantia(
            id = id,
            estado = EstadoGarantia.valueOf(estado),
            usuarioId = usuarioId,
            ubicacionId = ubicacionId,
            observacion = observacion,
            fechaHora = fechaHora
        )
    }
}
