import pathlib

# ===== 4. FISICA AUTO - sem loop =====
pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroFisica.kt").write_text('''package com.exemplo.carro3d
class CarroFisica {
    var velocidade = 0f; var marcha = 1; var automatico = true; var rpm = 0f; var tempoTroca = 0f
    fun maxDaMarcha(m: Int) = when(m) { 1 -> 20f; 2 -> 40f; 3 -> 60f; 4 -> 100f; 5 -> 150f; else -> 150f }
    fun minDaMarcha(m: Int) = when(m) { 1 -> 0f; 2 -> 20f; 3 -> 40f; 4 -> 60f; 5 -> 100f; else -> 0f }
    fun atualizar(acelerando: Boolean, dt: Float) {
        tempoTroca -= dt
        val max = maxDaMarcha(marcha)
        if (acelerando) { velocidade += 28f * dt * (1f - velocidade / 170f); if (velocidade > max) velocidade = max }
        else { velocidade -= 12f * dt; if (velocidade < 0) velocidade = 0f }
        val faixa = maxDaMarcha(marcha) - minDaMarcha(marcha)
        rpm = if (faixa > 0) ((velocidade - minDaMarcha(marcha)) / faixa) else 0f
        if (automatico && tempoTroca <= 0f) {
            if (rpm > 0.95f && marcha < 5) { marcha++; tempoTroca = 0.7f }
            else if (rpm < 0.10f && marcha > 1 && !acelerando) { marcha--; tempoTroca = 0.7f }
        }
        val f2 = maxDaMarcha(marcha) - minDaMarcha(marcha)
        rpm = if (f2 > 0) ((velocidade - minDaMarcha(marcha)) / f2).coerceIn(0f, 1f) else 0f
    }
    fun subirMarcha() { if (!automatico && marcha < 5) marcha++ }
    fun descerMarcha() { if (!automatico && marcha > 1) marcha-- }
    fun fovAtual() = 60f + (velocidade / 150f) * 25f
    fun efeitoVelocidade() = (velocidade / 150f).coerceIn(0f, 1f)
}
''')
print("4 fisica ok")

# ===== 2+3. LAYOUT =====
lp = pathlib.Path("app/src/main/res/layout/activity_main.xml")
t = lp.read_text()
def add(idc, xml):
    global t
    if idc not in t:
        idx = t.rfind("</"); t = t[:idx] + xml + t[idx:]; print("layout add", idc)
add("btnEsquerda", '<Button android:id="@+id/btnEsquerda" android:text="◀" android:textSize="28sp" android:layout_width="80dp" android:layout_height="80dp" android:layout_gravity="bottom|left" android:layout_marginLeft="16dp" android:layout_marginBottom="16dp" android:background="#CC0000FF" android:textColor="#FFFFFF"/><Button android:id="@+id/btnDireita" android:text="▶" android:textSize="28sp" android:layout_width="80dp" android:layout_height="80dp" android:layout_gravity="bottom|left" android:layout_marginLeft="110dp" android:layout_marginBottom="16dp" android:background="#CC0000FF" android:textColor="#FFFFFF"/>')
add("btnConfig", '<Button android:id="@+id/btnConfig" android:text="⚙" android:textSize="24sp" android:layout_width="55dp" android:layout_height="55dp" android:layout_gravity="top|right" android:layout_marginTop="10dp" android:layout_marginRight="10dp" android:background="#AA000000" android:textColor="#FFFFFF"/><LinearLayout android:id="@+id/painelConfig" android:orientation="vertical" android:layout_width="300dp" android:layout_height="wrap_content" android:layout_gravity="center" android:background="#EE222222" android:padding="16dp" android:visibility="gone"><TextView android:text="CONFIGURAÇÕES" android:textColor="#FFFFFF" android:textSize="18sp" android:textStyle="bold"/><TextView android:text="Tamanho do HUD" android:textColor="#FFFFFF" android:layout_marginTop="12dp"/><SeekBar android:id="@+id/seekHud" android:layout_width="match_parent" android:layout_height="wrap_content" android:max="100" android:progress="50"/><TextView android:text="Câmbio" android:textColor="#FFFFFF" android:layout_marginTop="12dp"/><Switch android:id="@+id/switchManual" android:text="Manual ON / Auto OFF" android:textColor="#FFFFFF"/><Button android:id="@+id/btnEditarHud" android:text="MOVER BOTÕES: LIGAR" android:layout_marginTop="12dp"/><Button android:id="@+id/btnFecharConfig" android:text="FECHAR" android:layout_marginTop="8dp"/></LinearLayout><Button android:id="@+id/btnMarchaMais" android:text="+" android:textSize="24sp" android:layout_width="60dp" android:layout_height="60dp" android:layout_gravity="bottom|right" android:layout_marginRight="16dp" android:layout_marginBottom="120dp" android:background="#CCFF8800" android:textColor="#FFFFFF" android:visibility="gone"/><Button android:id="@+id/btnMarchaMenos" android:text="-" android:textSize="24sp" android:layout_width="60dp" android:layout_height="60dp" android:layout_gravity="bottom|right" android:layout_marginRight="90dp" android:layout_marginBottom="120dp" android:background="#CCFF8800" android:textColor="#FFFFFF" android:visibility="gone"/>')
lp.write_text(t)
print("layout ok")

# ===== 2+3. MAIN =====
mp = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
m = mp.read_text()
# garante jogando
if "renderer.jogando=true" not in m and "jogando = true" not in m:
    m = m.replace("menu.visibility", "renderer.jogando=true\n menu.visibility", 1)
# garante esquerda/direita
if "btnEsquerda" not in m:
    cod_esq = '''
    val btnEsq = findViewById<Button>(R.id.btnEsquerda); val btnDir = findViewById<Button>(R.id.btnDireita)
    fun segura(b: Button, set: (Boolean)->Unit){ b.setOnTouchListener{_,e-> when(e.action){ MotionEvent.ACTION_DOWN->{set(true); true} MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL->{set(false); true} else->false } } }
    segura(btnEsq){ renderer.esquerda = it }; segura(btnDir){ renderer.direita = it }
