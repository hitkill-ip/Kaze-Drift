import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
t = t.replace("menu.visibility=View.GONE", "renderer.jogando=true\n   menu.visibility=View.GONE")
# tira a sobrescrita que brigava com a velocidade do renderer
t = t.replace("; renderer.velocidade=fisica.velocidade/3.6f", "")
p.write_text(t)
print("fix12 ok")
