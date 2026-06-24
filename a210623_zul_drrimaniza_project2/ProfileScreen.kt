package com.example.a210623_zul_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, vm: HygieneViewModel) {

    val profile by vm.userProfile.collectAsState()
    val reminders by vm.reminders.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }

    val completedTasks = reminders.count { it.status == "VALIDATED" }
    val pendingTasks = reminders.count { it.status == "PENDING_VALIDATION" }
    val totalTasks = reminders.size

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Header ──────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    MaterialTheme.colorScheme.primary,
                    RoundedCornerShape(bottomStart = 45.dp, bottomEnd = 45.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.size(80.dp).clip(CircleShape).background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(profile?.emoji ?: "👦", fontSize = 45.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(profile?.name ?: "User", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    "${profile?.age ?: "-"} years old • ${profile?.gender ?: "-"}",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(onClick = { showEditDialog = true }) {
                    Text("Edit Profile", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── Points Banner ────────────────────────────────
        Surface(
            modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFFF9C4),
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("⭐", fontSize = 28.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Total Reward Points", fontSize = 12.sp, color = Color(0xFF856404))
                    Text("${vm.points} pts", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF856404))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Stats Grid ───────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(modifier = Modifier.weight(1f), emoji = "✅", value = "$completedTasks", label = "Validated")
            StatCard(modifier = Modifier.weight(1f), emoji = "⏳", value = "$pendingTasks", label = "Pending")
            StatCard(modifier = Modifier.weight(1f), emoji = "📋", value = "$totalTasks", label = "Total")
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── History & Community Board buttons ─────────────
        Column(
            modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { navController.navigate(Routes.VALIDATION_HISTORY) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("📅  History", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { navController.navigate(Routes.COMMUNITY_BOARD) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("🌐  Community Board", fontWeight = FontWeight.Bold)
            }
        }
    }

    // ── Edit Profile Dialog ──────────────────────────────
    if (showEditDialog) {
        EditProfileDialog(
            currentName = profile?.name ?: "",
            currentAge = profile?.age ?: 0,
            currentGender = profile?.gender ?: "Male",
            currentEmoji = profile?.emoji ?: "👦",
            onDismiss = { showEditDialog = false },
            onSave = { name, age, gender, emoji ->
                vm.updateProfile(name, age, gender, emoji)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, emoji: String, value: String, label: String) {
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 22.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Text(label, fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileDialog(
    currentName: String,
    currentAge: Int,
    currentGender: String,
    currentEmoji: String,
    onDismiss: () -> Unit,
    onSave: (String, Int, String, String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var ageText by remember { mutableStateOf(if (currentAge > 0) currentAge.toString() else "") }
    var gender by remember { mutableStateOf(currentGender) }
    var emoji by remember { mutableStateOf(currentEmoji) }

    val genderOptions = listOf("Male", "Female")
    val emojiOptions = listOf("👦", "👧", "🧑", "👨", "👩")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { input -> if (input.all { it.isDigit() }) ageText = input },
                    label = { Text("Age") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Gender", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    genderOptions.forEach { option ->
                        FilterChip(
                            selected = gender == option,
                            onClick = { gender = option },
                            label = { Text(option, fontSize = 12.sp) }
                        )
                    }
                }

                Text("Avatar", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    emojiOptions.forEach { option ->
                        FilterChip(
                            selected = emoji == option,
                            onClick = { emoji = option },
                            label = { Text(option, fontSize = 16.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val ageValue = ageText.toIntOrNull() ?: 0
                if (name.isNotBlank()) {
                    onSave(name.trim(), ageValue, gender, emoji)
                }
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
