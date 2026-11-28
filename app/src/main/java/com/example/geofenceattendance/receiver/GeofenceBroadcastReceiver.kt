package com.example.geofenceattendance.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val event = GeofencingEvent.fromIntent(intent)

        if (event == null) {
            Log.e("GeoAttend", "Geofencing event is null")
            return
        }

        if (event.hasError()) {
            Log.e(
                "GeoAttend",
                "Geofencing error: ${event.errorCode}"
            )
            return
        }

        Log.d(
            "GeoAttend",
            "Transition received: ${event.geofenceTransition}"
        )

        Log.d(
            "GeoAttend",
            "Triggered geofences: ${event.triggeringGeofences?.map { it.requestId }}"
        )

        when (event.geofenceTransition) {

            Geofence.GEOFENCE_TRANSITION_ENTER -> {
                Log.d("GeoAttend", "Entered geofence")

                GeofenceNotificationHelper.showNotification(
                    context,
                    "Attendance Area",
                    "You have entered your workplace area.",
                    1001
                )
            }

            Geofence.GEOFENCE_TRANSITION_EXIT -> {
                Log.d("GeoAttend", "Exited geofence")

                GeofenceNotificationHelper.showNotification(
                    context,
                    "Attendance Area",
                    "You have left your workplace area.",
                    1002
                )
            }

            else -> Log.d("GeoAttend", "Unknown transition")
        }
    }
}