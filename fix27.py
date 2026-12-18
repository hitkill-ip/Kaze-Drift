import pathlib
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
# antes
print([l.strip() for l in t.split("\n") if "txtVel.text" in l])
# depois - inteiro, da fisica, sem decimal
t = t.replace('txtVel.text="${renderer.velocidade * 3.6f.toInt()} km/h"', 'txtVel.text="${fisica.velocidade.toInt()} km/h"')
# se tiver variação de espaço, cobre também
import re
t = re.sub(r'txtVel\.text\s*=\s*".*?km/h.*?"', 'txtVel.text="${fisica.velocidade.toInt()} km/h"', t)
p.write_text(t)
print("depois:")
print([l.strip() for l in t.split("\n") if "txtVel.text" in l])
