package com.nlevel.studentplanner

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nlevel.studentplanner.core.network.SupabaseManager
import com.nlevel.studentplanner.core.ui.NLevelApp
import com.nlevel.studentplanner.ui.theme.NLevelTheme
import io.github.jan.supabase.auth.handleDeeplinks

/**
 * Single-activity host for the NLevel Compose application.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SupabaseManager.client.handleDeeplinks(intent)
        setContent {
            NLevelTheme {
                NLevelApp()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        SupabaseManager.client.handleDeeplinks(intent)
    }
}
