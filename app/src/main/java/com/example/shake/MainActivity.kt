package com.example.shake

import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt
class MainActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var sm: SensorManager
    private var linAcc: Sensor? = null
    private var gyro: Sensor? = null
    private lateinit var tA: TextView
    private lateinit var tG: TextView
    private lateinit var toggleSensor: ToggleButton
    private lateinit var swSmooth: Switch
    private lateinit var seek: SeekBar
    private lateinit var btnColor: Button
    private lateinit var txtThreshold: TextView
    private var focused = "Linear Acceleration"
    private var threshold = 8f
    private var smooth = false
    private val alpha = 0.80f
    private var fxA = 0f; private var fyA = 0f; private var fzA = 0f
    private var fxG = 0f; private var fyG = 0f; private var fzG = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sm = getSystemService(SENSOR_SERVICE) as SensorManager
        linAcc = sm.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
        gyro = sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        //UI bind
        tA = findViewById(R.id.txtAccel)
        tG = findViewById(R.id.txtGyro)
        toggleSensor = findViewById(R.id.toggleSensor)
        swSmooth = findViewById(R.id.switchOn)
        seek = findViewById(R.id.seekThreshold)
        btnColor = findViewById(R.id.btnColor)
        txtThreshold = findViewById(R.id.txtThreshold)

        //Växla sensor LAccel/Gyro
        toggleSensor.setOnCheckedChangeListener { _, isChecked ->
            focused = if (isChecked) "Gyroscope" else "Linear Acceleration"
            updateUI()
            reRegister()
        }

        //Smooth ON/OFF
        swSmooth.isChecked = false
        swSmooth.setOnCheckedChangeListener { _, isChecked -> smooth = isChecked }

        //Threshold 1->20
        seek.max = 19
        seek.progress = (threshold - 1f).toInt()
        txtThreshold.text = "Threshold: ${"%.1f".format(threshold)}"
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, f: Boolean) {
                threshold = 1f + p
                txtThreshold.text = "Threshold: ${"%.1f".format(threshold)}"
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })

        updateUI()
    }

    override fun onResume() {
        super.onResume()
        reRegister()
    }
    override fun onPause() {
        super.onPause()
        sm.unregisterListener(this)
    }
    private fun reRegister() {
        sm.unregisterListener(this)
        when (focused) {
            "Linear Acceleration" -> linAcc?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
            "Gyroscope" -> gyro?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        }
    }

    private fun updateUI() {
        tA.visibility = if (focused == "Linear Acceleration") View.VISIBLE else View.GONE
        tG.visibility = if (focused == "Gyroscope") View.VISIBLE else View.GONE
        if ((focused == "Linear Acceleration" && linAcc == null) ||
            (focused == "Gyroscope" && gyro == null)
        ) toast("$focused not available on this device")
    }

    override fun onSensorChanged(e: SensorEvent) {
        when (e.sensor.type) {
            Sensor.TYPE_LINEAR_ACCELERATION -> {
                var x = e.values[0]; var y = e.values[1]; var z = e.values[2]
                if (smooth) { fxA = lp(fxA, x); fyA = lp(fyA, y); fzA = lp(fzA, z); x = fxA; y = fyA; z = fzA }
                val a = mag(x, y, z)
                tA.text = "Linear Accel\nx=%.2f  y=%.2f  z=%.2f".format(x, y, z)
                btnColor.setBackgroundColor(
                    when {
                        a < 1.5f -> Color.GREEN
                        a < 4.0f -> Color.YELLOW
                        else     -> Color.RED
                    }
                )
                if (focused == "Linear Acceleration" && a > threshold) {
                    notify("Shake! |a|=${"%.2f".format(a)} (linear)")
                }
            }

            Sensor.TYPE_GYROSCOPE -> {
                var x = e.values[0]; var y = e.values[1]; var z = e.values[2]
                if (smooth) { fxG = lp(fxG, x); fyG = lp(fyG, y); fzG = lp(fzG, z); x = fxG; y = fyG; z = fzG }
                val w = mag(x, y, z)
                tG.text = "Gyroscope\nx=%.2f  y=%.2f  z=%.2f".format(x, y, z)
                if (focused == "Gyroscope" && w > threshold / 3f) {
                    notify("Fast rotation! |ω|=${"%.2f".format(w)} rad/s")
                }
            }
        }
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    private fun mag(x: Float, y: Float, z: Float) = sqrt(x * x + y * y + z * z)
    private fun lp(prev: Float, now: Float) = alpha * prev + (1f - alpha) * now
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
    private fun notify(s: String) = toast(s)
}
