package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = JudicialNavy,
    onPrimary = SoftLinen,
    primaryContainer = SlateInkContainer,
    onPrimaryContainer = JudicialNavyDark,
    secondary = AntiqueGold,
    onSecondary = Color.White,
    secondaryContainer = SoftGoldContainer,
    onSecondaryContainer = DarkBronze,
    tertiary = CourtroomBurgundy,
    onTertiary = Color.White,
    tertiaryContainer = BlushParchment,
    onTertiaryContainer = BurgundyInk,
    background = ParchmentBg,
    onBackground = InkOnPaper,
    surface = ParchmentBg,
    onSurface = InkOnPaper,
    surfaceVariant = AgedVellum,
    onSurfaceVariant = MutedInk,
    surfaceContainerLowest = PurePaper,
    surfaceContainerLow = SoftLinen,
    surfaceContainer = WarmCream,
    surfaceContainerHigh = AgedVellum,
    surfaceContainerHighest = Color(0xFFDDD3C0),
    outline = HairlineRule,
    outlineVariant = SubtleDivider,
    error = ObjectionCrimson,
    onError = Color.White,
    errorContainer = ObjectionCrimsonContainer,
    onErrorContainer = Color(0xFF410E0B)
)

private val DarkColorScheme = darkColorScheme(
    primary = AntiqueGoldBright,
    onPrimary = JudicialNavyDark,
    primaryContainer = Color(0xFF283A57),
    onPrimaryContainer = IvoryOnDark,
    secondary = Color(0xFFD6AC54),
    onSecondary = JudicialNavyDark,
    secondaryContainer = Color(0xFF3E3012),
    onSecondaryContainer = SoftGoldContainer,
    tertiary = Color(0xFFE08B98),
    onTertiary = Color(0xFF3F0D16),
    tertiaryContainer = Color(0xFF561B26),
    onTertiaryContainer = BlushParchment,
    background = ChambersDarkBg,
    onBackground = IvoryOnDark,
    surface = ChambersDarkBg,
    onSurface = IvoryOnDark,
    surfaceVariant = ChambersSurfaceHigh,
    onSurfaceVariant = MutedOnDark,
    surfaceContainerLowest = Color(0xFF0A101A),
    surfaceContainerLow = ChambersSurfaceLow,
    surfaceContainer = ChambersSurface,
    surfaceContainerHigh = ChambersSurfaceHigh,
    surfaceContainerHighest = ChambersSurfaceHighest,
    outline = DarkHairline,
    outlineVariant = Color(0xFF243248),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC)
)

val NyayaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun NyayaPrepTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NyayaTypography,
        shapes = NyayaShapes,
        content = content
    )
}
