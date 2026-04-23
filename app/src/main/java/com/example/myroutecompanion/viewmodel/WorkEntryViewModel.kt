package com.example.myroutecompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myroutecompanion.data.dao.WorkEntryDao
import com.example.myroutecompanion.data.dao.ReportDao
import com.example.myroutecompanion.data.model.WorkEntry
import com.example.myroutecompanion.data.model.Report
import com.example.myroutecompanion.data.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class WorkEntryViewModel(
    private val workEntryDao: WorkEntryDao,
    private val reportDao: ReportDao,
    private val userPreferences: UserPreferences
) : ViewModel() {

    val userName = userPreferences.userName

    fun saveUserName(name: String) {
        viewModelScope.launch {
            userPreferences.saveUserName(name)
        }
    }

    // 📋 ENTRIES
    val workEntries: Flow<List<WorkEntry>> = workEntryDao.getAll()

    fun insertEntry(entry: WorkEntry) {
        viewModelScope.launch {
            workEntryDao.insert(entry)
        }
    }

    fun deleteEntry(entry: WorkEntry) {
        viewModelScope.launch {
            workEntryDao.delete(entry)
        }
    }

    fun updateEntry(entry: WorkEntry) {
        viewModelScope.launch {
            workEntryDao.update(entry)
        }
    }

    fun getEntriesByReport(reportId: Int): Flow<List<WorkEntry>> {
        return workEntryDao.getByReport(reportId)
    }

    // 📊 REPORTS
    val reports: Flow<List<Report>> = reportDao.getAll()

    fun createReport(month: Int, year: Int) {
        viewModelScope.launch {

            val existing = reportDao.getByMonthYear(month, year)

            if (existing == null) {
                reportDao.insert(
                    Report(
                        month = month,
                        year = year
                    )
                )
            }
            // TODO: else → mostrar mensaje
        }
    }

    fun getReport(reportId: Int): Flow<Report> {
        return reportDao.getById(reportId)
    }
}