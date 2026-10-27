package com.nalix.servigarantia.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.nalix.servigarantia.data.firebase.FuenteDatosAutenticacionFirebase
import com.nalix.servigarantia.data.firebase.FuenteDatosFirestore
import com.nalix.servigarantia.data.repositorio.RepositorioAutenticacionImpl
import com.nalix.servigarantia.data.repositorio.RepositorioClienteImpl
import com.nalix.servigarantia.data.repositorio.RepositorioGarantiaImpl
import com.nalix.servigarantia.data.repositorio.RepositorioProductoImpl
import com.nalix.servigarantia.data.repositorio.RepositorioUbicacionImpl
import com.nalix.servigarantia.data.repositorio.RepositorioUsuarioImpl
import com.nalix.servigarantia.dominio.casouso.ConsultarHistorialCasoUso
import com.nalix.servigarantia.dominio.casouso.ConsultarMetricasCasoUso
import com.nalix.servigarantia.dominio.casouso.CrearExpedienteCasoUso
import com.nalix.servigarantia.dominio.casouso.EnviarRestablecimientoContrasenaCasoUso
import com.nalix.servigarantia.dominio.casouso.GestionarExpedienteCasoUso
import com.nalix.servigarantia.dominio.casouso.IniciarSesionCasoUso
import com.nalix.servigarantia.dominio.casouso.RegistrarDevolucionYCierreCasoUso
import com.nalix.servigarantia.dominio.casouso.RegistrarDiagnosticoYResolucionCasoUso
import com.nalix.servigarantia.dominio.modelo.RolUsuario
import com.nalix.servigarantia.presentacion.autenticacion.InicioSesionViewModel
import com.nalix.servigarantia.presentacion.autenticacion.InicioSesionViewModelFactory
import com.nalix.servigarantia.presentacion.autenticacion.PantallaInicioSesion
import com.nalix.servigarantia.presentacion.garantias.GarantiaViewModel
import com.nalix.servigarantia.presentacion.garantias.GarantiaViewModelFactory
import com.nalix.servigarantia.presentacion.garantias.PantallaCrearGarantia
import com.nalix.servigarantia.presentacion.garantias.PantallaDetalleGarantia
import com.nalix.servigarantia.presentacion.garantias.PantallaGestionarGarantias
import com.nalix.servigarantia.presentacion.garantias.PantallaHistorialGarantia
import com.nalix.servigarantia.presentacion.metricas.MetricasViewModel
import com.nalix.servigarantia.presentacion.metricas.MetricasViewModelFactory
import com.nalix.servigarantia.presentacion.metricas.PantallaMetricas
import com.nalix.servigarantia.presentacion.panel.PanelViewModel
import com.nalix.servigarantia.presentacion.panel.PanelViewModelFactory
import com.nalix.servigarantia.presentacion.panel.PantallaPanel
import com.nalix.servigarantia.ui.componentes.BarraNavegacionServi
import com.nalix.servigarantia.ui.componentes.SeccionNavegacionServi
import com.nalix.servigarantia.presentacion.productos.PantallaProductos
import com.nalix.servigarantia.presentacion.productos.ProductoViewModel
import com.nalix.servigarantia.presentacion.productos.ProductoViewModelFactory
import com.nalix.servigarantia.dominio.casouso.ConsultarDetalleProductoCasoUso
import com.nalix.servigarantia.presentacion.productos.PantallaDetalleProducto
import com.nalix.servigarantia.presentacion.productos.ProductoDetalleViewModel
import com.nalix.servigarantia.presentacion.productos.ProductoDetalleViewModelFactory

