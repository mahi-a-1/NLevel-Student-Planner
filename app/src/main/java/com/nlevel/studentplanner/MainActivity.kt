package com.nlevel.studentplanner

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.nlevel.studentplanner.core.network.SupabaseManager
import com.nlevel.studentplanner.core.ui.NLevelApp
import com.nlevel.studentplanner.ui.theme.NLevelTheme
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

/**
 * Single-activity host for the NLevel Compose application.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDeepLink(intent)
        setContent {
            NLevelTheme {
                NLevelApp()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLink(intent)
    }

    private fun handleDeepLink(intent: Intent?) {
        intent?.data?.let { uri ->
            lifecycleScope.launch {
                try {
                    val code = uri.getQueryParameter("code")
                    if (code != null) {
                        SupabaseManager.client.auth.exchangeCodeForSession(code)
                    }
                } catch (_: Exception) {
                    // Handle deep link error gracefully
                }
            }
        }
    }
}
