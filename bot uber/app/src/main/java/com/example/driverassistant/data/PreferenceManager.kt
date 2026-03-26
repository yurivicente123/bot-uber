package com.example.driverassistant.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.driverassistant.logic.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

/**
 * Gerencia a persistência das configurações do usuário usando Jetpack DataStore.
 */
class PreferenceManager(private val context: Context) {

    companion object {
        val MIN_PRICE_PER_KM = doublePreferencesKey("min_price_per_km")
        val MIN_TOTAL_VALUE = doublePreferencesKey("min_total_value")
        val MIN_PASSENGER_RATING = doublePreferencesKey("min_passenger_rating")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .map { preferences ->
            UserPreferences(
                minPricePerKm = preferences[MIN_PRICE_PER_KM] ?: 1.5,
                minTotalValue = preferences[MIN_TOTAL_VALUE] ?: 10.0,
                minPassengerRating = preferences[MIN_PASSENGER_RATING] ?: 4.5
            )
        }

    suspend fun updateMinPrice(price: Double) {
        context.dataStore.edit { preferences ->
            preferences[MIN_PRICE_PER_KM] = price
        }
    }

    suspend fun updateMinTotal(value: Double) {
        context.dataStore.edit { preferences ->
            preferences[MIN_TOTAL_VALUE] = value
        }
    }

    suspend fun updateMinRating(rating: Double) {
        context.dataStore.edit { preferences ->
            preferences[MIN_PASSENGER_RATING] = rating
        }
    }
}
