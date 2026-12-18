import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()

# 1. variavel de editar antes do hold
if "editandoHud" not in t:
    t = t.replace("fun hold(", "var editandoHud = false\n    fun hold(", 1)

# 2. hold passa a arrastar quando editando
old_hold = """    fun hold(b: Button, on: ()->Unit, off: ()->Unit): Button {
        b.setOnTouchListener{ _, e ->
            if(e.action==android.view.MotionEvent.ACTION_DOWN) on()
            if(e.action==android.view.MotionEvent.ACTION_UP || e.action==android.view.MotionEvent.ACTION_CANCEL) off()
            true }
        return b
    }"""
if old_hold in t:
    new_hold = """    fun hold(b: Button, on: ()->Unit, off: ()->Unit): Button {
        var dx=0f; var dy=0f
        b.setOnTouchListener{ v, e ->
            if(editandoHud){
                when(e.action){
                    android.view.MotionEvent.ACTION_DOWN->{ dx=e.rawX-v.x; dy=e.rawY-v.y; true }
                    android.view.MotionEvent.ACTION_MOVE->{ v.x=e.rawX-dx; v.y=e.rawY-dy; true }
                    else->false
                }
            } else {
                if(e.action==android.view.MotionEvent.ACTION_DOWN) on()
                if(e.action==android.view.MotionEvent.ACTION_UP || e.action==android.view.MotionEvent.ACTION_CANCEL) off()
                true
            }
        }
        return b
    }"""
    t = t.replace(old_hold, new_hold)
    print("hold ok")
else:
    print("hold diferente - manda print do hold")

# 3. botoes esquerda/direita + linha deles
if "btnEsq" not in t:
    codigo_dir = '''
    val btnEsq = hold(Button(this).apply{ text="◀"; setBackgroundColor(Color.BLUE) }, { renderer.esquerda=true }, { renderer.esquerda=false })
    val btnDir = hold(Button(this).apply{ text="▶"; setBackgroundColor(Color.BLUE) }, { renderer.direita=true }, { renderer.direita=false })
    val linhaDir = LinearLayout(this).apply{ orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER; addView(btnEsq); addView(btnDir) }
    root.addView(linhaDir, FrameLayout.LayoutParams(-2,-2).apply{ gravity=Gravity.BOTTOM or Gravity.START; bottomMargin=dp(8); leftMargin=dp(8) })
'''
    # cola depois da linha do btnFreio
    import re
    m = re.search(r"val btnFreio.*\n", t)
    if m:
        t = t[:m.end()] + codigo_dir + t[m.end():]
        print("esq/dir ok")
    else:
        t += codigo_dir
        print("esq/dir no fim")

# 4. CONFIG ⚙ + painel
if "btnConfig" not in t:
    codigo_cfg = '''
    val btnConfig = Button(this).apply{ text="⚙"; setBackgroundColor(Color.DKGRAY) }
    root.addView(btnConfig, FrameLayout.LayoutParams(dp(55),dp(55)).apply{ gravity=Gravity.TOP or Gravity.END; topMargin=dp(48); rightMargin=dp(8) })
    val seekHud = android.widget.SeekBar(this).apply{ max=100; progress=50 }
    val swManualCfg = android.widget.Switch(this).apply{ text="Manual ON / Auto OFF"; setTextColor(Color.WHITE) }
    val btnEditarHud = Button(this).apply{ text="MOVER BOTÕES: LIGAR" }
    val btnFecharCfg = Button(this).apply{ text="FECHAR" }
    val painelCfg = LinearLayout(this).apply{ orientation=LinearLayout.VERTICAL; setBackgroundColor(Color.parseColor("#EE222222")); setPadding(dp(16),dp(16),dp(16),dp(16)); visibility=android.view.View.GONE; addView(TextView(this@MainActivity).apply{ text="CONFIGURAÇÕES"; setTextColor(Color.WHITE); textSize=18f }); addView(TextView(this@MainActivity).apply{ text="Tamanho do HUD"; setTextColor(Color.WHITE) }); addView(seekHud); addView(swManualCfg); addView(btnEditarHud); addView(btnFecharCfg) }
    root.addView(painelCfg, FrameLayout.LayoutParams(dp(300),-2).apply{ gravity=Gravity.CENTER })
    btnConfig.setOnClickListener{ painelCfg.visibility = if(painelCfg.visibility==android.view.View.VISIBLE) android.view.View.GONE else android.view.View.VISIBLE }
    btnFecharCfg.setOnClickListener{ painelCfg.visibility=android.view.View.GONE; editandoHud=false; btnEditarHud.text="MOVER BOTÕES: LIGAR" }
    seekHud.setOnSeekBarChangeListener(object: android.widget.SeekBar.OnSeekBarChangeListener{ override fun onProgressChanged(s: android.widget.SeekBar?, v: Int, u: Boolean){ val e=0.6f+v/100f; listOf(btnEsq,btnDir,btnAcel,btnFreio).forEach{ it.scaleX=e; it.scaleY=e } } override fun onStartTrackingTouch(s: android.widget.SeekBar?){} override fun onStopTrackingTouch(s: android.widget.SeekBar?){} })
    btnEditarHud.setOnClickListener{ editandoHud=!editandoHud; btnEditarHud.text=if(editandoHud) "MOVER: DESLIGAR - ARRASTE OS BOTÕES" else "MOVER BOTÕES: LIGAR"; android.widget.Toast.makeText(this, if(editandoHud) "Arraste os botões!" else "Travado!", android.widget.Toast.LENGTH_SHORT).show() }
    swManualCfg.setOnCheckedChangeListener{ _, ligado -> fisica.automatico=!ligado; btnMais.visibility=if(ligado) android.view.View.VISIBLE else android.view.View.GONE; btnMenos.visibility=if(ligado) android.view.View.VISIBLE else android.view.View.GONE; btnAuto.text=if(ligado) "MANUAL" else "AUTO"; android.widget.Toast.makeText(this, if(ligado) "Câmbio MANUAL" else "Câmbio AUTO", android.widget.Toast.LENGTH_SHORT).show() }
'''
    # cola no fim do onCreate - antes do ultimo } do arquivo, tenta depois de linhaDir
    if "linhaDir" in t:
        t = t.replace("root.addView(linhaDir", codigo_cfg + "\n    root.addView(linhaDir", 1)
    else:
        t += codigo_cfg
    print("config ok")

p.write_text(t)
print("fix21 pronto")
