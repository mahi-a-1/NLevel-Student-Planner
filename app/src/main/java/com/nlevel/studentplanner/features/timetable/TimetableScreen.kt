package com.nlevel.studentplanner.features.timetable

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nlevel.studentplanner.core.ui.components.FeaturePlaceholder

/**
 * Weekly timetable and course management screen.
 */
@Composable
fun TimetableScreen(
    modifier: Modifier = Modifier
) {
    FeaturePlaceholder(
        title = "Timetable",
        subtitle = "Weekly classes & course directory",
        icon = Icons.Rounded.Schedule,
        highlights = listOf(
            "Course management with color tags and rooms",
            "Day selector and chronological class cards",
            "Time-slot overlap validation",
            "Today's active class indicator"
        ),
        modifier = modifier
    )
}
