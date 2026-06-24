package com.example.a210623_zul_drrimaniza_project2

import androidx.room.Entity
import androidx.room.PrimaryKey

// ── Reminder Entity ─────────────────────────────────────
// Status flow: PENDING -> PENDING_VALIDATION -> VALIDATED
@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val emoji: String,
    val task: String,
    val tips: String,
    val status: String = "PENDING",          // PENDING, PENDING_VALIDATION, VALIDATED
    val photoPath: String? = null,            // path to proof photo
    val dateCompleted: String? = null         // e.g. "2026-06-18" - set when proof taken
)

// ── User Profile Entity ─────────────────────────────────
@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val id: Int = 1,                          // always 1 - single user profile
    val name: String = "Zulkarnain",
    val age: Int = 20,
    val gender: String = "Male",
    val emoji: String = "👦"
)
