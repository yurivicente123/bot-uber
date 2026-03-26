package com.example.driverassistant.logic

import android.util.Log
import java.util.regex.Pattern

/**
 * Utilitário para extrair informações relevantes de textos capturados na tela.
 * Focado no padrão brasileiro (R$, km, estrelas).
 */
object TextParser {

    private val TAG = "TextParser"

    // Regex para Preço: "R$ 12,50", "12,50", etc.
    private val priceRegex = Pattern.compile("R\\$\\s?(\\d+[.,]\\d{2})|(\\d+[.,]\\d{2})")
    
    // Regex para Distância: "5,2 km", "5 km", etc.
    private val distanceRegex = Pattern.compile("(\\d+[.,]?\\d*)\\s?km")
    
    // Regex para Estrelas: "4.7", "4,8"
    private val ratingRegex = Pattern.compile("([3-5][.,]\\d)")

    fun parse(text: String): RideInfo {
        var price = 0.0
        var distance = 0.0
        var rating = 0.0

        // Extrai Preço
        val priceMatcher = priceRegex.matcher(text)
        if (priceMatcher.find()) {
            val rawPrice = priceMatcher.group(1) ?: priceMatcher.group(2)
            price = parseDouble(rawPrice)
        }

        // Extrai Distância
        val distanceMatcher = distanceRegex.matcher(text)
        if (distanceMatcher.find()) {
            distance = parseDouble(distanceMatcher.group(1))
        }

        // Extrai Avaliação
        val ratingMatcher = ratingRegex.matcher(text)
        if (ratingMatcher.find()) {
            rating = parseDouble(ratingMatcher.group(1))
        }

        return RideInfo(
            price = price,
            distanceKm = distance,
            passengerRating = rating,
            rawText = text
        )
    }

    /**
     * Converte strings formatadas (com vírgula ou ponto) para Double.
     */
    private fun parseDouble(value: String?): Double {
        if (value == null) return 0.0
        return try {
            value.replace(",", ".").toDouble()
        } catch (e: Exception) {
            0.0
        }
    }
}
