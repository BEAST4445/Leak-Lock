package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.model.MaintenanceTask
import com.example.model.ReminderCategory
import com.example.ui.theme.*

@Composable
fun RemindersScreen(
    reminders: List<MaintenanceTask>,
    onToggleReminder: (String) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onAddReminder: (String, String, ReminderCategory, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var titleInput by remember { mutableStateOf("") }
    var descInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ReminderCategory.PIPE_CHECK) }
    var recurrenceInput by remember { mutableStateOf("Every 30 Days") }
    var dueDateInput by remember { mutableStateOf("Due in 7 Days") }

    Box(modifier = modifier.fillMaxSize().testTag("reminders_screen")) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SAFETY MAINTENANCE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            color = TextSecondaryDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Preventative routines for leak-free operations.",
                            fontSize = 12.sp,
                            color = TextSecondaryDark
                        )
                    }

                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SafetyRed,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("add_reminder_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Task", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(reminders, key = { it.id }) { task ->
                ReminderCard(
                    task = task,
                    onToggle = { onToggleReminder(task.id) },
                    onDelete = { onDeleteReminder(task.id) }
                )
            }

            item {
                // Quick Test Routine Card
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = TrustBlueLight.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, TrustBlueLight.copy(alpha = 0.25f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.FactCheck, contentDescription = null, tint = TrustBlueLight, modifier = Modifier.size(22.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Automatic Self-Test Schedule", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Solenoid cutoff & buzzer run bi-weekly self-checks automatically at 2:00 AM.", fontSize = 11.sp, color = TextSecondaryDark, lineHeight = 16.sp)
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                containerColor = DarkSurface,
                titleContentColor = Color.White,
                textContentColor = TextSecondaryDark,
                title = { Text("Schedule Maintenance Task", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("Task Title (e.g. Inspect Gas Joint)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = descInput,
                            onValueChange = { descInput = it },
                            label = { Text("Description") },
                            singleLine = false,
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = recurrenceInput,
                            onValueChange = { recurrenceInput = it },
                            label = { Text("Recurrence (e.g. Monthly, Every 60 Days)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = dueDateInput,
                            onValueChange = { dueDateInput = it },
                            label = { Text("Due Date (e.g. Due in 10 Days)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (titleInput.isNotBlank()) {
                                onAddReminder(
                                    titleInput,
                                    if (descInput.isBlank()) "Routine inspection." else descInput,
                                    selectedCategory,
                                    recurrenceInput,
                                    dueDateInput
                                )
                                titleInput = ""
                                descInput = ""
                                showAddDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SafetyRed)
                    ) {
                        Text("Save Task", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel", color = TextSecondaryDark)
                    }
                }
            )
        }
    }
}

@Composable
fun ReminderCard(
    task: MaintenanceTask,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val (icon, color) = when (task.category) {
        ReminderCategory.PIPE_CHECK -> Icons.Default.Plumbing to TrustBlueLight
        ReminderCategory.TEST_VALVE -> Icons.Default.Lock to SuccessGreenLight
        ReminderCategory.CLEAN_DEVICE -> Icons.Default.CleaningServices to WarningOrange
        ReminderCategory.TEST_ALARM -> Icons.Default.VolumeUp to SafetyRedLight
        ReminderCategory.SENSOR_INSPECT -> Icons.Default.Sensors to TrustBlueLight
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .testTag("reminder_card_${task.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(
            1.dp,
            if (task.isCompleted) DarkBorderSubtle.copy(alpha = 0.5f) else DarkBorderSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = if (task.isCompleted) {
                            listOf(DarkSurface.copy(alpha = 0.5f), DarkSurface.copy(alpha = 0.3f))
                        } else {
                            listOf(DarkSurfaceGradientStart, DarkSurfaceGradientEnd)
                        }
                    )
                )
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = SafetyRed,
                    uncheckedColor = TextMutedDark,
                    checkmarkColor = Color.White
                ),
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = if (task.isCompleted) 0.08f else 0.15f))
                    .border(1.dp, color.copy(alpha = if (task.isCompleted) 0.15f else 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (task.isCompleted) color.copy(alpha = 0.5f) else color,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (task.isCompleted) TextMutedDark else Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = task.description,
                    fontSize = 12.sp,
                    color = if (task.isCompleted) TextMutedDark.copy(alpha = 0.7f) else TextSecondaryDark,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (task.isCompleted) SuccessGreen.copy(alpha = 0.1f) else WarningOrange.copy(alpha = 0.12f),
                        border = BorderStroke(
                            1.dp,
                            if (task.isCompleted) SuccessGreen.copy(alpha = 0.25f) else WarningOrange.copy(alpha = 0.25f)
                        )
                    ) {
                        Text(
                            text = task.dueDate,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (task.isCompleted) SuccessGreenLight else WarningOrange,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = task.recurrence,
                        fontSize = 11.sp,
                        color = TextSecondaryDark,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Delete", tint = TextMutedDark, modifier = Modifier.size(16.dp))
            }
        }
    }
}

