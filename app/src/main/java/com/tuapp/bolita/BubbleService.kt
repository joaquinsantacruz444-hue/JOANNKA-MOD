package com.tuapp.bolita

import android.app.Service
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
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
import android.widget.Toast

class BubbleService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var bubbleView: ImageView
    private lateinit var menuContainer: LinearLayout
    private lateinit var bubbleParams: WindowManager.LayoutParams
    private lateinit var menuParams: WindowManager.LayoutParams

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val sizePx = dp(65)
        bubbleView = ImageView(this).apply {
            setImageBitmap(crearIconoAk47Neon(sizePx))
        }

        bubbleParams = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 30
            y = 250
        }

        menuContainer = construirMenuFlotante()
        menuContainer.visibility = View.GONE

        menuParams = WindowManager.LayoutParams(
            dp(275),
            dp(360),
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        windowManager.addView(bubbleView, bubbleParams)
        windowManager.addView(menuContainer, menuParams)

        configurarToquesBolita()
    }

    private fun crearIconoAk47Neon(size: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val center = size / 2f

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#55FF0033")
            style = Paint.Style.FILL
        }
        canvas.drawCircle(center, center, center, glowPaint)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#140408")
            style = Paint.Style.FILL
        }
        canvas.drawCircle(center, center, center * 0.85f, bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF0033")
            style = Paint.Style.STROKE
            strokeWidth = dp(2.5f).toFloat()
            setShadowLayer(8f, 0f, 0f, Color.parseColor("#FF0033"))
        }
        canvas.drawCircle(center, center, center * 0.85f, borderPaint)

        val akPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF1A40")
            style = Paint.Style.FILL
            setShadowLayer(6f, 0f, 0f, Color.parseColor("#FF0033"))
        }

        val s = size / 100f
        val akPath = Path().apply {
            moveTo(14 * s, 58 * s)
            lineTo(30 * s, 48 * s)
            lineTo(34 * s, 45 * s)
            lineTo(60 * s, 45 * s)
            lineTo(63 * s, 42 * s)
            lineTo(88 * s, 42 * s)
            lineTo(88 * s, 45 * s)
            lineTo(72 * s, 45 * s)
            lineTo(70 * s, 48 * s)
            lineTo(60 * s, 48 * s)
            lineTo(56 * s, 54 * s)
            lineTo(46 * s, 54 * s)
            lineTo(44 * s, 64 * s)
            lineTo(39 * s, 64 * s)
            lineTo(41 * s, 54 * s)
            lineTo(32 * s, 54 * s)
            lineTo(17 * s, 66 * s)
            close()

            moveTo(49 * s, 54 * s)
            lineTo(55 * s, 54 * s)
            quadTo(58 * s, 64 * s, 63 * s, 72 * s)
            lineTo(57 * s, 75 * s)
            quadTo(52 * s, 66 * s, 49 * s, 54 * s)
            close()

            moveTo(60 * s, 42 * s)
            lineTo(75 * s, 42 * s)
            lineTo(75 * s, 40 * s)
            lineTo(84 * s, 40 * s)
            lineTo(84 * s, 37 * s)
            lineTo(86 * s, 37 * s)
            lineTo(86 * s, 42 * s)
            close()
        }
        canvas.drawPath(akPath, akPaint)

        return bitmap
    }
        private fun construirMenuFlotante(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(10))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#EA262626"))
                cornerRadius = dp(10).toFloat()
                setStroke(dp(2), Color.parseColor("#FF0033"))
            }
        }

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val lista = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, dp(6), 0)
        }

        lista.addView(crearTexto("Creado Por JOANNKA", "#FFD700", 13f))
        lista.addView(crearTexto("Data De Compra: 99/99/9999", "#FFD700", 13f))
        lista.addView(crearTexto("Vendedor: JOANNKA", "#FFD700", 13f))

        val statusRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        statusRow.addView(crearTexto("Status: ", "#FFD700", 13f))
        statusRow.addView(crearTexto("Online", "#00FF44", 13f))
        lista.addView(statusRow)

        lista.addView(crearTituloSeccion("---------AIMBOT---------"))
        lista.addView(crearSwitch("Aimbot 100% HS"))
        lista.addView(crearSwitch("Balas Magicas"))
        lista.addView(crearSlider("Aimspot", 0, 100, ""))
        lista.addView(crearSlider("Aim - Fov", 0, 360, ""))
        lista.addView(crearSwitch("Aim - Por Tiro"))
        lista.addView(crearSwitch("Aim - Por Mira"))
        lista.addView(crearSwitch("Aim - FOV BAIXO"))

        lista.addView(crearTituloSeccion("-----------ESP-----------"))
        lista.addView(crearSwitch("ESP Name"))
        lista.addView(crearSwitch("ESP Name + Fly"))

        lista.addView(crearTituloSeccion("-------REGEDIT FILES-------"))
        lista.addView(crearSwitch("Armas AR"))
        lista.addView(crearSwitch("Armas SMG"))
        lista.addView(crearSwitch("Aimlock File 35%"))

        lista.addView(crearTituloSeccion("-----AUTO/UP/RANK-----"))
        lista.addView(crearSwitch("50% HeadShot"))
        lista.addView(crearSwitch("AimKill"))
        lista.addView(crearSwitch("AntiLag"))
        lista.addView(crearSlider("Fly Altura: 1m - 6m", 1, 6, "m"))
        lista.addView(crearSlider("Fly Speed: 1x - 10x", 1, 10, "x"))
        lista.addView(crearSwitch("Auto Change Wepons"))

        scrollView.addView(lista)
        root.addView(scrollView)

        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, 0)
        }

        val btnClose = Button(this).apply {
            text = "CLOSE"
            setTextColor(Color.BLACK)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setBackgroundColor(Color.parseColor("#CCCCCC"))
            setOnClickListener {
                menuContainer.visibility = View.GONE
                bubbleView.visibility = View.VISIBLE
            }
        }

        val creditos = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }
        creditos.addView(crearTexto("USUARIO: JOANNKA", "#FFFFFF", 11f))
        creditos.addView(crearTexto("VENDEDOR: JOANNKA", "#FFFFFF", 11f))

        footer.addView(btnClose)
        footer.addView(creditos)
        root.addView(footer)

        return root
    }

    private fun crearTexto(texto: String, colorHex: String, sizeSp: Float): TextView {
        return TextView(this).apply {
            text = texto
            setTextColor(Color.parseColor(colorHex))
            textSize = sizeSp
            typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun crearTituloSeccion(titulo: String): TextView {
        return TextView(this).apply {
            text = titulo
            setTextColor(Color.parseColor("#FF1A1A"))
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(6))
        }
    }

    private fun crearSwitch(nombre: String): Switch {
        return Switch(this).apply {
            text = nombre
            setTextColor(Color.WHITE)
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(4), 0, dp(4))
            setOnCheckedChangeListener { _, isChecked ->
                if (nombre == "ESP Name") {
                    ConfiguracionJuego.mostrarNombres = isChecked
                } else {
                    ConfiguracionJuego.modoDebugActivo = isChecked
                }
                val estado = if (isChecked) "Activado" else "Desactivado"
                Toast.makeText(this@BubbleService, "$nombre: $estado", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun crearSlider(nombre: String, min: Int, max: Int, sufijo: String): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(4), 0, dp(4))
        }

        val label = crearTexto("$nombre ($min$sufijo)", "#FFFFFF", 13f)
        val seekBar = SeekBar(this).apply {
            this.max = max - min
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    val valorActual = min + progress
                    label.text = "$nombre ($valorActual$sufijo)"

                    if (nombre.contains("Fly Speed")) {
                        ConfiguracionJuego.velocidadJugador = valorActual.toFloat()
                    } else if (nombre.contains("Fly Altura")) {
                        ConfiguracionJuego.alturaSalto = valorActual.toFloat()
                    }
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        box.addView(label)
        box.addView(seekBar)
        return box
    }

    private fun configurarToquesBolita() {
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        bubbleView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = bubbleParams.x
                    initialY = bubbleParams.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    bubbleParams.x = initialX + (event.rawX - initialTouchX).toInt()
                    bubbleParams.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(bubbleView, bubbleParams)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (Math.abs(event.rawX - initialTouchX) < 10 && Math.abs(event.rawY - initialTouchY) < 10) {
                        bubbleView.visibility = View.GONE
                        menuContainer.visibility = View.VISIBLE
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()
    private fun dp(valor: Float): Int = (valor * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        super.onDestroy()
        if (::bubbleView.isInitialized) windowManager.removeView(bubbleView)
        if (::menuContainer.isInitialized) windowManager.removeView(menuContainer)
    }
}
