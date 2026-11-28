package com.melisse.smop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.melisse.smop.ui.MelisseApp
import com.melisse.smop.ui.MelisseViewModel
import com.melisse.smop.ui.theme.MelisseTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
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
          MelisseApp(viewModel = viewModel)
        }
      }
    }
  }
}
