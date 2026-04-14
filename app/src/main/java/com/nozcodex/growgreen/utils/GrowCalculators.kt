package com.nozcodex.growgreen.utils

import kotlin.math.exp

object GrowCalculators {

    /**
     * Calcula o Vapor Pressure Deficit (VPD) em kPa
     * @param airTemp Temperatura do ar em °C
     * @param leafTemp Temperatura da folha em °C (se nula, assume airTemp - 2)
     * @param relativeHumidity Umidade relativa (0-100)
     */
    fun calculateVPD(airTemp: Double, leafTemp: Double? = null, relativeHumidity: Double): Double {
        val tl = leafTemp ?: (airTemp - 2.0)
        val rh = relativeHumidity / 100.0
        
        // SVP (Saturation Vapor Pressure) = 0.61078 * exp((17.27 * T) / (T + 237.3))
        val svpLeaf = 0.61078 * exp((17.27 * tl) / (tl + 237.3))
        val svpAir = 0.61078 * exp((17.27 * airTemp) / (airTemp + 237.3))
        val avp = svpAir * rh
        return svpLeaf - avp
    }

    /**
     * Converte Lux para PPFD (Photosynthetic Photon Flux Density) estimado
     */
    fun estimatePPFD(lux: Double, lightType: String): Double {
        val factor = when (lightType.uppercase()) {
            "LED_FULL_SPECTRUM" -> 0.015
            "LED_WARM" -> 0.014
            "HPS" -> 0.013
            "SUN" -> 0.018
            else -> 0.014
        }
        return lux * factor
    }

    /**
     * Calcula o Daily Light Integral (DLI)
     */
    fun calculateDLI(ppfd: Double, hoursPerDay: Double): Double {
        return (ppfd * hoursPerDay * 3600) / 1_000_000
    }

    /**
     * Calcula o volume do GrowBox em metros cúbicos (m3)
     */
    fun calculateVolume(w: Float, l: Float, h: Float): Float {
        return (w / 100) * (l / 100) * (h / 100)
    }

    /**
     * Recomenda a vazão de exaustão ideal (m3/h)
     * Regra geral: Trocar o ar do grow 30 a 60 vezes por hora
     */
    fun recommendedExhaust(volume: Float): Pair<Int, Int> {
        val min = (volume * 30).toInt()
        val max = (volume * 60).toInt()
        return Pair(min, max)
    }

    /**
     * Recomenda a potência de luz (Watts LED Real) por área (m2)
     * Regra geral: 300W a 500W por m2 para floração densa
     */
    fun recommendedLight(area: Float): Pair<Int, Int> {
        val min = (area * 300).toInt()
        val max = (area * 500).toInt()
        return Pair(min, max)
    }

    /**
     * Estimativa de sementes recomendadas por área
     */
    fun recommendedSeeds(area: Float, strainType: String): Int {
        return when (strainType.lowercase()) {
            "automatica" -> (area * 9).toInt().coerceAtLeast(1) // SOG (Sea of Green)
            else -> (area * 4).toInt().coerceAtLeast(1) // Plantas regulares/feminizadas com amarras
        }
    }

    /**
     * Planejador de Ciclo Infinito
     * @param currentStage Estágio atual da planta
     * @param totalFloweringWeeks Semanas totais de floração da strain
     * @return Dias para iniciar a próxima germinação
     */
    fun daysUntilNextGermination(currentStage: String, currentWeekInStage: Int, totalFloweringWeeks: Int): Int {
        if (currentStage.lowercase() != "floraçao" && currentStage.lowercase() != "floração") return -1
        
        // Regra de Ouro: Germinar 4 semanas antes da colheita estimada
        val weeksRemaining = totalFloweringWeeks - currentWeekInStage
        val targetWeekToStart = 4
        
        return if (weeksRemaining > targetWeekToStart) {
            (weeksRemaining - targetWeekToStart) * 7
        } else 0 // Já deveria ter começado ou hora de começar
    }

    /**
     * Estimativa de esgotamento de estoque medicinal
     * @param yieldGrams Gramas totais colhidas
     * @param dailyDoseGrams Dose diária em gramas
     * @return Dias de autossuficiência
     */
    fun stockDepletionDays(yieldGrams: Float, dailyDoseGrams: Float): Int {
        if (dailyDoseGrams <= 0) return 365
        return (yieldGrams / dailyDoseGrams).toInt()
    }
}
