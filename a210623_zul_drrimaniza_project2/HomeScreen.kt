package com.example.a210623_zul_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun HomeScreen(navController: NavController, vm: HygieneViewModel) {

    val reminders by vm.reminders.collectAsState()
    val profile by vm.userProfile.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Header ──────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .background(
                    MaterialTheme.colorScheme.primary,
                    RoundedCornerShape(bottomStart = 45.dp, bottomEnd = 45.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(profile?.emoji ?: "👦", fontSize = 35.sp)
                }
                Text(
                    "Good Morning, ${profile?.name ?: "User"}!",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Reward Points: ${vm.points} pts",
                    color = Color.Yellow,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxSize()
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // ── Daily Tip from Web API ────────────────────
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFFF9C4),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("💡", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        vm.dailyTip,
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic,
                        color = Color(0xFF6D5300),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "YOUR REMINDERS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Box(modifier = Modifier.weight(1f)) {
                if (reminders.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No reminders yet.\nTap below to add one!",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(vertical = 4.dp)) {
                        items(reminders) { item ->
                            ElevatedCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        navController.navigate(Routes.reminderDetail(item.id))
                                    },
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(item.emoji, fontSize = 22.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            item.task,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(statusLabel(item.status), fontSize = 10.sp)
                                    }
                                    StatusBadge(status = item.status)
                                }
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(vertical = 10.dp)) {
                Button(
                    onClick = { navController.navigate(Routes.ADD_REMINDER) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+ Add New Reminder", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ── Helper: status text ─────────────────────────────────
fun statusLabel(status: String): String {
    return when (status) {
        "PENDING" -> "Tap for details"
        "PENDING_VALIDATION" -> "Pending Validation"
        "VALIDATED" -> "Validated ✓"
        else -> "Tap for details"
    }
}

// ── Helper: small status badge ──────────────────────────
@Composable
fun StatusBadge(status: String) {
    val (bgColor, textColor, label) = when (status) {
        "VALIDATED" -> Triple(Color(0xFFD4EDDA), Color(0xFF2E7D32), "✓")
        "PENDING_VALIDATION" -> Triple(Color(0xFFFFF3CD), Color(0xFF856404), "⏳")
        else -> Triple(Color.Transparent, Color.Transparent, "")
    }
    if (label.isNotEmpty()) {
        Surface(shape = RoundedCornerShape(8.dp), color = bgColor) {
            Text(
                label,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
