package com.haracalendar.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haracalendar.model.AppThemeMode
import haracalendar.composeapp.generated.resources.Res
import haracalendar.composeapp.generated.resources.image_1
import haracalendar.composeapp.generated.resources.image_10
import haracalendar.composeapp.generated.resources.image_11
import haracalendar.composeapp.generated.resources.image_12
import haracalendar.composeapp.generated.resources.image_13
import haracalendar.composeapp.generated.resources.image_2
import haracalendar.composeapp.generated.resources.image_3
import haracalendar.composeapp.generated.resources.image_4
import haracalendar.composeapp.generated.resources.image_5
import haracalendar.composeapp.generated.resources.image_6
import haracalendar.composeapp.generated.resources.image_7
import haracalendar.composeapp.generated.resources.image_8
import haracalendar.composeapp.generated.resources.image_9
import org.jetbrains.compose.resources.DrawableResource

/**
 * Ethiopian-inspired color palette grounded in the Blue Nile (Abbay), Lake Tana,
 * the Ethiopian Highlands, heritage gold craftsmanship, Soft Ivory parchment, and Charcoal.
 */
object HaraPalette {
    // Abbay Blue (Deep Blue Nile)
    val AbbayBlue950 = Color(0xFF07111E)
    val AbbayBlue900 = Color(0xFF0B1C33)
    val AbbayBlue800 = Color(0xFF102A4C)
    val AbbayBlue700 = Color(0xFF143A6B)
    val AbbayBlue600 = Color(0xFF1D4F8E)
    val AbbayBlue100 = Color(0xFFDCE8F7)

    // Lake Tana Blue (Calm aquatic accent)
    val LakeTana600 = Color(0xFF145E78)
    val LakeTana500 = Color(0xFF1D7E9E)
    val LakeTana400 = Color(0xFF39A3C4)
    val LakeTana100 = Color(0xFFD7EEF5)

    // Highland Green (Simien & Bale landscapes)
    val HighlandGreen700 = Color(0xFF1B5B40)
    val HighlandGreen600 = Color(0xFF247552)
    val HighlandGreen500 = Color(0xFF2F8E65)
    val HighlandGreen400 = Color(0xFF52B788)
    val HighlandGreen100 = Color(0xFFDDF3E8)

    // Warm Gold (Ethiopian craftsmanship & heritage)
    val WarmGold700 = Color(0xFF9C650C)
    val WarmGold600 = Color(0xFFB87914)
    val WarmGold500 = Color(0xFFE29D22)
    val WarmGold400 = Color(0xFFF4BE4A)
    val WarmGold100 = Color(0xFFFFF2D6)

    // Soft Ivory (Light mode parchment surfaces)
    val SoftIvory50 = Color(0xFFFCF9F2)
    val SoftIvory100 = Color(0xFFF5F0E5)
    val SoftIvory200 = Color(0xFFEAE2D1)
    val SoftIvory300 = Color(0xFFD9CEB8)

    // Charcoal & Night Surfaces
    val Charcoal950 = Color(0xFF070D17)
    val Charcoal900 = Color(0xFF0E1726)
    val Charcoal800 = Color(0xFF162235)
    val Charcoal700 = Color(0xFF23334B)
    val CharcoalText = Color(0xFF161E29)
    val CharcoalSubtext = Color(0xFF4B586B)
    val CharcoalMuted = Color(0xFF748194)

    // Lalibela Terracotta (Destructive / error)
    val TerracottaDark = Color(0xFFE57368)
    val TerracottaLight = Color(0xFFC2412D)
}

@Immutable
data class HaraThemeTokens(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceVariant: Color,
    val border: Color,
    val borderAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textOverflow: Color,
    val abbayBlue: Color,
    val onAbbayBlue: Color,
    val lakeTana: Color,
    val lakeTanaContainer: Color,
    val highlandGreen: Color,
    val highlandGreenContainer: Color,
    val warmGold: Color,
    val warmGoldText: Color,
    val onWarmGold: Color,
    val warmGoldContainer: Color,
    val todayFill: Color,
    val todayBorder: Color,
    val sundayText: Color,
    val holidayText: Color,
    val eventDot: Color,
    val heroScrimTop: Color,
    val heroScrimBottom: Color,
    val error: Color,
    val onError: Color
)

private val DarkHaraTokens = HaraThemeTokens(
    isDark = true,
    canvas = HaraPalette.Charcoal950,
    surface = HaraPalette.Charcoal900,
    surfaceElevated = HaraPalette.Charcoal800,
    surfaceVariant = Color(0xFF1B293E),
    border = HaraPalette.Charcoal700,
    borderAccent = HaraPalette.WarmGold400.copy(alpha = 0.45f),
    textPrimary = HaraPalette.SoftIvory50,
    textSecondary = Color(0xFFD5DCE6),
    textMuted = Color(0xFF96A5B8),
    textOverflow = Color(0xFF4F5E73),
    abbayBlue = HaraPalette.AbbayBlue700,
    onAbbayBlue = HaraPalette.SoftIvory50,
    lakeTana = HaraPalette.LakeTana400,
    lakeTanaContainer = HaraPalette.AbbayBlue800,
    highlandGreen = HaraPalette.HighlandGreen400,
    highlandGreenContainer = HaraPalette.HighlandGreen700.copy(alpha = 0.35f),
    warmGold = HaraPalette.WarmGold400,
    warmGoldText = HaraPalette.WarmGold400,
    onWarmGold = HaraPalette.Charcoal950,
    warmGoldContainer = HaraPalette.WarmGold500.copy(alpha = 0.16f),
    todayFill = HaraPalette.AbbayBlue700.copy(alpha = 0.72f),
    todayBorder = HaraPalette.WarmGold400,
    sundayText = HaraPalette.WarmGold400,
    holidayText = HaraPalette.WarmGold400,
    eventDot = HaraPalette.HighlandGreen400,
    heroScrimTop = HaraPalette.AbbayBlue950.copy(alpha = 0.35f),
    heroScrimBottom = HaraPalette.Charcoal950.copy(alpha = 0.94f),
    error = HaraPalette.TerracottaDark,
    onError = HaraPalette.Charcoal950
)

