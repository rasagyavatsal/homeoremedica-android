package io.github.rasagyavatsal.homeoremedica.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.platform.LocalContext
import io.github.rasagyavatsal.homeoremedica.R

// The web app's design tokens (src/web/tokens.css): primitives, then the semantic roles that the
// light and dark themes remap. Components read only the roles.

/** The primitives: raw colour ramps that only the palettes below use. */
private object Primitives {
    // Paper: warm neutrals, light to dark.
    val paper0 = Color(0xFFFFFFFF)
    val paper50 = Color(0xFFFBFAF6)
    val paper100 = Color(0xFFF7F5F0)
    val paper150 = Color(0xFFF0EDE5)
    val paper200 = Color(0xFFE7E3D8)
    val paper300 = Color(0xFFD6D1C3)
    val paper400 = Color(0xFFAAA496)
    val paper500 = Color(0xFF8A8577)
    val paper600 = Color(0xFF66625A)
    val paper700 = Color(0xFF46433D)
    val paper800 = Color(0xFF2C2A26)
    val paper850 = Color(0xFF22211E)
    val paper900 = Color(0xFF1A1A17)
    val paper950 = Color(0xFF141412)

    // Herb: the brand green.
    val herb50 = Color(0xFFEEF4EF)
    val herb100 = Color(0xFFDDE9DF)
    val herb200 = Color(0xFFBCD4C1)
    val herb300 = Color(0xFF92B99C)
    val herb600 = Color(0xFF3D6B4F)
    val herb700 = Color(0xFF30553F)
    val herb800 = Color(0xFF243F2F)
    val herb900 = Color(0xFF1A2D22)

    // Rust: errors and destructive actions.
    val rust100 = Color(0xFFF6E2DD)
    val rust300 = Color(0xFFE6A194)
    val rust500 = Color(0xFFB4493A)
    val rust600 = Color(0xFF9B3A2D)
    val rust900 = Color(0xFF3A1D18)
}

@Immutable
data class Palette(
    val canvas: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val surfaceSunken: Color,
    val surfaceHover: Color,
    val surfaceRaisedHover: Color,
    val surfaceSelected: Color,
    val text: Color,
    val textMuted: Color,
    val textSubtle: Color,
    val textOnAccent: Color,
    val border: Color,
    val borderStrong: Color,
    val accent: Color,
    val accentHover: Color,
    val accentText: Color,
    val accentSoft: Color,
    val accentSoftHover: Color,
    val accentBorder: Color,
    val danger: Color,
    val dangerHover: Color,
    val dangerSoft: Color,
    val scrim: Color,
    val shadow: Color,
    val dark: Boolean,
)

val LightPalette = with(Primitives) {
    Palette(
        canvas = paper100,
        surface = paper50,
        surfaceRaised = paper0,
        surfaceSunken = paper150,
        surfaceHover = paper150,
        surfaceRaisedHover = paper150,
        surfaceSelected = paper200,
        text = paper900,
        textMuted = paper600,
        textSubtle = paper500,
        textOnAccent = paper0,
        border = paper200,
        borderStrong = paper300,
        accent = herb600,
        accentHover = herb700,
        accentText = herb700,
        accentSoft = herb50,
        accentSoftHover = herb100,
        accentBorder = herb200,
        danger = rust600,
        dangerHover = rust500,
        dangerSoft = rust100,
        scrim = Color(20, 20, 18).copy(alpha = 0.32f),
        shadow = Color(30, 28, 24).copy(alpha = 0.18f),
        dark = false,
    )
}

val DarkPalette = with(Primitives) {
    Palette(
        canvas = paper950,
        surface = paper900,
        surfaceRaised = paper850,
        surfaceSunken = paper950,
        surfaceHover = paper850,
        surfaceRaisedHover = paper800,
        surfaceSelected = paper800,
        text = paper100,
        textMuted = paper400,
        textSubtle = paper500,
        textOnAccent = paper950,
        border = paper800,
        borderStrong = paper700,
        accent = herb300,
        accentHover = herb200,
        accentText = herb300,
        accentSoft = herb900,
        accentSoftHover = herb800,
        accentBorder = herb800,
        danger = rust300,
        dangerHover = rust100,
        dangerSoft = rust900,
        scrim = Color.Black.copy(alpha = 0.55f),
        shadow = Color.Black.copy(alpha = 0.55f),
        dark = true,
    )
}

/** The web app's font stacks resolve to these system faces on Android; answers read in the sans face too. */
object Fonts {
    val sans: FontFamily = FontFamily.SansSerif
    val mono: FontFamily = FontFamily.Monospace
    /** The wordmark's face only: the web app's `--font-brand`. */
    val brand: FontFamily = FontFamily(Font(R.font.instrument_serif), Font(R.font.instrument_serif_italic, style = FontStyle.Italic))
}

