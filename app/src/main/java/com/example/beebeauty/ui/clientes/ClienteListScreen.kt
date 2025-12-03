package com.example.beebeauty.ui.clientes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.beebeauty.data.models.Cliente
import com.example.beebeauty.util.Resource

private val ColorDorado = Color(0xFFB8956A)
private val ColorAzul = Color(0xFF323264)
private val ColorFondo = Color(0xFFF5F5F5)
private val ColorGris = Color(0xFFEEEEEE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteListScreen(
    viewModel: ClienteViewModel,
    onNavigateBack: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (Cliente) -> Unit
) {
    val clientesState by viewModel.clientesListState.collectAsState()
    val deleteState by viewModel.deleteState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(deleteState) {
        deleteState?.let { resource ->
            when(resource) {
                is Resource.Success -> {
                    snackbarHostState.showSnackbar(
                        message = resource.data ?: "Cliente eliminado",
                        duration = SnackbarDuration.Short
                    )
                    viewModel.resetDeleteState()
                }
                is Resource.Error -> {
                    snackbarHostState.showSnackbar(
                        message = resource.message ?: "Error al eliminar",
                        duration = SnackbarDuration.Long,
                        actionLabel = "OK"
                    )
                    viewModel.resetDeleteState()
                }
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Directorio de Clientes") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = ColorAzul,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = ColorDorado,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Cliente")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ColorFondo)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // BUSCADOR
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        viewModel.onSearchQueryChanged(it)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    placeholder = { Text("Buscar por nombre o teléfono...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = ColorDorado,
                        unfocusedIndicatorColor = ColorGris
                    )
                )

                // LISTA CON ESTADOS
                when (clientesState) {
                    is Resource.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ColorDorado)
                        }
                    }
                    is Resource.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Error: ${clientesState.message}",
                                    color = Color.Red,
                                    modifier = Modifier.padding(16.dp)
                                )
                                Button(
                                    onClick = { viewModel.fetchClientes() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ColorAzul
                                    )
                                ) {
                                    Text("Reintentar")
                                }
                            }
                        }
                    }
                    is Resource.Success -> {
                        val clientes = clientesState.data ?: emptyList()

                        if (clientes.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No se encontraron clientes", color = Color.Gray)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 0.dp,
                                    end = 0.dp,
                                    top = 0.dp,
                                    bottom = 80.dp
                                )
                            ) {
                                items(clientes) { cliente ->
                                    ClienteCardItem(
                                        cliente = cliente,
                                        onDeleteClick = { viewModel.deleteCliente(cliente.idCliente) },
                                        onEditClick = { onEditClick(cliente) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClienteCardItem(
    cliente: Cliente,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmar eliminación", color = ColorAzul) },
            text = {
                Column {
                    Text("¿Estás seguro de eliminar a:")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        cliente.nombre,
                        fontWeight = FontWeight.Bold,
                        color = ColorDorado
                    )
                    Spacer(Modifier.height(8.dp))
                    if (cliente.numeroReservaciones > 0) {
                        Text(
                            "⚠️ Este cliente tiene ${cliente.numeroReservaciones} citas registradas.",
                            color = Color(0xFFFF9800),
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteClick()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD32F2F)
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar", color = ColorAzul)
                }
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            // HEADER
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ColorDorado.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, null, tint = ColorDorado)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        cliente.nombre,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorAzul
                    )
                    Text(cliente.correo, fontSize = 14.sp, color = Color.Gray)
                }
                Icon(
                    if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    null,
                    tint = ColorDorado
                )
            }

            // DETALLES EXPANDIDOS
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = ColorGris)
                Spacer(modifier = Modifier.height(12.dp))

                InfoRow(Icons.Default.Phone, cliente.telefono)
                Spacer(modifier = Modifier.height(8.dp))
                InfoRow(Icons.Default.Event, "Última visita: ${cliente.ultimaVisita ?: "N/A"}")
                Spacer(modifier = Modifier.height(8.dp))
                InfoRow(
                    Icons.Default.ListAlt,
                    "Reservaciones totales: ${cliente.numeroReservaciones}"
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onEditClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ColorDorado
                        )
                    ) {
                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Modificar")
                    }

                    Button(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ColorAzul
                        )
                    ) {
                        Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Eliminar")
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = ColorDorado, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, fontSize = 14.sp, color = Color(0xFF555555))
    }
}