package com.nozcodex.growgreen.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.nozcodex.growgreen.data.LogEntity
import com.nozcodex.growgreen.data.LogType
import com.nozcodex.growgreen.data.PlantEntity
import com.nozcodex.growgreen.ui.viewmodels.LogViewModel
import com.nozcodex.growgreen.ui.viewmodels.PlantViewModel
import kotlinx.coroutines.delay
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDetailScreen(
    plantId: Long,
    plantViewModel: PlantViewModel,
    logViewModel: LogViewModel,
    navController: androidx.navigation.NavController,
    onBack: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToDossier: () -> Unit,
    onNavigateToVault: (Boolean) -> Unit,
    neurofriendlyMode: Boolean
) {
    val plants by plantViewModel.allPlants.collectAsStateWithLifecycle()
    val plant = plants.find { it.id == plantId }
    val logs by logViewModel.getLogsForPlant(plantId).collectAsStateWithLifecycle(initialValue = emptyList())
    
    val selectedImagePath = navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getStateFlow<String?>("selected_image_path", null)
        ?.collectAsStateWithLifecycle()

    LaunchedEffect(selectedImagePath?.value) {
        selectedImagePath?.value?.let { path ->
            plant?.let {
                plantViewModel.updatePlant(it.copy(coverImagePath = path))
                navController.currentBackStackEntry?.savedStateHandle?.remove<String>("selected_image_path")
            }
        }
    }

    var showAddLogDialog by remember { mutableStateOf(false) }
    var showTimelapse by remember { mutableStateOf(false) }
    var showHarvestDialog by remember { mutableStateOf(false) }

    if (plant == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(plant.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(plant.strain, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToDossier) {
                        Icon(Icons.Rounded.Description, contentDescription = "Dossier", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onNavigateToScanner) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = "Scanner", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddLogDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.background
            ) {
                Icon(Icons.Rounded.PostAdd, contentDescription = "Add Log")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { PlantHeader(plant, neurofriendlyMode) }

            if (plant.stage == "Colhida") {
                item { HarvestReviewCard(plant) }
            }
            
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Galeria & Timelapse", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    TextButton(onClick = { showTimelapse = true }) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ver Timelapse")
                    }
                }
                PlantGallery(onAddPhoto = { onNavigateToVault(true) }, coverImagePath = plant.coverImagePath)
            }
            
            item {
                Text(
                    "Diário de Cultivo",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            if (logs.isEmpty()) {
                item {
                    EmptyLogState()
                }
            } else {
                items(logs) { log ->
                    LogItem(
                        log = log,
                        neurofriendlyMode = neurofriendlyMode,
                        onDelete = { logViewModel.deleteLog(log) }
                    )
                }
            }
        }
    }

    if (showTimelapse) {
        TimelapseDialog(onDismiss = { showTimelapse = false })
    }

    if (showAddLogDialog) {
        AddLogDialog(
            onDismiss = { showAddLogDialog = false },
            onConfirm = { type, v1, v2, note ->
                if (type == LogType.HARVEST) {
                    showHarvestDialog = true
                    // We'll save the plant update in the harvest dialog
                }
                logViewModel.addLog(plantId, type, v1, v2, note)
                showAddLogDialog = false
            }
        )
    }

    if (showHarvestDialog) {
        HarvestDataDialog(
            plant = plant,
            onDismiss = { showHarvestDialog = false },
            onConfirm = { updatedPlant ->
                plantViewModel.updatePlant(updatedPlant)
                showHarvestDialog = false
            }
        )
    }
}

