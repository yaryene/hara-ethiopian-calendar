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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haracalendar.localization.HaraStrings
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppSettings
import com.haracalendar.model.AppThemeMode
import com.haracalendar.model.CalendarSystem
import com.haracalendar.theme.HaraPalette
import com.haracalendar.theme.HaraRadius
import com.haracalendar.theme.HaraSpacing
import com.haracalendar.theme.HaraTheme
import com.haracalendar.ui.components.HaraCard
import com.haracalendar.ui.components.HaraSectionHeader
import com.haracalendar.ui.components.HaraSegmentedToggle
import com.haracalendar.ui.components.HaraTopBar
import com.haracalendar.ui.components.TiletMotifStrip
import haracalendar.composeapp.generated.resources.Res
import haracalendar.composeapp.generated.resources.hara_icon
import org.jetbrains.compose.resources.painterResource

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onOpenDrawer: () -> Unit,
    onUpdateSettings: (AppSettings) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        HaraTopBar(
            title = strings.settingsTitle,
            subtitle = strings.appTitle,
            onOpenDrawer = onOpenDrawer,
            menuContentDescription = strings.menuOpenDesc
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(HaraSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(HaraSpacing.lg)
        ) {
            // Appearance
            Column(verticalArrangement = Arrangement.spacedBy(HaraSpacing.xs)) {
                HaraSectionHeader(title = strings.sectionAppearance)
                HaraCard {
                    Text(
                        text = strings.themeModeLabel,
                        color = tokens.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(HaraSpacing.sm))
                    HaraSegmentedToggle(
                        options = listOf(
                            AppThemeMode.DARK to strings.themeDark,
                            AppThemeMode.LIGHT to strings.themeLight,
                            AppThemeMode.SYSTEM to strings.themeSystem
                        ),
                        selected = settings.themeMode,
                        onSelect = { onUpdateSettings(settings.copy(themeMode = it)) }
                    )
                }
            }

            // Language
            Column(verticalArrangement = Arrangement.spacedBy(HaraSpacing.xs)) {
                HaraSectionHeader(title = strings.sectionLanguage)
                HaraCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = tokens.lakeTana,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(HaraSpacing.xs))
                        Text(
                            text = strings.languageLabel,
                            color = tokens.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(HaraSpacing.sm))
                    HaraSegmentedToggle(
                        options = listOf(
                            AppLanguage.AMHARIC to strings.languageAmharic,
                            AppLanguage.ENGLISH to strings.languageEnglish
                        ),
                        selected = settings.language,
                        onSelect = { onUpdateSettings(settings.copy(language = it)) }
                    )
                }
            }

            // Calendar & Numerals
            Column(verticalArrangement = Arrangement.spacedBy(HaraSpacing.xs)) {
                HaraSectionHeader(title = strings.sectionCalendar)
                HaraCard(contentPadding = HaraSpacing.md) {
                    Text(
                        text = strings.defaultCalendarLabel,
                        color = tokens.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = HaraSpacing.xs)
                    )
                    Spacer(Modifier.height(HaraSpacing.sm))
                    HaraSegmentedToggle(
                        options = listOf(
                            CalendarSystem.ETHIOPIAN to strings.ethiopianCalendarName,
                            CalendarSystem.GREGORIAN to strings.gregorianCalendarName
                        ),
                        selected = settings.calendarSystem,
                        onSelect = { onUpdateSettings(settings.copy(calendarSystem = it)) }
                    )
                    Spacer(Modifier.height(HaraSpacing.md))
                    HorizontalDivider(color = tokens.border)
                    SettingToggleRow(
                        label = strings.toggleGeezApp,
                        checked = settings.useGeezInApp,
                        onToggle = { onUpdateSettings(settings.copy(useGeezInApp = it)) }
                    )
                    HorizontalDivider(color = tokens.border)
                    SettingToggleRow(
                        label = strings.toggleGeezWidget,
                        checked = settings.useGeezInWidget,
                        onToggle = { onUpdateSettings(settings.copy(useGeezInWidget = it)) }
                    )
                }
            }

            // Interactions & Sound
            Column(verticalArrangement = Arrangement.spacedBy(HaraSpacing.xs)) {
                HaraSectionHeader(title = strings.sectionBehavior)
                HaraCard(contentPadding = HaraSpacing.md) {
                    SettingToggleRow(
                        label = strings.toggleDayPopup,
                        checked = settings.dayClickPopupEnabled,
                        onToggle = { onUpdateSettings(settings.copy(dayClickPopupEnabled = it)) }
                    )
                    HorizontalDivider(color = tokens.border)
                    SettingToggleRow(
                        label = strings.toggleSound,
                        checked = settings.soundEffectEnabled,
                        onToggle = { onUpdateSettings(settings.copy(soundEffectEnabled = it)) }
                    )
                }
            }

            Spacer(Modifier.height(HaraSpacing.md))
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val tokens = HaraTheme.tokens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!checked) }
            .padding(horizontal = HaraSpacing.xs, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = tokens.textPrimary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = tokens.onWarmGold,
                checkedTrackColor = tokens.warmGold,
                uncheckedThumbColor = tokens.textMuted,
                uncheckedTrackColor = tokens.surfaceVariant,
                uncheckedBorderColor = tokens.border
            )
        )
    }
}

