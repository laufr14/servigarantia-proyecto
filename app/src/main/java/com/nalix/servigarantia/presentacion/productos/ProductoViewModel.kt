package com.nalix.servigarantia.presentacion.productos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nalix.servigarantia.dominio.repositorio.RepositorioProducto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductoViewModel(
    private val repositorioProducto: RepositorioProducto
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoProductos())
    val estado: StateFlow<EstadoProductos> = _estado.asStateFlow()

    fun cargarProductos() {
        if (_estado.value.cargando) return

        _estado.value = _estado.value.copy(cargando = true, error = null)

        viewModelScope.launch {
            repositorioProducto.obtenerProductos()
                .onSuccess { productos ->
                    _estado.value = EstadoProductos(productos = productos)
                }
                .onFailure { error ->
                    _estado.value = _estado.value.copy(
                        cargando = false,
                        error = error.message ?: "No se han podido cargar los productos."
                    )
                }
        }
    }
}