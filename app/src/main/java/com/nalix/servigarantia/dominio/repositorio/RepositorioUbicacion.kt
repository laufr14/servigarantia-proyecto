package com.nalix.servigarantia.dominio.repositorio

import com.nalix.servigarantia.dominio.modelo.Ubicacion

interface RepositorioUbicacion {
    suspend fun obtenerUbicaciones(): Result<List<Ubicacion>>
}