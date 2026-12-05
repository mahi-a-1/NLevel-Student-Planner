package com.nlevel.studentplanner.features.statistics

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nlevel.studentplanner.core.ui.components.FeaturePlaceholder

/**
 * Academic analytics and study consistency charts screen.
 */
@Composable
fun StatisticsScreen(
    modifier: Modifier = Modifier
) {
    FeaturePlaceholder(
        title = "Statistics",
        subtitle = "Study analytics, streaks & completion rate",
        icon = Icons.Rounded.BarChart,
        highlights = listOf(
            "Weekly and monthly study hour bar charts",
            "Study minutes breakdown per course",
            "Task completion rate and study streak"
        ),
        modifier = modifier
    )
}
