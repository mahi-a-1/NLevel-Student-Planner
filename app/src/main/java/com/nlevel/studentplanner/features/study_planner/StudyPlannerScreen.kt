package com.nlevel.studentplanner.features.study_planner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nlevel.studentplanner.core.database.StudySessionEntity
import com.nlevel.studentplanner.features.schedule.formatScheduleTime
import com.nlevel.studentplanner.features.study_planner.presentation.StudyViewModel
import com.nlevel.studentplanner.features.study_planner.presentation.calculateStudyProgress
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun StudyPlannerScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val progress = calculateStudyProgress(sessions)
    var showSessionSheet by remember { mutableStateOf(false) }
    var editingSession by remember { mutableStateOf<StudySessionEntity?>(null) }
    var sessionToDelete by remember { mutableStateOf<StudySessionEntity?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingSession = null
                    showSessionSheet = true
                },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Add session") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Study planner", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Set goals and keep a record of your study sessions.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Total study time",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "${progress.completedMinutes / 60} h ${progress.completedMinutes % 60} min",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Subject progress", style = MaterialTheme.typography.titleLarge)
                if (progress.subjects.isEmpty()) {
                    Text(
                        "Plan a session to start tracking subject progress.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    progress.subjects.forEach { subject ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        subject.subject,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        "${subject.percentage}%",
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { subject.percentage / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    "${subject.completedMinutes} of ${subject.plannedMinutes} minutes completed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Study session history", style = MaterialTheme.typography.titleLarge)
                if (sessions.isEmpty()) {
                    Text(
                        "Your planned and completed sessions will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    sessions.forEach { session ->
                        StudySessionCard(
                            session = session,
                            onCompletionChanged = { completed ->
                                viewModel.setCompleted(session.id, completed) { result ->
                                    result.onFailure {
                                        message = it.message ?: "Could not update session."
                                    }
                                }
                            },
                            onEdit = {
                                editingSession = session
                                showSessionSheet = true
                            },
                            onDelete = { sessionToDelete = session }
                        )
                    }
                }
            }
        }
    }

    if (showSessionSheet) {
        StudySessionFormSheet(
            initialSession = editingSession,
            onDismiss = {
                showSessionSheet = false
                editingSession = null
            },
            onSave = { subject, date, startTime, duration, goal ->
                val isEditing = editingSession != null
                viewModel.saveSession(
                    sessionId = editingSession?.id,
                    subject = subject,
                    date = date,
                    startTime = startTime,
                    durationMinutes = duration,
                    goal = goal
                ) { result ->
                    result.onSuccess {
                        showSessionSheet = false
                        editingSession = null
                        message = if (isEditing) "Study session updated." else "Study session planned."
                    }
                    result.onFailure {
                        message = it.message ?: "Could not save this session."
                    }
                }
            }
        )
    }

    sessionToDelete?.let { session ->
        AlertDialog(
            onDismissRequest = { sessionToDelete = null },
            title = { Text("Delete study session?") },
            text = { Text("Delete the ${session.subject} session from your history?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSession(session.id) { result ->
                            result.onSuccess { message = "Study session deleted." }
                            result.onFailure {
                                message = it.message ?: "Could not delete this session."
                            }
                        }
                        sessionToDelete = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { sessionToDelete = null }) { Text("Cancel") }
            }
        )
    }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            message = null
        }
    }
}

@Composable
private fun StudySessionCard(
    session: StudySessionEntity,
    onCompletionChanged: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = session.isCompleted,
                    onCheckedChange = onCompletionChanged
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        session.subject,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (session.isCompleted) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    )
                    Text(
                        "${session.date} · ${session.startTime} · ${session.durationMinutes} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit study session")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete study session")
                }
            }
            Text(
                "Goal: ${session.goal}",
                modifier = Modifier.padding(start = 48.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudySessionFormSheet(
    initialSession: StudySessionEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, String) -> Unit
) {
    var subject by remember(initialSession?.id) {
        mutableStateOf(initialSession?.subject.orEmpty())
    }
    var date by remember(initialSession?.id) {
        mutableStateOf(initialSession?.date ?: LocalDate.now().toString())
    }
    var startTime by remember(initialSession?.id) {
        mutableStateOf(initialSession?.startTime ?: "09:00")
    }
    var duration by remember(initialSession?.id) {
        mutableStateOf(initialSession?.durationMinutes?.toString() ?: "60")
    }
    var goal by remember(initialSession?.id) {
        mutableStateOf(initialSession?.goal.orEmpty())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = LocalDate.parse(date)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                if (initialSession == null) "Plan a study session" else "Edit study session",
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Subject") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    LocalDate.parse(date).format(
                        DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault())
                    )
                )
            }
            OutlinedButton(
                onClick = { showTimePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Start time · $startTime")
            }
            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it.filter(Char::isDigit).take(4) },
                label = { Text("Duration (minutes)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = goal,
                onValueChange = { goal = it },
                label = { Text("Study goal") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    duration.toIntOrNull()?.let { minutes ->
                        onSave(subject, date, startTime, minutes, goal)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = subject.isNotBlank() &&
                    goal.isNotBlank() &&
                    (duration.toIntOrNull() ?: 0) in 1..1440
            ) {
                Text(if (initialSession == null) "Plan session" else "Save changes")
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            date = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toString()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
    if (showTimePicker) {
        val initialTime = LocalTime.parse(startTime)
        val timePickerState = rememberTimePickerState(
            initialHour = initialTime.hour,
            initialMinute = initialTime.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Session start time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        startTime = formatScheduleTime(
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        showTimePicker = false
                    }
                ) {
                    Text("Set")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}
