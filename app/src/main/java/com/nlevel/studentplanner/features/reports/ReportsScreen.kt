package com.nlevel.studentplanner.features.reports

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nlevel.studentplanner.core.ui.components.FeaturePlaceholder

/**
 * Academic performance reports and exported summaries screen.
 */
@Composable
fun ReportsScreen(
    modifier: Modifier = Modifier
) {
    FeaturePlaceholder(
        title = "My Reports",
        subtitle = "Performance summaries & exported study reports",
        icon = Icons.Outlined.Assessment,
        highlights = listOf(
            "Exportable PDF/CSV academic performance reports",
            "Detailed subject grade and progress tracking",
            "Term and semester study breakdown summaries"
        ),
        modifier = modifier
    )
}
