package com.example.a210623_zul_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// Common emoji choices for hygiene-related reminders
val emojiChoices = listOf(
    "🧼", "🪥", "🚿", "💧", "🧴", "🧻", "🧽", "🧹",
    "👂", "🧵", "💊", "🦷", "🛁", "🧦", "👕", "🧺",
    "😷", "🤲", "👃", "👁️", "🦶", "✋", "🌿", "☀️"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddReminderScreen(navController: NavController, vm: HygieneViewModel, editingId: Int = -1) {

    val reminders by vm.reminders.collectAsState()
    val editingReminder = reminders.find { it.id == editingId }

    var taskName by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("") }
    var tips by remember { mutableStateOf("") }

    // Pre-fill if editing
    LaunchedEffect(editingReminder) {
        if (editingReminder != null) {
            taskName = editingReminder.task
            selectedEmoji = editingReminder.emoji
            tips = editingReminder.tips
        }
    }

    var showError by remember { mutableStateOf(false) }
    var showEmojiPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (editingId == -1) "Add New Reminder" else "Edit Reminder", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Text("←", fontSize = 20.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(24.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                if (editingId == -1) "Fill in the details below to add a new hygiene reminder."
                else "Update the details of your hygiene reminder below.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = taskName,
                onValueChange = {
                    taskName = it
                    showError = false
                },
                label = { Text("Activity Name") },
                placeholder = { Text("e.g. Wash hands before eating") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                isError = showError && taskName.isBlank()
            )

            // ── Emoji Picker Trigger ───────────────────────
            Text("Choose an Emoji", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showEmojiPicker = !showEmojiPicker }
            ) {
                Row(
                    modifier = Modifier
                        .padding(14.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (selectedEmoji.isEmpty()) "🙂" else selectedEmoji,
                        fontSize = 26.sp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        if (selectedEmoji.isEmpty()) "Tap to choose emoji" else "Selected — tap to change",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    Text(if (showEmojiPicker) "▲" else "▼", fontSize = 12.sp)
                }
            }

            // ── Emoji Grid Dropdown ─────────────────────────
            if (showEmojiPicker) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(6),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        items(emojiChoices) { emoji ->
                            Box(
                                modifier = Modifier
                                    .padding(4.dp)
                                    .clickable {
                                        selectedEmoji = emoji
                                        showEmojiPicker = false
                                        showError = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 24.sp)
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = tips,
                onValueChange = { tips = it },
                label = { Text("Tips / Description") },
                placeholder = { Text("e.g. Wash hands for at least 20 seconds.") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )

            if (showError) {
                Text(
                    "⚠ Activity Name and Emoji cannot be empty.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (taskName.isBlank() || selectedEmoji.isBlank()) {
                        showError = true
                    } else {
                        if (editingId == -1) {
                            vm.addReminder(
                                emoji = selectedEmoji,
                                task = taskName.trim(),
                                tips = if (tips.isBlank()) "No tips added." else tips.trim()
                            )
                        } else {
                            vm.editReminder(
                                id = editingId,
                                emoji = selectedEmoji,
                                task = taskName.trim(),
                                tips = if (tips.isBlank()) "No tips added." else tips.trim()
                            )
                        }
                        navController.popBackStack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (editingId == -1) "Save Reminder" else "Update Reminder", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
