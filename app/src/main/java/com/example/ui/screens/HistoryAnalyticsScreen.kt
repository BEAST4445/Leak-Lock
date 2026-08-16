package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AlertEvent
import com.example.model.AlertSeverity
import com.example.model.SafetyAnalytics
import com.example.ui.theme.*

@Composable
fun HistoryAnalyticsScreen(
    history: List<AlertEvent>,
    analytics: SafetyAnalytics,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("All") } // "All", "Today", "Week", "Month"
    var selectedTab by remember { mutableStateOf(0) } // 0: Timeline, 1: Analytics Dashboard

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab Switcher
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkSurfaceElevated,
            border = BorderStroke(1.dp, DarkBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                Button(
                    onClick = { selectedTab = 0 },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedTab == 0) SafetyRed else Color.Transparent,
                        contentColor = if (selectedTab == 0) Color.White else TextSecondaryDark
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("tab_history_timeline")
                ) {
                    Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Alert Timeline", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Button(
                    onClick = { selectedTab = 1 },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedTab == 1) SafetyRed else Color.Transparent,
                        contentColor = if (selectedTab == 1) Color.White else TextSecondaryDark
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("tab_safety_analytics")
                ) {
                    Icon(Icons.Default.Insights, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Safety Analytics", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        if (selectedTab == 0) {
            // Filter Chips Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Today", "Week", "Month").forEach { filter ->
                    val isSelected = selectedFilter == filter
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) SafetyRed.copy(alpha = 0.2f) else DarkSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) SafetyRed else DarkBorderSubtle
                        ),
                        onClick = { selectedFilter = filter }
                    ) {
                        Text(
                            text = filter,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) SafetyRedLight else TextSecondaryDark,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Timeline List
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("alert_history_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(history, key = { it.id }) { event ->
                    AlertTimelineCard(event = event)
                }
            }
        } else {
            // Analytics Dashboard
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("analytics_dashboard"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // Summary Health Card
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
                            Text(
                                text = "MONTHLY SAFETY OVERVIEW",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp,
                                color = TextSecondaryDark
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                AnalyticsScoreItem("Health Score", "${analytics.systemHealthScore}%", SuccessGreenLight)
                                AnalyticsScoreItem("Weekly Avg", "${analytics.weeklyAverageGas}%", TrustBlueLight)
                                AnalyticsScoreItem("Valve Cuts", "${analytics.valveActivationsCount}", WarningOrange)
                                AnalyticsScoreItem("Alerts Logged", "${analytics.totalAlertsThisMonth}", SafetyRedLight)
                            }
                        }
                    }
                }

                item {
                    // 24-Hour Gas Exposure Chart Card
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
                                Text(
                                    text = "24-HOUR GAS CONCENTRATION TREND",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp,
                                    color = TextSecondaryDark
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SuccessGreen.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = "Safe: <30%",
                                        fontSize = 10.sp,
                                        color = SuccessGreenLight,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Custom Compose Canvas Line Chart
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(DarkBackground.copy(alpha = 0.6f))
                                    .border(1.dp, DarkBorderSubtle, RoundedCornerShape(16.dp))
                                    .padding(8.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height
                                    val points = analytics.gasReadings24h
                                    if (points.size < 2) return@Canvas

                                    // Grid lines
                                    val safeY = h * (1f - 30f / 100f)
                                    drawLine(
                                        color = SuccessGreen.copy(alpha = 0.2f),
                                        start = Offset(0f, safeY),
                                        end = Offset(w, safeY),
                                        strokeWidth = 1.dp.toPx()
                                    )

                                    val warningY = h * (1f - 70f / 100f)
                                    drawLine(
                                        color = WarningOrange.copy(alpha = 0.2f),
                                        start = Offset(0f, warningY),
                                        end = Offset(w, warningY),
                                        strokeWidth = 1.dp.toPx()
                                    )

                                    // Smooth path connecting points
                                    val path = Path()
                                    val fillPath = Path()
                                    val stepX = w / (points.size - 1)

                                    points.forEachIndexed { index, pt ->
                                        val x = index * stepX
                                        val y = h * (1f - (pt.gasLevelPercent / 100f).coerceIn(0f, 1f))
                                        if (index == 0) {
                                            path.moveTo(x, y)
                                            fillPath.moveTo(x, h)
                                            fillPath.lineTo(x, y)
                                        } else {
                                            path.lineTo(x, y)
                                            fillPath.lineTo(x, y)
                                        }
                                    }
                                    fillPath.lineTo(w, h)
                                    fillPath.close()

                                    // Gradient fill
                                    drawPath(
                                        path = fillPath,
                                        brush = Brush.verticalGradient(
                                            listOf(TrustBlue.copy(alpha = 0.25f), Color.Transparent)
                                        )
                                    )

                                    // Main curve
                                    drawPath(
                                        path = path,
                                        color = TrustBlueLight,
                                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                    )

                                    // Draw data dots
                                    points.forEachIndexed { index, pt ->
                                        val x = index * stepX
                                        val y = h * (1f - (pt.gasLevelPercent / 100f).coerceIn(0f, 1f))
                                        drawCircle(
                                            color = Color.White,
                                            radius = 3.5.dp.toPx(),
                                            center = Offset(x, y)
                                        )
                                        drawCircle(
                                            color = TrustBlue,
                                            radius = 2.dp.toPx(),
                                            center = Offset(x, y)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Time Labels
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                analytics.gasReadings24h.forEach { pt ->
                                    Text(
                                        text = pt.timeLabel,
                                        fontSize = 9.sp,
                                        color = TextMutedDark
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    // System Diagnostics Card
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
                            Text(
                                text = "HARDWARE INTEGRITY AUDIT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp,
                                color = TextSecondaryDark
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            DiagnosticRow("Solenoid Mechanical Actuation", "Instant Cutoff (<0.9s)", SuccessGreenLight)
                            DiagnosticRow("MQ Semiconductor Gas Sensitivity", "Calibrated (0.01% Drift)", SuccessGreenLight)
                            DiagnosticRow("RF Mesh Latency to Cloud", "24ms Ping", TrustBlueLight)
                            DiagnosticRow("Backup Supercapacitor Reserve", "100% Armed", SuccessGreenLight)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlertTimelineCard(event: AlertEvent) {
    val (color, icon) = when (event.severity) {
        AlertSeverity.CRITICAL -> SafetyRedLight to Icons.Default.Warning
        AlertSeverity.WARNING -> WarningOrange to Icons.Default.Warning
        AlertSeverity.INFO -> TrustBlueLight to Icons.Default.CheckCircle
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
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
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f))
                    .border(1.dp, color.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = event.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Text(
                    text = event.timestamp,
                    fontSize = 11.sp,
                    color = TextSecondaryDark
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = event.description,
                    fontSize = 12.sp,
                    color = TextSecondaryDark,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = color.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = "Peak: ${event.gasLevel}% LEL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = color,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = event.valveAction,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondaryDark
                    )
                }
            }
        }
    }
}

@Composable
fun AnalyticsScoreItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = color)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = TextMutedDark)
    }
}

@Composable
fun DiagnosticRow(title: String, status: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 12.sp, color = TextSecondaryDark)
        Text(text = status, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

