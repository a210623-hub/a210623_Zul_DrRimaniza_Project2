package com.example.a210623_zul_drrimaniza_project2

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HygieneViewModel(application: Application) : AndroidViewModel(application) {

    // ── Points ─────────────────────────────────────────
    var points by mutableStateOf(0)
        private set

    // ── Repositories ───────────────────────────────────
    private val repository: ReminderRepository
    private val firebaseRepository = FirebaseRepository()
    private val apiService = TipApiService.create()

    // ── StateFlow from Room ─────────────────────────────
    val reminders: StateFlow<List<ReminderEntity>>
    val completedDates: StateFlow<List<String>>
    val userProfile: StateFlow<UserProfileEntity?>

    // ── API tip state ───────────────────────────────────
    var dailyTip by mutableStateOf("Loading tip...")
        private set
    var tipError by mutableStateOf(false)
        private set

    // ── Community board state ───────────────────────────
    var communityPosts by mutableStateOf<List<CommunityPost>>(emptyList())
        private set
    var communityLoading by mutableStateOf(false)
        private set

    // ── Firebase push status (for showing feedback in UI) ──
    var lastPushSuccess by mutableStateOf<Boolean?>(null)
        private set

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ReminderRepository(database.reminderDao(), database.userDao())

        reminders = repository.allReminders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        completedDates = repository.completedDates.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        userProfile = repository.userProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        fetchDailyTip()
        ensureProfileExists()
    }

    // ── Ensure a default profile row exists ─────────────
    private fun ensureProfileExists() {
        viewModelScope.launch {
            try {
                repository.saveProfile(
                    UserProfileEntity(id = 1, name = "Zulkarnain", age = 20, gender = "Male", emoji = "👦")
                )
            } catch (e: Exception) {
                // ignore - profile might already exist via REPLACE strategy anyway
            }
        }
    }

    // ── Reminders CRUD ───────────────────────────────────
    fun addReminder(emoji: String, task: String, tips: String) {
        viewModelScope.launch {
            try {
                repository.insertReminder(
                    ReminderEntity(emoji = emoji, task = task, tips = tips, status = "PENDING")
                )
            } catch (e: Exception) {
                // fail silently - could log or show snackbar in future
            }
        }
    }

    // Called from ProofCaptureScreen after photo is taken
    fun submitProof(reminder: ReminderEntity, photoPath: String) {
        viewModelScope.launch {
            try {
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                repository.updateReminder(
                    reminder.copy(
                        status = "PENDING_VALIDATION",
                        photoPath = photoPath,
                        dateCompleted = today
                    )
                )
            } catch (e: Exception) {
                // fail silently
            }
        }
    }

    // Called from ValidationDetailScreen when user taps "Validate"
    fun validateReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            try {
                repository.updateReminder(reminder.copy(status = "VALIDATED"))
                points += 10

                // Push to Firebase as background action - app must not crash if this fails
                val profile = userProfile.value
                val post = CommunityPost(
                    userName = profile?.name ?: "Anonymous",
                    task = reminder.task,
                    emoji = reminder.emoji,
                    date = reminder.dateCompleted ?: "",
                    photoPath = reminder.photoPath
                )
                val success = firebaseRepository.pushValidatedProof(post)
                lastPushSuccess = success
            } catch (e: Exception) {
                lastPushSuccess = false
            }
        }
    }

    fun editReminder(id: Int, emoji: String, task: String, tips: String) {
        viewModelScope.launch {
            try {
                val current = reminders.value.find { it.id == id }
                if (current != null) {
                    repository.updateReminder(
                        current.copy(emoji = emoji, task = task, tips = tips)
                    )
                }
            } catch (e: Exception) {
                // fail silently
            }
        }
    }

    fun deleteReminder(id: Int) {
        viewModelScope.launch {
            try {
                repository.deleteReminder(id)
            } catch (e: Exception) {
                // fail silently
            }
        }
    }

    fun getRemindersForDate(date: String) = repository.getRemindersByDate(date)

    // Certificate unlock - only true if reminders exist AND all are validated
    fun allValidated(): Boolean {
        val list = reminders.value
        return list.isNotEmpty() && list.all { it.status == "VALIDATED" }
    }

    // ── Profile ────────────────────────────────────────
    fun updateProfile(name: String, age: Int, gender: String, emoji: String) {
        viewModelScope.launch {
            try {
                repository.saveProfile(
                    UserProfileEntity(id = 1, name = name, age = age, gender = gender, emoji = emoji)
                )
            } catch (e: Exception) {
                // fail silently
            }
        }
    }

    // ── Web API: Daily Tip ───────────────────────────────
    fun fetchDailyTip() {
        viewModelScope.launch {
            tipError = false
            try {
                val response = apiService.getRandomAdvice()
                dailyTip = response.slip.advice
            } catch (e: Exception) {
                // Network failure - show fallback message, never crash
                dailyTip = "Stay consistent with your hygiene habits today!"
                tipError = true
            }
        }
    }

    // ── Firebase: Community Board ────────────────────────
    fun loadCommunityPosts() {
        viewModelScope.launch {
            communityLoading = true
            try {
                communityPosts = firebaseRepository.getCommunityPosts()
            } catch (e: Exception) {
                communityPosts = emptyList()
            } finally {
                communityLoading = false
            }
        }
    }
}
