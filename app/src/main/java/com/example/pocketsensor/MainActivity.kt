package com.example.pocketsensor

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.log10
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private lateinit var cameraManager: CameraManager
    private var torchCameraId: String? = null

    private var accelSensor: Sensor? = null
    private var magSensor: Sensor? = null
    private var rotationVectorSensor: Sensor? = null
    private var lightSensor: Sensor? = null
    private var linearAccelSensor: Sensor? = null
    private var pressureSensor: Sensor? = null

    private var vibrator: Vibrator? = null
    private val prefs by lazy { getSharedPreferences("galaxy_sensor_prefs", Context.MODE_PRIVATE) }

    // UI Header & Tabs
    private lateinit var tvHeaderTitle: TextView
    private lateinit var btnKeepScreenOn: MaterialButton
    private lateinit var panels: List<LinearLayout>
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

    // Noise (dB) views
    private lateinit var tvDbValue: TextView
    private lateinit var progressDb: ProgressBar
    private lateinit var tvDbLabel: TextView
    private lateinit var tvDbAvg: TextView
    private lateinit var tvDbPeak: TextView
    private lateinit var btnToggleMic: MaterialButton

    // Torch / Morse views
    private lateinit var btnTorchToggle: MaterialButton
    private lateinit var btnSosToggle: MaterialButton
    private lateinit var etMorseInput: EditText
    private lateinit var tvMorsePreview: TextView
    private lateinit var btnSendMorse: MaterialButton

    // Device Info views
    private lateinit var tvDeviceSpecs: TextView
    private lateinit var tvSensorList: TextView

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
    private var isCompassInitialized = false
    private var lastShownCompassDeg = -1
    private var lastEmfBuzzTime = 0L

    private var gravityMag = SensorManager.GRAVITY_EARTH
    private var peakVibration = 0f
    private var isVibPaused = false

    private var lastAltitudeAbs = 0f
    private var baseAltitude: Float? = null
    private var hasPressureReading = false

    // Noise meter state
    @Volatile private var isRecordingNoise = false
    private var noiseThread: Thread? = null
    private var audioRecord: AudioRecord? = null
    private var dbSum = 0.0
    private var dbCount = 0
    private var dbPeak = 0.0
    private var smoothDb = 0.0

    // Torch / Morse state
    private var isTorchOn = false
    @Volatile private var isBlinking = false
    private var blinkThread: Thread? = null

    private var keepScreenOn = false
    private var currentTab = 0

    private val micPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startNoiseMeter()
            } else {
                tvDbLabel.text = "Chưa được cấp quyền Micro"
                Toast.makeText(this, "Cần quyền Micro để đo độ ồn", Toast.LENGTH_SHORT).show()
            }
        }

    private val morseMap = mapOf(
        'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".",
        'F' to "..-.", 'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---",
        'K' to "-.-", 'L' to ".-..", 'M' to "--", 'N' to "-.", 'O' to "---",
        'P' to ".--.", 'Q' to "--.-", 'R' to ".-.", 'S' to "...", 'T' to "-",
        'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-", 'Y' to "-.--",
        'Z' to "--..", '0' to "-----", '1' to ".----", '2' to "..---", '3' to "...--",
        '4' to "....-", '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..",
        '9' to "----.", ' ' to "/"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_main)

        applyOneUiEdgeToEdgeInsets()

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        torchCameraId = findFlashCameraId()

        accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        rotationVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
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

        offsetXDeg = prefs.getFloat("offset_x", 0f)
        offsetYDeg = prefs.getFloat("offset_y", 0f)

        bindViews()
        setupTabsAndButtons()
        setupBarometerAvailability()
        selectTab(0)
    }

    private fun findFlashCameraId(): String? = try {
        cameraManager.cameraIdList.firstOrNull { id ->
            val chars = cameraManager.getCameraCharacteristics(id)
            chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
        }
    } catch (_: Exception) {
        null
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
        if (currentTab == 7) updateDeviceInfoPanel()
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        stopNoiseMeter()
        stopBlinkLoop()
        setTorch(false)
    }

    private fun registerSensorsForActiveTab() {
        sensorManager.unregisterListener(this)
        when (currentTab) {
            0 -> accelSensor?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            }
            1 -> {
                isCompassInitialized = false
                lastShownCompassDeg = -1
                if (rotationVectorSensor != null) {
                    sensorManager.registerListener(this, rotationVectorSensor, SensorManager.SENSOR_DELAY_UI)
                } else {
                    accelSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
                }
                magSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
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

        panels = listOf(
            findViewById(R.id.panelLevel),
            findViewById(R.id.panelCompass),
            findViewById(R.id.panelLight),
            findViewById(R.id.panelVibration),
            findViewById(R.id.panelBarometer),
            findViewById(R.id.panelNoise),
            findViewById(R.id.panelTorch),
            findViewById(R.id.panelDevice)
        )

        tabButtons = listOf(
            findViewById(R.id.tabLevel),
            findViewById(R.id.tabCompass),
            findViewById(R.id.tabLight),
            findViewById(R.id.tabVibration),
            findViewById(R.id.tabBarometer),
            findViewById(R.id.tabNoise),
            findViewById(R.id.tabTorch),
            findViewById(R.id.tabDevice)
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

        tvDbValue = findViewById(R.id.tvDbValue)
        progressDb = findViewById(R.id.progressDb)
        tvDbLabel = findViewById(R.id.tvDbLabel)
        tvDbAvg = findViewById(R.id.tvDbAvg)
        tvDbPeak = findViewById(R.id.tvDbPeak)
        btnToggleMic = findViewById(R.id.btnToggleMic)

        btnTorchToggle = findViewById(R.id.btnTorchToggle)
        btnSosToggle = findViewById(R.id.btnSosToggle)
        etMorseInput = findViewById(R.id.etMorseInput)
        tvMorsePreview = findViewById(R.id.tvMorsePreview)
        btnSendMorse = findViewById(R.id.btnSendMorse)

        tvDeviceSpecs = findViewById(R.id.tvDeviceSpecs)
        tvSensorList = findViewById(R.id.tvSensorList)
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
            prefs.edit().putFloat("offset_x", offsetXDeg).putFloat("offset_y", offsetYDeg).apply()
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

        btnToggleMic.setOnClickListener {
            buzzClick(light = true)
            if (isRecordingNoise) {
                stopNoiseMeter()
            } else {
                ensureMicPermissionAndStart()
            }
        }

        findViewById<MaterialButton>(R.id.btnResetDb).setOnClickListener {
            dbSum = 0.0
            dbCount = 0
            dbPeak = 0.0
            smoothDb = 0.0
            tvDbAvg.text = "-- dB"
            tvDbPeak.text = "-- dB"
            tvDbValue.text = "--"
            progressDb.progress = 0
            buzzClick(light = true)
        }

        btnTorchToggle.setOnClickListener {
            buzzClick(light = false)
            stopBlinkLoop()
            setTorch(!isTorchOn)
        }

        btnSosToggle.setOnClickListener {
            buzzClick(light = false)
            if (isBlinking) {
                stopBlinkLoop()
                setTorch(false)
            } else {
                startMorsePattern("SOS", loop = true)
            }
        }

        btnSendMorse.setOnClickListener {
            buzzClick(light = true)
            val text = etMorseInput.text.toString().trim().uppercase(Locale.US)
            if (text.isEmpty()) {
                Toast.makeText(this, "Nhập chữ cần phát mã Morse trước nhé", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (isBlinking) {
                stopBlinkLoop()
                setTorch(false)
            } else {
                startMorsePattern(text, loop = false)
            }
        }
    }

    private fun selectTab(index: Int) {
        if (currentTab == 5 && index != 5) stopNoiseMeter()
        if (currentTab == 6 && index != 6) {
            stopBlinkLoop()
            setTorch(false)
        }

        currentTab = index
        panels.forEachIndexed { i, panel ->
            panel.visibility = if (i == index) View.VISIBLE else View.GONE
        }

        tvHeaderTitle.text = when (index) {
            0 -> "Thước Thủy"
            1 -> "La Bàn & Từ Trường"
            2 -> "Đo Độ Sáng"
            3 -> "Đồ Thị Rung Chấn"
            4 -> "Áp Suất & Độ Cao"
            5 -> "Đo Độ Ồn (dB)"
            6 -> "Đèn Pin & Morse"
            else -> "Thông Tin Máy"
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
        if (index == 7) updateDeviceInfoPanel()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return

        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                if (currentTab != 1) return
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                var azimuth = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                if (azimuth < 0f) azimuth += 360f
                updateSmoothCompass(azimuth)
            }

            Sensor.TYPE_ACCELEROMETER -> {
                for (i in 0..2) {
                    accelValues[i] = accelValues[i] + 0.1f * (event.values[i] - accelValues[i])
                }
                hasAccel = true
                if (currentTab == 0) {
                    handleLevelUpdate(event.values[0], event.values[1], event.values[2])
                } else if (currentTab == 1 && rotationVectorSensor == null && hasMag) {
                    handleCompassFallbackUpdate()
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
                for (i in 0..2) {
                    magValues[i] = magValues[i] + 0.1f * (event.values[i] - magValues[i])
                }
                hasMag = true
                handleMagneticFieldUpdate(magValues[0], magValues[1], magValues[2])
                if (currentTab == 1 && rotationVectorSensor == null && hasAccel) {
                    handleCompassFallbackUpdate()
                }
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
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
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

    private fun handleCompassFallbackUpdate() {
        val ok = SensorManager.getRotationMatrix(rotationMatrix, null, accelValues, magValues)
        if (!ok) return

        SensorManager.getOrientation(rotationMatrix, orientationAngles)
        var azimuth = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
        if (azimuth < 0f) azimuth += 360f
        updateSmoothCompass(azimuth)
    }

    private fun updateSmoothCompass(rawAzimuth: Float) {
        if (!isCompassInitialized) {
            smoothAzimuth = rawAzimuth
            isCompassInitialized = true
        } else {
            var diff = rawAzimuth - smoothAzimuth
            if (diff > 180f) diff -= 360f
            if (diff < -180f) diff += 360f
            if (abs(diff) < 0.7f) return
            smoothAzimuth = (smoothAzimuth + 0.08f * diff + 360f) % 360f
        }

        compassView.updateAzimuth(smoothAzimuth)
        val rounded = smoothAzimuth.toInt() % 360
        if (rounded != lastShownCompassDeg) {
            lastShownCompassDeg = rounded
            tvCompassHeading.text = "$rounded° — ${directionLabel(smoothAzimuth)}"
        }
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

    // --- NOISE (DECIBEL) METER ---
    private fun ensureMicPermissionAndStart() {
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            startNoiseMeter()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    @SuppressLint("MissingPermission")
    private fun startNoiseMeter() {
        if (isRecordingNoise) return
        val sampleRate = 44100
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) {
            tvDbLabel.text = "Micro không sẵn sàng"
            return
        }

        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            minBuf
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            tvDbLabel.text = "Không khởi tạo được Micro"
            return
        }

        audioRecord = recorder
        isRecordingNoise = true
        btnToggleMic.text = "Dừng đo"
        btnToggleMic.setBackgroundColor(ContextCompat.getColor(this, R.color.danger))

        recorder.startRecording()
        val buffer = ShortArray(minBuf / 2)

        noiseThread = Thread {
            while (isRecordingNoise) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) {
                    var sumSq = 0.0
                    for (i in 0 until read) {
                        val s = buffer[i].toDouble()
                        sumSq += s * s
                    }
                    val rms = sqrt(sumSq / read).coerceAtLeast(1.0)
                    // Ước lượng mức dB SPL gần đúng từ PCM 16-bit
                    val rawDb = (20.0 * log10(rms / 32768.0) + 96.0).coerceIn(20.0, 110.0)
                    smoothDb = if (smoothDb == 0.0) rawDb else smoothDb + 0.2 * (rawDb - smoothDb)

                    dbSum += smoothDb
                    dbCount++
                    if (smoothDb > dbPeak) dbPeak = smoothDb
                    val avg = dbSum / dbCount

                    runOnUiThread {
                        if (!isRecordingNoise) return@runOnUiThread
                        val dbInt = smoothDb.toInt()
                        tvDbValue.text = "$dbInt"
                        progressDb.progress = dbInt.coerceIn(0, 110)
                        tvDbAvg.text = String.format(Locale.getDefault(), "%.0f dB", avg)
                        tvDbPeak.text = String.format(Locale.getDefault(), "%.0f dB", dbPeak)

                        val (label, colorRes) = when {
                            dbInt < 40 -> "Yên tĩnh (phòng ngủ / thư viện)" to R.color.accent
                            dbInt < 60 -> "Vừa phải (văn phòng / nói chuyện)" to R.color.accent_cyan
                            dbInt < 75 -> "Hơi ồn (quán cà phê / quạt lớn)" to R.color.warn
                            else -> "Ồn lớn (giao thông / loa mạnh)" to R.color.danger
                        }
                        tvDbLabel.text = label
                        tvDbLabel.setTextColor(ContextCompat.getColor(this, colorRes))
                    }
                }
            }
        }.apply { start() }
    }

    private fun stopNoiseMeter() {
        isRecordingNoise = false
        try {
            noiseThread?.join(250)
        } catch (_: Exception) {
        }
        noiseThread = null
        try {
            audioRecord?.stop()
        } catch (_: Exception) {
        }
        try {
            audioRecord?.release()
        } catch (_: Exception) {
        }
        audioRecord = null

        btnToggleMic.text = "Bắt đầu đo"
        btnToggleMic.setBackgroundColor(ContextCompat.getColor(this, R.color.accent))
    }

    // --- FLASHLIGHT / SOS / MORSE ---
    private fun setTorch(on: Boolean) {
        val id = torchCameraId ?: run {
            Toast.makeText(this, "Máy không có đèn flash sau", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            cameraManager.setTorchMode(id, on)
            isTorchOn = on
            runOnUiThread {
                btnTorchToggle.text = if (on) "TẮT ĐÈN PIN" else "BẬT ĐÈN PIN"
                btnTorchToggle.setBackgroundColor(
                    ContextCompat.getColor(this, if (on) R.color.warn else R.color.btn_secondary)
                )
            }
        } catch (_: Exception) {
        }
    }

    private fun startMorsePattern(text: String, loop: Boolean) {
        if (torchCameraId == null) {
            Toast.makeText(this, "Máy không có đèn flash sau", Toast.LENGTH_SHORT).show()
            return
        }
        stopBlinkLoop()
        val encoded = text.mapNotNull { morseMap[it] }.joinToString(" ")
        tvMorsePreview.text = encoded.ifEmpty { "Không có ký tự hợp lệ (dùng A-Z, 0-9)" }
        if (encoded.isEmpty()) return

        isBlinking = true
        btnSosToggle.text = "Dừng chớp"
        btnSendMorse.text = "Dừng phát"

        val unitMs = 170L
        blinkThread = Thread {
            try {
                do {
                    for (ch in encoded) {
                        if (!isBlinking) break
                        when (ch) {
                            '.' -> {
                                setTorch(true)
                                Thread.sleep(unitMs)
                                setTorch(false)
                                Thread.sleep(unitMs)
                            }
                            '-' -> {
                                setTorch(true)
                                Thread.sleep(unitMs * 3)
                                setTorch(false)
                                Thread.sleep(unitMs)
                            }
                            ' ' -> Thread.sleep(unitMs * 2)
                            '/' -> Thread.sleep(unitMs * 5)
                        }
                    }
                    if (loop && isBlinking) Thread.sleep(unitMs * 7)
                } while (loop && isBlinking)
            } catch (_: InterruptedException) {
            } finally {
                isBlinking = false
                setTorch(false)
                runOnUiThread {
                    btnSosToggle.text = "Chớp SOS khẩn cấp"
                    btnSendMorse.text = "Phát mã Morse"
                }
            }
        }.apply { start() }
    }

    private fun stopBlinkLoop() {
        isBlinking = false
        blinkThread?.interrupt()
        blinkThread = null
        btnSosToggle.text = "Chớp SOS khẩn cấp"
        btnSendMorse.text = "Phát mã Morse"
    }

    // --- DEVICE INFO ---
    private fun updateDeviceInfoPanel() {
        val batteryIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100 / scale) else -1
        val tempC = (batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val chargingText = if (status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        ) "Đang sạc" else "Dùng pin"

        val refreshRate = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display?.refreshRate ?: 60f
        } else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.refreshRate
        }

        val allSensors = sensorManager.getSensorList(Sensor.TYPE_ALL)
        val hasBaro = if (pressureSensor != null) "Có" else "Không"

        tvDeviceSpecs.text = buildString {
            appendLine("• Thiết bị: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("• Hệ điều hành: Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("• Màn hình: ${String.format(Locale.getDefault(), "%.0f Hz", refreshRate)}")
            appendLine("• Pin: $pct% ($chargingText) • Nhiệt độ: ${String.format(Locale.getDefault(), "%.1f°C", tempC)}")
            appendLine("• Áp suất kế (Barometer): $hasBaro")
            append("• Tổng số cảm biến: ${allSensors.size}")
        }

        val keyNames = allSensors.take(16).joinToString("\n") { s ->
            "• ${s.name}"
        }
        val extra = if (allSensors.size > 16) "\n... và ${allSensors.size - 16} cảm biến khác" else ""
        tvSensorList.text = keyNames + extra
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
