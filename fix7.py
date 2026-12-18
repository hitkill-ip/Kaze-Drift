import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
# 1. Fisica usa o pedal, nao acelera sozinha
t = t.replace("fisica.atualizar(true, 0.1f)", "fisica.atualizar(renderer.acelerar, 0.1f)")
# 2. Cria os botoes antes do setContentView
old = "  setContentView(root)"
new = """  // PEDAIS + VOLANTE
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
  t2 = t.replace(oldIniciar, oldIniciar+"\\n   linhaPedais.visibility=View.VISIBLE")
  t = t2
  setContentView(root)"""
t = t.replace(old, new)
p.write_text(t)
print("fix7 ok")
