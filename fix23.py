import pathlib, re

# 1. RENDERER: para de ter física própria, só obedece a Fisica
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
t = p.read_text()
# tira a integração de velocidade dele - deixa só posição
t = re.sub(r"if \(acelerar\).*?velocidade.*?\n", "", t, count=1)
t = t.replace("if (freio) velocidade", "// freio na Fisica, nao aqui\n        // if (freio) velocidade")
# garante que ele não zera / não limita velocidade
t = t.replace("velocidade = velocidade.coerceIn", "// velocidade vem da Fisica\n        // velocidade = velocidade.coerceIn")
p.write_text(t)
print("renderer sem fisica propria")

# 2. MAIN: HUD só Fisica, formatado, 1x só
m = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
mt = m.read_text()
# volta HUD pra fisica
mt = mt.replace("renderer.velocidade * 3.6f", "fisica.velocidade")
mt = mt.replace("renderer.velocidade*3.6f", "fisica.velocidade")
# formata todo txtVelocidade pra 1 casa
mt = re.sub(r'txtVelocidade\.text\s*=\s*".*?"', 'txtVelocidade.text = "%.1f km/h".format(fisica.velocidade)', mt)
mt = re.sub(r'txtVelocidade\.text\s*=\s*.*km/h.*', 'txtVelocidade.text = "%.1f km/h".format(fisica.velocidade)', mt)
# garante 1 fisica.atualizar + sync
if "fisica.atualizar" not in mt:
    mt = mt.replace("thread {", "thread { fisica.atualizar(renderer.acelerar, 0.1f); renderer.velocidade=fisica.velocidade/3.6f", 1)
# FECHAR não desliga editar - de novo, pra garantir
mt = mt.replace("editandoHud=false; btnEditarHud.text", "btnEditarHud.text")
m.write_text(mt)
print("main hud unico ok")
print("--- txtVelocidade ---")
for l in mt.split("\n"):
    if "txtVelocidade.text" in l: print(l.strip())
