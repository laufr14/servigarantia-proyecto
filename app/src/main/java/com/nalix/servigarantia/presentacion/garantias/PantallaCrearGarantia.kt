package com.nalix.servigarantia.presentacion.garantias

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nalix.servigarantia.dominio.modelo.Cliente
import com.nalix.servigarantia.dominio.modelo.Producto
import com.nalix.servigarantia.dominio.modelo.Ubicacion
import com.nalix.servigarantia.ui.componentes.TarjetaServi
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val pasosGarantia = listOf("Cliente", "Producto", "Detalles", "Confirmación")
private val prioridadesGarantia = listOf("Alta", "Media", "Baja")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCrearGarantia(
    viewModel: GarantiaViewModel,
    usuarioId: String,
    alVolver: () -> Unit,
    alExpedienteCreado: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    var paso by remember { mutableIntStateOf(0) }
    var nombre by remember { mutableStateOf("") }
    var clienteExistenteId by remember { mutableStateOf<String?>(null) }
    var telefono by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var marca by remember { mutableStateOf("") }
    var modelo by remember { mutableStateOf("") }
    var productoExistenteId by remember { mutableStateOf<String?>(null) }
    var numeroSerie by remember { mutableStateOf("") }
    var fechaCompra by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var prioridad by remember { mutableStateOf("Media") }
    var fechaApertura by remember { mutableStateOf(fechaHoy()) }
    var ubicacionId by remember { mutableStateOf("") }
    var ubicacionMenuAbierto by remember { mutableStateOf(false) }
    var fechaPicker by remember { mutableStateOf<String?>(null) }
    var errorFormulario by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.limpiarResultado()
        viewModel.cargarDatosIniciales()
    }
    LaunchedEffect(estado.ubicaciones) {
        if (ubicacionId.isBlank()) {
            ubicacionId = estado.ubicaciones.firstOrNull()?.id.orEmpty()
        }
    }

    val ubicacionActual = estado.ubicaciones.firstOrNull { it.id == ubicacionId }
    val errorActual = errorFormulario ?: estado.error
    val creado = estado.expedienteCreado

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(if (creado) "Garantía creada" else "Nueva garantía")
                        if (!creado) {
                            Text(
                                "Paso ${paso + 1} de ${pasosGarantia.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = if (creado) alExpedienteCreado else alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        },
        bottomBar = {
            if (!creado) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (paso == 0) {
                        Button(
                            onClick = { validarPaso(0, nombre, marca, modelo, descripcion, fechaApertura, ubicacionId)?.let { errorFormulario = it } ?: run { errorFormulario = null; paso++ } },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !estado.cargando
                        ) { Text("Siguiente") }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    paso--
                                    errorFormulario = null
                                },
                                modifier = Modifier.weight(1f),
                                enabled = !estado.cargando
                            ) { Text("Atrás") }
                            Button(
                                onClick = {
                                    if (paso < 3) {
                                        val error = validarPaso(
                                            paso,
                                            nombre,
                                            marca,
                                            modelo,
                                            descripcion,
                                            fechaApertura,
                                            ubicacionId
                                        )
                                        if (error == null) {
                                            errorFormulario = null
                                            paso++
                                        } else errorFormulario = error
                                    } else {
                                        val fechaCompraMillis = fechaCompra.toFechaMillisOpcional()
                                        val aperturaMillis = fechaApertura.toFechaMillisOpcional()
                                        if (aperturaMillis == null) {
                                            errorFormulario = "Introduce la fecha de apertura en formato dd/MM/aaaa."
                                        } else {
                                            errorFormulario = null
                                            viewModel.crearGarantiaCompleta(
                                                nombreCliente = nombre,
                                                clienteExistenteId = clienteExistenteId,
                                                telefono = telefono,
                                                correo = correo,
                                                marca = marca,
                                                modelo = modelo,
                                                productoExistenteId = productoExistenteId,
                                                numeroSerie = numeroSerie,
                                                fechaCompra = fechaCompraMillis ?: 0L,
                                                descripcion = descripcion,
                                                prioridad = prioridad,
                                                fechaApertura = aperturaMillis,
                                                ubicacionInicialId = ubicacionId,
                                                usuarioId = usuarioId
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.weight(2f),
                                enabled = !estado.cargando
                            ) {
                                if (estado.cargando && paso == 3) {
                                    androidx.compose.material3.CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(if (paso == 3) "Crear garantía" else "Siguiente")
                                }
                            }
                        }
                    }
                    if (errorActual != null) {
                        Text(errorActual, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    ) { padding ->
        if (creado) {
            ExitoGarantia(
                expedienteId = estado.expedienteCreadoId,
                alContinuar = {
                    viewModel.limpiarResultado()
                    alExpedienteCreado()
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IndicadorPasos(paso)
                when (paso) {
                    0 -> FormularioCliente(
                        clientes = estado.clientes,
                        nombre = nombre,
                        alCambiarNombre = {
                            if (it != nombre && clienteExistenteId != null) {
                                telefono = ""
                                correo = ""
                            }
                            clienteExistenteId = null
                            nombre = it
                        },
                        alSeleccionarCliente = { cliente ->
                            clienteExistenteId = cliente.id
                            nombre = cliente.nombre
                            telefono = cliente.telefono
                            correo = cliente.correo
                        },
                        telefono = telefono,
                        alCambiarTelefono = {
                            clienteExistenteId = null
                            telefono = it
                        },
                        correo = correo,
                        alCambiarCorreo = {
                            clienteExistenteId = null
                            correo = it
                        }
                    )
                    1 -> FormularioProducto(
                        productos = estado.productos,
                        marca = marca,
                        alCambiarMarca = {
                            productoExistenteId = null
                            marca = it
                        },
                        modelo = modelo,
                        alCambiarModelo = {
                            productoExistenteId = null
                            modelo = it
                        },
                        numeroSerie = numeroSerie,
                        alCambiarSerie = {
                            productoExistenteId = null
                            numeroSerie = it
                        },
                        alSeleccionarProducto = { producto ->
                            productoExistenteId = producto.id
                            marca = producto.marca
                            modelo = producto.modelo
                            numeroSerie = producto.numeroSerie
                            fechaCompra = producto.fechaCompra
                                .takeIf { it > 0L }
                                ?.let(::fechaDesdeMillis)
                                .orEmpty()
                        },
                        fechaCompra = fechaCompra,
                        alEditarFecha = { fechaPicker = "compra" }
                    )
                    2 -> FormularioDetalles(
                        descripcion = descripcion,
                        alCambiarDescripcion = { descripcion = it },
                        prioridad = prioridad,
                        alCambiarPrioridad = { prioridad = it },
                        fechaApertura = fechaApertura,
                        alEditarFecha = { fechaPicker = "apertura" },
                        ubicacion = ubicacionActual,
                        ubicaciones = estado.ubicaciones,
                        menuAbierto = ubicacionMenuAbierto,
                        alAbrirMenu = { ubicacionMenuAbierto = true },
                        alCerrarMenu = { ubicacionMenuAbierto = false },
                        alSeleccionarUbicacion = {
                            ubicacionId = it.id
                            ubicacionMenuAbierto = false
                        }
                    )
                    else -> ConfirmacionGarantia(
                        nombre = nombre,
                        telefono = telefono,
                        correo = correo,
                        marca = marca,
                        modelo = modelo,
                        numeroSerie = numeroSerie,
                        fechaCompra = fechaCompra,
                        descripcion = descripcion,
                        prioridad = prioridad,
                        fechaApertura = fechaApertura,
                        ubicacion = ubicacionActual?.nombre.orEmpty()
                    )
                }
            }
        }
    }

    fechaPicker?.let { objetivo ->
        val valorActual = if (objetivo == "compra") fechaCompra else fechaApertura
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = valorActual.toFechaMillisOpcional()
                ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { fechaPicker = null },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { millis ->
                        val elegido = fechaDesdeMillis(millis)
                        if (objetivo == "compra") {
                            productoExistenteId = null
                            fechaCompra = elegido
                        } else {
                            fechaApertura = elegido
                        }
                    }
                    fechaPicker = null
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { fechaPicker = null }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }
}

@Composable
private fun IndicadorPasos(paso: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            pasosGarantia.forEachIndexed { index, _ ->
                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = CircleShape,
                    color = when {
                        index < paso -> MaterialTheme.colorScheme.primary
                        index == paso -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surface
                    },
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (index <= paso) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            if (index < paso) "✓" else "${index + 1}",
                            color = if (index < paso) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                if (index < pasosGarantia.lastIndex) {
                    Box(
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .height(2.dp)
                            .background(
                                if (index < paso) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                }
            }
        }
        Row {
            pasosGarantia.forEach { titulo ->
                Text(
                    titulo,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FormularioCliente(
    clientes: List<Cliente>,
    nombre: String,
    alCambiarNombre: (String) -> Unit,
    alSeleccionarCliente: (Cliente) -> Unit,
    telefono: String,
    alCambiarTelefono: (String) -> Unit,
    correo: String,
    alCambiarCorreo: (String) -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }
    val clientesCoincidentes = clientes.filter {
        nombre.isBlank() || it.nombre.contains(nombre.trim(), ignoreCase = true)
    }

    TarjetaServi(contenidoInterior = PaddingValues(16.dp)) {
        TituloFormulario(Icons.Outlined.Person, "Cliente")
        Box {
            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    alCambiarNombre(it)
                    menuAbierto = true
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nombre del cliente *") },
                trailingIcon = {
                    IconButton(onClick = { menuAbierto = !menuAbierto }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Ver clientes")
                    }
                },
                singleLine = true
            )
            DropdownMenu(
                expanded = menuAbierto && clientesCoincidentes.isNotEmpty(),
                onDismissRequest = { menuAbierto = false }
            ) {
                clientesCoincidentes.forEach { cliente ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(cliente.nombre)
                                val contacto = listOf(cliente.telefono, cliente.correo)
                                    .filter(String::isNotBlank)
                                    .joinToString(" · ")
                                if (contacto.isNotBlank()) {
                                    Text(
                                        contacto,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        onClick = {
                            alSeleccionarCliente(cliente)
                            menuAbierto = false
                        }
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = telefono,
                onValueChange = alCambiarTelefono,
                modifier = Modifier.weight(1f),
                label = { Text("Teléfono") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true
            )
            OutlinedTextField(
                value = correo,
                onValueChange = alCambiarCorreo,
                modifier = Modifier.weight(1f),
                label = { Text("Email") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true
            )
        }
    }
}

@Composable
private fun FormularioProducto(
    productos: List<Producto>,
    marca: String,
    alCambiarMarca: (String) -> Unit,
    alSeleccionarProducto: (Producto) -> Unit,
    modelo: String,
    alCambiarModelo: (String) -> Unit,
    numeroSerie: String,
    alCambiarSerie: (String) -> Unit,
    fechaCompra: String,
    alEditarFecha: () -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }
    val productosCoincidentes = productos.filter { producto ->
        marca.isBlank() || listOf(
            producto.marca,
            producto.modelo,
            producto.numeroSerie
        ).any { it.contains(marca.trim(), ignoreCase = true) }
    }

    TarjetaServi(contenidoInterior = PaddingValues(16.dp)) {
        TituloFormulario(Icons.Outlined.Inventory2, "Producto")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = marca,
                    onValueChange = {
                        alCambiarMarca(it)
                        menuAbierto = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Marca *") },
                    trailingIcon = {
                        IconButton(onClick = { menuAbierto = !menuAbierto }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Ver productos")
                        }
                    },
                    singleLine = true
                )
                DropdownMenu(
                    expanded = menuAbierto && productosCoincidentes.isNotEmpty(),
                    onDismissRequest = { menuAbierto = false }
                ) {
                    productosCoincidentes.forEach { producto ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text("${producto.marca} ${producto.modelo}")
                                    val serie = producto.numeroSerie.takeIf(String::isNotBlank)
                                    if (serie != null) {
                                        Text(
                                            "S/N $serie",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            },
                            onClick = {
                                alSeleccionarProducto(producto)
                                menuAbierto = false
                            }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = modelo,
                onValueChange = alCambiarModelo,
                modifier = Modifier.weight(1f),
                label = { Text("Modelo *") },
                singleLine = true
            )
        }
        OutlinedTextField(
            value = numeroSerie,
            onValueChange = alCambiarSerie,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Número de serie") },
            singleLine = true
        )
        CampoFecha("Fecha de compra", fechaCompra, alEditarFecha)
    }
}

@Composable
private fun FormularioDetalles(
    descripcion: String,
    alCambiarDescripcion: (String) -> Unit,
    prioridad: String,
    alCambiarPrioridad: (String) -> Unit,
    fechaApertura: String,
    alEditarFecha: () -> Unit,
    ubicacion: Ubicacion?,
    ubicaciones: List<Ubicacion>,
    menuAbierto: Boolean,
    alAbrirMenu: () -> Unit,
    alCerrarMenu: () -> Unit,
    alSeleccionarUbicacion: (Ubicacion) -> Unit
) {
    TarjetaServi(contenidoInterior = PaddingValues(16.dp)) {
        TituloFormulario(Icons.Outlined.Description, "Detalles de la garantía")
        OutlinedTextField(
            value = descripcion,
            onValueChange = alCambiarDescripcion,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Descripción del problema *") },
            minLines = 3
        )
        Text("Prioridad", style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            prioridadesGarantia.forEach { opcion ->
                if (prioridad == opcion) {
                    Button(
                        onClick = { alCambiarPrioridad(opcion) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) { Text(opcion) }
                } else {
                    OutlinedButton(
                        onClick = { alCambiarPrioridad(opcion) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) { Text(opcion) }
                }
            }
        }
        CampoFecha("Fecha de apertura", fechaApertura, alEditarFecha)
        Box {
            OutlinedTextField(
                value = ubicacion?.nombre.orEmpty(),
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Ubicación inicial *") },
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = alAbrirMenu) {
                        Icon(Icons.Default.LocationOn, contentDescription = "Seleccionar ubicación")
                    }
                }
            )
            DropdownMenu(expanded = menuAbierto, onDismissRequest = alCerrarMenu) {
                ubicaciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion.nombre) },
                        onClick = { alSeleccionarUbicacion(opcion) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CampoFecha(
    etiqueta: String,
    valor: String,
    alEditar: () -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = {},
        modifier = Modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        placeholder = { Text("dd / mm / aaaa") },
        readOnly = true,
        singleLine = true,
        trailingIcon = {
            IconButton(onClick = alEditar) {
                Icon(Icons.Default.CalendarMonth, contentDescription = "Elegir fecha")
            }
        }
    )
}

@Composable
private fun TituloFormulario(icono: androidx.compose.ui.graphics.vector.ImageVector, titulo: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(34.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ConfirmacionGarantia(
    nombre: String,
    telefono: String,
    correo: String,
    marca: String,
    modelo: String,
    numeroSerie: String,
    fechaCompra: String,
    descripcion: String,
    prioridad: String,
    fechaApertura: String,
    ubicacion: String
) {
    TarjetaServi(contenidoInterior = PaddingValues(16.dp)) {
        TituloFormulario(Icons.Default.CheckCircle, "Confirmación")
        GrupoConfirmacion("CLIENTE", listOf(
            "Nombre" to nombre,
            "Teléfono" to telefono,
            "Email" to correo
        ))
        GrupoConfirmacion("PRODUCTO", listOf(
            "Marca" to marca,
            "Modelo" to modelo,
            "Serie" to numeroSerie,
            "Compra" to fechaCompra
        ))
        GrupoConfirmacion("GARANTÍA", listOf(
            "Problema" to descripcion,
            "Prioridad" to prioridad,
            "Apertura" to fechaApertura,
            "Ubicación" to ubicacion
        ))
    }
}

@Composable
private fun GrupoConfirmacion(titulo: String, filas: List<Pair<String, String>>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(titulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        filas.forEach { (etiqueta, valor) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    etiqueta,
                    modifier = Modifier.weight(0.38f),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    valor.ifBlank { "—" },
                    modifier = Modifier.weight(0.62f),
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun ExitoGarantia(
    expedienteId: String?,
    alContinuar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(72.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(42.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Garantía creada", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("El expediente se ha registrado correctamente.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        expedienteId?.let {
            Spacer(Modifier.height(8.dp))
            Text("Expediente · $it", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = alContinuar, modifier = Modifier.fillMaxWidth()) {
            Text("Volver al panel")
        }
    }
}

private fun validarPaso(
    paso: Int,
    nombre: String,
    marca: String,
    modelo: String,
    descripcion: String,
    fechaApertura: String,
    ubicacionId: String
): String? = when (paso) {
    0 -> if (nombre.isBlank()) "Introduce el nombre del cliente." else null
    1 -> when {
        marca.isBlank() -> "Introduce la marca del producto."
        modelo.isBlank() -> "Introduce el modelo del producto."
        else -> null
    }
    2 -> when {
        descripcion.isBlank() -> "Describe el problema para continuar."
        fechaApertura.toFechaMillisOpcional() == null -> "La fecha de apertura no es válida."
        ubicacionId.isBlank() -> "Selecciona la ubicación inicial."
        else -> null
    }
    else -> null
}

private fun fechaHoy(): String = formatoFecha().format(Date())

private fun formatoFecha(): SimpleDateFormat =
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply { isLenient = false }

private fun String.toFechaMillisOpcional(): Long? {
    if (isBlank()) return null
    val position = ParsePosition(0)
    val date = formatoFecha().parse(this, position) ?: return null
    return date.time.takeIf { position.index == length }
}

private fun fechaDesdeMillis(millis: Long): String = formatoFecha().format(Date(millis))
