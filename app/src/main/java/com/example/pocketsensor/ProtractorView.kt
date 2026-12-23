package com.example.pocketsensor

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class ProtractorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var onAngleChanged: ((Float) -> Unit)? = null

    private var angleDeg = 45f
    private var baseAngleDeg: Float? = null

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#334155")
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }
    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#64748B")
        strokeWidth = 2f
    }
    private val majorTickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E2E8F0")
        strokeWidth = 3.5f
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CBD5E1")
        textSize = 26f
        textAlign = Paint.Align.CENTER
    }
    private val needlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#10B981")
        strokeWidth = 7f
        strokeCap = Paint.Cap.ROUND
    }
    private val baseLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#06B6D4")
        strokeWidth = 5f
        strokeCap = Paint.Cap.ROUND
    }
    private val fillSweepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2A10B981")
        style = Paint.Style.FILL
    }
    private val centerDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val readoutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#10B981")
        textSize = 72f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val arcRect = RectF()

    fun setAngleFromSensor(deg: Float) {
        angleDeg = deg.coerceIn(0f, 180f)
        invalidate()
        onAngleChanged?.invoke(angleDeg)
    }

    fun setBaseAngle(deg: Float?) {
        baseAngleDeg = deg?.coerceIn(0f, 180f)
        invalidate()
    }

    fun getCurrentAngle(): Float = angleDeg

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f
        val cy = h * 0.80f
        val radius = (minOf(w * 0.44f, h * 0.64f)).coerceAtLeast(80f)

        arcRect.set(cx - radius, cy - radius, cx + radius, cy + radius)

        // Sweep fill from 0 (or base) to current angle
        val startA = baseAngleDeg ?: 0f
        val sweepA = angleDeg - startA
        canvas.drawArc(arcRect, -startA, -sweepA, true, fillSweepPaint)

        // Main baseline & semicircle arc
        canvas.drawLine(cx - radius, cy, cx + radius, cy, majorTickPaint)
        canvas.drawArc(arcRect, 180f, 180f, false, arcPaint)

        // Degree ticks 0..180
        for (d in 0..180) {
            val rad = d * PI / 180.0
            val cosA = cos(rad).toFloat()
            val sinA = sin(rad).toFloat()
            val inner = when {
                d % 10 == 0 -> radius - 34f
                d % 5 == 0 -> radius - 22f
                else -> radius - 12f
            }
            val x1 = cx + cosA * radius
            val y1 = cy - sinA * radius
            val x2 = cx + cosA * inner
            val y2 = cy - sinA * inner
            canvas.drawLine(x1, y1, x2, y2, if (d % 10 == 0) majorTickPaint else tickPaint)

            if (d % 20 == 0) {
                val tx = cx + cosA * (radius - 58f)
                val ty = cy - sinA * (radius - 58f) + 9f
                canvas.drawText("$d", tx, ty, textPaint)
            }
        }

        // Optional base reference line
        baseAngleDeg?.let { b ->
            val rad = b * PI / 180.0
            val bx = cx + cos(rad).toFloat() * radius
            val by = cy - sin(rad).toFloat() * radius
            canvas.drawLine(cx, cy, bx, by, baseLinePaint)
        }

        // Active needle
        val nRad = angleDeg * PI / 180.0
        val nx = cx + cos(nRad).toFloat() * (radius - 8f)
        val ny = cy - sin(nRad).toFloat() * (radius - 8f)
        canvas.drawLine(cx, cy, nx, ny, needlePaint)

        // Center dot
        canvas.drawCircle(cx, cy, 12f, centerDotPaint)

        // Main angle readout below baseline
        val displayDeg = baseAngleDeg?.let { kotlin.math.abs(angleDeg - it) } ?: angleDeg
        val formatted = String.format(Locale.getDefault(), "%.1f°", displayDeg)
        canvas.drawText(formatted, cx, h * 0.94f, readoutPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE) {
            val cx = width / 2f
            val cy = height * 0.80f
            val dx = event.x - cx
            val dy = cy - event.y
            if (dy >= -20f) {
                val deg = Math.toDegrees(atan2(dy.coerceAtLeast(0f).toDouble(), dx.toDouble())).toFloat()
                angleDeg = deg.coerceIn(0f, 180f)
                invalidate()
                onAngleChanged?.invoke(angleDeg)
            }
            return true
        }
        return super.onTouchEvent(event)
    }
}
