package com.nlevel.studentplanner.features.calendar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nlevel.studentplanner.core.ui.components.FeaturePlaceholder

/**
 * Unified academic calendar combining classes, deadlines, and study blocks.
 */
@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier
) {
    FeaturePlaceholder(
        title = "Calendar",
        subtitle = "Unified classes, tasks & study agenda",
        icon = Icons.Rounded.CalendarMonth,
        highlights = listOf(
            "Monthly & weekly view with event indicators",
            "Merged daily agenda timeline",
            "Quick-add action pre-filled for selected date"
        ),
        modifier = modifier
    )
}
