package com.example.guia8bp

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max

class LineView(ctx: Context) : View(ctx) {

    private val d = resources.displayMetrics.density
    private val inset = 10f * d

    private val solid = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f * d
        color = 0xFF00E5FF.toInt()
    }
    private val dashed = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f * d
        color = 0xAA00E5FF.toInt()
        pathEffect = DashPathEffect(floatArrayOf(18f * d, 14f * d), 0f)
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFF00E5FF.toInt()
    }
    private val bounceRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f * d
        color = 0xFFFF9800.toInt()
    }
    private val bounceFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x55FF9800
    }

    private val r = 26f * d
    private var ax = 0f
    private var ay = 0f
    private var bx = 0f
    private var by = 0f
    private var dragA = false
    private var dragB = false
    private var dragAll = false
    private var lastX = 0f
    private var lastY = 0f

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        if (ax == 0f && ay == 0f) {
            ax = w * 0.30f
            ay = h * 0.50f
            bx = w * 0.70f
            by = h * 0.50f
        }
    }

    override fun onDraw(c: Canvas) {
        c.drawLine(ax, ay, bx, by, solid)

        val dx = bx - ax
        val dy = by - ay
        if (hypot(dx, dy) < 1f) {
            drawHandles(c)
            return
        }

        val hit = firstHit(bx, by, dx, dy)
        if (hit == null) {
            val k = (max(width, height) * 2f) / hypot(dx, dy)
            c.drawLine(bx, by, bx + dx * k, by + dy * k, dashed)
            drawHandles(c)
            return
        }

        c.drawLine(bx, by, hit[0], hit[1], dashed)

        val enBandaVertical =
            abs(hit[0] - inset) < 1.5f || abs(hit[0] - (width - inset)) < 1.5f
        val rx = if (enBandaVertical) -dx else dx
        val ry = if (enBandaVertical) dy else -dy

        c.drawCircle(hit[0], hit[1], r * 0.85f, bounceFill)
        c.drawCircle(hit[0], hit[1], r * 0.85f, bounceRing)

        val hit2 = firstHit(hit[0], hit[1], rx, ry)
        if (hit2 != null) {
            c.drawLine(hit[0], hit[1], hit2[0], hit2[1], dashed)
            c.drawCircle(hit2[0], hit2[1], r * 0.45f, bounceFill)
        }

        drawHandles(c)
    }

    private fun drawHandles(c: Canvas) {
        c.drawCircle(ax, ay, r * 0.55f, fill)
        c.drawCircle(bx, by, r * 0.55f, fill)
        c.drawCircle(ax, ay, r, solid)
        c.drawCircle(bx, by, r, solid)
    }

    private fun firstHit(x: Float, y: Float, dx: Float, dy: Float): FloatArray? {
        val izq = inset
        val arr = inset
        val der = width - inset
        val aba = height - inset
        var menor = Float.MAX_VALUE
        var px = 0f
        var py = 0f

        if (dx < 0f) {
            val t = (izq - x) / dx
            val yy = y + dy * t
            if (t > 0f && yy in arr..aba && t < menor) {
                menor = t; px = izq; py = yy
            }
        }
        if (dx > 0f) {
            val t = (der - x) / dx
            val yy = y + dy * t
            if (t > 0f && yy in arr..aba && t < menor) {
                menor = t; px = der; py = yy
            }
        }
        if (dy < 0f) {
            val t = (arr - y) / dy
            val xx = x + dx * t
            if (t > 0f && xx in izq..der && t < menor) {
                menor = t; px = xx; py = arr
            }
        }
        if (dy > 0f) {
            val t = (aba - y) / dy
            val xx = x + dx * t
            if (t > 0f && xx in izq..der && t < menor) {
                menor = t; px = xx; py = aba
            }
        }

        return if (menor == Float.MAX_VALUE) null else floatArrayOf(px, py)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                dragA = hypot(e.x - ax, e.y - ay) < r * 2
                dragB = hypot(e.x - bx, e.y - by) < r * 2
                dragAll = !dragA && !dragB
                lastX = e.x
                lastY = e.y
            }
            MotionEvent.ACTION_MOVE -> {
                when {
                    dragA -> {
                        ax = e.x; ay = e.y
                    }
                    dragB -> {
                        bx = e.x; by = e.y
                    }
                    dragAll -> {
                        ax += e.x - lastX
                        ay += e.y - lastY
                        bx += e.x - lastX
                        by += e.y - lastY
                        lastX = e.x
                        lastY = e.y
                    }
                }
                invalidate()
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                dragA = false
                dragB = false
                dragAll = false
            }
        }
        return true
    }
}
