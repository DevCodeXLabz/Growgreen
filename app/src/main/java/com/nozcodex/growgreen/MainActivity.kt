package com.nozcodex.growgreen

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.*
import com.nozcodex.growgreen.data.AppDatabase
import com.nozcodex.growgreen.data.SecurityManager
import com.nozcodex.growgreen.data.AppPreferences
import com.nozcodex.growgreen.ui.navigation.GrowGreenNavGraph
import com.nozcodex.growgreen.ui.screens.ShadowModeUI
import com.nozcodex.growgreen.ui.screens.PinEntryScreen
import com.nozcodex.growgreen.ui.theme.GrowGreenTheme
import com.nozcodex.growgreen.ui.viewmodels.ShadowViewModel
import com.nozcodex.growgreen.ui.viewmodels.ViewModelFactory
import com.nozcodex.growgreen.utils.ShakeDetector
import com.nozcodex.growgreen.utils.TelemetryWorker
import java.util.concurrent.TimeUnit
import androidx.activity.compose.BackHandler

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        android.util.Log.d("GROWGREEN_DEBUG", "ON_CREATE_STARTED")
        enableEdgeToEdge()
        
        val securityManager = try { SecurityManager(this) } catch (e: Exception) { null }
        val appPreferences = try { AppPreferences(this) } catch (e: Exception) { null }
        
        setContent {
            if (securityManager == null || appPreferences == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text("Erro de Segurança: Hardware inacessível. Reinicie o dispositivo.", color = Color.Red, modifier = Modifier.padding(32.dp))
                }
                return@setContent
            }
            
            var neurofriendlyMode by remember { mutableStateOf(false) }
            var isAuthenticated by remember { mutableStateOf(false) }
            var isShadowMode by remember { mutableStateOf(false) }
            var authError by remember { mutableStateOf<String?>(null) }
            var showDisclaimer by remember { mutableStateOf(!appPreferences!!.hasSeenDisclaimer) }
            
            // Detector de agitação por 1 segundo
            val shakeDetector = remember { 
                ShakeDetector(this) { isShadowMode = !isShadowMode } 
            }
            DisposableEffect(Unit) {
                shakeDetector.start()
                onDispose { shakeDetector.stop() }
            }
            
            GrowGreenTheme(neurofriendlyMode = neurofriendlyMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (showDisclaimer) {
                        LegalDisclaimerScreen(onAccept = {
                            appPreferences.hasSeenDisclaimer = true
                            showDisclaimer = false
                        })
                    } else if (isShadowMode) {
                        val database = remember { 
                            AppDatabase.getDatabase(this, securityManager.getPassphrase()) 
                        }
                        val factory = ViewModelFactory(database)
                        val shadowViewModel: ShadowViewModel = viewModel(factory = factory)
                        ShadowModeUI(
                            viewModel = shadowViewModel,
                            onBackToRealMode = { isShadowMode = false }
                        )
                    } else if (isAuthenticated) {
                        val database = remember { 
                            AppDatabase.getDatabase(this, securityManager.getPassphrase()) 
                        }
                        val navController = rememberNavController()
                        
                        BackHandler(enabled = true) {
                            if (navController.previousBackStackEntry != null) {
                                navController.popBackStack()
                            } else {
                                moveTaskToBack(true)
                            }
                        }

                        GrowGreenNavGraph(
                            navController = navController,
                            onNeuroToggle = { neurofriendlyMode = it },
                            neurofriendlyMode = neurofriendlyMode,
                            database = database
                        )
                    } else {
                        AuthGate(
                            appPreferences = appPreferences,
                            securityManager = securityManager,
                            onAuthenticated = { 
                                isAuthenticated = true 
                                scheduleWorkers()
                            },
                            onError = { authError = it },
                            errorMessage = authError
                        )
                    }
                }
            }
        }
    }

    private fun scheduleWorkers() {
        scheduleTelemetryLogging()
        scheduleReminders()
    }

    private fun scheduleTelemetryLogging() {
        val telemetryRequest = PeriodicWorkRequestBuilder<TelemetryWorker>(1, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "TelemetryLogging", ExistingPeriodicWorkPolicy.KEEP, telemetryRequest
        )
    }

    private fun scheduleReminders() {
        val reminderRequest = PeriodicWorkRequestBuilder<com.nozcodex.growgreen.utils.ReminderWorker>(6, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "GrowReminders", ExistingPeriodicWorkPolicy.KEEP, reminderRequest
        )
    }
}

@Composable
fun AuthGate(
    appPreferences: AppPreferences,
    securityManager: SecurityManager,
    onAuthenticated: () -> Unit,
    onError: (String) -> Unit,
    errorMessage: String?
) {
    val userPin = appPreferences.userPin
    val isBiometricAvailable = securityManager.canAuthenticate()
    var showPinEntry by remember { mutableStateOf(userPin != null && !isBiometricAvailable) }

    if (userPin == null) {
        PinEntryScreen(
            onPinConfirmed = { 
                appPreferences.userPin = it
                onAuthenticated()
            },
            onBiometricClick = { },
            isBiometricAvailable = false,
            errorMessage = "Configure seu PIN de acesso."
        )
    } else {
        if (showPinEntry) {
            PinEntryScreen(
                onPinConfirmed = { enteredPin ->
                    if (enteredPin == userPin) onAuthenticated() else onError("PIN incorreto!")
                },
                onBiometricClick = { showPinEntry = false },
                isBiometricAvailable = isBiometricAvailable,
                errorMessage = errorMessage
            )
        } else {
            LaunchedAuthentication(
                securityManager = securityManager,
                onSuccess = onAuthenticated,
                onError = { 
                    onError(it)
                    showPinEntry = true 
                }
            )
        }
    }
}

@Composable
fun LegalDisclaimerScreen(onAccept: () -> Unit) {
    AlertDialog(
        onDismissRequest = { },
        title = { Text("Uso Medicinal & Responsabilidade") },
        text = {
            Text(
                "O GrowGreen é um assistente técnico para gestão de cultivos. " +
                "Nós não incentivamos atividades ilegais. Todo o conteúdo gerado é de responsabilidade do usuário.\n\n" +
                "As orientações da Canbinha são baseadas em parâmetros científicos e não substituem o acompanhamento de especialistas."
            )
        },
        confirmButton = {
            Button(onClick = onAccept) { Text("Concordo e Entendo") }
        }
    )
}

@Composable
fun LaunchedAuthentication(
    securityManager: SecurityManager,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current as FragmentActivity
    LaunchedEffect(Unit) {
        if (securityManager.canAuthenticate()) {
            securityManager.authenticate(activity = context, onSuccess = onSuccess, onError = onError)
        } else {
            onSuccess()
        }
    }
}
