package com.example.driverassistant.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rides")
data class RideEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val price: Double,
    val distanceKm: Double,
    val score: Int,
    val timestamp: Long = System.currentTimeMillis()
)
