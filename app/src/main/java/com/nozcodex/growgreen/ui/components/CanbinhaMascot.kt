package com.nozcodex.growgreen.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nozcodex.growgreen.ai.CanbinhaAnalyzer

@Composable
fun CanbinhaMascot(
    diagnostics: List<CanbinhaAnalyzer.Diagnostic>,
    modifier: Modifier = Modifier
) {
    val advice = remember(diagnostics) { CanbinhaAnalyzer.getCanbinhaAdvice(diagnostics) }
    val severity = diagnostics.maxByOrNull { it.severity.ordinal }?.severity ?: CanbinhaAnalyzer.Severity.INFO

    val baseColor = when (severity) {
        CanbinhaAnalyzer.Severity.INFO -> Color(0xFF4CAF50)
        CanbinhaAnalyzer.Severity.WARNING -> Color(0xFFFFC107)
        CanbinhaAnalyzer.Severity.CRITICAL -> Color(0xFFF44336)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = baseColor.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, baseColor.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(baseColor.copy(alpha = 0.1f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (severity) {
                        CanbinhaAnalyzer.Severity.INFO -> "🌿"
                        CanbinhaAnalyzer.Severity.WARNING -> "🧐"
                        CanbinhaAnalyzer.Severity.CRITICAL -> "🚨"
                    },
                    fontSize = 32.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    "Canbinha diz:",
                    style = MaterialTheme.typography.labelMedium,
                    color = baseColor.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    advice,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray,
                    lineHeight = 20.sp
                )
            }
        }
    }
}
