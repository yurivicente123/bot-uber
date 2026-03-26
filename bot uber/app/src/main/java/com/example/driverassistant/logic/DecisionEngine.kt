package com.example.driverassistant.logic

import android.util.Log
import kotlin.math.roundToInt

/**
 * Motor de decisão que calcula o score da corrida.
 */
class DecisionEngine {

    // Configurações padrão (seriam carregadas das preferências do usuário futuramente)
    private var prefs = UserPreferences()

    fun updatePreferences(newPrefs: UserPreferences) {
        this.prefs = newPrefs
    }

    fun calculateScore(info: RideInfo): RideScore {
        if (info.price <= 0 || info.distanceKm <= 0) {
            return RideScore(0, 0.0, 0.0, "RED")
        }

        val pricePerKm = info.price / info.distanceKm
        // Estimativa simples: 2 min por km + tempo base (não temos a duração exata da tela sempre)
        val estimatedTimeHours = (info.distanceKm * 2 / 60.0) + 0.1
        val pricePerHour = info.price / estimatedTimeHours

        var scorePoints = 0

        // Critério R$/km (Peso 5)
        if (pricePerKm >= prefs.minPricePerKm) scorePoints += 5
        else if (pricePerKm >= prefs.minPricePerKm * 0.8) scorePoints += 3

        // Critério Valor Total (Peso 3)
        if (info.price >= prefs.minTotalValue) scorePoints += 3
        else if (info.price >= prefs.minTotalValue * 0.6) scorePoints += 1

        // Critério Avaliação (Peso 2)
        if (info.passengerRating >= prefs.minPassengerRating) scorePoints += 2
        else if (info.passengerRating >= 4.0) scorePoints += 1

        val finalScore = scorePoints.coerceIn(0, 10)
        
        val color = when {
            finalScore >= 7 -> "GREEN"
            finalScore >= 4 -> "YELLOW"
            else -> "RED"
        }

        return RideScore(
            score = finalScore,
            pricePerKm = pricePerKm,
            pricePerHour = pricePerHour,
            recommendationColor = color
        )
    }
}
