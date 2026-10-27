package com.nalix.servigarantia.presentacion.metricas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nalix.servigarantia.dominio.casouso.ConsultarMetricasCasoUso

class MetricasViewModelFactory(
    private val consultarMetricasCasoUso: ConsultarMetricasCasoUso
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                MetricasViewModel::class.java
            )
        ) {
            return MetricasViewModel(
                consultarMetricasCasoUso =
                    consultarMetricasCasoUso
            ) as T
        }

        throw IllegalArgumentException(
            "ViewModel desconocido: ${modelClass.name}"
        )
    }
}