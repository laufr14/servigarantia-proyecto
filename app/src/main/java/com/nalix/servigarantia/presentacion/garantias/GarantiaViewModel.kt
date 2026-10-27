package com.nalix.servigarantia.presentacion.garantias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nalix.servigarantia.dominio.casouso.CrearExpedienteCasoUso
import com.nalix.servigarantia.dominio.casouso.GestionarExpedienteCasoUso
import com.nalix.servigarantia.dominio.casouso.RegistrarDiagnosticoYResolucionCasoUso
import com.nalix.servigarantia.dominio.casouso.RegistrarDevolucionYCierreCasoUso
import com.nalix.servigarantia.dominio.casouso.ConsultarHistorialCasoUso
import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.modelo.Cliente
import com.nalix.servigarantia.dominio.modelo.Producto
import com.nalix.servigarantia.dominio.modelo.Ubicacion
import com.nalix.servigarantia.dominio.repositorio.RepositorioCliente
import com.nalix.servigarantia.dominio.repositorio.RepositorioProducto
import com.nalix.servigarantia.dominio.repositorio.RepositorioUbicacion
import com.nalix.servigarantia.dominio.repositorio.RepositorioGarantia
import com.nalix.servigarantia.dominio.modelo.EventoGarantia
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

//1.Cargar clientes, productos y ubicaciones
//2.Mantener la selección por parte del usuario de clientes, productos y ubicaciones


