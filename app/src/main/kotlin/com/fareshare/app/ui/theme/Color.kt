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

// DARK: Custom Royal Blue, Cobalt, Ocean Cyan, Abyss Teal & Indigo palette with Seafoam (#B5D4C8) & Champagne (#AEA989) text
val SeafoamTextDark = Color(0xFFB5D4C8)
val ChampagneTextDark = Color(0xFFAEA989)
val CyanElementDark = Color(0xFF2C7B91)
val DeepRoyalElementDark = Color(0xFF082674)
val BrightCobaltElementDark = Color(0xFF3365CA)
val AbyssTealElementDark = Color(0xFF0F4456)
val RoyalIndigoElementDark = Color(0xFF463181)

val primaryDark = BrightCobaltElementDark
val onPrimaryDark = SeafoamTextDark
val primaryContainerDark = Color(0xFF0C317A)
val onPrimaryContainerDark = SeafoamTextDark
val secondaryDark = CyanElementDark
val onSecondaryDark = SeafoamTextDark
val secondaryContainerDark = RoyalIndigoElementDark
val onSecondaryContainerDark = SeafoamTextDark
val tertiaryDark = CyanElementDark
val onTertiaryDark = SeafoamTextDark
val tertiaryContainerDark = AbyssTealElementDark
val onTertiaryContainerDark = SeafoamTextDark
val backgroundDark = Color(0xFF041238)
val onBackgroundDark = SeafoamTextDark
val surfaceDark = DeepRoyalElementDark
val onSurfaceDark = SeafoamTextDark
val surfaceVariantDark = Color(0xFF0D3082)
val onSurfaceVariantDark = ChampagneTextDark
val outlineDark = CyanElementDark
val outlineVariantDark = AbyssTealElementDark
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
  highlightContainer = AbyssTealElementDark,
  onHighlightContainer = SeafoamTextDark,
  mintContainer = Color(0xFF124E63),
  onMintContainer = SeafoamTextDark,
  skyContainer = Color(0xFF4C368C),
  onSkyContainer = SeafoamTextDark,
  cardBorder = CyanElementDark,
  accentText = ChampagneTextDark,
  personStyles = listOf(
    // Person 1 (Lifted Royal Cobalt Card over darker Midnight BG)
    PersonCardStyle(
      container = Color(0xFF0E328A),
      border = BrightCobaltElementDark,
      pillContainer = Color(0xFF1B48B2),
      avatarBg = BrightCobaltElementDark,
    ),
    // Person 2 (Lifted Abyss Ocean Teal Card over darker Midnight BG)
    PersonCardStyle(
      container = AbyssTealElementDark,
      border = CyanElementDark,
      pillContainer = Color(0xFF185D75),
      avatarBg = CyanElementDark,
    ),
    // Person 3 (Lifted Royal Indigo Card)
    PersonCardStyle(
      container = RoyalIndigoElementDark,
      border = Color(0xFF846AD4),
      pillContainer = Color(0xFF5B41A3),
      avatarBg = Color(0xFF684EB8),
    ),
    // Person 4 (Lifted Deep Emerald Card)
    PersonCardStyle(
      container = Color(0xFF0E423A),
      border = Color(0xFF369E7E),
      pillContainer = Color(0xFF175E53),
      avatarBg = Color(0xFF257A5F),
    ),
    // Person 5 (Lifted Deep Berry Card)
    PersonCardStyle(
      container = Color(0xFF472054),
      border = Color(0xFFA864B8),
      pillContainer = Color(0xFF612D73),
      avatarBg = Color(0xFF874594),
    ),
    // Person 6 (Lifted Steel Blue Card)
    PersonCardStyle(
      container = Color(0xFF163661),
      border = Color(0xFF5E8BC7),
      pillContainer = Color(0xFF224E8A),
      avatarBg = Color(0xFF476FA3),
    ),
  ),
)

val LocalAccentColors = staticCompositionLocalOf { LightAccentColors }
