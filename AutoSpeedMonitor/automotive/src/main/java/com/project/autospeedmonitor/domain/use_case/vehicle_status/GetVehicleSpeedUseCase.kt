package com.project.autospeedmonitor.domain.use_case.vehicle_status

import com.project.autospeedmonitor.data.car_api.dto.VehicleData
import com.project.autospeedmonitor.domain.repository.GetCarSpeedDataRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetVehicleSpeedUseCase @Inject constructor(
    private val getSpeed: GetCarSpeedDataRepository
) {
    fun fetchData(): Flow<VehicleData> {
        return getSpeed.observeSpeed()
    }
}