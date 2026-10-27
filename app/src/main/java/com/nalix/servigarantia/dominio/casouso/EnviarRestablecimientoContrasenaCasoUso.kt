package com.nalix.servigarantia.dominio.casouso

import com.nalix.servigarantia.dominio.repositorio.RepositorioAutenticacion

class EnviarRestablecimientoContrasenaCasoUso(
    private val repositorioAutenticacion: RepositorioAutenticacion
) {
    suspend operator fun invoke(correo: String): Result<Unit> {
        return repositorioAutenticacion
            .enviarRestablecimientoContrasena(correo)
    }
}