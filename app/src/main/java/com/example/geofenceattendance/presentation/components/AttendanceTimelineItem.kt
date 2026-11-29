package com.example.geofenceattendance.presentation.components


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.geofenceattendance.data.local.entity.AttendanceEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AttendanceTimelineItem(
    attendance: AttendanceEntity
) {
    val isEntry = attendance.eventType == "ENTER"

    val eventColor = if (isEntry) {
        Color(0xFF2E7D32)
    } else {
        MaterialTheme.colorScheme.error
    }

    val eventTitle = if (isEntry) "Checked in" else "Checked out"

    val time = SimpleDateFormat(
        "hh:mm a",
        Locale.getDefault()
    ).format(Date(attendance.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = eventColor.copy(alpha = 0.12f)
            ) {
                Box(
                    modifier = Modifier.padding(10.dp)
                ) {
                    Text(
                        text = if (isEntry) "IN" else "OUT",
                        color = eventColor,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = eventTitle,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = time,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Lat: ${attendance.latitude}, Long: ${attendance.longitude}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
