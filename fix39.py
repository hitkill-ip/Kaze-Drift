import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
t = p.read_text()
print("tem 45f:", "coerceIn(-10f, 45f)" in t)
print("tem maxMs:", "maxMs" in t)
if "maxMs" not in t:
    t = t.replace(
        "velocidade = velocidade.coerceIn(-10f, 45f)",
        "val maxMs = when(marchaAtual) { 1 -> 10f/3.6f; 2 -> 40f/3.6f; 3 -> 80f/3.6f; 4 -> 120f/3.6f; else -> 160f/3.6f }\n        velocidade = velocidade.coerceIn(-10f, maxMs)\n        if (automatico) { val kmh = velocidade*3.6f; val lim = when(marchaAtual){1->10f;2->40f;3->80f;4->120f;else->160f}; if (kmh >= lim-0.5f && marchaAtual<5) marchaAtual++ }"
    )
    p.write_text(t)
print("agora tem maxMs:", "maxMs" in p.read_text())
