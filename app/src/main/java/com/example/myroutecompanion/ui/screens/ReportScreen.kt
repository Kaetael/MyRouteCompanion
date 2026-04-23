package com.example.myroutecompanion.ui.screens

import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.foundation.background
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissValue
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.rememberDismissState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myroutecompanion.data.model.WorkEntry
import com.example.myroutecompanion.data.model.WorkType
import com.example.myroutecompanion.domain.WorkCalculator
import com.example.myroutecompanion.utils.PdfGenerator
import com.example.myroutecompanion.viewmodel.WorkEntryViewModel
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: WorkEntryViewModel,
    navController: NavController,
    reportId: Int
) {
    val userName by viewModel.userName.collectAsStateWithLifecycle("")

    val entries by viewModel.getEntriesByReport(reportId)
        .collectAsStateWithLifecycle(emptyList())

    val report by viewModel.getReport(reportId)
        .collectAsStateWithLifecycle(initialValue = null)

    val totals = WorkCalculator.calculateTotals(entries)

    var showDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var lastDeletedEntry by remember { mutableStateOf<WorkEntry?>(null) }
    var editingEntry by remember { mutableStateOf<WorkEntry?>(null) }

    var showSettingsDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Informe") },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1D1736),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),

                navigationIcon = {
                    if (navController.previousBackStackEntry != null) {
                        IconButton(onClick = {
                            navController.popBackStack()
                        }) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },

                actions = {
                    IconButton(onClick = {
                        showSettingsDialog = true
                    }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Text("+")
            }
        }
    ) { padding ->

        val months = listOf(
            "Enero","Febrero","Marzo","Abril","Mayo","Junio",
            "Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre"
        )

        val monthText = report?.let {
            "${months[it.month - 1]} ${it.year}"
        } ?: "Cargando..."

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            // Text("Informe Mensual", style = MaterialTheme.typography.titleLarge)

            Text(
                text = monthText,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Usuario: $userName",
                style = MaterialTheme.typography.bodySmall
            )

            Button(onClick = {

                val file = PdfGenerator.generateReport(
                    context = navController.context,
                    entries = entries,
                    totals = Triple(
                        totals.normal,
                        totals.saturday,
                        totals.night
                    ),
                    month = report?.month ?: 1,
                    year = report?.year ?: 2026,
                    userName = userName
                )

                val uri = androidx.core.content.FileProvider.getUriForFile(
                    navController.context,
                    navController.context.packageName + ".provider",
                    file
                )

                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(android.content.Intent.EXTRA_STREAM, uri)
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                navController.context.startActivity(
                    android.content.Intent.createChooser(intent, "Compartir PDF")
                )

            }) {
                Text("Exportar PDF")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Normal: ${totals.normal}h")
            Text("Sabado: ${totals.saturday}h")
            Text("Festivo nocturno: ${totals.night}h")

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(entries, key = { it.id }) { entry ->
                    SwipeToDeleteItem(
                        entry = entry,
                        onDelete = {
                            lastDeletedEntry = entry
                            viewModel.deleteEntry(entry)

                            scope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "Entrada eliminada",
                                    actionLabel = "Deshacer"
                                )

                                if (result == SnackbarResult.ActionPerformed) {
                                    lastDeletedEntry?.let {
                                        val restored = it.copy(id = 0) // 👈 CLAVE
                                        viewModel.insertEntry(restored)
                                    }
                                }
                            }
                        },
                        onClick = {
                            editingEntry = entry
                            showDialog = true
                        }
                    )
                }
            }
        }
    }

    // MODAL AJUSTES
    if (showSettingsDialog) {

        var tempName by remember(userName) { mutableStateOf(userName) }

        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveUserName(tempName)
                    showSettingsDialog = false
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSettingsDialog = false
                }) {
                    Text("Cancelar")
                }
            },
            title = { Text("Ajustes") },
            text = {

                Column {

                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Nombre") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
    }

    // 🔥 MODAL CREAR ENTRADA
    if (showDialog) {

        var selectedDate by remember { mutableStateOf(editingEntry?.date ?: "") }
        var center by remember { mutableStateOf(editingEntry?.center ?: "") }
        var hours by remember { mutableStateOf(editingEntry?.hours?.toString() ?: "") }
        var selectedType by remember { mutableStateOf(editingEntry?.typeManual) }
        var showDatePicker by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = {
                editingEntry = null
                showDialog = false
            },
            confirmButton = {
                TextButton(onClick = {

                    if (editingEntry != null) {
                        // ✏️ EDITAR
                        viewModel.updateEntry(
                            editingEntry!!.copy(
                                date = selectedDate,
                                center = center,
                                hours = hours.toDoubleOrNull() ?: 0.0,
                                typeManual = selectedType
                            )
                        )
                    } else {
                        // ➕ CREAR
                        viewModel.insertEntry(
                            WorkEntry(
                                date = selectedDate,
                                center = center,
                                hours = hours.toDoubleOrNull() ?: 0.0,
                                typeManual = selectedType,
                                reportId = reportId
                            )
                        )
                    }

                    editingEntry = null   // 👈 IMPORTANTE
                    showDialog = false

                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancelar")
                }
            },
            title = { Text("Nueva entrada") },
            text = {

                Column {

                    // 📅 DATE PICKER FIELD
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true }
                    ) {
                        OutlinedTextField(
                            value = selectedDate,
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            label = { Text("Fecha") },
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                Icon(Icons.Default.DateRange, contentDescription = null)
                            },
                            colors = TextFieldDefaults.colors(
                                disabledTextColor = LocalContentColor.current
                            )
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = center,
                        onValueChange = { center = it },
                        label = { Text("Centro") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = hours,
                        onValueChange = { hours = it },
                        label = { Text("Horas") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(12.dp))

                    Text("Tipo")

                    Row {

                        FilterChip(
                            selected = selectedType == null,
                            onClick = { selectedType = null },
                            label = { Text("Auto") }
                        )

                        Spacer(Modifier.width(8.dp))

                        FilterChip(
                            selected = selectedType == WorkType.SPECIAL,
                            onClick = { selectedType = WorkType.SPECIAL },
                            label = { Text("Especial") }
                        )

                        Spacer(Modifier.width(8.dp))

                        FilterChip(
                            selected = selectedType == WorkType.NIGHT_FESTIVE,
                            onClick = { selectedType = WorkType.NIGHT_FESTIVE },
                            label = { Text("Nocturno") }
                        )
                    }
                }
            }
        )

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
                        Text("Cancelar")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}

@Composable
fun WorkEntryItem(
    entry: WorkEntry,
    onClick: () -> Unit
) {
    val type = WorkCalculator.getRealType(entry)

    val backgroundColor = when (type) {
        WorkType.NORMAL -> MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
        WorkType.SATURDAY -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        WorkType.NIGHT_FESTIVE -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
        else -> MaterialTheme.colorScheme.surface
    }

    val typeLabel = when (type) {
        WorkType.NORMAL -> "🟢 Normal"
        WorkType.SATURDAY -> "🔵 Sabado"
        WorkType.NIGHT_FESTIVE -> "🌙 Festivo Nocturno"
        else -> ""
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column {
                Text(entry.date, style = MaterialTheme.typography.bodyLarge)
                Text(entry.center, style = MaterialTheme.typography.bodySmall)
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("${entry.hours}h", style = MaterialTheme.typography.titleMedium)
                Text(typeLabel, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun SwipeToDeleteItem(
    entry: WorkEntry,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {

    val dismissState = rememberDismissState()

    // 🔥 Ejecutar SOLO UNA VEZ
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == DismissValue.DismissedToStart) {
            onDelete()
        }
    }

    SwipeToDismiss(
        state = dismissState,
        background = {

            val direction = dismissState.dismissDirection

            if (direction == DismissDirection.EndToStart) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                        )
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        "🗑",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onError
                    )
                }
            }
        },
        dismissContent = {
            WorkEntryItem(entry, onClick)
        },
        directions = setOf(DismissDirection.EndToStart)
    )
}