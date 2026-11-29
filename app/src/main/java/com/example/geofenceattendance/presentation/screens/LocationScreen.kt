package com.example.geofenceattendance.presentation.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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

@Composable
fun LocationScreen(
    modifier: Modifier = Modifier, viewModel: LocationViewModel = hiltViewModel()
) {


    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var permissionStatus by remember {
        mutableStateOf(getLocationPermissionStatus(context))
    }

    var hasBackgroundPermission by remember {
        mutableStateOf(hasBackgroundLocationPermission(context))
    }

    var hasNotificationPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var showBackgroundRationale by remember {
        mutableStateOf(false)
    }

    val locationState = viewModel.uiState

    // Foreground location permission
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permissionStatus = getLocationPermissionStatus(context)
        hasBackgroundPermission = hasBackgroundLocationPermission(context)
    }

    // Background location permission
    val backgroundPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        hasBackgroundPermission = hasBackgroundLocationPermission(context)
    }

    // Notification permission
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        hasNotificationPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Refresh permissions whenever the user returns to the app
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionStatus = getLocationPermissionStatus(context)
                hasBackgroundPermission = hasBackgroundLocationPermission(context)

                hasNotificationPermission =
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || ContextCompat.checkSelfPermission(
                        context, Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val isPreciseLocationGranted = permissionStatus == LocationPermissionStatus.PRECISE

    Scaffold { scaffoldPadding ->

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(scaffoldPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Header
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "GeoAttend", style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = "Workplace attendance management",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Location permission card
            SectionTitle(
                title = "Permissions", subtitle = "Required for automatic attendance detection"
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    PermissionStatusRow(
                        title = "Precise location", granted = isPreciseLocationGranted
                    )

                    HorizontalDivider()

                    PermissionStatusRow(
                        title = "Background location", granted = hasBackgroundPermission
                    )

                    HorizontalDivider()

                    PermissionStatusRow(
                        title = "Notifications", granted = hasNotificationPermission
                    )

                    if (!isPreciseLocationGranted) {
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(), onClick = {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }) {
                            Text("Grant location permission")
                        }
                    }

                    if (isPreciseLocationGranted && !hasBackgroundPermission) {
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(), onClick = {
                                showBackgroundRationale = true
                            }) {
                            Text("Enable background location")
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(), onClick = {
                                notificationPermissionLauncher.launch(
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                            }) {
                            Text("Enable notifications")
                        }
                    }
                }
            }

            // Current location section
            SectionTitle(
                title = "Current location", subtitle = "Your device's latest location"
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    if (locationState.latitude != null && locationState.longitude != null) {
                        CoordinateRow(
                            label = "Latitude", value = locationState.latitude.toString()
                        )

                        CoordinateRow(
                            label = "Longitude", value = locationState.longitude.toString()
                        )
                    } else {
                        Text(
                            text = "Location not available",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = "Fetch your current location to continue.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !locationState.isLoading &&
                                permissionStatus != LocationPermissionStatus.DENIED,
                        onClick = {
                            viewModel.fetchCurrentLocation()
                        }
                    ) {
                        if (locationState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )

                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        Text(
                            text = if (locationState.isLoading) {
                                "Fetching location..."
                            } else {
                                "Refresh location"
                            }
                        )
                    }
                }
            }

            // Geofence section
            SectionTitle(
                title = "Workplace geofence", subtitle = "Configure your attendance boundary"
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Geofence status", style = MaterialTheme.typography.titleSmall
                        )

                        StatusBadge(
                            text = if (locationState.geofenceStatus != null) {
                                "Registered"
                            } else {
                                "Not registered"
                            }, success = locationState.geofenceStatus != null
                        )
                    }

                    Text(
                        text = "Boundary radius: 200 metres",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    locationState.geofenceStatus?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = locationState.latitude != null && locationState.longitude != null && isPreciseLocationGranted,
                        onClick = {
                            val latitude = locationState.latitude
                            val longitude = locationState.longitude

                            if (latitude != null && longitude != null) {
                                viewModel.registerGeofence(
                                    latitude, longitude
                                )
                            }
                        }) {
                        Text("Register workplace geofence")
                    }

                    if (!isPreciseLocationGranted) {
                        Text(
                            text = "Precise location permission is required to register a geofence.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Error display
            locationState.error?.let { error ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = error,
                        modifier = Modifier.padding(14.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    // Background permission explanation
    if (showBackgroundRationale) {
        AlertDialog(onDismissRequest = {
            showBackgroundRationale = false
        }, title = {
            Text("Background location access")
        }, text = {
            Text(
                "GeoAttend needs background location access to " + "detect when you enter or leave your workplace " + "even when the app is not open."
            )
        }, confirmButton = {
            TextButton(
                onClick = {
                    showBackgroundRationale = false

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts(
                                "package", context.packageName, null
                            )
                        )
                        context.startActivity(intent)

                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        backgroundPermissionLauncher.launch(
                            Manifest.permission.ACCESS_BACKGROUND_LOCATION
                        )
                    }
                }) {
                Text("Continue")
            }
        }, dismissButton = {
            TextButton(
                onClick = {
                    showBackgroundRationale = false
                }) {
                Text("Cancel")
            }
        })
    }
}

@Composable
private fun SectionTitle(
    title: String, subtitle: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = title, style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PermissionStatusRow(
    title: String, granted: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title, style = MaterialTheme.typography.bodyMedium
        )

        StatusBadge(
            text = if (granted) "Granted" else "Not granted", success = granted
        )
    }
}

@Composable
private fun CoordinateRow(
    label: String, value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value, style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
private fun StatusBadge(
    text: String, success: Boolean
) {
    val backgroundColor = if (success) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }

    val contentColor = if (success) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    Surface(
        shape = RoundedCornerShape(50), color = backgroundColor
    ) {
        Text(
            text = text, modifier = Modifier.padding(
                horizontal = 10.dp, vertical = 5.dp
            ), color = contentColor, style = MaterialTheme.typography.labelSmall
        )
    }
}
