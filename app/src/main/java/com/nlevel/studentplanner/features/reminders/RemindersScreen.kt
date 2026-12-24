package com.nlevel.studentplanner.features.reminders

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nlevel.studentplanner.core.database.CourseEntity
import com.nlevel.studentplanner.core.database.ReminderEntity
import com.nlevel.studentplanner.core.database.StudySessionEntity
import com.nlevel.studentplanner.core.database.TaskEntity
import com.nlevel.studentplanner.features.reminders.nextClassOccurrenceDate
import com.nlevel.studentplanner.features.reminders.presentation.ReminderViewModel
import com.nlevel.studentplanner.features.schedule.ScheduleViewModel
import com.nlevel.studentplanner.features.schedule.formatScheduleTime
import com.nlevel.studentplanner.features.study_planner.presentation.StudyViewModel
import com.nlevel.studentplanner.features.tasks.presentation.TasksViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class ReminderTargetType(val storedValue: String, val label: String) {
    TASK("TASK", "Task"),
    CLASS("CLASS", "Class"),
    STUDY("STUDY", "Study session");

    companion object {
        fun fromStoredValue(value: String): ReminderTargetType =
            entries.firstOrNull { it.storedValue == value } ?: TASK
    }
}

private data class ReminderTarget(
    val id: String,
    val title: String,
    val date: String,
    val time: String
)

private data class ReminderDraft(
    val reminderId: String?,
    val targetType: ReminderTargetType,
    val target: ReminderTarget,
    val title: String,
    val message: String,
    val triggerAtMillis: Long,
    val isEnabled: Boolean
)

