package com.nozcodex.growgreen.utils

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.nozcodex.growgreen.data.AppDatabase
import com.nozcodex.growgreen.data.LogEntity
import com.nozcodex.growgreen.data.LogType
import com.nozcodex.growgreen.data.SecurityManager
import kotlinx.coroutines.flow.first

class TelemetryWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val securityManager = SecurityManager(applicationContext)
        val database = AppDatabase.getDatabase(applicationContext, securityManager.getPassphrase())
        val envDao = database.environmentDao()
        val plantDao = database.plantDao()
        val logDao = database.logDao()

        return try {
            val environments = envDao.getAllEnvironments().first()
            
            environments.forEach { env ->
                // Só loga se houver dados de telemetria recentes (últimos 30 minutos)
                val isRecent = env.lastUpdate?.let { 
                    System.currentTimeMillis() - it < 30 * 60 * 1000 
                } ?: false

                if (isRecent && env.currentTemp != null && env.currentHum != null) {
                    val plants = plantDao.getPlantsByEnvironment(env.id).first()
                    
                    plants.forEach { plant ->
                        val log = LogEntity(
                            plantId = plant.id,
                            type = LogType.ENVIRONMENT,
                            value1 = env.currentTemp.toDouble(),
                            value2 = env.currentHum.toDouble(),
                            notes = "Auto-log via IoT (VPD: %.2f kPa)".format(env.currentVpd ?: 0f)
                        )
                        logDao.insertLog(log)
                    }
                }
            }
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