/** The web app's `--ease-standard`. */
val Ease = CubicBezierEasing(0.2f, 0f, 0f, 1f)

/** The web app's `--ease-exit`. */
val EaseExit = CubicBezierEasing(0.3f, 0f, 1f, 1f)

// Material 3 colour schemes generated from the brand's herb green, #3D6B4F, with Material's tonal spot scheme.

private val LightScheme = lightColorScheme(
    primary = Color(0xFF2A6A47),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFAEF2C5),
    onPrimaryContainer = Color(0xFF0A5131),
    inversePrimary = Color(0xFF93D5AA),
    secondary = Color(0xFF4E6354),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD1E8D5),
    onSecondaryContainer = Color(0xFF374B3E),
    tertiary = Color(0xFF3B6471),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBFE9F8),
    onTertiaryContainer = Color(0xFF224C58),
    background = Color(0xFFF6FBF4),
    onBackground = Color(0xFF181D19),
    surface = Color(0xFFF6FBF4),
    onSurface = Color(0xFF181D19),
    surfaceVariant = Color(0xFFDCE5DC),
    onSurfaceVariant = Color(0xFF414942),
    surfaceTint = Color(0xFF2A6A47),
    inverseSurface = Color(0xFF2C322D),
    inverseOnSurface = Color(0xFFEDF2EB),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    outline = Color(0xFF717972),
    outlineVariant = Color(0xFFC0C9C0),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFF6FBF4),
    surfaceDim = Color(0xFFD6DBD5),
    surfaceContainer = Color(0xFFEAEFE8),
    surfaceContainerHigh = Color(0xFFE4EAE3),
    surfaceContainerHighest = Color(0xFFDFE4DD),
    surfaceContainerLow = Color(0xFFF0F5EE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF93D5AA),
    onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF0A5131),
    onPrimaryContainer = Color(0xFFAEF2C5),
    inversePrimary = Color(0xFF2A6A47),
    secondary = Color(0xFFB5CCBA),
    onSecondary = Color(0xFF213528),
    secondaryContainer = Color(0xFF374B3E),
    onSecondaryContainer = Color(0xFFD1E8D5),
    tertiary = Color(0xFFA3CDDB),
    onTertiary = Color(0xFF033541),
    tertiaryContainer = Color(0xFF224C58),
    onTertiaryContainer = Color(0xFFBFE9F8),
    background = Color(0xFF0F1511),
    onBackground = Color(0xFFDFE4DD),
    surface = Color(0xFF0F1511),
    onSurface = Color(0xFFDFE4DD),
    surfaceVariant = Color(0xFF414942),
    onSurfaceVariant = Color(0xFFC0C9C0),
    surfaceTint = Color(0xFF93D5AA),
    inverseSurface = Color(0xFFDFE4DD),
    inverseOnSurface = Color(0xFF2C322D),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF8A938B),
    outlineVariant = Color(0xFF414942),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF353B36),
    surfaceDim = Color(0xFF0F1511),
    surfaceContainer = Color(0xFF1B211D),
    surfaceContainerHigh = Color(0xFF262B27),
    surfaceContainerHighest = Color(0xFF313632),
    surfaceContainerLow = Color(0xFF181D19),
    surfaceContainerLowest = Color(0xFF0A0F0C),
)

/** Whether this device can take its colours from the wallpaper, which Android offers from 12. */
val DynamicColorAvailable: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/** The light and dark schemes: the wallpaper's when [dynamic] and the device offers them, else the brand's. */
@Composable
private fun colorSchemes(dynamic: Boolean): Pair<ColorScheme, ColorScheme> {
    if (dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        return dynamicLightColorScheme(context) to dynamicDarkColorScheme(context)
    }
    return LightScheme to DarkScheme
}

/** The colour behind the app's window before Compose draws, for [dark] or light. */
fun windowBackground(dark: Boolean): Color = if (dark) DarkScheme.surface else LightScheme.surface

