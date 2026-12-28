package com.tuapp.bolita

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

class BubbleService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var rootLayout: LinearLayout
    private lateinit var params: WindowManager.LayoutParams
    private var isMenuOpen = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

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
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = 0
        params.y = 250

        // Contenedor principal horizontal (Bolita a la izquierda + Panel a la derecha)
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
        }

        // 1. BOLITA FLOTANTE CIRCULAR CON AK-47 ROJO NEÓN
        val bubbleIcon = ImageView(this).apply {
            setImageResource(R.drawable.ic_bolita_ak)
            val sizePx = dpToPx(60)
            layoutParams = LinearLayout.LayoutParams(sizePx, sizePx)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        // 2. PANEL DEL MENÚ (Estilo oscuro como en tu captura)
        val menuPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14))
            val bg = GradientDrawable().apply {
                setColor(Color.parseColor("#2B2B2B"))
                setStroke(dpToPx(2), Color.parseColor("#FF073A"))
                cornerRadius = dpToPx(10).toFloat()
            }
            background = bg
            layoutParams = LinearLayout.LayoutParams(dpToPx(270), LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                marginStart = dpToPx(6)
            }
        }

        // Encabezado con JOANNKA
        menuPanel.addView(crearTexto("Creado Por JOANNKA", "#FFD700", 15f, true))
        menuPanel.addView(crearTexto("Data De Compra: 99/99/9999", "#FFD700", 14f, true))
        menuPanel.addView(crearTexto("Vendedor: JOANNKA", "#FFD700", 14f, true))
        menuPanel.addView(crearTexto("Status: Online", "#00E676", 14f, true))

        // Separador AIMBOT
        val sepAimbot = crearTexto("---------AIMBOT---------", "#FF1744", 15f, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dpToPx(10), 0, dpToPx(10))
        }
        menuPanel.addView(sepAimbot)

        // Opciones con Switch dentro de ScrollView
        val scrollOpciones = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(160)
            )
        }
        val listaOpciones = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        listaOpciones.addView(crearOpcionSwitch("Aimbot 100% HS"))
        listaOpciones.addView(crearOpcionSwitch("Balas Magicas"))

        // Opción Aimspot con Slider (SeekBar)
        val txtAimspot = crearTexto("Aimspot: 0", "#FFFFFF", 15f, true).apply {
            setPadding(0, dpToPx(8), 0, dpToPx(2))
        }
        val sliderAimspot = SeekBar(this).apply {
            max = 100
            progress = 15
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    txtAimspot.text = "Aimspot: $progress"
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        listaOpciones.addView(txtAimspot)
        listaOpciones.addView(sliderAimspot)

        scrollOpciones.addView(listaOpciones)
        menuPanel.addView(scrollOpciones)

        // Pie del menú (Botón CLOSE + Usuario/Vendedor JOANNKA)
        val footerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dpToPx(12), 0, 0)
        }

        val btnClose = Button(this).apply {
            text = "CLOSE"
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.parseColor("#D3D3D3"))
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setOnClickListener {
                isMenuOpen = false
                menuPanel.visibility = View.GONE
            }
        }

        val infoFooter = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(10), 0, 0, 0)
        }
        infoFooter.addView(crearTexto("USUARIO: JOANNKA", "#111111", 12f, true))
        infoFooter.addView(crearTexto("VENDEDOR: JOANNKA", "#111111", 12f, true))

        footerLayout.addView(btnClose)
        footerLayout.addView(infoFooter)
        menuPanel.addView(footerLayout)

        // Armar vista final
        rootLayout.addView(bubbleIcon)
        rootLayout.addView(menuPanel)

        // Movimiento y toque de la bolita flotante
        bubbleIcon.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(v: View, event: MotionEvent): Boolean {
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
                        windowManager.updateViewLayout(rootLayout, params)
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        val diffX = Math.abs(event.rawX - initialTouchX)
                        val diffY = Math.abs(event.rawY - initialTouchY)
                        if (diffX < 10 && diffY < 10) {
                            isMenuOpen = !isMenuOpen
                            menuPanel.visibility = if (isMenuOpen) View.VISIBLE else View.GONE
                        }
                        return true
                    }
                }
                return false
            }
        })

        windowManager.addView(rootLayout, params)
    }

    private fun crearTexto(texto: String, colorHex: String, sizeSp: Float, negrita: Boolean): TextView {
        return TextView(this).apply {
            text = texto
            setTextColor(Color.parseColor(colorHex))
            textSize = sizeSp
            if (negrita) setTypeface(null, Typeface.BOLD)
            setPadding(0, dpToPx(2), 0, dpToPx(2))
        }
    }

    private fun crearOpcionSwitch(titulo: String): LinearLayout {
        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dpToPx(6), 0, dpToPx(6))
        }
        val label = crearTexto(titulo, "#FFFFFF", 15f, true).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val sw = Switch(this)
        fila.addView(label)
        fila.addView(sw)
        return fila
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::rootLayout.isInitialized) {
            windowManager.removeView(rootLayout)
        }
    }
}
