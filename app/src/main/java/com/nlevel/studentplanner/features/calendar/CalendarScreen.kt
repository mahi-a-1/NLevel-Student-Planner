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
import androidx.compose.material.icons.rounded.Schedule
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
import com.nlevel.studentplanner.core.database.CourseEntity
import com.nlevel.studentplanner.core.database.TaskEntity
import com.nlevel.studentplanner.features.schedule.ScheduleViewModel
import com.nlevel.studentplanner.features.schedule.formatScheduleTime
import com.nlevel.studentplanner.features.timetable.CourseCard
import com.nlevel.studentplanner.features.timetable.CourseFormSheet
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
    DAY("Day"),
    CLASSES("Classes")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    scheduleViewModel: ScheduleViewModel,
    tasksViewModel: TasksViewModel,
    modifier: Modifier = Modifier
) {
    val courses by scheduleViewModel.courses.collectAsStateWithLifecycle()
    val events by scheduleViewModel.events.collectAsStateWithLifecycle()
    val tasks by tasksViewModel.tasks.collectAsStateWithLifecycle()
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var viewMode by remember { mutableStateOf(CalendarViewMode.MONTH) }
    var selectedWeekday by remember { mutableStateOf(LocalDate.now().dayOfWeek.value) }
    var showClassWeek by remember { mutableStateOf(false) }
    var showEventSheet by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<AcademicEventEntity?>(null) }
    var eventToDelete by remember { mutableStateOf<AcademicEventEntity?>(null) }
    var showCourseSheet by remember { mutableStateOf(false) }
    var editingCourse by remember { mutableStateOf<CourseEntity?>(null) }
    var courseToDelete by remember { mutableStateOf<CourseEntity?>(null) }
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (viewMode == CalendarViewMode.CLASSES) {
                        editingCourse = null
                        showCourseSheet = true
                    } else {
                        editingEvent = null
                        showEventSheet = true
                    }
                },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = {
                    Text(
                        if (viewMode == CalendarViewMode.CLASSES) {
                            "Add class"
                        } else {
                            "Add event"
                        }
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Schedule", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Tasks, classes and academic events in one place.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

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

            if (viewMode != CalendarViewMode.CLASSES) {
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
                                CalendarViewMode.CLASSES -> selectedDate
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
                            CalendarViewMode.CLASSES -> ""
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
                                CalendarViewMode.CLASSES -> selectedDate
                            }
                        }
                    ) {
                        Text("›", style = MaterialTheme.typography.headlineMedium)
                    }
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
                                val dateClasses = coursesOnDate(courses, date)
                                val dateEvents = eventsOnDate(events, date)
                                CalendarDateCell(
                                    date = date,
                                    isCurrentMonth = date.month == selectedDate.month,
                                    isSelected = date == selectedDate,
                                    hasTasks = dateTasks.isNotEmpty(),
                                    hasClasses = dateClasses.isNotEmpty(),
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
                            color = MaterialTheme.colorScheme.primary,
                            label = "Classes"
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
                        val dayCourses = coursesOnDate(courses, date)
                        val dayEvents = eventsOnDate(events, date)
                        val activityCount =
                            dayTasks.size + dayCourses.size + dayEvents.size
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
                                    dayCourses.map { it.name } +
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
                CalendarViewMode.CLASSES -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !showClassWeek,
                            onClick = { showClassWeek = false },
                            label = { Text("Day") }
                        )
                        FilterChip(
                            selected = showClassWeek,
                            onClick = { showClassWeek = true },
                            label = { Text("Week") }
                        )
                    }

                    if (showClassWeek) {
                        DayOfWeek.entries.forEach { day ->
                            val dayCourses = courses
                                .filter { it.weekday == day.value }
                                .sortedBy { it.startTime }
                            Text(
                                text = day.getDisplayName(TextStyle.FULL, Locale.getDefault()),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (dayCourses.isEmpty()) {
                                Text(
                                    "No classes",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                dayCourses.forEach { course ->
                                    CourseCard(
                                        course = course,
                                        onEdit = {
                                            editingCourse = course
                                            showCourseSheet = true
                                        },
                                        onDelete = { courseToDelete = course }
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DayOfWeek.entries.forEach { day ->
                                FilterChip(
                                    selected = selectedWeekday == day.value,
                                    onClick = { selectedWeekday = day.value },
                                    label = {
                                        Text(day.getDisplayName(TextStyle.SHORT, Locale.getDefault()))
                                    }
                                )
                            }
                        }
                        val dayCourses = courses
                            .filter { it.weekday == selectedWeekday }
                            .sortedBy { it.startTime }
                        if (dayCourses.isEmpty()) {
                            Text(
                                text = "No classes scheduled for ${
                                    DayOfWeek.of(selectedWeekday)
                                        .getDisplayName(TextStyle.FULL, Locale.getDefault())
                                }.",
                                modifier = Modifier.padding(vertical = 24.dp),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            dayCourses.forEach { course ->
                                CourseCard(
                                    course = course,
                                    onEdit = {
                                        editingCourse = course
                                        showCourseSheet = true
                                    },
                                    onDelete = { courseToDelete = course }
                                )
                            }
                        }
                    }
                }
            }

            if (viewMode != CalendarViewMode.CLASSES) {
                DailyActivities(
                    selectedDate = selectedDate,
                    tasks = tasksOnDate(tasks, selectedDate),
                    courses = coursesOnDate(courses, selectedDate),
                    events = eventsOnDate(events, selectedDate),
                    onEditEvent = {
                        editingEvent = it
                        showEventSheet = true
                    },
                    onDeleteEvent = { eventToDelete = it }
                )
            }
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

    if (showCourseSheet) {
        CourseFormSheet(
            initialCourse = editingCourse,
            onDismiss = {
                showCourseSheet = false
                editingCourse = null
            },
            onSave = { name, weekday, start, end, room, lecturer ->
                val isEditing = editingCourse != null
                scheduleViewModel.saveCourse(
                    courseId = editingCourse?.id,
                    name = name,
                    weekday = weekday,
                    startTime = start,
                    endTime = end,
                    classroom = room,
                    lecturer = lecturer
                ) { result ->
                    result.onSuccess {
                        selectedWeekday = weekday
                        showClassWeek = false
                        showCourseSheet = false
                        editingCourse = null
                        message = if (isEditing) "Class updated." else "Class added."
                    }
                    result.onFailure {
                        message = it.message ?: "Could not save this class."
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

    courseToDelete?.let { course ->
        AlertDialog(
            onDismissRequest = { courseToDelete = null },
            title = { Text("Delete class?") },
            text = { Text("Delete ${course.name} from your timetable?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scheduleViewModel.deleteCourse(course.id) { result ->
                            result.onSuccess { message = "Class deleted." }
                            result.onFailure {
                                message = it.message ?: "Could not delete this class."
                            }
                        }
                        courseToDelete = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { courseToDelete = null }) {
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
private fun CalendarLegend(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        CalendarMarker(color)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun CalendarDateCell(
    date: LocalDate,
    isCurrentMonth: Boolean,
    isSelected: Boolean,
    hasTasks: Boolean,
    hasClasses: Boolean,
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
            if (hasClasses) CalendarMarker(MaterialTheme.colorScheme.primary)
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
private fun DailyActivities(
    selectedDate: LocalDate,
    tasks: List<TaskEntity>,
    courses: List<CourseEntity>,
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
        if (tasks.isEmpty() && courses.isEmpty() && events.isEmpty()) {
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
        courses.forEach { course ->
            CalendarActivityCard(
                icon = Icons.Rounded.Schedule,
                title = course.name,
                time = "${course.startTime} – ${course.endTime}",
                details = listOf(course.classroom, course.lecturer)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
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

private fun tasksOnDate(tasks: List<TaskEntity>, date: LocalDate): List<TaskEntity> =
    tasks.filter { it.date == date.toString() }.sortedBy { it.startTime }

private fun coursesOnDate(
    courses: List<CourseEntity>,
    date: LocalDate
): List<CourseEntity> =
    courses.filter { it.weekday == date.dayOfWeek.value }.sortedBy { it.startTime }

private fun eventsOnDate(
    events: List<AcademicEventEntity>,
    date: LocalDate
): List<AcademicEventEntity> =
    events.filter { it.date == date.toString() }.sortedBy { it.startTime }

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
