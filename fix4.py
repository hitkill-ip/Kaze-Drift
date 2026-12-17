import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
t = p.read_text()
# tira a var que eu criei
t = t.replace(" var velocidade = 0f\n", "", 1)
# usa a velocidade dele mesmo, que vai até 45, pro FOV
t = t.replace("60f + (velocidade / 150f) * 25f", "60f + (velocidade / 45f) * 25f")
p.write_text(t)
# tira o renderer.velocidade do MainActivity, senao ele quebra a fisica
p2 = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t2 = p2.read_text()
t2 = t2.replace(" renderer.velocidade=fisica.velocidade;", "")
p2.write_text(t2)
print("fix4 ok")
