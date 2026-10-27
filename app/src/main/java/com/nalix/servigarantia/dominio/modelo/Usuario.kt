package com.nalix.servigarantia.dominio.modelo

data class Usuario(
    val id: String = "",
    val nombre: String = "",
    val correo: String = "",
    val rol: RolUsuario = RolUsuario.ATENCION_CLIENTE
)
