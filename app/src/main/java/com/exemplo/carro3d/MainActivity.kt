package com.exemplo.carro3d

import android.widget.FrameLayout
import android.widget.Button
import android.widget.LinearLayout
import android.app.Activity
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color


class MainActivity : Activity() {

    fun prefs() = getSharedPreferences("hud_pos", MODE_PRIVATE)
    fun salvarPos(nome: String, v: View) {
        val lp = v.layoutParams as FrameLayout.LayoutParams
        prefs().edit().putInt("x_$nome", lp.leftMargin)
            .putInt("y_$nome", lp.topMargin).apply()
    }
    fun aplicarPos(nome: String, v: View) {
        val lp = v.layoutParams as FrameLayout.LayoutParams
        lp.leftMargin = prefs().getInt("x_$nome", lp.leftMargin)
        lp.topMargin = prefs().getInt("y_$nome", lp.topMargin)
        v.layoutParams = lp
    }
    fun resetarPos() {
        prefs().edit().clear().apply()
        for ((n, v) in listOf(
            "freio" to btnFreio, "acel" to btnAcel,
            "esq" to btnEsq, "dir" to btnDir, "auto" to btnAuto
        )) { val lp = v.layoutParams as FrameLayout.LayoutParams
            lp.leftMargin = dp(20); lp.topMargin = dp(300); v.layoutParams = lp }
    }


