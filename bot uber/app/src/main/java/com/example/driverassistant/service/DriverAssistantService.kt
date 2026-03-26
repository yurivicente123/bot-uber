package com.example.driverassistant.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log
import com.example.driverassistant.logic.TextParser
import com.example.driverassistant.logic.DecisionEngine
import com.example.driverassistant.logic.RideInfo
import com.example.driverassistant.data.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Serviço de Acessibilidade que monitora a tela do motorista.
 * Captura dados de corridas e exibe o overlay com a análise.
 */
class DriverAssistantService : AccessibilityService() {

    private val TAG = "DriverAssistantService"
    private lateinit var overlayManager: OverlayManager
    private val decisionEngine = DecisionEngine()
    private lateinit var repository: RideRepository
    private lateinit var preferenceManager: PreferenceManager
    private val serviceScope = CoroutineScope(Dispatchers.IO)

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "Serviço Conectado")
        overlayManager = OverlayManager(this)
        preferenceManager = PreferenceManager(this)
        
        val rideDao = AppDatabase.getDatabase(this).rideDao()
        repository = RideRepository(rideDao)

        // Observa mudanças nas preferências
        serviceScope.launch {
            preferenceManager.userPreferencesFlow.collect { prefs ->
                Log.d(TAG, "Preferências atualizadas: $prefs")
                decisionEngine.updatePreferences(prefs)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "com.example.driverassistant.SIMULATE_RIDE") {
            val price = intent.getDoubleExtra("price", 25.0)
            val distance = intent.getDoubleExtra("distance", 10.0)
            val rating = intent.getDoubleExtra("rating", 4.8)
            
            val rideInfo = RideInfo(price, distance, rating, "SIMULATION")
            val score = decisionEngine.calculateScore(rideInfo)
            overlayManager.showRideAnalysis(rideInfo, score)
            
            serviceScope.launch {
                repository.insert(RideEntity(price = price, distanceKm = distance, score = score.score))
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        // Filtragem por Pacote (Uber, 99, inDrive)
        val packageName = event.packageName?.toString() ?: ""
        val targetPackages = listOf("com.ubercab.driver", "com.taxis99", "sinet.startup.inDriver")
        
        if (!targetPackages.contains(packageName)) return

        // Monitoramos mudanças no conteúdo ou janelas
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED ||
            event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            
            val rootNode = rootInActiveWindow ?: return
            analyzeScreen(rootNode)
            rootNode.recycle()
        }
    }

    private fun analyzeScreen(rootNode: AccessibilityNodeInfo) {
        val texts = mutableListOf<String>()
        collectAllText(rootNode, texts)

        if (texts.isNotEmpty()) {
            val fullText = texts.joinToString(" ")
            Log.d(TAG, "Texto capturado: $fullText")
            
            // Tenta extrair informações úteis
            val rideInfo = TextParser.parse(fullText)
            
            // Se encontrou pelo menos preço ou distância, processa
            if (rideInfo.price > 0 || rideInfo.distanceKm > 0) {
                val score = decisionEngine.calculateScore(rideInfo)
                overlayManager.showRideAnalysis(rideInfo, score)

                // Salva no histórico
                serviceScope.launch {
                    repository.insert(RideEntity(
                        price = rideInfo.price,
                        distanceKm = rideInfo.distanceKm,
                        score = score.score
                    ))
                }
            }
        }
    }

    /**
     * Percorre a árvore de nós recursivamente para extrair todos os textos visíveis.
     */
    private fun collectAllText(node: AccessibilityNodeInfo?, texts: MutableList<String>) {
        if (node == null) return

        if (!node.text.isNullOrEmpty()) {
            texts.add(node.text.toString())
        }

        for (i in 0 until node.childCount) {
            collectAllText(node.getChild(i), texts)
        }
    }

    override fun onInterrupt() {
        Log.d(TAG, "Serviço Interrompido")
    }

    override fun onDestroy() {
        super.onDestroy()
        overlayManager.hideOverlay()
    }
}
