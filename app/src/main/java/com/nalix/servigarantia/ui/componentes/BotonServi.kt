package com.nalix.servigarantia.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nalix.servigarantia.ui.theme.FormaBoton

enum class TipoBotonServi {
    Primario,
    Secundario,
    Texto
}

@Composable
fun BotonServi(
    texto: String,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    icono: (@Composable () -> Unit)? = null,
    cargando: Boolean = false,
    tipo: TipoBotonServi = TipoBotonServi.Primario
) {
    val colores = MaterialTheme.colorScheme
    val activo = habilitado && !cargando

    when (tipo) {
        TipoBotonServi.Primario -> {
            Button(
                onClick = alPulsar,
                modifier = modifier.heightIn(min = 50.dp),
                enabled = activo,
                shape = FormaBoton,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colores.primary,
                    contentColor = colores.onPrimary
                )
            ) {
                ContenidoBotonServi(
                    texto = texto,
                    icono = icono,
                    cargando = cargando,
                    colorCarga = colores.onPrimary
                )
            }
        }

        TipoBotonServi.Secundario -> {
            OutlinedButton(
                onClick = alPulsar,
                modifier = modifier.heightIn(min = 50.dp),
                enabled = activo,
                shape = FormaBoton,
                border = BorderStroke(1.dp, colores.outlineVariant),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = colores.primary
                )
            ) {
                ContenidoBotonServi(
                    texto = texto,
                    icono = icono,
                    cargando = cargando,
                    colorCarga = colores.primary
                )
            }
        }

        TipoBotonServi.Texto -> {
            TextButton(
                onClick = alPulsar,
                modifier = modifier.heightIn(min = 44.dp),
                enabled = activo,
                shape = FormaBoton,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
            ) {
                ContenidoBotonServi(
                    texto = texto,
                    icono = icono,
                    cargando = cargando,
                    colorCarga = colores.primary
                )
            }
        }
    }
}

@Composable
private fun ContenidoBotonServi(
    texto: String,
    icono: (@Composable () -> Unit)?,
    cargando: Boolean,
    colorCarga: Color
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (cargando) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = colorCarga
            )
        } else if (icono != null) {
            icono()
        }

        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge
        )
    }
}