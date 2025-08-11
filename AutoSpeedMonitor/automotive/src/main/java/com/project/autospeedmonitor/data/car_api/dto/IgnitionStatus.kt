package com.project.autospeedmonitor.data.car_api.dto

data class IgnitionStatus(
    val propertyId: Int = 289408009, // IGNITION_STATE
    val status: String = "System malfunction detected",
    val unit: String = "state",
    val value: Int = 0
)
