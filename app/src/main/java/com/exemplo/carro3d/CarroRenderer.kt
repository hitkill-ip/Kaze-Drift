package com.exemplo.carro3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class Malha(dados: FloatArray) {
    private val buf: FloatBuffer = ByteBuffer.allocateDirect(dados.size * 4)
        .order(ByteOrder.nativeOrder()).asFloatBuffer().apply { put(dados); position(0) }
    private val n = dados.size / 6

    fun desenhar(aPos: Int, aNor: Int) {
        buf.position(0)
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 24, buf)
        GLES20.glEnableVertexAttribArray(aPos)
        buf.position(3)
        GLES20.glVertexAttribPointer(aNor, 3, GLES20.GL_FLOAT, false, 24, buf)
        GLES20.glEnableVertexAttribArray(aNor)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, n)
    }
}

class CarroRenderer : GLSurfaceView.Renderer {

    // ---------- Entrada (escrita pela UI, lida pela thread GL) ----------
    @Volatile var acelerar = false
    @Volatile var freio = false
    @Volatile var esquerda = false
    @Volatile var direita = false
    @Volatile var jogando = false
    @Volatile private var pedidoPulo = false
    fun pedirPulo() { pedidoPulo = true }

    // ---------- Estado do carro ----------
    private var carroX = 0f
    private var carroY = 0f
    private var carroZ = 0f
    private var velY = 0f
    private var noChao = true
    private var heading = 0f      // graus
    var velocidade = 0f
    var marchaAtual = 1
    var automatico = false
    private val gravidade = -20f
    private var ultimo = 0L

    // ---------- GL ----------
    private var prog = 0
    private var aPos = 0
    private var aNor = 0
    private var uMVP = 0
    private var uModel = 0
    private var uColor = 0
    private var uLight = 0
    private lateinit var cubo: Malha
    private lateinit var cilindro: Malha

    private val proj = FloatArray(16)
    private val view = FloatArray(16)
    private val vp = FloatArray(16)
    private val mvp = FloatArray(16)
    private val ident = FloatArray(16)

    private val AZUL = floatArrayOf(0.08f, 0.24f, 0.78f, 1f)   // azul Bayside
    private val VIDRO = floatArrayOf(0.07f, 0.09f, 0.13f, 1f)
    private val PRETO = floatArrayOf(0.04f, 0.04f, 0.04f, 1f)
    private val PNEU = floatArrayOf(0.07f, 0.07f, 0.07f, 1f)
    private val ARO = floatArrayOf(0.65f, 0.65f, 0.70f, 1f)
    private val FAROL = floatArrayOf(1f, 0.96f, 0.72f, 1f)
    private val LANTERNA = floatArrayOf(0.92f, 0.04f, 0.04f, 1f)
    private val CHAO = floatArrayOf(0.13f, 0.55f, 0.15f, 1f)
    private val MARC1 = floatArrayOf(0.85f, 0.85f, 0.85f, 1f)
    private val MARC2 = floatArrayOf(0.85f, 0.45f, 0.10f, 1f)

    private val vertexSrc = """
        uniform mat4 uMVP;
        uniform mat4 uModel;
        attribute vec3 aPos;
        attribute vec3 aNor;
        varying vec3 vN;
        void main() {
            vN = (uModel * vec4(aNor, 0.0)).xyz;
            gl_Position = uMVP * vec4(aPos, 1.0);
        }
    """.trimIndent()

