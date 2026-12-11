package com.nlevel.studentplanner.features.rate_us

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Star
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nlevel.studentplanner.core.ui.components.FeaturePlaceholder

/**
 * Rate Us screen for user rating and feedback.
 */
@Composable
fun RateUsScreen(
    modifier: Modifier = Modifier
) {
    FeaturePlaceholder(
        title = "Rate Us",
        subtitle = "Share your feedback and rate NLEVEL Student Planner",
        icon = Icons.Outlined.Star,
        highlights = listOf(
            "Rate NLEVEL on the Google Play Store",
            "Send direct feedback to the development team",
            "Help us improve your study planning experience"
        ),
        modifier = modifier
    )
}