class GarantiaViewModel(
    private val crearExpedienteCasoUso: CrearExpedienteCasoUso,
    private val gestionarExpedienteCasoUso: GestionarExpedienteCasoUso,
    private val registrarDiagnosticoYResolucionCasoUso: RegistrarDiagnosticoYResolucionCasoUso,
    private val registrarDevolucionYCierreCasoUso: RegistrarDevolucionYCierreCasoUso,
    private val consultarHistorialCasoUso: ConsultarHistorialCasoUso,
    private val repositorioCliente: RepositorioCliente,
    private val repositorioProducto: RepositorioProducto,
    private val repositorioUbicacion: RepositorioUbicacion,
    private val repositorioGarantia: RepositorioGarantia
) : ViewModel() {

    private val _estado = MutableStateFlow(
        EstadoCrearGarantia()
    )

    val estado: StateFlow<EstadoCrearGarantia> =
        _estado.asStateFlow()

    fun cargarDatosIniciales() {

        viewModelScope.launch {

            _estado.value = _estado.value.copy(
                cargando = true,
                error = null
            )

            val resultadoClientes =
                repositorioCliente.obtenerClientes()

            val resultadoProductos =
                repositorioProducto.obtenerProductos()

            val resultadoUbicaciones =
                repositorioUbicacion.obtenerUbicaciones()

            if (resultadoUbicaciones.isFailure) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = resultadoUbicaciones.exceptionOrNull()?.message
                        ?: "No se han podido cargar las ubicaciones."
                )

                return@launch
            }

            _estado.value = _estado.value.copy(
                cargando = false,
                clientes = resultadoClientes.getOrDefault(emptyList()),
                productos = resultadoProductos.getOrDefault(emptyList()),
                ubicaciones = resultadoUbicaciones.getOrDefault(emptyList()),
                error = null
            )
        }
    }

    fun seleccionarCliente(cliente: Cliente) {
        _estado.value = _estado.value.copy(
            clienteSeleccionado = cliente,
            error = null
        )
    }

    fun seleccionarProducto(producto: Producto) {
        _estado.value = _estado.value.copy(
            productoSeleccionado = producto,
            error = null
        )
    }

    fun seleccionarUbicacion(ubicacion: Ubicacion) {
        _estado.value = _estado.value.copy(
            ubicacionSeleccionada = ubicacion,
            error = null
        )
    }

    fun actualizarDescripcion(descripcion: String) {
        _estado.value = _estado.value.copy(
            descripcion = descripcion,
            error = null
        )
    }

    fun crearGarantiaCompleta(
        nombreCliente: String,
        clienteExistenteId: String?,
        telefono: String,
        correo: String,
        marca: String,
        modelo: String,
        productoExistenteId: String?,
        numeroSerie: String,
        fechaCompra: Long,
        descripcion: String,
        prioridad: String,
        fechaApertura: Long,
        ubicacionInicialId: String,
        usuarioId: String
    ) {
        val actual = _estado.value
        if (actual.cargando) return

        val datosObligatorios = listOf(
            nombreCliente,
            marca,
            modelo,
            descripcion,
            ubicacionInicialId,
            usuarioId
        )
        if (datosObligatorios.any(String::isBlank)) {
            _estado.value = actual.copy(
                error = "Completa los campos obligatorios antes de crear la garantía."
            )
            return
        }

        val clienteExistente = clienteExistenteId?.let { id ->
            actual.clientes.firstOrNull { it.id == id }
        }
        if (!clienteExistenteId.isNullOrBlank() && clienteExistente == null) {
            _estado.value = actual.copy(
                error = "No se ha encontrado el cliente seleccionado. Vuelve a elegirlo."
            )
            return
        }
        val productoExistente = productoExistenteId?.let { id ->
            actual.productos.firstOrNull { it.id == id }
        }
        if (!productoExistenteId.isNullOrBlank() && productoExistente == null) {
            _estado.value = actual.copy(
                error = "No se ha encontrado el producto seleccionado. Vuelve a elegirlo."
            )
            return
        }

        _estado.value = actual.copy(
            cargando = true,
            error = null,
            expedienteCreado = false,
            expedienteCreadoId = null
        )

        viewModelScope.launch {
            val resultadoCliente = if (clienteExistente != null) {
                Result.success(clienteExistente)
            } else {
                repositorioCliente.crearCliente(
                    Cliente(
                        nombre = nombreCliente.trim(),
                        telefono = telefono.trim(),
                        correo = correo.trim()
                    )
                )
            }
            if (resultadoCliente.isFailure) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = resultadoCliente.exceptionOrNull()?.message
                        ?: "No se ha podido guardar el cliente."
                )
                return@launch
            }
            val cliente = resultadoCliente.getOrThrow()

            val resultadoProducto = if (productoExistente != null) {
                Result.success(productoExistente)
            } else {
                repositorioProducto.crearProducto(
                    Producto(
                        marca = marca.trim(),
                        modelo = modelo.trim(),
                        numeroSerie = numeroSerie.trim(),
                        fechaCompra = fechaCompra
                    )
                )
            }
            if (resultadoProducto.isFailure) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = resultadoProducto.exceptionOrNull()?.message
                        ?: "No se ha podido guardar el producto."
                )
                return@launch
            }
            val producto = resultadoProducto.getOrThrow()

            val resultadoExpediente = crearExpedienteCasoUso(
                clienteId = cliente.id,
                productoId = producto.id,
                descripcion = descripcion.trim(),
                usuarioId = usuarioId,
                ubicacionInicialId = ubicacionInicialId,
                prioridad = prioridad,
                fechaApertura = fechaApertura
            )
            resultadoExpediente
                .onSuccess { expediente ->
                    _estado.value = _estado.value.copy(
                        cargando = false,
                        clientes = if (_estado.value.clientes.any { it.id == cliente.id }) {
                            _estado.value.clientes
                        } else {
                            _estado.value.clientes + cliente
                        },
                        productos = if (_estado.value.productos.any { it.id == producto.id }) {
                            _estado.value.productos
                        } else {
                            _estado.value.productos + producto
                        },
                        expedientes = _estado.value.expedientes + expediente,
                        clienteSeleccionado = cliente,
                        productoSeleccionado = producto,
                        ubicacionSeleccionada = _estado.value.ubicaciones
                            .firstOrNull { it.id == ubicacionInicialId },
                        expedienteCreado = true,
                        expedienteCreadoId = expediente.id,
                        error = null
                    )
                }
                .onFailure { excepcion ->
                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedienteCreado = false,
                        error = excepcion.message
                            ?: "No se ha podido crear la garantía."
                    )
                }
        }
    }

    fun crearExpediente(
        usuarioId: String
    ) {

        val estadoActual = _estado.value

        val cliente = estadoActual.clienteSeleccionado
        val producto = estadoActual.productoSeleccionado
        val ubicacion = estadoActual.ubicacionSeleccionada

        if (cliente == null) {
            _estado.value = estadoActual.copy(
                error = "Selecciona un cliente."
            )
            return
        }

        if (producto == null) {
            _estado.value = estadoActual.copy(
                error = "Selecciona un producto."
            )
            return
        }

        if (ubicacion == null) {
            _estado.value = estadoActual.copy(
                error = "Selecciona la ubicación inicial."
            )
            return
        }

        if (estadoActual.descripcion.isBlank()) {
            _estado.value = estadoActual.copy(
                error = "Introduce una descripción de la incidencia."
            )
            return
        }

        if (usuarioId.isBlank()) {
            _estado.value = estadoActual.copy(
                error = "No se ha podido identificar al usuario."
            )
            return
        }

        _estado.value = estadoActual.copy(
            cargando = true,
            error = null,
            expedienteCreado = false
        )

        viewModelScope.launch {

            val resultado = crearExpedienteCasoUso(
                clienteId = cliente.id,
                productoId = producto.id,
                descripcion = estadoActual.descripcion,
                usuarioId = usuarioId,
                ubicacionInicialId = ubicacion.id
            )

            resultado
                .onSuccess {
                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedienteCreado = true,
                        error = null
                    )
                }
                .onFailure { excepcion ->
                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedienteCreado = false,
                        error = excepcion.message
                            ?: "No se ha podido crear el expediente."
                    )
                }
        }
    }

    //CAMBIAR ESTADO ACTUAL DEL EXPEDIENTE
    fun cambiarEstado(
        expediente: ExpedienteGarantia,
        nuevoEstado: EstadoGarantia,
        usuarioId: String,
        ubicacionId: String,
        observacion: String
    ) {

        _estado.value = _estado.value.copy(
            cargando = true,
            error = null,
            expedienteActualizado = null
        )

        viewModelScope.launch {

            val resultado = gestionarExpedienteCasoUso(
                expediente = expediente,
                nuevoEstado = nuevoEstado,
                usuarioId = usuarioId,
                ubicacionId = ubicacionId,
                observacion = observacion
            )

            resultado
                .onSuccess { expedienteActualizado ->

                    val listaActualizada =
                        _estado.value.expedientes.map { elemento ->

                            if (elemento.id == expedienteActualizado.id) {
                                expedienteActualizado
                            } else {
                                elemento
                            }
                        }

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedientes = listaActualizada,
                        expedienteSeleccionado = expedienteActualizado,
                        expedienteActualizado = expedienteActualizado,
                        error = null
                    )
                }
                .onFailure { excepcion ->

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedienteActualizado = null,
                        error = excepcion.message
                            ?: "No se ha podido actualizar el expediente."
                    )
                }
        }
    }

    //REGISTRAR DIAGNOSTICO

    fun registrarDiagnostico(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        ubicacionId: String,
        diagnostico: String
    ) {

        if (diagnostico.isBlank()) {
            _estado.value = _estado.value.copy(
                error = "Introduce el diagnóstico."
            )
            return
        }

        _estado.value = _estado.value.copy(
            cargando = true,
            error = null,
            expedienteActualizado = null
        )

        viewModelScope.launch {

            val resultado =
                registrarDiagnosticoYResolucionCasoUso.registrarDiagnostico(
                    expediente = expediente,
                    usuarioId = usuarioId,
                    ubicacionId = ubicacionId,
                    diagnostico = diagnostico
                )

            resultado
                .onSuccess { expedienteActualizado ->

                    val listaActualizada =
                        _estado.value.expedientes.map { elemento ->

                            if (elemento.id == expedienteActualizado.id) {
                                expedienteActualizado
                            } else {
                                elemento
                            }
                        }

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedientes = listaActualizada,
                        expedienteSeleccionado = expedienteActualizado,
                        expedienteActualizado = expedienteActualizado,
                        error = null
                    )
                }
                .onFailure { excepcion ->

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedienteActualizado = null,
                        error = excepcion.message
                            ?: "No se ha podido registrar el diagnóstico."
                    )
                }
        }
    }

    //INICIAR REPARACIÓN

    fun iniciarReparacion(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        ubicacionId: String,
        observacion: String
    ) {

        if (observacion.isBlank()) {
            _estado.value = _estado.value.copy(
                error = "Introduce una observación."
            )
            return
        }

        _estado.value = _estado.value.copy(
            cargando = true,
            error = null,
            expedienteActualizado = null
        )

        viewModelScope.launch {

            val resultado =
                registrarDiagnosticoYResolucionCasoUso.iniciarReparacion(
                    expediente = expediente,
                    usuarioId = usuarioId,
                    ubicacionId = ubicacionId,
                    observacion = observacion
                )

            resultado
                .onSuccess { expedienteActualizado ->

                    val listaActualizada =
                        _estado.value.expedientes.map { elemento ->

                            if (elemento.id == expedienteActualizado.id) {
                                expedienteActualizado
                            } else {
                                elemento
                            }
                        }

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedientes = listaActualizada,
                        expedienteSeleccionado = expedienteActualizado,
                        expedienteActualizado = expedienteActualizado,
                        error = null
                    )
                }
                .onFailure { excepcion ->

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedienteActualizado = null,
                        error = excepcion.message
                            ?: "No se ha podido iniciar la reparación."
                    )
                }
        }
    }

    //REGISTRAR SUSTITUCIÓN

    fun registrarSustitucion(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        ubicacionId: String,
        observacion: String
    ) {

        if (observacion.isBlank()) {
            _estado.value = _estado.value.copy(
                error = "Introduce una observación."
            )
            return
        }

        _estado.value = _estado.value.copy(
            cargando = true,
            error = null,
            expedienteActualizado = null
        )

        viewModelScope.launch {

            val resultado =
                registrarDiagnosticoYResolucionCasoUso.registrarSustitucion(
                    expediente = expediente,
                    usuarioId = usuarioId,
                    ubicacionId = ubicacionId,
                    observacion = observacion
                )

            resultado
                .onSuccess { expedienteActualizado ->

                    val listaActualizada =
                        _estado.value.expedientes.map { elemento ->

                            if (elemento.id == expedienteActualizado.id) {
                                expedienteActualizado
                            } else {
                                elemento
                            }
                        }

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedientes = listaActualizada,
                        expedienteSeleccionado = expedienteActualizado,
                        expedienteActualizado = expedienteActualizado,
                        error = null
                    )
                }
                .onFailure { excepcion ->

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedienteActualizado = null,
                        error = excepcion.message
                            ?: "No se ha podido registrar la sustitución."
                    )
                }
        }
    }

    fun marcarComoReparado(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        ubicacionId: String,
        observacion: String
    ) {

        if (observacion.isBlank()) {
            _estado.value = _estado.value.copy(
                error = "Introduce una observación."
            )
            return
        }

        _estado.value = _estado.value.copy(
            cargando = true,
            error = null,
            expedienteActualizado = null
        )

        viewModelScope.launch {

            val resultado =
                registrarDiagnosticoYResolucionCasoUso.marcarComoReparado(
                    expediente = expediente,
                    usuarioId = usuarioId,
                    ubicacionId = ubicacionId,
                    observacion = observacion
                )

            resultado
                .onSuccess { expedienteActualizado ->

                    val listaActualizada =
                        _estado.value.expedientes.map { elemento ->

                            if (elemento.id == expedienteActualizado.id) {
                                expedienteActualizado
                            } else {
                                elemento
                            }
                        }

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedientes = listaActualizada,
                        expedienteSeleccionado = expedienteActualizado,
                        expedienteActualizado = expedienteActualizado,
                        error = null
                    )
                }
                .onFailure { excepcion ->

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedienteActualizado = null,
                        error = excepcion.message
                            ?: "No se ha podido marcar el expediente como reparado."
                    )
                }
        }
    }

    fun cargarExpedientes() {

        _estado.value = _estado.value.copy(
            cargando = true,
            error = null
        )

        viewModelScope.launch {

            val resultado = repositorioGarantia.obtenerExpedientes()

            resultado
                .onSuccess { expedientes ->

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedientes = expedientes,
                        error = null
                    )
                }
                .onFailure { excepcion ->

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        error = excepcion.message
                            ?: "No se han podido cargar los expedientes."
                    )
                }
        }
    }

    //SELECCIONAR EXPEDIENTE
    fun seleccionarExpediente(
        expediente: ExpedienteGarantia
    ) {

        _estado.value = _estado.value.copy(
            expedienteSeleccionado = expediente,
            expedienteActualizado = null,
            error = null
        )
    }

    fun limpiarError() {
        _estado.value = _estado.value.copy(
            error = null
        )
    }

    //CARGAR DATOS DE GESTIÓN DE EXPEDIENTES

    fun cargarDatosGestion() {

        _estado.value = _estado.value.copy(cargando = true, error = null)

        viewModelScope.launch {
            val resultadoExpedientes = repositorioGarantia.obtenerExpedientes()
            val resultadoUbicaciones = repositorioUbicacion.obtenerUbicaciones()
            val resultadoClientes = repositorioCliente.obtenerClientes()
            val resultadoProductos = repositorioProducto.obtenerProductos()

            if (resultadoExpedientes.isFailure || resultadoUbicaciones.isFailure) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = "No se han podido cargar los expedientes y ubicaciones."
                )
                return@launch
            }

            _estado.value = _estado.value.copy(
                cargando = false,
                expedientes = resultadoExpedientes.getOrDefault(emptyList()),
                ubicaciones = resultadoUbicaciones.getOrDefault(emptyList()),
                clientes = resultadoClientes.getOrDefault(emptyList()),
                productos = resultadoProductos.getOrDefault(emptyList()),
                error = null
            )
        }
    }

    fun limpiarResultado() {
        _estado.value = _estado.value.copy(
            expedienteCreado = false,
            expedienteCreadoId = null,
            error = null
        )
    }

    //CARGAR HISTORIAL DE EVENTOS

    fun cargarHistorial(
        expedienteId: String
    ) {

        _estado.value = _estado.value.copy(
            cargando = true,
            error = null,
            eventosHistorial = emptyList()
        )

        viewModelScope.launch {

            val resultado = consultarHistorialCasoUso(
                expedienteId = expedienteId
            )

            resultado
                .onSuccess { eventos ->

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        eventosHistorial = eventos,
                        error = null
                    )
                }
                .onFailure { excepcion ->

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        eventosHistorial = emptyList(),
                        error = excepcion.message
                            ?: "No se ha podido cargar el historial."
                    )
                }
        }
    }


    fun cargarHistorialExpandido(expedienteId: String) {
        if (expedienteId.isBlank()) return

        val estadoActual = _estado.value

        // La presencia de la clave también representa un historial vacío ya consultado.
        if (
            expedienteId in estadoActual.historialesPorExpediente ||
            expedienteId in estadoActual.historialesCargando
        ) {
            return
        }

        _estado.value = estadoActual.copy(
            historialesCargando = estadoActual.historialesCargando + expedienteId,
            erroresHistorialPorExpediente =
                estadoActual.erroresHistorialPorExpediente - expedienteId
        )

        viewModelScope.launch {
            consultarHistorialCasoUso(expedienteId)
                .onSuccess { eventos ->
                    val estadoActualizado = _estado.value
                    _estado.value = estadoActualizado.copy(
                        historialesPorExpediente =
                            estadoActualizado.historialesPorExpediente +
                                    (expedienteId to eventos.sortedBy { it.fechaHora }),
                        historialesCargando =
                            estadoActualizado.historialesCargando - expedienteId,
                        erroresHistorialPorExpediente =
                            estadoActualizado.erroresHistorialPorExpediente - expedienteId
                    )
                }
                .onFailure { excepcion ->
                    val estadoActualizado = _estado.value
                    _estado.value = estadoActualizado.copy(
                        historialesCargando =
                            estadoActualizado.historialesCargando - expedienteId,
                        erroresHistorialPorExpediente =
                            estadoActualizado.erroresHistorialPorExpediente +
                                    (
                                            expedienteId to (
                                                    excepcion.message
                                                        ?: "No se ha podido cargar el historial."
                                                    )
                                            )
                    )
                }
        }
    }

    //REGISTRAR DEVOLUCIÓN

    fun registrarDevolucion(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        ubicacionId: String,
        observacion: String
    ) {

        if (observacion.isBlank()) {
            _estado.value = _estado.value.copy(
                error = "Introduce una observación."
            )
            return
        }

        _estado.value = _estado.value.copy(
            cargando = true,
            error = null,
            expedienteActualizado = null
        )

        viewModelScope.launch {

            val resultado =
                registrarDevolucionYCierreCasoUso.registrarDevolucion(
                    expediente = expediente,
                    usuarioId = usuarioId,
                    ubicacionId = ubicacionId,
                    observacion = observacion
                )

            resultado
                .onSuccess { expedienteActualizado ->

                    val listaActualizada =
                        _estado.value.expedientes.map { elemento ->

                            if (elemento.id == expedienteActualizado.id) {
                                expedienteActualizado
                            } else {
                                elemento
                            }
                        }

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedientes = listaActualizada,
                        expedienteSeleccionado = expedienteActualizado,
                        expedienteActualizado = expedienteActualizado,
                        error = null
                    )
                }
                .onFailure { excepcion ->

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedienteActualizado = null,
                        error = excepcion.message
                            ?: "No se ha podido registrar la devolución."
                    )
                }
        }
    }

    //CERRAR GARANTÍA

    fun cerrarGarantia(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        observacion: String
    ) {

        if (observacion.isBlank()) {
            _estado.value = _estado.value.copy(
                error = "Introduce una observación."
            )
            return
        }

        _estado.value = _estado.value.copy(
            cargando = true,
            error = null,
            expedienteActualizado = null
        )

        viewModelScope.launch {

            val resultado =
                registrarDevolucionYCierreCasoUso.cerrarGarantia(
                    expediente = expediente,
                    usuarioId = usuarioId,
                    observacion = observacion
                )

            resultado
                .onSuccess { expedienteActualizado ->

                    val listaActualizada =
                        _estado.value.expedientes.map { elemento ->

                            if (elemento.id == expedienteActualizado.id) {
                                expedienteActualizado
                            } else {
                                elemento
                            }
                        }

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedientes = listaActualizada,
                        expedienteSeleccionado = expedienteActualizado,
                        expedienteActualizado = expedienteActualizado,
                        error = null
                    )
                }
                .onFailure { excepcion ->

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedienteActualizado = null,
                        error = excepcion.message
                            ?: "No se ha podido cerrar el expediente."
                    )
                }
        }
    }

    fun notificarCliente(
        expediente: ExpedienteGarantia,
        usuarioId: String,
        observacion: String
    ) {

        if (observacion.isBlank()) {
            _estado.value = _estado.value.copy(
                error = "Introduce una observación."
            )
            return
        }

        _estado.value = _estado.value.copy(
            cargando = true,
            error = null,
            expedienteActualizado = null
        )

        viewModelScope.launch {

            val resultado =
                registrarDevolucionYCierreCasoUso.notificarCliente(
                    expediente = expediente,
                    usuarioId = usuarioId,
                    observacion = observacion
                )

            resultado
                .onSuccess { expedienteActualizado ->

                    val listaActualizada =
                        _estado.value.expedientes.map { elemento ->

                            if (elemento.id == expedienteActualizado.id) {
                                expedienteActualizado
                            } else {
                                elemento
                            }
                        }

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedientes = listaActualizada,
                        expedienteSeleccionado = expedienteActualizado,
                        expedienteActualizado = expedienteActualizado,
                        error = null
                    )
                }
                .onFailure { excepcion ->

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        expedienteActualizado = null,
                        error = excepcion.message
                            ?: "No se ha podido registrar la notificación."
                    )
                }
        }
    }

}
