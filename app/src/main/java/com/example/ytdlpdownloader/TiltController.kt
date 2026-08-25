package com.example.ytdlpdownloader

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs

class TiltController(context: Context, private val onTilt: (roll: Float, pitch: Float) -> Unit) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    
    // Sensitivity factor
    private val maxRotation = 15f 

    fun start() {
        rotationSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
            val rotationMatrix = FloatArray(9)
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            
            val orientation = FloatArray(3)
            SensorManager.getOrientation(rotationMatrix, orientation)

            // Convert to degrees and scale for subtle effect
            // orientation[1] is pitch, orientation[2] is roll
            val pitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
            val roll = Math.toDegrees(orientation[2].toDouble()).toFloat()

            // Clamp and smooth
            val scaledRoll = (roll / 45f) * maxRotation
            val scaledPitch = (pitch / 45f) * maxRotation

            onTilt(scaledRoll.coerceIn(-maxRotation, maxRotation), scaledPitch.coerceIn(-maxRotation, maxRotation))
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}