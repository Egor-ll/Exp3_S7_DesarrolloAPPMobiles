package cl.duoc.veterinaria.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import cl.duoc.veterinaria.domain.Cliente
import cl.duoc.veterinaria.domain.Consulta
import cl.duoc.veterinaria.domain.InformeConsulta
import cl.duoc.veterinaria.domain.Mascota
import cl.duoc.veterinaria.domain.Pedido
import cl.duoc.veterinaria.domain.Producto
import cl.duoc.veterinaria.utils.toPesoChileno

private val VetPrimary = Color(0xFF176B61)
private val VetPrimaryDark = Color(0xFF104F49)
private val VetMint = Color(0xFFE3F3EF)
private val VetBackground = Color(0xFFF5F8F7)
private val VetText = Color(0xFF172B28)
private val VetMuted = Color(0xFF687975)

// Destinos de la app; el informe se abre desde el menú superior.
private enum class VetTab(val etiqueta: String, val icono: String, val titulo: String, val subtitulo: String) {
    INICIO("Inicio", "⌂", "Resumen", "La actividad de tu clínica"),
    DUENIOS("Dueños", "👤", "Dueños y clientes", "Personas responsables de las mascotas"),
    MASCOTAS("Mascotas", "🐾", "Mascotas", "Pacientes de la clínica"),
    PEDIDOS("Pedidos", "📦", "Pedidos", "Productos y servicios solicitados"),
    CONSULTAS("Consultas", "🩺", "Consultas", "Atenciones registradas"),
    INFORME("Informe", "📄", "Informe de consultas", "Mascota, dueño y consulta")
}

