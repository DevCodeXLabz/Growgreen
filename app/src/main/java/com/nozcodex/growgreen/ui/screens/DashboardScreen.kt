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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nozcodex.growgreen.data.EnvironmentEntity
import com.nozcodex.growgreen.data.PlantEntity
import com.nozcodex.growgreen.ui.components.CannabinhaMascot
import com.nozcodex.growgreen.ui.components.CannabinhaState
import com.nozcodex.growgreen.ui.viewmodels.EnvironmentViewModel
import com.nozcodex.growgreen.ui.viewmodels.PlantViewModel
import com.nozcodex.growgreen.utils.HarvestPredictor
import java.util.Date
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    plantViewModel: PlantViewModel,
    envViewModel: EnvironmentViewModel,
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

    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { com.nozcodex.growgreen.data.AppPreferences(context) }
    var showDisclaimer by remember { mutableStateOf(!prefs.hasSeenDisclaimer) }

    if (showDisclaimer) {
        AlertDialog(
            onDismissRequest = { /* Forçar aceite */ },
            title = { 
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Missão e Ética")
                }
            },
            text = {
                Column {
                    Text(
                        "O GrowGreen é uma ferramenta de gestão medicinal e redução de danos.",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Muitos pacientes com Epilepsia, Dor Crônica e Ansiedade dependem deste cuidado.\n\n" +
                        "Ao utilizar, você declara estar ciente de que o cultivo deve respeitar a finalidade medicinal e a legislação local.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { 
                    showDisclaimer = false 
                    prefs.hasSeenDisclaimer = true
                }) { Text("CONCORDO E ENTENDO") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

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
                    Text(
                        "GROWGREEN",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp
                        )
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToIotHub) {
                        Icon(Icons.Rounded.Router, contentDescription = "IoT Hub", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onNavigateToCalculators) {
                        Icon(Icons.Rounded.Calculate, contentDescription = "Calculators", tint = MaterialTheme.colorScheme.primary)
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
                    IconButton(onClick = onNavigateToSeedBank) {
                        Icon(Icons.Rounded.Grain, contentDescription = "Seed Bank")
                    }
                    IconButton(onClick = onNavigateToInventory) {
                        Icon(Icons.Rounded.Inventory, contentDescription = "Inventário")
                    }
                    IconButton(onClick = onNavigateToDossier) {
                        Icon(Icons.Rounded.Description, contentDescription = "Dossier")
                    }
                    IconButton(onClick = onNavigateToVault) {
                        Icon(Icons.Rounded.Lock, contentDescription = "Vault")
                    }
                    IconButton(onClick = onNavigateToLegalHub) {
                        Icon(Icons.Rounded.Gavel, contentDescription = "Legal")
                    }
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToEnvironments() },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val firstEnv = environments.firstOrNull()
                    val mascotState = if (firstEnv == null) CannabinhaState.STRESSED else CannabinhaState.HEALTHY
                    
                    if (!neurofriendlyMode) {
                        CannabinhaMascot(state = mascotState)
                    }
                    EnvironmentalSummary(firstEnv, neurofriendlyMode)
                }
            }
            
            item {
                // Banner Principal do Simulador (DESTAQUE ESTRATÉGICO)
                Card(
                    onClick = onNavigateToSetupSimulator,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Configure seu Setup Ideal",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "Simule seu espaço, escolha as melhores luzes e fertilizantes com nossos parceiros.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            Icons.Rounded.RocketLaunch,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    onClick = onNavigateToLegalHub
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Guia de Legalidade",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            "Aprenda como regularizar seu cultivo e ter acesso a auxílio jurídico e médico.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            
            item {
                Text(
                    "Suas Plantas",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // Ciclo Infinito Alert
            item {
                val floweringPlant = plants.find { it.stage.lowercase().contains("flora") }
                if (floweringPlant != null) {
                    val days = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - floweringPlant.plantingDate).toInt()
                    val currentWeek = (days / 7).coerceAtLeast(1)
                    val daysToGerminate = com.nozcodex.growgreen.utils.GrowCalculators.daysUntilNextGermination(
                        floweringPlant.stage,
                        currentWeek,
                        floweringPlant.flowerWeeks ?: 8
                    )
                    
                    if (daysToGerminate <= 7 && daysToGerminate >= 0) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Loop, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Ciclo Infinito: Hora de Germinar!", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                                    Text(
                                        if (daysToGerminate == 0) "Sua colheita está próxima. Inicie o novo ciclo HOJE para não ficar sem remédio!"
                                        else "Faltam $daysToGerminate dias para iniciar a nova germinação e manter sua produção perpétua.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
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
    val cardColor = if (neurofriendlyMode) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
    }
    
    val border = if (neurofriendlyMode) {
        androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else null

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = if (neurofriendlyMode) MaterialTheme.shapes.medium else MaterialTheme.shapes.large,
        border = border
    ) {
        Row(
            modifier = Modifier
                .padding(if (neurofriendlyMode) 24.dp else 20.dp)
                .fillMaxWidth(),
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
        Icon(
            icon, 
            contentDescription = null, 
            tint = MaterialTheme.colorScheme.primary, 
            modifier = Modifier.size(if (neurofriendlyMode) 32.dp else 24.dp)
        )
        Text(
            value, 
            style = if (neurofriendlyMode) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium, 
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            label, 
            style = if (neurofriendlyMode) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelSmall, 
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (neurofriendlyMode) 1f else 0.6f)
        )
    }
}

@Composable
fun PlantCard(plant: PlantEntity, neurofriendlyMode: Boolean, onClick: () -> Unit) {
    val days = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - plant.plantingDate).toInt()
    val progress = HarvestPredictor.calculateProgress(plant)
    val daysToHarvest = HarvestPredictor.daysRemaining(plant)
    
    val cardColor = if (neurofriendlyMode) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = if (neurofriendlyMode) MaterialTheme.shapes.medium else MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.elevatedCardColors(containerColor = cardColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (neurofriendlyMode) 0.dp else 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(if (neurofriendlyMode) 20.dp else 16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!neurofriendlyMode) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.LocalFlorist,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    plant.name,
                    style = if (neurofriendlyMode) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${plant.strain} • ${plant.stage}",
                    style = if (neurofriendlyMode) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = if (neurofriendlyMode) FontWeight.Bold else FontWeight.Normal
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(if (neurofriendlyMode) 20.dp else 14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (neurofriendlyMode) 1f else 0.6f)
                    )
                    Text(
                        " $days dias | Faltam $daysToHarvest dias",
                        style = if (neurofriendlyMode) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (neurofriendlyMode) 1f else 0.6f),
                        fontWeight = if (neurofriendlyMode) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
            
            if (neurofriendlyMode) {
                Text(
                    "${progress.toInt()}%",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.size(32.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp
                    )
                    Text(
                        "${progress.toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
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
                
                Text("Ambiente / GrowBox", style = MaterialTheme.typography.labelMedium)
                Box {
                    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(environments.find { it.id == selectedEnvId }?.name ?: "Selecionar Ambiente")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        environments.forEach { env ->
                            DropdownMenuItem(
                                text = { Text(env.name) },
                                onClick = {
                                    selectedEnvId = env.id
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Text("Estágio Atual", style = MaterialTheme.typography.labelMedium)
                val stages = listOf("Seedling", "Vegetativo", "Floração", "Secagem")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    stages.forEach { s ->
                        FilterChip(
                            selected = stage == s,
                            onClick = { stage = s },
                            label = { Text(s, fontSize = 10.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, strain, stage, selectedEnvId) }) { Text("ADICIONAR") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCELAR") }
        }
    )
}
