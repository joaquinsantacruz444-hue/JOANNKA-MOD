package com.tu.paquete // <-- MANTÉN AQUÍ EL NOMBRE DE TU PAQUETE ORIGINAL

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.*

class BubbleService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var floatingView: LinearLayout
    private lateinit var menuContainer: LinearLayout
    private lateinit var params: WindowManager.LayoutParams

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        // Contenedor principal horizontal (Bolita + Panel)
        floatingView = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
        }

        // 1. Bolita flotante azul
        val bubbleButton = Button(this).apply {
            text = "●"
            textSize = 18f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#2196F3"))
            layoutParams = LinearLayout.LayoutParams(120, 120)
        }

        // 2. Panel del menú (Fondo gris oscuro como en las capturas)
        menuContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#424242"))
            setPadding(25, 25, 25, 25)
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(680, 820)
        }

        // Área deslizable (ScrollView)
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val optionsList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // --- ENCABEZADO AMARILLO ---
        optionsList.addView(crearTextoInfo("Creado Por LOPEZ XG", Color.YELLOW))
        optionsList.addView(crearTextoInfo("Data De Compra: 99/99/9999", Color.YELLOW))
        optionsList.addView(crearTextoInfo("Vendedor: LOPEZ XG", Color.YELLOW))
        optionsList.addView(crearTextoInfo("Status: Online", Color.GREEN))

        // --- SECCIÓN AIMBOT ---
        optionsList.addView(crearTituloRojo("---------AIMBOT---------"))
        optionsList.addView(crearSwitch("Aimbot 100% HS"))
        optionsList.addView(crearSwitch("Balas Magicas"))
        optionsList.addView(crearSlider("Aimspot", 100))
        optionsList.addView(crearSlider("Aim - Fov", 360))
        optionsList.addView(crearSwitch("Aim - Por Tiro"))
        optionsList.addView(crearSwitch("Aim - Por Mira"))
        optionsList.addView(crearSwitch("Aim - FOV BAIXO"))

        // --- SECCIÓN ESP ---
        optionsList.addView(crearTituloRojo("---------ESP---------"))
        optionsList.addView(crearSwitch("ESP Name"))
        optionsList.addView(crearSwitch("ESP Name + Fly"))

        // --- SECCIÓN REGEDIT FILES ---
        optionsList.addView(crearTituloRojo("---------REGEDIT FILES---------"))
        optionsList.addView(crearSwitch("Armas AR"))
        optionsList.addView(crearSwitch("Armas SMG"))
        optionsList.addView(crearSwitch("Aimlock File 35%"))

        // --- SECCIÓN AUTO/UP/RANK ---
        optionsList.addView(crearTituloRojo("---------AUTO/UP/RANK---------"))
        optionsList.addView(crearSwitch("50% HeadShot"))
        optionsList.addView(crearSwitch("AimKill"))
        optionsList.addView(crearSwitch("AntiLag"))
        optionsList.addView(crearSlider("Fly Altura: 1m - 6m", 6))
        optionsList.addView(crearSlider("Fly Speed: 1x - 10x", 10))
        optionsList.addView(crearSwitch("Auto Change Wepons"))

        scrollView.addView(optionsList)
        menuContainer.addView(scrollView)

        // --- PIE DEL MENÚ FIJO (Botón CLOSE + Usuario) ---
        val footerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 15, 0, 0)
        }

        val closeButton = Button(this).apply {
            text = "CLOSE"
            textSize = 12f
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.LTGRAY)
            setOnClickListener { menuContainer.visibility = View.GONE }
        }

        val userInfo = TextView(this).apply {
            text = "  USUARIO: LOPEZXG\n  VENDEDOR: LOPEZ XG"
            textSize = 11f
            setTextColor(Color.BLACK)
            setTypeface(null, Typeface.BOLD)
        }

        footerLayout.addView(closeButton)
        footerLayout.addView(userInfo)
        menuContainer.addView(footerLayout)

        // Añadir vistas al contenedor principal
        floatingView.addView(bubbleButton)
        floatingView.addView(menuContainer)

        // Configuración de ventana flotante
        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50
            y = 200
        }

        windowManager.addView(floatingView, params)

        // Lógica para arrastrar y abrir/cerrar al tocar la bolita
        bubbleButton.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(v: View?, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(floatingView, params)
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        val diffX = Math.abs(event.rawX - initialTouchX)
                        val diffY = Math.abs(event.rawY - initialTouchY)
                        if (diffX < 10 && diffY < 10) {
                            menuContainer.visibility =
                                if (menuContainer.visibility == View.VISIBLE) View.GONE else View.VISIBLE
                        }
                        return true
                    }
                }
                return false
            }
        })
    }

    // Funciones auxiliares para crear los elementos visuales
    private fun crearTextoInfo(texto: String, color: Int): TextView {
        return TextView(this).apply {
            text = texto
            setTextColor(color)
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 4, 0, 4)
        }
    }

    private fun crearTituloRojo(titulo: String): TextView {
        return TextView(this).apply {
            text = titulo
            setTextColor(Color.RED)
            textSize = 14f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 18, 0, 12)
        }
    }

    private fun crearSwitch(nombre: String): Switch {
        return Switch(this).apply {
            text = nombre
            setTextColor(Color.WHITE)
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 12, 0, 12)
            setOnCheckedChangeListener { _, isChecked ->
                val estado = if (isChecked) "Activado" else "Desactivado"
                Toast.makeText(context, "$nombre: $estado", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun crearSlider(nombre: String, maxValor: Int): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 10, 0, 10)

            val label = TextView(context).apply {
                text = nombre
                setTextColor(Color.WHITE)
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
            }

            val seekBar = SeekBar(context).apply {
                max = maxValor
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, progress: Int, fromUser: Boolean) {
                        label.text = "$nombre ($progress)"
                    }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) {}
                })
            }

            addView(label)
            addView(seekBar)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::floatingView.isInitialized) {
            windowManager.removeView(floatingView)
        }
    }
}
