package com.nozcodex.growgreen.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nozcodex.growgreen.utils.GrowCalculators

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorsScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("VPD", "DLI/PPFD", "Nutrientes")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calculadoras Científicas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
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
        Column(modifier = Modifier.padding(padding)) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> VpdCalculator()
                1 -> DliCalculator()
                2 -> NutrientGuide()
            }
        }
    }
}

@Composable
fun VpdCalculator() {
    var airTemp by remember { mutableStateOf("") }
    var leafTemp by remember { mutableStateOf("") }
    var humidity by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<Double?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = airTemp,
            onValueChange = { airTemp = it },
            label = { Text("Temp. do Ar (°C)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = leafTemp,
            onValueChange = { leafTemp = it },
            label = { Text("Temp. da Folha (°C)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = humidity,
            onValueChange = { humidity = it },
            label = { Text("Umidade Relativa (%)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val ta = airTemp.toDoubleOrNull() ?: 0.0
                val tl = leafTemp.toDoubleOrNull() ?: (ta - 2.0)
                val rh = humidity.toDoubleOrNull() ?: 0.0
                result = GrowCalculators.calculateVPD(ta, tl, rh)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular VPD")
        }

        result?.let {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("VPD Atual", style = MaterialTheme.typography.labelLarge)
                    Text("${"%.2f".format(it)} kPa", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    
                    val status = when {
                        it < 0.4 -> "Muito Baixo (Risco de Mofo)"
                        it < 0.8 -> "Ideal (Clone/Vegetativo)"
                        it < 1.2 -> "Ideal (Floração)"
                        it < 1.6 -> "Alto (Estresse Hídrico)"
                        else -> "Crítico (Fechamento Estomático)"
                    }
                    Text(status, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DliCalculator() {
    var lux by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("18") }
    var lightType by remember { mutableStateOf("LED") }
    val lightTypes = listOf("LED", "HPS", "Sol", "Fluorescente")
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = lux,
            onValueChange = { lux = it },
            label = { Text("Intensidade (Lux)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = hours,
            onValueChange = { hours = it },
            label = { Text("Horas de Luz/Dia") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = lightType,
                onValueChange = {},
                readOnly = true,
                label = { Text("Tipo de Luz") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                lightTypes.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type) },
                        onClick = {
                            lightType = type
                            expanded = false
                        }
                    )
                }
            }
        }

        val ppfdResult = remember(lux, lightType) {
            val l = lux.toDoubleOrNull() ?: 0.0
            val type = when (lightType) {
                "LED" -> "LED_FULL_SPECTRUM"
                "HPS" -> "HPS"
                "Sol" -> "SUN"
                else -> "LED_WARM"
            }
            GrowCalculators.estimatePPFD(l, type)
        }

        val dliResult = remember(ppfdResult, hours) {
            val h = hours.toDoubleOrNull() ?: 0.0
            GrowCalculators.calculateDLI(ppfdResult, h)
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Resultados Estimados", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("PPFD:")
                    Text("${ppfdResult.toInt()} µmol/m²/s", fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("DLI:")
                    Text("${"%.1f".format(dliResult)} mol/m²/d", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun NutrientGuide() {
    val stages = listOf(
        NutrientStage("Seedling", "5.8 - 6.2", "0.4 - 0.8"),
        NutrientStage("Vegetativo", "5.8 - 6.2", "1.2 - 1.8"),
        NutrientStage("Floração", "6.0 - 6.5", "1.8 - 2.4")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Faixas Ideais de Nutrientes", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        
        stages.forEach { stage ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stage.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    Column(horizontalAlignment = Alignment.End) {
                        Text("pH: ${stage.ph}")
                        Text("EC: ${stage.ec}")
                    }
                }
            }
        }
    }
}

data class NutrientStage(val name: String, val ph: String, val ec: String)
