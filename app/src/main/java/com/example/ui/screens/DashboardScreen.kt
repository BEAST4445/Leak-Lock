package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SafetyState
import com.example.model.ValveState
import com.example.ui.components.GasMeterGauge
import com.example.ui.components.PipelineGraphic
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    safetyState: SafetyState,
    gasConcentration: Float,
    valveState: ValveState,
    onTestValveClick: () -> Unit,
    onSimulateLeakClick: () -> Unit,
    onRunInvestorDemoClick: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToGuide: () -> Unit,
    onNavigateToDevices: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSafe = safetyState == SafetyState.SAFE || safetyState == SafetyState.RESTORED
    val isWarning = safetyState == SafetyState.WARNING
    val isDanger = safetyState == SafetyState.EMERGENCY_LEAK || safetyState == SafetyState.SHUTTING_OFF

    val statusColor by animateColorAsState(
        targetValue = when {
            isDanger -> SafetyRed
            isWarning -> WarningOrange
            else -> SuccessGreen
        },
        label = "DashboardStatusColor"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "ShieldPulse")
    val shieldScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ShieldScale"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Status Card (Professional Polish styled)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("safety_status_card"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = BorderStroke(1.dp, DarkBorderSubtle)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(DarkSurfaceGradientStart, DarkSurfaceGradientEnd)
                        )
                    )
                    .padding(22.dp)
            ) {
                // Background shield watermark
                Icon(
                    imageVector = if (isSafe) Icons.Default.Shield else if (isWarning) Icons.Default.Warning else Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = statusColor.copy(alpha = 0.05f),
                    modifier = Modifier
                        .size(140.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 24.dp, y = (-12).dp)
                )

                Column {
                    // Status Badge Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = statusColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.3f)),
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "STATUS: ${safetyState.label.uppercase()}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                color = statusColor
                            )
                        }
                    }

                    // Main Status Title
                    Text(
                        text = if (isSafe) "SAFE" else if (isWarning) "WARNING" else "CRITICAL LEAK",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isSafe) "No harmful gas concentration detected in your home."
                        else if (isWarning) "Elevated concentration detected. Monitoring closely."
                        else "Dangerous gas leak detected! Solenoid valve shut gas flow.",
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = TextSecondaryDark
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Hardware Quick Summary inside Hero
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(DarkBackground.copy(alpha = 0.6f))
                            .border(1.dp, DarkBorderSubtle, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(SuccessGreen)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Kitchen Sensor Hub",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.BatteryChargingFull,
                                contentDescription = null,
                                tint = TrustBlueLight,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "92%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondaryDark
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "•  2m ago",
                                fontSize = 11.sp,
                                color = TextMutedDark
                            )
                        }
                    }
                }
            }
        }

        // Live Gas Concentration Gauge Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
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
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "LIVE GAS CONCENTRATION",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            color = TextSecondaryDark
                        )
                        Text(
                            text = "Continuous Optical NDIR & MQ Sensors",
                            fontSize = 10.sp,
                            color = TextMutedDark
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkSurfaceVariant,
                        border = BorderStroke(1.dp, DarkBorderSubtle)
                    ) {
                        Text(
                            text = "0% – 100% LEL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondaryDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                GasMeterGauge(
                    gasPercentage = gasConcentration,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }

        // Valve Status & Pipeline Graphic Card
        PipelineGraphic(
            valveState = valveState,
            onTestValveClick = onTestValveClick
        )

        // Device Status Hardware Overview Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToDevices() }
                .testTag("device_status_card"),
            shape = RoundedCornerShape(26.dp),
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
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HARDWARE HEALTH",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        color = TextSecondaryDark
                    )
                    Text(
                        text = "All Nodes Synced",
                        fontSize = 11.sp,
                        color = SuccessGreenLight,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HardwareMetricItem(
                        icon = Icons.Default.Sensors,
                        label = "Sensors",
                        value = "Online",
                        tint = SuccessGreen
                    )
                    HardwareMetricItem(
                        icon = Icons.Default.BatteryChargingFull,
                        label = "Battery",
                        value = "92%",
                        tint = TrustBlueLight
                    )
                    HardwareMetricItem(
                        icon = Icons.Default.Wifi,
                        label = "WiFi Mesh",
                        value = "-48 dBm",
                        tint = TrustBlueLight
                    )
                    HardwareMetricItem(
                        icon = Icons.Default.AccessTime,
                        label = "Sync",
                        value = "2m ago",
                        tint = TextSecondaryDark
                    )
                }
            }
        }

        // Quick Actions Section
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "QUICK ACTIONS",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
                color = TextSecondaryDark,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard(
                    icon = Icons.Default.ContactPhone,
                    title = "Emergency\nContacts",
                    color = TrustBlueLight,
                    onClick = onNavigateToContacts,
                    modifier = Modifier.weight(1f),
                    tag = "quick_contacts_btn"
                )
                QuickActionCard(
                    icon = Icons.Default.History,
                    title = "Alert\nHistory",
                    color = WarningOrange,
                    onClick = onNavigateToHistory,
                    modifier = Modifier.weight(1f),
                    tag = "quick_history_btn"
                )
                QuickActionCard(
                    icon = Icons.Default.MenuBook,
                    title = "Emergency\nGuide",
                    color = SuccessGreenLight,
                    onClick = onNavigateToGuide,
                    modifier = Modifier.weight(1f),
                    tag = "quick_guide_btn"
                )
                QuickActionCard(
                    icon = Icons.Default.Tune,
                    title = "Device\nSettings",
                    color = SafetyRedLight,
                    onClick = onNavigateToSettings,
                    modifier = Modifier.weight(1f),
                    tag = "quick_settings_btn"
                )
            }
        }

        // Interactive Simulation Lab & Investor Demo Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INTERACTIVE SIMULATION LAB",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        color = TextSecondaryDark
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = TrustBlue.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, TrustBlue.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "PROTOTYPE DEMO",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TrustBlueLight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onSimulateLeakClick,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SafetyRed,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("simulate_gas_leak_button")
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Simulate Leak",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Button(
                        onClick = onRunInvestorDemoClick,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DarkSurfaceElevated,
                            contentColor = Color.White
                        ),
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("run_investor_demo_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = TrustBlueLight, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Investor Demo",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun HardwareMetricItem(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(DarkBackground.copy(alpha = 0.7f))
                .border(1.dp, DarkBorderSubtle, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = TextSecondaryDark
        )
    }
}

@Composable
fun QuickActionCard(
    icon: ImageVector,
    title: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .testTag(tag),
        shape = RoundedCornerShape(20.dp),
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
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.12f))
                    .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 14.sp,
                color = Color.White
            )
        }
    }
}

