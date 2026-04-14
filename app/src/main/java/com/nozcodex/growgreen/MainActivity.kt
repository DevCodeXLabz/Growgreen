package com.nozcodex.growgreen

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.*
import com.nozcodex.growgreen.data.AppDatabase
import com.nozcodex.growgreen.data.SecurityManager
import com.nozcodex.growgreen.ui.navigation.GrowGreenNavGraph
import com.nozcodex.growgreen.ui.screens.ShadowModeUI
import com.nozcodex.growgreen.ui.theme.GrowGreenTheme
import com.nozcodex.growgreen.ui.viewmodels.EnvironmentViewModel
import com.nozcodex.growgreen.ui.viewmodels.ShadowViewModel
import com.nozcodex.growgreen.ui.viewmodels.ViewModelFactory
import com.nozcodex.growgreen.utils.ShakeDetector
import com.nozcodex.growgreen.utils.TelemetryWorker
import java.util.concurrent.TimeUnit

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val securityManager = SecurityManager(this)
        
        setContent {
            var neurofriendlyMode by remember { mutableStateOf(false) }
            var isAuthenticated by remember { mutableStateOf(false) }
            var isShadowMode by remember { mutableStateOf(false) }
            
            val shakeDetector = remember { 
                ShakeDetector(this) { isShadowMode = !isShadowMode } 
            }
            DisposableEffect(Unit) {
                shakeDetector.start()
                onDispose { shakeDetector.stop() }
            }
            
            GrowGreenTheme(neurofriendlyMode = neurofriendlyMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (isShadowMode) {
                        val database = remember { 
                            AppDatabase.getDatabase(this, securityManager.getPassphrase()) 
                        }
                        val factory = ViewModelFactory(database)
                        val shadowViewModel: ShadowViewModel = viewModel(factory = factory)
                        ShadowModeUI(shadowViewModel)
                    } else if (isAuthenticated) {
                        val database = remember { 
                            AppDatabase.getDatabase(this, securityManager.getPassphrase()) 
                        }
                        val navController = rememberNavController()
                        GrowGreenNavGraph(
                            navController = navController,
                            onNeuroToggle = { neurofriendlyMode = it },
                            neurofriendlyMode = neurofriendlyMode,
                            database = database
                        )
                    } else {
                        LaunchedAuthentication(
                            securityManager = securityManager,
                            onSuccess = { 
                                isAuthenticated = true 
                                scheduleTelemetryLogging()
                                scheduleReminders()
                            },
                            onError = { error ->
                                Toast.makeText(this@MainActivity, error, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }
    }

    private fun scheduleTelemetryLogging() {
        val telemetryRequest = PeriodicWorkRequestBuilder<TelemetryWorker>(1, TimeUnit.HOURS)
            .setConstraints(Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build())
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "TelemetryLogging",
            ExistingPeriodicWorkPolicy.KEEP,
            telemetryRequest
        )
    }

    private fun scheduleReminders() {
        val reminderRequest = PeriodicWorkRequestBuilder<com.nozcodex.growgreen.utils.ReminderWorker>(6, TimeUnit.HOURS)
            .setConstraints(Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build())
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "GrowReminders",
            ExistingPeriodicWorkPolicy.KEEP,
            reminderRequest
        )
    }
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
            securityManager.authenticate(
                activity = context,
                onSuccess = onSuccess,
                onError = onError
            )
        } else {
            onSuccess()
        }
    }
}
