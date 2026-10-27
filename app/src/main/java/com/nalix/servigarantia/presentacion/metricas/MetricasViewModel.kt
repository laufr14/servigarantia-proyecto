package com.nalix.servigarantia.presentacion.metricas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nalix.servigarantia.dominio.casouso.ConsultarMetricasCasoUso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MetricasViewModel(
    private val consultarMetricasCasoUso: ConsultarMetricasCasoUso
) : ViewModel() {

    private val _estado = MutableStateFlow(
        EstadoMetricas()
    )

    val estado: StateFlow<EstadoMetricas> =
        _estado.asStateFlow()

    fun cargarMetricas() {

        if (_estado.value.cargando) {
            return
        }

        _estado.value = _estado.value.copy(
            cargando = true,
            error = null
        )

        viewModelScope.launch {

            val resultado = consultarMetricasCasoUso()

            resultado
                .onSuccess { resumen ->

                    _estado.value = _estado.value.copy(
                        resumen = resumen,
                        cargando = false,
                        error = null
                    )
                }
                .onFailure { excepcion ->

                    _estado.value = _estado.value.copy(
                        cargando = false,
                        error = excepcion.message
                            ?: "No se han podido cargar las métricas."
                    )
                }
        }
    }

    fun limpiarError() {

        _estado.value = _estado.value.copy(
            error = null
        )
    }
}