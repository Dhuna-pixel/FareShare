package com.fareshare.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.fareshare.app.ui.FareShareApp
import com.fareshare.app.ui.theme.FareShareTheme
import com.fareshare.app.ui.theme.ThemePreference

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val prefs = getSharedPreferences("fareshare_ui_prefs", Context.MODE_PRIVATE)
    val savedTheme = prefs.getString("theme_pref", null)
    val initialTheme = if (savedTheme == ThemePreference.STARRY_DARK.name) {
      ThemePreference.STARRY_DARK
    } else {
      ThemePreference.PASTEL_LIGHT
    }

    enableEdgeToEdge()
    setContent {
      var themePreference by remember { mutableStateOf(initialTheme) }

      FareShareTheme(themePreference = themePreference) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          FareShareApp(
            themePreference = themePreference,
            onCycleTheme = {
              val next = if (themePreference == ThemePreference.PASTEL_LIGHT) {
                ThemePreference.STARRY_DARK
              } else {
                ThemePreference.PASTEL_LIGHT
              }
              themePreference = next
              prefs.edit().putString("theme_pref", next.name).apply()
            },
          )
        }
      }
    }
  }
}
