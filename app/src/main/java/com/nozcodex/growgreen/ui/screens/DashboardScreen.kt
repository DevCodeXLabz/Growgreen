package com.nozcodex.growgreen.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nozcodex.growgreen.data.EnvironmentEntity
import com.nozcodex.growgreen.data.PlantEntity
import com.nozcodex.growgreen.ui.components.CanbinhaMascot
import com.nozcodex.growgreen.ai.CanbinhaAnalyzer
import com.nozcodex.growgreen.ui.viewmodels.EnvironmentViewModel
import com.nozcodex.growgreen.ui.viewmodels.PlantViewModel
import com.nozcodex.growgreen.ui.viewmodels.LogViewModel
import com.nozcodex.growgreen.utils.HarvestPredictor
import java.util.Date
import java.util.concurrent.TimeUnit
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import java.io.File

import androidx.compose.animation.core.*
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    plantViewModel: PlantViewModel,
    envViewModel: EnvironmentViewModel,
    logViewModel: LogViewModel,
    neurofriendlyMode: Boolean,
    onNeuroToggle: (Boolean) -> Unit,
    onNavigateToCalculators: () -> Unit,
    onNavigateToIotHub: () -> Unit,
    onNavigateToPlant: (Long) -> Unit,
    onNavigateToEnvironments: () -> Unit,
    onNavigateToSeedBank: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToDossier: () -> Unit,
    onNavigateToLegalHub: () -> Unit,
    onNavigateToVault: () -> Unit,
    onNavigateToSetupSimulator: () -> Unit
) {
    val plants by plantViewModel.allPlants.collectAsStateWithLifecycle()
    val environments by envViewModel.allEnvironments.collectAsStateWithLifecycle()
    var showAddPlantDialog by remember { mutableStateOf(false) }

    // Efeito de Gradiente Animado para o Título (NEON)
    val infiniteTransition = rememberInfiniteTransition(label = "titleGradient")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2000f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "offset"
    )

    val neonBrush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            Color(0xFF00FFFF), // Cyan neon
            MaterialTheme.colorScheme.primary,
            Color(0xFF00FFCC)  // Mint neon
        ),
        start = Offset(offset, 0f),
        end = Offset(offset + 300f, 300f)
    )

    if (showAddPlantDialog) {
        AddPlantDialog(
            environments = environments,
            onDismiss = { showAddPlantDialog = false },
            onConfirm = { name, strain, stage, envId ->
                plantViewModel.addPlant(name, strain, System.currentTimeMillis(), stage, null, envId)
                showAddPlantDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "GROWGREEN",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 6.sp
                            ),
                            modifier = Modifier
                                .graphicsLayer(alpha = 0.99f)
                                .drawWithCache {
                                    onDrawWithContent {
                                        drawContent()
                                        drawRect(neonBrush, blendMode = BlendMode.SrcAtop)
                                    }
                                }
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToIotHub) {
                        Icon(Icons.Rounded.Router, contentDescription = "IoT Hub", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { onNeuroToggle(!neurofriendlyMode) }) {
                        Icon(
                            imageVector = if (neurofriendlyMode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle Neurofriendly",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            BottomAppBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                actions = {
                    IconButton(onClick = onNavigateToSeedBank) { Icon(Icons.Rounded.Grain, contentDescription = "Seed Bank") }
                    IconButton(onClick = onNavigateToInventory) { Icon(Icons.Rounded.Inventory, contentDescription = "Inventário") }
                    IconButton(onClick = onNavigateToDossier) { Icon(Icons.Rounded.Description, contentDescription = "Dossier") }
                    IconButton(onClick = onNavigateToVault) { Icon(Icons.Rounded.Lock, contentDescription = "Vault") }
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = { showAddPlantDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.background
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Plant")
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                val firstEnv = environments.firstOrNull()
                val firstPlant = plants.firstOrNull()
                val recentLogs by if (firstPlant != null) {
                    logViewModel.getLogsForPlant(firstPlant.id).collectAsStateWithLifecycle(emptyList())
                } else {
                    remember { mutableStateOf(emptyList<com.nozcodex.growgreen.data.LogEntity>()) }
                }

                val diagnostics = if (firstPlant != null && firstEnv != null) {
                    CanbinhaAnalyzer.analyze(firstPlant, recentLogs, firstEnv.currentTemp?.toDouble() ?: 25.0, firstEnv.currentHum?.toDouble() ?: 50.0)
                } else emptyList()

                Column(
                    modifier = Modifier.fillMaxWidth().clickable { onNavigateToEnvironments() }
                ) {
                    if (!neurofriendlyMode) {
                        CanbinhaMascot(diagnostics = diagnostics)
                    }
                    EnvironmentalSummary(firstEnv, neurofriendlyMode)
                }
            }
            
            item {
                ElevatedCard(
                    onClick = onNavigateToSetupSimulator,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Setup Simulator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                            Text("Simule seu laboratório medicinal com parceiros.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        }
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            
            items(plants) { plant ->
                PlantCard(plant, neurofriendlyMode, onClick = { onNavigateToPlant(plant.id) })
            }
        }
    }
}

@Composable
fun EnvironmentalSummary(environment: EnvironmentEntity?, neurofriendlyMode: Boolean) {
    val cardColor = if (neurofriendlyMode) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
    val border = if (neurofriendlyMode) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = if (neurofriendlyMode) MaterialTheme.shapes.medium else MaterialTheme.shapes.large,
        border = border
    ) {
        Row(
            modifier = Modifier.padding(if (neurofriendlyMode) 24.dp else 20.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val temp = environment?.currentTemp?.let { "%.1f°C".format(it) } ?: "--°C"
            val hum = environment?.currentHum?.let { "%.0f%%".format(it) } ?: "--%"
            val vpd = environment?.currentVpd?.let { "%.1f kPa".format(it) } ?: "-- kPa"

            EnvItem(Icons.Rounded.Thermostat, "Temp", temp, neurofriendlyMode)
            EnvItem(Icons.Rounded.WaterDrop, "Umidade", hum, neurofriendlyMode)
            EnvItem(Icons.Rounded.Air, "VPD", vpd, neurofriendlyMode)
        }
    }
}

@Composable
fun EnvItem(icon: ImageVector, label: String, value: String, neurofriendlyMode: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(if (neurofriendlyMode) 32.dp else 24.dp))
        Text(value, style = if (neurofriendlyMode) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        Text(label, style = if (neurofriendlyMode) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (neurofriendlyMode) 1f else 0.6f))
    }
}

@Composable
fun PlantCard(plant: PlantEntity, neurofriendlyMode: Boolean, onClick: () -> Unit) {
    val days = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - plant.plantingDate).toInt()
    val progress = HarvestPredictor.calculateProgress(plant)
    val daysToHarvest = HarvestPredictor.daysRemaining(plant)
    
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
    ) {
        Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (!neurofriendlyMode) {
                if (plant.coverImagePath != null) {
                    AsyncImage(model = File(plant.coverImagePath), contentDescription = null, modifier = Modifier.size(100.dp).clip(RoundedCornerShape(24.dp)), contentScale = ContentScale.Crop)
                } else {
                    Box(modifier = Modifier.size(100.dp).clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Spa, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(50.dp))
                    }
                }
                Spacer(modifier = Modifier.width(20.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(plant.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                Text("${plant.strain} • ${plant.stage}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text(" $days d | Faltam $daysToHarvest d", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
fun AddPlantDialog(
    environments: List<EnvironmentEntity>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Long?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var strain by remember { mutableStateOf("") }
    var stage by remember { mutableStateOf("Seedling") }
    var selectedEnvId by remember { mutableStateOf<Long?>(null) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nova Planta", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome da Planta") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = strain, onValueChange = { strain = it }, label = { Text("Strain / Genética") }, modifier = Modifier.fillMaxWidth())
                Box {
                    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(environments.find { it.id == selectedEnvId }?.name ?: "Selecionar Ambiente")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        environments.forEach { env ->
                            DropdownMenuItem(text = { Text(env.name) }, onClick = { selectedEnvId = env.id; expanded = false })
                        }
                    }
                }
                val stages = listOf("Seedling", "Vegetativo", "Floração", "Secagem")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    stages.forEach { s ->
                        FilterChip(selected = stage == s, onClick = { stage = s }, label = { Text(s, fontSize = 10.sp) })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(name, strain, stage, selectedEnvId) }) { Text("ADICIONAR") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCELAR") } }
    )
}
