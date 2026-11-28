package com.example.geofenceattendance.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

fun hasFineLocationPermission(context: Context): Boolean {
    val result = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    return result == PackageManager.PERMISSION_GRANTED
}

fun hasCoarseLocationPermission(context: Context): Boolean{
    val result = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    return result == PackageManager.PERMISSION_GRANTED
}

fun getLocationPermissionStatus(
    context: Context
): LocationPermissionStatus{
    return when{
        hasFineLocationPermission(context) -> LocationPermissionStatus.PRECISE

        hasCoarseLocationPermission(context) -> LocationPermissionStatus.APPROXIMATE

        else -> LocationPermissionStatus.DENIED
    }
}


fun hasBackgroundLocationPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        return true
    }

    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_BACKGROUND_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
}