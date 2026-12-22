package com.example.pocketsensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelSensor: Sensor? = null
    private var magSensor: Sensor? = null
    private var lightSensor: Sensor? = null
    private var linearAccelSensor: Sensor? = null
    private var pressureSensor: Sensor? = null

    private var vibrator: Vibrator? = null
    private val prefs by lazy { getSharedPreferences("galaxy_sensor_prefs", Context.MODE_PRIVATE) }

    // UI Header & Tabs
    private lateinit var tvHeaderTitle: TextView
    private lateinit var btnKeepScreenOn: MaterialButton
    private lateinit var panelLevel: LinearLayout
    private lateinit var panelCompass: LinearLayout
    private lateinit var panelLight: LinearLayout
    private lateinit var panelVibration: LinearLayout
    private lateinit var panelBarometer: LinearLayout
    private lateinit var tabButtons: List<MaterialButton>

    // Level views
    private lateinit var bubbleLevelView: BubbleLevelView
    private lateinit var tvAngleX: TextView
    private lateinit var tvAngleY: TextView
    private lateinit var tvLevelStatus: TextView

    // Compass & EMF views
    private lateinit var compassView: CompassView
    private lateinit var tvCompassHeading: TextView
    private lateinit var tvCompassAccuracy: TextView
    private lateinit var tvMagneticValue: TextView
    private lateinit var progressMagnetic: ProgressBar
    private lateinit var tvMagneticHint: TextView

    // Light views
    private lateinit var tvLuxValue: TextView
    private lateinit var progressLux: ProgressBar
    private lateinit var tvLuxLabel: TextView

    // Vibration views
    private lateinit var vibrationGraphView: VibrationGraphView
    private lateinit var tvVibCurrent: TextView
    private lateinit var tvVibPeak: TextView
    private lateinit var tvVibStatus: TextView
    private lateinit var btnPauseVib: MaterialButton

    // Barometer views
    private lateinit var tvPressureValue: TextView
    private lateinit var tvBaroStatus: TextView
    private lateinit var tvAltitudeAbs: TextView
    private lateinit var tvAltitudeRel: TextView
    private lateinit var btnZeroAltitude: MaterialButton
    private lateinit var btnResetAltitude: MaterialButton

    // Sensor state
    private val accelValues = FloatArray(3)
    private val magValues = FloatArray(3)
    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private var hasAccel = false
    private var hasMag = false

    private var smoothXDeg = 0f
    private var smoothYDeg = 0f
    private var rawXDeg = 0f
    private var rawYDeg = 0f
    private var offsetXDeg = 0f
    private var offsetYDeg = 0f
    private var wasBalanced = false

    private var smoothAzimuth = 0f
    private var lastEmfBuzzTime = 0L

    private var gravityMag = SensorManager.GRAVITY_EARTH
    private var peakVibration = 0f
    private var isVibPaused = false

    private var lastAltitudeAbs = 0f
    private var baseAltitude: Float? = null
    private var hasPressureReading = false

    private var keepScreenOn = false
    private var currentTab = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_main)

        applyOneUiEdgeToEdgeInsets()

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        linearAccelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
        pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)

        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        // Khôi phục hiệu chuẩn 0° đã lưu
        offsetXDeg = prefs.getFloat("offset_x", 0f)
        offsetYDeg = prefs.getFloat("offset_y", 0f)

        bindViews()
        setupTabsAndButtons()
        setupBarometerAvailability()
        selectTab(0)
    }

    private fun applyOneUiEdgeToEdgeInsets() {
        val header = findViewById<View>(R.id.headerContainer)
        val bottomBar = findViewById<View>(R.id.bottomTabBar)
        val density = resources.displayMetrics.density
        val baseTop = (14 * density).toInt()
        val baseBottom = (6 * density).toInt()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootContainer)) { _, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            header.setPadding(header.paddingLeft, sysBars.top + baseTop, header.paddingRight, header.paddingBottom)
            bottomBar.setPadding(bottomBar.paddingLeft, bottomBar.paddingTop, bottomBar.paddingRight, sysBars.bottom + baseBottom)
            insets
        }
    }

    override fun onResume() {
        super.onResume()
        registerSensorsForActiveTab()
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    private fun registerSensorsForActiveTab() {
        sensorManager.unregisterListener(this)
        when (currentTab) {
            0 -> accelSensor?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            }
            1 -> {
                accelSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
                magSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
            }
            2 -> lightSensor?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            }
            3 -> {
                if (linearAccelSensor != null) {
                    sensorManager.registerListener(this, linearAccelSensor, SensorManager.SENSOR_DELAY_GAME)
                } else {
                    accelSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
                }
            }
            4 -> pressureSensor?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
            }
        }
    }

    private fun bindViews() {
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle)
        btnKeepScreenOn = findViewById(R.id.btnKeepScreenOn)
        panelLevel = findViewById(R.id.panelLevel)
        panelCompass = findViewById(R.id.panelCompass)
        panelLight = findViewById(R.id.panelLight)
        panelVibration = findViewById(R.id.panelVibration)
        panelBarometer = findViewById(R.id.panelBarometer)

        tabButtons = listOf(
            findViewById(R.id.tabLevel),
            findViewById(R.id.tabCompass),
            findViewById(R.id.tabLight),
            findViewById(R.id.tabVibration),
            findViewById(R.id.tabBarometer)
        )

        bubbleLevelView = findViewById(R.id.bubbleLevelView)
        tvAngleX = findViewById(R.id.tvAngleX)
        tvAngleY = findViewById(R.id.tvAngleY)
        tvLevelStatus = findViewById(R.id.tvLevelStatus)

        compassView = findViewById(R.id.compassView)
        tvCompassHeading = findViewById(R.id.tvCompassHeading)
        tvCompassAccuracy = findViewById(R.id.tvCompassAccuracy)
        tvMagneticValue = findViewById(R.id.tvMagneticValue)
        progressMagnetic = findViewById(R.id.progressMagnetic)
        tvMagneticHint = findViewById(R.id.tvMagneticHint)

        tvLuxValue = findViewById(R.id.tvLuxValue)
        progressLux = findViewById(R.id.progressLux)
        tvLuxLabel = findViewById(R.id.tvLuxLabel)

        vibrationGraphView = findViewById(R.id.vibrationGraphView)
        tvVibCurrent = findViewById(R.id.tvVibCurrent)
        tvVibPeak = findViewById(R.id.tvVibPeak)
        tvVibStatus = findViewById(R.id.tvVibStatus)
        btnPauseVib = findViewById(R.id.btnPauseVib)

        tvPressureValue = findViewById(R.id.tvPressureValue)
        tvBaroStatus = findViewById(R.id.tvBaroStatus)
        tvAltitudeAbs = findViewById(R.id.tvAltitudeAbs)
        tvAltitudeRel = findViewById(R.id.tvAltitudeRel)
        btnZeroAltitude = findViewById(R.id.btnZeroAltitude)
        btnResetAltitude = findViewById(R.id.btnResetAltitude)
    }

    private fun setupBarometerAvailability() {
        if (pressureSensor == null) {
            tvPressureValue.text = "Không có"
            tvPressureValue.textSize = 28f
            tvBaroStatus.text = "Thiết bị này không trang bị cảm biến áp suất (Barometer).\nTính năng tự bật trên các dòng Galaxy có hỗ trợ."
            btnZeroAltitude.isEnabled = false
            btnResetAltitude.isEnabled = false
        } else {
            tvBaroStatus.text = "Sẵn sàng — đi thang máy hoặc lên dốc để xem độ cao đổi"
        }
    }

    private fun setupTabsAndButtons() {
        tabButtons.forEachIndexed { index, button ->
            button.setOnClickListener {
                buzzClick(light = true)
                selectTab(index)
            }
        }

        btnKeepScreenOn.setOnClickListener {
            keepScreenOn = !keepScreenOn
            if (keepScreenOn) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                btnKeepScreenOn.setBackgroundColor(ContextCompat.getColor(this, R.color.accent))
                btnKeepScreenOn.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
                btnKeepScreenOn.text = "Đang sáng"
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                btnKeepScreenOn.setBackgroundColor(ContextCompat.getColor(this, R.color.btn_secondary))
                btnKeepScreenOn.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
                btnKeepScreenOn.text = "Giữ sáng"
            }
            buzzClick(light = true)
        }

        findViewById<MaterialButton>(R.id.btnCalibrateLevel).setOnClickListener {
            offsetXDeg = rawXDeg
            offsetYDeg = rawYDeg
            prefs.edit()
                .putFloat("offset_x", offsetXDeg)
                .putFloat("offset_y", offsetYDeg)
                .apply()
            buzzClick(light = false)
        }

        findViewById<MaterialButton>(R.id.btnResetCalibrate).setOnClickListener {
            offsetXDeg = 0f
            offsetYDeg = 0f
            prefs.edit().remove("offset_x").remove("offset_y").apply()
            buzzClick(light = true)
        }

        btnPauseVib.setOnClickListener {
            isVibPaused = !isVibPaused
            btnPauseVib.text = if (isVibPaused) "Tiếp tục" else "Tạm dừng"
            tvVibStatus.text = if (isVibPaused) "Đã tạm dừng đồ thị" else "Đang theo dõi..."
            buzzClick(light = true)
        }

        findViewById<MaterialButton>(R.id.btnResetVib).setOnClickListener {
            peakVibration = 0f
            vibrationGraphView.clear()
            tvVibPeak.text = "0.00 m/s²"
            tvVibCurrent.text = "0.00 m/s²"
            tvVibStatus.text = "Đã đặt lại đồ thị"
            buzzClick(light = true)
        }

        btnZeroAltitude.setOnClickListener {
            if (hasPressureReading) {
                baseAltitude = lastAltitudeAbs
                tvAltitudeRel.text = "0.0 m"
                buzzClick(light = false)
            }
        }

        btnResetAltitude.setOnClickListener {
            baseAltitude = null
            tvAltitudeRel.text = "0.0 m"
            buzzClick(light = true)
        }
    }

    private fun selectTab(index: Int) {
        currentTab = index
        panelLevel.visibility = if (index == 0) View.VISIBLE else View.GONE
        panelCompass.visibility = if (index == 1) View.VISIBLE else View.GONE
        panelLight.visibility = if (index == 2) View.VISIBLE else View.GONE
        panelVibration.visibility = if (index == 3) View.VISIBLE else View.GONE
        panelBarometer.visibility = if (index == 4) View.VISIBLE else View.GONE

        tvHeaderTitle.text = when (index) {
            0 -> "Thước Thủy"
            1 -> "La Bàn & Từ Trường"
            2 -> "Đo Độ Sáng"
            3 -> "Đồ Thị Rung Chấn"
            else -> "Áp Suất & Độ Cao"
        }

        val activeBg = ContextCompat.getColor(this, R.color.accent)
        val inactiveBg = ContextCompat.getColor(this, R.color.btn_secondary)
        val activeText = ContextCompat.getColor(this, R.color.text_primary)
        val inactiveText = ContextCompat.getColor(this, R.color.text_secondary)

        tabButtons.forEachIndexed { i, btn ->
            btn.setBackgroundColor(if (i == index) activeBg else inactiveBg)
            btn.setTextColor(if (i == index) activeText else inactiveText)
        }

        registerSensorsForActiveTab()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return

        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, accelValues, 0, 3)
                hasAccel = true
                if (currentTab == 0) {
                    handleLevelUpdate(event.values[0], event.values[1], event.values[2])
                } else if (currentTab == 1 && hasMag) {
                    handleCompassUpdate()
                } else if (currentTab == 3 && linearAccelSensor == null) {
                    val mag = sqrt(
                        event.values[0] * event.values[0] +
                            event.values[1] * event.values[1] +
                            event.values[2] * event.values[2]
                    )
                    gravityMag = 0.9f * gravityMag + 0.1f * mag
                    handleVibrationUpdate(abs(mag - gravityMag))
                }
            }

            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, magValues, 0, 3)
                hasMag = true
                handleMagneticFieldUpdate(event.values[0], event.values[1], event.values[2])
                if (hasAccel) handleCompassUpdate()
            }

            Sensor.TYPE_LIGHT -> handleLightUpdate(event.values[0])

            Sensor.TYPE_LINEAR_ACCELERATION -> {
                val mag = sqrt(
                    event.values[0] * event.values[0] +
                        event.values[1] * event.values[1] +
                        event.values[2] * event.values[2]
                )
                handleVibrationUpdate(mag)
            }

            Sensor.TYPE_PRESSURE -> handlePressureUpdate(event.values[0])
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
            val (text, colorRes) = when (accuracy) {
                SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "Độ chính xác: Cao" to R.color.accent
                SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Độ chính xác: Trung bình" to R.color.text_secondary
                else -> "Độ chính xác thấp — xoay máy hình số 8 để hiệu chuẩn" to R.color.warn
            }
            tvCompassAccuracy.text = text
            tvCompassAccuracy.setTextColor(ContextCompat.getColor(this, colorRes))
        }
    }

    private fun handleLevelUpdate(ax: Float, ay: Float, az: Float) {
        val xDeg = Math.toDegrees(atan2(ax.toDouble(), sqrt((ay * ay + az * az).toDouble()))).toFloat()
        val yDeg = Math.toDegrees(atan2(ay.toDouble(), sqrt((ax * ax + az * az).toDouble()))).toFloat()

        rawXDeg = xDeg
        rawYDeg = yDeg

        val calibratedX = xDeg - offsetXDeg
        val calibratedY = yDeg - offsetYDeg

        val alpha = 0.22f
        smoothXDeg += alpha * (calibratedX - smoothXDeg)
        smoothYDeg += alpha * (calibratedY - smoothYDeg)

        val balanced = abs(smoothXDeg) < 0.8f && abs(smoothYDeg) < 0.8f
        bubbleLevelView.updateAngles(smoothXDeg, smoothYDeg, balanced)
        tvAngleX.text = String.format(Locale.getDefault(), "%.1f°", smoothXDeg)
        tvAngleY.text = String.format(Locale.getDefault(), "%.1f°", smoothYDeg)

        if (balanced) {
            tvLevelStatus.text = "Cân bằng chuẩn (0°)"
            tvLevelStatus.setTextColor(ContextCompat.getColor(this, R.color.accent))
            if (!wasBalanced) buzzClick(light = false)
        } else {
            val offsetHint = if (offsetXDeg != 0f || offsetYDeg != 0f) " (đang dùng mốc hiệu chuẩn)" else ""
            tvLevelStatus.text = "Chưa cân bằng$offsetHint"
            tvLevelStatus.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }
        wasBalanced = balanced
    }

    private fun handleCompassUpdate() {
        val ok = SensorManager.getRotationMatrix(rotationMatrix, null, accelValues, magValues)
        if (!ok) return

        SensorManager.getOrientation(rotationMatrix, orientationAngles)
        var azimuth = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
        if (azimuth < 0f) azimuth += 360f

        var diff = azimuth - smoothAzimuth
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        smoothAzimuth = (smoothAzimuth + 0.22f * diff + 360f) % 360f

        compassView.updateAzimuth(smoothAzimuth)
        tvCompassHeading.text = String.format(
            Locale.getDefault(),
            "%.0f° — %s",
            smoothAzimuth,
            directionLabel(smoothAzimuth)
        )
    }

    private fun directionLabel(deg: Float): String = when {
        deg >= 337.5f || deg < 22.5f -> "Bắc"
        deg < 67.5f -> "Đông Bắc"
        deg < 112.5f -> "Đông"
        deg < 157.5f -> "Đông Nam"
        deg < 202.5f -> "Nam"
        deg < 247.5f -> "Tây Nam"
        deg < 292.5f -> "Tây"
        else -> "Tây Bắc"
    }

    private fun handleMagneticFieldUpdate(mx: Float, my: Float, mz: Float) {
        val strength = sqrt(mx * mx + my * my + mz * mz)
        tvMagneticValue.text = String.format(Locale.getDefault(), "%.0f µT", strength)
        progressMagnetic.progress = strength.toInt().coerceIn(0, 150)

        when {
            strength >= 80f -> {
                tvMagneticHint.text = "Phát hiện từ trường mạnh (nam châm / loa / thiết bị điện)!"
                tvMagneticHint.setTextColor(ContextCompat.getColor(this, R.color.danger))
                val now = System.currentTimeMillis()
                if (now - lastEmfBuzzTime > 650L) {
                    lastEmfBuzzTime = now
                    buzzClick(light = false)
                }
            }
            strength >= 60f -> {
                tvMagneticHint.text = "Từ trường hơi cao hơn mức nền"
                tvMagneticHint.setTextColor(ContextCompat.getColor(this, R.color.warn))
            }
            else -> {
                tvMagneticHint.text = "Mức nền bình thường (~30–60 µT)"
                tvMagneticHint.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            }
        }
    }

    private fun handleLightUpdate(lux: Float) {
        tvLuxValue.text = String.format(Locale.getDefault(), "%.0f", lux)
        progressLux.progress = lux.toInt().coerceIn(0, 1000)

        val (label, colorRes) = when {
            lux < 50f -> "Rất tối — hợp phòng ngủ" to R.color.text_secondary
            lux < 250f -> "Dịu — sinh hoạt nhẹ" to R.color.accent_cyan
            lux < 650f -> "Đủ sáng — học & làm việc tốt" to R.color.accent
            lux < 2000f -> "Rất sáng — gần cửa sổ / đèn mạnh" to R.color.warn
            else -> "Ánh sáng gắt / ngoài trời" to R.color.danger
        }
        tvLuxLabel.text = label
        tvLuxLabel.setTextColor(ContextCompat.getColor(this, colorRes))
    }

    private fun handleVibrationUpdate(magnitude: Float) {
        if (isVibPaused) return
        val filtered = if (magnitude < 0.08f) 0f else magnitude
        if (filtered > peakVibration) peakVibration = filtered

        vibrationGraphView.addSample(filtered)
        tvVibCurrent.text = String.format(Locale.getDefault(), "%.2f m/s²", filtered)
        tvVibPeak.text = String.format(Locale.getDefault(), "%.2f m/s²", peakVibration)

        tvVibStatus.text = when {
            filtered >= 5.0f -> "Rung rất mạnh"
            filtered >= 1.5f -> "Rung rõ rệt"
            filtered >= 0.3f -> "Rung nhẹ"
            else -> "Yên tĩnh"
        }
    }

    private fun handlePressureUpdate(hpa: Float) {
        hasPressureReading = true
        val altitude = SensorManager.getAltitude(SensorManager.PRESSURE_STANDARD_ATMOSPHERE, hpa)
        lastAltitudeAbs = altitude

        tvPressureValue.text = String.format(Locale.getDefault(), "%.1f", hpa)
        tvAltitudeAbs.text = String.format(Locale.getDefault(), "%.0f m", altitude)

        val base = baseAltitude
        if (base != null) {
            val delta = altitude - base
            val sign = if (delta >= 0f) "+" else ""
            tvAltitudeRel.text = String.format(Locale.getDefault(), "%s%.1f m", sign, delta)
        }
    }

    private fun buzzClick(light: Boolean) {
        val vib = vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val effectId = if (light) VibrationEffect.EFFECT_TICK else VibrationEffect.EFFECT_CLICK
            vib.vibrate(VibrationEffect.createPredefined(effectId))
        } else {
            vib.vibrate(VibrationEffect.createOneShot(if (light) 15L else 30L, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }
}
