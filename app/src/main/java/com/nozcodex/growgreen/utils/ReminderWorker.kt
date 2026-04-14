package com.nozcodex.growgreen.utils

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nozcodex.growgreen.data.AppDatabase
import com.nozcodex.growgreen.data.LogType
import com.nozcodex.growgreen.data.SecurityManager
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val securityManager = SecurityManager(applicationContext)
        val database = AppDatabase.getDatabase(applicationContext, securityManager.getPassphrase())
        val plantDao = database.plantDao()
        val logDao = database.logDao()
        val notificationHelper = NotificationHelper(applicationContext)

        try {
            val plants = plantDao.getAllPlants().first()
            val now = System.currentTimeMillis()

            plants.forEach { plant ->
                // 1. Checar Colheita Próxima (Menos de 7 dias)
                val daysLeft = HarvestPredictor.daysRemaining(plant)
                if (daysLeft in 1..7) {
                    notificationHelper.showNotification(
                        "Colheita Próxima!",
                        "A planta ${plant.name} está a $daysLeft dias da colheita estimada.",
                        plant.id.toInt() + 1000
                    )
                }

                // 2. Checar Alerta de Rega (Se não regou nas últimas 48h)
                val lastWatering = logDao.getLogsForPlant(plant.id).first()
                    .filter { it.type == LogType.WATERING }
                    .maxByOrNull { it.timestamp }

                val fortyEightHours = TimeUnit.HOURS.toMillis(48)
                if (lastWatering == null || (now - lastWatering.timestamp) > fortyEightHours) {
                    notificationHelper.showNotification(
                        "Hora de Regar?",
                        "Faz mais de 48h que ${plant.name} não recebe uma rega registrada.",
                        plant.id.toInt() + 2000
                    )
                }
            }
            return Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            return Result.retry()
        }
    }
}
