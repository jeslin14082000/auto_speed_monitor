package com.project.autospeedmonitor.data.car_api.dto

data class  VehicleData(
    var vehicleSpeed: VehicleSpeed = VehicleSpeed(),
    var ignitionStatus: IgnitionStatus = IgnitionStatus()
)

