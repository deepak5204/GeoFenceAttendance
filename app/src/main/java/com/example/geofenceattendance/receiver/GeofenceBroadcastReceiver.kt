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

        if (event == null || event.hasError()) {
            Log.e("GeoAttend", "Geofencing event error")
            return
        }

        val transition = event.geofenceTransition

        when (transition) {
            Geofence.GEOFENCE_TRANSITION_ENTER ->
                Log.d("GeoAttend", "Entered geofence")

            Geofence.GEOFENCE_TRANSITION_EXIT ->
                Log.d("GeoAttend", "Exited geofence")

            else ->
                Log.d("GeoAttend", "Unknown geofence transition")
        }
    }
}
