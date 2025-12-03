package com.example.beebeauty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.beebeauty.network.ApiServiceModule
import com.example.beebeauty.ui.login.LoginViewModel
import com.example.beebeauty.ui.login.LoginState
import com.example.beebeauty.ui.clientes.ClienteDashboardScreen
import com.example.beebeauty.ui.clientes.ClienteListScreen
import com.example.beebeauty.ui.clientes.ClienteFormScreen
import com.example.beebeauty.ui.clientes.ClienteEditScreen
import com.example.beebeauty.ui.clientes.ClienteViewModelFactory
import com.example.beebeauty.ui.clientes.ClienteViewModel
import kotlinx.coroutines.launch

val ColorDorado = Color(0xFFB8956A)
val ColorAzul = Color(0xFF323264)
val ColorFondo = Color(0xFFF5F5F5)
val ColorGris = Color(0xFFEEEEEE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppPrincipal()
        }
    }
}

@Composable
fun AppPrincipal() {
    MaterialTheme {
        val navController = rememberNavController()
        val repository = ApiServiceModule.clienteRepository
        val factory = ClienteViewModelFactory(repository)
        val clienteViewModel: ClienteViewModel = viewModel(factory = factory)

        NavHost(
            navController = navController,
            startDestination = "login"
        ) {
            composable("login") { PantallaLogin(navController) }
            composable("gestion_citas") { PantallaGestionCitas(navController) }
            composable("nueva_cita") { PantallaNuevaCita(navController) }
            composable("gestion_clientes") {
                PantallaGestionClientes(navController, clienteViewModel)
            }
            composable("lista_clientes") {
                ClienteListScreen(
                    viewModel = clienteViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onAddClick = { navController.navigate("nuevo_cliente") },
                    onEditClick = { cliente ->
                        clienteViewModel.clienteSeleccionado = cliente
                        navController.navigate("editar_cliente")
                    }
                )
            }
            composable("nuevo_cliente") {
                ClienteFormScreen(
                    viewModel = clienteViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("editar_cliente") {
                ClienteEditScreen(
                    viewModel = clienteViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun LogoCircular() {
    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .background(ColorDorado)
            .padding(0.5.dp)
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Spa,
            contentDescription = "Logo",
            tint = ColorDorado,
            modifier = Modifier.size(60.dp)
        )
        Image(painter = painterResource(R.drawable.login), contentDescription = "Logo", modifier = Modifier.fillMaxSize().clip(CircleShape))
    }
}

@Composable
fun ContenidoLogoEslogan() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        LogoCircular()
        Spacer(modifier = Modifier.height(16.dp))
        Text("BEE", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ColorDorado)
        Text("Beauty Salon", fontSize = 14.sp, color = ColorDorado)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Nails, Lashes, Brows, Pedi & More", fontSize = 12.sp, color = Color.Gray, fontStyle = FontStyle.Italic)
    }
}

@Composable
fun ContenidoCamposLogin(usuario: String, onUsuarioChange: (String) -> Unit, contrasena: String, onContrasenaChange: (String) -> Unit, navController: NavHostController, esHorizontal: Boolean = false) {
    val viewModel: LoginViewModel = viewModel()
    val loginState by viewModel.loginState.collectAsState()

    LaunchedEffect(loginState) {
        if (loginState is LoginState.Success) {
            navController.navigate("gestion_citas") { popUpTo("login") { inclusive = true } }
        }
    }

    val espaciado = if (esHorizontal) 16.dp else 12.dp
    val tituloSize = if (esHorizontal) 24.sp else 26.sp

    Text("Bienvenida", fontSize = tituloSize, fontWeight = FontWeight.Bold, color = ColorDorado)
    Text("Inicia sesión en tu cuenta", fontSize = 14.sp, color = Color.Gray)
    Spacer(modifier = Modifier.height(espaciado))

    CampoTexto("Nombre de usuario", usuario, onUsuarioChange, isError = loginState is LoginState.Error)
    Spacer(modifier = Modifier.height(espaciado))
    CampoTexto("Contraseña", contrasena, onContrasenaChange, esPassword = true, isError = loginState is LoginState.Error)
    Spacer(modifier = Modifier.height(espaciado))

    if (loginState is LoginState.Error) {
        Text((loginState as LoginState.Error).message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 8.dp))
    }

    Button(
        onClick = { viewModel.login(usuario, contrasena) },
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ColorDorado),
        enabled = !(loginState is LoginState.Loading) && usuario.isNotEmpty() && contrasena.isNotEmpty()
    ) {
        if (loginState is LoginState.Loading) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
        } else {
            Text("INICIAR SESIÓN", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PantallaLogin(navController: NavHostController) {
    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    val isLandscape = LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    Box(Modifier.fillMaxSize().background(Color(0xFFebdbcb)).padding(if (isLandscape) 0.dp else 16.dp), contentAlignment = Alignment.Center) {
        Card(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                ContenidoLogoEslogan()
                Spacer(Modifier.height(24.dp))
                ContenidoCamposLogin(usuario, { usuario = it }, contrasena, { contrasena = it }, navController)
            }
        }
    }
}

@Composable
fun CampoTexto(label: String, value: String, onValueChange: (String) -> Unit, esPassword: Boolean = false, isError: Boolean = false) {
    Column {
        Text(label, fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (isError) MaterialTheme.colorScheme.error else ColorDorado,
                focusedBorderColor = if (isError) MaterialTheme.colorScheme.error else ColorDorado,
                unfocusedContainerColor = Color(0xFFEEF2F6),
                focusedContainerColor = Color(0xFFEEF2F6)
            ),
            visualTransformation = if (esPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            singleLine = true, isError = isError
        )
    }
}

@Composable
fun TarjetaNumero(titulo: String, numero: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(titulo, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Text(numero, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CampoBusqueda(placeholder: String) {
    OutlinedTextField(
        value = "", onValueChange = {}, placeholder = { Text(placeholder) },
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White)
    )
}

@Composable
fun BotonFiltro(texto: String, color: Color) {
    Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = color), shape = RoundedCornerShape(8.dp)) {
        Text(texto, fontSize = 12.sp)
    }
}

@Composable
fun BarraSuperior(onMenuClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().background(ColorAzul).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMenuClick) { Icon(Icons.Default.Menu, "Menú", tint = Color.White) }
            Column(horizontalAlignment = Alignment.End) {
                Text("Erika Manuela", fontWeight = FontWeight.Bold, color = Color.White)
                Text("Recepcionista", fontSize = 12.sp, color = Color.White.copy(0.8f))
            }
        }
    }
}

