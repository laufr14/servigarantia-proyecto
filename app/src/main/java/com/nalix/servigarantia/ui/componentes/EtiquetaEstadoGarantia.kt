package com.nalix.servigarantia.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nalix.servigarantia.dominio.modelo.EstadoGarantia
import com.nalix.servigarantia.ui.theme.AmbarContenedor
import com.nalix.servigarantia.ui.theme.AmbarContenedorOscuro
import com.nalix.servigarantia.ui.theme.AmbarSobreContenedor
import com.nalix.servigarantia.ui.theme.AmbarSobreContenedorOscuro
import com.nalix.servigarantia.ui.theme.FormaEtiqueta

@Composable
fun EtiquetaEstadoGarantia(
    estado: EstadoGarantia,
    modifier: Modifier = Modifier,
    compacta: Boolean = false
) {
    val visual = coloresEstadoGarantia(estado)

    Surface(
        modifier = modifier,
        shape = FormaEtiqueta,
        color = visual.fondo,
        contentColor = visual.texto,
        border = visual.borde?.let { color ->
            androidx.compose.foundation.BorderStroke(1.dp, color)
        }
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compacta) 8.dp else 10.dp,
                vertical = if (compacta) 4.dp else 6.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(visual.punto)
            )

            Text(
                text = nombreEstadoGarantia(estado),
                color = visual.texto,
                style = if (compacta) {
                    MaterialTheme.typography.labelSmall
                } else {
                    MaterialTheme.typography.labelMedium
                }
            )
        }
    }
}

fun nombreEstadoGarantia(estado: EstadoGarantia): String {
    return when (estado) {
        EstadoGarantia.RECEIVED -> "Recibida"
        EstadoGarantia.UNDER_REVIEW -> "En revisión"
        EstadoGarantia.APPROVED -> "Aprobada"
        EstadoGarantia.REJECTED -> "Rechazada"
        EstadoGarantia.SENT_TO_SERVICE -> "Enviada al SAT"
        EstadoGarantia.RECEIVED_BY_SERVICE -> "Recibida por SAT"
        EstadoGarantia.DIAGNOSIS -> "En diagnóstico"
        EstadoGarantia.IN_REPAIR -> "En reparación"
        EstadoGarantia.WAITING -> "En espera"
        EstadoGarantia.REPAIRED -> "Reparada"
        EstadoGarantia.REPLACED -> "Sustituida"
        EstadoGarantia.RETURNED_TO_STORE -> "Devuelta a tienda"
        EstadoGarantia.CUSTOMER_NOTIFIED -> "Cliente notificado"
        EstadoGarantia.CLOSED -> "Cerrada"
    }
}

@Composable
private fun coloresEstadoGarantia(
    estado: EstadoGarantia
): EstadoVisualGarantia {
    val colores = MaterialTheme.colorScheme
    val oscuro = isSystemInDarkTheme()

    val ambarFondo = if (oscuro) AmbarContenedorOscuro else AmbarContenedor
    val ambarTexto = if (oscuro) AmbarSobreContenedorOscuro else AmbarSobreContenedor

    return when (estado) {
        EstadoGarantia.RECEIVED,
        EstadoGarantia.UNDER_REVIEW,
        EstadoGarantia.SENT_TO_SERVICE,
        EstadoGarantia.RECEIVED_BY_SERVICE,
        EstadoGarantia.CUSTOMER_NOTIFIED -> EstadoVisualGarantia(
            fondo = colores.primaryContainer,
            texto = colores.primary,
            punto = colores.primary,
            borde = colores.primary.copy(alpha = 0.18f)
        )

        EstadoGarantia.APPROVED,
        EstadoGarantia.REPAIRED,
        EstadoGarantia.REPLACED,
        EstadoGarantia.RETURNED_TO_STORE -> EstadoVisualGarantia(
            fondo = colores.tertiaryContainer,
            texto = colores.onTertiaryContainer,
            punto = colores.tertiary,
            borde = colores.tertiary.copy(alpha = 0.18f)
        )

        EstadoGarantia.DIAGNOSIS,
        EstadoGarantia.IN_REPAIR,
        EstadoGarantia.WAITING -> EstadoVisualGarantia(
            fondo = ambarFondo,
            texto = ambarTexto,
            punto = ambarTexto,
            borde = ambarTexto.copy(alpha = 0.18f)
        )

        EstadoGarantia.REJECTED -> EstadoVisualGarantia(
            fondo = colores.errorContainer,
            texto = colores.onErrorContainer,
            punto = colores.error,
            borde = colores.error.copy(alpha = 0.18f)
        )

        EstadoGarantia.CLOSED -> EstadoVisualGarantia(
            fondo = colores.surfaceVariant,
            texto = colores.onSurfaceVariant,
            punto = colores.onSurfaceVariant,
            borde = colores.outlineVariant
        )
    }
}

private data class EstadoVisualGarantia(
    val fondo: Color,
    val texto: Color,
    val punto: Color,
    val borde: Color?
)