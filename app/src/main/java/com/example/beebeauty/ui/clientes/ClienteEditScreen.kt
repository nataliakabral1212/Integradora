package com.example.beebeauty.ui.clientes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.beebeauty.util.Resource

private val ColorDorado = Color(0xFFB8956A)
private val ColorAzul = Color(0xFF323264)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteEditScreen(
    viewModel: ClienteViewModel,
    onNavigateBack: () -> Unit
) {
    val clienteAEditar = viewModel.clienteSeleccionado

    if (clienteAEditar == null) {
        LaunchedEffect(Unit) { onNavigateBack() }
        return
    }

    var nombre by remember { mutableStateOf(clienteAEditar.nombre) }
    var correo by remember { mutableStateOf(clienteAEditar.correo) }
    var telefono by remember { mutableStateOf(clienteAEditar.telefono ?: "") }

    val updateState by viewModel.updateState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(updateState) {
        when (updateState) {
            is Resource.Success -> {
                snackbarHostState.showSnackbar("¡Datos actualizados correctamente!")
                viewModel.resetUpdateState()
                onNavigateBack()
            }
            is Resource.Error -> {
                snackbarHostState.showSnackbar(updateState?.message ?: "Error al actualizar")
                viewModel.resetUpdateState()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Editar Cliente") },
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
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                tint = ColorDorado,
                modifier = Modifier.size(64.dp).padding(bottom = 16.dp)
            )

            Text(
                "Modificar Información",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = ColorAzul,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre Completo") },
                leadingIcon = { Icon(Icons.Default.Person, null, tint = ColorDorado) }, // ✅ CAMBIADO
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorDorado,
                    unfocusedBorderColor = Color.Gray
                )
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo Electrónico") },
                leadingIcon = { Icon(Icons.Default.Email, null, tint = ColorDorado) }, // ✅ CAMBIADO
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorDorado,
                    unfocusedBorderColor = Color.Gray
                )
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Teléfono") },
                leadingIcon = { Icon(Icons.Default.Phone, null, tint = ColorDorado) }, // ✅ CAMBIADO
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorDorado,
                    unfocusedBorderColor = Color.Gray
                )
            )

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    viewModel.actualizarCliente(clienteAEditar.idCliente, nombre, correo, telefono)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ColorDorado
                ),
                enabled = updateState !is Resource.Loading
            ) {
                if (updateState is Resource.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("ACTUALIZAR DATOS", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}