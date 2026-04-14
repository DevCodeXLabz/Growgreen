package com.nozcodex.growgreen.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class CannabinhaState {
    HEALTHY, THIRSTY, PH_ALERT, STRESSED
}

@Composable
fun CannabinhaMascot(
    state: CannabinhaState,
    modifier: Modifier = Modifier
) {
    // Placeholder para Lottie/Animacões Vetoriais
    // Futuramente, trocar por lottieAnimation(resId)
    val color = when (state) {
        CannabinhaState.HEALTHY -> Color(0xFF00FFAA)
        CannabinhaState.THIRSTY -> Color(0xFFFFAA00)
        CannabinhaState.PH_ALERT -> Color(0xFFFFCC00)
        CannabinhaState.STRESSED -> Color(0xFFFF5555)
    }

    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Mock visual da Cannabinha
        Surface(
            modifier = Modifier.size(80.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = color.copy(alpha = 0.2f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = when(state) {
                        CannabinhaState.HEALTHY -> "😊"
                        CannabinhaState.THIRSTY -> "🥵"
                        CannabinhaState.PH_ALERT -> "🧪"
                        CannabinhaState.STRESSED -> "🤒"
                    },
                    style = MaterialTheme.typography.displaySmall
                )
            }
        }
        Text(
            text = when(state) {
                CannabinhaState.HEALTHY -> "Estou ótima!"
                CannabinhaState.THIRSTY -> "Quero água!"
                CannabinhaState.PH_ALERT -> "pH estranho..."
                CannabinhaState.STRESSED -> "Preciso de ajuda!"
            },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
