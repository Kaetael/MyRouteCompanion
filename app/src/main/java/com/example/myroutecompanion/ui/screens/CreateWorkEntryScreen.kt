package com.example.myroutecompanion.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myroutecompanion.data.model.WorkEntry
import com.example.myroutecompanion.data.model.WorkType
import com.example.myroutecompanion.viewmodel.WorkEntryViewModel
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateWorkEntryScreen(
    viewModel: WorkEntryViewModel,
    navController: NavController,
    reportId: Int
) {

    var selectedDate by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    var center by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("") }

    var selectedType by remember { mutableStateOf<WorkType?>(null) }

    Column(modifier = Modifier.padding(16.dp)) {

        Text("New Entry", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // 📅 DATE FIELD (clickable completo)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker = true }
        ) {
            OutlinedTextField(
                value = selectedDate,
                onValueChange = {},
                label = { Text("Date") },
                readOnly = true,
                enabled = false, // 👈 necesario
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    Icon(Icons.Default.DateRange, contentDescription = null)
                },
                colors = TextFieldDefaults.colors(
                    disabledTextColor = LocalContentColor.current,
                    disabledIndicatorColor = MaterialTheme.colorScheme.outline,
                    disabledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = center,
            onValueChange = { center = it },
            label = { Text("Center") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = hours,
            onValueChange = { hours = it },
            label = { Text("Hours") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 🧠 SELECTOR DE TIPO
        Text("Type")

        Spacer(modifier = Modifier.height(8.dp))

        Row {

            FilterChip(
                selected = selectedType == null,
                onClick = { selectedType = null },
                label = { Text("Auto") }
            )

            Spacer(modifier = Modifier.width(8.dp))

            FilterChip(
                selected = selectedType == WorkType.SPECIAL,
                onClick = { selectedType = WorkType.SPECIAL },
                label = { Text("Special") }
            )

            Spacer(modifier = Modifier.width(8.dp))

            FilterChip(
                selected = selectedType == WorkType.NIGHT_FESTIVE,
                onClick = { selectedType = WorkType.NIGHT_FESTIVE },
                label = { Text("Night") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.insertEntry(
                    WorkEntry(
                        date = selectedDate,
                        center = center,
                        hours = hours.toDoubleOrNull() ?: 0.0,
                        typeManual = selectedType,
                        reportId = reportId
                    )
                )
                navController.popBackStack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }
    }

    // 📅 DATE PICKER
    if (showDatePicker) {

        val datePickerState = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()

                        selectedDate = "%02d/%02d/%d".format(
                            date.dayOfMonth,
                            date.monthValue,
                            date.year
                        )
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}