@Composable
fun AboutScreen(
    onOpenDrawer: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        HaraTopBar(
            title = strings.aboutTitle,
            onOpenDrawer = onOpenDrawer,
            menuContentDescription = strings.menuOpenDesc
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(HaraSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(HaraSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Identity Hero Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(HaraRadius.xl))
                    .background(
                        Brush.verticalGradient(
                            listOf(HaraPalette.AbbayBlue900, HaraPalette.AbbayBlue700)
                        )
                    )
                    .border(1.dp, HaraPalette.WarmGold400.copy(alpha = 0.4f), RoundedCornerShape(HaraRadius.xl))
                    .padding(HaraSpacing.xl),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(Res.drawable.hara_icon),
                        contentDescription = strings.appTitle,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .border(2.dp, HaraPalette.WarmGold400, CircleShape)
                    )
                    Spacer(Modifier.height(HaraSpacing.md))
                    Text(
                        text = strings.appTitle,
                        color = HaraPalette.SoftIvory50,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.aboutVersionSubtitle,
                        color = HaraPalette.WarmGold400,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Features Card
            Column(verticalArrangement = Arrangement.spacedBy(HaraSpacing.xs)) {
                HaraSectionHeader(title = strings.aboutFeaturesTitle)
                HaraCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        strings.aboutFeatures.forEach { feature ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = tokens.highlandGreen,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = feature,
                                    color = tokens.textSecondary,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                    }
                }
            }

            // Offline Privacy Card
            Column(verticalArrangement = Arrangement.spacedBy(HaraSpacing.xs)) {
                HaraSectionHeader(title = strings.aboutPrivacyTitle)
                HaraCard {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = tokens.lakeTana,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = strings.aboutPrivacyBody,
                            color = tokens.textSecondary,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LicenseScreen(
    isOnboardingGate: Boolean,
    onOpenDrawer: () -> Unit,
    onAccept: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (!isOnboardingGate) {
            HaraTopBar(
                title = strings.licenseTitle,
                onOpenDrawer = onOpenDrawer,
                menuContentDescription = strings.menuOpenDesc
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HaraPalette.AbbayBlue900)
                    .padding(HaraSpacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = HaraPalette.WarmGold400,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(Modifier.height(HaraSpacing.sm))
                Text(
                    text = strings.appTitle,
                    color = HaraPalette.SoftIvory50,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.licenseTitle,
                    color = HaraPalette.WarmGold400,
                    fontSize = 13.sp
                )
            }
            TiletMotifStrip(height = 4.dp)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(HaraSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(HaraSpacing.md)
        ) {
            HaraCard(accentBorder = tokens.borderAccent) {
                Text(
                    text = strings.licenseHeading,
                    color = tokens.warmGoldText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(HaraSpacing.sm))
                Text(
                    text = strings.licenseBodyAmharic,
                    color = tokens.textPrimary,
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                )
                Spacer(Modifier.height(HaraSpacing.md))
                HorizontalDivider(color = tokens.border)
                Spacer(Modifier.height(HaraSpacing.md))
                Text(
                    text = strings.licenseBodyEnglish,
                    color = tokens.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }
        }

        if (isOnboardingGate) {
            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.abbayBlue,
                    contentColor = tokens.onAbbayBlue
                ),
                shape = RoundedCornerShape(HaraRadius.md),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(HaraSpacing.lg)
                    .height(52.dp)
            ) {
                Text(
                    text = strings.licenseAcceptCta,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
fun UsageHelpDialog(onDismiss: () -> Unit) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.surface,
        titleContentColor = tokens.warmGoldText,
        textContentColor = tokens.textSecondary,
        title = {
            Text(
                text = strings.usageTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                strings.usageTips.forEach { tip ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(tokens.warmGold)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = tip,
                            color = tokens.textSecondary,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = strings.ok,
                    color = tokens.abbayBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}
