import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
lines = p.read_text().splitlines()
# apaga as linhas 56 e 57 (indice 55,56) que usam antes de criar
del lines[55:57]
p.write_text("\n".join(lines)+"\n")
print("fix10 ok")
