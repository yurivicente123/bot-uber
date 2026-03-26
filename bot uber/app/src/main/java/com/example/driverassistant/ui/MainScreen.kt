package com.example.driverassistant.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.provider.Settings
import android.net.Uri

@Composable
fun MainScreen(viewModel: MainViewModel = viewModel()) {
    val prefs by viewModel.userPreferences.observeAsState()
    val rides by viewModel.allRides.observeAsState(initial = emptyList())
    val isOverlayGranted by viewModel.isOverlayPermissionGranted.observeAsState(false)
    val isAccessibilityGranted by viewModel.isAccessibilityPermissionGranted.observeAsState(false)
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Driver Assistant Pro", fontWeight = FontWeight.ExtraBold) },
                backgroundColor = MaterialTheme.colors.surface,
                elevation = 0.dp
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                StatusSection(isOverlayGranted, isAccessibilityGranted, context)
            }

            item {
                Text("Configurações de Filtro", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.simulateRide() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.primary)
                ) {
                    Text("SIMULAR CORRIDA (TESTE)", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            item {
                FilterCard(
                    title = "Preço por KM",
                    value = "R$ %.2f".format(prefs?.minPricePerKm ?: 1.5),
                    sliderValue = (prefs?.minPricePerKm?.toFloat() ?: 1.5f),
                    onValueChange = { viewModel.updateMinPrice(it.toDouble()) },
                    valueRange = 0.5f..5.0f,
                    color = Color(0xFF4CAF50)
                )
            }

            item {
                FilterCard(
                    title = "Valor Mínimo",
                    value = "R$ %.2f".format(prefs?.minTotalValue ?: 10.0),
                    sliderValue = (prefs?.minTotalValue?.toFloat() ?: 10.0f),
                    onValueChange = { viewModel.updateMinTotal(it.toDouble()) },
                    valueRange = 5f..50f,
                    color = Color(0xFF2196F3)
                )
            }

            item {
                FilterCard(
                    title = "Avaliação Mínima",
                    value = "%.1f ⭐".format(prefs?.minPassengerRating ?: 4.5),
                    sliderValue = (prefs?.minPassengerRating?.toFloat() ?: 4.5f),
                    onValueChange = { viewModel.updateMinRating(it.toDouble()) },
                    valueRange = 3.0f..5.0f,
                    color = Color(0xFFFFC107)
                )
            }

            item {
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text("Histórico de Análises", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(rides.reversed()) { ride ->
                RideHistoryItem(ride)
            }
            
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun StatusSection(overlay: Boolean, accessibility: Boolean, context: android.content.Context) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = 0.dp,
        backgroundColor = MaterialTheme.colors.primary.copy(alpha = 0.1f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Status do Sistema", fontWeight = FontWeight.Bold, color = MaterialTheme.colors.primary)
            Spacer(modifier = Modifier.height(12.dp))
            
            PermissionItem(
                label = "Sobreposição de Tela",
                isGranted = overlay,
                onEnable = {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                    context.startActivity(intent)
                }
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            PermissionItem(
                label = "Serviço de Acessibilidade",
                isGranted = accessibility,
                onEnable = {
                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    context.startActivity(intent)
                }
            )
        }
    }
}

@Composable
fun PermissionItem(label: String, isGranted: Boolean, onEnable: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            val color = if (isGranted) Color(0xFF4CAF50) else Color(0xFFF44336)
            Box(Modifier.size(8.dp).background(color, RoundedCornerShape(4.dp)))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, fontSize = 14.sp)
        }
        
        if (!isGranted) {
            TextButton(onClick = onEnable, contentPadding = PaddingValues(0.dp)) {
                Text("ATIVAR", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Text("ATIVO", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
        }
    }
}

@Composable
fun FilterCard(title: String, value: String, sliderValue: Float, onValueChange: (Float) -> Unit, valueRange: ClosedFloatingPointRange<Float>, color: Color) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, fontWeight = FontWeight.Medium, color = Color.Gray)
                Text(value, fontWeight = FontWeight.Bold, color = color, fontSize = 18.sp)
            }
            Slider(
                value = sliderValue,
                onValueChange = onValueChange,
                valueRange = valueRange,
                colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color)
            )
        }
    }
}

@Composable
fun RideHistoryItem(ride: RideEntity) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Column {
                Text("Corrida Detectada", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("R$ %.2f | %.1f km".format(ride.price, ride.distanceKm), color = Color.Gray)
            }
            Box(
                modifier = Modifier
                    .background(
                        color = if (ride.score >= 7) Color(0xFFE8F5E9) else if (ride.score >= 4) Color(0xFFFFF8E1) else Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    "Score: ${ride.score}",
                    color = if (ride.score >= 7) Color(0xFF2E7D32) else if (ride.score >= 4) Color(0xFFF57F17) else Color(0xFFC62828),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
