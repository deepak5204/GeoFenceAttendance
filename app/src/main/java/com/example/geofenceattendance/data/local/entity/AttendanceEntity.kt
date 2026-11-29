package com.example.geofenceattendance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance")
data class AttendanceEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val eventType: String,

    val latitude: Double?,

    val longitude: Double?,

    val timestamp: Long
)