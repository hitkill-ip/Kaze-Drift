import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
print(t[:3000])
