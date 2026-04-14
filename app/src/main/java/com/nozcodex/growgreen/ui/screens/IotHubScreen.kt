package com.nozcodex.growgreen.ui.screens

import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.nozcodex.growgreen.ui.viewmodels.EnvironmentViewModel
import com.nozcodex.growgreen.utils.BleMeshManager
import com.nozcodex.growgreen.utils.TelemetryParser
import kotlinx.coroutines.delay
import kotlin.random.Random

data class IotDevice(
    val id: String,
    val name: String,
    val type: String,
    val value: String,
    val battery: Int,
    val status: String = "Connected"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun IotHubScreen(
    onBack: () -> Unit,
    envViewModel: EnvironmentViewModel
) {
    val context = LocalContext.current
    val bleManager = remember { BleMeshManager(context) }
    val isScanning by bleManager.isScanning.collectAsState()
    val foundDevices by bleManager.foundDevices.collectAsState()
    val connectedDevice by bleManager.connectedDevice.collectAsState()

    // Observe telemetry and update DB
    LaunchedEffect(connectedDevice?.lastData) {
        connectedDevice?.lastData?.let { raw ->
            TelemetryParser.parse(raw)?.let { data ->
                // For now, update the first environment as a prototype
                // In a real app, we'd map device address to envId
                envViewModel.allEnvironments.value.firstOrNull()?.id?.let { id ->
                    envViewModel.updateTelemetry(id, data.temp, data.hum, data.vpd)
                }
            }
        }
    }

    val bluetoothPermissions = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.BLUETOOTH_SCAN,
            android.Manifest.permission.BLUETOOTH_CONNECT,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        )
    )

    val devices = remember {
        mutableStateListOf(
            IotDevice("1", "ESP32-Tent-Alpha", "Temp/Hum", "24.5°C / 62%", 85),
            IotDevice("2", "LightSensor-01", "PPFD/Lux", "650 µmol", 92)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("IoT Hub (Bluetooth Mesh)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            // Scanner Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isScanning) {
                            CircularProgressIndicator(modifier = Modifier.size(48.dp))
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.BluetoothSearching,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Rede Mesh Local", fontWeight = FontWeight.Bold)
                        Text(if (isScanning) "Buscando sensores..." else "${devices.size} dispositivos ativos", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = { 
                            if (bluetoothPermissions.allPermissionsGranted) {
                                bleManager.startScan()
                            } else {
                                bluetoothPermissions.launchMultiplePermissionRequest()
                            }
                        },
                        enabled = !isScanning,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Buscar", color = Color.Black)
                    }
                }
            }

            if (foundDevices.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Dispositivos BLE Detectados", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 200.dp)
                ) {
                    items(foundDevices) { ble ->
                        ListItem(
                            headlineContent = { Text(ble.name) },
                            supportingContent = { Text(ble.address) },
                            trailingContent = { 
                                Button(
                                    onClick = { bleManager.connect(ble.address) },
                                    modifier = Modifier.height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                                ) {
                                    Text("Parear", style = MaterialTheme.typography.labelSmall)
                                }
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Dispositivos Próximos", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(devices) { device ->
                    IotDeviceCard(device)
                }
            }
        }
    }
}

@Composable
fun IotDeviceCard(device: IotDevice) {
    var liveValue by remember { mutableStateOf(device.value) }
    
    // Simulate real-time data flow
    LaunchedEffect(Unit) {
        while(true) {
            delay(2000 + Random.nextLong(2000))
            if (device.type == "Moisture") {
                liveValue = "${Random.nextInt(40, 50)}%"
            }
        }
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val icon = when(device.type) {
                "Temp/Hum" -> Icons.Rounded.Thermostat
                "PPFD/Lux" -> Icons.Rounded.LightMode
                else -> Icons.Rounded.Opacity
            }
            
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(device.name, fontWeight = FontWeight.Bold)
                Text(device.type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Text(liveValue, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Green)
                    Text(" ${device.battery}%", style = MaterialTheme.typography.labelSmall)
                }
                Text("Online", color = Color.Green, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