private enum class RegistroTipo(val titulo: String, val icono: String, val detalle: String) {
    CLIENTE("Dueño", "👤", "Responsable de una o más mascotas"),
    MASCOTA("Mascota", "🐾", "Se vinculará al último dueño registrado"),
    PEDIDO("Pedido", "📦", "Registra un producto o servicio"),
    CONSULTA("Consulta", "🩺", "Se asociará a la última mascota registrada")
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ResumenScreen(mainViewModel: MainViewModel, registroViewModel: RegistroViewModel, consultaViewModel: ConsultaViewModel) {
    val state by mainViewModel.resumen.observeAsState(ResumenState())
    val registroState by registroViewModel.registro.observeAsState(RegistroState())
    val consultaState by consultaViewModel.consulta.observeAsState(ConsultaState())
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var vista by rememberSaveable { mutableStateOf(VetTab.INICIO) }
    var registroAbierto by remember { mutableStateOf<RegistroTipo?>(null) }
    var menuAbierto by remember { mutableStateOf(false) }
    var contenidoVisible by remember { mutableStateOf(false) }

    // Al cambiar de sección, AnimatedVisibility ejecuta la salida y luego la entrada.
    LaunchedEffect(vista) {
        contenidoVisible = false
        delay(160)
        contenidoVisible = true
    }
    LaunchedEffect(registroState.mensajeExito) {
        registroState.mensajeExito?.let { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
            registroViewModel.limpiarMensajeExito()
        }
    }
    LaunchedEffect(registroState.registroGuardado) {
        if (registroState.registroGuardado) {
            mainViewModel.actualizar()
            registroViewModel.consumirRegistroGuardado()
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = VetPrimary,
            onPrimary = Color.White,
            primaryContainer = VetMint,
            secondary = Color(0xFFB56A38),
            background = VetBackground,
            surface = Color.White,
            onSurface = VetText,
            onSurfaceVariant = VetMuted,
            error = Color(0xFFB3261E)
        )
    ) {
        Scaffold(
            containerColor = VetBackground,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("VetCare", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                            Text("GESTIÓN VETERINARIA", style = MaterialTheme.typography.labelSmall, color = VetMuted, letterSpacing = 1.2.sp)
                        }
                    },
                    navigationIcon = { Text("🐾", modifier = Modifier.padding(start = 18.dp), fontSize = 25.sp) },
                    actions = {
                        Box {
                            IconButton(onClick = { menuAbierto = true }) {
                                Text("⋮", color = VetPrimary, fontSize = 26.sp)
                            }
                            DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                                // Las opciones del menú reutilizan las mismas vistas que la navegación inferior.
                                listOf(
                                    Triple(VetTab.INICIO, "Inicio", "⌂"),
                                    Triple(VetTab.DUENIOS, "Dueños y clientes", "👤"),
                                    Triple(VetTab.MASCOTAS, "Mascotas", "🐾"),
                                    Triple(VetTab.PEDIDOS, "Productos y pedidos", "📦"),
                                    Triple(VetTab.CONSULTAS, "Consultas", "🩺"),
                                    Triple(VetTab.INFORME, "Generar informe", "📄")
                                ).forEach { (destino, etiqueta, icono) ->
                                    DropdownMenuItem(
                                        text = { Text(etiqueta) },
                                        leadingIcon = { Text(icono) },
                                        onClick = {
                                            vista = destino
                                            menuAbierto = false
                                        }
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = VetBackground)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White, tonalElevation = 4.dp) {
                    // El informe queda en el menú para mantener compacta la barra inferior.
                    VetTab.values().filter { it != VetTab.INFORME }.forEach { tab ->
                        NavigationBarItem(
                            selected = vista == tab,
                            onClick = { vista = tab },
                            icon = { Text(tab.icono, fontSize = 18.sp) },
                            label = { Text(tab.etiqueta, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                            alwaysShowLabel = true,
                            colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                selectedIconColor = VetPrimary,
                                selectedTextColor = VetPrimary,
                                indicatorColor = VetMint,
                                unselectedIconColor = VetMuted,
                                unselectedTextColor = VetMuted
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            // Aplica Fade In/Out al contenido cuando cambia la sección seleccionada.
            AnimatedVisibility(
                visible = contenidoVisible,
                enter = fadeIn(animationSpec = tween(360)),
                exit = fadeOut(animationSpec = tween(160)),
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 18.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // El ViewModel controla este aviso mientras consulta o actualiza los datos.
                    if (state.cargando) item { LoadingCard(state.mensajeProgreso) }
                    if (registroState.cargando) item { LoadingCard(registroState.mensajeProgreso) }
                    if (state.mensajeError != null || registroState.mensajeError != null || consultaState.mensajeError != null) {
                        val mensajeError = registroState.mensajeError ?: consultaState.mensajeError ?: state.mensajeError.orEmpty()
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)), shape = RoundedCornerShape(16.dp)) {
                                Text(mensajeError, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    if (vista == VetTab.INICIO) {
                    item { HeroCard() }
                    item { SectionHeading(vista.titulo, vista.subtitulo) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard("Clientes", state.clientes.size.toString(), "👥", Modifier.weight(1f), onClick = { vista = VetTab.DUENIOS })
                            StatCard("Pedidos", state.pedidos.size.toString(), "📦", Modifier.weight(1f), onClick = { vista = VetTab.PEDIDOS })
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard("Mascotas", state.mascotas.size.toString(), "🐾", Modifier.weight(1f), onClick = { vista = VetTab.MASCOTAS })
                            StatCard("Consultas", state.consultas.size.toString(), "🩺", Modifier.weight(1f), onClick = { vista = VetTab.CONSULTAS })
                        }
                    }
                    item { LatestClientCard(state.clientes.lastOrNull()) }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Tu clínica, organizada", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Usa las secciones inferiores para revisar dueños, pacientes, pedidos y consultas por separado.", color = VetMuted, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    } else if (vista == VetTab.INFORME) {
                        item { SectionHeading(vista.titulo, vista.subtitulo, state.consultas.size) }
                        item {
                            Button(
                                onClick = consultaViewModel::generarInforme,
                                enabled = !consultaState.cargando && !state.cargando,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
                            ) {
                                Text(if (consultaState.generado) "Actualizar informe" else "Generar informe", fontWeight = FontWeight.SemiBold)
                            }
                        }
                        // La pausa representa el tiempo de preparación y deja visible la pestaña de carga.
                        if (consultaState.cargando) {
                            item { InformeLoadingCard("Generando informe...") }
                        } else if (consultaState.generado) {
                            if (consultaState.filas.isEmpty()) item { EmptyState("No hay consultas para incluir en el informe.") }
                            items(consultaState.filas, key = { "informe-${it.id}" }) { fila -> InformeCard(fila) }
                        } else {
                            item { EmptyState("Genera el informe para ver cada consulta con su mascota y dueño.") }
                        }
                    } else {
                    val count = when (vista) {
                        VetTab.DUENIOS -> state.clientes.size
                        VetTab.MASCOTAS -> state.mascotas.size
                        VetTab.PEDIDOS -> state.pedidos.size
                        VetTab.CONSULTAS -> state.consultas.size
                        VetTab.INFORME -> state.consultas.size
                        VetTab.INICIO -> 0
                    }
                    item {
                        SectionHeading(vista.titulo, vista.subtitulo, count)
                        Spacer(Modifier.height(4.dp))
                        AddRecordButton(vista) { registroAbierto = tipoRegistro(vista) }
                    }
                    when (vista) {
                        VetTab.DUENIOS -> {
                            if (state.clientes.isEmpty()) item { EmptyState("Aún no hay dueños registrados.") }
                            items(state.clientes, key = { "cliente-${it.id}" }) { cliente ->
                                RecordCard("👤", cliente.nombre, cliente.telefono.ifBlank { "Cliente registrado" })
                            }
                        }
                        VetTab.MASCOTAS -> {
                            if (state.mascotas.isEmpty()) item { EmptyState("Aún no hay mascotas registradas.") }
                            items(state.mascotas, key = { "mascota-${it.id}" }) { mascota ->
                                val duenio = state.clientes.firstOrNull { it.id == mascota.clienteId }?.nombre ?: "Dueño no encontrado"
                                RecordCard("🐾", mascota.nombre, "${mascota.especie} · Responsable: $duenio")
                            }
                        }
                        VetTab.PEDIDOS -> {
                            if (state.pedidos.isEmpty()) item { EmptyState("Aún no hay pedidos registrados.") }
                            items(state.pedidos, key = { "pedido-${it.id}" }) { pedido ->
                                val duenio = state.clientes.firstOrNull { it.id == pedido.clienteId }?.nombre ?: "Dueño no encontrado"
                                RecordCard("📦", pedido.descripcion, "${pedido.cantidad} unidad(es) · $duenio", pedido.total.toPesoChileno())
                            }
                            item { SectionHeading("Productos y servicios", "Catálogo disponible", consultaState.productos.size) }
                            items(consultaState.productos, key = { "producto-${it.id}" }) { producto ->
                                RecordCard("✦", producto.nombre, "Servicio veterinario", producto.precio.toPesoChileno())
                            }
                        }
                        VetTab.CONSULTAS -> {
                            if (state.consultas.isEmpty()) item { EmptyState("Aún no hay consultas registradas.") }
                            items(state.consultas, key = { "consulta-${it.id}" }) { consulta ->
                                val mascota = state.mascotas.firstOrNull { it.id == consulta.mascotaId }?.nombre ?: "Mascota no encontrada"
                                RecordCard("🩺", consulta.motivo, mascota, consulta.costo.toPesoChileno())
                            }
                        }
                        VetTab.INICIO -> Unit
                        VetTab.INFORME -> Unit
                    }
                    }
                }
            }
        }

        registroAbierto?.let { tipo ->
            RegistroDialog(
                tipo = tipo,
                registroViewModel = registroViewModel,
                onDismiss = { registroAbierto = null },
                onGuardar = { principal, secundario ->
                    when (tipo) {
                        RegistroTipo.CLIENTE -> registroViewModel.registrarCliente(principal)
                        RegistroTipo.MASCOTA -> registroViewModel.registrarMascota(principal, secundario)
                        RegistroTipo.PEDIDO -> registroViewModel.registrarPedido(principal)
                        RegistroTipo.CONSULTA -> registroViewModel.registrarConsulta(principal)
                    }
                    registroAbierto = null
                }
            )
        }
    }
}

private fun tipoRegistro(tab: VetTab): RegistroTipo = when (tab) {
    VetTab.INICIO, VetTab.DUENIOS -> RegistroTipo.CLIENTE
    VetTab.MASCOTAS -> RegistroTipo.MASCOTA
    VetTab.PEDIDOS -> RegistroTipo.PEDIDO
    VetTab.CONSULTAS -> RegistroTipo.CONSULTA
    VetTab.INFORME -> RegistroTipo.CONSULTA
}

@Composable
private fun AddRecordButton(tab: VetTab, onClick: () -> Unit) {
    val tipo = tipoRegistro(tab)
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text("+ Agregar ${tipo.titulo.lowercase()}", fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun LoadingCard(mensaje: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = VetMint)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                strokeWidth = 3.dp,
                color = VetPrimary
            )
            Text(mensaje, color = VetPrimaryDark, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun InformeLoadingCard(mensaje: String) {
    Card(
        modifier = Modifier.fillMaxWidth().height(260.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = VetMint)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(color = VetPrimary, strokeWidth = 4.dp)
            Spacer(Modifier.height(18.dp))
            Text(mensaje, style = MaterialTheme.typography.titleMedium, color = VetPrimaryDark, fontWeight = FontWeight.Bold)
            Text("Estamos organizando las consultas registradas.", style = MaterialTheme.typography.bodyMedium, color = VetMuted)
        }
    }
}

@Composable
private fun InformeCard(fila: InformeConsulta) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("INFORME DE ATENCIÓN", style = MaterialTheme.typography.labelMedium, color = VetPrimary, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            ReportField("Mascota", fila.mascota, "🐾")
            ReportField("Dueño", fila.duenio, "👤")
            ReportField("Consulta", fila.consulta, "🩺")
        }
    }
}

@Composable
private fun ReportField(label: String, value: String, icon: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 18.sp)
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, modifier = Modifier.width(76.dp), style = MaterialTheme.typography.labelSmall, color = VetMuted)
            Text(value, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = VetText, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun EmptyState(text: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Text(text, modifier = Modifier.fillMaxWidth().padding(18.dp), color = VetMuted)
    }
}

@Composable
private fun HeroCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = VetPrimaryDark)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("PANEL PRINCIPAL", style = MaterialTheme.typography.labelMedium, color = Color(0xFFB7DED5), letterSpacing = 1.4.sp)
                Text("Cuidamos cada detalle", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Text("Dueños, pacientes y atenciones en un solo lugar.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFE0F0EC))
            }
            Surface(color = Color(0xFF2A766C), shape = CircleShape, modifier = Modifier.size(62.dp)) {
                Box(contentAlignment = Alignment.Center) { Text("🐶", fontSize = 30.sp) }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, icon: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(label, style = MaterialTheme.typography.titleSmall, color = VetMuted)
                Surface(color = VetMint, shape = CircleShape, modifier = Modifier.size(34.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text(icon, fontSize = 17.sp) }
                }
            }
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = VetText)
            Text("Ver sección →", style = MaterialTheme.typography.bodySmall, color = VetPrimary)
        }
    }
}

