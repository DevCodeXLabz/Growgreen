package com.nozcodex.growgreen.ai

import com.nozcodex.growgreen.data.LogEntity
import com.nozcodex.growgreen.data.LogType
import com.nozcodex.growgreen.data.PlantEntity
import com.nozcodex.growgreen.utils.GrowCalculators

object CanbinhaAnalyzer {

    data class Diagnostic(
        val title: String,
        val message: String,
        val severity: Severity = Severity.INFO
    )

    enum class Severity { INFO, WARNING, CRITICAL }

    /**
     * Analisa o estado atual de uma planta com base nos logs recentes e ambiente
     */
    fun analyze(
        plant: PlantEntity,
        recentLogs: List<LogEntity>,
        airTemp: Double,
        humidity: Double
    ): List<Diagnostic> {
        val diagnostics = mutableListOf<Diagnostic>()
        
        // 1. Análise de VPD (Vapor Pressure Deficit)
        val vpd = GrowCalculators.calculateVPD(airTemp, null, humidity)
        when {
            vpd < 0.4 -> diagnostics.add(Diagnostic("VPD Muito Baixo", "Risco de fungos e mofo (botrytis). Aumente a ventilação.", Severity.CRITICAL))
            vpd > 1.6 -> diagnostics.add(Diagnostic("VPD Muito Alto", "A planta está transpirando demais e fechando os estômatos. Aumente a umidade.", Severity.WARNING))
            vpd in 0.8..1.2 -> diagnostics.add(Diagnostic("VPD Perfeito", "A planta está em transpiração ideal para absorção de nutrientes.", Severity.INFO))
        }

        // 2. Análise de pH (Baseado no último log de rega ou PH)
        val lastWatering = recentLogs.firstOrNull { it.type == LogType.WATERING || it.type == LogType.PH_LEVEL }
        lastWatering?.let { log ->
            val ph = try { log.value1 ?: 0.0 } catch (e: Exception) { 0.0 }
            if (ph > 0.0) {
                when {
                    ph < 5.5 -> diagnostics.add(Diagnostic("pH Ácido", "Risco de bloqueio de Cálcio e Magnésio. Tente elevar para 6.0 - 6.5.", Severity.WARNING))
                    ph > 7.0 -> diagnostics.add(Diagnostic("pH Alcalino", "Risco de bloqueio de Ferro e Manganês. Tente baixar para 6.2 - 6.5.", Severity.WARNING))
                }
            }
        }

        // 3. Estágio de Vida
        if (plant.stage.contains("Floração", ignoreCase = true)) {
            diagnostics.add(Diagnostic("Fase Crítica", "Sua planta está na fase de floração. Atenção redobrada com umidade!", Severity.INFO))
        }

        return diagnostics
    }

    /**
     * Resposta da Canbinha (Persona)
     */
    fun getCanbinhaAdvice(diagnostics: List<Diagnostic>): String {
        if (diagnostics.isEmpty()) return "Oi! Por aqui tudo parece em ordem. Continue acompanhando seus logs!"
        
        val critical = diagnostics.filter { it.severity == Severity.CRITICAL }
        if (critical.isNotEmpty()) return "Atenção! Detectei um problema crítico: ${critical.first().message}"
        
        val warning = diagnostics.filter { it.severity == Severity.WARNING }
        if (warning.isNotEmpty()) return "Olá! Notei algo que pode melhorar: ${warning.first().message}"

        return "Tudo certo! ${diagnostics.first().message}"
    }
}
