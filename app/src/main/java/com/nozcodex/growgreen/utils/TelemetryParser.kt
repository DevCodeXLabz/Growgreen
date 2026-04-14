package com.nozcodex.growgreen.utils

import kotlin.math.exp

object TelemetryParser {
    
    data class TelemetryData(
        val temp: Float,
        val hum: Float,
        val vpd: Float
    )

    /**
     * Parses a string like "T:25.5,H:60.0"
     */
    fun parse(raw: String): TelemetryData? {
        return try {
            val parts = raw.split(",")
            var t: Float? = null
            var h: Float? = null
            
            parts.forEach { part ->
                if (part.startsWith("T:")) t = part.substring(2).toFloat()
                if (part.startsWith("H:")) h = part.substring(2).toFloat()
            }
            
            if (t != null && h != null) {
                val temp = t as Float
                val hum = h as Float
                TelemetryData(temp, hum, calculateVpd(temp, hum))
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private fun calculateVpd(temp: Float, hum: Float): Float {
        // Simplified VPD calculation
        val svp = 0.61078 * exp(17.27 * temp / (temp + 237.3))
        val avp = svp * (hum / 100.0)
        return (svp - avp).toFloat()
    }
}
