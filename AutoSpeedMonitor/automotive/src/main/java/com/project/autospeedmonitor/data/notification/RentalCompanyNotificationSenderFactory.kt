package com.project.autospeedmonitor.data.notification

import com.project.autospeedmonitor.domain.manager.RentalCompanyNotificationSender
import com.project.autospeedmonitor.domain.model.NotificationChannelType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RentalCompanyNotificationSenderFactory @Inject constructor(
    private val firebaseSender: FirebaseNotificationSenderImpl,
    private val awsSender: AwsNotificationSenderImpl
) {

    fun create(channelType: NotificationChannelType): RentalCompanyNotificationSender {
        return when (channelType) {
            NotificationChannelType.FIREBASE -> firebaseSender
            NotificationChannelType.AWS -> awsSender
            NotificationChannelType.NONE -> firebaseSender

        }
    }
}
