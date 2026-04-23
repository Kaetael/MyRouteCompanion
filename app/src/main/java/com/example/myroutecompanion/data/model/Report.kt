package com.example.myroutecompanion.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Report(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val month: Int,
    val year: Int
)