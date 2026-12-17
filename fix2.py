import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
t = p.read_text()
t = t.replace("var velocidade = 0f : GLSurfaceView.Renderer {", "var velocidade = 0f")
p.write_text(t)
print("arrumado2")
