package com.nalix.servigarantia.presentacion.productos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nalix.servigarantia.dominio.repositorio.RepositorioProducto

class ProductoViewModelFactory(
    private val repositorioProducto: RepositorioProducto
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductoViewModel::class.java)) {
            return ProductoViewModel(repositorioProducto) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}