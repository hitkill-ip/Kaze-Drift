import pathlib, re
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
t = re.sub(r'txtVel\.text\s*=\s*".*?km/h.*?"', 'txtVel.text = "${(renderer.velocidade * 3.6f).toInt()} km/h"', t)
p.write_text(t)
print([l.strip() for l in t.split("\n") if "txtVel.text" in l])
