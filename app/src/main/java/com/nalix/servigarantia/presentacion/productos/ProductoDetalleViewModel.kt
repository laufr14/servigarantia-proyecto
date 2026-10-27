package com.nalix.servigarantia.presentacion.productos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nalix.servigarantia.dominio.casouso.ConsultarDetalleProductoCasoUso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductoDetalleViewModel(
    private val consultarDetalleProductoCasoUso: ConsultarDetalleProductoCasoUso
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoDetalleProducto())
    val estado: StateFlow<EstadoDetalleProducto> = _estado.asStateFlow()

    fun cargarDetalle(productoId: String) {
        if (
            _estado.value.cargando &&
            _estado.value.productoIdSolicitado == productoId
        ) return

        _estado.value = EstadoDetalleProducto(
            productoIdSolicitado = productoId,
            cargando = true
        )

        viewModelScope.launch {
            consultarDetalleProductoCasoUso(productoId)
                .onSuccess { detalle ->
                    _estado.value = EstadoDetalleProducto(
                        productoIdSolicitado = productoId,
                        detalle = detalle
                    )
                }
                .onFailure { error ->
                    _estado.value = EstadoDetalleProducto(
                        productoIdSolicitado = productoId,
                        error = error.message
                            ?: "No se pudo cargar el detalle del producto."
                    )
                }
        }
    }
}