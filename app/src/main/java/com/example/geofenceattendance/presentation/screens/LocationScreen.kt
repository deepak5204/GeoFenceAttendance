
package com.example.geofenceattendance.presentation.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.geofenceattendance.location.LocationPermissionStatus
import com.example.geofenceattendance.location.getLocationPermissionStatus
import com.example.geofenceattendance.location.hasBackgroundLocationPermission
import com.example.geofenceattendance.presentation.viewmodels.LocationViewModel
import com.example.geofenceattendance.receiver.GeofenceNotificationHelper

@Composable
fun LocationScreen(
    modifier: Modifier = Modifier
        .padding(12.dp),
    viewModel: LocationViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    var permissionStatus by remember {
        mutableStateOf(getLocationPermissionStatus(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {

        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        Log.d("GeoAttendPermission", "Fine: $fine")
        Log.d("GeoAttendPermission", "Coarse: $coarse")


        permissionStatus = getLocationPermissionStatus(context)
    }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            Log.d("GeoAttend", "Notification permission: $granted")
        }

    val lifecycleOwner = LocalLifecycleOwner.current

    var hasBackgroundPermission by remember {
        mutableStateOf(hasBackgroundLocationPermission(context))
    }

    var showBackgroundRationale by remember {
        mutableStateOf(false)
    }

    val backgroundPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            hasBackgroundPermission =
                hasBackgroundLocationPermission(context)
        }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionStatus = getLocationPermissionStatus(context)

                hasBackgroundPermission =
                    hasBackgroundLocationPermission(context)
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



        if (showBackgroundRationale) {
            AlertDialog(
                onDismissRequest = {
                    showBackgroundRationale = false
                },
                title = {
                    Text("Background Location Required")
                },
                text = {
                    Text(
                        "GeoAttend needs background location access " +
                                "to detect when you enter or leave your " +
                                "attendance location, even when the app " +
                                "is not open."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showBackgroundRationale = false

                            when {
                                Build.VERSION.SDK_INT >=
                                        Build.VERSION_CODES.R -> {

                                    val intent = Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts(
                                            "package",
                                            context.packageName,
                                            null
                                        )
                                    )

                                    context.startActivity(intent)
                                }

                                Build.VERSION.SDK_INT >=
                                        Build.VERSION_CODES.Q -> {

                                    backgroundPermissionLauncher.launch(
                                        Manifest.permission.ACCESS_BACKGROUND_LOCATION
                                    )
                                }
                            }
                        }
                    ) {
                        Text("Continue")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showBackgroundRationale = false
                        }
                    ) {
                        Text("Not now")
                    }
                }
            )
        }


        Text(
            text = when {
                permissionStatus != LocationPermissionStatus.PRECISE ->
                    "Precise foreground permission required"

                hasBackgroundPermission ->
                    "Background Permission: GRANTED"

                else ->
                    "Background Permission: NOT GRANTED"
            }
        )

        if (!hasBackgroundPermission &&
            permissionStatus == LocationPermissionStatus.PRECISE
        ) {
            Button(
                onClick = {
                    showBackgroundRationale = true
                }
            ) {
                Text("Enable Background Location")
            }
        }

        Spacer(Modifier.height(15.dp))

        Button(
            onClick = {
                GeofenceNotificationHelper.showNotification(
                    context = context,
                    title = "GeoAttend Test",
                    message = "Notification is working!",
                    notificationId = 1001
                )
            }
        ) {
            Text("Test Notification")
        }
    }



}
