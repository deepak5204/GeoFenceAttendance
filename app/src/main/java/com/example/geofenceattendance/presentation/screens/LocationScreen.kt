package com.example.geofenceattendance.presentation.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.geofenceattendance.location.LocationPermissionStatus

@Composable
fun LocationScreen(modifier: Modifier = Modifier) {

    var permissionStatus by remember {
        mutableStateOf(LocationPermissionStatus.DENIED)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        val fineGranted =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

        val coarseGranted =
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        permissionStatus = when {
            fineGranted -> LocationPermissionStatus.PRECISE
            coarseGranted -> LocationPermissionStatus.APPROXIMATE
            else -> LocationPermissionStatus.DENIED
        }
    }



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
            Text(text = "Grant Location Permission")

        }

        Spacer(modifier.height(13.dp))

        Text(text = permissionStatus.name)
    }
}