@Composable
fun NavegacionAplicacion(
    navController: NavHostController
) {
    // ---------------------------------------------------------
    // ESTADO DE SESIÓN Y NAVEGACIÓN PRINCIPAL
    // ---------------------------------------------------------

    var rolSesionNombre by remember {
        mutableStateOf<String?>(null)
    }

    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    val rolSesion = RolUsuario.entries.firstOrNull {
        it.name == rolSesionNombre
    }

    val usuarioIdSesion = FirebaseAuth.getInstance().currentUser?.uid

    val rutaPanelSesion = rolSesion?.let {
        DestinoAplicacion.Panel.crearRuta(it)
    }

    fun seleccionarRutaPrincipal(rutaDestino: String) {
        val rutaPanel = rutaPanelSesion ?: return

        navController.popBackStack(
            route = rutaPanel,
            inclusive = false
        )

        if (rutaDestino != rutaPanel) {
            navController.navigate(rutaDestino) {
                launchSingleTop = true
            }
        }
    }

    // ---------------------------------------------------------
    // FUENTES DE DATOS
    // ---------------------------------------------------------

    val fuenteDatosAutenticacion = remember {
        FuenteDatosAutenticacionFirebase()
    }

    val fuenteDatosFirestore = remember {
        FuenteDatosFirestore()
    }

    // ---------------------------------------------------------
    // REPOSITORIOS DE AUTENTICACIÓN
    // ---------------------------------------------------------

    val repositorioAutenticacion = remember {
        RepositorioAutenticacionImpl(
            fuenteDatosAutenticacion
        )
    }

    val repositorioUsuario = remember {
        RepositorioUsuarioImpl(
            fuenteDatosFirestore
        )
    }

    // ---------------------------------------------------------
    // CASOS DE USO Y FACTORY DE AUTENTICACIÓN
    // ---------------------------------------------------------

    val iniciarSesionCasoUso = remember {
        IniciarSesionCasoUso(
            repositorioAutenticacion = repositorioAutenticacion,
            repositorioUsuario = repositorioUsuario
        )
    }

    val enviarRestablecimientoContrasenaCasoUso = remember {
        EnviarRestablecimientoContrasenaCasoUso(
            repositorioAutenticacion = repositorioAutenticacion
        )
    }

    val inicioSesionViewModelFactory = remember {
        InicioSesionViewModelFactory(
            iniciarSesionCasoUso = iniciarSesionCasoUso,
            enviarRestablecimientoContrasenaCasoUso =
                enviarRestablecimientoContrasenaCasoUso
        )
    }

    // ---------------------------------------------------------
    // REPOSITORIOS DE GARANTÍAS
    // ---------------------------------------------------------

    val repositorioCliente = remember {
        RepositorioClienteImpl(
            fuenteDatosFirestore
        )
    }

    val repositorioProducto = remember {
        RepositorioProductoImpl(
            fuenteDatosFirestore
        )
    }

    val repositorioUbicacion = remember {
        RepositorioUbicacionImpl(
            fuenteDatosFirestore
        )
    }

    val repositorioGarantia = remember {
        RepositorioGarantiaImpl(
            fuenteDatosFirestore
        )
    }

    // ---------------------------------------------------------
    // CASOS DE USO DE GARANTÍAS
    // ---------------------------------------------------------

    val crearExpedienteCasoUso = remember {
        CrearExpedienteCasoUso(
            repositorioGarantia = repositorioGarantia,
            repositorioUsuario = repositorioUsuario
        )
    }

    val gestionarExpedienteCasoUso = remember {
        GestionarExpedienteCasoUso(
            repositorioGarantia = repositorioGarantia
        )
    }

    val registrarDiagnosticoYResolucionCasoUso = remember {
        RegistrarDiagnosticoYResolucionCasoUso(
            repositorioGarantia = repositorioGarantia
        )
    }

    val registrarDevolucionYCierreCasoUso = remember {
        RegistrarDevolucionYCierreCasoUso(
            repositorioGarantia = repositorioGarantia
        )
    }

    val consultarHistorialCasoUso = remember {
        ConsultarHistorialCasoUso(
            repositorioGarantia = repositorioGarantia
        )
    }

    val consultarMetricasCasoUso = remember {
        ConsultarMetricasCasoUso(
            repositorioGarantia = repositorioGarantia
        )
    }

    val consultarDetalleProductoCasoUso = remember {
        ConsultarDetalleProductoCasoUso(
            repositorioProducto = repositorioProducto,
            repositorioGarantia = repositorioGarantia,
            repositorioUbicacion = repositorioUbicacion
        )
    }

    // ---------------------------------------------------------
    // FACTORIES DE VIEWMODELS
    // ---------------------------------------------------------

    val garantiaViewModelFactory = remember {
        GarantiaViewModelFactory(
            crearExpedienteCasoUso = crearExpedienteCasoUso,
            gestionarExpedienteCasoUso = gestionarExpedienteCasoUso,
            registrarDiagnosticoYResolucionCasoUso =
                registrarDiagnosticoYResolucionCasoUso,
            consultarHistorialCasoUso = consultarHistorialCasoUso,
            registrarDevolucionYCierreCasoUso =
                registrarDevolucionYCierreCasoUso,
            repositorioCliente = repositorioCliente,
            repositorioProducto = repositorioProducto,
            repositorioUbicacion = repositorioUbicacion,
            repositorioGarantia = repositorioGarantia
        )
    }

    val metricasViewModelFactory = remember {
        MetricasViewModelFactory(
            consultarMetricasCasoUso = consultarMetricasCasoUso
        )
    }

    val panelViewModelFactory = remember {
        PanelViewModelFactory(
            repositorioUsuario = repositorioUsuario,
            repositorioGarantia = repositorioGarantia,
            repositorioCliente = repositorioCliente,
            repositorioProducto = repositorioProducto,
            repositorioUbicacion = repositorioUbicacion,
            consultarMetricasCasoUso = consultarMetricasCasoUso
        )
    }

    val productoViewModelFactory = remember {
        ProductoViewModelFactory(repositorioProducto)
    }

    val productoDetalleViewModelFactory = remember {
        ProductoDetalleViewModelFactory(consultarDetalleProductoCasoUso)
    }

    // ---------------------------------------------------------
    // NAVEGACIÓN INFERIOR Y ACCIÓN PRINCIPAL
    // ---------------------------------------------------------

    val mostrarBarraInferior =
        rutaActual == DestinoAplicacion.Panel.ruta ||
                rutaActual == DestinoAplicacion.CrearGarantia.ruta ||
                rutaActual == DestinoAplicacion.GestionarGarantias.ruta ||
                rutaActual == DestinoAplicacion.DetalleGarantia.ruta ||
                rutaActual == DestinoAplicacion.HistorialGarantia.ruta ||
                rutaActual == DestinoAplicacion.Productos.ruta ||
                rutaActual == DestinoAplicacion.ProductoDetalle.ruta ||
                rutaActual == DestinoAplicacion.Metricas.ruta

    Scaffold(
        bottomBar = {
            if (mostrarBarraInferior) {
                val seccion = when (rutaActual) {
                    DestinoAplicacion.CrearGarantia.ruta ->
                        SeccionNavegacionServi.Garantias

                    DestinoAplicacion.GestionarGarantias.ruta ->
                        SeccionNavegacionServi.Garantias

                    DestinoAplicacion.DetalleGarantia.ruta ->
                        SeccionNavegacionServi.Garantias

                    DestinoAplicacion.HistorialGarantia.ruta ->
                        SeccionNavegacionServi.Garantias

                    DestinoAplicacion.Productos.ruta ->
                        SeccionNavegacionServi.Productos

                    DestinoAplicacion.ProductoDetalle.ruta ->
                        SeccionNavegacionServi.Productos

                    DestinoAplicacion.Metricas.ruta ->
                        SeccionNavegacionServi.Metricas

                    else -> SeccionNavegacionServi.Inicio
                }

                BarraNavegacionServi(
                    seccionActual = seccion,
                    mostrarMetricas = rolSesion == RolUsuario.RESPONSABLE,
                    alIrInicio = {
                        rutaPanelSesion?.let(::seleccionarRutaPrincipal)
                    },
                    alIrGarantias = {
                        usuarioIdSesion?.let { id ->
                            seleccionarRutaPrincipal(
                                DestinoAplicacion.GestionarGarantias.crearRuta(id)
                            )
                        }
                    },
                    alIrProductos = {
                        seleccionarRutaPrincipal(DestinoAplicacion.Productos.ruta)
                    },
                    alIrMetricas = {
                        if (rolSesion == RolUsuario.RESPONSABLE) {
                            seleccionarRutaPrincipal(
                                DestinoAplicacion.Metricas.ruta
                            )
                        }
                    }
                )

            }

        },
        floatingActionButton = {
            if (
                rutaActual == DestinoAplicacion.Panel.ruta &&
                !usuarioIdSesion.isNullOrBlank() &&
                rolSesion == RolUsuario.ATENCION_CLIENTE
            ) {
                FloatingActionButton(
                    onClick = {
                        navController.navigate(
                            DestinoAplicacion.CrearGarantia.crearRuta(
                                usuarioIdSesion
                            )
                        )
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Nueva garantía"
                    )
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = DestinoAplicacion.InicioSesion.ruta,
            modifier = Modifier
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
        ) {
            // -----------------------------------------------------
            // INICIO DE SESIÓN
            // -----------------------------------------------------

            composable(
                route = DestinoAplicacion.InicioSesion.ruta
            ) {
                val viewModel: InicioSesionViewModel = viewModel(
                    factory = inicioSesionViewModelFactory
                )

                PantallaInicioSesion(
                    viewModel = viewModel,
                    alIniciarSesion = { usuario ->
                        // Guardar el rol para la navegación principal.
                        rolSesionNombre = usuario.rol.name

                        navController.navigate(
                            DestinoAplicacion.Panel.crearRuta(
                                usuario.rol
                            )
                        ) {
                            popUpTo(
                                DestinoAplicacion.InicioSesion.ruta
                            ) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // -----------------------------------------------------
            // PANEL PRINCIPAL
            // -----------------------------------------------------

            composable(
                route = DestinoAplicacion.Panel.ruta,
                arguments = listOf(
                    navArgument("rol") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val rolTexto = backStackEntry.arguments?.getString("rol")

                val rol = RolUsuario.entries.firstOrNull {
                    it.name == rolTexto
                }

                val usuarioId = FirebaseAuth.getInstance().currentUser?.uid

                if (rol != null) {
                    val panelViewModel: PanelViewModel = viewModel(
                        factory = panelViewModelFactory
                    )

                    PantallaPanel(
                        viewModel = panelViewModel,
                        usuarioId = usuarioId.orEmpty(),
                        rol = rol,
                        alCrearGarantia = {
                            if (!usuarioId.isNullOrBlank()) {
                                navController.navigate(
                                    DestinoAplicacion.CrearGarantia.crearRuta(
                                        usuarioId
                                    )
                                )
                            }
                        },
                        alGestionarGarantias = {
                            if (!usuarioId.isNullOrBlank()) {
                                navController.navigate(
                                    DestinoAplicacion.GestionarGarantias.crearRuta(
                                        usuarioId
                                    )
                                )
                            }
                        },
                        alVerMetricas = {
                            navController.navigate(
                                DestinoAplicacion.Metricas.ruta
                            )
                        },
                        alVerDetalleGarantia = { expedienteId ->
                            if (!usuarioId.isNullOrBlank()) {
                                navController.navigate(
                                    DestinoAplicacion.DetalleGarantia.crearRuta(
                                        usuarioId,
                                        expedienteId
                                    )
                                )
                            }
                        },
                        alContinuarIntervencion = { expedienteId ->
                            if (!usuarioId.isNullOrBlank()) {
                                navController.navigate(
                                    DestinoAplicacion.GestionarGarantias.crearRuta(
                                        usuarioId,
                                        expedienteId
                                    )
                                )
                            }
                        },
                        alCerrarSesion = {
                            repositorioAutenticacion.cerrarSesion()
                            rolSesionNombre = null

                            navController.navigate(
                                DestinoAplicacion.InicioSesion.ruta
                            ) {
                                popUpTo(navController.graph.id) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }

            // -----------------------------------------------------
            // CREAR EXPEDIENTE DE GARANTÍA
            // -----------------------------------------------------

            composable(
                route = DestinoAplicacion.CrearGarantia.ruta,
                arguments = listOf(
                    navArgument("usuarioId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val usuarioId = backStackEntry.arguments?.getString("usuarioId")

                if (!usuarioId.isNullOrBlank()) {
                    val viewModel: GarantiaViewModel = viewModel(
                        factory = garantiaViewModelFactory
                    )

                    PantallaCrearGarantia(
                        viewModel = viewModel,
                        usuarioId = usuarioId,
                        alVolver = {
                            navController.popBackStack()
                        },
                        alExpedienteCreado = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            // -----------------------------------------------------
            // GESTIONAR GARANTÍAS
            // -----------------------------------------------------

            composable(
                route = DestinoAplicacion.GestionarGarantias.ruta,
                arguments = listOf(
                    navArgument("usuarioId") {
                        type = NavType.StringType
                    },
                    navArgument("expedienteId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val usuarioId = backStackEntry.arguments?.getString("usuarioId")
                val expedienteInicialId =
                    backStackEntry.arguments?.getString("expedienteId")

                if (!usuarioId.isNullOrBlank()) {
                    val viewModel: GarantiaViewModel = viewModel(
                        factory = garantiaViewModelFactory
                    )

                    PantallaGestionarGarantias(
                        viewModel = viewModel,
                        usuarioId = usuarioId,
                        expedienteInicialId = expedienteInicialId,
                        alVolver = {
                            navController.popBackStack()
                        },
                        alVerDetalle = { expedienteId ->
                            navController.navigate(
                                DestinoAplicacion.DetalleGarantia.crearRuta(
                                    usuarioId,
                                    expedienteId
                                )
                            )
                        },
                        alVerHistorial = { expedienteId ->
                            navController.navigate(
                                DestinoAplicacion.HistorialGarantia.crearRuta(
                                    expedienteId
                                )
                            )
                        }
                    )
                }
            }

            composable(
                route = DestinoAplicacion.DetalleGarantia.ruta,
                arguments = listOf(
                    navArgument("usuarioId") { type = NavType.StringType },
                    navArgument("expedienteId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val usuarioId = backStackEntry.arguments?.getString("usuarioId")
                val expedienteId = backStackEntry.arguments?.getString("expedienteId")
                if (
                    !usuarioId.isNullOrBlank() &&
                    !expedienteId.isNullOrBlank() &&
                    rolSesion != null
                ) {
                    val viewModel: GarantiaViewModel = viewModel(
                        factory = garantiaViewModelFactory
                    )
                    PantallaDetalleGarantia(
                        viewModel = viewModel,
                        usuarioId = usuarioId,
                        rol = rolSesion,
                        expedienteId = expedienteId,
                        alVolver = { navController.popBackStack() },
                        alVerProducto = { productoId ->
                            navController.navigate(
                                DestinoAplicacion.ProductoDetalle.crearRuta(productoId)
                            )
                        }
                    )
                }
            }

            // -----------------------------------------------------
            // HISTORIAL DE GARANTÍA
            // -----------------------------------------------------

            composable(
                route = DestinoAplicacion.HistorialGarantia.ruta,
                arguments = listOf(
                    navArgument("expedienteId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val expedienteId = backStackEntry.arguments?.getString("expedienteId")

                if (!expedienteId.isNullOrBlank()) {
                    val viewModel: GarantiaViewModel = viewModel(
                        factory = garantiaViewModelFactory
                    )

                    PantallaHistorialGarantia(
                        viewModel = viewModel,
                        expedienteId = expedienteId,
                        alVolver = {
                            navController.popBackStack()
                        },
                        alVerDetalle = { id ->
                            usuarioIdSesion
                                ?.takeIf(String::isNotBlank)
                                ?.let { usuarioId ->
                                    navController.navigate(
                                        DestinoAplicacion.DetalleGarantia.crearRuta(
                                            usuarioId = usuarioId,
                                            expedienteId = id
                                        )
                                    )
                                }
                        }
                    )
                }
            }

            // -----------------------------------------------------
            // PRODUCTOS
            // -----------------------------------------------------

            composable(
                route = DestinoAplicacion.Productos.ruta
            ) {
                val productoViewModel: ProductoViewModel = viewModel(
                    factory = productoViewModelFactory
                )

                PantallaProductos(
                    viewModel = productoViewModel,
                    alVerProducto = { productoId ->
                        // Conexión del destino de detalle a producto
                        navController.navigate(
                            DestinoAplicacion.ProductoDetalle.crearRuta(productoId)
                        )
                    }
                )
            }

            // -----------------------------------------------------
            // MÉTRICAS
            // -----------------------------------------------------

            composable(
                route = DestinoAplicacion.Metricas.ruta
            ) {
                if (rolSesion == RolUsuario.RESPONSABLE) {
                    val metricasViewModel: MetricasViewModel = viewModel(
                        factory = metricasViewModelFactory
                    )

                    PantallaMetricas(
                        viewModel = metricasViewModel,
                        alVolver = {
                            navController.popBackStack()
                        },
                        alVerExpediente = { expedienteId ->
                            usuarioIdSesion?.takeIf(String::isNotBlank)?.let { usuarioId ->
                                navController.navigate(
                                    DestinoAplicacion.DetalleGarantia.crearRuta(
                                        usuarioId = usuarioId,
                                        expedienteId = expedienteId
                                    )
                                )
                            }
                        }
                    )
                } else {
                    LaunchedEffect(rolSesion) {
                        val rutaPanel = rutaPanelSesion
                        if (rutaPanel != null) {
                            navController.navigate(rutaPanel) {
                                popUpTo(DestinoAplicacion.Metricas.ruta) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        } else {
                            navController.popBackStack()
                        }
                    }
                }
            }

            // -----------------------------------------------------
            // PRODUCTO DETALLE
            // -----------------------------------------------------

            composable(
                route = DestinoAplicacion.ProductoDetalle.ruta,
                arguments = listOf(
                    navArgument("productoId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val productoId = backStackEntry.arguments?.getString("productoId")

                if (!productoId.isNullOrBlank()) {
                    val viewModel: ProductoDetalleViewModel = viewModel(
                        factory = productoDetalleViewModelFactory
                    )

                    PantallaDetalleProducto(
                        viewModel = viewModel,
                        productoId = productoId,
                        alVolver = { navController.popBackStack() },
                        alVerHistorial = { expedienteId ->
                            navController.navigate(
                                DestinoAplicacion.HistorialGarantia.crearRuta(expedienteId)
                            )
                        }
                    )
                }
            }
        } // NavHost
    } // Scaffold
} // NavegacionAplicacion
