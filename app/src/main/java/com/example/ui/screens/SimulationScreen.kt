package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.SafetyState
import com.example.model.ValveState
import com.example.ui.components.GasMeterGauge
import com.example.ui.components.PipelineGraphic
import com.example.ui.theme.*

@Composable
fun SimulationScreen(
    safetyState: SafetyState,
    gasConcentration: Float,
    valveState: ValveState,
    isSimulatingLeak: Boolean,
    isInvestorDemo: Boolean,
    onSimulateLeak: () -> Unit,
    onRunInvestorDemo: () -> Unit,
    onResetToSafe: () -> Unit,
    onTestValve: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "HeartbeatAnim")
    val heartbeatScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "HeartbeatScale"
    )

    val isDanger = safetyState == SafetyState.EMERGENCY_LEAK || safetyState == SafetyState.SHUTTING_OFF
    val isWarning = safetyState == SafetyState.WARNING

    val statusColor by animateColorAsState(
        targetValue = when {
            isDanger -> SafetyRed
            isWarning -> WarningOrange
            else -> SuccessGreen
        },
        label = "SimColor"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "SIMULATION LAB",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = TextSecondaryDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Real-time emergency IoT algorithms",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = statusColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.3f))
            ) {
                Text(
                    text = safetyState.label.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Smart Kitchen Hero Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("simulation_hero_card"),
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
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.smart_kitchen),
                        contentDescription = "Smart Kitchen Graphic",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, DarkBackground.copy(alpha = 0.85f))
                                )
                            )
                    )

                    // Floating Sensor Heartbeat Badge
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSurface.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .scale(heartbeatScale)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isDanger) "EMERGENCY LEAK TRIGGERED" else if (isWarning) "HIGH GAS DETECTED" else "KITCHEN SENSOR ACTIVE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp,
                                color = statusColor
                            )
                        }
                    }
                }

                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = if (isDanger) "Hazard in progress! Auto solenoid valve has isolated the gas supply." else "Kitchen operating normally. Gas concentration stable at 15–20%.",
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = TextSecondaryDark
                    )
                }
            }
        }

        // Live Simulation Gauge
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
                Text(
                    text = "GAS CONCENTRATION TELEMETRY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = TextSecondaryDark
                )

                Spacer(modifier = Modifier.height(10.dp))

                GasMeterGauge(
                    gasPercentage = gasConcentration,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Step Pill Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StepChip(label = "20% Safe", isActive = gasConcentration in 0f..35f, color = SuccessGreenLight, modifier = Modifier.weight(1f))
                    StepChip(label = "55% Med", isActive = gasConcentration in 36f..69f, color = TrustBlueLight, modifier = Modifier.weight(1f))
                    StepChip(label = "75% Warn", isActive = gasConcentration in 70f..84f, color = WarningOrange, modifier = Modifier.weight(1f))
                    StepChip(label = "90% Leak", isActive = gasConcentration >= 85f, color = SafetyRedLight, modifier = Modifier.weight(1f))
                }
            }
        }

        // Pipeline Cutoff Visualizer
        PipelineGraphic(
            valveState = valveState,
            onTestValveClick = onTestValve
        )

        // Demo Actions Section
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
                Text(
                    text = "SIMULATION CONTROLS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = TextSecondaryDark
                )

                // Simulate Gas Leak Button
                Button(
                    onClick = onSimulateLeak,
                    enabled = !isSimulatingLeak && !isInvestorDemo,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SafetyRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("start_leak_simulation_btn")
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSimulatingLeak) "Simulating Gas Leak..." else "Simulate Gas Leak (0% → 90%)",
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        fontSize = 13.sp
                    )
                }

                // Investor Demo Mode Button
                Button(
                    onClick = onRunInvestorDemo,
                    enabled = !isInvestorDemo,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkSurfaceElevated,
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("start_investor_demo_btn")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = TrustBlueLight, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isInvestorDemo) "Investor Demo Running..." else "Run Full Investor Pitch Demo",
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        fontSize = 13.sp
                    )
                }

                // Reset to Safe Button
                Button(
                    onClick = onResetToSafe,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkBackground,
                        contentColor = TextSecondaryDark
                    ),
                    border = BorderStroke(1.dp, DarkBorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reset_simulation_safe_btn")
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, tint = TextSecondaryDark, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Reset System to Normal (18% Safe)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun StepChip(
    label: String,
    isActive: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isActive) color.copy(alpha = 0.15f) else DarkBackground.copy(alpha = 0.6f),
        border = BorderStroke(
            1.dp,
            if (isActive) color.copy(alpha = 0.4f) else DarkBorderSubtle
        ),
        modifier = modifier
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = if (isActive) color else TextMutedDark,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
        )
    }
}