/** Every role of the scheme part way from this ([fraction] 0) to [other] (1), for the theme's crossfade. */
private fun ColorScheme.lerp(other: ColorScheme, fraction: Float): ColorScheme {
    fun mix(role: ColorScheme.() -> Color) = androidx.compose.ui.graphics.lerp(role(), other.role(), fraction)
    return copy(
        primary = mix { primary },
        onPrimary = mix { onPrimary },
        primaryContainer = mix { primaryContainer },
        onPrimaryContainer = mix { onPrimaryContainer },
        inversePrimary = mix { inversePrimary },
        secondary = mix { secondary },
        onSecondary = mix { onSecondary },
        secondaryContainer = mix { secondaryContainer },
        onSecondaryContainer = mix { onSecondaryContainer },
        tertiary = mix { tertiary },
        onTertiary = mix { onTertiary },
        tertiaryContainer = mix { tertiaryContainer },
        onTertiaryContainer = mix { onTertiaryContainer },
        background = mix { background },
        onBackground = mix { onBackground },
        surface = mix { surface },
        onSurface = mix { onSurface },
        surfaceVariant = mix { surfaceVariant },
        onSurfaceVariant = mix { onSurfaceVariant },
        surfaceTint = mix { surfaceTint },
        inverseSurface = mix { inverseSurface },
        inverseOnSurface = mix { inverseOnSurface },
        error = mix { error },
        onError = mix { onError },
        errorContainer = mix { errorContainer },
        onErrorContainer = mix { onErrorContainer },
        outline = mix { outline },
        outlineVariant = mix { outlineVariant },
        scrim = mix { scrim },
        surfaceBright = mix { surfaceBright },
        surfaceDim = mix { surfaceDim },
        surfaceContainer = mix { surfaceContainer },
        surfaceContainerHigh = mix { surfaceContainerHigh },
        surfaceContainerHighest = mix { surfaceContainerHighest },
        surfaceContainerLow = mix { surfaceContainerLow },
        surfaceContainerLowest = mix { surfaceContainerLowest },
    )
}

/** Material's type scale in the system's sans face; the name and the greeting use [Fonts.brand]. */
private val Typography = Typography()

/** The colour theme: the system's, or one the reader chose. */
enum class ThemeChoice(val key: String, val label: String) {
    System("system", "System theme"),
    Light("light", "Light theme"),
    Dark("dark", "Dark theme");

    /** The next theme the toggle steps to. */
    val next: ThemeChoice get() = entries[(ordinal + 1) % entries.size]
}

/**
 * The chosen theme and a way to choose another, for the theme toggle and picker, and whether colours come from
 * the wallpaper.
 */
class ThemeControl(
    val choice: ThemeChoice,
    val dynamic: Boolean = false,
    val setDynamic: (Boolean) -> Unit = {},
    val choose: (ThemeChoice) -> Unit,
) {
    /** Step to the next theme, as the toggle does. */
    val cycle: () -> Unit = { choose(choice.next) }
}

val LocalThemeControl = staticCompositionLocalOf { ThemeControl(ThemeChoice.System, choose = {}) }

private val LocalPalette = staticCompositionLocalOf { LightPalette }

object Theme {
    val colors: Palette
        @Composable get() = LocalPalette.current
}

/** Every colour of the palette part way from light ([fraction] 0) to dark (1). */
private fun lerp(fraction: Float): Palette {
    fun mix(light: Palette.() -> Color) = androidx.compose.ui.graphics.lerp(LightPalette.light(), DarkPalette.light(), fraction)
    return Palette(
        canvas = mix { canvas },
        surface = mix { surface },
        surfaceRaised = mix { surfaceRaised },
        surfaceSunken = mix { surfaceSunken },
        surfaceHover = mix { surfaceHover },
        surfaceRaisedHover = mix { surfaceRaisedHover },
        surfaceSelected = mix { surfaceSelected },
        text = mix { text },
        textMuted = mix { textMuted },
        textSubtle = mix { textSubtle },
        textOnAccent = mix { textOnAccent },
        border = mix { border },
        borderStrong = mix { borderStrong },
        accent = mix { accent },
        accentHover = mix { accentHover },
        accentText = mix { accentText },
        accentSoft = mix { accentSoft },
        accentSoftHover = mix { accentSoftHover },
        accentBorder = mix { accentBorder },
        danger = mix { danger },
        dangerHover = mix { dangerHover },
        dangerSoft = mix { dangerSoft },
        scrim = mix { scrim },
        shadow = mix { shadow },
        dark = fraction >= 0.5f,
    )
}

@Composable
fun HomeoRemedicaTheme(dark: Boolean = isSystemInDarkTheme(), dynamic: Boolean = false, content: @Composable () -> Unit) {
    // A change of theme crossfades, like the web app's view transition.
    val fraction by animateFloatAsState(if (dark) 1f else 0f, tween(320, easing = Ease), label = "theme")
    val palette = when (fraction) {
        0f -> LightPalette
        1f -> DarkPalette
        else -> lerp(fraction)
    }
    val schemes = colorSchemes(dynamic)
    val scheme = when (fraction) {
        0f -> schemes.first
        1f -> schemes.second
        else -> schemes.first.lerp(schemes.second, fraction)
    }
    MaterialTheme(colorScheme = scheme, typography = Typography, shapes = Shapes()) {
        CompositionLocalProvider(LocalPalette provides palette, content = content)
    }
}
