package com.nalix.servigarantia.data.repositorio

import com.nalix.servigarantia.data.firebase.FuenteDatosAutenticacionFirebase
import com.nalix.servigarantia.dominio.repositorio.RepositorioAutenticacion

class RepositorioAutenticacionImpl(
    private val fuenteDatosAutenticacionFirebase: FuenteDatosAutenticacionFirebase
) : RepositorioAutenticacion {

    override suspend fun iniciarSesion(
        correo: String,
        contrasena: String
    ): Result<String> {
        return fuenteDatosAutenticacionFirebase.iniciarSesion(
            correo = correo,
            contrasena = contrasena
        )
    }

    override suspend fun enviarRestablecimientoContrasena(
        correo: String
    ): Result<Unit> {
        return fuenteDatosAutenticacionFirebase
            .enviarRestablecimientoContrasena(correo)
    }

    override fun cerrarSesion() {
        fuenteDatosAutenticacionFirebase.cerrarSesion()
    }
}