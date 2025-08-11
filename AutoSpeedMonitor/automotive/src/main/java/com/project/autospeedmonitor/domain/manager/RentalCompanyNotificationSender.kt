package com.project.autospeedmonitor.domain.manager

import com.project.autospeedmonitor.data.remote.dto.Rental
import com.project.autospeedmonitor.data.remote.dto.SpeedingEvent

interface RentalCompanyNotificationSender {
    suspend fun sendSpeedExceededNotification(
        event: SpeedingEvent,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    )

    suspend fun sendIgnitionOffNotification(
        event: SpeedingEvent,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    )
}