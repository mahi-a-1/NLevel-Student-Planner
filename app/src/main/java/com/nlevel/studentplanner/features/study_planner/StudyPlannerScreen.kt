
package com.nlevel.studentplanner.features.study_planner

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nlevel.studentplanner.core.ui.components.FeaturePlaceholder

/**
 * Study session scheduler and Pomodoro / Focus timer screen.
 */
@Composable
fun StudyPlannerScreen(
    modifier: Modifier = Modifier
) {
    FeaturePlaceholder(
        title = "Study Planner",
        subtitle = "Scheduled study blocks & focus timer",
        icon = Icons.AutoMirrored.Rounded.MenuBook,
        highlights = listOf(
            "Plan study blocks linked to courses or tasks",
            "Interactive Focus / Pomodoro timer",
            "Automatic logging of completed study minutes"
        ),
        modifier = modifier
    )
}
