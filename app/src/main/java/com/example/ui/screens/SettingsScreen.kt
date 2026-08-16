package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.model.UserProfile
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    userProfile: UserProfile,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onUpdateProfile: (UserProfile) -> Unit,
    onLogout: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onNavigateToDevices: () -> Unit,
    modifier: Modifier = Modifier
) {
    var autoCutoffEnabled by remember { mutableStateOf(userProfile.autoShutoffEnabled) }
    var cutoffThreshold by remember { mutableStateOf(userProfile.autoShutoffThresholdPercent.toFloat()) }
    var pushNotificationsEnabled by remember { mutableStateOf(true) }
    var smsAlertsEnabled by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("settings_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "SETTINGS & PREFERENCES",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
                color = TextSecondaryDark
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Configure safety thresholds, notifications, and devices.",
                fontSize = 12.sp,
                color = TextSecondaryDark
            )
        }

        // Account Profile Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, DarkBorderSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(DarkSurfaceGradientStart, DarkSurfaceGradientEnd)
                            )
                        )
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(SafetyRed.copy(alpha = 0.15f))
                            .border(1.dp, SafetyRed.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userProfile.fullName.take(1),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = SafetyRedLight
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userProfile.fullName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = userProfile.email,
                            fontSize = 12.sp,
                            color = TextSecondaryDark
                        )
                        Text(
                            text = userProfile.address,
                            fontSize = 11.sp,
                            color = TextMutedDark,
                            maxLines = 1
                        )
                    }

                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Sign Out", tint = SafetyRedLight, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Safety Valve Trigger Threshold
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, DarkBorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(DarkSurfaceGradientStart, DarkSurfaceGradientEnd)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Automatic Solenoid Cutoff", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Auto-closes valve when gas crosses limit", fontSize = 11.sp, color = TextSecondaryDark)
                        }
                        Switch(
                            checked = autoCutoffEnabled,
                            onCheckedChange = {
                                autoCutoffEnabled = it
                                onUpdateProfile(userProfile.copy(autoShutoffEnabled = it))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SafetyRed,
                                uncheckedThumbColor = TextMutedDark,
                                uncheckedTrackColor = DarkSurfaceElevated
                            )
                        )
                    }

                    if (autoCutoffEnabled) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Cutoff Sensitivity Threshold:", fontSize = 12.sp, color = TextSecondaryDark)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SafetyRed.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, SafetyRed.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = "${cutoffThreshold.toInt()}% Gas Concentration",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SafetyRedLight,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Slider(
                            value = cutoffThreshold,
                            onValueChange = {
                                cutoffThreshold = it
                                onUpdateProfile(userProfile.copy(autoShutoffThresholdPercent = it.toInt()))
                            },
                            valueRange = 50f..95f,
                            steps = 9,
                            colors = SliderDefaults.colors(
                                thumbColor = SafetyRedLight,
                                activeTrackColor = SafetyRed,
                                inactiveTrackColor = DarkSurfaceElevated
                            )
                        )
                    }
                }
            }
        }

        // Appearance & Display
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, DarkBorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(DarkSurfaceGradientStart, DarkSurfaceGradientEnd)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Text("APPEARANCE", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp, color = TextSecondaryDark)
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = TrustBlueLight.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, TrustBlueLight.copy(alpha = 0.25f)),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.DarkMode, contentDescription = null, tint = TrustBlueLight, modifier = Modifier.size(18.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Dark Theme (Primary)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Optimized high-contrast night view", fontSize = 11.sp, color = TextSecondaryDark)
                            }
                        }
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { onToggleDarkMode() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SafetyRed,
                                uncheckedThumbColor = TextMutedDark,
                                uncheckedTrackColor = DarkSurfaceElevated
                            )
                        )
                    }
                }
            }
        }

        // Notifications & Alerts
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, DarkBorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(DarkSurfaceGradientStart, DarkSurfaceGradientEnd)
                            )
                        )
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("ALERT DISPATCH SETTINGS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp, color = TextSecondaryDark)

                    SettingToggleRow(
                        icon = Icons.Default.NotificationsActive,
                        title = "Push Notifications",
                        subtitle = "Instant alert popups on device lockscreen",
                        checked = pushNotificationsEnabled,
                        onCheckedChange = { pushNotificationsEnabled = it }
                    )

                    SettingToggleRow(
                        icon = Icons.Default.Sms,
                        title = "SMS Emergency Fallback",
                        subtitle = "Send text if WiFi is down during hazard",
                        checked = smsAlertsEnabled,
                        onCheckedChange = { smsAlertsEnabled = it }
                    )
                }
            }
        }

        // Hardware & Cloud Shortcuts
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, DarkBorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(DarkSurfaceGradientStart, DarkSurfaceGradientEnd)
                            )
                        )
                        .padding(8.dp)
                ) {
                    SettingNavRow(
                        icon = Icons.Default.ContactPhone,
                        title = "Manage Emergency Contacts",
                        subtitle = "4 family & neighbor contacts active",
                        onClick = onNavigateToContacts
                    )
                    Divider(modifier = Modifier.padding(horizontal = 12.dp), color = DarkBorderSubtle)
                    SettingNavRow(
                        icon = Icons.Default.Devices,
                        title = "Hardware & Device Pairing",
                        subtitle = "3 nodes connected via BLE/Zigbee",
                        onClick = onNavigateToDevices
                    )
                }
            }
        }

        // App Information
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("LeakLock Smart Protection v2.4.1", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondaryDark)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Patented Solenoid Auto-Cutoff • ISO 9001 Gas Safety Compliant", fontSize = 10.sp, color = TextMutedDark)
            }
        }
    }
}

@Composable
fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Surface(
                shape = CircleShape,
                color = TrustBlueLight.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, TrustBlueLight.copy(alpha = 0.25f)),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = TrustBlueLight, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(subtitle, fontSize = 11.sp, color = TextSecondaryDark)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SafetyRed,
                uncheckedThumbColor = TextMutedDark,
                uncheckedTrackColor = DarkSurfaceElevated
            )
        )
    }
}

@Composable
fun SettingNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = TrustBlueLight.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, TrustBlueLight.copy(alpha = 0.25f)),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = TrustBlueLight, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(subtitle, fontSize = 11.sp, color = TextSecondaryDark)
            }
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextMutedDark, modifier = Modifier.size(20.dp))
    }
}

