package com.nalix.servigarantia.presentacion.autenticacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nalix.servigarantia.dominio.casouso.EnviarRestablecimientoContrasenaCasoUso
import com.nalix.servigarantia.dominio.casouso.IniciarSesionCasoUso

class InicioSesionViewModelFactory(
    private val iniciarSesionCasoUso: IniciarSesionCasoUso,
    private val enviarRestablecimientoContrasenaCasoUso:
    EnviarRestablecimientoContrasenaCasoUso
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InicioSesionViewModel::class.java)) {
            return InicioSesionViewModel(
                iniciarSesionCasoUso = iniciarSesionCasoUso,
                enviarRestablecimientoContrasenaCasoUso =
                    enviarRestablecimientoContrasenaCasoUso
            ) as T
        }

        throw IllegalArgumentException(
            "ViewModel desconocido: ${modelClass.name}"
        )
    }
}