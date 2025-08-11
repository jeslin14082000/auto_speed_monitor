package com.project.autospeedmonitor.data.remote

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.Gson
import com.project.autospeedmonitor.data.remote.dto.Rental
import com.project.autospeedmonitor.domain.repository.RentalConfigRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AppFirebaseMessagingService: FirebaseMessagingService() {
    @Inject
    lateinit var rentalConfigRepository: RentalConfigRepository

    @Inject
    lateinit var gson: Gson

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        if (remoteMessage.data.isNotEmpty()) {
            val data = remoteMessage.data

            val rentalId = data["rentalId"]
            val carLicensePlate = data["car_license_plate"]
            val companyNotificationChannelType = data["company_notification_channel_type"]
            val maxSpeedLimitKph = data["max_speed_limit_kph"]?.toIntOrNull()
            val renterContactInfo = data["renter_contact_info"]
            val createdAt = data["created_at"]
            val updatedAt = data["updated_at"]

            if (carLicensePlate != null && maxSpeedLimitKph != null && companyNotificationChannelType != null) {
                try {
                    val updatedRentalConfig = Rental(
                        rentalId = rentalId,
                        car_license_plate = carLicensePlate,
                        company_notification_channel_type = companyNotificationChannelType,
                        max_speed_limit_kph = maxSpeedLimitKph,
                        renter_contact_info = renterContactInfo,
                        created_at = createdAt,
                        updated_at = updatedAt
                    )
                    rentalConfigRepository.saveCurrentRentalConfig(updatedRentalConfig)

                } catch (e: Exception) {

                }
            } else {

            }
        }
    }


    override fun onNewToken(token: String) {
        super.onNewToken(token)
        println("AppFirebaseMessagingService: New FCM token: $token")
        // Send this token to your backend server so it can send messages to this device
    }
}
