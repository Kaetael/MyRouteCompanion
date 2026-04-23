package com.example.myroutecompanion.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class WorkEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val center: String,
    val hours: Double,
    val typeManual: WorkType? = null,
    val reportId: Int
)