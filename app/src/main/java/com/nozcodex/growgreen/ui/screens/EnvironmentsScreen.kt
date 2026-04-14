package com.nozcodex.growgreen.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nozcodex.growgreen.data.EnvironmentEntity
import com.nozcodex.growgreen.ui.viewmodels.EnvironmentViewModel
import com.nozcodex.growgreen.utils.GrowCalculators
import com.nozcodex.growgreen.utils.GrowLogic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnvironmentsScreen(
    viewModel: EnvironmentViewModel,
    onNavigateBack: () -> Unit
) {
    val environments by viewModel.allEnvironments.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddEnvironmentDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, type, w, l, h, light, exhaust ->
                viewModel.addEnvironment(name, type, w, l, h, light, exhaust)
                showAddDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            MediumTopAppBar(
                title = { Text("MEUS AMBIENTES", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Environment", tint = MaterialTheme.colorScheme.primary)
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
                val env = environments.firstOrNull()
                val strainsList by viewModel.allStrains.collectAsStateWithLifecycle(initialValue = emptyList())
                if (env != null && strainsList.isNotEmpty()) {
                    val suggestion = GrowLogic.suggestPlantDensity(env, strainsList.first())
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Consultor de Espaço", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Sugerimos até $suggestion plantas nesta área (baseado na genética ${strainsList.first().name}).", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            items(environments) { env ->
                EnvironmentCard(env)
            }
        }
    }
}

@Composable
fun EnvironmentCard(env: EnvironmentEntity) {
    val volume = GrowCalculators.calculateVolume(env.width, env.length, env.height)
    val area = (env.width / 100) * (env.length / 100)
    val recExhaust = GrowCalculators.recommendedExhaust(volume)
    val recLight = GrowCalculators.recommendedLight(area)

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(env.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${env.type} • ${env.width.toInt()}x${env.length.toInt()}x${env.height.toInt()} cm", 
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                }
                Icon(
                    if (env.type == "Indoor") Icons.Rounded.HomeWork else Icons.Rounded.WbSunny,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

            // Setup Diagnostic
            Text("DIAGNÓSTICO DE SETUP", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
            
            Spacer(modifier = Modifier.height(12.dp))

            DiagnosticRow(
                label = "Exaustão",
                current = "${env.exhaustPower} m³/h",
                recommended = "${recExhaust.first}-${recExhaust.second} m³/h",
                isOk = env.exhaustPower in recExhaust.first..recExhaust.second || env.exhaustPower > recExhaust.second
            )

            DiagnosticRow(
                label = "Iluminação",
                current = "${env.lightPower}W LED",
                recommended = "${recLight.first}-${recLight.second}W",
                isOk = env.lightPower in recLight.first..recLight.second || env.lightPower > recLight.second
            )

            DiagnosticRow(
                label = "Capacidade",
                current = "Estimada",
                recommended = "${GrowCalculators.recommendedSeeds(area, "regular")} plantas (Reg) / ${GrowCalculators.recommendedSeeds(area, "automatica")} (Auto)",
                isOk = true
            )
        }
    }
}

@Composable
fun DiagnosticRow(label: String, current: String, recommended: String, isOk: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Text("Atual: $current", style = MaterialTheme.typography.bodyMedium)
            Text("Recomendado: $recommended", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
        Icon(
            imageVector = if (isOk) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
            contentDescription = null,
            tint = if (isOk) Color(0xFF00FFAA) else Color(0xFFFFCC00),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun AddEnvironmentDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Float, Float, Float, Int, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Indoor") }
    var width by remember { mutableStateOf("") }
    var length by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var light by remember { mutableStateOf("") }
    var exhaust by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Novo Ambiente", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome (Ex: Grow 1)") })
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { type = "Indoor" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (type == "Indoor") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.weight(1f)
                    ) { Text("Indoor") }
                    Button(
                        onClick = { type = "Outdoor" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (type == "Outdoor") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.weight(1f)
                    ) { Text("Outdoor") }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = width, onValueChange = { width = it }, label = { Text("Larg. (cm)") }, modifier = Modifier.weight(1f), keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = length, onValueChange = { length = it }, label = { Text("Comp. (cm)") }, modifier = Modifier.weight(1f), keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Altura (cm)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number))
                
                OutlinedTextField(value = light, onValueChange = { light = it }, label = { Text("Luz (Watts LED)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = exhaust, onValueChange = { exhaust = it }, label = { Text("Exaustão (m3/h)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(
                    name, type, 
                    width.toFloatOrNull() ?: 0f, 
                    length.toFloatOrNull() ?: 0f, 
                    height.toFloatOrNull() ?: 0f, 
                    light.toIntOrNull() ?: 0, 
                    exhaust.toIntOrNull() ?: 0
                )
            }) { Text("SALVAR") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCELAR") }
        }
    )
}
