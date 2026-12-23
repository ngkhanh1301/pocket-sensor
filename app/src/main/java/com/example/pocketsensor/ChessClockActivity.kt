package com.example.pocketsensor

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.util.Locale

class ChessClockActivity : AppCompatActivity() {

    private var baseTimeMs = 5 * 60_000L
    private var incrementMs = 0L

    private var p1TimeMs = baseTimeMs // dưới
    private var p2TimeMs = baseTimeMs // trên (xoay 180°)
    private var p1Moves = 0
    private var p2Moves = 0

    // 0 = chưa bắt đầu, 1 = lượt P1, 2 = lượt P2, -1 = hết giờ
    private var activePlayer = 0
    private var isPaused = false
    private var lastTickRealtimeMs = 0L

    private lateinit var p2Area: LinearLayout
    private lateinit var p1Area: LinearLayout
    private lateinit var tvP2Time: TextView
    private lateinit var tvP1Time: TextView
    private lateinit var tvP2Moves: TextView
    private lateinit var tvP1Moves: TextView
    private lateinit var btnPause: TextView

    private var vibrator: Vibrator? = null
    private val handler = Handler(Looper.getMainLooper())

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (activePlayer == 1 || activePlayer == 2) {
                if (!isPaused) {
                    val now = SystemClock.elapsedRealtime()
                    val dt = (now - lastTickRealtimeMs).coerceAtLeast(0L)
                    lastTickRealtimeMs = now

                    if (activePlayer == 1) {
                        p1TimeMs = (p1TimeMs - dt).coerceAtLeast(0L)
                        if (p1TimeMs == 0L) {
                            activePlayer = -1
                            buzz(strong = true)
                        }
                    } else {
                        p2TimeMs = (p2TimeMs - dt).coerceAtLeast(0L)
                        if (p2TimeMs == 0L) {
                            activePlayer = -1
                            buzz(strong = true)
                        }
                    }
                    render()
                }
                handler.postDelayed(this, 50L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        val minutes = intent.getIntExtra("MINUTES", 5).coerceIn(1, 180)
        val incSec = intent.getIntExtra("INC_SEC", 0).coerceIn(0, 60)
        baseTimeMs = minutes * 60_000L
        incrementMs = incSec * 1_000L
        p1TimeMs = baseTimeMs
        p2TimeMs = baseTimeMs

        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }

        setContentView(buildLayout())
        render()
    }

    private fun buildLayout(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
        }

