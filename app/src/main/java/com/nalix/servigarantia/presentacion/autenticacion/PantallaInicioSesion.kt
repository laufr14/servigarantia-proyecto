package com.nalix.servigarantia.presentacion.autenticacion

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nalix.servigarantia.R
import com.nalix.servigarantia.dominio.modelo.Usuario
import com.nalix.servigarantia.ui.componentes.BotonServi
import com.nalix.servigarantia.ui.componentes.CampoTextoServi

@Composable
fun PantallaInicioSesion(
    viewModel: InicioSesionViewModel,
    alIniciarSesion: (Usuario) -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    var mostrarContrasena by remember { mutableStateOf(false) }

    var mostrarDialogoRecuperacion by remember { mutableStateOf(false) }
    var correoRecuperacion by remember { mutableStateOf("") }

    fun cerrarDialogoRecuperacion() {
        mostrarDialogoRecuperacion = false
        viewModel.limpiarEstadoRestablecimiento()
    }

    LaunchedEffect(estado.autenticado, estado.usuario) {
        estado.usuario?.let(alIniciarSesion)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.icono_original),
                contentDescription = "ServiGarantía",
                modifier = Modifier.size(78.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "ServiGarantía",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Gestión y trazabilidad de garantías",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            CampoTextoServi(
                valor = estado.correo,
                alCambiar = viewModel::actualizarCorreo,
                etiqueta = "Email",
                sugerencia = "nombre@empresa.com",
                habilitado = !estado.cargando,
                iconoInicial = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email"
                    )
                },
                opcionesTeclado = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                accionesTeclado = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            CampoTextoServi(
                valor = estado.contrasena,
                alCambiar = viewModel::actualizarContrasena,
                etiqueta = "Contraseña",
                sugerencia = "Contraseña",
                habilitado = !estado.cargando,
                iconoInicial = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Contraseña"
                    )
                },
                iconoFinal = {
                    IconButton(
                        onClick = { mostrarContrasena = !mostrarContrasena },
                        enabled = !estado.cargando
                    ) {
                        Icon(
                            imageVector = if (mostrarContrasena) {
                                Icons.Default.VisibilityOff
                            } else {
                                Icons.Default.Visibility
                            },
                            contentDescription = if (mostrarContrasena) {
                                "Ocultar contraseña"
                            } else {
                                "Mostrar contraseña"
                            }
                        )
                    }
                },
                transformacionVisual = if (mostrarContrasena) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                opcionesTeclado = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                accionesTeclado = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        if (!estado.cargando) {
                            viewModel.iniciarSesion()
                        }
                    }
                )
            )

            estado.error?.let { mensaje ->
                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = mensaje,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            BotonServi(
                texto = if (estado.cargando) "Iniciando sesión" else "Iniciar sesión",
                alPulsar = {
                    focusManager.clearFocus()
                    viewModel.iniciarSesion()
                },
                modifier = Modifier.fillMaxWidth(),
                habilitado = !estado.cargando,
                cargando = estado.cargando
            )

            TextButton(
                onClick = {
                    correoRecuperacion = estado.correo
                    viewModel.limpiarEstadoRestablecimiento()
                    mostrarDialogoRecuperacion = true
                },
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "¿Has olvidado tu contraseña?",
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(72.dp))

            Text(
                text = "Acceso interno seguro",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        if (mostrarDialogoRecuperacion) {
            AlertDialog(
                onDismissRequest = {
                    if (!estado.restablecimientoCargando) {
                        cerrarDialogoRecuperacion()
                    }
                },
                title = {
                    Text("Restablecer contraseña")
                },
                text = {
                    Column {
                        if (estado.restablecimientoEnviado) {
                            Text(
                                "Si existe una cuenta asociada a ese correo, recibirás instrucciones para restablecer la contraseña."
                            )
                        } else {
                            Text("Introduce el correo asociado a tu cuenta.")

                            Spacer(Modifier.height(12.dp))

                            CampoTextoServi(
                                valor = correoRecuperacion,
                                alCambiar = {
                                    correoRecuperacion = it
                                    viewModel.limpiarEstadoRestablecimiento()
                                },
                                etiqueta = "Email",
                                sugerencia = "nombre@empresa.com",
                                habilitado = !estado.restablecimientoCargando,
                                error = estado.errorRestablecimiento,
                                opcionesTeclado = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Done
                                ),
                                accionesTeclado = KeyboardActions(
                                    onDone = {
                                        viewModel.solicitarRestablecimiento(
                                            correoRecuperacion
                                        )
                                    }
                                )
                            )

                            if (estado.restablecimientoCargando) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Enviando solicitud…",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    if (estado.restablecimientoEnviado) {
                        TextButton(onClick = ::cerrarDialogoRecuperacion) {
                            Text("Cerrar")
                        }
                    } else {
                        BotonServi(
                            texto = "Enviar enlace",
                            alPulsar = {
                                viewModel.solicitarRestablecimiento(
                                    correoRecuperacion
                                )
                            },
                            habilitado = !estado.restablecimientoCargando,
                            cargando = estado.restablecimientoCargando
                        )
                    }
                },
                dismissButton = {
                    if (!estado.restablecimientoEnviado) {
                        TextButton(
                            onClick = ::cerrarDialogoRecuperacion,
                            enabled = !estado.restablecimientoCargando
                        ) {
                            Text("Cancelar")
                        }
                    }
                }
            )
        }
    }
}