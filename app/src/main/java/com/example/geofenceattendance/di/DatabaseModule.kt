package com.example.geofenceattendance.di

import android.content.Context
import androidx.room.Room
import com.example.geofenceattendance.data.local.dao.AttendanceDao
import com.example.geofenceattendance.data.local.database.AttendanceDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAttendanceDatabase(@ApplicationContext context: Context): AttendanceDatabase {
        return Room.databaseBuilder(
            context,
            AttendanceDatabase::class.java,
            "geoAttendance_database"
        )
            .build()
    }

    @Provides
    @Singleton
    fun provideAttendanceDao(
        database: AttendanceDatabase
    ): AttendanceDao {
      return database.attendanceDao()
    }
}