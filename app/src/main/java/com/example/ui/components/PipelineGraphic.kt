package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ValveState
import com.example.ui.theme.*

@Composable
fun PipelineGraphic(
    valveState: ValveState,
    onTestValveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOpen = valveState == ValveState.OPEN
    val isClosing = valveState == ValveState.CLOSING

    val statusColor by animateColorAsState(
        targetValue = when (valveState) {
            ValveState.OPEN -> SuccessGreen
            ValveState.CLOSING -> WarningOrange
            ValveState.CLOSED -> SafetyRed
        },
        label = "ValveColor"
    )

    // Animated gas flow particles when valve is open
    val infiniteTransition = rememberInfiniteTransition(label = "GasFlowAnim")
    val flowOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "FlowOffset"
    )

    val valveAngle by animateFloatAsState(
        targetValue = when (valveState) {
            ValveState.OPEN -> 0f
            ValveState.CLOSING -> 45f
            ValveState.CLOSED -> 90f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ValveAngle"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pipeline_card"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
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
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AUTOMATIC SHUTOFF VALVE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        color = TextSecondaryDark
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (valveState) {
                                ValveState.OPEN -> Icons.Default.LockOpen
                                ValveState.CLOSING -> Icons.Default.Sync
                                ValveState.CLOSED -> Icons.Default.Lock
                            },
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = valveState.label.uppercase(),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp,
                            color = statusColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pipeline schematic visualizer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DarkBackground.copy(alpha = 0.7f))
                    .border(1.dp, DarkBorderSubtle, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val centerY = h / 2f
                    val pipeHeight = 22.dp.toPx()

                    // Background main pipe
                    drawRoundRect(
                        color = Color(0xFF222830),
                        topLeft = Offset(16.dp.toPx(), centerY - pipeHeight / 2),
                        size = Size(w - 32.dp.toPx(), pipeHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )

                    // Pipe metallic highlights
                    drawLine(
                        color = Color(0xFF3B4450),
                        start = Offset(16.dp.toPx(), centerY - pipeHeight / 2 + 2.dp.toPx()),
                        end = Offset(w - 32.dp.toPx(), centerY - pipeHeight / 2 + 2.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )

                    // Gas Flow animation if OPEN
                    if (isOpen) {
                        val particleCount = 6
                        for (i in 0 until particleCount) {
                            val progress = (flowOffset + (i.toFloat() / particleCount)) % 1f
                            val x = 20.dp.toPx() + progress * (w - 40.dp.toPx())
                            drawCircle(
                                color = SuccessGreenLight.copy(alpha = 0.85f),
                                radius = 4.dp.toPx(),
                                center = Offset(x, centerY)
                            )
                        }
                    } else if (isClosing) {
                        val x = w / 2f
                        drawCircle(
                            color = WarningOrange.copy(alpha = 0.8f),
                            radius = 6.dp.toPx(),
                            center = Offset(x, centerY)
                        )
                    }
                }

                // Solenoid Valve Center Body
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkSurfaceElevated)
                        .border(2.dp, statusColor, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isOpen) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = "Valve state icon",
                        tint = statusColor,
                        modifier = Modifier
                            .size(26.dp)
                            .rotate(valveAngle)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Explanation & Test Valve Button Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isOpen) "Normal Gas Flow Active" else "Gas Supply Isolated",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = if (isOpen) "Solenoid armed for cutoff in <1 sec" else "Pipeline shut down safely",
                        fontSize = 11.sp,
                        color = TextSecondaryDark
                    )
                }

                Button(
                    onClick = onTestValveClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOpen) SafetyRed.copy(alpha = 0.15f) else SuccessGreen.copy(alpha = 0.15f),
                        contentColor = if (isOpen) SafetyRedLight else SuccessGreenLight
                    ),
                    border = BorderStroke(
                        1.dp,
                        (if (isOpen) SafetyRed else SuccessGreen).copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.testTag("test_valve_button")
                ) {
                    Text(
                        text = if (isOpen) "TEST VALVE" else "RE-OPEN VALVE",
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

