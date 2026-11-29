
package com.example.geofenceattendance.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.geofenceattendance.data.local.entity.AttendanceEntity
import com.example.geofenceattendance.data.repository.AttendanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    repository: AttendanceRepository
) : ViewModel() {

    val attendanceHistory = repository.getAllAttendance()
        .map { records ->
            records.groupBy { attendance ->
                SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
                    .format(Date(attendance.timestamp))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    val todaySummary = repository.getAllAttendance()
        .map { records ->
            val today = SimpleDateFormat(
                "yyyyMMdd", Locale.getDefault()
            ).format(Date())

            val todayRecords = records.filter {
                SimpleDateFormat(
                    "yyyyMMdd", Locale.getDefault()
                ).format(Date(it.timestamp)) == today
            }

            TodaySummary(
                checkIns = todayRecords.count { it.eventType == "ENTER" },
                checkOuts = todayRecords.count { it.eventType == "EXIT" }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TodaySummary()
        )
}

data class TodaySummary(
    val checkIns: Int = 0,
    val checkOuts: Int = 0
)
