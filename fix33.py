import pathlib, re
# --- 1. RENDERER: trava pela linha do coerceIn ---
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
lines = p.read_text().splitlines()
out=[]
travou=False
for line in lines:
    if "coerceIn(-10f, 145f)" in line and not travou:
        indent = line[:len(line)-len(line.lstrip())]
        out.append(indent + "val maxMs = when(marchaAtual) { 1 -> 10f/3.6f; 2 -> 40f/3.6f; 3 -> 80f/3.6f; 4 -> 120f/3.6f; else -> 160f/3.6f }")
        out.append(indent + "velocidade = velocidade.coerceIn(-10f, maxMs)")
        out.append(indent + "if (automatico) { val kmh = velocidade*3.6f; val lim = when(marchaAtual){1->10f;2->40f;3->80f;4->120f;else->160f}; if (kmh >= lim-0.5f && marchaAtual<5) marchaAtual++ }")
        travou=True
    else:
        out.append(line)
p.write_text("\n".join(out)+"\n")
print("renderer travou:", travou)

# --- 2. MAIN: quando troca AUTO/MANUAL, manda pro renderer ---
p2 = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t2 = p2.read_text()
# acha qualquer linha que mexe em fisica.automatico e duplica pro renderer
if "renderer.automatico" not in t2:
    t2 = re.sub(r"(fisica\.automatico\s*=\s*[^\n]+)", r"\1\n            renderer.automatico = fisica.automatico\n            renderer.marchaAtual = fisica.marcha", t2)
    print("main automatico sync adicionado")
else:
    print("main ja tinha renderer.automatico")
p2.write_text(t2)
print("main tem renderer.automatico:", "renderer.automatico" in p2.read_text())
