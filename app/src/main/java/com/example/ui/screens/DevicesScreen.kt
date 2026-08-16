package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DeviceItem
import com.example.model.DeviceType
import com.example.ui.theme.*

@Composable
fun DevicesScreen(
    devices: List<DeviceItem>,
    onRenameDevice: (String, String) -> Unit,
    onRunDiagnostics: (String) -> Unit,
    onUpdateFirmware: (String) -> Unit,
    onRestartDevice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var deviceToRename by remember { mutableStateOf<DeviceItem?>(null) }
    var renameInput by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize().testTag("devices_screen")) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text(
                        text = "CONNECTED HARDWARE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        color = TextSecondaryDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Real-time telemetry and wireless IoT mesh status",
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }
            }

            items(devices, key = { it.id }) { device ->
                DeviceCardItem(
                    device = device,
                    onRename = {
                        deviceToRename = device
                        renameInput = device.name
                    },
                    onDiagnostics = { onRunDiagnostics(device.id) },
                    onFirmware = { onUpdateFirmware(device.id) },
                    onRestart = { onRestartDevice(device.id) }
                )
            }

            item {
                // Add New Device Prompt
                Button(
                    onClick = { /* Device pairing trigger */ },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkSurfaceElevated,
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("pair_new_device_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = TrustBlueLight)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pair New LeakLock Node (BLE / Zigbee)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Rename Dialog
        if (deviceToRename != null) {
            AlertDialog(
                onDismissRequest = { deviceToRename = null },
                containerColor = DarkSurface,
                titleContentColor = Color.White,
                textContentColor = TextSecondaryDark,
                title = { Text("Rename Device", fontWeight = FontWeight.Bold) },
                text = {
                    OutlinedTextField(
                        value = renameInput,
                        onValueChange = { renameInput = it },
                        label = { Text("Device Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            deviceToRename?.let { onRenameDevice(it.id, renameInput) }
                            deviceToRename = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SafetyRed)
                    ) {
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { deviceToRename = null }) {
                        Text("Cancel", color = TextSecondaryDark)
                    }
                }
            )
        }
    }
}

@Composable
fun DeviceCardItem(
    device: DeviceItem,
    onRename: () -> Unit,
    onDiagnostics: () -> Unit,
    onFirmware: () -> Unit,
    onRestart: () -> Unit
) {
    val typeIcon = when (device.type) {
        DeviceType.DETECTOR -> Icons.Default.Sensors
        DeviceType.VALVE -> Icons.Default.Lock
        DeviceType.GATEWAY_HUB -> Icons.Default.Hub
    }

    val typeColor = when (device.type) {
        DeviceType.DETECTOR -> SafetyRedLight
        DeviceType.VALVE -> SuccessGreenLight
        DeviceType.GATEWAY_HUB -> TrustBlueLight
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("device_card_${device.id}"),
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
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(typeColor.copy(alpha = 0.12f))
                            .border(1.dp, typeColor.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = typeIcon,
                            contentDescription = null,
                            tint = typeColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = device.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = device.location,
                            fontSize = 12.sp,
                            color = TextSecondaryDark
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = (if (device.isOnline) SuccessGreen else SafetyRed).copy(alpha = 0.12f),
                    border = BorderStroke(
                        1.dp,
                        (if (device.isOnline) SuccessGreen else SafetyRed).copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (device.isOnline) SuccessGreen else SafetyRed)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (device.isOnline) "ONLINE" else "OFFLINE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                            color = if (device.isOnline) SuccessGreenLight else SafetyRedLight
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Details Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkBackground.copy(alpha = 0.6f))
                    .border(1.dp, DarkBorderSubtle, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("BATTERY", fontSize = 10.sp, color = TextMutedDark, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
                    Text("${device.batteryLevel}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("SIGNAL", fontSize = 10.sp, color = TextMutedDark, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
                    Text(device.signalStrength, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TEMP", fontSize = 10.sp, color = TextMutedDark, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
                    Text(device.temperature, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Firmware: ${device.firmwareVersion}",
                    fontSize = 11.sp,
                    color = TextSecondaryDark
                )
                Text(
                    text = "Synced: ${device.lastSyncTime}",
                    fontSize = 11.sp,
                    color = TextSecondaryDark
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onDiagnostics,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkSurfaceElevated,
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.dp, DarkBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(14.dp), tint = TrustBlueLight)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Diagnostics", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onFirmware,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkSurfaceElevated,
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.dp, DarkBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(14.dp), tint = SuccessGreenLight)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Firmware", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                IconButton(
                    onClick = onRename,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurfaceElevated)
                        .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Rename", tint = TextSecondaryDark, modifier = Modifier.size(16.dp))
                }

                IconButton(
                    onClick = onRestart,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurfaceElevated)
                        .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = "Restart", tint = WarningOrange, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

