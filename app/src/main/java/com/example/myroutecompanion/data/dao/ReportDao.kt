package com.example.myroutecompanion.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myroutecompanion.data.model.Report
import kotlinx.coroutines.flow.Flow

@Dao
interface ReportDao {

    @Insert
    suspend fun insert(report: Report): Long

    @Query("SELECT * FROM Report ORDER BY year DESC, month DESC")
    fun getAll(): Flow<List<Report>>

    @Query("SELECT * FROM Report WHERE month = :month AND year = :year LIMIT 1")
    suspend fun getByMonthYear(month: Int, year: Int): Report?

    @Query("SELECT * FROM report WHERE id = :reportId")
    fun getById(reportId: Int): Flow<Report>
}