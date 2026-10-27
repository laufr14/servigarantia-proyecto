package com.nalix.servigarantia.presentacion.autenticacion

import com.nalix.servigarantia.dominio.modelo.Usuario

data class EstadoInicioSesion(
    val correo: String = "",
    val contrasena: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val autenticado: Boolean = false,
    val usuario: Usuario? = null,
    val restablecimientoCargando: Boolean = false,
    val restablecimientoEnviado: Boolean = false,
    val errorRestablecimiento: String? = null
)