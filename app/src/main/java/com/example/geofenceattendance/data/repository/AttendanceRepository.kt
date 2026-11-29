package com.example.geofenceattendance.data.repository

import com.example.geofenceattendance.data.local.dao.AttendanceDao
import com.example.geofenceattendance.data.local.entity.AttendanceEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttendanceRepository @Inject constructor(
    private val attendanceDao: AttendanceDao
) {

    suspend fun saveAttendance(
        eventType: String,
        latitude: Double?,
        longitude: Double?
    ) {
        val attendance = AttendanceEntity(
            eventType = eventType,
            latitude = latitude,
            longitude = longitude,
            timestamp = System.currentTimeMillis()
        )

        attendanceDao.insertAttendance(attendance)
    }

    fun getAllAttendance(): Flow<List<AttendanceEntity>> {
        return attendanceDao.getAllAttendance()
    }
}