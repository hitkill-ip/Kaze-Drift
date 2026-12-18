import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
print("ANTES 74:", [l.strip() for l in t.split("\n") if "swManualCfg" in l and "automatico" in l])
print("ANTES 95:", [l.strip() for l in t.split("\n") if "if(fisica.automatico)" in l or "if (fisica.automatico)" in l])

# 1. Switch: ligado = MANUAL, então automatico = NÃO ligado
t = t.replace("fisica.automatico=!!ligado", "fisica.automatico=!ligado")
t = t.replace("fisica.automatico = !!ligado", "fisica.automatico = !ligado")

# 2. Botões + / - só aparecem no MANUAL, não no AUTO
t = t.replace("if(fisica.automatico){ btnMais.visibility", "if(!fisica.automatico){ btnMais.visibility")
t = t.replace("if (fisica.automatico) { btnMais.visibility", "if (!fisica.automatico) { btnMais.visibility")

p.write_text(t)
print("DEPOIS:")
for i,l in enumerate(t.split("\n"),1):
    if "fisica.automatico=!ligado" in l or "fisica.automatico = !ligado" in l or "!fisica.automatico" in l and "btnMais" in l:
        print(i, l.strip())
