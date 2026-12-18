package com.exemplo.carro3d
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
