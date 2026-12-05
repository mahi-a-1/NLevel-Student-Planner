package com.nlevel.studentplanner.features.reminders

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nlevel.studentplanner.core.ui.components.FeaturePlaceholder

/**
 * Notification rules and upcoming reminders management screen.
 */
@Composable
fun RemindersScreen(
    modifier: Modifier = Modifier
) {
    FeaturePlaceholder(
        title = "Reminders",
        subtitle = "Class, deadline & study alerts",
        icon = Icons.Rounded.Notifications,
        highlights = listOf(
            "Task deadline lead-time reminders",
            "Upcoming class and study block notifications",
            "Notification permission and channel controls"
        ),
        modifier = modifier
    )
}
