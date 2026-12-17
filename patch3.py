import pathlib
# 1. Renderer: cria var velocidade e usa FOV dinamico
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
t = p.read_text()
t = t.replace("class CarroRenderer", "class CarroRenderer {\n var velocidade = 0f", 1)
t = t.replace("Matrix.perspectiveM(proj, 0, 60f,", "Matrix.perspectiveM(proj, 0, 60f + (velocidade / 150f) * 25f,")
p.write_text(t)
# 2. MainActivity: manda a velocidade pro renderer
p2 = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t2 = p2.read_text()
t2 = t2.replace("som.velocidade=fisica.velocidade;", "som.velocidade=fisica.velocidade; renderer.velocidade=fisica.velocidade;")
p2.write_text(t2)
print("patch3 ok - efeito midnight")
