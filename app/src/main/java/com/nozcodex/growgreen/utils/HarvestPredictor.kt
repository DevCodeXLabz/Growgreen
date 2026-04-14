package com.nozcodex.growgreen.utils

import com.nozcodex.growgreen.data.PlantEntity
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit

object HarvestPredictor {

    /**
     * Calcula a data estimada de colheita baseada no estágio atual,
     * data de plantio e semanas de floração da strain.
     */
    fun predictHarvestDate(plant: PlantEntity): Date {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = plant.plantingDate

        return when (plant.stage.lowercase()) {
            "seedling" -> {
                // Estimativa: 3 semanas veg + flowerWeeks
                calendar.add(Calendar.WEEK_OF_YEAR, 3 + (plant.flowerWeeks ?: 8))
                calendar.time
            }
            "vegetative" -> {
                // Estimativa: Assume que falta 1 semana de veg + flowerWeeks
                calendar.add(Calendar.WEEK_OF_YEAR, 1 + (plant.flowerWeeks ?: 8))
                calendar.time
            }
            "flowering" -> {
                // Se já está em floração, a data de plantio não é o melhor marcador,
                // mas para simplificar o MVP, usamos a data de plantio + total estimado
                calendar.add(Calendar.WEEK_OF_YEAR, 4 + (plant.flowerWeeks ?: 8))
                calendar.time
            }
            else -> {
                calendar.add(Calendar.WEEK_OF_YEAR, 12) // Default 3 meses
                calendar.time
            }
        }
    }

    /**
     * Retorna a porcentagem de progresso do cultivo (0 a 100)
     */
    fun calculateProgress(plant: PlantEntity): Float {
        val now = System.currentTimeMillis()
        val start = plant.plantingDate
        val end = predictHarvestDate(plant).time
        
        val total = end - start
        val elapsed = now - start
        
        if (total <= 0) return 100f
        val progress = (elapsed.toFloat() / total.toFloat()) * 100f
        return progress.coerceIn(0f, 100f)
    }

    /**
     * Retorna quantos dias faltam para a colheita
     */
    fun daysRemaining(plant: PlantEntity): Int {
        val end = predictHarvestDate(plant).time
        val diff = end - System.currentTimeMillis()
        return if (diff > 0) {
            TimeUnit.MILLISECONDS.toDays(diff).toInt()
        } else {
            0
        }
    }
}
