import pathlib, re
# 1. RENDERER: comeca em MANUAL
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
t = p.read_text()
t = t.replace("var automatico = true", "var automatico = false")
p.write_text(t)
print("renderer automatico false:", "var automatico = false" in p.read_text())

# 2. MAIN: botoes mexem no renderer + fisica juntos
p2 = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t2 = p2.read_text()
# + : sobe renderer e copia pra fisica
t2 = t2.replace("fisica.subirMarcha(); renderer.marchaAtual = fisica.marcha", "if (renderer.marchaAtual < 5) renderer.marchaAtual++; fisica.marcha = renderer.marchaAtual")
t2 = t2.replace("fisica.subirMarcha()", "if (renderer.marchaAtual < 5) renderer.marchaAtual++; fisica.marcha = renderer.marchaAtual")
# - : desce renderer e copia pra fisica
t2 = t2.replace("fisica.descerMarcha(); renderer.marchaAtual = fisica.marcha", "if (renderer.marchaAtual > 1) renderer.marchaAtual--; fisica.marcha = renderer.marchaAtual")
t2 = t2.replace("fisica.descerMarcha()", "if (renderer.marchaAtual > 1) renderer.marchaAtual--; fisica.marcha = renderer.marchaAtual")
# AUTO/MANUAL: qualquer linha que troca fisica.automatico, cola sync do renderer na proxima linha (so a primeira vez por bloco)
# faz com regex flexivel pra pegar com ou sem espaco
def add_sync(m):
    line = m.group(0)
    return line + "\n            renderer.automatico = fisica.automatico"
# so aplica se ainda nao tem
if "renderer.automatico = fisica.automatico" not in t2:
    t2, n = re.subn(r"fisica\.automatico\s*=\s*[^;\n]+", add_sync, t2, count=1)
    print("sync auto aplicado:", n)
p2.write_text(t2)
print("main tem renderer sync:", "renderer.automatico = fisica.automatico" in p2.read_text())
