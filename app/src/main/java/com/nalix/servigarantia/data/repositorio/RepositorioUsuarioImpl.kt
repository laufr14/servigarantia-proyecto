package com.nalix.servigarantia.data.repositorio

import com.nalix.servigarantia.data.firebase.FuenteDatosFirestore
import com.nalix.servigarantia.dominio.modelo.RolUsuario
import com.nalix.servigarantia.dominio.modelo.Usuario
import com.nalix.servigarantia.dominio.repositorio.RepositorioUsuario

class RepositorioUsuarioImpl(
    private val fuenteDatosFirestore: FuenteDatosFirestore
) : RepositorioUsuario {

    override suspend fun obtenerUsuario(
        id: String
    ): Result<Usuario> {

        return fuenteDatosFirestore
            .obtenerUsuario(id)
            .mapCatching { datos ->

                val nombre = datos["nombre"] as? String
                    ?: throw IllegalStateException(
                        "El usuario no tiene nombre en la base de datos."
                    )

                val correo = datos["correo"] as? String
                    ?: throw IllegalStateException(
                        "El usuario no tiene correo en la base de datos."
                    )

                val rolTexto = datos["rol"] as? String
                    ?: throw IllegalStateException(
                        "El usuario no tiene un rol asignado."
                    )

                val rol = try {
                    RolUsuario.valueOf(rolTexto)
                } catch (e: IllegalArgumentException) {
                    throw IllegalStateException(
                        "El rol '$rolTexto' no es válido en el sistema."
                    )
                }

                Usuario(
                    id = id,
                    nombre = nombre,
                    correo = correo,
                    rol = rol
                )
            }
    }


    override suspend fun obtenerTecnicoConfigurado(): Result<Usuario> {
        return fuenteDatosFirestore
            .obtenerUsuariosPorRol(RolUsuario.TECNICO.name)
            .mapCatching { usuarios ->
                val tecnicos = usuarios
                    .filter {
                        it.rol == RolUsuario.TECNICO.name && it.id.isNotBlank()
                    }
                    .map {
                        Usuario(
                            id = it.id,
                            nombre = it.nombre,
                            correo = it.correo,
                            rol = RolUsuario.TECNICO
                        )
                    }

                tecnicos.singleOrNull()
                    ?: throw IllegalStateException(
                        if (tecnicos.isEmpty()) {
                            "No hay un técnico configurado en Firebase."
                        } else {
                            "Hay varios técnicos. Configura uno único antes de crear expedientes."
                        }
                    )
            }
    }
}
