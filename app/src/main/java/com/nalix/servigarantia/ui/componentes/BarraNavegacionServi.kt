package com.nalix.servigarantia.ui.componentes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

enum class SeccionNavegacionServi {
    Inicio,
    Garantias,
    Productos,
    Metricas
}

@Composable
fun BarraNavegacionServi(
    seccionActual: SeccionNavegacionServi,
    mostrarMetricas: Boolean,
    alIrInicio: () -> Unit,
    alIrGarantias: () -> Unit,
    alIrProductos: () -> Unit,
    alIrMetricas: () -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            selected = seccionActual == SeccionNavegacionServi.Inicio,
            onClick = alIrInicio,
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null
                )
            },
            label = { Text("Inicio") }
        )

        NavigationBarItem(
            selected = seccionActual == SeccionNavegacionServi.Garantias,
            onClick = alIrGarantias,
            icon = {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null
                )
            },
            label = { Text("Garantías") }
        )

        NavigationBarItem(
            selected = seccionActual == SeccionNavegacionServi.Productos,
            onClick = alIrProductos,
            icon = {
                Icon(
                    imageVector = Icons.Default.Inventory2,
                    contentDescription = null
                )
            },
            label = { Text("Productos") }
        )

        if (mostrarMetricas) {
            NavigationBarItem(
                selected = seccionActual == SeccionNavegacionServi.Metricas,
                onClick = alIrMetricas,
                icon = {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null
                    )
                },
                label = { Text("Métricas") }
            )
        }
    }
}