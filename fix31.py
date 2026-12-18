import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
t = p.read_text()
# 1. adiciona marcha no renderer
if "var marchaAtual" not in t:
    t = t.replace("var velocidade = 0f", "var velocidade = 0f\n    var marchaAtual = 1\n    var automatico = true")
# 2. trava a velocidade no max da marcha
# 1a=10, 2a=40, 3a=80, 4a=120, 5a=160 km/h -> divide por 3.6 pra m/s
old = "velocidade = velocidade.coerceIn(-10f, 145f)"
new = """val maxMs = when(marchaAtual) { 1 -> 10f/3.6f; 2 -> 40f/3.6f; 3 -> 80f/3.6f; 4 -> 120f/3.6f; else -> 160f/3.6f }
        velocidade = velocidade.coerceIn(-10f, maxMs)
        if (automatico) {
            val kmh = velocidade * 3.6f
            val lim = when(marchaAtual) { 1 -> 10f; 2 -> 40f; 3 -> 80f; 4 -> 120f; else -> 160f }
            if (kmh >= lim - 0.5f && marchaAtual < 5) marchaAtual++
            if (kmh < 5f) marchaAtual = 1
        }"""
if old in t:
    t = t.replace(old, new)
    print("renderer travado ok")
else:
    print("NAO ACHOU coerceIn, manda print da linha 165")
p.write_text(t)

# 3. MainActivity: sincroniza o renderer com a fisica / botoes
p2 = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t2 = p2.read_text()
# botao + / - mexe no renderer também
t2 = t2.replace("fisica.subirMarcha()", "fisica.subirMarcha(); renderer.marchaAtual = fisica.marcha")
t2 = t2.replace("fisica.descerMarcha()", "fisica.descerMarcha(); renderer.marchaAtual = fisica.marcha")
# toda hora, manda automatico e marcha da fisica pro renderer
if "renderer.marchaAtual = fisica.marcha" not in t2:
    print("aviso: botoes nao achados")
p2.write_text(t2)
print("main sync ok")