'''
    m = m.replace("thread {", cod_esq + "\n thread {", 1) if "thread {" in m else m + cod_esq
    print("main esq/dir ok")
# garante config
if "btnConfig" not in m:
    cod_cfg = '''
    var editandoHud = false
    val btnConfig = findViewById<Button>(R.id.btnConfig); val painelCfg = findViewById<android.view.View>(R.id.painelConfig); val seekHud = findViewById<android.widget.SeekBar>(R.id.seekHud); val swManual = findViewById<android.widget.Switch>(R.id.switchManual); val btnEditarHud = findViewById<Button>(R.id.btnEditarHud); val btnFecharCfg = findViewById<Button>(R.id.btnFecharConfig); val btnMmais = findViewById<Button>(R.id.btnMarchaMais); val btnMmenos = findViewById<Button>(R.id.btnMarchaMenos)
    btnConfig.setOnClickListener{ painelCfg.visibility = if(painelCfg.visibility==android.view.View.VISIBLE) android.view.View.GONE else android.view.View.VISIBLE }
    btnFecharCfg.setOnClickListener{ painelCfg.visibility = android.view.View.GONE; editandoHud=false; btnEditarHud.text="MOVER BOTÕES: LIGAR" }
    seekHud.setOnSeekBarChangeListener(object: android.widget.SeekBar.OnSeekBarChangeListener{ override fun onProgressChanged(s: android.widget.SeekBar?, v: Int, u: Boolean){ val e=0.6f+v/100f; listOf(R.id.btnEsquerda,R.id.btnDireita,R.id.btnAcelerar,R.id.btnFreio).forEach{ id-> findViewById<android.view.View>(id)?.let{ it.scaleX=e; it.scaleY=e } } } override fun onStartTrackingTouch(s: android.widget.SeekBar?){} override fun onStopTrackingTouch(s: android.widget.SeekBar?){} })
    btnEditarHud.setOnClickListener{ editandoHud=!editandoHud; btnEditarHud.text=if(editandoHud) "MOVER: DESLIGAR" else "MOVER BOTÕES: LIGAR"; android.widget.Toast.makeText(this, if(editandoHud) "Arraste os botões!" else "Travado!", android.widget.Toast.LENGTH_SHORT).show() }
    swManual.setOnCheckedChangeListener{ _, ligado -> fisica.automatico = !ligado; btnMmais.visibility=if(ligado) android.view.View.VISIBLE else android.view.View.GONE; btnMmenos.visibility=if(ligado) android.view.View.VISIBLE else android.view.View.GONE; android.widget.Toast.makeText(this, if(ligado) "Câmbio MANUAL" else "Câmbio AUTO", android.widget.Toast.LENGTH_SHORT).show() }
    btnMmais.setOnClickListener{ fisica.subirMarcha() }; btnMmenos.setOnClickListener{ fisica.descerMarcha() }
'''
    m = m.replace("thread {", cod_cfg + "\n thread {", 1) if "thread {" in m else m + cod_cfg
    print("main config ok")
# garante fisica.atualizar + sync renderer
if "fisica.atualizar" not in m:
    m = m.replace("thread {", "thread { fisica.atualizar(renderer.acelerar, 0.1f); renderer.velocidade=fisica.velocidade/3.6f", 1)
mp.write_text(m)
print("TUDO OK")