@Composable
fun MenuLateral(onCerrarSesion: () -> Unit, onCerrarDrawer: () -> Unit, navController: NavHostController?) {
    Column(Modifier.fillMaxHeight().width(280.dp).background(ColorAzul).padding(16.dp)) {
        Text("Bee Beauty Room", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(vertical = 24.dp))
        Divider(color = Color.White.copy(0.3f))

        ItemMenu(Icons.Default.DateRange, "Citas") { onCerrarDrawer(); navController?.navigate("gestion_citas") }
        ItemMenu(Icons.Default.Add, "Nueva Cita") { onCerrarDrawer(); navController?.navigate("nueva_cita") }
        ItemMenu(Icons.Default.Person, "Clientes") { onCerrarDrawer(); navController?.navigate("gestion_clientes") }

        Spacer(Modifier.weight(1f))
        ItemMenu(Icons.Default.ExitToApp, "Cerrar Sesión") { onCerrarSesion(); navController?.navigate("login") }
    }
}

@Composable
fun ItemMenu(icono: ImageVector, texto: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, texto, tint = Color.White)
        Spacer(Modifier.width(12.dp))
        Text(texto, color = Color.White)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaConDrawer(navController: NavHostController, titulo: String, icono: ImageVector, contenido: @Composable ColumnScope.() -> Unit) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = ColorAzul) {
                MenuLateral(
                    onCerrarSesion = { scope.launch { drawerState.close() }; navController.navigate("login") { popUpTo("login") { inclusive = true } } },
                    onCerrarDrawer = { scope.launch { drawerState.close() } },
                    navController = navController
                )
            }
        }
    ) {
        Column(Modifier.fillMaxSize().background(ColorFondo)) {
            BarraSuperior { scope.launch { drawerState.open() } }
            Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icono, null, tint = ColorDorado, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(titulo, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
                }
                Spacer(Modifier.height(16.dp))
                contenido()
            }
        }
    }
}

@Composable
fun PantallaGestionCitas(navController: NavHostController) {
    PantallaConDrawer(navController, "Gestión de Citas", Icons.Default.DateRange) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TarjetaNumero("HOY", "0", Modifier.weight(1f))
            TarjetaNumero("PENDIENTES", "0", Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        CampoBusqueda("Buscar cita...")
    }
}

@Composable
fun PantallaGestionClientes(navController: NavHostController, clienteViewModel: ClienteViewModel) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = ColorAzul) {
                MenuLateral(
                    onCerrarSesion = {
                        scope.launch { drawerState.close() }
                        navController.navigate("login") { popUpTo("login") { inclusive = true } }
                    },
                    onCerrarDrawer = { scope.launch { drawerState.close() } },
                    navController = navController
                )
            }
        }
    ) {
        Column(Modifier.fillMaxSize().background(ColorFondo)) {
            BarraSuperior { scope.launch { drawerState.open() } }
            ClienteDashboardScreen(
                viewModel = clienteViewModel,
                onNavigateToClientList = { navController.navigate("lista_clientes") }
            )
        }
    }
}

