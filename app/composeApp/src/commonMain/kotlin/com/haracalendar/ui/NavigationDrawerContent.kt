package com.haracalendar.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haracalendar.localization.HaraStrings
import com.haracalendar.model.AppScreen
import com.haracalendar.model.AppSettings
import com.haracalendar.model.CalendarSystem
import com.haracalendar.theme.HaraPalette
import com.haracalendar.theme.HaraRadius
import com.haracalendar.theme.HaraSpacing
import com.haracalendar.theme.HaraTheme
import com.haracalendar.ui.components.HaraStatusPill
import com.haracalendar.ui.components.TiletMotifStrip
import haracalendar.composeapp.generated.resources.Res
import haracalendar.composeapp.generated.resources.hara_icon
import org.jetbrains.compose.resources.painterResource

@Composable
fun HaraDrawerSheet(
    currentScreen: AppScreen,
    settings: AppSettings,
    onNavigate: (AppScreen) -> Unit,
    onShare: () -> Unit,
    onShowUsageHelp: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    ModalDrawerSheet(
        modifier = Modifier.width(292.dp),
        drawerContainerColor = tokens.surface,
        drawerContentColor = tokens.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Ethiopian Abbay Blue Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(HaraPalette.AbbayBlue900, HaraPalette.AbbayBlue700)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = HaraSpacing.lg, vertical = HaraSpacing.lg)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(Res.drawable.hara_icon),
                            contentDescription = strings.appTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(2.dp, HaraPalette.WarmGold400, CircleShape)
                        )
                        Spacer(Modifier.width(HaraSpacing.md))
                        Column {
                            Text(
                                text = strings.appTitle,
                                color = HaraPalette.SoftIvory50,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.appSubtitle,
                                color = HaraPalette.WarmGold400,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Spacer(Modifier.height(HaraSpacing.md))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HaraStatusPill(
                            text = if (settings.calendarSystem == CalendarSystem.ETHIOPIAN) {
                                strings.ethiopianCalendarName
                            } else {
                                strings.gregorianCalendarName
                            },
                            containerColor = HaraPalette.WarmGold400.copy(alpha = 0.2f),
                            contentColor = HaraPalette.WarmGold400
                        )
                        HaraStatusPill(
                            text = if (settings.useGeezInApp) "ግዕዝ / Ge'ez" else "123",
                            containerColor = HaraPalette.LakeTana400.copy(alpha = 0.2f),
                            contentColor = HaraPalette.SoftIvory50
                        )
                    }
                }
            }
            TiletMotifStrip(height = 4.dp)

            Spacer(Modifier.height(HaraSpacing.sm))

            Column(
                modifier = Modifier.padding(horizontal = HaraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                DrawerItem(
                    icon = Icons.Default.Home,
                    label = strings.navHome,
                    selected = currentScreen == AppScreen.HOME,
                    onClick = { onNavigate(AppScreen.HOME) }
                )
                DrawerItem(
                    icon = Icons.Default.CalendarMonth,
                    label = strings.navYear,
                    selected = currentScreen == AppScreen.YEAR,
                    onClick = { onNavigate(AppScreen.YEAR) }
                )
                DrawerItem(
                    icon = Icons.Default.SwapHoriz,
                    label = strings.navConverter,
                    selected = currentScreen == AppScreen.CONVERTER,
                    onClick = { onNavigate(AppScreen.CONVERTER) }
                )
                DrawerItem(
                    icon = Icons.Default.Star,
                    label = strings.navNationalDays,
                    selected = currentScreen == AppScreen.NATIONAL_DAYS,
                    onClick = { onNavigate(AppScreen.NATIONAL_DAYS) }
                )
                DrawerItem(
                    icon = Icons.AutoMirrored.Filled.EventNote,
                    label = strings.navUserEvents,
                    selected = currentScreen == AppScreen.USER_EVENTS,
                    onClick = { onNavigate(AppScreen.USER_EVENTS) }
                )
                DrawerItem(
                    icon = Icons.Default.CheckCircle,
                    label = strings.navProductivity,
                    selected = currentScreen == AppScreen.PRODUCTIVITY,
                    onClick = { onNavigate(AppScreen.PRODUCTIVITY) }
                )
                DrawerItem(
                    icon = Icons.Default.MenuBook,
                    label = strings.navPlannerJournal,
                    selected = currentScreen == AppScreen.PLANNER_JOURNAL,
                    onClick = { onNavigate(AppScreen.PLANNER_JOURNAL) }
                )
                DrawerItem(
                    icon = Icons.Default.Cake,
                    label = strings.navBirthdays,
                    selected = currentScreen == AppScreen.BIRTHDAYS,
                    onClick = { onNavigate(AppScreen.BIRTHDAYS) }
                )
                DrawerItem(
                    icon = Icons.Default.AutoAwesome,
                    label = strings.navAnniversaries,
                    selected = currentScreen == AppScreen.ANNIVERSARIES,
                    onClick = { onNavigate(AppScreen.ANNIVERSARIES) }
                )
            }

            Spacer(Modifier.height(HaraSpacing.sm))
            HorizontalDivider(
                color = tokens.border,
                modifier = Modifier.padding(horizontal = HaraSpacing.lg)
            )
            Text(
                text = strings.navConnectSection,
                color = tokens.textMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = HaraSpacing.lg, vertical = HaraSpacing.sm)
            )

            Column(
                modifier = Modifier.padding(horizontal = HaraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                DrawerItem(
                    icon = Icons.Default.Share,
                    label = strings.navShare,
                    selected = false,
                    onClick = onShare
                )
                DrawerItem(
                    icon = Icons.Default.Settings,
                    label = strings.navSettings,
                    selected = currentScreen == AppScreen.SETTINGS,
                    onClick = { onNavigate(AppScreen.SETTINGS) }
                )
                DrawerItem(
                    icon = Icons.Default.Info,
                    label = strings.navAbout,
                    selected = currentScreen == AppScreen.ABOUT,
                    onClick = { onNavigate(AppScreen.ABOUT) }
                )
                DrawerItem(
                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                    label = strings.navUsage,
                    selected = false,
                    onClick = onShowUsageHelp
                )
                DrawerItem(
                    icon = Icons.Default.Description,
                    label = strings.navLicense,
                    selected = currentScreen == AppScreen.LICENSE,
                    onClick = { onNavigate(AppScreen.LICENSE) }
                )
            }

            Spacer(Modifier.height(HaraSpacing.xl))
        }
    }
}

@Composable
private fun DrawerItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val bgColor = if (selected) {
        if (tokens.isDark) tokens.warmGoldContainer else tokens.abbayBlue.copy(alpha = 0.12f)
    } else {
        Color.Transparent
    }
    val contentColor = if (selected) {
        if (tokens.isDark) tokens.warmGold else tokens.abbayBlue
    } else {
        tokens.textPrimary
    }
    val iconColor = if (selected) contentColor else tokens.lakeTana

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(HaraRadius.md))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = HaraSpacing.md, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconColor,
            modifier = Modifier.size(21.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            color = contentColor,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
