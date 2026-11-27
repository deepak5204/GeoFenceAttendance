package com.example.geofenceattendance.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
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
        hasCoarseLocationPermission(context) -> LocationPermissionStatus.APPROXIMATE

        hasFineLocationPermission(context) -> LocationPermissionStatus.PRECISE

        else -> LocationPermissionStatus.DENIED
    }
}