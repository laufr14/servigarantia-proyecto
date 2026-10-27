package com.nalix.servigarantia.dominio.repositorio

import com.nalix.servigarantia.dominio.modelo.EventoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia

//Cada expediente nuevo debe tener un evento inicial (RECEIVED) con la fecha actual
interface RepositorioGarantia {

    suspend fun crearExpediente(
        expediente: ExpedienteGarantia,
        eventoInicial: EventoGarantia
    ): Result<ExpedienteGarantia>

    suspend fun actualizarExpedienteConEvento(
        expediente: ExpedienteGarantia,
        evento: EventoGarantia
    ): Result<ExpedienteGarantia>

    suspend fun obtenerExpedientes(): Result<List<ExpedienteGarantia>>

    suspend fun obtenerEventos(
        expedienteId: String
    ): Result<List<EventoGarantia>>

    suspend fun obtenerExpedientesPorProducto(
        productoId: String
    ): Result<List<ExpedienteGarantia>>
}