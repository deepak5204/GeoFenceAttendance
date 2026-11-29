package com.example.geofenceattendance.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.geofenceattendance.data.repository.AttendanceRepository
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class GeofenceBroadcastReceiver : BroadcastReceiver() {

    @Inject
    lateinit var attendanceRepository: AttendanceRepository


    override fun onReceive(context: Context, intent: Intent) {

        val event = GeofencingEvent.fromIntent(intent)

        if (event == null || event.hasError()) {
            Log.e("Geofence Attendance", "Invalid geofencing event")
            return
        }


        val eventType = when (event.geofenceTransition) {

            Geofence.GEOFENCE_TRANSITION_ENTER -> "ENTER"

            Geofence.GEOFENCE_TRANSITION_EXIT -> "EXIT"

            else -> {
                Log.d("Geofence Attendance", "Unknown transition")
                return
            }
        }


        val location = event.triggeringLocation

        if (location == null) {
            Log.e("Geofence Attendance", "Triggering location unavailable")
            return
        }

        // Display Notification
        val message = if (eventType == "ENTER") {
            "You have entered your workplace area."
        } else {
            "You have left your workplace area."
        }

        GeofenceNotificationHelper.showNotification(
            context = context,
            title = "Attendance Area",
            message = message,
            notificationId = if (eventType == "ENTER") 1001 else 1002
        )


        // Persist attendance event
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                attendanceRepository.saveAttendance(
                    eventType = eventType,
                    latitude = location.latitude,
                    longitude = location.longitude
                )

                Log.d("Geofence Attendance", "$eventType attendance saved")

            } catch (exception: Exception) {
                Log.e(
                    "Geofence Attendance", "Failed to save attendance", exception
                )
            } finally {
                pendingResult.finish()
            }
        }

    }
}