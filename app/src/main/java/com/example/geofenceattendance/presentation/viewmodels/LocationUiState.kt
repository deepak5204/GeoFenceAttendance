package com.example.geofenceattendance.presentation.viewmodels


data class LocationUiState(
    val isLoading: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val error: String? = null,
    val geofenceStatus: String? = null
)