@Composable
fun RemindersScreen(
    reminderViewModel: ReminderViewModel,
    tasksViewModel: TasksViewModel,
    scheduleViewModel: ScheduleViewModel,
    studyViewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tasks by tasksViewModel.tasks.collectAsStateWithLifecycle()
    val courses by scheduleViewModel.courses.collectAsStateWithLifecycle()
    val sessions by studyViewModel.sessions.collectAsStateWithLifecycle()
    val reminders by reminderViewModel.reminders.collectAsStateWithLifecycle()
    var showForm by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<ReminderEntity?>(null) }
    var reminderToDelete by remember { mutableStateOf<ReminderEntity?>(null) }
    var pendingDraft by remember { mutableStateOf<ReminderDraft?>(null) }
    var pendingEnableId by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val reminderTargets = mapOf(
        ReminderTargetType.TASK to tasks.map(::taskReminderTarget),
        ReminderTargetType.CLASS to courses.map(::classReminderTarget),
        ReminderTargetType.STUDY to sessions.mapNotNull(::studyReminderTarget)
    )

    fun persistDraft(draft: ReminderDraft, enabled: Boolean) {
        reminderViewModel.saveReminder(
            reminderId = draft.reminderId,
            targetType = draft.targetType.storedValue,
            targetId = draft.target.id,
            targetTitle = draft.target.title,
            title = draft.title,
            message = draft.message,
            triggerAtMillis = draft.triggerAtMillis,
            isEnabled = enabled
        ) { result ->
            result.onSuccess {
                showForm = false
                editingReminder = null
                message = if (enabled) "Reminder scheduled." else "Reminder saved; notifications are off."
            }
            result.onFailure {
                message = it.message ?: "Could not save this reminder."
            }
        }
    }

    fun enableReminder(reminderId: String) {
        reminderViewModel.setEnabled(reminderId, true) { result ->
            result.onSuccess { message = "Reminder enabled." }
            result.onFailure {
                message = it.message ?: "Could not enable this reminder."
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        pendingDraft?.let { draft ->
            if (granted && appNotificationsEnabled(context)) {
                persistDraft(draft, true)
            } else {
                persistDraft(draft, false)
                message = "Reminder saved disabled. Allow notifications in Android settings to receive it."
            }
            pendingDraft = null
        }
        pendingEnableId?.let { reminderId ->
            if (granted && appNotificationsEnabled(context)) {
                enableReminder(reminderId)
            } else {
                message = "Allow notifications in Android settings to enable reminders."
            }
            pendingEnableId = null
        }
    }

    var selectedFilter by remember { mutableStateOf("ALL") } // ALL, UNREAD, TASK, CLASS, STUDY
    val unreadCount = reminders.count { !it.isRead }

    val filteredReminders = remember(reminders, selectedFilter) {
        when (selectedFilter) {
            "UNREAD" -> reminders.filter { !it.isRead }
            "TASK" -> reminders.filter { it.targetType == "TASK" }
            "CLASS" -> reminders.filter { it.targetType == "CLASS" }
            "STUDY" -> reminders.filter { it.targetType == "STUDY" }
            else -> reminders
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingReminder = null
                    showForm = true
                },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Add reminder") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header bar for Mark All as Read
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Notifications & Reminders",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (unreadCount > 0) {
                        Text(
                            text = "$unreadCount unread notification${if (unreadCount > 1) "s" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (unreadCount > 0) {
                    TextButton(
                        onClick = {
                            reminderViewModel.markAllAsRead { result ->
                                result.onSuccess { message = "All marked as read" }
                            }
                        }
                    ) {
                        Icon(
                            Icons.Rounded.DoneAll,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Mark all as read", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == "ALL",
                    onClick = { selectedFilter = "ALL" },
                    label = { Text("All (${reminders.size})") }
                )
                FilterChip(
                    selected = selectedFilter == "UNREAD",
                    onClick = { selectedFilter = "UNREAD" },
                    label = { Text("Unread ($unreadCount)") }
                )
                FilterChip(
                    selected = selectedFilter == "TASK",
                    onClick = { selectedFilter = "TASK" },
                    label = { Text("Tasks") }
                )
                FilterChip(
                    selected = selectedFilter == "CLASS",
                    onClick = { selectedFilter = "CLASS" },
                    label = { Text("Classes") }
                )
                FilterChip(
                    selected = selectedFilter == "STUDY",
                    onClick = { selectedFilter = "STUDY" },
                    label = { Text("Study Sessions") }
                )
            }

            if (filteredReminders.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (selectedFilter == "UNREAD") "No unread notifications."
                        else "No reminders found. Add one for a task, class or study session.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                filteredReminders.forEach { reminder ->
                    ReminderCard(
                        reminder = reminder,
                        onEdit = {
                            editingReminder = reminder
                            showForm = true
                        },
                        onDelete = { reminderToDelete = reminder },
                        onMarkAsRead = { isRead ->
                            reminderViewModel.markAsRead(reminder.id, isRead)
                        },
                        onToggle = { enabled ->
                            if (!enabled) {
                                reminderViewModel.setEnabled(reminder.id, false) { result ->
                                    result.onSuccess { message = "Reminder disabled." }
                                    result.onFailure {
                                        message = it.message ?: "Could not disable this reminder."
                                    }
                                }
                            } else if (needsNotificationPermission(context)) {
                                pendingEnableId = reminder.id
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else if (!appNotificationsEnabled(context)) {
                                message = "Allow NLevel notifications in Android settings first."
                            } else {
                                enableReminder(reminder.id)
                            }
                        }
                    )
                }
            }
        }
    }

    if (showForm) {
        ReminderFormSheet(
            initialReminder = editingReminder,
            targets = reminderTargets,
            onDismiss = {
                showForm = false
                editingReminder = null
            },
            onSave = { draft ->
                if (!draft.isEnabled) {
                    persistDraft(draft, false)
                } else if (needsNotificationPermission(context)) {
                    pendingDraft = draft
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else if (!appNotificationsEnabled(context)) {
                    persistDraft(draft, false)
                    message = "Reminder saved disabled. Allow notifications in Android settings to receive it."
                } else {
                    persistDraft(draft, true)
                }
            }
        )
    }

    reminderToDelete?.let { reminder ->
        AlertDialog(
            onDismissRequest = { reminderToDelete = null },
            title = { Text("Cancel reminder?") },
            text = { Text("Cancel the reminder for ${reminder.targetTitle}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        reminderViewModel.deleteReminder(reminder.id) { result ->
                            result.onSuccess { message = "Reminder cancelled." }
                            result.onFailure {
                                message = it.message ?: "Could not cancel this reminder."
                            }
                        }
                        reminderToDelete = null
                    }
                ) {
                    Text("Cancel reminder", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { reminderToDelete = null }) { Text("Keep") }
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
private fun ReminderCard(
    reminder: ReminderEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMarkAsRead: (Boolean) -> Unit,
    onToggle: (Boolean) -> Unit
) {
    val dateTime = Instant.ofEpochMilli(reminder.triggerAtMillis)
        .atZone(ZoneId.systemDefault())
    val isUnread = !reminder.isRead

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnread) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isUnread) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Icon(
                    Icons.Rounded.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        reminder.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal
                    )
                    if (reminder.message.isNotBlank()) {
                        Text(
                            reminder.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        "${ReminderTargetType.fromStoredValue(reminder.targetType).label} · ${reminder.targetTitle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        dateTime.format(
                            DateTimeFormatter.ofPattern(
                                "EEE, MMM d · HH:mm",
                                Locale.getDefault()
                            )
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit reminder")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Cancel reminder")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (isUnread) {
                    OutlinedButton(
                        onClick = { onMarkAsRead(true) },
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Mark as read", style = MaterialTheme.typography.labelSmall)
                    }
                } else {
                    TextButton(
                        onClick = { onMarkAsRead(false) }
                    ) {
                        Icon(
                            Icons.Rounded.MarkEmailRead,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Read",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (reminder.isEnabled) "Notifications enabled" else "Disabled",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(6.dp))
                    Switch(
                        checked = reminder.isEnabled,
                        onCheckedChange = onToggle
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderFormSheet(
    initialReminder: ReminderEntity?,
    targets: Map<ReminderTargetType, List<ReminderTarget>>,
    onDismiss: () -> Unit,
    onSave: (ReminderDraft) -> Unit
) {
    val initialType = initialReminder?.let {
        ReminderTargetType.fromStoredValue(it.targetType)
    } ?: ReminderTargetType.TASK
    val firstTarget = targets[initialType].orEmpty().firstOrNull()
    var targetType by remember(initialReminder?.id) { mutableStateOf(initialType) }
    var targetId by remember(initialReminder?.id) {
        mutableStateOf(initialReminder?.targetId ?: firstTarget?.id.orEmpty())
    }
    var title by remember(initialReminder?.id) {
        mutableStateOf(initialReminder?.title ?: firstTarget?.let { "${it.title} reminder" }.orEmpty())
    }
    var message by remember(initialReminder?.id) {
        mutableStateOf(initialReminder?.message.orEmpty())
    }
    var date by remember(initialReminder?.id) {
        mutableStateOf(
            initialReminder?.let {
                Instant.ofEpochMilli(it.triggerAtMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .toString()
            } ?: firstTarget?.date ?: LocalDate.now().toString()
        )
    }
    var time by remember(initialReminder?.id) {
        mutableStateOf(
            initialReminder?.let {
                Instant.ofEpochMilli(it.triggerAtMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalTime()
                    .let { localTime -> formatScheduleTime(localTime.hour, localTime.minute) }
            } ?: firstTarget?.time ?: "09:00"
        )
    }
    var isEnabled by remember(initialReminder?.id) {
        mutableStateOf(initialReminder?.isEnabled ?: true)
    }
    var targetMenuExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val currentTargets = targets[targetType].orEmpty()
    val selectedTarget = currentTargets.firstOrNull { it.id == targetId }
        ?: initialReminder?.takeIf {
            it.targetType == targetType.storedValue && it.targetId == targetId
        }?.let {
            ReminderTarget(it.targetId, it.targetTitle, date, time)
        }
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
                if (initialReminder == null) "Add reminder" else "Edit reminder",
                style = MaterialTheme.typography.headlineSmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ReminderTargetType.entries.forEach { type ->
                    FilterChip(
                        selected = targetType == type,
                        onClick = {
                            targetType = type
                            val target = targets[type].orEmpty().firstOrNull()
                            targetId = target?.id.orEmpty()
                            if (target != null) {
                                date = target.date
                                time = target.time
                                title = "${target.title} reminder"
                            } else {
                                title = ""
                            }
                        },
                        label = { Text(type.label) }
                    )
                }
            }

            Box {
                OutlinedButton(
                    onClick = { targetMenuExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = currentTargets.isNotEmpty() || selectedTarget != null
                ) {
                    Text(selectedTarget?.title ?: "Select ${targetType.label.lowercase()}")
                }
                DropdownMenu(
                    expanded = targetMenuExpanded,
                    onDismissRequest = { targetMenuExpanded = false }
                ) {
                    currentTargets.forEach { target ->
                        DropdownMenuItem(
                            text = { Text(target.title) },
                            onClick = {
                                targetId = target.id
                                date = target.date
                                time = target.time
                                title = "${target.title} reminder"
                                targetMenuExpanded = false
                            }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Reminder title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Message (optional)") },
                modifier = Modifier.fillMaxWidth()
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
                Text("Notification time · $time")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Enable notification")
                Switch(
                    checked = isEnabled,
                    onCheckedChange = { isEnabled = it }
                )
            }
            Button(
                onClick = {
                    selectedTarget?.let { target ->
                        val triggerAt = LocalDate.parse(date)
                            .atTime(LocalTime.parse(time))
                            .atZone(ZoneId.systemDefault())
                            .toInstant()
                            .toEpochMilli()
                        onSave(
                            ReminderDraft(
                                reminderId = initialReminder?.id,
                                targetType = targetType,
                                target = target,
                                title = title,
                                message = message,
                                triggerAtMillis = triggerAt,
                                isEnabled = isEnabled
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedTarget != null && title.isNotBlank()
            ) {
                Text(if (initialReminder == null) "Schedule reminder" else "Save reminder")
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
        val initialTime = LocalTime.parse(time)
        val timePickerState = rememberTimePickerState(
            initialHour = initialTime.hour,
            initialMinute = initialTime.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Notification time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        time = formatScheduleTime(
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

private fun taskReminderTarget(task: TaskEntity) = ReminderTarget(
    id = task.id,
    title = task.title,
    date = task.date,
    time = task.startTime.ifBlank { "09:00" }
)

private fun classReminderTarget(course: CourseEntity): ReminderTarget {
    val now = LocalDateTime.now()
    return ReminderTarget(
        id = course.id,
        title = course.name,
        date = nextClassOccurrenceDate(course.weekday, course.startTime, now).toString(),
        time = course.startTime
    )
}

private fun studyReminderTarget(session: StudySessionEntity): ReminderTarget? {
    if (session.isCompleted) return null
    val sessionDateTime = LocalDate.parse(session.date).atTime(LocalTime.parse(session.startTime))
    if (!sessionDateTime.isAfter(LocalDateTime.now())) return null
    return ReminderTarget(
        id = session.id,
        title = session.subject,
        date = session.date,
        time = session.startTime
    )
}

private fun needsNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED

private fun appNotificationsEnabled(context: Context): Boolean =
    NotificationManagerCompat.from(context).areNotificationsEnabled()
