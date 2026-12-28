package com.tuapp.bolita

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 60, 60, 60)
        }

        layout.addView(Button(this).apply {
            text = "1. Dar permiso flotante"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                } else {
                    Toast.makeText(this@MainActivity, "Ya tienes permiso", Toast.LENGTH_SHORT).show()
                }
            }
        })

        layout.addView(Button(this).apply {
            text = "2. Mostrar bolita"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity, BubbleService::class.java))
                    finish()
                } else {
                    Toast.makeText(this@MainActivity, "Primero da el permiso", Toast.LENGTH_SHORT).show()
                }
            }
        })

        setContentView(layout)
    }
}
