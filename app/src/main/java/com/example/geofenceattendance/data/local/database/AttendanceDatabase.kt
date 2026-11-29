package com.example.geofenceattendance.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.geofenceattendance.data.local.dao.AttendanceDao
import com.example.geofenceattendance.data.local.entity.AttendanceEntity

@Database(entities = [AttendanceEntity::class], version = 1, exportSchema = false)

abstract class AttendanceDatabase : RoomDatabase() {
    abstract fun attendanceDao(): AttendanceDao
}