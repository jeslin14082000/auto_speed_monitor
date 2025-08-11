package com.project.autospeedmonitor.data.car_api.common

import android.car.VehiclePropertyIds

object Constants {
    const val CAR_SPEED                 = VehiclePropertyIds.PERF_VEHICLE_SPEED
    const val IGNITION_STATUS           = VehiclePropertyIds.IGNITION_STATE

    object IgnitionState {
        const val UNDEFINED = 0
        const val LOCK = 1
        const val OFF = 2
        const val ACC = 3
        const val ON = 4
        const val START = 5
    }
}