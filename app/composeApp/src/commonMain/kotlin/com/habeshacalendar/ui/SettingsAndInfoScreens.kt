package com.habeshacalendar.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habeshacalendar.model.AppSettings
import com.habeshacalendar.theme.HabeshaColors
import habeshacalendar.composeapp.generated.resources.Res
import habeshacalendar.composeapp.generated.resources.lucy_transparent
import habeshacalendar.composeapp.generated.resources.switch_off
import habeshacalendar.composeapp.generated.resources.switch_on
import org.jetbrains.compose.resources.painterResource

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onOpenDrawer: () -> Unit,
    onUpdateSettings: (AppSettings) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HabeshaColors.CanvasBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenTopBar(title = "Hara Calendar - Geez • ምርጫዎች", onOpenDrawer = onOpenDrawer)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingToggleRow(
                label = "የግዕዝ ቁጥሮችን ለመተግበሪያው ተጠቀም",
                checked = settings.useGeezInApp,
                onToggle = { onUpdateSettings(settings.copy(useGeezInApp = it)) }
            )
            SettingToggleRow(
                label = "የግዕዝ ቁጥሮችን ለመግብር (Widget) ተጠቀም",
                checked = settings.useGeezInWidget,
                onToggle = { onUpdateSettings(settings.copy(useGeezInWidget = it)) }
            )
            SettingToggleRow(
                label = "ድምጽ ይኑር",
                checked = settings.soundEffectEnabled,
                onToggle = { onUpdateSettings(settings.copy(soundEffectEnabled = it)) }
            )
            SettingToggleRow(
                label = "ቀንን በመጫን ተጨማሪ ዕይታ",
                checked = settings.dayClickPopupEnabled,
                onToggle = { onUpdateSettings(settings.copy(dayClickPopupEnabled = it)) }
            )
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(HabeshaColors.RowTint)
            .clickable { onToggle(!checked) }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f).padding(end = 12.dp)
        )
        Image(
            painter = painterResource(if (checked) Res.drawable.switch_on else Res.drawable.switch_off),
            contentDescription = if (checked) "ይሁን" else "ይቅር",
            contentScale = ContentScale.Fit,
            modifier = Modifier.width(64.dp).height(30.dp)
        )
    }
}

@Composable
fun AboutScreen(
    onOpenDrawer: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HabeshaColors.CanvasBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenTopBar(title = "ስለ አፕሊኬሽኑ መግለጫ", onOpenDrawer = onOpenDrawer)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(Res.drawable.lucy_transparent),
                contentDescription = "Hara Calendar - Geez",
                modifier = Modifier.size(92.dp).clip(CircleShape)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Hara Calendar - Geez",
                color = HabeshaColors.GoldPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Version 2.1.0 • Offline-First Cross-Platform (Android & iOS)",
                color = HabeshaColors.TextMuted,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(16.dp))

            val features = listOf(
                "• የኢትዮጵያ 13 ወራት የቀን መቁጠሪያ ከግዕዝና አረብኛ ቁጥሮች ጋር",
                "• ወደ ቀኝና ግራ በማንሸራተት የወራት ዝውውር",
                "• 13 ብሔራዊና ሃይማኖታዊ በዓላት (ባሕረ ሐሳብ እና የጨረቃ ስሌት)",
                "• የኢትዮጵያ ↔ ግሪጎሪያን የቀን መቀየሪያ እና የዕድሜ ልዩነት ማስያ",
                "• የግል ክንዋኔዎችና የአስታዋሽ ማንቂያዎች (ከመስመር ውጭ)",
                "• የአንድሮይድ መነሻ ስክሪን መግብሮች (4×1፣ 3×2፣ 4×3)"
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(HabeshaColors.GridDark)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                features.forEach { line ->
                    Text(text = line, color = HabeshaColors.TextSecondary, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Text(
                    text = "www.habeshabreweries.com",
                    color = HabeshaColors.TealAccent,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { onOpenUrl("https://www.habeshabreweries.com") }
                )
                Text(
                    text = "www.elexicontech.com",
                    color = HabeshaColors.TealAccent,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { onOpenUrl("https://www.elexicontech.com") }
                )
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HabeshaColors.CanvasBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (!isOnboardingGate) {
            ScreenTopBar(title = "ደንብና ሁኔታዎች", onOpenDrawer = onOpenDrawer)
        } else {
            Spacer(Modifier.height(16.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "I AGREE TO THE TERMS AND CONDITIONS",
                color = HabeshaColors.GoldPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "ይህ የ Hara Calendar - Geez መተግበሪያ ሙሉ በሙሉ ከመስመር ውጭ (Offline-First) የሚሰራ ሲሆን፣ የሚመዘግቧቸው የግል ክንዋኔዎችና የአስታዋሽ መረጃዎች በራስዎ ስልክ ውስጥ ብቻ ይቀመጣሉ።",
                color = HabeshaColors.TextSecondary,
                fontSize = 14.sp,
                lineHeight = 22.sp
            )
            Text(
                text = "All personal events, reminders, and preferences are stored strictly locally on your device. No personal calendar data is uploaded or shared externally.",
                color = HabeshaColors.TextMuted,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
        }

        if (isOnboardingGate) {
            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(
                    containerColor = HabeshaColors.GoldPrimary,
                    contentColor = Color.Black
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(48.dp)
            ) {
                Text(text = "እስማማለሁ / Accept & Continue", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun UsageHelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = HabeshaColors.GridDark,
        titleContentColor = HabeshaColors.GoldPrimary,
        textContentColor = HabeshaColors.TextSecondary,
        title = { Text("አጠቃቀም / How to Use", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("• ወደ ግራና ቀኝ በማንሸራተት ወራትን ይቀይሩ።", fontSize = 13.sp)
                Text("• የወሩን ርዕስ ወይም 'ዛሬ' የሚለውን በመጫን ወደ ዛሬ ይመለሱ።", fontSize = 13.sp)
                Text("• ማንኛውንም ቀን አንድ ጊዜ በመጫን የኢትዮጵያና የግሪጎሪያን ካርድ ይመልከቱ።", fontSize = 13.sp)
                Text("• ማንኛውንም ቀን በረጅሙ በመጫን በቀጥታ የግል ክንዋኔ ይመዝግቡ።", fontSize = 13.sp)
                Text("• ከታች ያለውን 'በዓላትና ዕቅዶች' በመጫን የወሩን በዓላትና ዕቅዶች ይክፈቱ።", fontSize = 13.sp)
                Text("• የግል መረጃዎ ሙሉ በሙሉ በስልክዎ ውስጥ ብቻ ይቀመጣል።", fontSize = 13.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("እሺ", color = HabeshaColors.GoldPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun ScreenTopBar(title: String, onOpenDrawer: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(HabeshaColors.GridDark)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onOpenDrawer) {
            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
        }
        Text(
            text = title,
            color = HabeshaColors.GoldPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(48.dp))
    }
}
