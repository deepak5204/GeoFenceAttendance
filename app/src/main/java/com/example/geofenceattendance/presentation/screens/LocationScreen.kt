
package com.example.geofenceattendance.presentation.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.geofenceattendance.location.getLocationPermissionStatus
import com.example.geofenceattendance.presentation.viewmodels.LocationViewModel

@Composable
fun LocationScreen(
    modifier: Modifier = Modifier,
    viewModel: LocationViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    var permissionStatus by remember {
        mutableStateOf(getLocationPermissionStatus(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permissionStatus = getLocationPermissionStatus(context)
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionStatus = getLocationPermissionStatus(context)
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val locationState = viewModel.uiState

    Column(
        modifier = modifier.padding(16.dp)
    ) {
        Text(text = "GeoAttend")

        Button(
            onClick = {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        ) {
            Text("Grant Location Permission")
        }

        Spacer(modifier = Modifier.height(13.dp))

        Text("Permission: ${permissionStatus.name}")

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.fetchCurrentLocation()
            },
            enabled = !locationState.isLoading
        ) {
            Text("Get Current Location")
        }


        Button(
            onClick = {
                val latitude = locationState.latitude
                val longitude = locationState.longitude

                if (latitude != null && longitude != null) {
                    viewModel.registerGeofence(latitude, longitude)
                }
            },
            enabled = locationState.latitude != null &&
                    locationState.longitude != null
        ) {
            Text("Register Geofence")
        }

        locationState.geofenceStatus?.let {
            Text(it)
        }

        if (locationState.isLoading) {
            CircularProgressIndicator()
        }

        locationState.latitude?.let {
            Text("Latitude: $it")
        }

        locationState.longitude?.let {
            Text("Longitude: $it")
        }

        locationState.error?.let {
            Text("Error: $it")
        }
    }
}
