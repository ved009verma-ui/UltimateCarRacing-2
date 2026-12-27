package com.ultimate.carracing

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var game: RaceView
    private lateinit var hud: TextView
    private lateinit var menu: LinearLayout
    private var mode = RaceView.MODE_TRAFFIC

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        showMenu()
    }

    private fun showMenu() {
        root = FrameLayout(this)
        root.setBackgroundColor(0xff101827.toInt())
        val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(24, 16, 24, 16) }
        val title = TextView(this).apply { text = "ULTIMATE CAR RACING"; textSize = 30f; setTextColor(-1); gravity = Gravity.CENTER; setPadding(8, 12, 8, 22) }
        val sub = TextView(this).apply { text = "Choose your race mode"; textSize = 18f; setTextColor(0xffcbd5e1.toInt()); gravity = Gravity.CENTER; setPadding(8, 4, 8, 18) }
        panel.addView(title); panel.addView(sub)
        panel.addView(menuButton("TRAFFIC RACING", "Dodge traffic and survive" ) { startGame(RaceView.MODE_TRAFFIC) })
        panel.addView(menuButton("AI COMPETITION", "Race against computer cars") { startGame(RaceView.MODE_COMPETITION) })
        val note = TextView(this).apply { text = "Landscape • Touch controls • Offline game"; textSize = 13f; setTextColor(0xff94a3b8.toInt()); gravity = Gravity.CENTER; setPadding(8, 20, 8, 4) }
        panel.addView(note)
        root.addView(panel, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    private fun menuButton(label: String, detail: String, action: () -> Unit): Button = Button(this).apply {
        text = "$label\n$detail"; textSize = 16f; isAllCaps = false; setTextColor(-1); setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff2563eb.toInt()))
        setOnClickListener { action() }
        val p = LinearLayout.LayoutParams(320, 76); p.setMargins(8, 8, 8, 8); layoutParams = p
    }

    private fun startGame(selectedMode: Int) {
        mode = selectedMode
        root = FrameLayout(this)
        game = RaceView(this, mode)
        root.addView(game, FrameLayout.LayoutParams(-1, -1))
        hud = TextView(this).apply { textSize = 16f; setTextColor(-1); setPadding(16, 10, 16, 10); setBackgroundColor(0x66000000) }
        root.addView(hud, FrameLayout.LayoutParams(-1, 52, Gravity.TOP))
        val left = controlButton("◀")
        val right = controlButton("▶")
        val nitro = controlButton("NITRO")
        val pause = controlButton("Ⅱ")
        addControl(left, Gravity.BOTTOM or Gravity.START, 18, 18, 76, 70) { game.steer = -1f }
        addControl(right, Gravity.BOTTOM or Gravity.START, 106, 18, 76, 70) { game.steer = 1f }
        addControl(nitro, Gravity.BOTTOM or Gravity.END, 104, 18, 104, 70) { game.nitro = true }
        addControl(pause, Gravity.BOTTOM or Gravity.END, 18, 18, 76, 70) { game.paused = !game.paused }
        left.setOnTouchListener { _, e -> game.steer = if (e.action == MotionEvent.ACTION_UP || e.action == MotionEvent.ACTION_CANCEL) 0f else -1f; true }
        right.setOnTouchListener { _, e -> game.steer = if (e.action == MotionEvent.ACTION_UP || e.action == MotionEvent.ACTION_CANCEL) 0f else 1f; true }
        nitro.setOnTouchListener { _, e -> game.nitro = e.action != MotionEvent.ACTION_UP && e.action != MotionEvent.ACTION_CANCEL; true }
        setContentView(root)
        game.onHud = { score, speed, over -> runOnUiThread { hud.text = if (over) "CRASH!  Score: $score     Tap game to restart" else "Score: $score     Speed: $speed km/h     ${if (mode == RaceView.MODE_TRAFFIC) "TRAFFIC" else "COMPETITION"}" } }
        game.onGameOver = { runOnUiThread { hud.text = "CRASH! Score: ${game.score}   •   Tap screen to restart" } }
    }

    private fun controlButton(textValue: String) = Button(this).apply { text = textValue; textSize = 18f; isAllCaps = false; setTextColor(-1); alpha = .88f; setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff1e293b.toInt())) }
    private fun addControl(v: View, gravity: Int, x: Int, y: Int, w: Int, h: Int, click: () -> Unit) {
        val lp = FrameLayout.LayoutParams(w, h, gravity); if (gravity and Gravity.END != 0) lp.marginEnd = x else lp.leftMargin = x; lp.bottomMargin = y; root.addView(v, lp); v.setOnClickListener { click() }
    }

    override fun onPause() { super.onPause(); if (::game.isInitialized) game.onPause() }
    override fun onResume() { super.onResume(); if (::game.isInitialized) game.onResume() }
}
