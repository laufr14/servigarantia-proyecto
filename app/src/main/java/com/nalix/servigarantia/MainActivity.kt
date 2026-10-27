package com.nalix.servigarantia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.nalix.servigarantia.navegacion.NavegacionAplicacion
import com.nalix.servigarantia.ui.theme.ServiGarantiaTheme


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            ServiGarantiaTheme {

                val navController = rememberNavController()

                NavegacionAplicacion(
                    navController = navController
                )
            }
        }
    }
}