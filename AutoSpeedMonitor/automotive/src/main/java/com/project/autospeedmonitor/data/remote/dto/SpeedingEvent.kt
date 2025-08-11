package com.project.autospeedmonitor.data.remote.dto

data class SpeedingEvent(
    val actual_speed_kph: Double? = null,
    val rental_id: String? = null,
    val speed_limit_at_event_kph: Double? = null,

    val timestamp: Any? = null,
)
