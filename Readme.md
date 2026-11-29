# Geofence Attendance – Smart Location-Based Attendance System

Geofence Attendance App is an Android application that automates attendance tracking using
geofencing technology. It detects entry and exit events within a predefined geographical boundary,
records attendance, and notifies users of location-based events.

Built with Kotlin and modern Android technologies.

---

## Screenshots

The following screenshots showcase the application's user interface and primary functionality.

|              Home / Location Screen              |                       Attendance History                       |
|:------------------------------------------------:|:--------------------------------------------------------------:|
| ![Home Screen](docs/screenshots/home_screen.png) | ![Attendance History](docs/screenshots/attendance_history.png) |

|                       Location Permission                        |                               Notification                               |
|:----------------------------------------------------------------:|:------------------------------------------------------------------------:|
| ![Location Permission](docs/screenshots/location_permission.png) | ![Attendance Notification](docs/screenshots/attendance_notification.png) |

---

## Core Features

### 1. Location Detection

Retrieves and displays device coordinates using Google Play Services Fused Location Provider.

### 2. Geofencing

Registers geographical boundaries and detects ENTER/EXIT transitions using the Geofencing API. Uses
`GeofenceBroadcastReceiver` to receive geofence transition events.

### 3. Automated Attendance

Records geofence events with event type, latitude, longitude, and timestamp.

### 4. Notifications

Delivers attendance notifications through Android Notification Channels, with runtime permission
handling for Android 13+.

### 5. Background Processing

Handles geofence transitions through `GeofenceBroadcastReceiver` without requiring the application
UI to remain active.

### 6. Local Data Persistence

Stores attendance records using Room Database with DAO and Repository abstractions.

---

## Technology Stack

| Category                 | Technologies                                                        |
|--------------------------|---------------------------------------------------------------------|
| Language                 | Kotlin                                                              |
| UI Development           | Jetpack Compose, Material 3                                         |
| Architecture             | MVVM, Layered Architecture                                          |
| Dependency Injection     | Hilt                                                                |
| Local Storage            | Room Database                                                       |
| Location & Geofencing    | Fused Location Provider, Geofencing API                             |
| Asynchronous Programming | Kotlin Coroutines                                                   |
| Navigation               | Navigation Compose                                                  |
| Build & Code Generation  | Gradle Kotlin DSL, KSP                                              |
| Platform Integration     | Android BroadcastReceiver, NotificationManager, Runtime Permissions |

---

## Architecture

Geofence Attendance follows **MVVM with a layered architecture**, separating UI responsibilities,
data management, and Android system-level event handling.

### Architecture Overview

```text
                  Presentation Layer
             ┌─────────────────────────┐
             │   Jetpack Compose UI    │
             │       ViewModels        │
             └────────────┬────────────┘
                          │
                          ▼
                   Repository Layer
             ┌─────────────────────────┐
             │   AttendanceRepository │
             └────────────┬────────────┘
                          │
                          ▼
                     Data Layer
             ┌─────────────────────────┐
             │       AttendanceDao     │
             │       Room Database     │
             └─────────────────────────┘


               Android System Events
             ┌─────────────────────────┐
             │   Geofencing API        │
             └────────────┬────────────┘
                          │
                          ▼
             ┌─────────────────────────┐
             │ GeofenceBroadcastReceiver│
             └────────────┬────────────┘
                          │
                 ┌────────┴────────┐
                 ▼                 ▼
             Repository       Notification
                 │             Management
                 ▼
             Room Database
```

### Key Responsibilities

| Component            | Responsibility                                       |
|----------------------|------------------------------------------------------|
| Presentation         | Compose UI and ViewModel-driven state management     |
| Repository           | Coordinates attendance data operations               |
| Data Layer           | Room database and DAO-based persistence              |
| Geofence Receiver    | Processes ENTER/EXIT transition events               |
| Notification Manager | Delivers attendance-related notifications            |
| Hilt                 | Dependency injection and object lifecycle management |

**Design Considerations**

- Separation of concerns between UI, data, and system event handling.
- Event-driven geofence processing without continuous location polling.
- Centralized data access through the repository layer.
- Persistent local attendance records using Room Database.

## Geofencing Workflow

Geofence Attendance uses the Android Geofencing API to monitor geographical boundaries and process
location-based attendance events.

