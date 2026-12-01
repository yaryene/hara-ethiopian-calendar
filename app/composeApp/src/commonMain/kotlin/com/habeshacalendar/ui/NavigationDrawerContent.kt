package com.habeshacalendar.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import habeshacalendar.composeapp.generated.resources.Res
import habeshacalendar.composeapp.generated.resources.lucy_transparent
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habeshacalendar.model.AppScreen
import com.habeshacalendar.theme.HabeshaColors
import org.jetbrains.compose.resources.painterResource

@Composable
fun HabeshaDrawerSheet(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
    onShare: () -> Unit,
    onShowUsageHelp: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(260.dp),
        drawerContainerColor = HabeshaColors.CanvasBlack.copy(alpha = 0.94f),
        drawerContentColor = HabeshaColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Header with Lucy mascot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(HabeshaColors.GridDark),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(Res.drawable.lucy_transparent),
                        contentDescription = "Hara Calendar - Geez",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Hara Calendar - Geez",
                        color = HabeshaColors.GoldPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            DrawerItem(
                icon = Icons.Default.Home,
                label = "መነሻ (ወር)",
                selected = currentScreen == AppScreen.HOME,
                onClick = { onNavigate(AppScreen.HOME) }
            )
            DrawerItem(
                icon = Icons.Default.CalendarMonth,
                label = "ዓመት",
                selected = currentScreen == AppScreen.YEAR,
                onClick = { onNavigate(AppScreen.YEAR) }
            )
            DrawerItem(
                icon = Icons.Default.SwapHoriz,
                label = "የቀን መቀየሪያ",
                selected = currentScreen == AppScreen.CONVERTER,
                onClick = { onNavigate(AppScreen.CONVERTER) }
            )
            DrawerItem(
                icon = Icons.Default.Star,
                label = "ብሔራዊ ቀናት",
                selected = currentScreen == AppScreen.NATIONAL_DAYS,
                onClick = { onNavigate(AppScreen.NATIONAL_DAYS) }
            )
            DrawerItem(
                icon = Icons.Default.EventNote,
                label = "ልዩ ክንዋኔ",
                selected = currentScreen == AppScreen.USER_EVENTS,
                onClick = { onNavigate(AppScreen.USER_EVENTS) }
            )

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = HabeshaColors.BorderSubtle)
            Text(
                text = "ክእኛ ጋር ይቀራረቡ",
                color = HabeshaColors.TextDim,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )

            DrawerItem(
                icon = Icons.Default.Share,
                label = "መተግበሪያውን ያጋሩ",
                selected = false,
                onClick = onShare
            )
            DrawerItem(
                icon = Icons.Default.Settings,
                label = "አማራጭ",
                selected = currentScreen == AppScreen.SETTINGS,
                onClick = { onNavigate(AppScreen.SETTINGS) }
            )
            DrawerItem(
                icon = Icons.Default.Info,
                label = "ስለ መተግበሪያው",
                selected = currentScreen == AppScreen.ABOUT,
                onClick = { onNavigate(AppScreen.ABOUT) }
            )
            DrawerItem(
                icon = Icons.Default.HelpOutline,
                label = "አጠቃቀም",
                selected = false,
                onClick = onShowUsageHelp
            )
            DrawerItem(
                icon = Icons.Default.Description,
                label = "ደንብና ሁኔታዎች",
                selected = currentScreen == AppScreen.LICENSE,
                onClick = { onNavigate(AppScreen.LICENSE) }
            )

            Spacer(Modifier.height(24.dp))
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) HabeshaColors.GoldPrimary.copy(alpha = 0.16f) else HabeshaColors.CanvasBlack.copy(alpha = 0f))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = HabeshaColors.GoldPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            color = if (selected) HabeshaColors.GoldPrimary else HabeshaColors.TextPrimary,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
