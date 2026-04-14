package com.nozcodex.growgreen.utils

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

class ShakeDetector(
    context: Context,
    private val onShake: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var lastShakeTime = 0L

    fun start() {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    private var shakeStartTime = 0L

    override fun onSensorChanged(event: SensorEvent?) {
        val x = event?.values?.get(0) ?: 0f
        val y = event?.values?.get(1) ?: 0f
        val z = event?.values?.get(2) ?: 0f

        val acceleration = Math.sqrt((x * x + y * y + z * z).toDouble()) - SensorManager.GRAVITY_EARTH
        
        // Threshold para detectar movimento vigoroso
        if (acceleration > 13) { 
            val currentTime = System.currentTimeMillis()
            
            if (shakeStartTime == 0L) {
                shakeStartTime = currentTime
            } else if (currentTime - shakeStartTime > 1500) { // Agitar por 1,5 segundos
                shakeStartTime = 0L // Reseta para a próxima
                onShake()
            }
        } else {
            // Se parar de agitar, reseta o tempo de início
            shakeStartTime = 0L
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
