package com.project.autospeedmonitor.data.car_api

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.car.VehiclePropertyIds
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.project.autospeedmonitor.R
import com.project.autospeedmonitor.data.car.CarPropertyReader
import com.project.autospeedmonitor.data.car.PropertyChangeCallback
import com.project.autospeedmonitor.data.car_api.dto.IgnitionStatus
import com.project.autospeedmonitor.data.car_api.dto.VehicleData
import com.project.autospeedmonitor.data.car_api.dto.VehicleSpeed
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class CarDataService : Service() {

    private lateinit var carPropertyReader: CarPropertyReader
    private var vehicleData = VehicleData()

    companion object {
        private const val NOTIFICATION_ID = 1
        private const val NOTIFICATION_CHANNEL_ID = "CarDataServiceChannel"

        private val _dataFlow = MutableSharedFlow<VehicleData>(replay = 1)
        val dataFlow = _dataFlow.asSharedFlow()
    }

    private val propertyChangeCallback = object : PropertyChangeCallback {
        override fun onPropertyChanged(propertyId: Int, value: Any?) {
            val updatedData = when (propertyId) {
                VehiclePropertyIds.IGNITION_STATE -> {
                    val ignitionStatus = IgnitionStatus(
                        propertyId = propertyId,
                        status = "OK",
                        value = value as? Int ?: 0,
                        unit = "STATE"
                    )
                    vehicleData.copy(ignitionStatus = ignitionStatus)
                }
                VehiclePropertyIds.PERF_VEHICLE_SPEED -> {
                    val speedStatus = VehicleSpeed(
                        propertyId = propertyId,
                        status = "OK",
                        value = (value as? Float ?: 0.0f).toDouble(),
                        unit = "KPH"
                    )
                    vehicleData.copy(vehicleSpeed = speedStatus)
                }
                else -> vehicleData
            }
            vehicleData = updatedData
            _dataFlow.tryEmit(vehicleData)
        }

        override fun onError(propertyId: Int, zone: Int) {
        }
    }

    override fun onCreate() {
        super.onCreate()
        carPropertyReader = CarPropertyReader.Builder(applicationContext)
            .addProperty(VehiclePropertyIds.IGNITION_STATE)
            .addProperty(VehiclePropertyIds.PERF_VEHICLE_SPEED)
            .setCallback(propertyChangeCallback)
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, createNotification())
        carPropertyReader.startListening()
        return START_STICKY
    }

    override fun onDestroy() {
        carPropertyReader.stopListening()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotification(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Auto Speed Monitor Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Auto Speed Monitor")
            .setContentText("Monitoring vehicle speed and ignition.")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()
    }
}