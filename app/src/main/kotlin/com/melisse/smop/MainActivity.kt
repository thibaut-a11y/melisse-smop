package com.melisse.smop

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.melisse.smop.notifications.DailyReminderScheduler
import com.melisse.smop.ui.MelisseApp
import com.melisse.smop.ui.MelisseTab
import com.melisse.smop.ui.MelisseViewModel
import com.melisse.smop.ui.theme.MelisseTheme

class MainActivity : ComponentActivity() {
  private var requestedTab by mutableStateOf<MelisseTab?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    requestedTab = extractRequestedTab(intent)
    enableEdgeToEdge()
    setContent {
      val viewModel: MelisseViewModel = viewModel()
      val settings by viewModel.settings.collectAsStateWithLifecycle()
      MelisseTheme(
        palette = settings.palette,
        themeMode = settings.themeMode,
        customSeedArgb = settings.customSeedArgb
      ) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          MelisseApp(
            viewModel = viewModel,
            requestedTab = requestedTab,
            onConsumeRequestedTab = { requestedTab = null }
          )
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    requestedTab = extractRequestedTab(intent)
  }

  private fun extractRequestedTab(intent: Intent?): MelisseTab? {
    val raw = intent?.getStringExtra(DailyReminderScheduler.EXTRA_OPEN_TAB) ?: return null
    return runCatching { MelisseTab.valueOf(raw) }.getOrNull()
  }
}
