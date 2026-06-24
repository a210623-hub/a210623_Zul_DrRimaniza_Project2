package com.example.a210623_zul_drrimaniza_project2

import kotlinx.coroutines.flow.Flow

class ReminderRepository(
    private val reminderDao: ReminderDao,
    private val userDao: UserDao
) {
    // ── Reminders ──────────────────────────────────────
    val allReminders: Flow<List<ReminderEntity>> = reminderDao.getAll()
    val completedDates: Flow<List<String>> = reminderDao.getCompletedDates()

    suspend fun insertReminder(reminder: ReminderEntity) {
        reminderDao.insert(reminder)
    }

    suspend fun updateReminder(reminder: ReminderEntity) {
        reminderDao.update(reminder)
    }

    suspend fun deleteReminder(id: Int) {
        reminderDao.delete(id)
    }

    fun getRemindersByDate(date: String): Flow<List<ReminderEntity>> {
        return reminderDao.getRemindersByDate(date)
    }

    // ── User Profile ───────────────────────────────────
    val userProfile: Flow<UserProfileEntity?> = userDao.getProfile()

    suspend fun saveProfile(profile: UserProfileEntity) {
        userDao.insertOrUpdate(profile)
    }
}
