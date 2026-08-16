package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AlertSeverity
import com.example.model.SafetyState
import com.example.ui.components.EmergencyAlertOverlay
import com.example.ui.components.InAppNotificationBanner
import com.example.ui.components.InvestorDemoOverlay
import com.example.ui.theme.*
import com.example.viewmodel.LeakLockViewModel

enum class MainNavTab(val label: String, val icon: ImageVector) {
    DASHBOARD("Home", Icons.Default.Home),
    DEVICES("Devices", Icons.Default.Devices),
    SIMULATION("Sim Lab", Icons.Default.Science),
    ANALYTICS("Analytics", Icons.Default.Insights),
    GUIDE("Safety", Icons.Default.Shield),
    REMINDERS("Tasks", Icons.Default.FactCheck)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(
    viewModel: LeakLockViewModel,
    modifier: Modifier = Modifier
) {
    val safetyState by viewModel.safetyState.collectAsStateWithLifecycle()
    val gasConcentration by viewModel.gasConcentration.collectAsStateWithLifecycle()
    val valveState by viewModel.valveState.collectAsStateWithLifecycle()
    val isEmergencyAlarmActive by viewModel.isEmergencyAlarmActive.collectAsStateWithLifecycle()
    val isSimulatingLeak by viewModel.isSimulatingLeak.collectAsStateWithLifecycle()
    val isInvestorDemo by viewModel.isInvestorDemo.collectAsStateWithLifecycle()
    val investorDemoStep by viewModel.investorDemoStep.collectAsStateWithLifecycle()
    val investorDemoNarration by viewModel.investorDemoNarration.collectAsStateWithLifecycle()
    val activeBannerNotification by viewModel.activeBannerNotification.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val devices by viewModel.devices.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val analytics by viewModel.analytics.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()

    var showSplash by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf(MainNavTab.DASHBOARD) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    var isNotificationDrawerOpen by remember { mutableStateOf(false) }

    if (showSplash) {
        SplashScreen(
            onContinue = { showSplash = false }
        )
        return
    }

    if (!isLoggedIn) {
        AuthScreen(
            onLoginSuccess = { emailOrPhone ->
                viewModel.login(emailOrPhone)
            },
            onSignupSuccess = { name, phone, email, address ->
                viewModel.signup(name, phone, email, address)
            }
        )
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SafetyRed,
                            shadowElevation = 4.dp,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "LeakLock",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (safetyState == SafetyState.SAFE) "SYSTEM ACTIVE" else "EMERGENCY PROTOCOL",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                color = if (safetyState == SafetyState.SAFE) SuccessGreenLight else SafetyRedLight
                            )
                        }
                    }
                },
                actions = {
                    // Quick Status Indicator Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = (if (safetyState == SafetyState.SAFE) SuccessGreen else SafetyRed).copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            (if (safetyState == SafetyState.SAFE) SuccessGreen else SafetyRed).copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (safetyState == SafetyState.SAFE) SuccessGreen else SafetyRed)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = safetyState.label.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp,
                                color = if (safetyState == SafetyState.SAFE) SuccessGreenLight else SafetyRedLight
                            )
                        }
                    }

                    // Notification Bell
                    IconButton(
                        onClick = { isNotificationDrawerOpen = true },
                        modifier = Modifier.testTag("topbar_notifications_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                if (notifications.isNotEmpty()) {
                                    Badge(
                                        containerColor = SafetyRed,
                                        contentColor = Color.White
                                    ) {
                                        Text("${notifications.size}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Settings Button
                    IconButton(
                        onClick = { isSettingsOpen = !isSettingsOpen },
                        modifier = Modifier.testTag("topbar_settings_btn")
                    ) {
                        Icon(
                            imageVector = if (isSettingsOpen) Icons.Default.Close else Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground
                )
            )
        },
        bottomBar = {
            if (!isSettingsOpen) {
                Surface(
                    color = DarkNavBackground,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorderSubtle),
                    shadowElevation = 16.dp
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp,
                        windowInsets = NavigationBarDefaults.windowInsets
                    ) {
                        MainNavTab.values().forEach { tab ->
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 10.sp,
                                        fontWeight = if (currentTab == tab) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = Color.White,
                                    unselectedIconColor = TextSecondaryDark,
                                    unselectedTextColor = TextMutedDark,
                                    indicatorColor = SafetyRed
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Main Content Area
            if (isSettingsOpen) {
                SettingsScreen(
                    userProfile = userProfile,
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = { viewModel.toggleDarkMode() },
                    onUpdateProfile = { viewModel.updateUserProfile(it) },
                    onLogout = {
                        isSettingsOpen = false
                        viewModel.logout()
                    },
                    onNavigateToContacts = {
                        isSettingsOpen = false
                        currentTab = MainNavTab.GUIDE
                    },
                    onNavigateToDevices = {
                        isSettingsOpen = false
                        currentTab = MainNavTab.DEVICES
                    }
                )
            } else {
                when (currentTab) {
                    MainNavTab.DASHBOARD -> DashboardScreen(
                        safetyState = safetyState,
                        gasConcentration = gasConcentration,
                        valveState = valveState,
                        onTestValveClick = { viewModel.toggleValve() },
                        onSimulateLeakClick = { viewModel.triggerGasLeakSimulation() },
                        onRunInvestorDemoClick = { viewModel.runInvestorSafetyDemo() },
                        onNavigateToContacts = { currentTab = MainNavTab.GUIDE },
                        onNavigateToHistory = { currentTab = MainNavTab.ANALYTICS },
                        onNavigateToGuide = { currentTab = MainNavTab.GUIDE },
                        onNavigateToDevices = { currentTab = MainNavTab.DEVICES },
                        onNavigateToSettings = { isSettingsOpen = true }
                    )
                    MainNavTab.DEVICES -> DevicesScreen(
                        devices = devices,
                        onRenameDevice = { id, name -> viewModel.renameDevice(id, name) },
                        onRunDiagnostics = { id -> viewModel.runDeviceDiagnostics(id) },
                        onUpdateFirmware = { id -> viewModel.updateDeviceFirmware(id) },
                        onRestartDevice = { id -> viewModel.restartDevice(id) }
                    )
                    MainNavTab.SIMULATION -> SimulationScreen(
                        safetyState = safetyState,
                        gasConcentration = gasConcentration,
                        valveState = valveState,
                        isSimulatingLeak = isSimulatingLeak,
                        isInvestorDemo = isInvestorDemo,
                        onSimulateLeak = { viewModel.triggerGasLeakSimulation() },
                        onRunInvestorDemo = { viewModel.runInvestorSafetyDemo() },
                        onResetToSafe = { viewModel.resetToSafe() },
                        onTestValve = { viewModel.toggleValve() }
                    )
                    MainNavTab.ANALYTICS -> HistoryAnalyticsScreen(
                        history = history,
                        analytics = analytics
                    )
                    MainNavTab.GUIDE -> EmergencyGuideScreen(
                        contacts = contacts,
                        onAddContact = { name, rel, phone, email -> viewModel.addContact(name, rel, phone, email) },
                        onRemoveContact = { id -> viewModel.removeContact(id) },
                        onSendSingleContactAlert = { id, method -> viewModel.sendSingleContactAlert(id, method) }
                    )
                    MainNavTab.REMINDERS -> RemindersScreen(
                        reminders = reminders,
                        onToggleReminder = { id -> viewModel.toggleReminder(id) },
                        onDeleteReminder = { id -> viewModel.deleteReminder(id) },
                        onAddReminder = { title, desc, cat, rec, due -> viewModel.addReminder(title, desc, cat, rec, due) }
                    )
                }
            }

            // Top Floating Investor Demo HUD
            InvestorDemoOverlay(
                isActive = isInvestorDemo,
                currentStep = investorDemoStep,
                totalSteps = 6,
                narration = investorDemoNarration,
                onStopDemo = { viewModel.stopInvestorDemo() },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Top Floating In-App Push Notification Banner
            InAppNotificationBanner(
                notification = activeBannerNotification,
                onDismiss = { viewModel.dismissBanner() },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Fullscreen Emergency Alert Overlay (Siren, Flashing Red, 911 Call, Shutoff)
            EmergencyAlertOverlay(
                isVisible = isEmergencyAlarmActive,
                gasConcentration = gasConcentration,
                valveState = valveState,
                onAcknowledgeSafe = { viewModel.acknowledgeEmergency() },
                onCallEmergencyServices = {
                    viewModel.postNotification("Emergency 911 Triggered", "Dialing Gas Emergency Hotline (911)...", AlertSeverity.CRITICAL)
                },
                onNotifyFamily = {
                    viewModel.postNotification("Family Alert Dispatched", "Emergency SMS & WhatsApp broadcast sent.", AlertSeverity.INFO)
                },
                onShareLocation = {
                    viewModel.postNotification("GPS Shared", "Sent coordinates: 37.7749° N, 122.4194° W to responders.", AlertSeverity.INFO)
                }
            )

            // Notifications List Dialog / Sheet
            if (isNotificationDrawerOpen) {
                AlertDialog(
                    onDismissRequest = { isNotificationDrawerOpen = false },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = TrustBlueLight)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("System Notifications", fontWeight = FontWeight.Bold)
                        }
                    },
                    text = {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 350.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(notifications, key = { it.id }) { notif ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                            Text(notif.timestamp, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(notif.message, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { isNotificationDrawerOpen = false }) {
                            Text("Close")
                        }
                    }
                )
            }
        }
    }
}