@Composable
private fun LatestClientCard(cliente: Cliente?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = VetMint)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(color = Color.White.copy(alpha = 0.85f), shape = CircleShape, modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) { Text("✨", fontSize = 21.sp) }
            }
            Column {
                Text("Último cliente registrado", style = MaterialTheme.typography.labelMedium, color = VetPrimaryDark)
                Text(cliente?.nombre ?: "Aún no hay clientes", style = MaterialTheme.typography.titleMedium, color = VetText, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String, count: Int? = null) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = VetText, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = VetMuted)
        }
        if (count != null) {
            Surface(color = VetMint, shape = CircleShape) {
                Text(count.toString(), modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = VetPrimaryDark, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RecordCard(icono: String, titulo: String, detalle: String, trailing: String? = null) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = VetMint, shape = RoundedCornerShape(14.dp), modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) { Text(icono, fontSize = 20.sp) }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(titulo, style = MaterialTheme.typography.titleSmall, color = VetText, fontWeight = FontWeight.SemiBold)
                Text(detalle, style = MaterialTheme.typography.bodySmall, color = VetMuted)
            }
            if (trailing != null) Text(trailing, style = MaterialTheme.typography.labelLarge, color = VetPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun RegistroDialog(tipo: RegistroTipo, registroViewModel: RegistroViewModel, onDismiss: () -> Unit, onGuardar: (String, String) -> Unit) {
    var principal by remember(tipo) { mutableStateOf("") }
    var secundario by remember(tipo) { mutableStateOf(if (tipo == RegistroTipo.MASCOTA) "Perro" else "") }
    val necesitaEspecie = tipo == RegistroTipo.MASCOTA
    val etiquetaPrincipal = when (tipo) {
        RegistroTipo.CLIENTE -> "El nombre del dueño"
        RegistroTipo.MASCOTA -> "El nombre de la mascota"
        RegistroTipo.PEDIDO -> "El producto o servicio"
        RegistroTipo.CONSULTA -> "El motivo de consulta"
    }
    val errorPrincipal = if (tipo == RegistroTipo.CLIENTE || tipo == RegistroTipo.MASCOTA) {
        registroViewModel.validarNombre(principal, etiquetaPrincipal)
    } else {
        registroViewModel.validarDescripcion(principal, etiquetaPrincipal)
    }
    val errorEspecie = if (necesitaEspecie) registroViewModel.validarNombre(secundario, "La especie") else null
    val puedeGuardar = errorPrincipal == null && (!necesitaEspecie || errorEspecie == null)
    val ayudaPrincipal = if (tipo == RegistroTipo.CLIENTE || tipo == RegistroTipo.MASCOTA) {
        "Obligatorio; mínimo 2 letras por palabra, máximo 60 caracteres."
    } else {
        "Obligatorio; entre 3 y 100 caracteres."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Text(tipo.icono, fontSize = 26.sp) },
        title = { Text("Nuevo ${tipo.titulo.lowercase()}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tipo.detalle, color = VetMuted, style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = principal,
                    onValueChange = { principal = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(when (tipo) {
                        RegistroTipo.CLIENTE -> "Nombre del dueño"
                        RegistroTipo.MASCOTA -> "Nombre de la mascota"
                        RegistroTipo.PEDIDO -> "Producto o servicio"
                        RegistroTipo.CONSULTA -> "Motivo de consulta"
                    }) },
                    supportingText = {
                        Text(if (principal.isBlank()) ayudaPrincipal else errorPrincipal ?: ayudaPrincipal)
                    },
                    isError = principal.isNotEmpty() && errorPrincipal != null,
                    singleLine = true
                )
                if (necesitaEspecie) {
                    OutlinedTextField(
                        value = secundario,
                        onValueChange = { secundario = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Especie") },
                        supportingText = {
                            Text(if (secundario.isBlank()) "Obligatorio; mínimo 2 letras, máximo 60 caracteres." else errorEspecie ?: "Especie válida.")
                        },
                        isError = secundario.isNotEmpty() && errorEspecie != null,
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onGuardar(principal.trim(), secundario.trim()) }, enabled = puedeGuardar, colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = VetPrimary)) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = VetPrimary) } },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White
    )
}