    private val fragSrc = """
        precision mediump float;
        uniform vec4 uColor;
        uniform vec3 uLight;
        varying vec3 vN;
        void main() {
            float d = max(dot(normalize(vN), uLight), 0.0);
            gl_FragColor = vec4(uColor.rgb * (0.40 + 0.60 * d), 1.0);
        }
    """.trimIndent()

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.53f, 0.77f, 0.95f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)

        val vs = compilar(GLES20.GL_VERTEX_SHADER, vertexSrc)
        val fs = compilar(GLES20.GL_FRAGMENT_SHADER, fragSrc)
        prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vs)
        GLES20.glAttachShader(prog, fs)
        GLES20.glLinkProgram(prog)
        aPos = GLES20.glGetAttribLocation(prog, "aPos")
        aNor = GLES20.glGetAttribLocation(prog, "aNor")
        uMVP = GLES20.glGetUniformLocation(prog, "uMVP")
        uModel = GLES20.glGetUniformLocation(prog, "uModel")
        uColor = GLES20.glGetUniformLocation(prog, "uColor")
        uLight = GLES20.glGetUniformLocation(prog, "uLight")

        cubo = Malha(criarCubo())
        cilindro = Malha(criarCilindro(24))
        Matrix.setIdentityM(ident, 0)
        ultimo = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val aspecto = width.toFloat() / height.coerceAtLeast(1)
        Matrix.perspectiveM(proj, 0, 60f + (velocidade / 45f) * 25f, aspecto, 0.5f, 2500f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val agora = System.nanoTime()
        var dt = (agora - ultimo) / 1_000_000_000f
        ultimo = agora
        if (dt > 0.05f) dt = 0.05f

        if (jogando) atualizar(dt)

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(prog)
        val l = floatArrayOf(0.40f, 1.0f, 0.30f)
        val len = Math.sqrt((l[0] * l[0] + l[1] * l[1] + l[2] * l[2]).toDouble()).toFloat()
        GLES20.glUniform3f(uLight, l[0] / len, l[1] / len, l[2] / len)

        // Câmera em terceira pessoa, atrás do carro
        val rad = Math.toRadians(heading.toDouble())
        val fx = sin(rad).toFloat()
        val fz = cos(rad).toFloat()
        Matrix.setLookAtM(view, 0,
            carroX - fx * 9f, carroY + 4f, carroZ - fz * 9f,
            carroX + fx * 3f, carroY + 1f, carroZ + fz * 3f,
            0f, 1f, 0f)
        Matrix.multiplyMM(vp, 0, proj, 0, view, 0)

        desenharMundo()
        desenharCarro()
    }

    // ---------- Física ----------
    private fun atualizar(dt: Float) {
        if (acelerar) velocidade += 40f * dt
        if (freio) velocidade -= 32f * dt
        if (!acelerar && !freio) velocidade -= velocidade * 0.8f * dt
        val maxMs = when(marchaAtual) { 1 -> 30f/3.6f; 2 -> 60f/3.6f; 3 -> 110f/3.6f; 4 -> 160f/3.6f; else -> 220f/3.6f }
        velocidade = velocidade.coerceIn(-10f, maxMs)
        if (automatico) { val kmh = velocidade*3.6f; val lim = when(marchaAtual){1->30f;2->60f;3->110f;4->160f;else->220f}; if (kmh >= lim-0.5f && marchaAtual<5) marchaAtual++ }

        val esterco = (velocidade / 8f).coerceIn(-1f, 1f)
        if (esquerda) heading += 100f * dt * esterco
        if (direita) heading -= 100f * dt * esterco

        val rad = Math.toRadians(heading.toDouble())
        carroX += sin(rad).toFloat() * velocidade * dt
        carroZ += cos(rad).toFloat() * velocidade * dt

        // Pulo: só se estiver no chão
        if (pedidoPulo) {
            if (noChao) {
                velY = 9f
                noChao = false
            }
            pedidoPulo = false
        }

        // Gravidade + colisão com o chão
        velY += gravidade * dt
        carroY += velY * dt
        if (carroY <= 0f) {
            carroY = 0f
            velY = 0f
            noChao = true
        } else {
            noChao = false
        }
    }

    // ---------- Desenho ----------
    private fun peca(malha: Malha, base: FloatArray,
                     tx: Float, ty: Float, tz: Float,
                     sx: Float, sy: Float, sz: Float,
                     cor: FloatArray, rotY: Float = 0f) {
        val m = base.copyOf()
        Matrix.translateM(m, 0, tx, ty, tz)
        if (rotY != 0f) Matrix.rotateM(m, 0, rotY, 0f, 1f, 0f)
        Matrix.scaleM(m, 0, sx, sy, sz)
        Matrix.multiplyMM(mvp, 0, vp, 0, m, 0)
        GLES20.glUniformMatrix4fv(uMVP, 1, false, mvp, 0)
        GLES20.glUniformMatrix4fv(uModel, 1, false, m, 0)
        GLES20.glUniform4fv(uColor, 1, cor, 0)
        malha.desenhar(aPos, aNor)
    }

    private fun desenharMundo() {
        // Chão gigante, topo exatamente em y = 0
        peca(cubo, ident, 0f, -0.5f, 0f, 3000f, 1f, 3000f, CHAO)
        // Marcadores para dar noção de movimento
        for (i in 0 until 16) {
            for (j in 0 until 16) {
                val x = -375f + i * 50f
                val z = -375f + j * 50f
                val cor = if ((i + j) % 2 == 0) MARC1 else MARC2
                peca(cubo, ident, x, 1.5f, z, 3f, 3f, 3f, cor)
            }
        }
    }

    private fun desenharCarro() {
        val c = FloatArray(16)
        Matrix.setIdentityM(c, 0)
        Matrix.translateM(c, 0, carroX, carroY, carroZ)
        Matrix.rotateM(c, 0, heading, 0f, 1f, 0f)

        // Corpo quadrado
        peca(cubo, c, 0f, 0.55f, 0f, 1.8f, 0.55f, 4.4f, AZUL)
        // Cabine
        peca(cubo, c, 0f, 1.05f, -0.2f, 1.5f, 0.5f, 2.0f, AZUL)
        // Vidros
        peca(cubo, c, 0f, 1.07f, -0.2f, 1.54f, 0.30f, 1.6f, VIDRO)
        peca(cubo, c, 0f, 1.07f, -0.2f, 1.30f, 0.30f, 2.04f, VIDRO)
        // Spoiler frontal
        peca(cubo, c, 0f, 0.30f, 2.15f, 1.9f, 0.08f, 0.30f, PRETO)

        // Rodas (eixo no X)
        val rx = floatArrayOf(-0.95f, 0.95f)
        val rz = floatArrayOf(-1.3f, 1.3f)
        for (x in rx) for (z in rz) {
            peca(cilindro, c, x, 0.38f, z, 0.76f, 0.76f, 0.28f, PNEU, 90f)
            peca(cilindro, c, x, 0.38f, z, 0.44f, 0.44f, 0.30f, ARO, 90f)
        }

        // 4 faróis redondos (frente)
        for (x in floatArrayOf(-0.74f, -0.45f, 0.45f, 0.74f)) {
            peca(cilindro, c, x, 0.62f, 2.2f, 0.26f, 0.26f, 0.07f, FAROL)
        }
        // 4 lanternas redondas (trás)
        for (x in floatArrayOf(-0.74f, -0.45f, 0.45f, 0.74f)) {
            peca(cilindro, c, x, 0.68f, -2.2f, 0.26f, 0.26f, 0.07f, LANTERNA)
        }

        // Aerofólio GT preto grande
        peca(cubo, c, -0.6f, 1.0f, -2.0f, 0.08f, 0.40f, 0.15f, PRETO)
        peca(cubo, c, 0.6f, 1.0f, -2.0f, 0.08f, 0.40f, 0.15f, PRETO)
        peca(cubo, c, 0f, 1.25f, -2.05f, 2.0f, 0.07f, 0.60f, PRETO)
        peca(cubo, c, -1.0f, 1.28f, -2.05f, 0.05f, 0.32f, 0.65f, PRETO)
        peca(cubo, c, 1.0f, 1.28f, -2.05f, 0.05f, 0.32f, 0.65f, PRETO)
    }

    // ---------- Geometria ----------
    private fun criarCubo(): FloatArray {
        val l = ArrayList<Float>()
        val faces = arrayOf(
            floatArrayOf(1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f),
            floatArrayOf(-1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f),
            floatArrayOf(0f, 1f, 0f, 1f, 0f, 0f, 0f, 0f, 1f),
            floatArrayOf(0f, -1f, 0f, 1f, 0f, 0f, 0f, 0f, 1f),
            floatArrayOf(0f, 0f, 1f, 1f, 0f, 0f, 0f, 1f, 0f),
            floatArrayOf(0f, 0f, -1f, 1f, 0f, 0f, 0f, 1f, 0f)
        )
        val ca = floatArrayOf(-1f, 1f, 1f, -1f)
        val cb = floatArrayOf(-1f, -1f, 1f, 1f)
        for (f in faces) {
            for (i in intArrayOf(0, 1, 2, 0, 2, 3)) {
                val a = ca[i]
                val b = cb[i]
                l.add(f[0] * 0.5f + f[3] * 0.5f * a + f[6] * 0.5f * b)
                l.add(f[1] * 0.5f + f[4] * 0.5f * a + f[7] * 0.5f * b)
                l.add(f[2] * 0.5f + f[5] * 0.5f * a + f[8] * 0.5f * b)
                l.add(f[0]); l.add(f[1]); l.add(f[2])
            }
        }
        return l.toFloatArray()
    }

    // Cilindro com eixo no Z, raio 0.5, comprimento 1
    private fun criarCilindro(seg: Int): FloatArray {
        val l = ArrayList<Float>()
        fun v(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float) {
            l.add(x); l.add(y); l.add(z); l.add(nx); l.add(ny); l.add(nz)
        }
        for (i in 0 until seg) {
            val a0 = 2.0 * Math.PI * i / seg
            val a1 = 2.0 * Math.PI * (i + 1) / seg
            val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
            val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
            // lateral
            v(0.5f * c0, 0.5f * s0, -0.5f, c0, s0, 0f)
            v(0.5f * c1, 0.5f * s1, -0.5f, c1, s1, 0f)
            v(0.5f * c1, 0.5f * s1, 0.5f, c1, s1, 0f)
            v(0.5f * c0, 0.5f * s0, -0.5f, c0, s0, 0f)
            v(0.5f * c1, 0.5f * s1, 0.5f, c1, s1, 0f)
            v(0.5f * c0, 0.5f * s0, 0.5f, c0, s0, 0f)
            // tampas
            for (sg in floatArrayOf(1f, -1f)) {
                v(0f, 0f, 0.5f * sg, 0f, 0f, sg)
                v(0.5f * c0, 0.5f * s0, 0.5f * sg, 0f, 0f, sg)
                v(0.5f * c1, 0.5f * s1, 0.5f * sg, 0f, 0f, sg)
            }
        }
        return l.toFloatArray()
    }

    private fun compilar(tipo: Int, src: String): Int {
        val s = GLES20.glCreateShader(tipo)
        GLES20.glShaderSource(s, src)
        GLES20.glCompileShader(s)
        return s
    }
}
