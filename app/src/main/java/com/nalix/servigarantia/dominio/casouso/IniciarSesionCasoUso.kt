package com.nalix.servigarantia.dominio.casouso

import com.nalix.servigarantia.dominio.modelo.Usuario
import com.nalix.servigarantia.dominio.repositorio.RepositorioAutenticacion
import com.nalix.servigarantia.dominio.repositorio.RepositorioUsuario

class IniciarSesionCasoUso(
    private val repositorioAutenticacion: RepositorioAutenticacion,
    private val repositorioUsuario: RepositorioUsuario
) {

    suspend operator fun invoke(
        correo: String,
        contrasena: String
    ): Result<Usuario> {

        return repositorioAutenticacion
            .iniciarSesion(correo, contrasena)
            .mapCatching { uid ->

                repositorioUsuario
                    .obtenerUsuario(uid)
                    .getOrThrow()
            }
    }
}