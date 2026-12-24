package com.nlevel.studentplanner.features.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nlevel.studentplanner.core.database.AcademicEventEntity
import com.nlevel.studentplanner.core.database.TaskEntity
import com.nlevel.studentplanner.features.schedule.ScheduleViewModel
import com.nlevel.studentplanner.features.schedule.formatScheduleTime
import com.nlevel.studentplanner.features.tasks.presentation.TasksViewModel
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private enum class CalendarViewMode(val label: String) {
    MONTH("Month"),
    WEEK("Week"),
    DAY("Day")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    scheduleViewModel: ScheduleViewModel,
    tasksViewModel: TasksViewModel,
    modifier: Modifier = Modifier
) {
    val events by scheduleViewModel.events.collectAsStateWithLifecycle()
    val tasks by tasksViewModel.tasks.collectAsStateWithLifecycle()
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var viewMode by remember { mutableStateOf(CalendarViewMode.MONTH) }
    var showEventSheet by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<AcademicEventEntity?>(null) }
    var eventToDelete by remember { mutableStateOf<AcademicEventEntity?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
    }

    val monthDates = remember(selectedDate.year, selectedDate.month) {
        monthGridDates(selectedDate)
    }
    val weekDates = remember(selectedDate) {
        val weekStart = selectedDate.with(
            java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
        )
        (0..6).map { weekStart.plusDays(it.toLong()) }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingEvent = null
                    showEventSheet = true
                },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Add event") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalendarViewMode.entries.forEach { mode ->
                    FilterChip(
                        selected = viewMode == mode,
                        onClick = { viewMode = mode },
                        label = { Text(mode.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        selectedDate = when (viewMode) {
                            CalendarViewMode.MONTH -> selectedDate.minusMonths(1)
                            CalendarViewMode.WEEK -> selectedDate.minusWeeks(1)
                            CalendarViewMode.DAY -> selectedDate.minusDays(1)
                        }
                    }
                ) {
                    Text("‹", style = MaterialTheme.typography.headlineMedium)
                }
                Text(
                    text = when (viewMode) {
                        CalendarViewMode.MONTH -> selectedDate.format(dateFormatter)
                        CalendarViewMode.WEEK -> {
                            val start = weekDates.first()
                            val end = weekDates.last()
                            "${start.format(DateTimeFormatter.ofPattern("MMM d"))} – ${
                                end.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
                            }"
                        }
                        CalendarViewMode.DAY -> selectedDate.format(
                            DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy", Locale.getDefault())
                        )
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(
                    onClick = {
                        selectedDate = when (viewMode) {
                            CalendarViewMode.MONTH -> selectedDate.plusMonths(1)
                            CalendarViewMode.WEEK -> selectedDate.plusWeeks(1)
                            CalendarViewMode.DAY -> selectedDate.plusDays(1)
                        }
                    }
                ) {
                    Text("›", style = MaterialTheme.typography.headlineMedium)
                }
            }

            when (viewMode) {
                CalendarViewMode.MONTH -> {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        DayOfWeek.entries.forEach { day ->
                            Text(
                                text = day.getDisplayName(
                                    TextStyle.SHORT,
                                    Locale.getDefault()
                                ),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    monthDates.chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            week.forEach { date ->
                                val dateTasks = tasksOnDate(tasks, date)
                                val dateEvents = eventsOnDate(events, date)
                                CalendarDateCell(
                                    date = date,
                                    isCurrentMonth = date.month == selectedDate.month,
                                    isSelected = date == selectedDate,
                                    hasTasks = dateTasks.isNotEmpty(),
                                    hasEvents = dateEvents.isNotEmpty(),
                                    modifier = Modifier.weight(1f),
                                    onClick = { selectedDate = date }
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CalendarLegend(
                            color = MaterialTheme.colorScheme.tertiary,
                            label = "Tasks"
                        )
                        CalendarLegend(
                            color = MaterialTheme.colorScheme.error,
                            label = "Events"
                        )
                    }
                }

                CalendarViewMode.WEEK -> {
                    weekDates.forEach { date ->
                        val dayTasks = tasksOnDate(tasks, date)
                        val dayEvents = eventsOnDate(events, date)
                        val activityCount =
                            dayTasks.size + dayEvents.size
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (date == selectedDate) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                )
                                .clickable {
                                    selectedDate = date
                                    viewMode = CalendarViewMode.DAY
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    date.format(
                                        DateTimeFormatter.ofPattern(
                                            "EEE, MMM d",
                                            Locale.getDefault()
                                        )
                                    ),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                val previewItems = (dayTasks.map { it.title } +
                                    dayEvents.map { it.title })
                                    .take(2)
                                    .joinToString(" · ")
                                Text(
                                    previewItems.ifBlank { "No activities" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            Text(
                                "$activityCount",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                CalendarViewMode.DAY -> Unit
            }

            DailyActivities(
                selectedDate = selectedDate,
                tasks = tasksOnDate(tasks, selectedDate),
                events = eventsOnDate(events, selectedDate),
                onEditEvent = {
                    editingEvent = it
                    showEventSheet = true
                },
                onDeleteEvent = { eventToDelete = it }
            )
        }
    }

    if (showEventSheet) {
        EventFormSheet(
            initialEvent = editingEvent,
            defaultDate = selectedDate,
            onDismiss = {
                showEventSheet = false
                editingEvent = null
            },
            onSave = { title, description, date, start, end, location ->
                val isEditing = editingEvent != null
                scheduleViewModel.saveEvent(
                    eventId = editingEvent?.id,
                    title = title,
                    description = description,
                    date = date,
                    startTime = start,
                    endTime = end,
                    location = location
                ) { result ->
                    result.onSuccess {
                        selectedDate = LocalDate.parse(date)
                        showEventSheet = false
                        editingEvent = null
                        message = if (isEditing) "Event updated." else "Event added."
                    }
                    result.onFailure {
                        message = it.message ?: "Could not save this event."
                    }
                }
            }
        )
    }

    eventToDelete?.let { event ->
        AlertDialog(
            onDismissRequest = { eventToDelete = null },
            title = { Text("Delete event?") },
            text = { Text("Delete ${event.title} from your calendar?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scheduleViewModel.deleteEvent(event.id) { result ->
                            result.onSuccess { message = "Event deleted." }
                            result.onFailure {
                                message = it.message ?: "Could not delete this event."
                            }
                        }
                        eventToDelete = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { eventToDelete = null }) {
                    Text("Cancel")
                }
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
private fun CalendarDateCell(
    date: LocalDate,
    isCurrentMonth: Boolean,
    isSelected: Boolean,
    hasTasks: Boolean,
    hasEvents: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .padding(vertical = 2.dp)
            .height(48.dp)
            .clip(CircleShape)
            .background(
                if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodySmall,
            color = if (isCurrentMonth) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            if (hasTasks) CalendarMarker(MaterialTheme.colorScheme.tertiary)
            if (hasEvents) CalendarMarker(MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun CalendarMarker(color: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .size(4.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun CalendarLegend(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DailyActivities(
    selectedDate: LocalDate,
    tasks: List<TaskEntity>,
    events: List<AcademicEventEntity>,
    onEditEvent: (AcademicEventEntity) -> Unit,
    onDeleteEvent: (AcademicEventEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Activities · ${
                selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
            }",
            style = MaterialTheme.typography.titleLarge
        )
        if (tasks.isEmpty() && events.isEmpty()) {
            Text(
                "Nothing scheduled for this date.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        tasks.forEach { task ->
            CalendarActivityCard(
                icon = Icons.Rounded.TaskAlt,
                title = task.title,
                time = task.startTime.ifBlank { "Deadline" },
                details = buildString {
                    append(task.category)
                    if (task.isCompleted) append(" · Completed")
                }
            )
        }
        events.forEach { event ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Event,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            event.title,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(onClick = { onEditEvent(event) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit event")
                        }
                        IconButton(onClick = { onDeleteEvent(event) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete event")
                        }
                    }
                    Text(
                        "${event.startTime} – ${event.endTime}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val details = listOf(event.location, event.description)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                    if (details.isNotBlank()) {
                        Text(
                            details,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarActivityCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    time: String,
    details: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    time,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (details.isNotBlank()) {
                    Text(
                        details,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventFormSheet(
    initialEvent: AcademicEventEntity?,
    defaultDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var title by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.title.orEmpty())
    }
    var description by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.description.orEmpty())
    }
    var date by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.date ?: defaultDate.toString())
    }
    var startTime by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.startTime ?: "09:00")
    }
    var endTime by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.endTime ?: "10:00")
    }
    var location by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.location.orEmpty())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                if (initialEvent == null) "Add academic event" else "Edit academic event",
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Event title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(LocalDate.parse(date).format(
                    DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault())
                ))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { showStartPicker = true },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text("Start $startTime")
                }
                OutlinedButton(
                    onClick = { showEndPicker = true },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text("End $endTime")
                }
            }
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = { onSave(title, description, date, startTime, endTime, location) },
                modifier = Modifier.fillMaxWidth(),
                enabled = title.isNotBlank()
            ) {
                Text(if (initialEvent == null) "Add event" else "Save changes")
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
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
    if (showStartPicker) {
        CalendarTimePickerDialog(
            initialTime = startTime,
            title = "Event starts",
            onDismiss = { showStartPicker = false },
            onSelect = {
                startTime = it
                showStartPicker = false
            }
        )
    }
    if (showEndPicker) {
        CalendarTimePickerDialog(
            initialTime = endTime,
            title = "Event ends",
            onDismiss = { showEndPicker = false },
            onSelect = {
                endTime = it
                showEndPicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarTimePickerDialog(
    initialTime: String,
    title: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val time = LocalTime.parse(initialTime)
    val state = rememberTimePickerState(
        initialHour = time.hour,
        initialMinute = time.minute,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { TimePicker(state = state) },
        confirmButton = {
            TextButton(
                onClick = { onSelect(formatScheduleTime(state.hour, state.minute)) }
            ) {
                Text("Set")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun tasksOnDate(tasks: List<TaskEntity>, date: LocalDate): List<TaskEntity> =
    tasks.filter { it.date == date.toString() }.sortedBy { it.startTime }

private fun eventsOnDate(events: List<AcademicEventEntity>, date: LocalDate): List<AcademicEventEntity> =
    events.filter { it.date == date.toString() }.sortedBy { it.startTime }
