package com.nalix.servigarantia.dominio.casouso

import com.nalix.servigarantia.dominio.modelo.EventoGarantia
import com.nalix.servigarantia.dominio.repositorio.RepositorioGarantia

//Caso de uso para consultar el historial de eventos de un expediente.
class ConsultarHistorialCasoUso(
    private val repositorioGarantia: RepositorioGarantia
) {

    suspend operator fun invoke(
        expedienteId: String
    ): Result<List<EventoGarantia>> {

        if (expedienteId.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    "El identificador del expediente es obligatorio."
                )
            )
        }

        return repositorioGarantia.obtenerEventos(
            expedienteId = expedienteId
        )
    }
}