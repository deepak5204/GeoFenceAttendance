package com.example.geofenceattendance.presentation.viewmodels

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.geofenceattendance.receiver.GeofenceBroadcastReceiver
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest

@HiltViewModel
class LocationViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    var uiState by mutableStateOf(LocationUiState())
        private set

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    fun fetchCurrentLocation() {

        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            uiState = LocationUiState(
                error = "Location permission not granted"
            )
            return
        }

        uiState = LocationUiState(isLoading = true)

        try {
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                CancellationTokenSource().token
            ).addOnSuccessListener { location ->

                uiState = if (location != null) {
                    LocationUiState(
                        latitude = location.latitude,
                        longitude = location.longitude
                    )
                } else {
                    LocationUiState(
                        error = "Unable to retrieve location"
                    )
                }
            }.addOnFailureListener { exception ->

                uiState = LocationUiState(
                    error = exception.localizedMessage
                        ?: "Location request failed"
                )
            }
        } catch (exception: SecurityException) {
            uiState = LocationUiState(
                error = "Location permission is required"
            )
        }
    }


    private val geofencingClient: GeofencingClient =
        LocationServices.getGeofencingClient(context)

    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(
            context,
            GeofenceBroadcastReceiver::class.java
        )

        PendingIntent.getBroadcast(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }


    fun registerGeofence(
        latitude: Double,
        longitude: Double
    ) {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted) {
            uiState = uiState.copy(
                error = "Precise location permission is required"
            )
            return
        }

        val geofence = Geofence.Builder()
            .setRequestId("geoattend_location")
            .setCircularRegion(
                latitude,
                longitude,
                200f
            )
            .setTransitionTypes(
                Geofence.GEOFENCE_TRANSITION_ENTER or
                        Geofence.GEOFENCE_TRANSITION_EXIT
            )
            .setNotificationResponsiveness(5000)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .build()

        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()

        try {
            geofencingClient.addGeofences(
                request,
                geofencePendingIntent
            ).addOnSuccessListener {
                uiState = uiState.copy(
                    error = null,
                    geofenceStatus = "Geofence registered successfully"
                )
                Log.d("GeoAttend", "Geofence registered")
            }.addOnFailureListener { exception ->
                uiState = uiState.copy(
                    geofenceStatus = null,
                    error = exception.localizedMessage
                        ?: "Geofence registration failed"
                )
            }
        } catch (exception: SecurityException) {
            uiState = uiState.copy(
                error = "Location permission is required"
            )
        }
    }
}