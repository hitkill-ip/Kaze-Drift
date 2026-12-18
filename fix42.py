import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
t = p.read_text()
# limites novos: 1a 30, 2a 60, 3a 110, 4a 160, 5a 220
t = t.replace(
    "val maxMs = when(marchaAtual) { 1 -> 20f/3.6f; 2 -> 40f/3.6f; 3 -> 80f/3.6f; 4 -> 120f/3.6f; else -> 160f/3.6f }",
    "val maxMs = when(marchaAtual) { 1 -> 30f/3.6f; 2 -> 60f/3.6f; 3 -> 110f/3.6f; 4 -> 160f/3.6f; else -> 220f/3.6f }"
)
t = t.replace(
    "val lim = when(marchaAtual){1->20f;2->40f;3->80f;4->120f;else->160f}",
    "val lim = when(marchaAtual){1->30f;2->60f;3->110f;4->160f;else->220f}"
)
p.write_text(t)
print("max 220:", "220f/3.6f" in p.read_text())
print("lim 220:", "else->220f" in p.read_text())
