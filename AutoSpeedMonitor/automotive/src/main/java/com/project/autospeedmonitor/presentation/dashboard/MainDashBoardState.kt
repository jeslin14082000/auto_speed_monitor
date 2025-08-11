package com.project.autospeedmonitor.presentation.dashboard

import com.project.autospeedmonitor.data.car_api.dto.VehicleData

data class MainDashBoardState(
    val isLoading: Boolean = false,
    val status: VehicleData? = null,
    val error: String = ""
)

