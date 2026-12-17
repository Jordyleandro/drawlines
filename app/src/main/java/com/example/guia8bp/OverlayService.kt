package com.example.guia8bp

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.TextView
import kotlin.math.abs

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private var line: LineView? = null
    private var lineParams: WindowManager.LayoutParams? = null
    private var btn: TextView? = null
    private var passthrough = false

    override fun onBind(i: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(1, buildNotification())
        addLineWindow()
        addButton()
    }

    private fun buildNotification(): Notification {
        val ch = "guia"
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
            .createNotificationChannel(
                NotificationChannel(ch, "Guia", NotificationManager.IMPORTANCE_LOW)
            )
        return Notification.Builder(this, ch)
            .setContentTitle("Guía activa")
            .setSmallIcon(android.R.drawable.ic_menu_crop)
            .setOngoing(true)
            .build()
    }

    private fun addLineWindow() {
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        val v = LineView(this)
        lineParams = lp
        line = v
        wm.addView(v, lp)
    }

    private fun addButton() {
        val b = TextView(this).apply {
            text = "✋"
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
            setBackgroundColor(0xCCE53935.toInt())
        }

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.BOTTOM or Gravity.END
        lp.x = 40
        lp.y = 320

        var baseX = 0
        var baseY = 0
        var downX = 0f
        var downY = 0f
        var movido = false

        b.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX
                    downY = e.rawY
                    baseX = lp.x
                    baseY = lp.y
                    movido = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (abs(e.rawX - downX) > 14 || abs(e.rawY - downY) > 14) movido = true
                    lp.x = baseX - (e.rawX - downX).toInt()
                    lp.y = baseY - (e.rawY - downY).toInt()
                    wm.updateViewLayout(v, lp)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!movido) toggle()
                    true
                }
                else -> false
            }
        }

        btn = b
        wm.addView(b, lp)
    }

    private fun toggle() {
        passthrough = !passthrough
        val lp = lineParams ?: return
        lp.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            (if (passthrough) WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE else 0)
        line?.let { wm.updateViewLayout(it, lp) }
        btn?.text = if (passthrough) "✋" else "⤢"
        btn?.setBackgroundColor(
            if (passthrough) 0xCCE53935.toInt() else 0xCC1E88E5.toInt()
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        line?.let { runCatching { wm.removeView(it) } }
        btn?.let { runCatching { wm.removeView(it) } }
    }
}
