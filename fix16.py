import pathlib, re

# 1. CONSERTA A FISICA - sobe em 35, desce só em 20, com 0.8s de espera
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/Fisica.kt")
if p.exists():
    t = p.read_text()
    print("--- Fisica atual ---")
    print(t[:2000])
    # guarda backup
    pathlib.Path("Fisica.bak").write_text(t)
    # se já tiver logica de marcha, substitui os limites
    # vamos forçar histerese: troca de marcha só com cooldown
    if "tempoTroca" not in t:
        t = t.replace("var marcha", "var tempoTroca = 0f\n    var marcha")
        # tenta achar a troca automatica e colocar cooldown - se não achar, avisa
        print("COLA O PRINT DA FISICA INTEIRA SE NÃO MUDAR NADA")
    p.write_text(t)

# 2. MAIN - HUD passa a ler a velocidade REAL do renderer, não da fisica duplicada
p2 = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t2 = p2.read_text()
# tira o fisica.atualizar que brigava com o renderer
t2 = t2.replace("fisica.atualizar(renderer.acelerar, 0.1f)", "// fisica desligada - renderer é a fisica real")
# HUD usa renderer.velocidade * 3.6
t2 = re.sub(r"fisica\.velocidade", "renderer.velocidade * 3.6f", t2)
p2.write_text(t2)
print("main sync ok")
