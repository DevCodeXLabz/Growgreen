package com.nozcodex.growgreen.utils

import com.nozcodex.growgreen.data.EnvironmentEntity
import com.nozcodex.growgreen.data.StrainEntity

object GrowLogic {
    // Regra: ~4 plantas por m² para eficiência medicinal. 
    fun suggestPlantDensity(env: EnvironmentEntity, strain: StrainEntity): Int {
        val areaM2 = (env.width * env.length) / 10000f
        val baseCapacity = (areaM2 * 4).toInt() 
        
        // Ajuste por altura da strain
        val heightFactor = when {
            strain.avgHeightCm > 120f -> 0.5f 
            strain.avgHeightCm < 60f -> 1.5f  
            else -> 1.0f
        }
        
        // Ajuste por potência de luz (W) - Mínimo de 200W/m2 para qualidade
        val lightFactor = if (env.lightPower < (areaM2 * 200)) 0.7f else 1.0f
        
        return (baseCapacity * heightFactor * lightFactor).toInt().coerceAtLeast(1)
    }
}
