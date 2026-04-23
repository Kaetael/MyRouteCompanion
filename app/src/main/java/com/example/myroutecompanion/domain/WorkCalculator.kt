package com.example.myroutecompanion.domain

import com.example.myroutecompanion.data.model.WorkEntry
import com.example.myroutecompanion.data.model.WorkType
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object WorkCalculator {

    private val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    fun getRealType(entry: WorkEntry): WorkType {

        val date = LocalDate.parse(entry.date, formatter)

        return when {
            entry.typeManual == WorkType.NIGHT_FESTIVE -> WorkType.NIGHT_FESTIVE
            entry.typeManual == WorkType.SPECIAL -> WorkType.SATURDAY
            date.dayOfWeek.value == 6 -> WorkType.SATURDAY
            else -> WorkType.NORMAL
        }
    }

    fun calculateTotals(entries: List<WorkEntry>): Totals {

        var normal = 0.0
        var saturday = 0.0
        var night = 0.0

        entries.forEach {
            when (getRealType(it)) {
                WorkType.NORMAL -> normal += it.hours
                WorkType.SATURDAY -> saturday += it.hours
                WorkType.NIGHT_FESTIVE -> night += it.hours
                else -> {}
            }
        }

        return Totals(normal, saturday, night)
    }
}

data class Totals(
    val normal: Double,
    val saturday: Double,
    val night: Double
)