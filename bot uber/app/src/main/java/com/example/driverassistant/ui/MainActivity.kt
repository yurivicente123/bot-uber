package com.example.driverassistant.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material.*
import com.example.driverassistant.ui.theme.DriverAssistantTheme

    override fun onResume() {
        super.onResume()
        // Atualiza o status das permissões no ViewModel toda vez que o app voltar ao primeiro plano
        (findViewById<android.view.View>(android.R.id.content).tag as? MainViewModel)?.updatePermissionStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val viewModel = androidx.lifecycle.ViewModelProvider(this).get(MainViewModel::class.java)
        // Guardando o viewmodel de forma simples para o onResume (ou usar CompositionLocal)
        findViewById<android.view.View>(android.R.id.content).tag = viewModel

        viewModel.updatePermissionStatus()

        setContent {
            DriverAssistantTheme {
                MainScreen(viewModel)
            }
        }
    }

    private fun checkPermissions() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }
        
        if (!isAccessibilityServiceEnabled()) {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            startActivity(intent)
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expectedComponentName = android.content.ComponentName(this, com.example.driverassistant.service.DriverAssistantService::class.java)
        val enabledServices = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        return enabledServices?.contains(expectedComponentName.flattenToString()) == true
    }
}
