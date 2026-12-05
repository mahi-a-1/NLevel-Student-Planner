package com.nlevel.studentplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nlevel.studentplanner.core.ui.NLevelApp
import com.nlevel.studentplanner.ui.theme.NLevelTheme

/**
 * Single-activity host for the NLevel Compose application.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NLevelTheme {
                NLevelApp()
            }
        }
    }
}
