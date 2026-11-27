package com.example.geofenceattendance.presentation.viewmodels

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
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
}