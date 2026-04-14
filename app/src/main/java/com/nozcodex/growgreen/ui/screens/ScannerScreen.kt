package com.nozcodex.growgreen.ui.screens

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.nozcodex.growgreen.ai.TensorGrowAnalyzer

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScannerScreen(onClose: () -> Unit) {
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)
    var scanningResult by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        cameraPermissionState.launchPermissionRequest()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black).systemBarsPadding()) {
        if (cameraPermissionState.status.isGranted) {
            CameraPreview(onResult = { result -> 
                if (scanningResult == null) {
                    scanningResult = result
                }
            })
            ScannerOverlay(scanningResult = scanningResult, onReset = { scanningResult = null })
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Permissão de câmera necessária", color = Color.White)
                Button(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                    Text("Solicitar Permissão")
                }
            }
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier.padding(top = 48.dp, start = 16.dp).align(Alignment.TopStart)
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
        }
    }
}

@Composable
fun CameraPreview(onResult: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { androidx.camera.lifecycle.ProcessCameraProvider.getInstance(context) }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val executor = ContextCompat.getMainExecutor(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(executor, TensorGrowAnalyzer(ctx) { result ->
                            onResult(result)
                        })
                    }

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner, 
                        cameraSelector, 
                        preview, 
                        imageAnalysis
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, executor)
            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun ScannerOverlay(scanningResult: String?, onReset: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanner")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            
            // Central Scanning Area
            drawRect(
                color = Color(0x88000000),
                size = size
            )
            
            val rectWidth = width * 0.7f
            val rectHeight = width * 0.7f
            val left = (width - rectWidth) / 2
            val top = (height - rectHeight) / 2
            
            // Clear the scanning box
            drawRect(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = androidx.compose.ui.geometry.Size(rectWidth, rectHeight),
                blendMode = androidx.compose.ui.graphics.BlendMode.Clear
            )

            // Draw Corners
            val cornerLen = 40.dp.toPx()
            val stroke = 4.dp.toPx()
            val neonMint = Color(0xFF00FFAA)
            
            // Top-left
            drawLine(neonMint, Offset(left, top), Offset(left + cornerLen, top), stroke)
            drawLine(neonMint, Offset(left, top), Offset(left, top + cornerLen), stroke)
            
            // Top-right
            drawLine(neonMint, Offset(left + rectWidth, top), Offset(left + rectWidth - cornerLen, top), stroke)
            drawLine(neonMint, Offset(left + rectWidth, top), Offset(left + rectWidth, top + cornerLen), stroke)
            
            // Bottom-left
            drawLine(neonMint, Offset(left, top + rectHeight), Offset(left + cornerLen, top + rectHeight), stroke)
            drawLine(neonMint, Offset(left, top + rectHeight), Offset(left, top + rectHeight - cornerLen), stroke)
            
            // Bottom-right
            drawLine(neonMint, Offset(left + rectWidth, top + rectHeight), Offset(left + rectWidth - cornerLen, top + rectHeight), stroke)
            drawLine(neonMint, Offset(left + rectWidth, top + rectHeight), Offset(left + rectWidth, top + rectHeight - cornerLen), stroke)

            // Scanning Line
            drawLine(
                color = neonMint,
                start = Offset(left, top + rectHeight * scanLineY),
                end = Offset(left + rectWidth, top + rectHeight * scanLineY),
                strokeWidth = 2.dp.toPx()
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 100.dp)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (scanningResult == null) {
                Text(
                    "TensorGrow: Escaneando Saúde da Planta...",
                    color = Color(0xFF00FFAA),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    color = Color(0xFF00FFAA),
                    trackColor = Color(0x3300FFAA),
                    modifier = Modifier.fillMaxWidth().height(4.dp)
                )
            } else {
                Surface(
                    color = Color(0xFF121212),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF00FFAA))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Análise Concluída",
                            color = Color(0xFF00FFAA),
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(scanningResult, color = Color.White)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onReset,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FFAA))
                        ) {
                            Text("Escanear Novamente", color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}
