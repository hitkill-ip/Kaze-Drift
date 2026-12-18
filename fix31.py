import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
# mostra onde o renderer anda
for i,l in enumerate(t.split("\n")):
    if "renderer.velocidade" in l: print(i+1, l.strip())
