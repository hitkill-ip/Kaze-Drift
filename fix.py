import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
t = p.read_text()
t = t.replace("class CarroRenderer {\n var velocidade", "class CarroRenderer : GLSurfaceView.Renderer {\n var velocidade")
# Se tiver duplicado, limpa
t = t.replace("class CarroRenderer : GLSurfaceView.Renderer : GLSurfaceView.Renderer", "class CarroRenderer : GLSurfaceView.Renderer")
p.write_text(t)
print("arrumado")
print([l for l in t.splitlines()[:5]])
