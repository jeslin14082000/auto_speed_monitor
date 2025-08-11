package com.project.autospeedmonitor.data.notification

import android.util.Log
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.project.autospeedmonitor.data.remote.dto.Rental
import com.project.autospeedmonitor.data.remote.dto.SpeedingEvent
import com.project.autospeedmonitor.domain.manager.RentalCompanyNotificationSender
import kotlinx.coroutines.delay

private const val TAG = "FirebaseDBManager"
class FirebaseNotificationSenderImpl : RentalCompanyNotificationSender {


    private val database: FirebaseDatabase by lazy {
        val db = FirebaseDatabase.getInstance()
        db.useEmulator("10.0.2.2", 9000)
        db
    }


    private val speedingEventsRef: DatabaseReference
        get() = database.getReference("speedingEvents")

    override suspend fun sendSpeedExceededNotification(
        event: SpeedingEvent,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val newEventNode = speedingEventsRef.push()
        val eventId = newEventNode.key

        if (eventId == null) {
            onFailure(IllegalStateException("Failed to generate a new event ID."))
            return
        }

        val eventWithTimestamp = event.copy(timestamp = ServerValue.TIMESTAMP)

        newEventNode.setValue(eventWithTimestamp)
            .addOnSuccessListener {
                Log.d(TAG, "Speeding event with ID $eventId successfully logged for rental ${event.rental_id}.")
                onSuccess(eventId)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to log speeding event: $eventId", e)
                onFailure(e)
            }
    }

    override suspend fun sendIgnitionOffNotification(
        event: SpeedingEvent,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val newEventNode = speedingEventsRef.push()
        val eventId = newEventNode.key

        if (eventId == null) {
            onFailure(IllegalStateException("Failed to generate a new event ID."))
            return
        }

        val eventWithTimestamp = event.copy(timestamp = ServerValue.TIMESTAMP)

        newEventNode.setValue(eventWithTimestamp)
            .addOnSuccessListener {
                Log.d(TAG, "Speeding event with ID $eventId successfully logged for rental ${event.rental_id}.")
                onSuccess(eventId)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to log speeding event: $eventId", e)
                onFailure(e)
            }
    }
}