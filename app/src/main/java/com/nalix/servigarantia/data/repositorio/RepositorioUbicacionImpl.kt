package com.nalix.servigarantia.data.repositorio

import com.nalix.servigarantia.data.dto.UbicacionDto
import com.nalix.servigarantia.data.firebase.FuenteDatosFirestore
import com.nalix.servigarantia.dominio.modelo.Ubicacion
import com.nalix.servigarantia.dominio.repositorio.RepositorioUbicacion

class RepositorioUbicacionImpl(
    private val fuenteDatosFirestore: FuenteDatosFirestore
) : RepositorioUbicacion {

    override suspend fun obtenerUbicaciones(): Result<List<Ubicacion>> {

        return fuenteDatosFirestore
            .obtenerUbicaciones()
            .map { ubicaciones ->
                ubicaciones.map { it.toDominio() }
            }
    }

    private fun UbicacionDto.toDominio(): Ubicacion {
        return Ubicacion(
            id = id,
            nombre = nombre,
            descripcion = descripcion
        )
    }
}