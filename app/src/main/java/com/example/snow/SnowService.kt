package com.example.snow

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.IBinder
import android.view.View
import android.view.WindowManager
import kotlin.random.Random

class SnowService : Service() {
    private var view: SnowView? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel("snow", "Снег", NotificationManager.IMPORTANCE_LOW))
        startForeground(1, Notification.Builder(this, "snow")
            .setContentTitle("Идёт снег")
            .setSmallIcon(android.R.drawable.star_on)
            .build())

        if (view == null) {
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT)
            params.alpha = 0.8f // иначе Android 12+ блокирует нажатия
            view = SnowView(this)
            getSystemService(WindowManager::class.java).addView(view, params)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        view?.let { getSystemService(WindowManager::class.java).removeView(it) }
        view = null
        super.onDestroy()
    }
}

class SnowView(context: Context) : View(context) {
    private class Flake(var x: Float, var y: Float, val r: Float)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val flakes = List(150) {
        Flake(Random.nextFloat(), Random.nextFloat(), 3f + Random.nextFloat() * 7f)
    }

    override fun onDraw(canvas: Canvas) {
        for (f in flakes) {
            canvas.drawCircle(f.x * width, f.y * height, f.r, paint)
            f.y += f.r * 0.0004f // крупные падают быстрее
            f.x += (Random.nextFloat() - 0.5f) * 0.002f
            if (f.y > 1f) { f.y = 0f; f.x = Random.nextFloat() }
        }
        postInvalidateOnAnimation()
    }
}
