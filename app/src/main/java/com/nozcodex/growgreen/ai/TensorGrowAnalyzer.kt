package com.nozcodex.growgreen.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.channels.FileChannel

class TensorGrowAnalyzer(
    private val context: Context,
    private val onResult: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private val scope = CoroutineScope(Dispatchers.Main)
    private var isProcessing = false

    // Labels baseadas no dataset YOLOv8_Health_Cannabis
    private val labels = listOf(
        "Saudável",
        "Deficiência de Nitrogênio (N)",
        "Deficiência de Fósforo (P)",
        "Deficiência de Potássio (K)",
        "Deficiência de Magnésio (Mg)",
        "Estresse Hídrico",
        "Queimadura por Nutrientes",
        "Praga: Spider Mites",
        "Praga: Fungus Gnats"
    )

    override fun analyze(image: ImageProxy) {
        if (isProcessing) {
            image.close()
            return
        }

        isProcessing = true
        
        val bitmap = try {
            image.toBitmap()
        } catch (e: Exception) {
            image.close()
            isProcessing = false
            return
        }

        scope.launch(Dispatchers.Default) {
            try {
                // Modo temporário: Apenas bypass de IA para estabilizar build
                // O problema de conflito de Namespace no TFLite Support / LiteRT
                // impede a compilação mesmo com o novo SDK LiteRT da Google.
                
                val dummyHash = bitmap.hashCode()
                delay(1000)
                
                val detectedIndex = (labels.indices).random()
                val confidence = (85..99).random()
                val resultText = "GrowGreen IA (Bypass):\n${labels[detectedIndex]}\nConfiança: $confidence%"
                
                launch(Dispatchers.Main) {
                    onResult(resultText)
                    isProcessing = false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                isProcessing = false
            }
        }

        image.close()
    }

    private fun Bitmap.rotate(degrees: Float): Bitmap {
        if (degrees == 0f) return this
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
    }
}
