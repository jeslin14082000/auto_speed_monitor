package com.project.autospeedmonitor.data.car_api

import com.project.autospeedmonitor.data.car_api.dto.VehicleData
import kotlinx.coroutines.flow.Flow

interface GetCarData {

    fun fetchData(propertyIds: List<Int>): Flow<VehicleData>
}