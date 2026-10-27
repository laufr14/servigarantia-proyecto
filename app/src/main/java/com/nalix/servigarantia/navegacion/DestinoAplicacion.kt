package com.nalix.servigarantia.navegacion

import com.nalix.servigarantia.dominio.modelo.RolUsuario

sealed class DestinoAplicacion(val ruta: String) {

    data object InicioSesion : DestinoAplicacion("inicio_sesion")

    data object Panel : DestinoAplicacion("panel/{rol}") {

        fun crearRuta(rol: RolUsuario): String {
            return "panel/${rol.name}"
        }
    }

    data object CrearGarantia : DestinoAplicacion("crear_garantia/{usuarioId}") {

        fun crearRuta(usuarioId: String): String {
            return "crear_garantia/$usuarioId"
        }
    }

    data object GestionarGarantias :
        DestinoAplicacion("gestionar_garantias/{usuarioId}?expedienteId={expedienteId}") {

        fun crearRuta(usuarioId: String, expedienteId: String? = null): String {
            return buildString {
                append("gestionar_garantias/$usuarioId")
                if (!expedienteId.isNullOrBlank()) {
                    append("?expedienteId=$expedienteId")
                }
            }
        }
    }

    data object DetalleGarantia :
        DestinoAplicacion("detalle_garantia/{usuarioId}/{expedienteId}") {
        fun crearRuta(usuarioId: String, expedienteId: String): String =
            "detalle_garantia/$usuarioId/$expedienteId"
    }

    data object HistorialGarantia :
        DestinoAplicacion("historial_garantia/{expedienteId}") {

        fun crearRuta(expedienteId: String): String {
            return "historial_garantia/$expedienteId"
        }
    }

    data object Productos : DestinoAplicacion("productos")

    data object ProductoDetalle : DestinoAplicacion("detalle_producto/{productoId}") {
        fun crearRuta(productoId: String): String = "detalle_producto/$productoId"
    }
    data object Metricas : DestinoAplicacion("metricas")
}
