import pathlib, re
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()

# --- 1. FECHAR não desliga o editar ---
t = t.replace('btnFecharCfg.setOnClickListener{ painelCfg.visibility=android.view.View.GONE; editandoHud=false; btnEditarHud.text="MOVER BOTÕES: LIGAR" }',
              'btnFecharCfg.setOnClickListener{ painelCfg.visibility=android.view.View.GONE }')
t = t.replace('btnFecharConfig', 'btnFecharCfg') # garante nome

# --- 2. HOLD multi-toque + arrastar o CONTAINER, não o botão ---
old = re.search(r"    fun hold\(.*?return b\n    \}", t, re.DOTALL)
if old:
    novo = '''    fun hold(b: Button, on: ()->Unit, off: ()->Unit): Button {
        var dx=0f; var dy=0f
        b.setOnTouchListener{ v, e ->
            val a = e.actionMasked
            if(editandoHud){
                // em modo editar, move o PAI (linhaPedais / linhaDir) senão o layout devolve o botão
                val pai = (v.parent as? android.view.View) ?: v
                when(a){
                    android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_POINTER_DOWN->{ dx=e.rawX-pai.x; dy=e.rawY-pai.y; true }
                    android.view.MotionEvent.ACTION_MOVE->{ pai.x=e.rawX-dx; pai.y=e.rawY-dy; true }
                    else->true
                }
            } else {
                when(a){
                    android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_POINTER_DOWN->on()
                    android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_POINTER_UP, android.view.MotionEvent.ACTION_CANCEL->off()
                }
                true
            }
        }
        return b
    }'''
    t = t[:old.start()] + novo + t[old.end():]
    print("hold multitouch ok")

# --- 3. KM: deixa só UM lugar escrevendo txtVelocidade, formatado ---
# acha todas as linhas que setam txtVelocidade e comenta as duplicadas, deixa só a com %.1f
linhas = t.split("\n")
vistos = 0
for i, l in enumerate(linhas):
    if "txtVelocidade" in l and ".text" in l:
        vistos += 1
        if vistos > 1 and "%.1f" not in l:
            linhas[i] = "// DUP REMOVIDO: " + l.strip()
        elif "%.1f" not in l and "km/h" in l:
            # formata a principal
            linhas[i] = re.sub(r'txtVelocidade\.text\s*=.*', 'txtVelocidade.text = "%.1f km/h".format(fisica.velocidade)', l)
t = "\n".join(linhas)
print("km duplicado, vistos:", vistos)

# --- 4. MARCHA travada em 1a: garante que fisica.atualizar é chamada 1x e renderer copia ---
# remove duplicatas de fisica.atualizar
oc = t.count("fisica.atualizar")
print("fisica.atualizar count:", oc)
if oc > 1:
    # mantém a primeira, comenta as outras
    parts = t.split("fisica.atualizar")
    t = parts[0] + "fisica.atualizar" + "".join([("// DUP "+ "fisica.atualizar"+x) if i>1 else ("fisica.atualizar"+x) for i,x in enumerate(parts[1:], start=1)])

p.write_text(t)
print("fix22 pronto")
