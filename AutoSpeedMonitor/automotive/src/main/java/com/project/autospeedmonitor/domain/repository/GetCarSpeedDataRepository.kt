package com.project.autospeedmonitor.domain.repository

import com.project.autospeedmonitor.data.car_api.dto.VehicleData
import kotlinx.coroutines.flow.Flow

interface GetCarSpeedDataRepository {
    fun observeSpeed(): Flow<VehicleData>
}