        // Player 2 (Trên - xoay ngược 180°)
        p2Area = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            rotation = 180f
            setOnClickListener { onPlayerTap(2) }
        }
        tvP2Time = createClockText()
        tvP2Moves = createMovesText()
        p2Area.addView(tvP2Time)
        p2Area.addView(tvP2Moves)

        // Thanh điều khiển giữa
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0B1120"))
            val padV = dp(10)
            setPadding(dp(12), padV, dp(12), padV)
        }

        val btnReset = createBarButton("Đặt lại") { resetClock() }
        btnPause = createBarButton("Tạm dừng") { togglePause() }
        val btnExit = createBarButton("Thoát") { finish() }

        bar.addView(btnReset, LinearLayout.LayoutParams(0, dp(42), 1f).apply { marginEnd = dp(6) })
        bar.addView(btnPause, LinearLayout.LayoutParams(0, dp(42), 1f).apply { marginEnd = dp(6) })
        bar.addView(btnExit, LinearLayout.LayoutParams(0, dp(42), 1f))

        // Player 1 (Dưới - thẳng)
        p1Area = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setOnClickListener { onPlayerTap(1) }
        }
        tvP1Time = createClockText()
        tvP1Moves = createMovesText()
        p1Area.addView(tvP1Time)
        p1Area.addView(tvP1Moves)

        root.addView(p2Area, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(bar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        root.addView(p1Area, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        return root
    }

    private fun createClockText() = TextView(this).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 66f)
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }

    private fun createMovesText() = TextView(this).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        setTextColor(Color.parseColor("#CBD5E1"))
        gravity = Gravity.CENTER
        setPadding(0, dp(8), 0, 0)
    }

    private fun createBarButton(label: String, onClick: () -> Unit) = TextView(this).apply {
        text = label
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        setBackgroundColor(Color.parseColor("#1F2937"))
        setOnClickListener { onClick() }
    }

    private fun onPlayerTap(player: Int) {
        if (activePlayer == -1 || isPaused) return

        if (activePlayer == 0) {
            // Chạm bên nào thì chuyển lượt cho bên kia bắt đầu
            activePlayer = if (player == 1) 2 else 1
            if (player == 1) p1Moves++ else p2Moves++
            lastTickRealtimeMs = SystemClock.elapsedRealtime()
            handler.removeCallbacks(tickRunnable)
            handler.post(tickRunnable)
            buzz(strong = false)
            render()
            return
        }

        if (activePlayer == player) {
            if (player == 1) {
                p1TimeMs += incrementMs
                p1Moves++
                activePlayer = 2
            } else {
                p2TimeMs += incrementMs
                p2Moves++
                activePlayer = 1
            }
            lastTickRealtimeMs = SystemClock.elapsedRealtime()
            buzz(strong = false)
            render()
        }
    }

    private fun togglePause() {
        if (activePlayer == 0 || activePlayer == -1) return
        isPaused = !isPaused
        if (!isPaused) {
            lastTickRealtimeMs = SystemClock.elapsedRealtime()
        }
        buzz(strong = false)
        render()
    }

    private fun resetClock() {
        handler.removeCallbacks(tickRunnable)
        activePlayer = 0
        isPaused = false
        p1TimeMs = baseTimeMs
        p2TimeMs = baseTimeMs
        p1Moves = 0
        p2Moves = 0
        buzz(strong = false)
        render()
    }

    private fun render() {
        tvP1Time.text = formatTime(p1TimeMs)
        tvP2Time.text = formatTime(p2TimeMs)
        tvP1Moves.text = "Nước đi: $p1Moves"
        tvP2Moves.text = "Nước đi: $p2Moves"
        btnPause.text = if (isPaused) "Tiếp tục" else "Tạm dừng"

        val activeGreen = Color.parseColor("#065F46")
        val lowRed = Color.parseColor("#7F1D1D")
        val idleDark = Color.parseColor("#111827")

        p1Area.setBackgroundColor(
            when {
                p1TimeMs == 0L -> lowRed
                activePlayer == 1 && !isPaused -> if (p1TimeMs < 10_000L) lowRed else activeGreen
                else -> idleDark
            }
        )
        p2Area.setBackgroundColor(
            when {
                p2TimeMs == 0L -> lowRed
                activePlayer == 2 && !isPaused -> if (p2TimeMs < 10_000L) lowRed else activeGreen
                else -> idleDark
            }
        )
    }

    private fun formatTime(ms: Long): String {
        val totalSec = ms / 1000L
        val min = totalSec / 60L
        val sec = totalSec % 60L
        return if (ms < 10_000L) {
            val tenths = (ms % 1000L) / 100L
            String.format(Locale.getDefault(), "%02d:%02d.%d", min, sec, tenths)
        } else {
            String.format(Locale.getDefault(), "%02d:%02d", min, sec)
        }
    }

    private fun buzz(strong: Boolean) {
        val v = vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            v.vibrate(
                VibrationEffect.createPredefined(
                    if (strong) VibrationEffect.EFFECT_HEAVY_CLICK else VibrationEffect.EFFECT_TICK
                )
            )
        } else {
            v.vibrate(VibrationEffect.createOneShot(if (strong) 60L else 18L, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onPause() {
        super.onPause()
        if (activePlayer == 1 || activePlayer == 2) {
            isPaused = true
            render()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(tickRunnable)
    }
}
