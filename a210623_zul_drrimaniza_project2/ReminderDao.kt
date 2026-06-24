package com.example.a210623_zul_drrimaniza_project2

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: ReminderEntity)

    @Query("SELECT * FROM reminders ORDER BY id ASC")
    fun getAll(): Flow<List<ReminderEntity>>

    @Update
    suspend fun update(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun delete(id: Int)

    // Get distinct dates that have completed/validated reminders - for ValidationHistory date list
    @Query("SELECT DISTINCT dateCompleted FROM reminders WHERE dateCompleted IS NOT NULL ORDER BY dateCompleted DESC")
    fun getCompletedDates(): Flow<List<String>>

    // Get reminders for a specific date - for ValidationDetail screen
    @Query("SELECT * FROM reminders WHERE dateCompleted = :date")
    fun getRemindersByDate(date: String): Flow<List<ReminderEntity>>
}
