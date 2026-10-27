
package com.nalix.servigarantia.dominio.casouso

import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.modelo.EventoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteSinActividad
import com.nalix.servigarantia.dominio.modelo.ResumenMetricas
import com.nalix.servigarantia.dominio.repositorio.RepositorioGarantia

class ConsultarMetricasCasoUso(
    private val repositorioGarantia: RepositorioGarantia,
    private val umbralInactividadHoras: Long = 48L
) {

    companion object {
        private const val MILISEGUNDOS_POR_HORA = 3_600_000L
    }

    suspend operator fun invoke(
        ahora: Long = System.currentTimeMillis()
    ): Result<ResumenMetricas> {

        if (umbralInactividadHoras <= 0L) {
            return Result.failure(
                IllegalArgumentException(
                    "El umbral de inactividad debe ser mayor que cero."
                )
            )
        }

        // 1. Recuperar todos los expedientes
        val resultadoExpedientes =
            repositorioGarantia.obtenerExpedientes()

        if (resultadoExpedientes.isFailure) {
            return Result.failure(
                resultadoExpedientes.exceptionOrNull()
                    ?: IllegalStateException(
                        "No se han podido consultar los expedientes."
                    )
            )
        }

        val expedientes =
            resultadoExpedientes.getOrNull() ?: emptyList()

        // 2. Recuperar el historial de cada expediente.
        // Si una consulta falla, no se presentan métricas de forma parcial
        val eventosPorExpediente =
            mutableMapOf<String, List<EventoGarantia>>()

        for (expediente in expedientes) {

            val resultadoEventos =
                repositorioGarantia.obtenerEventos(expediente.id)

            if (resultadoEventos.isFailure) {
                return Result.failure(
                    resultadoEventos.exceptionOrNull()
                        ?: IllegalStateException(
                            "No se ha podido consultar el historial " +
                                    "del expediente ${expediente.id}."
                        )
                )
            }

            eventosPorExpediente[expediente.id] =
                resultadoEventos.getOrNull()
                    .orEmpty()
                    .sortedBy { it.fechaHora }
        }

        // 3. Recuento de expedientes
        val expedientesCerrados =
            expedientes.count {
                it.estado == EstadoGarantia.CLOSED
            }

        val expedientesAbiertos =
            expedientes.size - expedientesCerrados

        // 4. Distribución por estado, incluyendo estados con ningún caso
        val expedientesPorEstado =
            EstadoGarantia.entries.associateWith { estado ->
                expedientes.count {
                    it.estado == estado
                }
            }

        // 5. Tiempos medios entre eventos
        val tiempoMedioTramitacion =
            calcularMediaDuracion(
                expedientes = expedientes.filter {
                    it.estado == EstadoGarantia.CLOSED
                },
                eventosPorExpediente = eventosPorExpediente,
                estadoInicial = EstadoGarantia.RECEIVED,
                estadoFinal = EstadoGarantia.CLOSED
            )

        val tiempoMedioHastaRevision =
            calcularMediaDuracion(
                expedientes = expedientes,
                eventosPorExpediente = eventosPorExpediente,
                estadoInicial = EstadoGarantia.RECEIVED,
                estadoFinal = EstadoGarantia.UNDER_REVIEW
            )

        val tiempoMedioHastaSat =
            calcularMediaDuracion(
                expedientes = expedientes,
                eventosPorExpediente = eventosPorExpediente,
                estadoInicial = EstadoGarantia.APPROVED,
                estadoFinal = EstadoGarantia.SENT_TO_SERVICE
            )

        val tiempoMedioEnSat =
            calcularMediaDuracion(
                expedientes = expedientes,
                eventosPorExpediente = eventosPorExpediente,
                estadoInicial = EstadoGarantia.RECEIVED_BY_SERVICE,
                estadoFinal = EstadoGarantia.RETURNED_TO_STORE
            )

        val tiempoMedioReparacion =
            calcularMediaDuracion(
                expedientes = expedientes,
                eventosPorExpediente = eventosPorExpediente,
                estadoInicial = EstadoGarantia.IN_REPAIR,
                estadoFinal = EstadoGarantia.REPAIRED
            )

        val tiempoMedioEspera =
            calcularMediaEspera(
                expedientes = expedientes,
                eventosPorExpediente = eventosPorExpediente
            )

        // 6. Detectar expedientes con falta de actividad
        val umbralMilisegundos =
            umbralInactividadHoras * MILISEGUNDOS_POR_HORA

        val expedientesSinActividad =
            expedientes.mapNotNull { expediente ->

                // Los expedientes cerrados no requieren seguimiento
                if (expediente.estado == EstadoGarantia.CLOSED) {
                    return@mapNotNull null
                }

                val eventos =
                    eventosPorExpediente[expediente.id].orEmpty()

                // Se utiliza el último evento como referencia
                // fechaActualizacion sirve como alternativa si no hay historial
                val fechaUltimoEvento =
                    eventos.lastOrNull()?.fechaHora
                        ?: expediente.fechaActualizacion

                if (fechaUltimoEvento <= 0L) {
                    return@mapNotNull null
                }

                val milisegundosSinActividad =
                    (ahora - fechaUltimoEvento).coerceAtLeast(0L)

                if (milisegundosSinActividad <= umbralMilisegundos) {
                    return@mapNotNull null
                }

                ExpedienteSinActividad(
                    expediente = expediente,
                    fechaUltimoEvento = fechaUltimoEvento,
                    horasSinActividad =
                        milisegundosSinActividad /
                                MILISEGUNDOS_POR_HORA
                )
            }.sortedByDescending {
                it.horasSinActividad
            }

        // 7. Devolver el resumen completo
        return Result.success(
            ResumenMetricas(
                totalExpedientes = expedientes.size,
                expedientesAbiertos = expedientesAbiertos,
                expedientesCerrados = expedientesCerrados,
                expedientesPorEstado = expedientesPorEstado,
                tiempoMedioTramitacionMs = tiempoMedioTramitacion,
                tiempoMedioHastaRevisionMs = tiempoMedioHastaRevision,
                tiempoMedioHastaSatMs = tiempoMedioHastaSat,
                tiempoMedioEnSatMs = tiempoMedioEnSat,
                tiempoMedioReparacionMs = tiempoMedioReparacion,
                tiempoMedioEsperaMs = tiempoMedioEspera,
                expedientesSinActividad = expedientesSinActividad
            )
        )
    }

    private fun calcularMediaDuracion(
        expedientes: List<ExpedienteGarantia>,
        eventosPorExpediente: Map<String, List<EventoGarantia>>,
        estadoInicial: EstadoGarantia,
        estadoFinal: EstadoGarantia
    ): Long? {

        val duraciones = expedientes.mapNotNull { expediente ->

            val eventos =
                eventosPorExpediente[expediente.id].orEmpty()

            calcularDuracion(
                eventos = eventos,
                estadoInicial = estadoInicial,
                estadoFinal = estadoFinal
            )
        }

        if (duraciones.isEmpty()) {
            return null
        }

        return duraciones.average().toLong()
    }

    private fun calcularDuracion(
        eventos: List<EventoGarantia>,
        estadoInicial: EstadoGarantia,
        estadoFinal: EstadoGarantia
    ): Long? {

        val eventosOrdenados =
            eventos.sortedBy { it.fechaHora }

        val indiceInicial =
            eventosOrdenados.indexOfFirst {
                it.estado == estadoInicial
            }

        if (indiceInicial == -1) {
            return null
        }

        val fechaInicial =
            eventosOrdenados[indiceInicial].fechaHora

        val eventoFinal =
            eventosOrdenados
                .drop(indiceInicial + 1)
                .firstOrNull {
                    it.estado == estadoFinal &&
                            it.fechaHora >= fechaInicial
                }
                ?: return null

        return eventoFinal.fechaHora - fechaInicial
    }

    private fun calcularMediaEspera(
        expedientes: List<ExpedienteGarantia>,
        eventosPorExpediente: Map<String, List<EventoGarantia>>
    ): Long? {

        val duracionesPorExpediente =
            expedientes.mapNotNull { expediente ->

                calcularDuracionTotalEspera(
                    eventos =
                        eventosPorExpediente[expediente.id].orEmpty()
                )
            }

        if (duracionesPorExpediente.isEmpty()) {
            return null
        }

        return duracionesPorExpediente.average().toLong()
    }

    private fun calcularDuracionTotalEspera(
        eventos: List<EventoGarantia>
    ): Long? {

        val eventosOrdenados =
            eventos.sortedBy { it.fechaHora }

        var inicioEspera: Long? = null
        var duracionTotal = 0L
        var hayIntervaloCompleto = false

        for (evento in eventosOrdenados) {

            when (evento.estado) {

                EstadoGarantia.WAITING -> {
                    if (inicioEspera == null) {
                        inicioEspera = evento.fechaHora
                    }
                }

                EstadoGarantia.IN_REPAIR -> {
                    val inicio = inicioEspera

                    if (
                        inicio != null &&
                        evento.fechaHora >= inicio
                    ) {
                        duracionTotal += evento.fechaHora - inicio
                        hayIntervaloCompleto = true
                        inicioEspera = null
                    }
                }

                else -> Unit
            }
        }

        return if (hayIntervaloCompleto) {
            duracionTotal
        } else {
            null
        }
    }
}
