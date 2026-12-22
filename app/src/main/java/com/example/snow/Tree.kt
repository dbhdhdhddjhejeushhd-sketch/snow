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
        private val frame: Runnable = Runnable { drawTree() }

        override fun onCreate(holder: SurfaceHolder) {
            super.onCreate(holder)
            setTouchEventsEnabled(true)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            handler.removeCallbacks(frame)
            if (visible) drawTree()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            handler.removeCallbacks(frame)
        }

        override fun onOffsetsChanged(xOffset: Float, yOffset: Float, xStep: Float,
                                      yStep: Float, xPixels: Int, yPixels: Int) {
            swipe = xOffset * 6.283f
        }

        override fun onTouchEvent(e: MotionEvent) {
            if (e.action == MotionEvent.ACTION_MOVE) drag += (e.x - lastX) * 0.006f
            lastX = e.x
        }

        private fun drawTree() {
            val c = surfaceHolder.lockCanvas() ?: return
            val w = c.width.toFloat()
            val h = c.height.toFloat()
            c.drawColor(Color.rgb(10, 18, 45))
            spin += 0.008f
            val rot = spin + swipe + drag
            paint.color = Color.rgb(100, 60, 30)
            c.drawRect(w * 0.46f, h * 0.7f, w * 0.54f, h * 0.78f, paint)
            for (p in points) {
                val r = p.h * (0.7f + 0.3f * ((p.h * 6) % 1f)) * 0.38f
                p.x = cos(p.a + rot) * r
                p.z = sin(p.a + rot) * r
            }
            for (p in points.sortedBy { it.z }) {
                val light = 0.75f + p.z * 0.65f
                paint.color = Color.rgb(
                    (Color.red(p.color) * light).toInt().coerceIn(0, 255),
                    (Color.green(p.color) * light).toInt().coerceIn(0, 255),
                    (Color.blue(p.color) * light).toInt().coerceIn(0, 255))
                c.drawCircle(w * (0.5f + p.x), h * (0.25f + p.h * 0.47f) + p.z * w * 0.15f,
                    w * p.size, paint)
            }
            paint.color = Color.YELLOW
            c.drawCircle(w * 0.5f, h * 0.24f, w * 0.03f, paint)
            surfaceHolder.unlockCanvasAndPost(c)
            handler.removeCallbacks(frame)
            if (isVisible) handler.postDelayed(frame, 33)
        }
    }
}
