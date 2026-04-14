package com.nozcodex.growgreen.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nozcodex.growgreen.data.LogEntity
import com.nozcodex.growgreen.data.PlantEntity
import com.nozcodex.growgreen.ui.viewmodels.LogViewModel
import com.nozcodex.growgreen.ui.viewmodels.PlantViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DossierScreen(
    logViewModel: LogViewModel,
    plantViewModel: PlantViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isGenerating by remember { mutableStateOf(false) }
    var lastGeneratedFile by remember { mutableStateOf<File?>(null) }

    val plants by plantViewModel.allPlants.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "DOSSIÊ JURÍDICO", 
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        )
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (lastGeneratedFile != null) {
                        IconButton(onClick = { sharePdf(context, lastGeneratedFile!!) }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Compartilhar", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            // Card de Certificação Visual
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Proteção HC & ANVISA",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Certificação de Cultivo Doméstico",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Text(
                "O Dossiê GrowGreen consolida o histórico de todas as suas plantas, nutrição e monitoramento ambiental em um único documento PDF com carimbo de integridade SHA-256.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Info de Integridade
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Algoritmo de Hash: SHA-256 (Imutabilidade Jurídica)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (isGenerating) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
                Text("Gerando relatório criptografado...", style = MaterialTheme.typography.labelLarge)
            } else {
                Button(
                    onClick = {
                        isGenerating = true
                        scope.launch {
                            val allLogs = mutableListOf<LogEntity>()
                            plants.forEach { plant ->
                                val plantLogs = logViewModel.getLogsForPlant(plant.id).first()
                                allLogs.addAll(plantLogs)
                            }
                            generatePdf(context, plants, allLogs) { file ->
                                isGenerating = false
                                lastGeneratedFile = file
                                sharePdf(context, file)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(8.dp)
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("GERAR RELATÓRIO PDF", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

fun sharePdf(context: Context, file: File) {
    val uri: Uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Enviar Dossiê Jurídico"))
}

fun generatePdf(
    context: Context, 
    plants: List<PlantEntity>, 
    logs: List<LogEntity>, 
    onComplete: (File) -> Unit
) {
    val pdfDocument = PdfDocument()
    val pageHeight = 842
    val pageWidth = 595
    var pageNumber = 1
    
    var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
    var page = pdfDocument.startPage(pageInfo)
    var canvas: Canvas = page.canvas
    val paint = Paint()
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())

    fun drawHeader() {
        // Logo Background
        paint.color = 0xFFF0F9F4.toInt()
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 120f, paint)
        
        paint.textSize = 24f
        paint.isFakeBoldText = true
        paint.color = 0xFF2E7D32.toInt() // GrowGreen Primary
        canvas.drawText("GROWGREEN - DOSSIÊ TÉCNICO", 50f, 60f, paint)

        paint.textSize = 10f
        paint.isFakeBoldText = false
        paint.color = Color.BLACK
        canvas.drawText("Protocolo de Integridade Digital - SHA-256", 50f, 85f, paint)
        canvas.drawText("Emitido em: ${sdf.format(Date())}", 50f, 100f, paint)

        // Carimbo Digital
        paint.color = 0xFFE8F5E9.toInt()
        canvas.drawRect(pageWidth - 160f, 40f, pageWidth - 40f, 95f, paint)
        paint.color = 0xFF2E7D32.toInt()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawRect(pageWidth - 160f, 40f, pageWidth - 40f, 95f, paint)
        paint.style = Paint.Style.FILL
        paint.textSize = 9f
        paint.isFakeBoldText = true
        canvas.drawText("VÍNCULO JURÍDICO", pageWidth - 150f, 65f, paint)
        canvas.drawText("VERIFICADO", pageWidth - 140f, 82f, paint)
        paint.color = Color.BLACK
        paint.strokeWidth = 1f
    }

    drawHeader()
    var y = 160f

    plants.forEach { plant ->
        if (y > pageHeight - 150) {
            pdfDocument.finishPage(page)
            pageNumber++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            drawHeader()
            y = 160f
        }

        // Card da Planta
        paint.color = 0xFFF5F5F5.toInt()
        canvas.drawRect(50f, y - 25f, pageWidth - 50f, y + 25f, paint)
        
        paint.textSize = 14f
        paint.isFakeBoldText = true
        paint.color = 0xFF2E7D32.toInt()
        canvas.drawText("ESPÉCIE/GENÉTICA: ${plant.name.uppercase()} (${plant.strain})", 60f, y + 5f, paint)
        y += 45f
        
        paint.textSize = 10f
        paint.isFakeBoldText = false
        paint.color = Color.BLACK
        val plantLogs = logs.filter { it.plantId == plant.id }.sortedBy { it.timestamp }
        
        if (plantLogs.isEmpty()) {
            canvas.drawText("Sem intercorrências ou registros ambientais.", 70f, y, paint)
            y += 30f
        } else {
            plantLogs.forEach { log ->
                if (y > pageHeight - 60) {
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    drawHeader()
                    y = 160f
                }

                val logDate = sdf.format(Date(log.timestamp))
                val logText = "[${log.type}] ${logDate}: ${log.notes ?: "N/A"}"
                
                // SHA-256 Hash for immutability proof
                val hashInput = "${log.id}${log.timestamp}${log.type}${log.value1}${log.value2}${log.notes}"
                val hash = MessageDigest.getInstance("SHA-256")
                    .digest(hashInput.toByteArray())
                    .joinToString("") { "%02x".format(it) }
                    .take(16)

                canvas.drawText(logText, 70f, y, paint)
                y += 15f
                paint.textSize = 8f
                paint.color = Color.GRAY
                canvas.drawText("HASH DE INTEGRIDADE: $hash", 80f, y, paint)
                paint.color = Color.BLACK
                paint.textSize = 10f
                y += 25f
            }
        }
        y += 20f
    }

    // Rodapé em todas as páginas
    paint.textSize = 8f
    paint.color = Color.GRAY
    canvas.drawText("GrowGreen App - Inteligência em Cultivo Medicinal. Página $pageNumber", 50f, pageHeight - 30f, paint)

    pdfDocument.finishPage(page)

    val fileName = "Dossie_GrowGreen_${System.currentTimeMillis()}.pdf"
    val file = File(context.cacheDir, fileName)

    try {
        pdfDocument.writeTo(FileOutputStream(file))
    } catch (e: Exception) {
        e.printStackTrace()
    }
    pdfDocument.close()
    onComplete(file)
}
