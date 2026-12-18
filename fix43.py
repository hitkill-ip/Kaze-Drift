import pathlib, re
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroRenderer.kt")
linhas = p.read_text().splitlines()
for i, l in enumerate(linhas):
    if "val maxMs" in l:
        linhas[i] = "        val maxMs = when(marchaAtual) { 1 -> 30f/3.6f; 2 -> 60f/3.6f; 3 -> 110f/3.6f; 4 -> 160f/3.6f; else -> 220f/3.6f }"
        print("trocou maxMs linha", i+1)
    if "val lim" in l:
        linhas[i] = re.sub(r"when\(marchaAtual\)\{.*?\}", "when(marchaAtual){1->30f;2->60f;3->110f;4->160f;else->220f}", l)
        print("trocou lim linha", i+1, "->", linhas[i].strip()[:120])
p.write_text("\n".join(linhas)+"\n")
print("confere 220:", "220f" in p.read_text())
