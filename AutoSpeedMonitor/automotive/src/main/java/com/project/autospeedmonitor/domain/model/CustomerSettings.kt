package com.project.autospeedmonitor.domain.model

data class CustomerSettings(
    val customerId: String,
    val maxPermittedSpeedKPH: Double,
    val notificationChannelType: NotificationChannelType
)

enum class NotificationChannelType {
    FIREBASE,
    AWS,
    NONE
}
