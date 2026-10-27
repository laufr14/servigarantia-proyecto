package com.nalix.servigarantia.presentacion.autenticacion

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nalix.servigarantia.dominio.casouso.EnviarRestablecimientoContrasenaCasoUso
import com.nalix.servigarantia.dominio.casouso.IniciarSesionCasoUso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class InicioSesionViewModel(
    private val iniciarSesionCasoUso: IniciarSesionCasoUso,
    private val enviarRestablecimientoContrasenaCasoUso:
    EnviarRestablecimientoContrasenaCasoUso
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoInicioSesion())
    val estado: StateFlow<EstadoInicioSesion> = _estado.asStateFlow()

    fun actualizarCorreo(correo: String) {
        _estado.value = _estado.value.copy(
            correo = correo,
            error = null
        )
    }

    fun actualizarContrasena(contrasena: String) {
        _estado.value = _estado.value.copy(
            contrasena = contrasena,
            error = null
        )
    }

    fun iniciarSesion() {
        val estadoActual = _estado.value
        val correo = estadoActual.correo.trim()

        if (correo.isBlank()) {
            _estado.value = estadoActual.copy(
                error = "Introduce tu correo electrónico."
            )
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            _estado.value = estadoActual.copy(
                error = "Introduce un correo electrónico válido."
            )
            return
        }

        if (estadoActual.contrasena.isBlank()) {
            _estado.value = estadoActual.copy(
                error = "Introduce tu contraseña."
            )
            return
        }

        _estado.value = estadoActual.copy(
            correo = correo,
            cargando = true,
            error = null
        )

        viewModelScope.launch {
            iniciarSesionCasoUso(
                correo = correo,
                contrasena = estadoActual.contrasena
            ).onSuccess { usuario ->
                _estado.value = _estado.value.copy(
                    cargando = false,
                    autenticado = true,
                    usuario = usuario,
                    error = null
                )
            }.onFailure {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    autenticado = false,
                    usuario = null,
                    error = "No se ha podido iniciar sesión. Comprueba tus credenciales."
                )
            }
        }
    }

    fun solicitarRestablecimiento(correoIntroducido: String) {
        val correo = correoIntroducido.trim()
        val estadoActual = _estado.value

        if (estadoActual.restablecimientoCargando) return

        if (correo.isBlank()) {
            _estado.value = estadoActual.copy(
                restablecimientoEnviado = false,
                errorRestablecimiento = "Introduce tu correo electrónico."
            )
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            _estado.value = estadoActual.copy(
                restablecimientoEnviado = false,
                errorRestablecimiento = "Introduce un correo electrónico válido."
            )
            return
        }

        _estado.value = estadoActual.copy(
            restablecimientoCargando = true,
            restablecimientoEnviado = false,
            errorRestablecimiento = null
        )

        viewModelScope.launch {
            enviarRestablecimientoContrasenaCasoUso(correo)
                .onSuccess {
                    _estado.value = _estado.value.copy(
                        restablecimientoCargando = false,
                        restablecimientoEnviado = true,
                        errorRestablecimiento = null
                    )
                }
                .onFailure {
                    _estado.value = _estado.value.copy(
                        restablecimientoCargando = false,
                        restablecimientoEnviado = false,
                        errorRestablecimiento =
                            "No se pudo enviar el correo. Comprueba tu conexión e inténtalo de nuevo."
                    )
                }
        }
    }

    fun limpiarEstadoRestablecimiento() {
        if (_estado.value.restablecimientoCargando) return

        _estado.value = _estado.value.copy(
            restablecimientoEnviado = false,
            errorRestablecimiento = null
        )
    }

    fun limpiarError() {
        _estado.value = _estado.value.copy(error = null)
    }
}