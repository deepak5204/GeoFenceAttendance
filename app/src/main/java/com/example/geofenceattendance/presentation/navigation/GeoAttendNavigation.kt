package com.example.geofenceattendance.presentation.navigation


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.geofenceattendance.presentation.screens.AttendanceHistoryScreen
import com.example.geofenceattendance.presentation.screens.LocationScreen
import androidx.compose.material.icons.Icons
import androidx.compose.ui.Modifier

@Composable
fun GeoAttendNavigation() {

    var selectedTab by remember {
        mutableIntStateOf(0)
    }

    Scaffold(
        bottomBar = {
            NavigationBar {

                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = "Location"
                        )
                    },
                    label = { Text("Location") }
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(
                            Icons.Default.History,
                            contentDescription = "History"
                        )
                    },
                    label = { Text("History") }
                )
            }
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> LocationScreen()
                1 -> AttendanceHistoryScreen()
            }
        }
    }
}