@Composable
fun PantallaNuevaCita(navController: NavHostController) {
    PantallaConDrawer(navController, "Nueva Cita", Icons.Default.Add) {
        val isLandscape = LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        if (isLandscape) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(Modifier.weight(2f)) { FormularioCita() }
                Column(Modifier.weight(1f)) { ResumenCita() }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                FormularioCita()
                ResumenCita()
            }
        }
    }
}

@Composable
fun FormularioCita() {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(Modifier.padding(24.dp)) {
            SeccionFormulario("Cliente"); SelectorDropdown("Seleccionar cliente...")
            Spacer(Modifier.height(24.dp))
            SeccionFormulario("Fecha y Hora"); Text("Lunes a Sábado (9:00 AM - 6:00 PM)", color = Color.Gray, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CampoConIcono("dd/mm/aaaa", "Fecha deseada *", Icons.Filled.CalendarToday, Modifier.weight(1f))
                CampoConIcono("hh:mm", "Hora preferida *", Icons.Filled.AccessTime, Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))
            SeccionFormulario("Empleado"); SelectorDropdown("Seleccionar empleado...")
            Spacer(Modifier.height(24.dp))
            SeccionFormulario("Servicios")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TarjetaServicio("Depilación de Cejas", "15 min", "$10.00")
                TarjetaServicio("Depilación de Piernas Completas", "45 min", "$20.00")
                TarjetaServicio("Manicure Clásico", "30 min", "$20.00")
                TarjetaServicio("Manicure Gel", "45 min", "$35.00")
            }
            Spacer(Modifier.height(24.dp))
            Button(onClick = { }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = ColorAzul)) {
                Text("AGENDAR CITA", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SeccionFormulario(titulo: String) {
    Text(titulo, fontWeight = FontWeight.SemiBold, color = ColorDorado, fontSize = 16.sp, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
fun SelectorDropdown(texto: String) {
    OutlinedTextField(
        value = texto, onValueChange = {}, readOnly = true, modifier = Modifier.fillMaxWidth(),
        trailingIcon = { Icon(Icons.Filled.ArrowDropDown, "Dropdown") }, shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color(0xFFCCCCCC), focusedBorderColor = ColorAzul, unfocusedContainerColor = Color.White)
    )
}

@Composable
fun CampoConIcono(value: String, label: String, icon: ImageVector, modifier: Modifier) {
    OutlinedTextField(
        value = value, onValueChange = {}, label = { Text(label) }, modifier = modifier,
        trailingIcon = { Icon(icon, null) }, shape = RoundedCornerShape(8.dp)
    )
}

@Composable
fun TarjetaServicio(nombre: String, duracion: String, precio: String) {
    Card(
        modifier = Modifier.fillMaxWidth().height(70.dp), shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Color(0xFFCCCCCC)), elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(nombre, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(duracion, fontSize = 12.sp, color = Color.Gray)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(precio, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = ColorAzul)
                Icon(Icons.Filled.AddCircleOutline, "Seleccionar", tint = ColorDorado, modifier = Modifier.size(24.dp).clickable { })
            }
        }
    }
}

@Composable
fun ResumenCita() {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(Modifier.padding(24.dp)) {
            Text("Resumen", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ColorAzul)
            Spacer(Modifier.height(16.dp)); Divider(color = ColorGris); Spacer(Modifier.height(16.dp))
            FilaResumen("Cliente:", "N/A"); FilaResumen("Fecha:", "N/A"); FilaResumen("Horario:", "N/A"); FilaResumen("Empleado:", "N/A")
            Spacer(Modifier.height(16.dp)); Divider(color = ColorGris); Spacer(Modifier.height(16.dp))
            Text("Servicios", fontWeight = FontWeight.SemiBold, color = Color.Gray)
            Spacer(Modifier.height(8.dp)); Text("Ningún servicio seleccionado", fontSize = 14.sp, color = Color.Gray)
            Spacer(Modifier.height(24.dp)); Divider(color = ColorGris); Spacer(Modifier.height(16.dp))
            FilaResumen("Duración:", "0 min"); FilaResumen("Total:", "$0.00", esTotal = true)
        }
    }
}

@Composable
fun FilaResumen(etiqueta: String, valor: String, esTotal: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(etiqueta, fontWeight = if (esTotal) FontWeight.Bold else FontWeight.Normal, fontSize = if (esTotal) 16.sp else 14.sp, color = if (esTotal) ColorAzul else Color.Gray)
        Text(valor, fontWeight = if (esTotal) FontWeight.ExtraBold else FontWeight.SemiBold, fontSize = if (esTotal) 16.sp else 14.sp, color = if (esTotal) ColorDorado else Color.Black)
    }
    if (!esTotal) Spacer(Modifier.height(8.dp))
}