package com.project.autospeedmonitor.data.notification

import com.project.autospeedmonitor.data.remote.dto.SpeedingEvent
import com.project.autospeedmonitor.domain.manager.RentalCompanyNotificationSender
import kotlinx.coroutines.delay

class AwsNotificationSenderImpl : RentalCompanyNotificationSender {
    override suspend fun sendSpeedExceededNotification(
        event: SpeedingEvent,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        //TODO("Not yet implemented")
    }

    override suspend fun sendIgnitionOffNotification(
        event: SpeedingEvent,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        // TODO("Not yet implemented")
    }

}
