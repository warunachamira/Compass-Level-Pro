package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.ui.theme.MyApplicationTheme

import android.view.WindowManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.navigation.AppNavigation
import com.example.ui.provideFactory
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.settings.SettingsViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val app = applicationContext as CompassLevelApp
      val settingsViewModel: SettingsViewModel = viewModel(factory = provideFactory(app))
      val keepScreenOn = settingsViewModel.keepScreenOn.collectAsStateWithLifecycle()
      val themeMode = settingsViewModel.themeMode.collectAsStateWithLifecycle()
      
      if (keepScreenOn.value) {
          window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      } else {
          window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      }

      val darkTheme = when (themeMode.value) {
          1 -> false
          2 -> true
          else -> isSystemInDarkTheme()
      }

      MyApplicationTheme(darkTheme = darkTheme) {
        AppNavigation()
      }
    }
  }
}
