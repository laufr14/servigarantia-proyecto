package com.nalix.servigarantia.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.nalix.servigarantia.data.dto.ClienteDto
import com.nalix.servigarantia.data.dto.EventoGarantiaDto
import com.nalix.servigarantia.data.dto.ExpedienteGarantiaDto
import com.nalix.servigarantia.data.dto.ProductoDto
import com.nalix.servigarantia.data.dto.UbicacionDto
import com.nalix.servigarantia.data.dto.UsuarioDto
import kotlinx.coroutines.tasks.await

// Fuente de datos de Firestore.
class FuenteDatosFirestore {

    private val firestore = FirebaseFirestore.getInstance()

    // Obtener información de un usuario.
    suspend fun obtenerUsuario(
        id: String
    ): Result<Map<String, Any?>> {

        return try {

            val documento = firestore
                .collection("users")
                .document(id)
                .get()
                .await()

            if (!documento.exists()) {
                Result.failure(
                    IllegalStateException(
                        "No existe un perfil para el usuario."
                    )
                )
            } else {
                Result.success(
                    documento.data ?: emptyMap()
                )
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Obtener todos los clientes.
    suspend fun obtenerClientes(): Result<List<ClienteDto>> {

        return try {

            val documentos = firestore
                .collection("customers")
                .get()
                .await()

            val clientes = documentos.documents.map { documento ->

                ClienteDto(
                    id = documento.id,
                    nombre = documento.getString("nombre") ?: "",
                    correo = documento.getString("correo") ?: "",
                    telefono = documento.getString("telefono") ?: ""
                )
            }

            Result.success(clientes)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Crear un cliente.
    suspend fun crearCliente(
        cliente: ClienteDto
    ): Result<ClienteDto> {

        return try {

            val referencia = firestore
                .collection("customers")
                .document()

            val clienteConId = cliente.copy(
                id = referencia.id
            )

            referencia
                .set(clienteConId)
                .await()

            Result.success(clienteConId)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Obtener todos los productos.
    suspend fun obtenerProductos(): Result<List<ProductoDto>> {
        return try {
            val documentos = firestore
                .collection("products")
                .get()
                .await()

            val productos = documentos.documents.map { documento ->
                ProductoDto(
                    id = documento.id,
                    marca = documento.getString("marca") ?: "",
                    modelo = documento.getString("modelo") ?: "",
                    numeroSerie = documento.getString("numeroSerie") ?: "",
                    fechaCompra = documento.getLong("fechaCompra") ?: 0L
                )
            }

            Result.success(productos)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Obtener un producto concreto por su ID de Firestore.
    suspend fun obtenerProducto(
        productoId: String
    ): Result<ProductoDto> {
        if (productoId.isBlank()) {
            return Result.failure(
                IllegalArgumentException("El identificador del producto es obligatorio.")
            )
        }

        return try {
            val documento = firestore
                .collection("products")
                .document(productoId)
                .get()
                .await()

            if (!documento.exists()) {
                Result.failure(
                    NoSuchElementException("No existe el producto solicitado.")
                )
            } else {
                Result.success(
                    ProductoDto(
                        id = documento.id,
                        marca = documento.getString("marca") ?: "",
                        modelo = documento.getString("modelo") ?: "",
                        numeroSerie = documento.getString("numeroSerie") ?: "",
                        fechaCompra = documento.getLong("fechaCompra") ?: 0L
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Crear un producto.
    suspend fun crearProducto(
        producto: ProductoDto
    ): Result<ProductoDto> {

        return try {

            val referencia = firestore
                .collection("products")
                .document()

            val productoConId = producto.copy(
                id = referencia.id
            )

            referencia
                .set(productoConId)
                .await()

            Result.success(productoConId)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Crear un expediente y su evento inicial de trazabilidad.
    suspend fun crearExpedienteConEvento(
        expediente: ExpedienteGarantiaDto,
        evento: EventoGarantiaDto
    ): Result<ExpedienteGarantiaDto> {

        return try {

            val expedienteReferencia = firestore
                .collection("warrantyCases")
                .document()

            val eventoReferencia = expedienteReferencia
                .collection("events")
                .document()

            val expedienteConId = expediente.copy(
                id = expedienteReferencia.id
            )

            val eventoConId = evento.copy(
                id = eventoReferencia.id
            )

            firestore.runBatch { batch ->

                batch.set(
                    expedienteReferencia,
                    expedienteConId
                )

                batch.set(
                    eventoReferencia,
                    eventoConId
                )
            }.await()

            Result.success(expedienteConId)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Obtener todos los expedientes de garantía.
    suspend fun obtenerExpedientes(): Result<List<ExpedienteGarantiaDto>> {

        return try {

            val documentos = firestore
                .collection("warrantyCases")
                .get()
                .await()

            val expedientes = documentos.documents.map { documento ->

                ExpedienteGarantiaDto(
                    id = documento.id,
                    clienteId = documento.getString("clienteId") ?: "",
                    productoId = documento.getString("productoId") ?: "",
                    estado = documento.getString("estado") ?: "RECEIVED",
                    ubicacionActualId = documento.getString("ubicacionActualId") ?: "",
                    servicioTecnicoId = documento.getString("servicioTecnicoId"),
                    tecnicoAsignadoId = documento.getString("tecnicoAsignadoId"),
                    descripcion = documento.getString("descripcion") ?: "",
                    prioridad = documento.getString("prioridad") ?: "Media",
                    fechaApertura = documento.getLong("fechaApertura") ?: 0L,
                    fechaActualizacion = documento.getLong("fechaActualizacion") ?: 0L
                )
            }

            Result.success(expedientes)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    //Obtener expedientes por producto

    suspend fun obtenerExpedientesPorProducto(
        productoId: String
    ): Result<List<ExpedienteGarantiaDto>> {
        if (productoId.isBlank()) {
            return Result.failure(
                IllegalArgumentException("El identificador del producto es obligatorio.")
            )
        }

        return try {
            val documentos = firestore
                .collection("warrantyCases")
                .whereEqualTo("productoId", productoId)
                .get()
                .await()

            val expedientes = documentos.documents.map { documento ->
                ExpedienteGarantiaDto(
                    id = documento.id,
                    clienteId = documento.getString("clienteId") ?: "",
                    productoId = documento.getString("productoId") ?: "",
                    estado = documento.getString("estado") ?: "RECEIVED",
                    ubicacionActualId =
                        documento.getString("ubicacionActualId") ?: "",
                    servicioTecnicoId =
                        documento.getString("servicioTecnicoId"),
                    tecnicoAsignadoId =
                        documento.getString("tecnicoAsignadoId"),
                    descripcion = documento.getString("descripcion") ?: "",
                    prioridad = documento.getString("prioridad") ?: "Media",
                    fechaApertura = documento.getLong("fechaApertura") ?: 0L,
                    fechaActualizacion =
                        documento.getLong("fechaActualizacion") ?: 0L
                )
            }

            Result.success(expedientes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Obtener el historial de eventos de un expediente.
    suspend fun obtenerEventos(
        expedienteId: String
    ): Result<List<EventoGarantiaDto>> {

        return try {

            if (expedienteId.isBlank()) {
                return Result.failure(
                    IllegalArgumentException(
                        "El identificador del expediente es obligatorio."
                    )
                )
            }

            val documentos = firestore
                .collection("warrantyCases")
                .document(expedienteId)
                .collection("events")
                .orderBy(
                    "fechaHora",
                    Query.Direction.ASCENDING
                )
                .get()
                .await()

            val eventos = documentos.documents.map { documento ->

                EventoGarantiaDto(
                    id = documento.id,
                    estado = documento.getString("estado") ?: "",
                    usuarioId = documento.getString("usuarioId") ?: "",
                    ubicacionId = documento.getString("ubicacionId") ?: "",
                    observacion = documento.getString("observacion") ?: "",
                    fechaHora = documento.getLong("fechaHora") ?: 0L
                )
            }

            Result.success(eventos)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Actualizar un expediente y registrar el evento de trazabilidad.
    suspend fun actualizarExpedienteConEvento(
        expediente: ExpedienteGarantiaDto,
        evento: EventoGarantiaDto
    ): Result<ExpedienteGarantiaDto> {

        return try {

            val expedienteReferencia = firestore
                .collection("warrantyCases")
                .document(expediente.id)

            val eventoReferencia = expedienteReferencia
                .collection("events")
                .document()

            val eventoConId = evento.copy(
                id = eventoReferencia.id
            )

            firestore.runBatch { batch ->

                batch.set(
                    expedienteReferencia,
                    expediente
                )

                batch.set(
                    eventoReferencia,
                    eventoConId
                )
            }.await()

            Result.success(expediente)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Obtener todas las ubicaciones disponibles.
    suspend fun obtenerUbicaciones(): Result<List<UbicacionDto>> {

        return try {

            val documentos = firestore
                .collection("locations")
                .get()
                .await()

            val ubicaciones = documentos.documents.map { documento ->

                UbicacionDto(
                    id = documento.id,
                    nombre = documento.getString("nombre") ?: "",
                    descripcion = documento.getString("descripcion") ?: ""
                )
            }

            Result.success(ubicaciones)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    //Obtener usuarios por rol

    suspend fun obtenerUsuariosPorRol(rol: String): Result<List<UsuarioDto>> {
        return try {
            val documentos = firestore
                .collection("users")
                .whereEqualTo("rol", rol)
                .get()
                .await()

            Result.success(
                documentos.documents.map { documento ->
                    UsuarioDto(
                        id = documento.id,
                        nombre = documento.getString("nombre") ?: "",
                        correo = documento.getString("correo") ?: "",
                        rol = documento.getString("rol") ?: ""
                    )
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
