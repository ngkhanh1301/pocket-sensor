package com.example.pocketsensor

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import java.util.Locale
import kotlin.math.roundToInt

class RulerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var markerY: Float = -1f

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0B1120")
    }

    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E2E8F0")
        strokeWidth = 2.5f
    }

    private val majorTickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#10B981")
        strokeWidth = 4f
    }

    private val inchTickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#06B6D4")
        strokeWidth = 3f
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F8FAFC")
        textSize = 30f
    }

    private val markerLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F59E0B")
        strokeWidth = 4f
    }

    private val markerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F59E0B")
        textSize = 36f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val ydpi: Float
        get() = resources.displayMetrics.ydpi.coerceAtLeast(160f)

    private val pxPerMm: Float
        get() = ydpi / 25.4f

    private val pxPerInch: Float
        get() = ydpi

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE) {
            markerY = event.y.coerceIn(0f, height.toFloat())
            parent?.requestDisallowInterceptTouchEvent(true)
            invalidate()
            return true
        }
        return super.onTouchEvent(event)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (h <= 0f) return

        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val totalMm = (h / pxPerMm).toInt()
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = Color.parseColor("#10B981")

        // Vạch cm / mm bên trái
        for (mm in 0..totalMm) {
            val y = mm * pxPerMm
            val len = when {
                mm % 10 == 0 -> 78f
                mm % 5 == 0 -> 50f
                else -> 30f
            }
            val paint = if (mm % 10 == 0) majorTickPaint else tickPaint
            canvas.drawLine(0f, y, len, y, paint)
            if (mm % 10 == 0) {
                val cm = mm / 10
                val labelY = if (cm == 0) y + 28f else y + 10f
                canvas.drawText("$cm cm", len + 12f, labelY, textPaint)
            }
        }

        // Vạch inch (1/8 inch) bên phải
        val totalEighths = ((h / pxPerInch) * 8f).toInt()
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.color = Color.parseColor("#06B6D4")
        for (e in 0..totalEighths) {
            val y = (e / 8f) * pxPerInch
            val len = when {
                e % 8 == 0 -> 78f
                e % 4 == 0 -> 52f
                e % 2 == 0 -> 36f
                else -> 22f
            }
            val paint = if (e % 8 == 0) inchTickPaint else tickPaint
            canvas.drawLine(w - len, y, w, y, paint)
            if (e % 8 == 0) {
                val inch = e / 8
                val labelY = if (inch == 0) y + 28f else y + 10f
                canvas.drawText("$inch in", w - len - 12f, labelY, textPaint)
            }
        }

        // Đường kéo đo thủ công
        if (markerY < 0f) markerY = pxPerMm * 30f
        canvas.drawLine(0f, markerY, w, markerY, markerLinePaint)

        val cmVal = markerY / pxPerMm / 10f
        val inVal = markerY / pxPerInch
        val text = String.format(Locale.getDefault(), "%.2f cm  •  %.2f in", cmVal, inVal)
        val textY = if (markerY > 60f) markerY - 16f else markerY + 44f
        canvas.drawText(text, w / 2f, textY, markerTextPaint)
    }
}
