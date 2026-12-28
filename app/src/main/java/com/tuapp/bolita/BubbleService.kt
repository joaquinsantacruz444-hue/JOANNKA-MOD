package com.tuapp.bolita

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

class BubbleService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var bubble: TextView
    private lateinit var params: WindowManager.LayoutParams
    private var panel: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        bubble = TextView(this).apply {
            text = "●"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#2196F3"))
            }
        }

        val size = (56 * resources.displayMetrics.density).toInt()
        params = WindowManager.LayoutParams(
            size, size,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50; y = 300
        }

        var dx = 0; var dy = 0; var tx = 0f; var ty = 0f; var down = 0L
        bubble.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    dx = params.x; dy = params.y
                    tx = e.rawX; ty = e.rawY
                    down = System.currentTimeMillis()
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = dx + (e.rawX - tx).toInt()
                    params.y = dy + (e.rawY - ty).toInt()
                    wm.updateViewLayout(bubble, params)
                }
                MotionEvent.ACTION_UP -> {
                    if (abs(e.rawX - tx) < 15 && abs(e.rawY - ty) < 15) {
                        if (System.currentTimeMillis() - down > 600) stopSelf()
                        else togglePanel()
                    }
                }
            }
            true
        }
        wm.addView(bubble, params)
    }

    private fun togglePanel() {
        if (panel != null) {
            wm.removeView(panel); panel = null; return
        }
        panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
            background = GradientDrawable().apply {
                cornerRadius = 40f
                setColor(Color.parseColor("#1C1C1E"))
            }
            addView(Button(this@BubbleService).apply {
                text = "Ver hora"
                setOnClickListener {
                    val hora = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                    Toast.makeText(this@BubbleService, hora, Toast.LENGTH_SHORT).show()
                }
            })
            addView(Button(this@BubbleService).apply {
                text = "Abrir Ajustes"
                setOnClickListener {
                    startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            })
            addView(Button(this@BubbleService).apply {
                text = "Cerrar bolita"
                setOnClickListener { stopSelf() }
            })
        }
        val p = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = params.x + 140; y = params.y
        }
        wm.addView(panel, p)
    }

    override fun onDestroy() {
        panel?.let { wm.removeView(it) }
        if (::bubble.isInitialized) wm.removeView(bubble)
        super.onDestroy()
    }
}
