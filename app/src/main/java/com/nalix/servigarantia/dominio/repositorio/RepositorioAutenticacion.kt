package com.nalix.servigarantia.dominio.repositorio

interface RepositorioAutenticacion {

    suspend fun iniciarSesion(
        correo: String,
        contrasena: String
     ): Result<String>

    suspend fun enviarRestablecimientoContrasena(
        correo: String
    ): Result<Unit>

    fun cerrarSesion()
}