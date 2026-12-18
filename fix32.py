import pathlib, re
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
# 1. antes de atualizar a fisica, copia a velocidade real do renderer pra fisica
if "fisica.velocidade = renderer.velocidade" not in t:
    t = t.replace("fisica.atualizar(", "fisica.velocidade = renderer.velocidade * 3.6f\n            fisica.atualizar(")
# 2. depois de atualizar, manda marcha + automatico pro renderer
if "renderer.automatico = fisica.automatico" not in t:
    # acha a linha do atualizar e coloca sync na linha seguinte
    t = re.sub(r"(fisica\.atualizar\([^)]*\)[^\n]*\n)", r"\1            renderer.marchaAtual = fisica.marcha\n            renderer.automatico = fisica.automatico\n", t, count=1)
print("automatico sync:", "renderer.automatico" in t)
print("velocidade sync:", "fisica.velocidade = renderer.velocidade" in t)
p.write_text(t)

p2 = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
t2 = p2.read_text()
print("renderer tem maxMs:", "maxMs" in t2)
print("renderer tem marchaAtual:", "marchaAtual" in t2)