@Composable
fun HarvestReviewCard(plant: PlantEntity) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Review Pós-Colheita", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                ReviewItem("Sabor", plant.flavorRating ?: 0)
                ReviewItem("Efeito", plant.effectRating ?: 0)
                Column(horizontalAlignment = Alignment.End) {
                    Text("PESO FINAL", style = MaterialTheme.typography.labelSmall)
                    Text("${plant.finalYieldGrams ?: 0.0}g", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                }
            }
            
            plant.harvestNotes?.let {
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                Text("NOTAS DO CULTIVADOR:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun ReviewItem(label: String, rating: Int) {
    Column {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall)
        Row {
            repeat(5) { index ->
                Icon(
                    Icons.Rounded.Star,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = if (index < rating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
fun HarvestDataDialog(
    plant: PlantEntity,
    onDismiss: () -> Unit,
    onConfirm: (PlantEntity) -> Unit
) {
    var yield by remember { mutableStateOf(plant.finalYieldGrams?.toString() ?: "") }
    var flavor by remember { mutableIntStateOf(plant.flavorRating ?: 3) }
    var effect by remember { mutableIntStateOf(plant.effectRating ?: 3) }
    var notes by remember { mutableStateOf(plant.harvestNotes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Finalizar Colheita", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Parabéns pela colheita! Registre os resultados finais para análise da IA.")
                
                OutlinedTextField(
                    value = yield,
                    onValueChange = { yield = it },
                    label = { Text("Peso Seco Total (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                RatingSelector("Qualidade do Sabor", flavor) { flavor = it }
                RatingSelector("Potência do Efeito", effect) { effect = it }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas de Degustação / Cura") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(plant.copy(
                    stage = "Colhida",
                    harvestDate = System.currentTimeMillis(),
                    finalYieldGrams = yield.toDoubleOrNull(),
                    flavorRating = flavor,
                    effectRating = effect,
                    harvestNotes = notes
                ))
            }) { Text("FINALIZAR") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCELAR") }
        }
    )
}

@Composable
fun RatingSelector(label: String, rating: Int, onRatingChange: (Int) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Row {
            repeat(5) { index ->
                IconButton(onClick = { onRatingChange(index + 1) }) {
                    Icon(
                        if (index < rating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyLogState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Rounded.HistoryEdu,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Nenhum registro ainda.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            "Toque no + para registrar sua primeira rega ou poda.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun PlantGallery(onAddPhoto: () -> Unit, coverImagePath: String?) {
    val context = LocalContext.current
    val vaultDir = File(context.filesDir, "vault")
    val images = remember(vaultDir) { 
        vaultDir.listFiles()?.filter { it.extension == "jpg" }?.sortedByDescending { it.lastModified() }?.take(5) ?: emptyList()
    }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (coverImagePath != null) {
            item {
                AsyncImage(
                    model = File(coverImagePath),
                    contentDescription = "Cover",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        .padding(2.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }

        items(images) { file ->
            AsyncImage(
                model = file,
                contentDescription = null,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop
            )
        }
        item {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onAddPhoto() }
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.AddAPhoto, contentDescription = "Add Photo", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun TimelapseDialog(onDismiss: () -> Unit) {
    val images = listOf(
        "https://images.unsplash.com/photo-1591857177580-dc82b9ac4e1e?auto=format&fit=crop&w=600",
        "https://images.unsplash.com/photo-1603909223429-69bb7101f420?auto=format&fit=crop&w=600",
        "https://images.unsplash.com/photo-1536630596251-b01c332541c8?auto=format&fit=crop&w=600"
    )
    var currentImageIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while(true) {
            delay(500)
            currentImageIndex = (currentImageIndex + 1) % images.size
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } },
        title = { Text("Timelapse do Cultivo") },
        text = {
            Box(modifier = Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(12.dp))) {
                AsyncImage(
                    model = images[currentImageIndex],
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = CircleShape
                ) {
                    Text(
                        "Semana ${currentImageIndex + 1}",
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    )
}

@Composable
fun PlantHeader(plant: PlantEntity, neurofriendlyMode: Boolean) {
    val days = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - plant.plantingDate).toInt()
    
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
            modifier = Modifier.padding(if (neurofriendlyMode) 24.dp else 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "IDADE ATUAL", 
                    style = if (neurofriendlyMode) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelSmall, 
                    color = MaterialTheme.colorScheme.primary, 
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "$days Dias", 
                    style = if (neurofriendlyMode) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineMedium, 
                    fontWeight = FontWeight.ExtraBold
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "FASE ATUAL", 
                    style = if (neurofriendlyMode) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelSmall, 
                    color = MaterialTheme.colorScheme.secondary, 
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                    shape = if (neurofriendlyMode) MaterialTheme.shapes.small else RoundedCornerShape(4.dp),
                    border = if (neurofriendlyMode) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.secondary) else null
                ) {
                    Text(
                        plant.stage.uppercase(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = if (neurofriendlyMode) MaterialTheme.typography.titleLarge else MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
fun LogItem(log: LogEntity, neurofriendlyMode: Boolean, onDelete: () -> Unit) {
    val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    val dateStr = sdf.format(Date(log.timestamp))
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val (icon, color) = when (log.type) {
        LogType.WATERING -> Icons.Rounded.WaterDrop to MaterialTheme.colorScheme.primary
        LogType.PH_LEVEL -> Icons.Rounded.Science to Color(0xFF00FFAA)
        LogType.NUTRIENTS -> Icons.Rounded.Opacity to MaterialTheme.colorScheme.tertiary
        LogType.ENVIRONMENT -> Icons.Rounded.Cloud to MaterialTheme.colorScheme.outline
        LogType.TRAINING -> Icons.Rounded.Architecture to Color(0xFFFFCC00)
        LogType.DEFOLIATION -> Icons.Rounded.ContentCut to Color(0xFFFFAA00)
        LogType.PEST_CONTROL -> Icons.Rounded.BugReport to Color.Red
        LogType.HARVEST -> Icons.Rounded.Celebration to MaterialTheme.colorScheme.primary
        LogType.NOTE -> Icons.Rounded.Description to MaterialTheme.colorScheme.onSurface
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (neurofriendlyMode) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (neurofriendlyMode) 4.dp else 0.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = color.copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
                }
            }

            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = when (log.type) {
                            LogType.WATERING -> "Rega"
                            LogType.PH_LEVEL -> "Medição de pH"
                            LogType.NUTRIENTS -> "Nutrientes"
                            LogType.ENVIRONMENT -> "Ambiente"
                            LogType.TRAINING -> "Treinamento"
                            LogType.DEFOLIATION -> "Desfolha"
                            LogType.PEST_CONTROL -> "Pragas"
                            LogType.HARVEST -> "Colheita"
                            LogType.NOTE -> "Anotação"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = color,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        dateStr, 
                        style = MaterialTheme.typography.labelSmall, 
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }

                val mainValue = when (log.type) {
                    LogType.WATERING -> "${log.value1?.toInt() ?: 0} ml"
                    LogType.PH_LEVEL -> "pH ${log.value1}"
                    LogType.NUTRIENTS -> "${log.value1} EC / PPM"
                    LogType.ENVIRONMENT -> "${log.value1}°C | ${log.value2?.toInt() ?: 0}% UR"
                    LogType.TRAINING, LogType.DEFOLIATION, LogType.PEST_CONTROL, LogType.HARVEST, LogType.NOTE -> null
                }

                if (mainValue != null) {
                    Text(
                        mainValue, 
                        style = MaterialTheme.typography.titleMedium, 
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }

                log.notes?.let { 
                    Text(
                        it, 
                        style = MaterialTheme.typography.bodyMedium, 
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = if (mainValue != null) 0.dp else 4.dp)
                    ) 
                }
            }
            
            IconButton(onClick = { showDeleteConfirm = true }) {
                Icon(
                    Icons.Rounded.DeleteOutline, 
                    contentDescription = "Delete", 
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                )
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Excluir Registro?") },
            text = { Text("Esta ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete()
                    showDeleteConfirm = false
                }) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddLogDialog(
    onDismiss: () -> Unit,
    onConfirm: (LogType, Double?, Double?, String?) -> Unit
) {
    var selectedType by remember { mutableStateOf(LogType.WATERING) }
    var value1 by remember { mutableStateOf("") }
    var value2 by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(selectedType, value1.toDoubleOrNull(), value2.toDoubleOrNull(), note.ifBlank { null })
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) { 
                Text("Salvar Registro", fontWeight = FontWeight.Bold) 
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
        title = { 
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Novo Registro", fontWeight = FontWeight.Bold) 
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Selecione a atividade:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LogType.entries.forEach { type ->
                        val (icon, color) = when (type) {
                            LogType.WATERING -> Icons.Rounded.WaterDrop to MaterialTheme.colorScheme.primary
                            LogType.PH_LEVEL -> Icons.Rounded.Science to Color(0xFF00FFAA)
                            LogType.NUTRIENTS -> Icons.Rounded.Opacity to MaterialTheme.colorScheme.tertiary
                            LogType.ENVIRONMENT -> Icons.Rounded.Cloud to MaterialTheme.colorScheme.outline
                            LogType.TRAINING -> Icons.Rounded.Architecture to Color(0xFFFFCC00)
                            LogType.DEFOLIATION -> Icons.Rounded.ContentCut to Color(0xFFFFAA00)
                            LogType.PEST_CONTROL -> Icons.Rounded.BugReport to Color.Red
                            LogType.HARVEST -> Icons.Rounded.Celebration to MaterialTheme.colorScheme.primary
                            LogType.NOTE -> Icons.Rounded.Description to MaterialTheme.colorScheme.onSurface
                        }

                        FilterChip(
                            selected = selectedType == type,
                            onClick = { 
                                selectedType = type
                                value1 = ""
                                value2 = ""
                            },
                            label = { 
                                Text(
                                    type.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
                                ) 
                            },
                            leadingIcon = {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = color.copy(alpha = 0.2f),
                                selectedLabelColor = color,
                                selectedLeadingIconColor = color
                            )
                        )
                    }
                }
                
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val label1 = when(selectedType) {
                        LogType.WATERING -> "Quantidade (ml)"
                        LogType.PH_LEVEL -> "pH Medido"
                        LogType.NUTRIENTS -> "Condutividade (EC)"
                        LogType.ENVIRONMENT -> "Temperatura (°C)"
                        LogType.HARVEST -> "Peso Colhido (g)"
                        else -> null
                    }

                    if (label1 != null) {
                        OutlinedTextField(
                            value = value1,
                            onValueChange = { value1 = it },
                            label = { Text(label1) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }
                    
                    if (selectedType == LogType.ENVIRONMENT) {
                        OutlinedTextField(
                            value = value2,
                            onValueChange = { value2 = it },
                            label = { Text("Umidade Relativa (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }
                    
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { 
                            Text(
                                when(selectedType) {
                                    LogType.TRAINING -> "Tipo de Treino (LST, Topping...)"
                                    LogType.PEST_CONTROL -> "Produto / Observação"
                                    else -> "Notas adicionais"
                                }
                            ) 
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }
    )
}
