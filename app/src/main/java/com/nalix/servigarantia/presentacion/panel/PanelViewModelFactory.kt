package com.nalix.servigarantia.presentacion.panel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nalix.servigarantia.dominio.casouso.ConsultarMetricasCasoUso
import com.nalix.servigarantia.dominio.repositorio.RepositorioCliente
import com.nalix.servigarantia.dominio.repositorio.RepositorioGarantia
import com.nalix.servigarantia.dominio.repositorio.RepositorioProducto
import com.nalix.servigarantia.dominio.repositorio.RepositorioUbicacion
import com.nalix.servigarantia.dominio.repositorio.RepositorioUsuario

class PanelViewModelFactory(
    private val repositorioUsuario: RepositorioUsuario,
    private val repositorioGarantia: RepositorioGarantia,
    private val repositorioCliente: RepositorioCliente,
    private val repositorioProducto: RepositorioProducto,
    private val repositorioUbicacion: RepositorioUbicacion,
    private val consultarMetricasCasoUso: ConsultarMetricasCasoUso
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PanelViewModel::class.java)) {
            return PanelViewModel(
                repositorioUsuario = repositorioUsuario,
                repositorioGarantia = repositorioGarantia,
                repositorioCliente = repositorioCliente,
                repositorioProducto = repositorioProducto,
                repositorioUbicacion = repositorioUbicacion,
                consultarMetricasCasoUso = consultarMetricasCasoUso
            ) as T
        }

        throw IllegalArgumentException(
            "ViewModel desconocido: ${modelClass.name}"
        )
    }
}