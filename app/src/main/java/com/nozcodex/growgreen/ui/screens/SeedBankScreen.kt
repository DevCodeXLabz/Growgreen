package com.nozcodex.growgreen.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nozcodex.growgreen.data.SeedEntity
import com.nozcodex.growgreen.ui.viewmodels.SeedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeedBankScreen(
    viewModel: SeedViewModel,
    onNavigateBack: () -> Unit
) {
    val seeds by viewModel.allSeeds.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("SEED BANK", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Seed")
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
            items(seeds) { seed ->
                SeedCard(seed)
            }
        }
    }

    if (showAddDialog) {
        AddSeedDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, breeder, type, category, qty ->
                viewModel.addSeed(name, breeder, type, category, qty)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun SeedCard(seed: SeedEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Grain, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(seed.strainName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${seed.breeder} • ${seed.type}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("${seed.quantity}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Text("unidades", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun AddSeedDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var breeder by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var type by remember { mutableStateOf("Feminizada") }
    var category by remember { mutableStateOf("Híbrida") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nova Genética") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Strain") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = breeder, onValueChange = { breeder = it }, label = { Text("Breeder / Banco") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text("Quantidade") }, modifier = Modifier.fillMaxWidth())
                
                Text("Tipo", style = MaterialTheme.typography.labelMedium)
                val types = listOf("Feminizada", "Automática", "Regular")
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    types.forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t, fontSize = 10.sp) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, breeder, type, category, quantity.toIntOrNull() ?: 0) }) { Text("SALVAR") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCELAR") }
        }
    )
}
