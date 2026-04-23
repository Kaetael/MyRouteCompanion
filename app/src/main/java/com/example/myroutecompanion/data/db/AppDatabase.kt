package com.example.myroutecompanion.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.myroutecompanion.data.dao.ReportDao
import com.example.myroutecompanion.data.dao.WorkEntryDao
import com.example.myroutecompanion.data.model.Report
import com.example.myroutecompanion.data.model.WorkEntry

@Database(entities = [WorkEntry::class, Report::class], version = 2)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun registerDao(): WorkEntryDao
    abstract fun reportDao(): ReportDao
}