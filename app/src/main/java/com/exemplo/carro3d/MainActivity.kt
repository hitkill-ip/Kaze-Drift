package com.exemplo.carro3d

import android.app.Activity
import android.graphics.Color
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var glView: GLSurfaceView
    private val renderer = CarroRenderer()

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        setContentView(construirUi())
    }

    private fun botao(texto: String): Button = Button(this).apply {
        text = texto
        setTextColor(Color.WHITE)
        textSize = 13f
        setBackgroundColor(0xAA222222.toInt())
    }

    private fun segurar(b: Button, acao: (Boolean) -> Unit) {
        b.setOnTouchListener { v, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> { acao(true); v.isPressed = true }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { acao(false); v.isPressed = false }
            }
            true
        }
    }

    private fun construirUi(): View {
        val root = FrameLayout(this)
        root.isMotionEventSplittingEnabled = true

        glView = GLSurfaceView(this).apply {
            setEGLContextClientVersion(2)
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
        root.addView(glView, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        // ---------- Controles ----------
        val btnEsq = botao("ESQUERDA")
        val btnDir = botao("DIREITA")
        val btnFreio = botao("FREIO")
        val btnPular = botao("PULAR")
        val btnAcel = botao("ACELERAR")

        segurar(btnEsq) { renderer.esquerda = it }
        segurar(btnDir) { renderer.direita = it }
        segurar(btnFreio) { renderer.freio = it }
        segurar(btnAcel) { renderer.acelerar = it }
        btnPular.setOnTouchListener { v, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> { renderer.pedirPulo(); v.isPressed = true }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.isPressed = false
            }
            true
        }

        fun lp() = LinearLayout.LayoutParams(dp(105), dp(64)).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }

        val esquerdaBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            isMotionEventSplittingEnabled = true
            addView(btnEsq, lp())
            addView(btnDir, lp())
        }
        val direitaBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            isMotionEventSplittingEnabled = true
            addView(btnFreio, lp())
            addView(btnPular, lp())
            addView(btnAcel, lp())
        }

        val controles = FrameLayout(this)
        controles.isMotionEventSplittingEnabled = true
        controles.visibility = View.GONE
        controles.addView(esquerdaBox, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.START).apply { setMargins(dp(12), 0, 0, dp(12)) })
        controles.addView(direitaBox, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.END).apply { setMargins(0, 0, dp(12), dp(12)) })
        root.addView(controles, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        // ---------- Tela inicial ----------
        val titulo = TextView(this).apply {
            text = "CARRO 3D"
            textSize = 44f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val btnIniciar = Button(this).apply {
            text = "INICIAR"
            textSize = 20f
            setTextColor(Color.WHITE)
            setBackgroundColor(0xFF1E5BD8.toInt())
        }
        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(0xCC000000.toInt())
            addView(titulo, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            addView(btnIniciar, LinearLayout.LayoutParams(dp(220), dp(70)).apply { topMargin = dp(24) })
        }
        root.addView(menu, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        btnIniciar.setOnClickListener {
            menu.visibility = View.GONE
            controles.visibility = View.VISIBLE
            renderer.jogando = true
        }
        return root
    }

    override fun onPause() {
        super.onPause()
        glView.onPause()
    }

    override fun onResume() {
        super.onResume()
        glView.onResume()
    }
}
