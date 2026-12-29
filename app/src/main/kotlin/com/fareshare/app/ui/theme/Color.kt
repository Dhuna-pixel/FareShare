package com.fareshare.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// LIGHT: Custom Slate, Aqua, Sage & Deep Teal palette with Navy (#18376E) & Plum (#6E5890) text
val NavyTextLight = Color(0xFF18376E)
val PlumTextLight = Color(0xFF6E5890)
val AquaElementLight = Color(0xFF6BBDC2)
val SageElementLight = Color(0xFF9CBE9A)
val MistElementLight = Color(0xFFA4BAC4)
val PeriwinkleElementLight = Color(0xFF7E91AF)
val DeepTealElementLight = Color(0xFF47838B)

val primaryLight = DeepTealElementLight
val onPrimaryLight = Color(0xFFFFFFFF)
val primaryContainerLight = Color(0xFFE6EFF3)
val onPrimaryContainerLight = NavyTextLight
val secondaryLight = PeriwinkleElementLight
val onSecondaryLight = Color(0xFFFFFFFF)
val secondaryContainerLight = Color(0xFFBBD8B9)
val onSecondaryContainerLight = NavyTextLight
val tertiaryLight = PeriwinkleElementLight
val onTertiaryLight = Color(0xFFFFFFFF)
val tertiaryContainerLight = Color(0xFFDFE6F5)
val onTertiaryContainerLight = NavyTextLight
val backgroundLight = MistElementLight
val onBackgroundLight = NavyTextLight
val surfaceLight = Color(0xFFE6EFF3)
val onSurfaceLight = NavyTextLight
val surfaceVariantLight = Color(0xFFD8E5EB)
val onSurfaceVariantLight = PlumTextLight
val outlineLight = PeriwinkleElementLight
val outlineVariantLight = Color(0xFF88A2AE)
val errorLight = Color(0xFFC4384B)
val errorContainerLight = Color(0xFFFCE1E4)
val onErrorContainerLight = Color(0xFF5A0E19)

// DARK: Botanical Forest & Deep Fjord palette inspired by reference swatches:
// #6C8752 (Moss), #62762D (Fern Olive), #123628 (Deep Pine), #000F12 (Midnight Ink),
// #022135 (Spruce Navy), #042E56 (Fjord Blue), #206477 (Botanical Teal)
val MistLeafTextDark = Color(0xFFD5E5D2)
val SunlitMossTextDark = Color(0xFFA2B982)
val MossOliveElementDark = Color(0xFF6C8752)
val FernOliveElementDark = Color(0xFF62762D)
val DeepPineElementDark = Color(0xFF123628)
val AbyssInkBgDark = Color(0xFF000F12)
val SpruceNavyElementDark = Color(0xFF052438)
val FjordBlueElementDark = Color(0xFF042E56)
val BotanicalTealElementDark = Color(0xFF206477)

val primaryDark = BotanicalTealElementDark
val onPrimaryDark = Color(0xFFECF5EC)
val primaryContainerDark = FjordBlueElementDark
val onPrimaryContainerDark = MistLeafTextDark
val secondaryDark = MossOliveElementDark
val onSecondaryDark = AbyssInkBgDark
val secondaryContainerDark = Color(0xFF3E4E20)
val onSecondaryContainerDark = Color(0xFFE4EEDB)
val tertiaryDark = MossOliveElementDark
val onTertiaryDark = AbyssInkBgDark
val tertiaryContainerDark = DeepPineElementDark
val onTertiaryContainerDark = MistLeafTextDark
val backgroundDark = AbyssInkBgDark
val onBackgroundDark = MistLeafTextDark
val surfaceDark = SpruceNavyElementDark
val onSurfaceDark = MistLeafTextDark
val surfaceVariantDark = Color(0xFF0C3144)
val onSurfaceVariantDark = SunlitMossTextDark
val outlineDark = BotanicalTealElementDark
val outlineVariantDark = DeepPineElementDark
val errorDark = Color(0xFFFF9AA6)
val errorContainerDark = Color(0xFF5C1622)
val onErrorContainerDark = Color(0xFFFFDADF)

@Immutable
data class PersonCardStyle(
  val container: Color,
  val border: Color,
  val pillContainer: Color,
  val avatarBg: Color,
)

@Immutable
data class AccentColors(
  val highlightContainer: Color,
  val onHighlightContainer: Color,
  val mintContainer: Color,
  val onMintContainer: Color,
  val skyContainer: Color,
  val onSkyContainer: Color,
  val cardBorder: Color,
  val accentText: Color,
  val personStyles: List<PersonCardStyle>,
) {
  fun personStyleFor(riderId: Long): PersonCardStyle {
    val index = ((riderId - 1L).coerceAtLeast(0L) % personStyles.size).toInt()
    return personStyles[index]
  }
}

