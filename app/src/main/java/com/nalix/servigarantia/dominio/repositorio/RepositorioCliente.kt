package com.nalix.servigarantia.dominio.repositorio

import com.nalix.servigarantia.dominio.modelo.Cliente

interface RepositorioCliente {

    //Seleccionar cliente existente
    suspend fun obtenerClientes(): Result<List<Cliente>>

    //Registrar un nuevo cliente
    suspend fun crearCliente(
        cliente: Cliente
    ): Result<Cliente>
}