package com.habeshacalendar.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import habeshacalendar.composeapp.generated.resources.Res
import habeshacalendar.composeapp.generated.resources.image_1
import habeshacalendar.composeapp.generated.resources.image_10
import habeshacalendar.composeapp.generated.resources.image_11
import habeshacalendar.composeapp.generated.resources.image_12
import habeshacalendar.composeapp.generated.resources.image_13
import habeshacalendar.composeapp.generated.resources.image_2
import habeshacalendar.composeapp.generated.resources.image_3
import habeshacalendar.composeapp.generated.resources.image_4
import habeshacalendar.composeapp.generated.resources.image_5
import habeshacalendar.composeapp.generated.resources.image_6
import habeshacalendar.composeapp.generated.resources.image_7
import habeshacalendar.composeapp.generated.resources.image_8
import habeshacalendar.composeapp.generated.resources.image_9
import org.jetbrains.compose.resources.DrawableResource

object HabeshaColors {
    val CanvasBlack = Color(0xFF000000)
    val GridDark = Color(0xFF191919)
    val CardDark = Color(0xFF141414)
    val OverlayDark = Color(0xD9000000)
    val OverlayBlack50 = Color(0x80000000)
    val RowTint = Color(0x26FFFFFF)
    val InputSurface = Color(0x22FFFFFF)
    val BorderSubtle = Color(0x44FFFFFF)

    val GoldPrimary = Color(0xFFF9A114)
    val GoldReal = Color(0xFFFDC927)
    val GoldTransparent = Color(0xE6F9A114)
    val TealAccent = Color(0xFF10A5AF)
    val TealToday = Color(0xFF126A7C)
    val GreenBadge = Color(0xFF69B634)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFCCCCCC)
    val TextWeekday = Color(0xFFEEEEEE)
    val TextMuted = Color(0xFFAAAAAA)
    val TextDim = Color(0xFF777777)
    val OverflowDay = Color(0xFF555555)
}

private val HabeshaColorScheme = darkColorScheme(
    primary = HabeshaColors.GoldPrimary,
    onPrimary = HabeshaColors.CanvasBlack,
    secondary = HabeshaColors.TealAccent,
    onSecondary = HabeshaColors.TextPrimary,
    background = HabeshaColors.CanvasBlack,
    onBackground = HabeshaColors.TextPrimary,
    surface = HabeshaColors.GridDark,
    onSurface = HabeshaColors.TextPrimary,
    surfaceVariant = HabeshaColors.CardDark,
    onSurfaceVariant = HabeshaColors.TextSecondary
)

@Composable
fun HabeshaCalendarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HabeshaColorScheme,
        content = content
    )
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
