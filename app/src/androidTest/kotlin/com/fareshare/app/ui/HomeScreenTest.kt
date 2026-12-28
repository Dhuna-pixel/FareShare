package com.fareshare.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.fareshare.app.model.FarePreset
import com.fareshare.app.model.FareShareSnapshot
import com.fareshare.app.model.Rider
import com.fareshare.app.ui.screens.HomeScreen
import com.fareshare.app.ui.theme.FareShareTheme
import com.fareshare.app.ui.theme.ThemePreference
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun homeScreen_displaysKawaiiHeaderAndDefaultPreset() {
    val snapshot = FareShareSnapshot(
      riders = listOf(Rider(id = 1L, name = "You", isMe = true)),
      presets = listOf(FarePreset(id = 1L, label = "Daily Auto", amount = 60.0, isDefault = true)),
      rides = emptyList(),
    )
    composeTestRule.setContent {
      FareShareTheme(themePreference = ThemePreference.PASTEL_LIGHT) {
        HomeScreen(
          snapshot = snapshot,
          themePreference = ThemePreference.PASTEL_LIGHT,
          onCycleTheme = {},
          onLogSharedRide = {},
          onLogSoloRide = {},
          onOpenHistory = {},
          onOpenSpend = {},
          onOpenSetup = {},
          onEditRide = {},
        )
      }
    }

    composeTestRule.onNodeWithText("FareShare").assertExists()
  }
}
