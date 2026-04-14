package com.nozcodex.growgreen.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nozcodex.growgreen.data.ShadowNoteEntity
import com.nozcodex.growgreen.ui.viewmodels.ShadowViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShadowModeUI(viewModel: ShadowViewModel) {
    var noteText by remember { mutableStateOf("") }
    val notesList by viewModel.currentNotes.collectAsStateWithLifecycle(initialValue = emptyList())
    val isSensitive by viewModel.isShowingSensitive.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bloco de Notas", color = Color.Black) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF5F5F5))
            )
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Nova nota...") },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = Color.Gray,
                        unfocusedBorderColor = Color.LightGray
                    )
                )
                IconButton(onClick = {
                    if (noteText.isNotBlank()) {
                        viewModel.addNote(noteText, isSensitive = isSensitive)
                        noteText = ""
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Adicionar", tint = Color.DarkGray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(notesList) { note ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(note.content, color = Color.Black, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                viewModel.deleteNote(note)
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Deletar", tint = Color.LightGray)
                            }
                        }
                    }
                }
            }
        }
    }
}