    lateinit var btnFreio: Button
    lateinit var btnAcel: Button
    lateinit var btnEsq: Button
    lateinit var btnDir: Button
    lateinit var telaCfg: FrameLayout
    lateinit var telaHudMovel: FrameLayout
 var fisica = CarroFisica()
 var som = SomMotor()
 lateinit var renderer: CarroRenderer
 lateinit var menu: LinearLayout
 lateinit var hud: LinearLayout
 lateinit var txtVel: TextView
 lateinit var txtMarcha: TextView
 lateinit var btnAuto: Button
 lateinit var btnMais: Button
 lateinit var btnMenos: Button
 fun dp(v:Int) = (v*resources.displayMetrics.density).toInt()
 override fun onCreate(s: Bundle?) {
  super.onCreate(s)
  renderer = CarroRenderer()
  val gl = GLSurfaceView(this).apply{ setEGLContextClientVersion(2); setRenderer(renderer) }
  val root = FrameLayout(this)
        root.setBackgroundResource(R.drawable.kaze_bg)
  root.addView(gl)
  // MENU - so aparece no inicio
  val btnIniciar = Button(this).apply{ text="INICIAR"; setBackgroundColor(Color.BLUE); setTextColor(Color.WHITE) }
  btnAuto = Button(this).apply{ text="AUTO"; setTextSize(12f) }
  menu = LinearLayout(this).apply{ orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setBackgroundResource(R.drawable.kaze_bg)
   addView(TextView(this@MainActivity).apply{ text="CARRO 3D"; setTextColor(Color.WHITE); textSize=32f; gravity=Gravity.CENTER })
   /* addView(btnIniciar) removido */
  }
  root.addView(menu, FrameLayout.LayoutParams(-1,-1))
  // Botao AUTO/MANUAL no cantinho, sempre visivel
  root.addView(btnAuto, FrameLayout.LayoutParams(-2,-2).apply{ gravity=Gravity.TOP or Gravity.END; topMargin=dp(8); rightMargin=dp(8) })
  // HUD - comeca escondido
  txtVel = TextView(this).apply{ text="0 km/h"; setTextColor(Color.WHITE); textSize=26f; gravity=Gravity.CENTER }
  txtMarcha = TextView(this).apply{ text="1a | AUTO"; setTextColor(Color.YELLOW); textSize=16f; gravity=Gravity.CENTER }
  btnMais = Button(this).apply{ text="+"; visibility=View.GONE }
  btnMenos = Button(this).apply{ text="-"; visibility=View.GONE }
  val linhaMarcha = LinearLayout(this).apply{ orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER; addView(btnMenos); addView(btnMais) }
  hud = LinearLayout(this).apply{ orientation=LinearLayout.VERTICAL; gravity=Gravity.TOP or Gravity.CENTER_HORIZONTAL; visibility=View.GONE; addView(txtVel); addView(txtMarcha); addView(linhaMarcha) }
  root.addView(hud, FrameLayout.LayoutParams(-1,-2).apply{ gravity=Gravity.TOP or Gravity.CENTER_HORIZONTAL; topMargin=dp(8) })
  // PEDAIS + VOLANTE
  var editandoHud = false
    fun hold(b: Button, on: ()->Unit, off: ()->Unit): Button {
   b.setOnTouchListener{ _, e ->
    if(e.action==android.view.MotionEvent.ACTION_DOWN) on()
    if(e.action==android.view.MotionEvent.ACTION_UP || e.action==android.view.MotionEvent.ACTION_CANCEL) off()
    true }
   return b
  }
  btnAcel = hold(Button(this).apply{ text="ACELERAR"; setBackgroundColor(Color.GREEN) }, { renderer.acelerar=true }, { renderer.acelerar=false })
  btnFreio = hold(Button(this).apply{ text="FREIO"; setBackgroundColor(Color.RED); setTextColor(Color.WHITE) }, { renderer.freio=true }, { renderer.freio=false })

    btnEsq = hold(Button(this).apply{ text="◀"; setBackgroundColor(Color.BLUE) }, { renderer.esquerda=true }, { renderer.esquerda=false })
    btnDir = hold(Button(this).apply{ text="▶"; setBackgroundColor(Color.BLUE) }, { renderer.direita=true }, { renderer.direita=false })
    // linhaDir removido
    
    val btnConfig = Button(this).apply{ text=""; visibility=View.GONE }
    // btnConfig (engrenagem) removido
    val seekHud = android.widget.SeekBar(this).apply{ max=100; progress=50 }
    val swManualCfg = android.widget.Switch(this).apply{ text="Manual ON / Auto OFF"; setTextColor(Color.WHITE) }
    val btnEditarHud = Button(this).apply{ text="MOVER BOTÕES: LIGAR" }
    val btnFecharCfg = Button(this).apply{ text="FECHAR" }
    val painelCfg = LinearLayout(this).apply{ orientation=LinearLayout.VERTICAL; setBackgroundColor(Color.parseColor("#EE222222")); setPadding(dp(16),dp(16),dp(16),dp(16)); visibility=android.view.View.GONE; addView(TextView(this@MainActivity).apply{ text="CONFIGURAÇÕES"; setTextColor(Color.WHITE); textSize=18f }); addView(TextView(this@MainActivity).apply{ text="Tamanho do HUD"; setTextColor(Color.WHITE) }); addView(seekHud); addView(swManualCfg); addView(btnEditarHud); addView(btnFecharCfg) }
    root.addView(painelCfg, FrameLayout.LayoutParams(dp(300),-2).apply{ gravity=Gravity.CENTER })
    // listener da engrenagem removido
    btnFecharCfg.setOnClickListener{ painelCfg.visibility=android.view.View.GONE }
    seekHud.setOnSeekBarChangeListener(object: android.widget.SeekBar.OnSeekBarChangeListener{ override fun onProgressChanged(s: android.widget.SeekBar?, v: Int, u: Boolean){ val e=0.6f+v/100f; listOf(btnEsq,btnDir,btnAcel,btnFreio).forEach{ it.scaleX=e; it.scaleY=e } } override fun onStartTrackingTouch(s: android.widget.SeekBar?){} override fun onStopTrackingTouch(s: android.widget.SeekBar?){} })
    btnEditarHud.setOnClickListener{ editandoHud=!editandoHud; btnEditarHud.text=if(editandoHud) "MOVER: DESLIGAR - ARRASTE OS BOTÕES" else "MOVER BOTÕES: LIGAR"; android.widget.Toast.makeText(this, if(editandoHud) "Arraste os botões!" else "Travado!", android.widget.Toast.LENGTH_SHORT).show() }
    swManualCfg.setOnCheckedChangeListener{ _, ligado -> fisica.automatico=!ligado; if(!ligado && fisica.velocidade < 5) fisica.marcha=1; btnMais.visibility=if(ligado) android.view.View.VISIBLE else android.view.View.GONE; btnMenos.visibility=if(ligado) android.view.View.VISIBLE else android.view.View.GONE; btnAuto.text=if(ligado) "MANUAL" else "AUTO"; android.widget.Toast.makeText(this, if(ligado) "Câmbio MANUAL" else "Câmbio AUTO", android.widget.Toast.LENGTH_SHORT).show() }
            renderer.automatico = fisica.automatico
            renderer.marchaAtual = fisica.marcha

    
        
  // mostra pedais junto com o HUD
  // linhaPedais removido
  
  
  
        // --- BOTÕES DO CANTO SUPERIOR ESQUERDO ---
        val menuTopo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.START
            )
            setPadding(dp(8), dp(8), 0, 0)
        }

        val btnJogar = Button(this).apply {
            text = "JOGAR"
            setOnClickListener {
                // mesma ação do antigo btnIniciar
                renderer.jogando = true
                menu.visibility = View.GONE
                menuTopo.visibility = View.GONE
                
                btnFreio.visibility = View.VISIBLE
                btnAcel.visibility = View.VISIBLE
                btnEsq.visibility = View.VISIBLE
                btnDir.visibility = View.VISIBLE
                btnAuto.visibility = View.VISIBLE
                btnFreio.visibility = View.VISIBLE
                btnAcel.visibility = View.VISIBLE
                btnEsq.visibility = View.VISIBLE
                btnDir.visibility = View.VISIBLE
                btnAuto.visibility = View.VISIBLE
                aplicarPos("freio", btnFreio); aplicarPos("acel", btnAcel)
                aplicarPos("esq", btnEsq); aplicarPos("dir", btnDir); aplicarPos("auto", btnAuto)
                hud.visibility = View.VISIBLE
                
                if (!fisica.automatico) {
                    btnMais.visibility = View.VISIBLE
                    btnMenos.visibility = View.VISIBLE
                }
                som.iniciar()
                Thread {
                    while (true) {
                        Thread.sleep(100)
                        if (hud.visibility == View.VISIBLE)
                            runOnUiThread {
                                txtVel.text = "${(renderer.velocidade * 3.6f).toInt()} km/h"
                                txtMarcha.text = "${fisica.marcha}a | " + if (fisica.automatico) "AUTO" else "MANUAL"
                            }
                    }
                }.start()
            }
        }

        val btnConfigMenu = Button(this).apply {
            text = "CONFIGURAÇÃO"
            setOnClickListener { telaCfg.visibility = View.VISIBLE }
        }

        val btnSair = Button(this).apply {
            text = "SAIR"
            setOnClickListener { finishAffinity() }
        }

        menuTopo.addView(btnJogar)
        menuTopo.addView(btnConfigMenu)
        menuTopo.addView(btnSair)
        root.addView(menuTopo)
        // -----------------------------------------

        
        // ===== NOVA TELA CHEIA DE CONFIGURAÇÕES =====
        telaCfg = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(-1, -1)
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
        }

        telaHudMovel = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(-1, -1)
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
        }

        fun criarBotaoMovel(texto: String, cor: Int): Button {
            val b = Button(this).apply {
                this.text = texto
                setBackgroundColor(cor)
                setTextColor(Color.WHITE)
                layoutParams = FrameLayout.LayoutParams(dp(90), dp(50)).apply {
                    leftMargin = dp(20); topMargin = dp(100)
                }
                var dx = 0f; var dy = 0f
                setOnTouchListener { v, ev ->
                    when (ev.action) {
                        android.view.MotionEvent.ACTION_DOWN -> { dx = ev.rawX; dy = ev.rawY; false }
                        android.view.MotionEvent.ACTION_MOVE -> {
                            val lp = v.layoutParams as FrameLayout.LayoutParams
                            lp.leftMargin += (ev.rawX - dx).toInt()
                            lp.topMargin += (ev.rawY - dy).toInt()
                            dx = ev.rawX; dy = ev.rawY
                            v.layoutParams = lp
                            true
                        }
                        else -> false
                    }
                }
            }
            return b
        }

        val btnHudJogo = Button(this).apply {
            text = "HUD do jogo"
            setOnClickListener {
                telaCfg.visibility = View.GONE
                telaHudMovel.visibility = View.VISIBLE
                telaHudMovel.bringToFront()
                btnFreio.visibility = View.GONE
                btnAcel.visibility = View.GONE
                btnEsq.visibility = View.GONE
                btnDir.visibility = View.GONE
                btnAuto.visibility = View.GONE
                btnFreio.visibility = View.GONE
                btnAcel.visibility = View.GONE
                btnEsq.visibility = View.GONE
                btnDir.visibility = View.GONE
                btnAuto.visibility = View.GONE
                btnFreio.visibility = View.GONE
                btnAcel.visibility = View.GONE
                btnEsq.visibility = View.GONE
                btnDir.visibility = View.GONE
                btnAuto.visibility = View.GONE
                btnFreio.visibility = View.VISIBLE
                btnAcel.visibility = View.VISIBLE
                btnEsq.visibility = View.VISIBLE
                btnDir.visibility = View.VISIBLE
                btnAuto.visibility = View.VISIBLE
                listOf(btnFreio, btnAcel, btnEsq, btnDir, btnAuto).forEach { it.bringToFront() }
            }
        }


        val layoutCfgFull = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(-1, -1)
        }
        layoutCfgFull.addView(TextView(this).apply {
            text = "CONFIGURAÇÕES"
            setTextColor(Color.WHITE)
            textSize = 24f
            gravity = Gravity.CENTER
        })
        layoutCfgFull.addView(btnHudJogo)
        layoutCfgFull.addView(Button(this).apply {
            text = "FECHAR"
            setOnClickListener { telaCfg.visibility = View.GONE }
        })
        telaCfg.addView(layoutCfgFull)

                                        
        // Botão fechar dentro da tela preta (fixo no topo)
        val btnFecharTopo = Button(this).apply {
            text = "VOLTAR"
            setOnClickListener {
                telaHudMovel.visibility = View.GONE
                if (renderer.jogando) {
                    btnFreio.visibility = View.VISIBLE
                    btnAcel.visibility = View.VISIBLE
                    btnEsq.visibility = View.VISIBLE
                    btnDir.visibility = View.VISIBLE
                    btnAuto.visibility = View.VISIBLE
                }
                if (renderer.jogando) {
                    btnFreio.visibility = View.VISIBLE
                    btnAcel.visibility = View.VISIBLE
                    btnEsq.visibility = View.VISIBLE
                    btnDir.visibility = View.VISIBLE
                    btnAuto.visibility = View.VISIBLE
                }
                if (!renderer.jogando) {
                    btnFreio.visibility = View.GONE
                    btnAcel.visibility = View.GONE
                    btnEsq.visibility = View.GONE
                    btnDir.visibility = View.GONE
                    btnAuto.visibility = View.GONE
                }
            }
            layoutParams = FrameLayout.LayoutParams(dp(90), dp(50)).apply {
                gravity = Gravity.TOP or Gravity.END
                rightMargin = dp(10); topMargin = dp(10)
            }
        }
        telaHudMovel.addView(btnFecharTopo)

        root.addView(telaCfg)
        root.addView(telaHudMovel)
        // ============================================

        
        // ===== TELA DE EDICAO DO HUD =====
        

        
        
        
        
        
        

        val btnSalvar = Button(this).apply {
            text = "SALVAR"
            setBackgroundColor(Color.DKGRAY)
            setTextColor(Color.WHITE)
            layoutParams = FrameLayout.LayoutParams(dp(90), dp(50)).apply {
                gravity = Gravity.TOP or Gravity.START
                leftMargin = dp(10); topMargin = dp(10)
            }
            setOnClickListener {
                android.widget.Toast.makeText(this@MainActivity, "Posições salvas!", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
        val btnReset = Button(this).apply {
            text = "RESET"
            setBackgroundColor(Color.DKGRAY)
            setTextColor(Color.WHITE)
            layoutParams = FrameLayout.LayoutParams(dp(90), dp(50)).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                topMargin = dp(10)
            }
            setOnClickListener {
                resetarPos()
                android.widget.Toast.makeText(this@MainActivity, "Posições resetadas", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
        val btnFecharHud = Button(this).apply {
            text = "VOLTAR"
            setBackgroundColor(Color.DKGRAY)
            setTextColor(Color.WHITE)
            layoutParams = FrameLayout.LayoutParams(dp(90), dp(50)).apply {
                gravity = Gravity.TOP or Gravity.END
                rightMargin = dp(10); topMargin = dp(10)
            }
            setOnClickListener {
                telaHudMovel.visibility = View.GONE
                if (renderer.jogando) {
                    btnFreio.visibility = View.VISIBLE
                    btnAcel.visibility = View.VISIBLE
                    btnEsq.visibility = View.VISIBLE
                    btnDir.visibility = View.VISIBLE
                    btnAuto.visibility = View.VISIBLE
                }
                if (renderer.jogando) {
                    btnFreio.visibility = View.VISIBLE
                    btnAcel.visibility = View.VISIBLE
                    btnEsq.visibility = View.VISIBLE
                    btnDir.visibility = View.VISIBLE
                    btnAuto.visibility = View.VISIBLE
                }
                if (!renderer.jogando) {
                    btnFreio.visibility = View.GONE
                    btnAcel.visibility = View.GONE
                    btnEsq.visibility = View.GONE
                    btnDir.visibility = View.GONE
                    btnAuto.visibility = View.GONE
                }
            }
        }
        
        
        
        fun criarCopiaEditor(texto: String, cor: Int, alvo: Button, nome: String) {
            val b = Button(this).apply {
                this.text = texto
                setBackgroundColor(cor)
                setTextColor(Color.WHITE)
                val alp = (alvo.layoutParams as? FrameLayout.LayoutParams) ?: FrameLayout.LayoutParams(dp(90), dp(50))
                layoutParams = FrameLayout.LayoutParams(dp(90), dp(50)).apply {
                    leftMargin = if (alp.leftMargin > 0) alp.leftMargin else dp(20)
                    topMargin = if (alp.topMargin > 0) alp.topMargin else dp(200)
                }
                var dx = 0f; var dy = 0f
                setOnTouchListener { v, ev ->
                    when (ev.action) {
                        android.view.MotionEvent.ACTION_DOWN -> { dx = ev.rawX; dy = ev.rawY; true }
                        android.view.MotionEvent.ACTION_MOVE -> {
                            val lp = v.layoutParams as FrameLayout.LayoutParams
                            lp.leftMargin += (ev.rawX - dx).toInt()
                            lp.topMargin += (ev.rawY - dy).toInt()
                            dx = ev.rawX; dy = ev.rawY
                            v.layoutParams = lp
                            val alp2 = alvo.layoutParams as FrameLayout.LayoutParams
                            alp2.leftMargin = lp.leftMargin
                            alp2.topMargin = lp.topMargin
                            alvo.layoutParams = alp2
                            salvarPos(nome, alvo)
                            true
                        }
                        else -> false
                    }
                }
            }
            telaHudMovel.addView(b)
            b.bringToFront()
        }
        telaHudMovel.addView(btnSalvar)
        telaHudMovel.addView(btnReset)
        telaHudMovel.addView(btnFecharHud)
        // root.addView(telaHudMovel) duplicado removido
        // =================================

        
        // Botões soltos no root para permitir arrastar livremente
        fun addBotaoRoot(b: Button, x: Int, y: Int) {
            if (b.parent != null) (b.parent as android.view.ViewGroup).removeView(b)
            b.layoutParams = FrameLayout.LayoutParams(dp(90), dp(50)).apply {
                leftMargin = dp(x); topMargin = dp(y)
            }
            root.addView(b)
        }
        addBotaoRoot(btnFreio, 20, 300)
        addBotaoRoot(btnAcel, 120, 300)
        addBotaoRoot(btnEsq, 20, 400)
        addBotaoRoot(btnDir, 120, 400)
        addBotaoRoot(btnAuto, 250, 20)


        criarCopiaEditor("FREIO", Color.RED, btnFreio, "freio")
        criarCopiaEditor("ACELERAR", Color.GREEN, btnAcel, "acel")
        criarCopiaEditor("◄", Color.BLUE, btnEsq, "esq")
        criarCopiaEditor("►", Color.BLUE, btnDir, "dir")
        criarCopiaEditor("AUTO", Color.DKGRAY, btnAuto, "auto")

        
                                                
        
        btnFreio.visibility = View.GONE
        btnAcel.visibility = View.GONE
        btnEsq.visibility = View.GONE
        btnDir.visibility = View.GONE
        btnAuto.visibility = View.GONE

        setContentView(root)

  btnAuto.setOnClickListener{
   fisica.automatico=!fisica.automatico
            renderer.automatico = fisica.automatico
            renderer.marchaAtual = fisica.marcha
   btnAuto.text=if(fisica.automatico) "AUTO" else "MANUAL"
   val show = if(!fisica.automatico && hud.visibility==View.VISIBLE) View.VISIBLE else View.GONE
   btnMais.visibility=show; btnMenos.visibility=show
  }
  btnMais.setOnClickListener{ if (renderer.marchaAtual < 5) renderer.marchaAtual++; fisica.marcha = renderer.marchaAtual }
  btnMenos.setOnClickListener{ if (renderer.marchaAtual > 1) renderer.marchaAtual--; fisica.marcha = renderer.marchaAtual }
  btnIniciar.setOnClickListener{
   renderer.jogando=true
   menu.visibility=View.GONE
   hud.visibility=View.VISIBLE
   
   if(!fisica.automatico){ btnMais.visibility=View.VISIBLE; btnMenos.visibility=View.VISIBLE }
   som.iniciar()
   Thread{
    while(true){
     Thread.sleep(100)
     if(hud.visibility==View.VISIBLE) // fisica desligada - renderer é a fisica real
     runOnUiThread{
      txtVel.text = "${(renderer.velocidade * 3.6f).toInt()} km/h"
      txtMarcha.text = "${fisica.marcha}a | " + if (fisica.automatico) "AUTO" else "MANUAL"
     }
    }
   }.start()
  }
 }
}