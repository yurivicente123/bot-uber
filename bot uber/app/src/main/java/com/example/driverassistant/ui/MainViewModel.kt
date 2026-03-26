package com.example.driverassistant.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.driverassistant.data.*
import com.example.driverassistant.logic.UserPreferences
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: RideRepository
    private val preferenceManager = PreferenceManager(application)
    
    val allRides: LiveData<List<RideEntity>>
    val userPreferences: LiveData<UserPreferences> = preferenceManager.userPreferencesFlow.asLiveData()

    // Status de Permissões
    private val _isOverlayPermissionGranted = MutableLiveData(false)
    val isOverlayPermissionGranted: LiveData<Boolean> = _isOverlayPermissionGranted

    private val _isAccessibilityPermissionGranted = MutableLiveData(false)
    val isAccessibilityPermissionGranted: LiveData<Boolean> = _isAccessibilityPermissionGranted

    init {
        val rideDao = AppDatabase.getDatabase(application).rideDao()
        repository = RideRepository(rideDao)
        allRides = repository.allRides.asLiveData()
    }

    fun updatePermissionStatus() {
        _isOverlayPermissionGranted.value = android.provider.Settings.canDrawOverlays(getApplication())
        _isAccessibilityPermissionGranted.value = isAccessibilityServiceEnabled()
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val application = getApplication<Application>()
        val expectedComponentName = android.content.ComponentName(application, com.example.driverassistant.service.DriverAssistantService::class.java)
        val enabledServices = android.provider.Settings.Secure.getString(application.contentResolver, android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        return enabledServices?.contains(expectedComponentName.flattenToString()) == true
    }

    fun simulateRide() {
        val application = getApplication<Application>()
        val intent = android.content.Intent("com.example.driverassistant.SIMULATE_RIDE")
        intent.setPackage(application.packageName)
        intent.putExtra("price", (10..40).random().toDouble())
        intent.putExtra("distance", (2..15).random().toDouble())
        intent.putExtra("rating", (40..50).random().toDouble() / 10.0)
        application.startService(intent)
    }

    fun updateMinPrice(value: Double) = viewModelScope.launch {
        preferenceManager.updateMinPrice(value)
    }

    fun updateMinTotal(value: Double) = viewModelScope.launch {
        preferenceManager.updateMinTotal(value)
    }

    fun updateMinRating(value: Double) = viewModelScope.launch {
        preferenceManager.updateMinRating(value)
    }
}
