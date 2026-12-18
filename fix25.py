import pathlib, re

# --- MARCHA: reescreve a Fisica com histerese certa ---
pathlib.Path("app/src/main/java/com/exemplo/carro3d/CarroFisica.kt").write_text('''package com.exemplo.carro3d
class CarroFisica {
    var velocidade = 0f; var marcha = 1; var automatico = true; var rpm = 0f; var tempoTroca = 0f
    fun maxDaMarcha(m: Int) = when(m) { 1 -> 20f; 2 -> 40f; 3 -> 60f; 4 -> 100f; 5 -> 150f; else -> 150f }
    fun minDaMarcha(m: Int) = when(m) { 1 -> 0f; 2 -> 20f; 3 -> 40f; 4 -> 60f; 5 -> 100f; else -> 0f }
    fun atualizar(acelerando: Boolean, dt: Float) {
        tempoTroca -= dt
        val max = maxDaMarcha(marcha)
        if (acelerando) { velocidade += 28f * dt * (1f - velocidade / 170f); if (velocidade > max) velocidade = max }
        else { velocidade -= 12f * dt; if (velocidade < 0) velocidade = 0f }
        val faixa = maxDaMarcha(marcha) - minDaMarcha(marcha)
        rpm = if (faixa > 0) ((velocidade - minDaMarcha(marcha)) / faixa) else 0f
        if (automatico && tempoTroca <= 0f) {
            if (rpm > 0.95f && marcha < 5) { marcha++; tempoTroca = 0.7f }
            else if (rpm < 0.10f && marcha > 1 && !acelerando) { marcha--; tempoTroca = 0.7f }
        }
        if (velocidade == 0f && automatico) marcha = 1
        val f2 = maxDaMarcha(marcha) - minDaMarcha(marcha)
        rpm = if (f2 > 0) ((velocidade - minDaMarcha(marcha)) / f2).coerceIn(0f, 1f) else 0f
    }
    fun subirMarcha() { if (!automatico && marcha < 5) marcha++ }
    fun descerMarcha() { if (!automatico && marcha > 1) marcha-- }
    fun fovAtual() = 60f + (velocidade / 150f) * 25f
    fun efeitoVelocidade() = (velocidade / 150f).coerceIn(0f, 1f)
}
''')
print("fisica marcha ok")

# --- KM + MARCHA no HUD ---
p = pathlib.Path("app/src/main/java/com/exemplo/carro3d/MainActivity.kt")
t = p.read_text()
# km: 1 casa decimal, sempre da fisica
t = re.sub(r'txtVelocidade\.text\s*=\s*[^\n]+', 'txtVelocidade.text = "%.1f km/h".format(fisica.velocidade)', t)
# marcha: mostra fisica.marcha, não renderer
t = re.sub(r'txtMarcha\.text\s*=\s*[^\n]+', 'txtMarcha.text = "${fisica.marcha}a | " + if (fisica.automatico) "AUTO" else "MANUAL"', t)
# quando volta pro AUTO parado, reseta pra 1a
if "fisica.automatico=!ligado" in t:
    t = t.replace("fisica.automatico=!ligado", "fisica.automatico=!ligado; if(!ligado && fisica.velocidade < 5) fisica.marcha=1")
if "fisica.automatico = !ligado" in t:
    t = t.replace("fisica.automatico = !ligado", "fisica.automatico = !ligado; if(!ligado && fisica.velocidade < 5) fisica.marcha=1")
p.write_text(t)
print("hud km marcha ok")
for l in t.split("\n"):
    if "txtVelocidade.text" in l or "txtMarcha.text" in l: print(l.strip())
