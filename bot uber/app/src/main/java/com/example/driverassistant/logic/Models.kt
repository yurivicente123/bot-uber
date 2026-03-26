package com.example.driverassistant.logic

/**
 * Representa os dados extraídos de uma corrida da tela.
 */
data class RideInfo(
    val price: Double = 0.0,
    val distanceKm: Double = 0.0,
    val durationMinutes: Int = 0,
    val passengerRating: Double = 0.0,
    val rawText: String = ""
)

/**
 * Resultado da análise do motor de decisão.
 */
data class RideScore(
    val score: Int, // 0 a 10
    val pricePerKm: Double,
    val pricePerHour: Double,
    val recommendationColor: String // "GREEN", "YELLOW", "RED"
)

/**
 * Configurações definidas pelo usuário no app.
 */
data class UserPreferences(
    val minPricePerKm: Double = 1.50,
    val minTotalValue: Double = 10.0,
    val minPassengerRating: Double = 4.5
)
