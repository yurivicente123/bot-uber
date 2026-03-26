package com.example.driverassistant.data

import kotlinx.coroutines.flow.Flow

class RideRepository(private val rideDao: RideDao) {
    val allRides: Flow<List<RideEntity>> = rideDao.getAllRides()

    suspend fun insert(ride: RideEntity) {
        rideDao.insertRide(ride)
    }
}
