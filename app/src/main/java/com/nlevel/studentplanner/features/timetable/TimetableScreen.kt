package com.nlevel.studentplanner.features.timetable

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nlevel.studentplanner.core.database.CourseEntity
import com.nlevel.studentplanner.features.schedule.ScheduleViewModel
import com.nlevel.studentplanner.features.schedule.formatScheduleTime
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun TimetableScreen(
    viewModel: ScheduleViewModel,
    modifier: Modifier = Modifier
) {
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    var selectedWeekday by remember { mutableStateOf(LocalDate.now().dayOfWeek.value) }
    var showWeek by remember { mutableStateOf(false) }
    var showCourseSheet by remember { mutableStateOf(false) }
    var editingCourse by remember { mutableStateOf<CourseEntity?>(null) }
    var courseToDelete by remember { mutableStateOf<CourseEntity?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val weekdays = DayOfWeek.entries

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingCourse = null
                    showCourseSheet = true
                },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Add class") }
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Class timetable", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Manage your weekly academic schedule.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showWeek,
                    onClick = { showWeek = false },
                    label = { Text("Day") }
                )
                FilterChip(
                    selected = showWeek,
                    onClick = { showWeek = true },
                    label = { Text("Week") }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                weekdays.forEach { day ->
                    FilterChip(
                        selected = selectedWeekday == day.value,
                        onClick = {
                            selectedWeekday = day.value
                            showWeek = false
                        },
                        label = {
                            Text(day.getDisplayName(TextStyle.SHORT, Locale.getDefault()))
                        }
                    )
                }
            }

            if (showWeek) {
                weekdays.forEach { day ->
                    val dayCourses = courses.filter { it.weekday == day.value }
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

    if (showCourseSheet) {
        CourseFormSheet(
            initialCourse = editingCourse,
            onDismiss = {
                showCourseSheet = false
                editingCourse = null
            },
            onSave = { name, weekday, start, end, room, lecturer ->
                val isEditing = editingCourse != null
                viewModel.saveCourse(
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
                        showWeek = false
                        showCourseSheet = false
                        editingCourse = null
                        message = if (isEditing) "Course updated." else "Course added."
                    }
                    result.onFailure {
                        message = it.message ?: "Could not save this course."
                    }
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
                        viewModel.deleteCourse(course.id) { result ->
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
internal fun CourseCard(
    course: CourseEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = course.name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit class")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete class")
                }
            }
            Text(
                text = "${course.startTime} – ${course.endTime}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = listOf(course.classroom, course.lecturer)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                    .ifBlank { "Room and lecturer not specified" },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun CourseFormSheet(
    initialCourse: CourseEntity?,
    onDismiss: () -> Unit,
    onSave: (String, Int, String, String, String, String) -> Unit
) {
    var name by remember(initialCourse?.id) { mutableStateOf(initialCourse?.name.orEmpty()) }
    var weekday by remember(initialCourse?.id) {
        mutableStateOf(initialCourse?.weekday ?: LocalDate.now().dayOfWeek.value)
    }
    var startTime by remember(initialCourse?.id) {
        mutableStateOf(initialCourse?.startTime ?: "09:00")
    }
    var endTime by remember(initialCourse?.id) {
        mutableStateOf(initialCourse?.endTime ?: "10:00")
    }
    var classroom by remember(initialCourse?.id) {
        mutableStateOf(initialCourse?.classroom.orEmpty())
    }
    var lecturer by remember(initialCourse?.id) {
        mutableStateOf(initialCourse?.lecturer.orEmpty())
    }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }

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
                text = if (initialCourse == null) "Add course" else "Edit course",
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Course name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text("Weekday", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DayOfWeek.entries.forEach { day ->
                    FilterChip(
                        selected = weekday == day.value,
                        onClick = { weekday = day.value },
                        label = {
                            Text(day.getDisplayName(TextStyle.SHORT, Locale.getDefault()))
                        }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { pickingStart = true },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text("Start $startTime")
                }
                OutlinedButton(
                    onClick = { pickingEnd = true },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text("End $endTime")
                }
            }
            OutlinedTextField(
                value = classroom,
                onValueChange = { classroom = it },
                label = { Text("Classroom") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = lecturer,
                onValueChange = { lecturer = it },
                label = { Text("Lecturer") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = {
                    onSave(name, weekday, startTime, endTime, classroom, lecturer)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank()
            ) {
                Text(if (initialCourse == null) "Add class" else "Save changes")
            }
        }
    }

    if (pickingStart) {
        ScheduleTimePickerDialog(
            initialValue = startTime,
            title = "Class starts",
            onDismiss = { pickingStart = false },
            onTimeSelected = {
                startTime = it
                pickingStart = false
            }
        )
    }
    if (pickingEnd) {
        ScheduleTimePickerDialog(
            initialValue = endTime,
            title = "Class ends",
            onDismiss = { pickingEnd = false },
            onTimeSelected = {
                endTime = it
                pickingEnd = false
            }
        )
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleTimePickerDialog(
    initialValue: String,
    title: String,
    onDismiss: () -> Unit,
    onTimeSelected: (String) -> Unit
) {
    val initialTime = LocalTime.parse(initialValue)
    val state = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { TimePicker(state = state) },
        confirmButton = {
            TextButton(
                onClick = {
                    onTimeSelected(formatScheduleTime(state.hour, state.minute))
                }
            ) {
                Text("Set")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
