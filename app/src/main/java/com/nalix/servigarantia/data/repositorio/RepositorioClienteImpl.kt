package com.nalix.servigarantia.data.repositorio

import com.nalix.servigarantia.data.dto.ClienteDto
import com.nalix.servigarantia.data.firebase.FuenteDatosFirestore
import com.nalix.servigarantia.dominio.modelo.Cliente
import com.nalix.servigarantia.dominio.repositorio.RepositorioCliente

class RepositorioClienteImpl(
    private val fuenteDatosFirestore: FuenteDatosFirestore
) : RepositorioCliente {

    override suspend fun obtenerClientes(): Result<List<Cliente>> {
        return fuenteDatosFirestore
            .obtenerClientes()
            .map { clientes ->
                clientes.map { it.toDominio() }
            }
    }

    override suspend fun crearCliente(
        cliente: Cliente
    ): Result<Cliente> {

        val clienteDto = ClienteDto(
            id = cliente.id,
            nombre = cliente.nombre,
            correo = cliente.correo,
            telefono = cliente.telefono
        )

        return fuenteDatosFirestore
            .crearCliente(clienteDto)
            .map { it.toDominio() }
    }

    private fun ClienteDto.toDominio(): Cliente {
        return Cliente(
            id = id,
            nombre = nombre,
            correo = correo,
            telefono = telefono
        )
    }
}