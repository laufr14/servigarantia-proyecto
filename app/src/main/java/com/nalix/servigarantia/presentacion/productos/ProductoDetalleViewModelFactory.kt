package com.nalix.servigarantia.presentacion.productos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nalix.servigarantia.dominio.casouso.ConsultarDetalleProductoCasoUso

class ProductoDetalleViewModelFactory(
    private val consultarDetalleProductoCasoUso: ConsultarDetalleProductoCasoUso
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductoDetalleViewModel::class.java)) {
            return ProductoDetalleViewModel(consultarDetalleProductoCasoUso) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}