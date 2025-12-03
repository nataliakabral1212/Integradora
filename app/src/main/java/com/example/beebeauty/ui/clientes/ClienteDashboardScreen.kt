package com.example.beebeauty.ui.clientes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.beebeauty.data.models.ClienteStatsResponse
import com.example.beebeauty.util.Resource

private val ColorDorado = Color(0xFFB8956A)
private val ColorAzul = Color(0xFF323264)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteDashboardScreen(
    viewModel: ClienteViewModel,
    onNavigateToClientList: () -> Unit
) {
    val statsResource by viewModel.statsState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Dashboard de Clientes") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = ColorAzul,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (statsResource) {
                is Resource.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(24.dp),
                        color = ColorDorado
                    )
                    Text("Cargando estadísticas...")
                }
                is Resource.Error -> {
                    ErrorDisplay(statsResource.message ?: "Error de conexión")
                    Button(
                        onClick = { viewModel.fetchClienteStats() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ColorAzul
                        )
                    ) {
                        Text("Reintentar")
                    }
                }
                is Resource.Success -> {
                    statsResource.data?.let { stats ->
                        StatsCard(stats = stats)

                        Button(
                            onClick = { viewModel.fetchClienteStats() },
                            modifier = Modifier.padding(top = 8.dp),
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = ColorDorado
                            )
                        ) {
                            Text("Actualizar datos")
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            Text(
                text = "Gestión de Clientes",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = ColorAzul,
                modifier = Modifier.align(Alignment.Start).padding(bottom = 8.dp)
            )

            Button(
                onClick = onNavigateToClientList,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ColorDorado
                )
            ) {
                Icon(Icons.Default.Group, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Ver Directorio de Clientes")
            }
        }
    }
}

@Composable
fun StatsCard(stats: ClienteStatsResponse) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        StatItem(
            icon = Icons.Default.Group,
            title = "Clientes Totales",
            value = stats.totalClientes.toString(),
            color = ColorDorado
        )
        Spacer(modifier = Modifier.height(12.dp))

        StatItem(
            icon = Icons.Default.Schedule,
            title = "Con Citas Activas",
            value = stats.clientesConCitas.toString(),
            color = ColorAzul
        )
        Spacer(modifier = Modifier.height(12.dp))

        StatItem(
            icon = Icons.Default.ListAlt,
            title = "Total Histórico Citas",
            value = stats.citasTotales.toString(),
            color = Color(0xFF4CAF50)
        )
    }
}

@Composable
fun StatItem(icon: ImageVector, title: String, value: String, color: Color) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(color.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = color)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = title,
                    fontSize = 16.sp,
                    color = Color.DarkGray
                )
            }
            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
fun ErrorDisplay(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFCDD2)),
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        Text(
            text = "Error: $message",
            color = Color(0xFFB71C1C),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )
    }
}