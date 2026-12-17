import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
t = t.replace("class MainActivity {\n var fisica = CarroFisica()\n var som = SomMotor() : Activity() {", "class MainActivity : Activity() {\n var fisica = CarroFisica()\n var som = SomMotor()")
p.write_text(t)
print("arrumado3")
