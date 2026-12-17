package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class MathAccentColors(
  val addition: Color,
  val additionContainer: Color,
  val subtraction: Color,
  val subtractionContainer: Color,
  val multiplication: Color,
  val multiplicationContainer: Color,
  val division: Color,
  val divisionContainer: Color,
  val streak: Color,
  val star: Color,
  val hairline: Color,
  val subtleSurface: Color,
)

private val LightAccentColors = MathAccentColors(
  addition = AdditionEmerald,
  additionContainer = AdditionTintLight,
  subtraction = SubtractionCoral,
  subtractionContainer = SubtractionTintLight,
  multiplication = MultiplicationViolet,
  multiplicationContainer = MultiplicationTintLight,
  division = DivisionAmber,
  divisionContainer = DivisionTintLight,
  streak = StreakFlame,
  star = StarGold,
  hairline = HairlineSand,
  subtleSurface = SoftSand,
)

private val DarkAccentColors = MathAccentColors(
  addition = AdditionEmerald,
  additionContainer = AdditionTintDark,
  subtraction = SubtractionCoral,
  subtractionContainer = SubtractionTintDark,
  multiplication = Color(0xFFA78BFA),
  multiplicationContainer = MultiplicationTintDark,
  division = DivisionAmber,
  divisionContainer = DivisionTintDark,
  streak = StreakFlame,
  star = StarGold,
  hairline = NightHairline,
  subtleSurface = NightElevated,
)

val LocalMathAccents = staticCompositionLocalOf { LightAccentColors }

private val LightColorScheme = lightColorScheme(
  primary = ElectricCobalt,
  onPrimary = Color.White,
  primaryContainer = CobaltContainerLight,
  onPrimaryContainer = Color(0xFF0A2472),
  secondary = AdditionEmerald,
  onSecondary = Color.White,
  secondaryContainer = AdditionTintLight,
  onSecondaryContainer = Color(0xFF064E3B),
  tertiary = SubtractionCoral,
  onTertiary = Color.White,
  tertiaryContainer = SubtractionTintLight,
  onTertiaryContainer = Color(0xFF7C1D09),
  background = CreamCanvas,
  onBackground = DeepInk,
  surface = PaperWhite,
  onSurface = DeepInk,
  surfaceVariant = SoftSand,
  onSurfaceVariant = MutedSlate,
  outline = HairlineSand,
  error = ErrorRed,
  onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
  primary = Color(0xFF6B8BFF),
  onPrimary = Color(0xFF0A1642),
  primaryContainer = CobaltContainerDark,
  onPrimaryContainer = Color(0xFFDDE5FF),
  secondary = AdditionEmerald,
  onSecondary = Color(0xFF022C22),
  secondaryContainer = AdditionTintDark,
  onSecondaryContainer = Color(0xFFA7F3D0),
  tertiary = Color(0xFFFF8364),
  onTertiary = Color(0xFF420D02),
  tertiaryContainer = SubtractionTintDark,
  onTertiaryContainer = Color(0xFFFFDAD0),
  background = NightSlate,
  onBackground = NightInk,
  surface = NightCard,
  onSurface = NightInk,
  surfaceVariant = NightElevated,
  onSurfaceVariant = NightMuted,
  outline = NightHairline,
  error = Color(0xFFFF6B6B),
  onError = Color(0xFF450A0A),
)

private val MathSparkShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun MathSparkTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val accents = if (darkTheme) DarkAccentColors else LightAccentColors

  CompositionLocalProvider(LocalMathAccents provides accents) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = MathSparkTypography,
      shapes = MathSparkShapes,
      content = content,
    )
  }
}
