import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
t = p.read_text()
print("antes tem maxMs:", "maxMs" in t)
print("tem coerceIn 145:", "coerceIn(-10f, 145f)" in t)
if "maxMs" not in t and "coerceIn(-10f, 145f)" in t:
    t = t.replace(
        "velocidade = velocidade.coerceIn(-10f, 145f)",
        "val maxMs = when(marchaAtual) { 1 -> 10f/3.6f; 2 -> 40f/3.6f; 3 -> 80f/3.6f; 4 -> 120f/3.6f; else -> 160f/3.6f }\n        velocidade = velocidade.coerceIn(-10f, maxMs)"
    )
    p.write_text(t)
    print("trava aplicada")
print("depois tem maxMs:", "maxMs" in p.read_text())
