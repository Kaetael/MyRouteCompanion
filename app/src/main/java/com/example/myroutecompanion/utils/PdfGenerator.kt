package com.example.myroutecompanion.utils

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import com.example.myroutecompanion.data.model.WorkEntry
import com.example.myroutecompanion.data.model.WorkType
import com.example.myroutecompanion.domain.WorkCalculator
import java.io.File
import java.io.FileOutputStream

object PdfGenerator {

    fun generateReport(
        context: Context,
        entries: List<WorkEntry>,
        totals: Triple<Double, Double, Double>,
        month: Int,
        year: Int,
        userName: String
    ): File {

        val monthNames = listOf(
            "Enero","Febrero","Marzo","Abril","Mayo","Junio",
            "Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre"
        )

        val monthText = "${monthNames[month - 1]} $year"

        val document = PdfDocument()
        val paint = Paint()

        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        var y = 40

        // 🔷 CABECERA
        paint.textSize = 22f
        paint.isFakeBoldText = true
        canvas.drawText("Informe mensual", 40f, y.toFloat(), paint)

        y += 30

        paint.textSize = 14f
        paint.isFakeBoldText = false
        canvas.drawText("Nombre: $userName", 40f, y.toFloat(), paint)

        y += 20
        canvas.drawText("Mes: $monthText", 40f, y.toFloat(), paint)

        y += 30

        // 🔷 TOTALES
        paint.textSize = 13f
        canvas.drawText("Horas restantes: ${totals.first}h", 40f, y.toFloat(), paint)
        y += 18
        canvas.drawText("Horas de sabado: ${totals.second}h", 40f, y.toFloat(), paint)
        y += 18
        canvas.drawText("Horas nocturnas/festivas: ${totals.third}h", 40f, y.toFloat(), paint)

        y += 30

        // 🔷 TABLA HEADER
        paint.isFakeBoldText = true

        val colDate = 40f
        val colCenter = 120f
        val colHours = 350f
        val colType = 420f

        canvas.drawText("Fecha", colDate, y.toFloat(), paint)
        canvas.drawText("Nombre del centro", colCenter, y.toFloat(), paint)
        canvas.drawText("Horas", colHours, y.toFloat(), paint)
        canvas.drawText("Tipo de horario", colType, y.toFloat(), paint)

        y += 10

        // Línea bajo header
        canvas.drawLine(40f, y.toFloat(), 550f, y.toFloat(), paint)

        y += 20
        paint.isFakeBoldText = false

        // 🔷 FILAS
        entries.forEach { entry ->

            val type = WorkCalculator.getRealType(entry)

            val typeText = when (type) {
                WorkType.NORMAL -> "Horas restantes"
                WorkType.SATURDAY -> "Horas de sabado"
                WorkType.NIGHT_FESTIVE -> "Horas nocturnas/festivas"
                else -> ""
            }

            canvas.drawText(entry.date, colDate, y.toFloat(), paint)
            canvas.drawText(entry.center, colCenter, y.toFloat(), paint)
            canvas.drawText("${entry.hours}h", colHours, y.toFloat(), paint)
            canvas.drawText(typeText, colType, y.toFloat(), paint)

            y += 18

            // Salto de página (básico)
            if (y > 800) {
                document.finishPage(page)
                val newPage = document.startPage(pageInfo)
                y = 40
            }
        }

        document.finishPage(page)

        val file = File(context.cacheDir, "report.pdf")
        document.writeTo(FileOutputStream(file))
        document.close()

        return file
    }
}