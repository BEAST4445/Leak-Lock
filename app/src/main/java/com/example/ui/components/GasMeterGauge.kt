package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GasMeterGauge(
    gasPercentage: Float,
    modifier: Modifier = Modifier
) {
    val animatedGas by animateFloatAsState(
        targetValue = gasPercentage.coerceIn(0f, 100f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "GasLevelAnim"
    )

    val gaugeColor by animateColorAsState(
        targetValue = when {
            animatedGas >= 85f -> SafetyRed
            animatedGas >= 70f -> WarningOrange
            else -> TrustBlueLight
        },
        label = "GaugeColorAnim"
    )

    val statusText = when {
        animatedGas >= 85f -> "CRITICAL LEAK"
        animatedGas >= 70f -> "WARNING - HIGH"
        animatedGas >= 40f -> "ELEVATED"
        else -> "NORMAL"
    }

    val isDanger = animatedGas >= 85f

    Box(
        modifier = modifier
            .size(240.dp)
            .testTag("gas_meter_gauge"),
        contentAlignment = Alignment.Center
    ) {
        // Outer glowing ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 16.dp.toPx()
            val diameter = size.minDimension - strokeWidth - 12.dp.toPx()
            val arcSize = Size(diameter, diameter)
            val topLeft = Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f
            )

            // Background Track Arc (240 degrees, from 150 deg to 390 deg)
            drawArc(
                color = Color(0xFF222830).copy(alpha = 0.8f),
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Dynamic Active Arc
            val sweep = (animatedGas / 100f) * 240f
            if (sweep > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to TrustBlueLight,
                        0.4f to SuccessGreen,
                        0.75f to WarningOrange,
                        1.0f to SafetyRed
                    ),
                    startAngle = 150f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            // Ticks along the gauge
            val totalTicks = 11
            val radius = diameter / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            for (i in 0 until totalTicks) {
                val tickAngle = 150f + (i * (240f / (totalTicks - 1)))
                val rad = Math.toRadians(tickAngle.toDouble())
                val innerR = radius - strokeWidth / 2 - 8.dp.toPx()
                val outerR = radius - strokeWidth / 2 - 2.dp.toPx()

                val start = Offset(
                    (center.x + innerR * cos(rad)).toFloat(),
                    (center.y + innerR * sin(rad)).toFloat()
                )
                val end = Offset(
                    (center.x + outerR * cos(rad)).toFloat(),
                    (center.y + outerR * sin(rad)).toFloat()
                )

                val tickColor = if (i <= (animatedGas / 10f)) gaugeColor.copy(alpha = 0.9f) else Color.Gray.copy(alpha = 0.25f)
                drawLine(
                    color = tickColor,
                    start = start,
                    end = end,
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Inner Content Box
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(28.dp)
                .clip(CircleShape)
                .background(
                    if (isDanger) SafetyRed.copy(alpha = 0.15f) else DarkBackground.copy(alpha = 0.85f)
                )
                .border(
                    1.dp,
                    if (isDanger) SafetyRed.copy(alpha = 0.4f) else DarkBorderSubtle,
                    CircleShape
                )
                .padding(18.dp)
        ) {
            Icon(
                imageVector = if (isDanger) Icons.Default.Warning else Icons.Default.LocalGasStation,
                contentDescription = "Gas Meter Icon",
                tint = gaugeColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${animatedGas.toInt()}%",
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier.testTag("gas_percentage_text")
            )
            Text(
                text = statusText,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
                color = gaugeColor
            )
            Text(
                text = "${(animatedGas * 24).toInt()} PPM",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondaryDark
            )
        }
    }
}

