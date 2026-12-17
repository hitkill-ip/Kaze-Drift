import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
t = t.replace("renderer = CarroRenderer(this, fisica, som)", "renderer = CarroRenderer()")
# liga a fisica no loop: depois de iniciar, ela atualiza sozinha
t = t.replace("Thread{\n    while(true){\n     Thread.sleep(100)", "Thread{\n    while(true){\n     Thread.sleep(100)\n     if(hud.visibility==View.VISIBLE) fisica.atualizar(true, 0.1f)")
p.write_text(t)
print("fix6 ok")
