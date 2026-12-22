package com.example.snow

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.*
import android.os.*
import android.service.wallpaper.WallpaperService
import android.view.*
import android.widget.Button
import kotlin.math.*
import kotlin.random.Random

class TreeActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(Button(this).apply {
            text = "Поставить ёлку на обои"
            setOnClickListener {
                startActivity(Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
                    .putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                        ComponentName(this@TreeActivity, TreeWallpaper::class.java)))
            }
        })
    }
}

class TreeWallpaper : WallpaperService() {
    override fun onCreateEngine(): Engine = TreeEngine()

    inner class TreeEngine : Engine() {
        private inner class P(val h: Float, val a: Float, val color: Int, val size: Float) {
            var x = 0f
            var z = 0f
        }
        private val colors = intArrayOf(Color.RED, Color.YELLOW, Color.CYAN, Color.MAGENTA)
        private val points = List(1200) { i ->
            val ball = i % 15 == 0
            P(sqrt(Random.nextFloat()), Random.nextFloat() * 6.283f,
                if (ball) colors[Random.nextInt(4)] else Color.rgb(30, 160, 70),
                if (ball) 0.016f else 0.011f)
        }
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val handler = Handler(Looper.getMainLooper())
        private var swipe = 0f
        private var drag = 0f
        private var spin = 0f
        private var lastX = 0f
        private val frame = Runnable { draw() }

        override fun onCreate(holder: SurfaceHolder) {
            super.onCreate(holder)
            setTouchEventsEnabled(true)
        }

        override fun onVisibili
