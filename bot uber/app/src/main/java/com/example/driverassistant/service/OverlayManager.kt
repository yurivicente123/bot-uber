package com.example.driverassistant.service

import android.content.Context
import android.graphics.PixelFormat
import android.view.*
import android.widget.TextView
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import com.example.driverassistant.R
import com.example.driverassistant.logic.RideInfo
import com.example.driverassistant.logic.RideScore

/**
 * Gerencia a janela sobreposta (Overlay) na tela.
 */
class OverlayManager(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var overlayView: View? = null
    private var params: WindowManager.LayoutParams? = null

    fun showRideAnalysis(info: RideInfo, score: RideScore) {
        if (overlayView == null) {
            setupOverlay()
        }

        overlayView?.let { view ->
            val tvScore = view.findViewById<TextView>(R.id.tv_score)
            val tvInfo = view.findViewById<TextView>(R.id.tv_info)

            tvScore.text = "SCORE: ${score.score}/10"
            tvInfo.text = "R$ %.2f/km | ⭐ %.1f".format(score.pricePerKm, info.passengerRating)

            // Atualiza cor do texto ou um indicador de status se preferir, 
            // mas por enquanto manteremos a cor de fundo para alta visibilidade
            val bg = view.background as GradientDrawable
            val color = when (score.recommendationColor) {
                "GREEN" -> Color.parseColor("#E62E7D32") // Verde elegante (com alpha)
                "YELLOW" -> Color.parseColor("#E6F57F17") // Laranja/Amarelo denso
                else -> Color.parseColor("#E6C62828") // Vermelho denso
            }
            bg.setColor(color)
        }
    }

    private fun setupOverlay() {
        val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        overlayView = inflater.inflate(R.layout.overlay_layout, null)

        overlayView?.findViewById<View>(R.id.btn_close)?.setOnClickListener {
            hideOverlay()
        }

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params?.gravity = Gravity.TOP or Gravity.START
        params?.x = 100
        params?.y = 100

        // Tornando o overlay arrastável
        overlayView?.setOnTouchListener(object : View.OnTouchListener {
            private var initialX: Int = 0
            private var initialY: Int = 0
            private var initialTouchX: Float = 0f
            private var initialTouchY: Float = 0f

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params!!.x
                        initialY = params!!.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params!!.x = initialX + (event.rawX - initialTouchX).toInt()
                        params!!.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(overlayView, params)
                        return true
                    }
                }
                return false
            }
        })

        windowManager.addView(overlayView, params)
    }

    fun hideOverlay() {
        overlayView?.let {
            windowManager.removeView(it)
            overlayView = null
        }
    }
}
