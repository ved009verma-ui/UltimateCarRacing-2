package com.ultimate.carracing

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.Random
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.max
import kotlin.math.min

class RaceView(context: Context, val mode: Int) : GLSurfaceView(context), GLSurfaceView.Renderer {
    companion object { const val MODE_TRAFFIC = 0; const val MODE_COMPETITION = 1 }
    @Volatile var steer = 0f
    @Volatile var nitro = false
    @Volatile var paused = false
    @Volatile var score = 0
    @Volatile var onHud: ((Int, Int, Boolean) -> Unit)? = null
    @Volatile var onGameOver: (() -> Unit)? = null
    private var program = 0
    private var pos = 0
    private var color = 0
    private var playerX = 0f
    private var roadScroll = 0f
    private var speed = 0.34f
    private var tick = 0
    private var crashed = false
    private var lastHud = 0L
    private val random = Random()
    private data class Rival(var x: Float, var z: Float, var color: FloatArray)
    private val rivals = mutableListOf<Rival>()

    init { setEGLContextClientVersion(2); setRenderer(this); renderMode = RENDERMODE_CONTINUOUSLY; isFocusable = true }
    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.38f, 0.68f, 0.88f, 1f)
        val vertex = "attribute vec3 aPos; uniform vec4 uColor; varying vec4 vColor; void main(){ gl_Position=vec4(aPos,1.0); vColor=uColor; }"
        val fragment = "precision mediump float; varying vec4 vColor; void main(){ gl_FragColor=vColor; }"
        val vs = shader(GLES20.GL_VERTEX_SHADER, vertex); val fs = shader(GLES20.GL_FRAGMENT_SHADER, fragment)
        program = GLES20.glCreateProgram(); GLES20.glAttachShader(program, vs); GLES20.glAttachShader(program, fs); GLES20.glLinkProgram(program)
        pos = GLES20.glGetAttribLocation(program, "aPos"); color = GLES20.glGetUniformLocation(program, "uColor")
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        if (rivals.isEmpty()) repeat(4) { rivals.add(Rival(if (it % 2 == 0) -.42f else .42f, .2f + it * .42f, carColor(it))) }
    }
    private fun shader(type: Int, source: String): Int { val s = GLES20.glCreateShader(type); GLES20.glShaderSource(s, source); GLES20.glCompileShader(s); return s }
    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) { GLES20.glViewport(0, 0, width, height) }
    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)
        if (!paused && !crashed) update()
        drawWorld()
        drawCar(playerX, -.67f, floatArrayOf(.08f, .28f, .92f, 1f), .13f)
        rivals.forEach { drawCar(it.x, it.z, it.color, .105f + (1f - it.z) * .025f) }
        val now = System.currentTimeMillis(); if (now - lastHud > 250) { lastHud = now; onHud?.invoke(score, (speed * 300).toInt(), crashed) }
    }
    private fun update() {
        tick++
        val boost = if (nitro) 1.8f else 1f
        speed = min(.78f, .34f * boost)
        playerX = (playerX + steer * .025f).coerceIn(-.72f, .72f)
        roadScroll = (roadScroll + speed * .025f) % .22f
        score += if (tick % 5 == 0) 1 else 0
        rivals.forEach { r ->
            r.z -= speed * .008f
            if (r.z < -.92f) { r.z = 1.15f + random.nextFloat() * .5f; r.x = if (random.nextBoolean()) -.43f else .43f }
            if (r.z < -.54f && r.z > -.78f && kotlin.math.abs(r.x - playerX) < .20f) { crashed = true; onGameOver?.invoke() }
        }
    }
    private fun drawWorld() {
        rect(-1f, -1f, 1f, 1f, floatArrayOf(.19f,.55f,.25f,1f), 0f)
        // Perspective road, shoulders and lane markings.
        quad(-.25f, 1f, .25f, 1f, .88f, -1f, -.88f, -1f, floatArrayOf(.20f,.20f,.22f,1f))
        quad(-.29f, 1f, -.25f, 1f, -.88f, -1f, -.94f, -1f, floatArrayOf(.92f,.92f,.86f,1f))
        quad(.25f, 1f, .29f, 1f, .94f, -1f, .88f, -1f, floatArrayOf(.92f,.92f,.86f,1f))
        for (i in 0..7) {
            val y = -1f + ((i * .28f + roadScroll) % 2.1f)
            val half = .012f + (1f - y) * .006f
            rect(-half, y, half, y + .12f, floatArrayOf(1f,.92f,.55f,1f), 0f)
        }
        // distant scenery blocks give a simple low-poly 3D perspective
        for (i in 0..5) { val y = -.9f + i * .36f; val w = .06f + i * .018f; rect(-.55f-w, y, -.55f+w, y+.15f, floatArrayOf(.12f,.38f,.17f,1f), 0f); rect(.55f-w, y+.1f, .55f+w, y+.25f, floatArrayOf(.12f,.38f,.17f,1f), 0f) }
    }
    private fun carColor(i: Int) = when(i % 4) { 0 -> floatArrayOf(.88f,.12f,.10f,1f); 1 -> floatArrayOf(.95f,.65f,.08f,1f); 2 -> floatArrayOf(.12f,.75f,.72f,1f); else -> floatArrayOf(.65f,.16f,.78f,1f) }
    private fun drawCar(x: Float, y: Float, c: FloatArray, s: Float) {
        val bodyW = s; val bodyH = s * 1.55f
        rect(x-bodyW, y-bodyH, x+bodyW, y+bodyH, c, 0f)
        rect(x-bodyW*.68f, y+bodyH*.15f, x+bodyW*.68f, y+bodyH*.72f, floatArrayOf(.12f,.20f,.28f,1f), 0f)
        rect(x-bodyW*.78f, y-bodyH*.9f, x-bodyW*.42f, y-bodyH*.55f, floatArrayOf(.03f,.03f,.04f,1f), 0f)
        rect(x+bodyW*.42f, y-bodyH*.9f, x+bodyW*.78f, y-bodyH*.55f, floatArrayOf(.03f,.03f,.04f,1f), 0f)
        rect(x-bodyW*.78f, y+bodyH*.55f, x-bodyW*.42f, y+bodyH*.9f, floatArrayOf(.03f,.03f,.04f,1f), 0f)
        rect(x+bodyW*.42f, y+bodyH*.55f, x+bodyW*.78f, y+bodyH*.9f, floatArrayOf(.03f,.03f,.04f,1f), 0f)
    }
    private fun rect(l: Float,b: Float,r: Float,t: Float,c: FloatArray, unused: Float) = quad(l,b,r,b,r,t,l,t,c)
    private fun quad(x1:Float,y1:Float,x2:Float,y2:Float,x3:Float,y3:Float,x4:Float,y4:Float,c:FloatArray) {
        val data = floatArrayOf(x1,y1,0f,x2,y2,0f,x3,y3,0f,x1,y1,0f,x3,y3,0f,x4,y4,0f)
        val fb: FloatBuffer = ByteBuffer.allocateDirect(data.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer(); fb.put(data).position(0)
        GLES20.glVertexAttribPointer(pos,3,GLES20.GL_FLOAT,false,0,fb); GLES20.glEnableVertexAttribArray(pos); GLES20.glUniform4fv(color,1,c,0); GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,6)
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (crashed && event.action == MotionEvent.ACTION_DOWN) { crashed=false; score=0; tick=0; playerX=0f; rivals.forEachIndexed { i,r -> r.z=.2f+i*.42f } }
        return true
    }
}
