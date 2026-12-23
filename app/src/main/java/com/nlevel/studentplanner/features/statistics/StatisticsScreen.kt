package com.nlevel.studentplanner.features.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nlevel.studentplanner.core.database.AcademicEventEntity
import com.nlevel.studentplanner.core.database.CourseEntity
import com.nlevel.studentplanner.core.database.StudySessionEntity
import com.nlevel.studentplanner.core.database.TaskEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun StatisticsScreen(
    tasks: List<TaskEntity>,
    courses: List<CourseEntity>,
    events: List<AcademicEventEntity>,
    sessions: List<StudySessionEntity>,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val statistics = remember(tasks, courses, events, sessions, today) {
        calculateAcademicStatistics(tasks, courses, events, sessions, today)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 20.dp)) {
                Text(
                    text = "Academic statistics",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = today.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Task progress", style = MaterialTheme.typography.titleLarge)
                TaskPeriodCard("Today", statistics.dailyTasks)
                TaskPeriodCard("This week", statistics.weeklyTasks)
                TaskPeriodCard("This month", statistics.monthlyTasks)
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Study time", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = formatStudyTime(statistics.totalCompletedStudyMinutes),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Completed sessions",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Productivity · last 7 days", style = MaterialTheme.typography.titleLarge)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChartLegend()
                        StackedTaskChart(statistics.productivityDays)
                        DayLabels(statistics.productivityDays.map { it.date })
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Completed study minutes", style = MaterialTheme.typography.titleSmall)
                        StudyTimeChart(statistics.productivityDays)
                        DayLabels(statistics.productivityDays.map { it.date })
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Subject progress", style = MaterialTheme.typography.titleLarge)
                if (statistics.subjectProgress.isEmpty()) {
                    Text(
                        "Add study sessions to see progress by subject.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    statistics.subjectProgress.forEach { subject ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(subject.subject, style = MaterialTheme.typography.titleMedium)
                                    Text("${subject.completionPercentage}%")
                                }
                                LinearProgressIndicator(
                                    progress = { subject.completionPercentage / 100f },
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
        }

        item {
            Text("Academic activity history", style = MaterialTheme.typography.titleLarge)
        }
        if (statistics.history.isEmpty()) {
            item {
                Text(
                    "No academic activity recorded in the last 30 days.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(statistics.history, key = { it.date.toString() }) { activity ->
                HistoryRow(activity)
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun TaskPeriodCard(label: String, stats: TaskPeriodStatistics) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Text("${stats.completionPercentage}%")
            }
            LinearProgressIndicator(
                progress = { stats.completionPercentage / 100f },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "${stats.completed} completed · ${stats.pending} pending · ${stats.total} total",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ChartLegend() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        LegendItem(MaterialTheme.colorScheme.primary, "Completed tasks")
        LegendItem(MaterialTheme.colorScheme.secondaryContainer, "Pending tasks")
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.Canvas(
            modifier = Modifier
                .size(10.dp)
                .semantics { contentDescription = label }
        ) {
            drawCircle(color = color)
        }
        Text(
            text = label,
            modifier = Modifier.padding(start = 6.dp),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun StackedTaskChart(days: List<AcademicDayActivity>) {
    val completedColor = MaterialTheme.colorScheme.primary
    val pendingColor = MaterialTheme.colorScheme.secondaryContainer
    val label = days.joinToString { "${it.date}: ${it.completedTaskCount} completed, ${it.taskCount - it.completedTaskCount} pending" }
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .semantics { contentDescription = "Task completion chart. $label" }
    ) {
        val baseline = size.height - 4.dp.toPx()
        val graphHeight = baseline
        val maximum = maxOf(1, days.maxOfOrNull { it.taskCount } ?: 0)
        val slotWidth = size.width / days.size.coerceAtLeast(1)
        val barWidth = slotWidth * 0.46f
        drawLine(
            color = pendingColor,
            start = Offset(0f, baseline),
            end = Offset(size.width, baseline),
            strokeWidth = 1.dp.toPx()
        )
        days.forEachIndexed { index, day ->
            val x = index * slotWidth + (slotWidth - barWidth) / 2f
            val completedHeight = graphHeight * day.completedTaskCount / maximum
            val pendingHeight = graphHeight * (day.taskCount - day.completedTaskCount) / maximum
            if (completedHeight > 0f) {
                drawRect(
                    color = completedColor,
                    topLeft = Offset(x, baseline - completedHeight),
                    size = Size(barWidth, completedHeight)
                )
            }
            if (pendingHeight > 0f) {
                drawRect(
                    color = pendingColor,
                    topLeft = Offset(x, baseline - completedHeight - pendingHeight),
                    size = Size(barWidth, pendingHeight)
                )
            }
        }
    }
}

@Composable
private fun StudyTimeChart(days: List<AcademicDayActivity>) {
    val barColor = MaterialTheme.colorScheme.tertiary
    val baselineColor = MaterialTheme.colorScheme.outlineVariant
    val description = days.joinToString { "${it.date}: ${it.completedStudyMinutes} minutes" }
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .semantics { contentDescription = "Study time chart. $description" }
    ) {
        val baseline = size.height - 4.dp.toPx()
        val graphHeight = baseline
        val maximum = maxOf(1, days.maxOfOrNull { it.completedStudyMinutes } ?: 0)
        val slotWidth = size.width / days.size.coerceAtLeast(1)
        val barWidth = slotWidth * 0.46f
        drawLine(
            color = baselineColor,
            start = Offset(0f, baseline),
            end = Offset(size.width, baseline),
            strokeWidth = 1.dp.toPx()
        )
        days.forEachIndexed { index, day ->
            val barHeight = graphHeight * day.completedStudyMinutes / maximum
            if (barHeight > 0f) {
                drawRect(
                    color = barColor,
                    topLeft = Offset(
                        index * slotWidth + (slotWidth - barWidth) / 2f,
                        baseline - barHeight
                    ),
                    size = Size(barWidth, barHeight)
                )
            }
        }
    }
}

@Composable
private fun DayLabels(dates: List<LocalDate>) {
    Row(modifier = Modifier.fillMaxWidth()) {
        dates.forEach { date ->
            Text(
                text = date.format(DateTimeFormatter.ofPattern("EE", Locale.getDefault())),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun HistoryRow(activity: AcademicDayActivity) {
    val description = listOfNotNull(
        activity.taskCount.takeIf { it > 0 }?.let {
            "$it tasks (${activity.completedTaskCount} completed)"
        },
        activity.studySessionCount.takeIf { it > 0 }?.let {
            "$it study sessions (${activity.completedStudyMinutes} min completed)"
        },
        activity.classCount.takeIf { it > 0 }?.let { "$it classes" },
        activity.eventCount.takeIf { it > 0 }?.let { "$it events" }
    ).joinToString(" · ")

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                activity.date.format(
                    DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())
                ),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = description,
                modifier = Modifier.padding(start = 12.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatStudyTime(minutes: Int): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return when {
        hours == 0 -> "$remainingMinutes min"
        remainingMinutes == 0 -> "$hours hr"
        else -> "$hours hr $remainingMinutes min"
    }
}
