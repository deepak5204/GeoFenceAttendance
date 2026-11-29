package com.example.geofenceattendance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.geofenceattendance.presentation.navigation.GeoAttendNavigation
import com.example.geofenceattendance.presentation.screens.AttendanceHistoryScreen
import com.example.geofenceattendance.presentation.screens.LocationScreen
import com.example.geofenceattendance.ui.theme.GeoFenceAttendanceTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GeoFenceAttendanceTheme {
                Surface(
                    color = MaterialTheme.colorScheme.background
                ) {
                    GeoAttendNavigation()
                }
            }
        }
    }
}
