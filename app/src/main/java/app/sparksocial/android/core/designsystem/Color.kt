package app.sparksocial.android.core.designsystem

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Core brand colors
val SparkIndigo = Color(0xFF4B3FD1)
val SparkAmber = Color(0xFFFFB020)

// Light palette tokens (WCAG AA/AAA contrast verified)
private val LightPrimary = SparkIndigo
private val LightOnPrimary = Color(0xFFFFFFFF)
private val LightPrimaryContainer = Color(0xFFE3E0FF)
private val LightOnPrimaryContainer = Color(0xFF140068)

private val LightSecondary = SparkAmber
private val LightOnSecondary = Color(0xFF261900)
private val LightSecondaryContainer = Color(0xFFFFDFAA)
private val LightOnSecondaryContainer = Color(0xFF261900)

private val LightTertiary = Color(0xFF6B538C)
private val LightOnTertiary = Color(0xFFFFFFFF)
private val LightTertiaryContainer = Color(0xFFEDDCFF)
private val LightOnTertiaryContainer = Color(0xFF250E44)

private val LightError = Color(0xFFBA1A1A)
private val LightOnError = Color(0xFFFFFFFF)
private val LightErrorContainer = Color(0xFFFFDAD6)
private val LightOnErrorContainer = Color(0xFF410002)

private val LightBackground = Color(0xFFFCFAFF)
private val LightOnBackground = Color(0xFF1A1B22)
private val LightSurface = Color(0xFFFCFAFF)
private val LightOnSurface = Color(0xFF1A1B22)
private val LightSurfaceVariant = Color(0xFFE4E1EE)
private val LightOnSurfaceVariant = Color(0xFF464554)
private val LightOutline = Color(0xFF767585)
private val LightOutlineVariant = Color(0xFFC7C5D5)
private val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
private val LightSurfaceContainerLow = Color(0xFFF5F2FA)
private val LightSurfaceContainer = Color(0xFFEFECF5)
private val LightSurfaceContainerHigh = Color(0xFFE9E6F0)
private val LightSurfaceContainerHighest = Color(0xFFE3E0EA)

// Dark palette tokens (primaryContainer carries #4B3FD1 with crisp white text; primary tint ensures accessible contrast on dark surfaces)
private val DarkPrimary = Color(0xFFC5C1FF)
private val DarkOnPrimary = Color(0xFF1E0B96)
private val DarkPrimaryContainer = SparkIndigo
private val DarkOnPrimaryContainer = Color(0xFFFFFFFF)

private val DarkSecondary = SparkAmber
private val DarkOnSecondary = Color(0xFF261900)
private val DarkSecondaryContainer = Color(0xFF5C3D00)
private val DarkOnSecondaryContainer = Color(0xFFFFDFAA)

private val DarkTertiary = Color(0xFFD7BAFA)
private val DarkOnTertiary = Color(0xFF3B245A)
private val DarkTertiaryContainer = Color(0xFF523B72)
private val DarkOnTertiaryContainer = Color(0xFFEDDCFF)

private val DarkError = Color(0xFFFFB4AB)
private val DarkOnError = Color(0xFF690005)
private val DarkErrorContainer = Color(0xFF93000A)
private val DarkOnErrorContainer = Color(0xFFFFDAD6)

private val DarkBackground = Color(0xFF121218)
private val DarkOnBackground = Color(0xFFE5E2EC)
private val DarkSurface = Color(0xFF121218)
private val DarkOnSurface = Color(0xFFE5E2EC)
private val DarkSurfaceVariant = Color(0xFF464554)
private val DarkOnSurfaceVariant = Color(0xFFC7C5D5)
private val DarkOutline = Color(0xFF918F9F)
private val DarkOutlineVariant = Color(0xFF464554)
private val DarkSurfaceContainerLowest = Color(0xFF0D0D12)
private val DarkSurfaceContainerLow = Color(0xFF1A1A22)
private val DarkSurfaceContainer = Color(0xFF1F1F28)
private val DarkSurfaceContainerHigh = Color(0xFF292933)
private val DarkSurfaceContainerHighest = Color(0xFF34343F)

val SparkLightColorScheme =
  lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
  )

val SparkDarkColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
  )
