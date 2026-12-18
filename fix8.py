import pathlib, re
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
lines = p.read_text().splitlines()
out=[]
for l in lines:
    if "virar" in l: continue
    if "oldIniciar" in l: continue
    if "t2 = t.replace" in l: continue
    if "t = t2" in l: continue
    if "btnEsq" in l or "btnDir" in l: continue
    out.append(l)
t="\n".join(out)
# tira Esq/Dir da linha de pedais
t=t.replace("addView(btnEsq); addView(btnDir); ", "")
# mostra pedais quando iniciar
t=t.replace("hud.visibility=View.VISIBLE", "hud.visibility=View.VISIBLE\n   linhaPedais.visibility=View.VISIBLE")
p.write_text(t)
print("fix8 ok")
