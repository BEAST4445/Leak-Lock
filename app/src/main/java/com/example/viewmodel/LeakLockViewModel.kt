package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class LeakLockViewModel : ViewModel() {

    private val _safetyState = MutableStateFlow(SafetyState.SAFE)
    val safetyState: StateFlow<SafetyState> = _safetyState.asStateFlow()

    private val _gasConcentration = MutableStateFlow(18f)
    val gasConcentration: StateFlow<Float> = _gasConcentration.asStateFlow()

    private val _valveState = MutableStateFlow(ValveState.OPEN)
    val valveState: StateFlow<ValveState> = _valveState.asStateFlow()

    private val _isEmergencyAlarmActive = MutableStateFlow(false)
    val isEmergencyAlarmActive: StateFlow<Boolean> = _isEmergencyAlarmActive.asStateFlow()

    private val _isSimulatingLeak = MutableStateFlow(false)
    val isSimulatingLeak: StateFlow<Boolean> = _isSimulatingLeak.asStateFlow()

    private val _isInvestorDemo = MutableStateFlow(false)
    val isInvestorDemo: StateFlow<Boolean> = _isInvestorDemo.asStateFlow()

    private val _investorDemoStep = MutableStateFlow(0)
    val investorDemoStep: StateFlow<Int> = _investorDemoStep.asStateFlow()

    private val _investorDemoNarration = MutableStateFlow("")
    val investorDemoNarration: StateFlow<String> = _investorDemoNarration.asStateFlow()

    private val _activeBannerNotification = MutableStateFlow<InAppNotification?>(null)
    val activeBannerNotification: StateFlow<InAppNotification?> = _activeBannerNotification.asStateFlow()

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(true)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _devices = MutableStateFlow<List<DeviceItem>>(
        listOf(
            DeviceItem(
                id = "dev_sensor_01",
                name = "LeakLock Gas Detector Pro",
                type = DeviceType.DETECTOR,
                isOnline = true,
                batteryLevel = 92,
                signalStrength = "Strong (-42 dBm)",
                temperature = "24.5°C (Normal)",
                firmwareVersion = "v2.4.1 (Latest)",
                lastSyncTime = "Just now",
                location = "Kitchen Island Stove"
            ),
            DeviceItem(
                id = "dev_valve_01",
                name = "LeakLock Solenoid Valve",
                type = DeviceType.VALVE,
                isOnline = true,
                batteryLevel = 98,
                signalStrength = "Strong (-46 dBm)",
                temperature = "22.8°C (Normal)",
                firmwareVersion = "v1.8.0",
                lastSyncTime = "1 min ago",
                location = "Main Gas Riser Inflow"
            ),
            DeviceItem(
                id = "dev_hub_01",
                name = "LeakLock Smart Gateway Hub",
                type = DeviceType.GATEWAY_HUB,
                isOnline = true,
                batteryLevel = 100,
                signalStrength = "Mesh Connected",
                temperature = "26.1°C (Normal)",
                firmwareVersion = "v3.0.2",
                lastSyncTime = "30 secs ago",
                location = "Hallway Distribution Box"
            )
        )
    )
    val devices: StateFlow<List<DeviceItem>> = _devices.asStateFlow()

    private val _contacts = MutableStateFlow<List<EmergencyContact>>(
        listOf(
            EmergencyContact(
                id = "c_1",
                name = "Eleanor (Mom)",
                relationship = "Family",
                phone = "+1 (555) 345-9876",
                email = "eleanor.h@gmail.com",
                deliveryStatus = "Verified Active",
                smsEnabled = true,
                callEnabled = true,
                whatsappEnabled = true
            ),
            EmergencyContact(
                id = "c_2",
                name = "Robert (Dad)",
                relationship = "Family",
                phone = "+1 (555) 789-1234",
                email = "robert.h@gmail.com",
                deliveryStatus = "Verified Active",
                smsEnabled = true,
                callEnabled = true,
                whatsappEnabled = true
            ),
            EmergencyContact(
                id = "c_3",
                name = "Daniel (Brother)",
                relationship = "Family",
                phone = "+1 (555) 654-3210",
                email = "dan.henderson@work.com",
                deliveryStatus = "Verified Active",
                smsEnabled = true,
                callEnabled = false,
                whatsappEnabled = true
            ),
            EmergencyContact(
                id = "c_4",
                name = "Marcus Vance (Neighbor)",
                relationship = "Neighbor (Apt 4A)",
                phone = "+1 (555) 432-8765",
                email = "marcus.v@building.net",
                deliveryStatus = "Verified Active",
                smsEnabled = true,
                callEnabled = false,
                whatsappEnabled = true
            )
        )
    )
    val contacts: StateFlow<List<EmergencyContact>> = _contacts.asStateFlow()

    private val _history = MutableStateFlow<List<AlertEvent>>(
        listOf(
            AlertEvent(
                id = "evt_01",
                timestamp = "13 Aug 2026, 03:42 PM",
                title = "Abnormal Gas Concentration Detected",
                description = "Gas level peaked at 62% in Kitchen. Quick ventilation resolved within 4 mins.",
                severity = AlertSeverity.WARNING,
                gasLevel = 62,
                location = "Kitchen Main Counter",
                valveAction = "Auto-warned, manual cancel",
                resolved = true
            ),
            AlertEvent(
                id = "evt_02",
                timestamp = "12 Aug 2026, 09:15 AM",
                title = "High Gas Warning - Stove Simmer",
                description = "Unlit burner detected. Concentration reached 45%. Auto alert sent to mobile.",
                severity = AlertSeverity.WARNING,
                gasLevel = 45,
                location = "Kitchen Main Counter",
                valveAction = "Alert issued",
                resolved = true
            ),
            AlertEvent(
                id = "evt_03",
                timestamp = "10 Aug 2026, 02:00 PM",
                title = "Scheduled Solenoid Valve Test Closed",
                description = "Automated bi-weekly solenoid mechanical shutoff test completed in 0.8s.",
                severity = AlertSeverity.INFO,
                gasLevel = 14,
                location = "Main Gas Riser Inflow",
                valveAction = "Valve closed & reopened",
                resolved = true
            ),
            AlertEvent(
                id = "evt_04",
                timestamp = "01 Aug 2026, 11:30 AM",
                title = "Firmware Upgrade v2.4.1 Installed",
                description = "Gas Detector sensor sensitivity calibration algorithm updated successfully.",
                severity = AlertSeverity.INFO,
                gasLevel = 16,
                location = "All Connected Devices",
                valveAction = "System Diagnostic Pass",
                resolved = true
            )
        )
    )
    val history: StateFlow<List<AlertEvent>> = _history.asStateFlow()

    private val _reminders = MutableStateFlow<List<MaintenanceTask>>(
        listOf(
            MaintenanceTask(
                id = "rem_1",
                title = "Inspect Flexible Gas Pipe & Hose",
                description = "Visually inspect rubber hose for cracks, bends or aging signs.",
                category = ReminderCategory.PIPE_CHECK,
                dueDate = "Due in 5 Days",
                recurrence = "Every 30 Days",
                isCompleted = false
            ),
            MaintenanceTask(
                id = "rem_2",
                title = "Test Solenoid Valve Auto-Cutoff",
                description = "Press 'Test Valve' button on app or hub to verify instant shutoff.",
                category = ReminderCategory.TEST_VALVE,
                dueDate = "Due Today",
                recurrence = "Every 14 Days",
                isCompleted = false
            ),
            MaintenanceTask(
                id = "rem_3",
                title = "Clean MQ-Gas Detector Mesh",
                description = "Use dry microfiber cloth to remove dust/grease buildup over sensor chamber.",
                category = ReminderCategory.CLEAN_DEVICE,
                dueDate = "Due in 18 Days",
                recurrence = "Every 60 Days",
                isCompleted = false
            ),
            MaintenanceTask(
                id = "rem_4",
                title = "Emergency Siren Buzzer Sound Test",
                description = "Perform a 3-second buzzer test to ensure 85dB alarm speaker is loud and clear.",
                category = ReminderCategory.TEST_ALARM,
                dueDate = "Due in 25 Days",
                recurrence = "Monthly",
                isCompleted = true
            )
        )
    )
    val reminders: StateFlow<List<MaintenanceTask>> = _reminders.asStateFlow()

    private val _analytics = MutableStateFlow(
        SafetyAnalytics(
            gasReadings24h = listOf(
                GasReadingPoint("00:00", 12f),
                GasReadingPoint("04:00", 14f),
                GasReadingPoint("07:00", 19f),
                GasReadingPoint("09:00", 22f),
                GasReadingPoint("12:00", 20f),
                GasReadingPoint("15:00", 17f),
                GasReadingPoint("18:00", 25f),
                GasReadingPoint("20:00", 19f),
                GasReadingPoint("23:00", 15f)
            ),
            weeklyAverageGas = 17.8f,
            valveActivationsCount = 4,
            systemHealthScore = 98,
            totalAlertsThisMonth = 2
        )
    )
    val analytics: StateFlow<SafetyAnalytics> = _analytics.asStateFlow()

    private val _notifications = MutableStateFlow<List<InAppNotification>>(
        listOf(
            InAppNotification(
                id = "notif_0",
                title = "LeakLock System Online",
                message = "All 3 IoT nodes connected. Kitchen gas concentration normal at 18%.",
                type = AlertSeverity.INFO,
                timestamp = "10 mins ago",
                isRead = false
            )
        )
    )
    val notifications: StateFlow<List<InAppNotification>> = _notifications.asStateFlow()

    private var simulationJob: Job? = null
    private var investorDemoJob: Job? = null

    // Simulation Methods

    fun triggerGasLeakSimulation() {
        if (_isSimulatingLeak.value || _isInvestorDemo.value) return
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            _isSimulatingLeak.value = true
            postNotification(
                title = "Simulation Started",
                message = "Simulating rising gas concentration in Kitchen.",
                severity = AlertSeverity.WARNING
            )

            // Progressive rises: 20% -> 35% -> 55% -> 75% (Warning) -> 90% (Emergency)
            val levels = listOf(20f, 35f, 55f, 75f, 90f)
            for (lvl in levels) {
                _gasConcentration.value = lvl
                if (lvl < 70f) {
                    _safetyState.value = SafetyState.SAFE
                } else if (lvl in 70f..84f) {
                    _safetyState.value = SafetyState.WARNING
                    postNotification(
                        title = "⚠️ High Gas Level Warning (${lvl.toInt()}%)",
                        message = "Abnormal gas concentration detected in Kitchen.",
                        severity = AlertSeverity.WARNING
                    )
                } else {
                    _safetyState.value = SafetyState.EMERGENCY_LEAK
                    _isEmergencyAlarmActive.value = true
                    postNotification(
                        title = "🚨 CRITICAL GAS LEAK (${lvl.toInt()}%)",
                        message = "Emergency! Immediate hazard detected in Kitchen.",
                        severity = AlertSeverity.CRITICAL
                    )
                }
                delay(1200)
            }

            // Auto-shutoff triggers at 90%
            delay(1500)
            _safetyState.value = SafetyState.SHUTTING_OFF
            _valveState.value = ValveState.CLOSING
            postNotification(
                title = "⚡ Auto Solenoid Valve Triggered",
                message = "Closing gas pipeline valve to prevent hazard...",
                severity = AlertSeverity.WARNING
            )

            delay(2000)
            _valveState.value = ValveState.CLOSED
            postNotification(
                title = "🔒 Valve Closed Successfully",
                message = "Gas supply automatically severed. Kitchen isolated.",
                severity = AlertSeverity.INFO
            )

            // Dispatch family notifications
            notifyAllContacts("Gas leak detected at home (90%). Valve automatically shut off.")

            // Log event
            logAlertEvent(
                title = "Gas Leak Detected (Simulation)",
                desc = "Sensor recorded 90% concentration. Solenoid shutoff executed in 1.2s.",
                severity = AlertSeverity.CRITICAL,
                gas = 90
            )

            _isSimulatingLeak.value = false
        }
    }

    fun runInvestorSafetyDemo() {
        investorDemoJob?.cancel()
        simulationJob?.cancel()
        investorDemoJob = viewModelScope.launch {
            _isInvestorDemo.value = true
            _isEmergencyAlarmActive.value = false

            // Step 1: Normal Home
            _investorDemoStep.value = 1
            _investorDemoNarration.value = "Phase 1: Normal Operation — Kitchen active. Sensor at safe 18% baseline. Solenoid valve open."
            _safetyState.value = SafetyState.SAFE
            _gasConcentration.value = 18f
            _valveState.value = ValveState.OPEN
            postNotification("System Status: Normal", "Home baseline gas level at 18%. WiFi mesh locked.", AlertSeverity.INFO)
            delay(3500)

            // Step 2: Gas Leak Detected
            _investorDemoStep.value = 2
            _investorDemoNarration.value = "Phase 2: Gas Leak Outbreak — Burner extinguished or line breached. MQ sensor registers rapid spike."
            val spikes = listOf(28f, 48f, 68f, 75f, 85f, 92f)
            for (s in spikes) {
                _gasConcentration.value = s
                if (s >= 75f && s < 85f) {
                    _safetyState.value = SafetyState.WARNING
                } else if (s >= 85f) {
                    _safetyState.value = SafetyState.EMERGENCY_LEAK
                }
                delay(700)
            }
            delay(1200)

            // Step 3: Emergency Alert & Loud Siren
            _investorDemoStep.value = 3
            _investorDemoNarration.value = "Phase 3: Emergency Alert — 85dB localized buzzer activates, smartphone app launches urgent alert overlay."
            _isEmergencyAlarmActive.value = true
            postNotification("🚨 CRITICAL GAS LEAK (92%)", "Immediate hazard in Kitchen. Siren sounding!", AlertSeverity.CRITICAL)
            delay(3500)

            // Step 4: Automatic Solenoid Valve Shutdown
            _investorDemoStep.value = 4
            _investorDemoNarration.value = "Phase 4: Automatic Valve Shutoff — Zero human delay. Solenoid snaps shut in under 1 second."
            _safetyState.value = SafetyState.SHUTTING_OFF
            _valveState.value = ValveState.CLOSING
            delay(1500)
            _valveState.value = ValveState.CLOSED
            postNotification("🔒 Solenoid Valve Closed", "Gas supply severed automatically.", AlertSeverity.INFO)
            delay(3000)

            // Step 5: Family & Cloud Dispatch
            _investorDemoStep.value = 5
            _investorDemoNarration.value = "Phase 5: Emergency Broadcast — Encrypted SMS, WhatsApp alerts & GPS data dispatched to family and neighbors."
            notifyAllContacts("LeakLock Alert: Gas leak detected at home. Supply automatically shut off.")
            postNotification("👨‍👩‍👧‍👦 Family Alert Dispatched", "Emergency contacts notified via SMS & WhatsApp.", AlertSeverity.INFO)
            delay(3500)

            // Step 6: Safety Restored & Dissipation
            _investorDemoStep.value = 6
            _investorDemoNarration.value = "Phase 6: Hazard Neutralized — Gas supply cut, air clearing. Safety restored to green status."
            val dissipation = listOf(72f, 50f, 32f, 18f)
            for (d in dissipation) {
                _gasConcentration.value = d
                delay(600)
            }
            _safetyState.value = SafetyState.RESTORED
            _isEmergencyAlarmActive.value = false
            logAlertEvent("Full Safety Demo Completed", "Auto-shutoff and family broadcast verified.", AlertSeverity.INFO, 18)
            delay(4000)

            _safetyState.value = SafetyState.SAFE
            _isInvestorDemo.value = false
        }
    }

    fun stopInvestorDemo() {
        investorDemoJob?.cancel()
        _isInvestorDemo.value = false
        _isEmergencyAlarmActive.value = false
        _safetyState.value = SafetyState.SAFE
        _gasConcentration.value = 18f
    }

    fun resetToSafe() {
        simulationJob?.cancel()
        _isSimulatingLeak.value = false
        _isEmergencyAlarmActive.value = false
        _safetyState.value = SafetyState.SAFE
        _gasConcentration.value = 18f
        _valveState.value = ValveState.OPEN
        postNotification("Safety Restored", "Gas concentration cleared. Alarm acknowledged.", AlertSeverity.INFO)
    }

    fun toggleValve() {
        viewModelScope.launch {
            if (_valveState.value == ValveState.OPEN) {
                _valveState.value = ValveState.CLOSING
                postNotification("Solenoid Valve", "Closing gas supply...", AlertSeverity.WARNING)
                delay(1200)
                _valveState.value = ValveState.CLOSED
                postNotification("Solenoid Valve", "Gas valve is now CLOSED.", AlertSeverity.INFO)
            } else {
                _valveState.value = ValveState.CLOSING
                postNotification("Solenoid Valve", "Re-opening gas supply...", AlertSeverity.INFO)
                delay(1200)
                _valveState.value = ValveState.OPEN
                postNotification("Solenoid Valve", "Gas valve is now OPEN.", AlertSeverity.INFO)
            }
        }
    }

    fun acknowledgeEmergency() {
        _isEmergencyAlarmActive.value = false
        _safetyState.value = SafetyState.SAFE
        _gasConcentration.value = 18f
        postNotification("Alarm Acknowledged", "User confirmed safety on-site.", AlertSeverity.INFO)
    }

    // Devices Actions

    fun renameDevice(deviceId: String, newName: String) {
        _devices.update { list ->
            list.map { if (it.id == deviceId) it.copy(name = newName) else it }
        }
        postNotification("Device Updated", "Device renamed to '$newName'.", AlertSeverity.INFO)
    }

    fun runDeviceDiagnostics(deviceId: String) {
        viewModelScope.launch {
            postNotification("Diagnostics Started", "Testing sensor calibration & RF signal...", AlertSeverity.INFO)
            delay(1800)
            _devices.update { list ->
                list.map {
                    if (it.id == deviceId) it.copy(
                        batteryLevel = 94,
                        signalStrength = "Strong (-39 dBm)",
                        lastSyncTime = "Just now"
                    ) else it
                }
            }
            postNotification("Diagnostics Complete", "All 12 hardware checks passed! 100% healthy.", AlertSeverity.INFO)
        }
    }

    fun updateDeviceFirmware(deviceId: String) {
        viewModelScope.launch {
            postNotification("Firmware Update", "Downloading OTA update package...", AlertSeverity.INFO)
            delay(2000)
            _devices.update { list ->
                list.map {
                    if (it.id == deviceId) it.copy(
                        firmwareVersion = "v2.5.0 (Latest)",
                        lastSyncTime = "Just now"
                    ) else it
                }
            }
            postNotification("Firmware Updated", "Device successfully updated to v2.5.0!", AlertSeverity.INFO)
        }
    }

    fun restartDevice(deviceId: String) {
        viewModelScope.launch {
            _devices.update { list ->
                list.map { if (it.id == deviceId) it.copy(isOnline = false) else it }
            }
            postNotification("Device Rebooting", "Sending soft-reset command...", AlertSeverity.WARNING)
            delay(2200)
            _devices.update { list ->
                list.map { if (it.id == deviceId) it.copy(isOnline = true, lastSyncTime = "Just now") else it }
            }
            postNotification("Device Online", "Reboot complete. Sensor re-calibrated.", AlertSeverity.INFO)
        }
    }

    // Contact Management

    fun addContact(name: String, relationship: String, phone: String, email: String) {
        val newC = EmergencyContact(
            id = UUID.randomUUID().toString(),
            name = name,
            relationship = relationship,
            phone = phone,
            email = email,
            deliveryStatus = "Verified Active"
        )
        _contacts.update { it + newC }
        postNotification("Contact Added", "$name added to emergency broadcast list.", AlertSeverity.INFO)
    }

    fun removeContact(contactId: String) {
        _contacts.update { list -> list.filterNot { it.id == contactId } }
        postNotification("Contact Removed", "Contact removed from alert list.", AlertSeverity.INFO)
    }

    fun editContact(contact: EmergencyContact) {
        _contacts.update { list -> list.map { if (it.id == contact.id) contact else it } }
        postNotification("Contact Saved", "Updated info for ${contact.name}.", AlertSeverity.INFO)
    }

    fun sendSingleContactAlert(contactId: String, method: String) {
        viewModelScope.launch {
            val contact = _contacts.value.find { it.id == contactId } ?: return@launch
            postNotification("Emergency $method", "Dispatching alert to ${contact.name} ($method)...", AlertSeverity.WARNING)
            delay(1000)
            _contacts.update { list ->
                list.map {
                    if (it.id == contactId) it.copy(
                        isNotified = true,
                        deliveryStatus = "Delivered via $method (0.3s)"
                    ) else it
                }
            }
            postNotification("Alert Sent", "${contact.name} received emergency $method broadcast.", AlertSeverity.INFO)
        }
    }

    private fun notifyAllContacts(message: String) {
        _contacts.update { list ->
            list.map {
                it.copy(
                    isNotified = true,
                    deliveryStatus = "Delivered (0.4s)"
                )
            }
        }
    }

    // Reminders

    fun addReminder(title: String, desc: String, category: ReminderCategory, recurrence: String, dueDate: String) {
        val rem = MaintenanceTask(
            id = UUID.randomUUID().toString(),
            title = title,
            description = desc,
            category = category,
            dueDate = dueDate,
            recurrence = recurrence,
            isCompleted = false
        )
        _reminders.update { listOf(rem) + it }
        postNotification("Reminder Scheduled", "'$title' added to maintenance list.", AlertSeverity.INFO)
    }

    fun toggleReminder(id: String) {
        _reminders.update { list ->
            list.map { if (it.id == id) it.copy(isCompleted = !it.isCompleted) else it }
        }
    }

    fun deleteReminder(id: String) {
        _reminders.update { list -> list.filterNot { it.id == id } }
    }

    // Notifications & History

    fun postNotification(title: String, message: String, severity: AlertSeverity) {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val notif = InAppNotification(
            id = UUID.randomUUID().toString(),
            title = title,
            message = message,
            type = severity,
            timestamp = sdf.format(Date())
        )
        _notifications.update { listOf(notif) + it.take(20) }
        _activeBannerNotification.value = notif
        viewModelScope.launch {
            delay(4000)
            if (_activeBannerNotification.value?.id == notif.id) {
                _activeBannerNotification.value = null
            }
        }
    }

    fun dismissBanner() {
        _activeBannerNotification.value = null
    }

    private fun logAlertEvent(title: String, desc: String, severity: AlertSeverity, gas: Int) {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val evt = AlertEvent(
            id = UUID.randomUUID().toString(),
            timestamp = sdf.format(Date()),
            title = title,
            description = desc,
            severity = severity,
            gasLevel = gas,
            location = "Kitchen Main Counter",
            valveAction = "Auto Solenoid Triggered",
            resolved = true
        )
        _history.update { listOf(evt) + it }
    }

    // Settings & Profile

    fun toggleDarkMode() {
        _isDarkMode.update { !it }
    }

    fun updateUserProfile(profile: UserProfile) {
        _userProfile.value = profile
        _isDarkMode.value = profile.isDarkMode
        postNotification("Settings Saved", "Profile & safety preferences updated.", AlertSeverity.INFO)
    }

    fun login(emailOrPhone: String) {
        _isLoggedIn.value = true
        _userProfile.update { it.copy(email = if (emailOrPhone.contains("@")) emailOrPhone else it.email) }
        postNotification("Welcome Back", "Signed in as ${_userProfile.value.fullName}.", AlertSeverity.INFO)
    }

    fun signup(name: String, phone: String, email: String, address: String) {
        _userProfile.value = UserProfile(
            fullName = name,
            phone = phone,
            email = email,
            address = address
        )
        _isLoggedIn.value = true
        postNotification("Account Created", "Welcome to LeakLock, $name!", AlertSeverity.INFO)
    }

    fun logout() {
        _isLoggedIn.value = false
    }
}
