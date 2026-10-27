package com.nalix.servigarantia.presentacion.panel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nalix.servigarantia.dominio.casouso.ConsultarMetricasCasoUso
import com.nalix.servigarantia.dominio.repositorio.RepositorioCliente
import com.nalix.servigarantia.dominio.repositorio.RepositorioGarantia
import com.nalix.servigarantia.dominio.repositorio.RepositorioProducto
import com.nalix.servigarantia.dominio.repositorio.RepositorioUbicacion
import com.nalix.servigarantia.dominio.repositorio.RepositorioUsuario
import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.dominio.modelo.ExpedienteGarantia
import com.nalix.servigarantia.dominio.modelo.RolUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PanelViewModel(
    private val repositorioUsuario: RepositorioUsuario,
    private val repositorioGarantia: RepositorioGarantia,
    private val repositorioCliente: RepositorioCliente,
    private val repositorioProducto: RepositorioProducto,
    private val repositorioUbicacion: RepositorioUbicacion,
    private val consultarMetricasCasoUso: ConsultarMetricasCasoUso
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoPanel())

    val estado: StateFlow<EstadoPanel> = _estado.asStateFlow()

    fun cargarPanel(usuarioId: String, rol: RolUsuario?) {
        if (_estado.value.cargando) return

        _estado.value = _estado.value.copy(
            cargando = true,
            error = null
        )

        viewModelScope.launch {
            try {
                val usuario = runCatching {
                    repositorioUsuario.obtenerUsuario(usuarioId).getOrNull()
                }.getOrNull()

                val expedientes = runCatching {
                    repositorioGarantia.obtenerExpedientes().getOrDefault(emptyList())
                }.getOrDefault(emptyList())

                val clientes = runCatching {
                    repositorioCliente.obtenerClientes().getOrDefault(emptyList())
                }.getOrDefault(emptyList())

                val productos = runCatching {
                    repositorioProducto.obtenerProductos().getOrDefault(emptyList())
                }.getOrDefault(emptyList())

                val ubicaciones = runCatching {
                    repositorioUbicacion.obtenerUbicaciones().getOrDefault(emptyList())
                }.getOrDefault(emptyList())

                val resumen = if (rol == RolUsuario.TECNICO) {
                    null
                } else {
                    runCatching {
                        consultarMetricasCasoUso().getOrNull()
                    }.getOrNull()
                }

                val trabajoAsignado = if (rol == RolUsuario.TECNICO) {
                    expedientes
                        .filter {
                            it.tecnicoAsignadoId == usuarioId &&
                                it.estado != EstadoGarantia.CLOSED &&
                                it.estado != EstadoGarantia.REJECTED
                        }
                        .sortedWith(
                            compareBy<ExpedienteGarantia> {
                                when (it.prioridad.lowercase()) {
                                    "alta" -> 0
                                    "media" -> 1
                                    else -> 2
                                }
                            }.thenBy { it.fechaActualizacion }
                        )
                } else {
                    emptyList()
                }

                val casosRequierenAtencion = expedientes.count {
                    it.estado != EstadoGarantia.CLOSED &&
                        it.estado != EstadoGarantia.REJECTED
                }

                _estado.value = EstadoPanel(
                    usuario = usuario,
                    resumen = resumen,
                    casosRequierenAtencion = casosRequierenAtencion,
                    expedientesRecientes = expedientes
                        .sortedByDescending { it.fechaActualizacion }
                        .take(5),
                    trabajoAsignado = trabajoAsignado,
                    clientes = clientes,
                    productos = productos,
                    ubicaciones = ubicaciones,
                    expedientesClienteNotificado = if (
                        rol == RolUsuario.ATENCION_CLIENTE
                    ) {
                        expedientes
                            .filter { it.estado == EstadoGarantia.CUSTOMER_NOTIFIED }
                            .sortedByDescending { it.fechaActualizacion }
                    } else {
                        emptyList()
                    },
                    cargando = false,
                    error = null
                )
            } catch (excepcion: Exception) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = excepcion.message
                        ?: "Se ha producido un error inesperado al cargar el panel."
                )
            }
        }
    }

    fun recargar(usuarioId: String, rol: RolUsuario?) {
        _estado.value = EstadoPanel()
        cargarPanel(usuarioId, rol)
    }
}
