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
import com.example.model.EmergencyContact
import com.example.ui.theme.*

@Composable
fun EmergencyGuideScreen(
    contacts: List<EmergencyContact>,
    onAddContact: (String, String, String, String) -> Unit,
    onRemoveContact: (String) -> Unit,
    onSendSingleContactAlert: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Guide, 1: Contacts

    var showAddContactDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newRel by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab Selector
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
                    modifier = Modifier.weight(1f).testTag("guide_tab_steps")
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Emergency Steps", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Button(
                    onClick = { selectedTab = 1 },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedTab == 1) SafetyRed else Color.Transparent,
                        contentColor = if (selectedTab == 1) Color.White else TextSecondaryDark
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("guide_tab_contacts")
                ) {
                    Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Family Contacts (${contacts.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        if (selectedTab == 0) {
            // Emergency Steps Protocol Checklist
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("emergency_guide_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "SAFETY PROTOCOL FOR GAS LEAKS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        color = TextSecondaryDark
                    )
                }

                item {
                    EmergencyStepCard(
                        stepNumber = 1,
                        title = "Stay Calm & Evacuate",
                        desc = "Keep everyone calm and move household members and pets outdoors immediately.",
                        icon = Icons.Default.DirectionsRun,
                        color = TrustBlueLight
                    )
                }

                item {
                    EmergencyStepCard(
                        stepNumber = 2,
                        title = "Move to a Safe Outdoor Area",
                        desc = "Ensure distance of at least 50 feet away from the gas entry pipeline.",
                        icon = Icons.Default.NaturePeople,
                        color = SuccessGreenLight
                    )
                }

                item {
                    EmergencyStepCard(
                        stepNumber = 3,
                        title = "Do NOT Use Electrical Switches",
                        desc = "Do not turn light switches ON or OFF, use doorbells, or light matches. Even a microscopic spark can ignite gas.",
                        icon = Icons.Default.FlashOff,
                        color = SafetyRedLight
                    )
                }

                item {
                    EmergencyStepCard(
                        stepNumber = 4,
                        title = "Open Windows & Doors",
                        desc = "If safely accessible without inhaling dense fumes, ventilate the rooms to dilute gas concentration.",
                        icon = Icons.Default.Window,
                        color = TrustBlueLight
                    )
                }

                item {
                    EmergencyStepCard(
                        stepNumber = 5,
                        title = "Contact Gas Provider Hotline",
                        desc = "Call local Gas Emergency Utility Helpline or 911 immediately from a safe outdoor phone.",
                        icon = Icons.Default.PhoneCallback,
                        color = WarningOrange
                    )
                }

                item {
                    EmergencyStepCard(
                        stepNumber = 6,
                        title = "Wait for Professional Inspection",
                        desc = "Do not re-enter the premises until certified technicians inspect and declare the line safe.",
                        icon = Icons.Default.VerifiedUser,
                        color = SuccessGreenLight
                    )
                }
            }
        } else {
            // Family Notification & Contacts List
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("emergency_contacts_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "EMERGENCY BROADCAST LIST",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            color = TextSecondaryDark
                        )

                        Button(
                            onClick = { showAddContactDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SafetyRed,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("add_contact_dialog_btn")
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Contact", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                items(contacts, key = { it.id }) { contact ->
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("contact_card_${contact.id}"),
                        shape = RoundedCornerShape(22.dp),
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(TrustBlueLight.copy(alpha = 0.15f))
                                            .border(1.dp, TrustBlueLight.copy(alpha = 0.3f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = contact.name.take(1),
                                            fontWeight = FontWeight.Black,
                                            color = TrustBlueLight,
                                            fontSize = 16.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = contact.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "${contact.relationship} • ${contact.phone}",
                                            fontSize = 12.sp,
                                            color = TextSecondaryDark
                                        )
                                    }
                                }

                                IconButton(onClick = { onRemoveContact(contact.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = SafetyRedLight, modifier = Modifier.size(20.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Dispatch Status Badge
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (contact.isNotified) SuccessGreen.copy(alpha = 0.12f) else DarkBackground.copy(alpha = 0.6f),
                                border = BorderStroke(
                                    1.dp,
                                    if (contact.isNotified) SuccessGreen.copy(alpha = 0.3f) else DarkBorderSubtle
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (contact.isNotified) Icons.Default.CheckCircle else Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = if (contact.isNotified) SuccessGreenLight else TextMutedDark,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Status: ${contact.deliveryStatus}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (contact.isNotified) SuccessGreenLight else TextSecondaryDark
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Quick Dispatch Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onSendSingleContactAlert(contact.id, "Quick Call") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DarkSurfaceElevated,
                                        contentColor = Color.White
                                    ),
                                    border = BorderStroke(1.dp, DarkBorder),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(13.dp), tint = SuccessGreenLight)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Call", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { onSendSingleContactAlert(contact.id, "Emergency SMS") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DarkSurfaceElevated,
                                        contentColor = Color.White
                                    ),
                                    border = BorderStroke(1.dp, DarkBorder),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(13.dp), tint = TrustBlueLight)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("SMS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { onSendSingleContactAlert(contact.id, "WhatsApp") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DarkSurfaceElevated,
                                        contentColor = Color.White
                                    ),
                                    border = BorderStroke(1.dp, DarkBorder),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(13.dp), tint = SuccessGreenLight)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Contact Dialog
        if (showAddContactDialog) {
            AlertDialog(
                onDismissRequest = { showAddContactDialog = false },
                containerColor = DarkSurface,
                titleContentColor = Color.White,
                textContentColor = TextSecondaryDark,
                title = { Text("Add Emergency Contact", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text("Full Name (e.g. Grandma)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newRel,
                            onValueChange = { newRel = it },
                            label = { Text("Relationship (e.g. Family, Landlord)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newPhone,
                            onValueChange = { newPhone = it },
                            label = { Text("Phone Number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newEmail,
                            onValueChange = { newEmail = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newName.isNotBlank() && newPhone.isNotBlank()) {
                                onAddContact(newName, if (newRel.isBlank()) "Family" else newRel, newPhone, newEmail)
                                newName = ""
                                newRel = ""
                                newPhone = ""
                                newEmail = ""
                                showAddContactDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SafetyRed)
                    ) {
                        Text("Add Contact", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddContactDialog = false }) {
                        Text("Cancel", color = TextSecondaryDark)
                    }
                }
            )
        }
    }
}

@Composable
fun EmergencyStepCard(
    stepNumber: Int,
    title: String,
    desc: String,
    icon: ImageVector,
    color: Color
) {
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
            Surface(
                shape = CircleShape,
                color = color.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = color.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "STEP $stepNumber",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                            color = color,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = TextSecondaryDark
                )
            }
        }
    }
}

