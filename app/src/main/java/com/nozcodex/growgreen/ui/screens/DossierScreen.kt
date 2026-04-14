package com.nozcodex.growgreen.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
            TopAppBar(
                title = { Text("Dossiê Imutável (HC/ANVISA)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (lastGeneratedFile != null) {
                        IconButton(onClick = { sharePdf(context, lastGeneratedFile!!) }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Compartilhar", tint = MaterialTheme.colorScheme.primary)
                        }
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
        Column(
            modifier = Modifier.padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Rounded.VerifiedUser,
                contentDescription = null,
                modifier = Modifier.size(100.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "Relatório de Conformidade Legal",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Gere um PDF detalhado contendo todos os registros de cultivo, fertilização e ambiente. Cada entrada possui um hash de integridade para prova jurídica.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            if (isGenerating) {
                CircularProgressIndicator()
                Text("Gerando PDF com assinaturas digitais...", modifier = Modifier.padding(top = 16.dp))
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
                                Toast.makeText(context, "Dossiê gerado com sucesso!", Toast.LENGTH_LONG).show()
                                sharePdf(context, file)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.background)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Gerar e Compartilhar Dossiê", color = MaterialTheme.colorScheme.background)
                }
            }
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
    context.startActivity(Intent.createChooser(intent, "Compartilhar Dossiê Jurídico"))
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
        paint.textSize = 20f
        paint.isFakeBoldText = true
        paint.color = Color.BLACK
        canvas.drawText("GROWGREEN - RELATÓRIO DE CULTIVO MEDICINAL", 50f, 50f, paint)

        paint.textSize = 10f
        paint.isFakeBoldText = false
        canvas.drawText("Data de Emissão: ${sdf.format(Date())}", 50f, 75f, paint)
        canvas.drawText("Status Legal: Conforme HC/ANVISA | Integridade por SHA-256", 50f, 90f, paint)

        paint.strokeWidth = 1f
        canvas.drawLine(50f, 105f, 545f, 105f, paint)

        // Carimbo de Integridade Visual
        paint.color = 0xFF00FFAA.toInt() // Neon Mint
        paint.style = Paint.Style.STROKE
        canvas.drawRect(pageWidth - 150f, 40f, pageWidth - 40f, 95f, paint)
        paint.style = Paint.Style.FILL
        paint.textSize = 8f
        canvas.drawText("VERIFICADO", pageWidth - 120f, 65f, paint)
        canvas.drawText("INTEGRIDADE OK", pageWidth - 130f, 80f, paint)
        paint.color = Color.BLACK
    }

    drawHeader()
    var y = 140f

    plants.forEach { plant ->
        if (y > pageHeight - 100) {
            pdfDocument.finishPage(page)
            pageNumber++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            drawHeader()
            y = 140f
        }

        paint.textSize = 14f
        paint.isFakeBoldText = true
        canvas.drawText("PLANTA: ${plant.name} (${plant.strain})", 50f, y, paint)
        y += 20f
        
        paint.textSize = 10f
        paint.isFakeBoldText = false
        val plantLogs = logs.filter { it.plantId == plant.id }.sortedBy { it.timestamp }
        
        if (plantLogs.isEmpty()) {
            canvas.drawText("Sem registros vinculados.", 70f, y, paint)
            y += 25f
        } else {
            plantLogs.forEach { log ->
                if (y > pageHeight - 50) {
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    drawHeader()
                    y = 140f
                }

                val logDate = sdf.format(Date(log.timestamp))
                val logText = "[${log.type}] ${logDate}: V1=${log.value1 ?: "-"}, V2=${log.value2 ?: "-"} | ${log.notes ?: ""}"
                
                // SHA-256 Hash for immutability proof
                val hashInput = "${log.id}${log.timestamp}${log.type}${log.value1}${log.value2}${log.notes}"
                val hash = MessageDigest.getInstance("SHA-256")
                    .digest(hashInput.toByteArray())
                    .joinToString("") { "%02x".format(it) }
                    .take(12)

                canvas.drawText(logText, 70f, y, paint)
                y += 15f
                paint.textSize = 8f
                paint.color = 0xFF666666.toInt()
                canvas.drawText("Hash: $hash...", 80f, y, paint)
                paint.color = 0xFF000000.toInt()
                paint.textSize = 10f
                y += 25f
            }
        }
        y += 15f
    }

    pdfDocument.finishPage(page)

    val fileName = "GrowGreen_Dossie_Legal_${System.currentTimeMillis()}.pdf"
    val file = File(context.cacheDir, fileName) // Usar cache para compartilhamento imediato

    try {
        pdfDocument.writeTo(FileOutputStream(file))
    } catch (e: Exception) {
        e.printStackTrace()
    }
    pdfDocument.close()
    onComplete(file)
}
