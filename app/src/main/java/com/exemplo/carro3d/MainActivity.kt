package com.exemplo.carro3d
import android.app.Activity
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {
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
  root.addView(gl)
  // MENU - so aparece no inicio
  val btnIniciar = Button(this).apply{ text="INICIAR"; setBackgroundColor(Color.BLUE); setTextColor(Color.WHITE) }
  btnAuto = Button(this).apply{ text="AUTO"; setTextSize(12f) }
  menu = LinearLayout(this).apply{ orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setBackgroundColor(Color.parseColor("#CC000000"))
   addView(TextView(this@MainActivity).apply{ text="CARRO 3D"; setTextColor(Color.WHITE); textSize=32f; gravity=Gravity.CENTER })
   addView(btnIniciar)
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
  fun hold(b: Button, on: ()->Unit, off: ()->Unit): Button {
   b.setOnTouchListener{ _, e ->
    if(e.action==android.view.MotionEvent.ACTION_DOWN) on()
    if(e.action==android.view.MotionEvent.ACTION_UP || e.action==android.view.MotionEvent.ACTION_CANCEL) off()
    true }
   return b
  }
  val btnAcel = hold(Button(this).apply{ text="ACELERAR"; setBackgroundColor(Color.GREEN) }, { renderer.acelerar=true }, { renderer.acelerar=false })
  val btnFreio = hold(Button(this).apply{ text="FREIO"; setBackgroundColor(Color.RED); setTextColor(Color.WHITE) }, { renderer.freio=true }, { renderer.freio=false })
  val btnEsq = hold(Button(this).apply{ text="◀" }, { renderer.virar=-1f }, { renderer.virar=0f })
  val btnDir = hold(Button(this).apply{ text="▶" }, { renderer.virar=1f }, { renderer.virar=0f })
  val linhaPedais = LinearLayout(this).apply{ orientation=LinearLayout.HORIZONTAL; gravity=Gravity.BOTTOM or Gravity.CENTER; addView(btnEsq); addView(btnDir); addView(btnFreio); addView(btnAcel) }
  linhaPedais.visibility=View.GONE
  root.addView(linhaPedais, FrameLayout.LayoutParams(-1,-2).apply{ gravity=Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL; bottomMargin=dp(16) })
  // mostra pedais junto com o HUD
  val oldIniciar = "hud.visibility=View.VISIBLE"
  t2 = t.replace(oldIniciar, oldIniciar+"\n   linhaPedais.visibility=View.VISIBLE")
  t = t2
  setContentView(root)
  btnAuto.setOnClickListener{
   fisica.automatico=!fisica.automatico
   btnAuto.text=if(fisica.automatico) "AUTO" else "MANUAL"
   val show = if(!fisica.automatico && hud.visibility==View.VISIBLE) View.VISIBLE else View.GONE
   btnMais.visibility=show; btnMenos.visibility=show
  }
  btnMais.setOnClickListener{ fisica.subirMarcha() }
  btnMenos.setOnClickListener{ fisica.descerMarcha() }
  btnIniciar.setOnClickListener{
   menu.visibility=View.GONE
   hud.visibility=View.VISIBLE
   if(!fisica.automatico){ btnMais.visibility=View.VISIBLE; btnMenos.visibility=View.VISIBLE }
   som.iniciar()
   Thread{
    while(true){
     Thread.sleep(100)
     if(hud.visibility==View.VISIBLE) fisica.atualizar(renderer.acelerar, 0.1f)
     runOnUiThread{
      txtVel.text="${fisica.velocidade.toInt()} km/h"
      txtMarcha.text="${fisica.marcha}a | ${if(fisica.automatico) "AUTO" else "MANUAL"}"
     }
    }
   }.start()
  }
 }
}
