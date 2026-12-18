import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
t = p.read_text()
t = t.replace("velocidade += 35f * dt", "velocidade += 40f * dt")
# se ainda estiver em 20f (caso o fix40 nao tenha aplicado), garante 40f
t = t.replace("velocidade += 20f * dt", "velocidade += 40f * dt")
p.write_text(t)
print("aceleracao 40f:", "40f * dt" in p.read_text())
