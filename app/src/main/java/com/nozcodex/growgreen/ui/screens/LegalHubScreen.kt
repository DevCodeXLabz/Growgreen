package com.nozcodex.growgreen.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Professional(
    val id: Int,
    val name: String,
    val role: String,
    val specialty: String,
    val uf: String,
    val phone: String,
    val icon: ImageVector,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalHubScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var selectedUf by remember { mutableStateOf("Todos") }
    val ufs = listOf("Todos", "SP", "RJ", "MG", "PR", "SC", "RS", "BA", "DF")
    
    val allProfessionals = listOf(
        Professional(1, "Dr. Silva", "Advogado", "Habeas Corpus Preventivo", "SP", "5511999999999", Icons.Rounded.Gavel, Color(0xFF42A5F5)),
        Professional(2, "Dra. Santos", "Médica", "Prescrição e Acompanhamento", "RJ", "5521999999999", Icons.Rounded.MedicalServices, Color(0xFF66BB6A)),
        Professional(3, "Clínica Verde", "Centro Terapêutico", "Terapias Canábicas", "PR", "5541999999999", Icons.Rounded.Psychology, Color(0xFFFFA726)),
        Professional(4, "Assoc. Esperança", "ONG / Apoio", "Suporte Jurídico e Social", "SP", "5511888888888", Icons.Rounded.Groups, Color(0xFFAB47BC))
    )

    val filteredProfessionals = if (selectedUf == "Todos") allProfessionals else allProfessionals.filter { it.uf == selectedUf }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hub de Legalização", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ComplianceChecklist()
            }

            item {
                LegalizationIntro()
            }

            item {
                Text(
                    "Profissionais por Estado",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                ScrollableTabRow(
                    selectedTabIndex = ufs.indexOf(selectedUf),
                    edgePadding = 0.dp,
                    containerColor = Color.Transparent,
                    divider = {}
                ) {
                    ufs.forEach { uf ->
                        FilterChip(
                            selected = selectedUf == uf,
                            onClick = { selectedUf = uf },
                            label = { Text(uf) },
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }

            items(filteredProfessionals) { prof ->
                ProfessionalCard(prof) {
                    val url = "https://api.whatsapp.com/send?phone=${prof.phone}&text=Olá ${prof.name}, vi seu contato no app GrowGreen e gostaria de saber mais sobre ${prof.specialty}."
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Nota de Responsabilidade",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            "O GrowGreen é uma plataforma de tecnologia. Não prestamos serviços jurídicos ou médicos diretamente. Os profissionais listados são independentes e verificados pela nossa equipe ética.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ComplianceChecklist() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Seu Caminho Legal", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            
            ChecklistItem("Laudo Médico Especializado", true)
            ChecklistItem("Autorização ANVISA (Importação/Cultivo)", false)
            ChecklistItem("Dossiê de Cultivo (Gerado no App)", true)
            ChecklistItem("Habeas Corpus Preventivo", false)
            
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { 0.5f },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}

@Composable
fun ChecklistItem(text: String, isDone: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        Icon(
            imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (isDone) Color(0xFF00FF88) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isDone) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun LegalizationIntro() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Segurança Jurídica",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "O autocultivo para fins medicinais é amparado pela lei quando comprovada a necessidade. Nossos parceiros ajudam você a regularizar seu jardim.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun ProfessionalCard(prof: Professional, onContact: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        onClick = onContact
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = prof.color.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(prof.icon, contentDescription = null, tint = prof.color)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(prof.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.width(8.dp))
                    Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) { Text(prof.uf) }
                }
                Text(prof.role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                Text(prof.specialty, style = MaterialTheme.typography.bodyMedium)
            }
            Button(
                onClick = onContact,
                contentPadding = PaddingValues(horizontal = 12.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Falar", fontSize = 12.sp)
            }
        }
    }
}