private val LightHaraTokens = HaraThemeTokens(
    isDark = false,
    canvas = HaraPalette.SoftIvory50,
    surface = Color(0xFFFFFFFF),
    surfaceElevated = HaraPalette.SoftIvory100,
    surfaceVariant = HaraPalette.SoftIvory200,
    border = HaraPalette.SoftIvory300,
    borderAccent = HaraPalette.AbbayBlue700.copy(alpha = 0.35f),
    textPrimary = HaraPalette.CharcoalText,
    textSecondary = HaraPalette.CharcoalSubtext,
    textMuted = HaraPalette.CharcoalMuted,
    textOverflow = Color(0xFFB5AC9B),
    abbayBlue = HaraPalette.AbbayBlue700,
    onAbbayBlue = HaraPalette.SoftIvory50,
    lakeTana = HaraPalette.LakeTana600,
    lakeTanaContainer = HaraPalette.LakeTana100,
    highlandGreen = HaraPalette.HighlandGreen600,
    highlandGreenContainer = HaraPalette.HighlandGreen100,
    warmGold = HaraPalette.WarmGold500,
    warmGoldText = HaraPalette.WarmGold700,
    onWarmGold = HaraPalette.SoftIvory50,
    warmGoldContainer = HaraPalette.WarmGold100,
    todayFill = HaraPalette.AbbayBlue700,
    todayBorder = HaraPalette.WarmGold500,
    sundayText = HaraPalette.WarmGold700,
    holidayText = HaraPalette.AbbayBlue700,
    eventDot = HaraPalette.HighlandGreen600,
    heroScrimTop = HaraPalette.AbbayBlue950.copy(alpha = 0.30f),
    heroScrimBottom = HaraPalette.AbbayBlue950.copy(alpha = 0.90f),
    error = HaraPalette.TerracottaLight,
    onError = Color.White
)

object HaraSpacing {
    val xxs = 4.dp
    val xs = 6.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
}

object HaraRadius {
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 22.dp
    val pill = 999.dp
}

val LocalHaraTokens = staticCompositionLocalOf { DarkHaraTokens }

object HaraTheme {
    val tokens: HaraThemeTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalHaraTokens.current
}

private val HaraTypography = Typography(
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
    titleLarge = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal, lineHeight = 19.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, lineHeight = 16.sp),
    labelSmall = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Medium, lineHeight = 14.sp)
)

@Composable
fun HaraCalendarTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemDark
    }
    val tokens = if (useDark) DarkHaraTokens else LightHaraTokens

    val materialScheme = if (useDark) {
        darkColorScheme(
            primary = tokens.warmGold,
            onPrimary = tokens.onWarmGold,
            primaryContainer = tokens.abbayBlue,
            onPrimaryContainer = tokens.onAbbayBlue,
            secondary = tokens.lakeTana,
            onSecondary = tokens.onAbbayBlue,
            secondaryContainer = tokens.lakeTanaContainer,
            tertiary = tokens.highlandGreen,
            background = tokens.canvas,
            onBackground = tokens.textPrimary,
            surface = tokens.surface,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceElevated,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.border,
            error = tokens.error,
            onError = tokens.onError
        )
    } else {
        lightColorScheme(
            primary = tokens.abbayBlue,
            onPrimary = tokens.onAbbayBlue,
            primaryContainer = tokens.warmGoldContainer,
            onPrimaryContainer = tokens.warmGoldText,
            secondary = tokens.lakeTana,
            onSecondary = tokens.onAbbayBlue,
            secondaryContainer = tokens.lakeTanaContainer,
            tertiary = tokens.highlandGreen,
            background = tokens.canvas,
            onBackground = tokens.textPrimary,
            surface = tokens.surface,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceElevated,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.border,
            error = tokens.error,
            onError = tokens.onError
        )
    }

    CompositionLocalProvider(LocalHaraTokens provides tokens) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = HaraTypography,
            content = content
        )
    }
}

fun monthHeroDrawable(month0: Int): DrawableResource = when (month0.coerceIn(0, 12)) {
    0 -> Res.drawable.image_1
    1 -> Res.drawable.image_2
    2 -> Res.drawable.image_3
    3 -> Res.drawable.image_4
    4 -> Res.drawable.image_5
    5 -> Res.drawable.image_6
    6 -> Res.drawable.image_7
    7 -> Res.drawable.image_8
    8 -> Res.drawable.image_9
    9 -> Res.drawable.image_10
    10 -> Res.drawable.image_11
    11 -> Res.drawable.image_12
    else -> Res.drawable.image_13
}
