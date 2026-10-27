package com.nalix.servigarantia.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nalix.servigarantia.ui.theme.FormaTarjeta

@Composable
fun TarjetaServi(
    modifier: Modifier = Modifier,
    contenidoInterior: PaddingValues = PaddingValues(16.dp),
    resaltada: Boolean = false,
    alPulsar: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val colores = MaterialTheme.colorScheme

    Card(
        modifier = modifier.then(
            if (alPulsar != null) {
                Modifier.clickable(onClick = alPulsar)
            } else {
                Modifier
            }
        ),
        shape = FormaTarjeta,
        colors = CardDefaults.cardColors(
            containerColor = colores.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (resaltada) 2.dp else 0.dp
        ),
        border = BorderStroke(
            width = if (resaltada) 1.5.dp else 1.dp,
            color = if (resaltada) colores.primary.copy(alpha = 0.55f)
            else colores.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contenidoInterior),
            content = contenido
        )
    }
}