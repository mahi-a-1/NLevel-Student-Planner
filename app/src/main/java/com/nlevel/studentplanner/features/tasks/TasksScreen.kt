package com.nlevel.studentplanner.features.tasks

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nlevel.studentplanner.core.ui.components.FeaturePlaceholder

/**
 * Assignments, exams, and personal study tasks screen.
 */
@Composable
fun TasksScreen(
    modifier: Modifier = Modifier
) {
    FeaturePlaceholder(
        title = "Tasks",
        subtitle = "Assignments, deadlines & priorities",
        icon = Icons.Rounded.TaskAlt,
        highlights = listOf(
            "Filter by All, Upcoming, Completed, or Overdue",
            "Course tags and priority badges",
            "Search bar and quick completion toggle",
            "Delete with Undo snackbar"
        ),
        modifier = modifier
    )
}
