package com.project.autospeedmonitor.data.repository

import com.project.autospeedmonitor.data.car_api.GetCarData
import com.project.autospeedmonitor.data.car_api.common.Constants
import com.project.autospeedmonitor.data.car_api.dto.VehicleData
import com.project.autospeedmonitor.domain.repository.GetCarSpeedDataRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCarSpeedDataRepositoryImpl @Inject constructor(
    private val api: GetCarData
): GetCarSpeedDataRepository {
    override fun observeSpeed(): Flow<VehicleData> {
        val id = listOf(Constants.CAR_SPEED, Constants.IGNITION_STATUS)
        return  api.fetchData(id)
    }

}