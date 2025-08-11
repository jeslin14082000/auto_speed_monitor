package com.project.autospeedmonitor.domain.use_case.check_for_alert

import android.util.Log
import com.project.autospeedmonitor.data.car_api.dto.VehicleData
import com.project.autospeedmonitor.data.notification.RentalCompanyNotificationSenderFactory
import com.project.autospeedmonitor.data.remote.dto.SpeedingEvent
import com.project.autospeedmonitor.domain.manager.AppNotificationManager
import com.project.autospeedmonitor.domain.model.NotificationChannelType
import com.project.autospeedmonitor.domain.repository.RentalConfigRepository // Changed from RentalSettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject


/**
 * Use case for checking for various alerts based on real-time vehicle data.
 *
 * This class handles:
 * - Checking if the vehicle's current speed exceeds a configured maximum speed limit.
 * - Displaying a local notification to the user if the speed limit is exceeded.
 * - Sending a remote notification to the rental company about the speeding event.
 *
 * @property notificationManager Manages showing local notifications on the user's device.
 * @property rentalConfigRepository Repository for accessing rental configuration data.
 * @property senderFactory Factory for creating notification senders for different rental company channels.
 * @property defaultDispatcher The CoroutineDispatcher to use for executing the use case, defaulting to Dispatchers.IO.
 */
class CheckForAlertsUseCase @Inject constructor(
    private val notificationManager: AppNotificationManager,
    private val rentalConfigRepository: RentalConfigRepository,
    private val senderFactory: RentalCompanyNotificationSenderFactory,
    private val defaultDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val IGNITION_ON_STATE = 4
    private val IGNITION_OFF_STATE = 2

    suspend fun execute(vehicleData: VehicleData) = withContext(defaultDispatcher) {
        try {
            val rentalConfig = rentalConfigRepository.getCurrentRentalConfig() // Retrieve the current rental configuration from the shared preference.

            if (rentalConfig == null) {
                Log.w("CheckForAlertsUseCase", "No rental configuration found in SharedPreferences.")
                return@withContext
            }

            // Get the maximum permitted speed and notification channel type from the rental configuration.
            val maxPermittedSpeedKPH = rentalConfig.max_speed_limit_kph?.toDouble()
            val notificationChannelType = try {
                rentalConfig.company_notification_channel_type?.let { NotificationChannelType.valueOf(it) }
            } catch (e: IllegalArgumentException) {
                Log.e("CheckForAlertsUseCase", "Invalid notification channel type: ${rentalConfig.company_notification_channel_type}", e)
                NotificationChannelType.NONE
            } ?: NotificationChannelType.NONE

            // Create a SpeedingEvent object to be used for remote notifications.
            val speedEvent = SpeedingEvent(
                actual_speed_kph = vehicleData.vehicleSpeed.value,
                rental_id = rentalConfig.rentalId ?: "UNKNOWN",
                speed_limit_at_event_kph = maxPermittedSpeedKPH ?: 0.0,
                timestamp = System.currentTimeMillis()
            )

            // Checking alert condition
            if (maxPermittedSpeedKPH != null && vehicleData.vehicleSpeed.value > maxPermittedSpeedKPH) {
                notificationManager.showSpeedAlert(
                    title = "Speed Limit Exceeded!",
                    message = "You are driving at ${String.format("%.1f", vehicleData.vehicleSpeed.value)} KPH, exceeding the limit of ${String.format("%.1f", maxPermittedSpeedKPH)} KPH."
                )

                if (notificationChannelType != NotificationChannelType.NONE) {
                    val rentalCompanySender = senderFactory.create(notificationChannelType)
                    rentalCompanySender.sendSpeedExceededNotification(
                        event = speedEvent,
                        onSuccess = { message ->
                            Log.d("NotificationSender", message)
                        },
                        onFailure = { exception ->
                            Log.e("NotificationSender", "Failed to send speeding event notification", exception)
                        }
                    )
                }
            }

            // Create a dummy SpeedingEvent for testing the notification using ignition status.
            val dummyIgnition = SpeedingEvent(
                actual_speed_kph = vehicleData.ignitionStatus.value.toDouble(),
                rental_id = rentalConfig.car_license_plate ?: "UNKNOWN",
                speed_limit_at_event_kph = maxPermittedSpeedKPH ?: 0.0,
                timestamp = System.currentTimeMillis()
            )

            if (vehicleData.ignitionStatus.value == IGNITION_ON_STATE) {
                notificationManager.showIgnitionAlert(
                    title = "Ignition Status",
                    message = "Vehicle ignition is currently ON."
                )
            } else if (vehicleData.ignitionStatus.value == IGNITION_OFF_STATE) {

                if (notificationChannelType != NotificationChannelType.NONE) {
                    val rentalCompanySender = senderFactory.create(notificationChannelType)
                    rentalCompanySender.sendIgnitionOffNotification(
                        event = dummyIgnition,
                        onSuccess = { message ->
                            Log.d("NotificationSender", message)
                        },
                        onFailure = { exception ->
                            Log.e("NotificationSender", "Failed to send Ignition event notification", exception)
                        }
                    )
                }
            }

        } catch (e: IllegalArgumentException) {
            Log.e("CheckForAlertsUseCase", "Error with customer ID or rental config data: ${e.message}", e)
        } catch (e: Exception) {
            Log.e("CheckForAlertsUseCase", "An unexpected error occurred: ${e.message}", e)
        }
    }
}