val LightAccentColors = AccentColors(
  highlightContainer = Color(0xFFF3F8FA),
  onHighlightContainer = NavyTextLight,
  mintContainer = Color(0xFFDAEED8),
  onMintContainer = NavyTextLight,
  skyContainer = Color(0xFFDFE6F5),
  onSkyContainer = NavyTextLight,
  cardBorder = PeriwinkleElementLight.copy(alpha = 0.45f),
  accentText = PlumTextLight,
  personStyles = listOf(
    // Person 1 (Light Aqua Card over darker Mist Slate BG)
    PersonCardStyle(
      container = Color(0xFFCAECEF),
      border = DeepTealElementLight,
      pillContainer = Color(0xFFE9F8F9),
      avatarBg = DeepTealElementLight,
    ),
    // Person 2 (Light Sage Mint Card over darker Mist Slate BG)
    PersonCardStyle(
      container = Color(0xFFD6ECD4),
      border = Color(0xFF5A8D58),
      pillContainer = Color(0xFFEDF7EC),
      avatarBg = Color(0xFF4C804A),
    ),
    // Person 3 (Light Periwinkle Lavender Card)
    PersonCardStyle(
      container = Color(0xFFDBE2F2),
      border = PlumTextLight,
      pillContainer = Color(0xFFEEF2FA),
      avatarBg = PlumTextLight,
    ),
    // Person 4 (Light Warm Sand Card)
    PersonCardStyle(
      container = Color(0xFFF1E4D3),
      border = Color(0xFFA6794B),
      pillContainer = Color(0xFFFAF4EC),
      avatarBg = Color(0xFF9C6E3F),
    ),
    // Person 5 (Light Soft Rose Card)
    PersonCardStyle(
      container = Color(0xFFEEDAE6),
      border = Color(0xFF965B7E),
      pillContainer = Color(0xFFF9EFF5),
      avatarBg = Color(0xFF8C5174),
    ),
    // Person 6 (Light Sky Ice Card)
    PersonCardStyle(
      container = Color(0xFFD6E8F3),
      border = PeriwinkleElementLight,
      pillContainer = Color(0xFFECF5FA),
      avatarBg = Color(0xFF4B6E87),
    ),
  ),
)

val DarkAccentColors = AccentColors(
  highlightContainer = DeepPineElementDark,
  onHighlightContainer = MistLeafTextDark,
  mintContainer = Color(0xFF174534),
  onMintContainer = MistLeafTextDark,
  skyContainer = Color(0xFF144658),
  onSkyContainer = MistLeafTextDark,
  cardBorder = BotanicalTealElementDark,
  accentText = SunlitMossTextDark,
  personStyles = listOf(
    // Person 1 (Botanical Teal #206477)
    PersonCardStyle(
      container = Color(0xFF0A3342),
      border = BotanicalTealElementDark,
      pillContainer = Color(0xFF154E61),
      avatarBg = BotanicalTealElementDark,
    ),
    // Person 2 (Sage Moss Olive #6C8752)
    PersonCardStyle(
      container = Color(0xFF183623),
      border = MossOliveElementDark,
      pillContainer = Color(0xFF285035),
      avatarBg = MossOliveElementDark,
    ),
    // Person 3 (Fjord Prussian Blue #042E56)
    PersonCardStyle(
      container = Color(0xFF072E54),
      border = Color(0xFF2D6DA8),
      pillContainer = Color(0xFF0F4578),
      avatarBg = Color(0xFF29669E),
    ),
    // Person 4 (Warm Fern Olive #62762D)
    PersonCardStyle(
      container = Color(0xFF243014),
      border = FernOliveElementDark,
      pillContainer = Color(0xFF3A4C20),
      avatarBg = FernOliveElementDark,
    ),
    // Person 5 (Deep Pine Emerald #123628)
    PersonCardStyle(
      container = DeepPineElementDark,
      border = Color(0xFF338A6A),
      pillContainer = Color(0xFF1C5440),
      avatarBg = Color(0xFF2B7A5E),
    ),
    // Person 6 (Deep Cypress Slate)
    PersonCardStyle(
      container = Color(0xFF102A38),
      border = Color(0xFF4C8094),
      pillContainer = Color(0xFF1B4357),
      avatarBg = Color(0xFF3C6E80),
    ),
  ),
)

val LocalAccentColors = staticCompositionLocalOf { LightAccentColors }
