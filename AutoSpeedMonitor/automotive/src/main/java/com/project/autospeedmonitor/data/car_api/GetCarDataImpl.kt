
package com.project.autospeedmonitor.data.car_api

import android.content.Context
import android.content.Intent
import android.os.Build
import com.project.autospeedmonitor.data.car_api.dto.VehicleData
import kotlinx.coroutines.flow.Flow

class GetCarDataImpl(
    private val context: Context
) : GetCarData {

    override fun fetchData(propertyIds: List<Int>): Flow<VehicleData> {
        val serviceIntent = Intent(context, CarDataService::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }

        return CarDataService.dataFlow
    }
}