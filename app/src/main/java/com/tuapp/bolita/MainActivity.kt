package com.tuapp.bolita

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var bolitaActiva = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val density = resources.displayMetrics.density
        fun dp(valor: Int): Int = (valor * density).toInt()

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(40), dp(24), dp(24))
            setBackgroundColor(Color.parseColor("#F5F5F5"))
        }

        val btnParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(16)
        }

        val btnPermiso = Button(this).apply {
            text = "1. DAR PERMISO\nFLOTANTE"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.parseColor("#D6D7D7"))
            setPadding(dp(16), dp(18), dp(16), dp(18))
            layoutParams = btnParams
        }

        val btnMostrarBolita = Button(this).apply {
            text = "2. MOSTRAR BOLITA"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.parseColor("#D6D7D7"))
            setPadding(dp(16), dp(16), dp(16), dp(16))
            layoutParams = btnParams
        }

        rootLayout.addView(btnPermiso)
        rootLayout.addView(btnMostrarBolita)
        setContentView(rootLayout)

        btnPermiso.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            } else {
                Toast.makeText(this, "El permiso flotante ya está activado", Toast.LENGTH_SHORT).show()
            }
        }

        btnMostrarBolita.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Primero toca el botón 1 para dar permiso", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val serviceIntent = Intent(this, BubbleService::class.java)

            if (!bolitaActiva) {
                startService(serviceIntent)
                bolitaActiva = true
                btnMostrarBolita.text = "2. APAGAR BOLITA"
            } else {
                stopService(serviceIntent)
                bolitaActiva = false
                btnMostrarBolita.text = "2. MOSTRAR BOLITA"
            }
        }
    }
}
