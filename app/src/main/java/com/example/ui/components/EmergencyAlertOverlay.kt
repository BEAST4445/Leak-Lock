package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ValveState
import com.example.ui.theme.*

@Composable
fun EmergencyAlertOverlay(
    isVisible: Boolean,
    gasConcentration: Float,
    valveState: ValveState,
    onAcknowledgeSafe: () -> Unit,
    onCallEmergencyServices: () -> Unit,
    onNotifyFamily: () -> Unit,
    onShareLocation: () -> Unit
) {
    if (!isVisible) return

    val infiniteTransition = rememberInfiniteTransition(label = "EmergencyStrobe")
    val strobeAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "StrobeAlpha"
    )

    val sirenScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(350, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SirenScale"
    )

    Dialog(
        onDismissRequest = { /* Require deliberate acknowledgment */ },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f))
                .testTag("emergency_alert_overlay"),
            contentAlignment = Alignment.Center
        ) {
            // Ambient Red Warning Glow
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                SafetyRed.copy(alpha = strobeAlpha * 0.45f),
                                Color.Transparent,
                                SafetyRedDark.copy(alpha = strobeAlpha * 0.35f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Emergency Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SafetyRed,
                    shadowElevation = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Warning",
                            tint = Color.White,
                            modifier = Modifier
                                .size(28.dp)
                                .scale(sirenScale)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "🚨 GAS LEAK DETECTED",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                    }
                }

                // Central Warning Beacon & Details
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 16.dp)
                ) {
                    // Pulsing Siren Ring
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .clip(CircleShape)
                            .background(SafetyRed.copy(alpha = strobeAlpha * 0.3f))
                            .border(3.dp, SafetyRed, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(SafetyRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = "Alarm Siren",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(54.dp)
                                    .scale(sirenScale)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "CRITICAL HAZARD IN PROGRESS",
                        color = SafetyRedLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Abnormal LPG/CNG concentration detected in the Kitchen.",
                        color = Color.White,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Live Metrics Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSurfaceVariant,
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.horizontalGradient(listOf(SafetyRed, SafetyRedDark))
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("LOCATION", fontSize = 11.sp, color = TextMutedDark, fontWeight = FontWeight.Bold)
                                Text("Kitchen Stove", fontSize = 15.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Divider(
                                modifier = Modifier
                                    .height(36.dp)
                                    .width(1.dp),
                                color = DarkBorder
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("CONCENTRATION", fontSize = 11.sp, color = TextMutedDark, fontWeight = FontWeight.Bold)
                                Text("${gasConcentration.toInt()}% Vol", fontSize = 15.sp, color = SafetyRedLight, fontWeight = FontWeight.Bold)
                            }
                            Divider(
                                modifier = Modifier
                                    .height(36.dp)
                                    .width(1.dp),
                                color = DarkBorder
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("AUTO VALVE", fontSize = 11.sp, color = TextMutedDark, fontWeight = FontWeight.Bold)
                                Text(valveState.label, fontSize = 14.sp, color = if (valveState == ValveState.CLOSED) SuccessGreenLight else WarningOrange, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Emergency Action Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Call Emergency 911 / Gas Utility
                    Button(
                        onClick = onCallEmergencyServices,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SafetyRed,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("call_emergency_button")
                    ) {
                        Icon(Icons.Default.PhoneInTalk, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Call Emergency Services (911)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    // Share Location & Notify Family in one row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onNotifyFamily,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = TrustBlueLight
                            ),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = Brush.linearGradient(listOf(TrustBlue, TrustBlueDark))
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("notify_family_button")
                        ) {
                            Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Notify Family", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = onShareLocation,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = WarningAmber
                            ),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = Brush.linearGradient(listOf(WarningOrange, WarningAmber))
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_location_button")
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share GPS", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // I'm Safe Now Acknowledge
                    FilledTonalButton(
                        onClick = onAcknowledgeSafe,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = DarkSurfaceElevated,
                            contentColor = SuccessGreenLight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("im_safe_now_button")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("I'm Safe Now (Acknowledge & Reset)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
