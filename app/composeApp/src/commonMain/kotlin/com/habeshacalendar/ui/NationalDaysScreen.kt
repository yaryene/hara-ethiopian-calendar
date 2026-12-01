package com.habeshacalendar.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.habeshacalendar.core.CalendarCore
import com.habeshacalendar.model.NationalHoliday
import com.habeshacalendar.theme.HabeshaColors
import com.habeshacalendar.theme.monthHeroDrawable
import org.jetbrains.compose.resources.painterResource

@Composable
fun NationalDaysScreen(
    initialYear: Int,
    onOpenDrawer: () -> Unit
) {
    var year by remember { mutableIntStateOf(initialYear) }
    val holidays = remember(year) { CalendarCore.getHolidaysForYear(year) }
    var selectedHoliday by remember { mutableStateOf<NationalHoliday?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HabeshaColors.CanvasBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Year Selector Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HabeshaColors.GridDark)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "<<",
                    color = HabeshaColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { year -= 1 }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
                Text(
                    text = "${CalendarCore.formatGeezYear(year)} - ዓ.ም",
                    color = HabeshaColors.GoldPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = ">>",
                    color = HabeshaColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { year += 1 }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Spacer(Modifier.size(40.dp))
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(holidays) { holiday ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(HabeshaColors.GridDark)
                        .clickable { selectedHoliday = holiday }
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Details",
                        tint = HabeshaColors.TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = holiday.amharicTitle,
                        color = HabeshaColors.GoldPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${holiday.weekdayNameAmharic}, ${CalendarCore.ET_MONTHS_AMHARIC[holiday.etDate.month0]} ${holiday.etDate.day}",
                        color = HabeshaColors.GoldPrimary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }

    selectedHoliday?.let { holiday ->
        HolidayDetailDialog(
            holiday = holiday,
            onDismiss = { selectedHoliday = null }
        )
    }
}

@Composable
private fun HolidayDetailDialog(
    holiday: NationalHoliday,
    onDismiss: () -> Unit
) {
    val gc = CalendarCore.ecToGc(holiday.etDate)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(HabeshaColors.GridDark)
                .border(1.dp, HabeshaColors.GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                Image(
                    painter = painterResource(monthHeroDrawable(holiday.etDate.month0)),
                    contentDescription = holiday.amharicTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(HabeshaColors.OverlayDark)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = holiday.amharicTitle,
                    color = HabeshaColors.GoldPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${holiday.weekdayNameAmharic}፣ ${CalendarCore.ET_MONTHS_AMHARIC[holiday.etDate.month0]} ${holiday.etDate.day}, ${holiday.etDate.year} ዓ.ም • ${CalendarCore.formatGcFull(gc)}",
                    color = HabeshaColors.TealAccent,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = holiday.descriptionAmharic,
                    color = HabeshaColors.TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
            }
        }
    }
}
