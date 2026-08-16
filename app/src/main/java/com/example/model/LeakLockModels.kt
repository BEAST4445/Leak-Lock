package com.example.model

enum class SafetyState(val label: String) {
    SAFE("SAFE"),
    WARNING("WARNING"),
    EMERGENCY_LEAK("GAS LEAK DETECTED"),
    SHUTTING_OFF("SHUTTING OFF VALVE"),
    RESTORED("SAFETY RESTORED")
}

enum class ValveState(val label: String) {
    OPEN("Valve Open"),
    CLOSING("Valve Closing..."),
    CLOSED("Valve Closed")
}

enum class DeviceType {
    DETECTOR,
    VALVE,
    GATEWAY_HUB
}

data class DeviceItem(
    val id: String,
    val name: String,
    val type: DeviceType,
    val isOnline: Boolean,
    val batteryLevel: Int, // e.g. 92
    val signalStrength: String, // "Strong (-45 dBm)", "Medium", "Weak"
    val temperature: String, // "24°C (Normal)"
    val firmwareVersion: String, // "v2.4.1"
    val lastSyncTime: String, // "2 mins ago"
    val location: String // "Kitchen Main Counter"
)

data class EmergencyContact(
    val id: String,
    val name: String,
    val relationship: String,
    val phone: String,
    val email: String,
    val isNotified: Boolean = false,
    val deliveryStatus: String = "Pending", // "Delivered (0.4s)", "Calling...", "SMS Sent"
    val smsEnabled: Boolean = true,
    val callEnabled: Boolean = true,
    val whatsappEnabled: Boolean = true
)

enum class AlertSeverity {
    INFO,
    WARNING,
    CRITICAL
}

data class AlertEvent(
    val id: String,
    val timestamp: String,
    val title: String,
    val description: String,
    val severity: AlertSeverity,
    val gasLevel: Int,
    val location: String,
    val valveAction: String,
    val resolved: Boolean = true
)

enum class ReminderCategory {
    PIPE_CHECK,
    SENSOR_INSPECT,
    CLEAN_DEVICE,
    TEST_ALARM,
    TEST_VALVE
}

data class MaintenanceTask(
    val id: String,
    val title: String,
    val description: String,
    val category: ReminderCategory,
    val dueDate: String,
    val recurrence: String, // "Every 30 Days", "Every 3 Months"
    val isCompleted: Boolean = false
)

data class GasReadingPoint(
    val timeLabel: String,
    val gasLevelPercent: Float
)

data class SafetyAnalytics(
    val gasReadings24h: List<GasReadingPoint>,
    val weeklyAverageGas: Float, // 14.5%
    val valveActivationsCount: Int, // 3
    val systemHealthScore: Int, // 98%
    val totalAlertsThisMonth: Int // 2
)

data class InAppNotification(
    val id: String,
    val title: String,
    val message: String,
    val type: AlertSeverity,
    val timestamp: String,
    val isRead: Boolean = false
)

data class UserProfile(
    val fullName: String = "Alex Henderson",
    val phone: String = "+1 (555) 234-5678",
    val email: String = "alex.henderson@leaklock.io",
    val address: String = "742 Evergreen Terrace, Apt 4B, Springfield",
    val gasType: String = "LPG (Liquefied Petroleum Gas)",
    val autoShutoffEnabled: Boolean = true,
    val autoShutoffThresholdPercent: Int = 70,
    val sirenVolume: Int = 100, // 0 - 100%
    val isDarkMode: Boolean = true
)