```text
       Application Initialization
                  │
                  ▼
        Check Location Permissions
                  │
                  ▼
          Retrieve Coordinates
                  │
                  ▼
           Register Geofence
                  │
                  ▼
       Android OS Monitors Boundary
                  │
                  ▼
        Geofence Transition Event
                  │
                  ▼
       GeofenceBroadcastReceiver
                  │
                  ▼
          Process Transition
                  │
          ┌───────┴────────┐
          ▼                ▼
    Save Attendance    Trigger Notification
      via Room
          │
          ▼
    Attendance History
```

By delegating geofence monitoring to Android OS, Geofence Attendance avoids continuous location
polling, reducing unnecessary location requests and associated battery consumption.

## Notification Management

Geofence Attendance uses Android's NotificationManager to notify users when a geofence ENTER or EXIT
event is detected by GeofenceBroadcastReceiver.

- Dedicated notification channel for Android 8.0 (API 26+).
- Runtime notification permission handling for Android 13 (API 33+).
- High-priority notifications for attendance events.

---

## Local Data Persistence

Geofence Attendance uses **Room Database** for persistent local storage of attendance records,
ensuring recorded events remain accessible across application restarts.

### Attendance Record

| Field       | Description                             |
|-------------|-----------------------------------------|
| `id`        | Auto-generated primary key              |
| `eventType` | Geofence transition type (ENTER / EXIT) |
| `latitude`  | Latitude at the time of the event       |
| `longitude` | Longitude at the time of the event      |
| `timestamp` | Date and time of the recorded event     |

Database operations are managed through Room DAO and Repository abstractions, keeping persistence
logic separate from the presentation layer.

---

## Project Structure

The application follows a layered, feature-focused architecture separating data, location handling,
and Jetpack Compose UI.

```text
com.example.geofenceattendance/
├── data/
│   ├── local/
│   │   ├── AttendanceDao.kt
│   │   ├── AttendanceDatabase.kt
│   │   └── AttendanceEntity.kt
│   └── repository/
│       └── AttendanceRepository.kt
├── di/
│   └── DatabaseModule.kt
├── location/
│   └── LocationPermissionChecker.kt
├── presentation/
│   ├── components/
│   ├── navigation/
│   │   └── GGeofenceAttendanceNavigation.kt
│   ├── screens/
│   │   ├── AttendanceHistoryScreen.kt
│   │   └── LocationScreen.kt
│   └── viewmodels/
│       ├── AttendanceViewModel.kt
│       └── LocationViewModel.kt
├── receiver/
│   ├── GeofenceBroadcastReceiver.kt
│   └── GeofenceNotificationHelper.kt
├── ui/theme/
├── GeoFenceAttendanceApp.kt
└── MainActivity.kt

```

---

## Android Permissions

Geofence Attendance requires specific permissions to support location monitoring and notifications.

| Permission                   | Purpose                                          |
|------------------------------|--------------------------------------------------|
| `ACCESS_FINE_LOCATION`       | Access precise location                          |
| `ACCESS_COARSE_LOCATION`     | Access approximate location                      |
| `ACCESS_BACKGROUND_LOCATION` | Enable background location access where required |
| `POST_NOTIFICATIONS`         | Display notifications on Android 13+             |

Permissions are requested at runtime in accordance with Android platform requirements.

---

## Setup & Installation

### Prerequisites

- Android Studio
- Compatible JDK and Android SDK
- Android device or emulator with Google Play Services
- Location services enabled

### Clone the repository

```bash
git clone https://github.com/deepak5204/GeoFenceAttendance.git
```

Open the project in Android Studio, sync Gradle, and run the application. Grant the required
location and notification permissions.

## Testing

- TLocation retrieval and permissions.
- Geofence registration and ENTER/EXIT events.
- BroadcastReceiver event handling.
- Room database persistence.
- Notification generation and delivery.
- UI and navigation.

**Note:** Geofencing and notification behavior may vary across Android versions and devices.
Physical-device testing is recommended to verify background execution and notification reliability.

---

---

## Future Enhancements

- Employee authentication and role-based access control.
- Multiple office and workplace location support.
- Backend integration and cloud-based attendance synchronization.
- Attendance reports and analytics.
- Administrative dashboard.
- Duplicate attendance event detection and prevention.
-

---

## Key Learnings

Developing Geofence Attendance provided hands-on experience in:

- Integrating Google Play Services for location-based functionality.
- Implementing geofencing and BroadcastReceiver event handling.
- Managing runtime permissions and background location access.
- Handling notifications across Android versions.
- Applying MVVM architecture and dependency injection with Hilt.
- Implementing local persistence using Room Database.
- Building reactive UI with Jetpack Compose.