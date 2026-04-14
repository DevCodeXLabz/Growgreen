package com.nozcodex.growgreen.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupSimulatorScreen(onBack: () -> Unit) {
    var width by remember { mutableStateOf(80f) }
    var length by remember { mutableStateOf(80f) }
    var height by remember { mutableStateOf(160f) }
    var plantCount by remember { mutableStateOf(4) }
    
    val primaryColor = MaterialTheme.colorScheme.primary

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Simulador de GrowBox Pro") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Card de Simulação Visual
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.05f))
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.size(200.dp)) {
                        val scale = size.width / 120f // Escala baseada em 120cm
                        
                        // Desenha o Box (Vista de Cima)
                        drawRect(
                            color = primaryColor,
                            topLeft = Offset((120f - width) * scale / 2, (120f - length) * scale / 2),
                            size = Size(width * scale, length * scale),
                            style = Stroke(width = 4f)
                        )
                        
                        // Desenha as Plantas Simbolizadas
                        val cols = if (plantCount <= 4) 2 else 3
                        val rows = (plantCount + cols - 1) / cols
                        
                        for (i in 0 until plantCount) {
                            val r = i / cols
                            val c = i % cols
                            val x = (120f - width) * scale / 2 + (width * scale / (cols + 1)) * (c + 1)
                            val y = (120f - length) * scale / 2 + (length * scale / (rows + 1)) * (r + 1)
                            
                            drawCircle(
                                color = Color(0xFF4CAF50),
                                radius = 15f * (width/100f),
                                center = Offset(x, y)
                            )
                        }
                    }
                    
                    Text(
                        "Vista Superior: ${width.toInt()}x${length.toInt()}cm",
                        modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Controles
            Text("Ajuste as dimensões do seu espaço", fontWeight = FontWeight.Bold)
            
            SliderValueControl("Largura (cm)", width, 40f, 240f) { width = it }
            SliderValueControl("Comprimento (cm)", length, 40f, 240f) { length = it }
            SliderValueControl("Altura (cm)", height, 60f, 300f) { height = it }
            SliderValueControl("Quantidade de Plantas", plantCount.toFloat(), 1f, 16f) { plantCount = it.toInt() }

            Spacer(modifier = Modifier.height(24.dp))

            // MARKETPLACE ESTRATÉGICO (Nossa Jogada de Mestre)
            Text("Sugestões de Especialista", variant = "title", color = primaryColor)
            
            val area = (width * length) / 10000f
            
            // Sugestão de Luz (Parceria Comercial)
            MarketplaceItem(
                title = "Iluminação Recomendada",
                desc = if (area < 0.5) "LED 120W Quantum Board (Ideal para 60x60)" else "LED 240W Pro Samsung (Ideal para seu espaço)",
                partner = "Parceiro: NOZ Tech Lights",
                icon = Icons.Rounded.Lightbulb
            )

            // Sugestão de Fertilizantes
            MarketplaceItem(
                title = "Nutrição Otimizada",
                desc = "Kit Orgânico Completo - Ciclo Total",
                partner = "Parceiro: BioGrow Brasil",
                icon = Icons.Rounded.WaterDrop
            )
            
            // Sugestão de Genética baseada no espaço
            MarketplaceItem(
                title = "Genética Recomendada",
                desc = if (height < 150) "Indicas Compactas (Low Rider / Northern Lights)" else "Híbridas de Alto Rendimento (Moby Dick / AK-47)",
                partner = "Banco: Seeds Masters",
                icon = Icons.Rounded.LocalFlorist
            )

            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = { /* Salvar Setup */ },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Confirmar este Setup no Meu Grow")
            }
        }
    }
}

@Composable
fun SliderValueControl(label: String, value: Float, min: Float, max: Float, onValueChange: (Float) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text("${value.toInt()} ${if (label.contains("Plantas")) "" else "cm"}", fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = min..max)
    }
}

@Composable
fun MarketplaceItem(title: String, desc: String, partner: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(desc, fontSize = 12.sp)
                Text(partner, color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.OpenInNew, contentDescription = "Ver Parceiro", modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun Text(text: String, variant: String, color: Color) {
    Text(
        text = text,
        style = if (variant == "title") MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
        color = color,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}
