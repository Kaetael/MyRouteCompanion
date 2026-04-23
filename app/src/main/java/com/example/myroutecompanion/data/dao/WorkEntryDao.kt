package com.example.myroutecompanion.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myroutecompanion.data.model.WorkEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkEntryDao {
    @Insert
    suspend fun insert(register: WorkEntry)

    @Delete
    suspend fun delete(entry: WorkEntry)

    @Update
    suspend fun update(entry: WorkEntry)

    @Query("SELECT * FROM WorkEntry")
    fun getAll(): Flow<List<WorkEntry>>

    @Query("SELECT * FROM WorkEntry WHERE reportId = :reportId")
    fun getByReport(reportId: Int): Flow<List<WorkEntry>>
}