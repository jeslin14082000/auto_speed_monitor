package com.project.autospeedmonitor.data.remote.dto

data class Rental(
    val rentalId: String? = null,
    val car_license_plate: String? = null,
    val company_notification_channel_type: String? = null,
    val max_speed_limit_kph: Int? = null,
    val renter_contact_info: String? = null,
    val created_at: Any? = null,
    val updated_at: Any? = null,
)
