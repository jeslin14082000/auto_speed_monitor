@file:Suppress("DEPRECATION")

package com.project.autospeedmonitor.data.car

import android.car.Car
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.content.Context
import android.util.Log

class CarPropertyReader private constructor(
    private val context: Context,
    private val propertyIds: List<Int>,
    private val callback: PropertyChangeCallback
) {

    private var car: Car? = null
    private var carPropertyManager: CarPropertyManager? = null

    private val carPropertyEventCallback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(value: CarPropertyValue<*>?) {
            value?.let {
                callback.onPropertyChanged(it.propertyId, it.value)
            }
        }

        override fun onErrorEvent(propertyId: Int, zone: Int) {
            Log.e(TAG, "Error event for property $propertyId at zone $zone")
            callback.onError(propertyId, zone)
        }
    }

    fun startListening() {
        try {
            car = Car.createCar(context).apply {
                carPropertyManager = getCarManager(Car.PROPERTY_SERVICE) as CarPropertyManager
            }

            propertyIds.forEach { id ->
                carPropertyManager?.registerCallback(
                    carPropertyEventCallback,
                    id,
                    CarPropertyManager.SENSOR_RATE_ONCHANGE
                )
            }

        } catch (e: Exception) {
            Log.e(TAG, "Failed to start listening: ${e.message}", e)
        }
    }

    fun stopListening() {
        try {
            propertyIds.forEach { id ->
                carPropertyManager?.unregisterCallback(carPropertyEventCallback, id)
            }
            car?.disconnect()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop listening: ${e.message}", e)
        }
    }

    class Builder(private val context: Context) {
        private val properties = mutableListOf<Int>()
        private var callback: PropertyChangeCallback? = null

        fun addProperty(propertyId: Int) = apply {
            properties.add(propertyId)
        }

        fun setCallback(callback: PropertyChangeCallback) = apply {
            this.callback = callback
        }

        fun build(): CarPropertyReader {
            requireNotNull(callback) { "Callback must be set before building CarPropertyReader" }
            return CarPropertyReader(context, properties, callback!!)
        }
    }

    companion object {
        private const val TAG = "CarPropertyReader"
    }
}

interface PropertyChangeCallback {
    fun onPropertyChanged(propertyId: Int, value: Any?)
    fun onError(propertyId: Int, zone: Int)
}
