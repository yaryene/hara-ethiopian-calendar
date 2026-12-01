package com.habeshacalendar.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habeshacalendar.core.CalendarCore
import com.habeshacalendar.model.EtDate
import com.habeshacalendar.model.GcDate
import com.habeshacalendar.theme.HabeshaColors

@Composable
fun ConverterScreen(
    todayEt: EtDate,
    todayGc: GcDate,
    onOpenDrawer: () -> Unit
) {
    var etDate by remember { mutableStateOf(todayEt) }
    var gcDate by remember { mutableStateOf(todayGc) }

    fun updateFromEt(newEt: EtDate) {
        val clampedDay = newEt.day.coerceIn(1, CalendarCore.etMonthDays(newEt.month0, newEt.year))
        val normalized = newEt.copy(day = clampedDay)
        etDate = normalized
        gcDate = CalendarCore.ecToGc(normalized)
    }

    fun updateFromGc(newGc: GcDate) {
        val clampedDay = newGc.day.coerceIn(1, CalendarCore.gcMonthDays(newGc.month1, newGc.year))
        val normalized = newGc.copy(day = clampedDay)
        gcDate = normalized
        etDate = CalendarCore.gcToEc(normalized)
    }

    val (diffYears, diffMonths, diffDays) = remember(gcDate, todayGc) {
        CalendarCore.computeDateDelta(gcDate, todayGc)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HabeshaColors.CanvasBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
            }
            Text(
                text = "የቀን መቀየሪያ / Date Convertor",
                color = HabeshaColors.TextDim,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.size(48.dp))
        }

        Spacer(Modifier.height(10.dp))

        // Ethiopian Picker Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "ኢት",
                color = HabeshaColors.GoldPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            WheelColumn(
                label = "ወር",
                displayValue = CalendarCore.ET_MONTHS_AMHARIC[etDate.month0],
                prevValue = CalendarCore.ET_MONTHS_AMHARIC[(etDate.month0 + 12) % 13],
                nextValue = CalendarCore.ET_MONTHS_AMHARIC[(etDate.month0 + 1) % 13],
                modifier = Modifier.weight(2f),
                onStep = { delta ->
                    val nextM = (etDate.month0 + delta + 13) % 13
                    updateFromEt(etDate.copy(month0 = nextM))
                }
            )
            WheelColumn(
                label = "ቀን",
                displayValue = etDate.day.toString(),
                prevValue = let {
                    val max = CalendarCore.etMonthDays(etDate.month0, etDate.year)
                    if (etDate.day == 1) max.toString() else (etDate.day - 1).toString()
                },
                nextValue = let {
                    val max = CalendarCore.etMonthDays(etDate.month0, etDate.year)
                    if (etDate.day >= max) "1" else (etDate.day + 1).toString()
                },
                modifier = Modifier.weight(1.2f),
                onStep = { delta ->
                    val max = CalendarCore.etMonthDays(etDate.month0, etDate.year)
                    val nextD = ((etDate.day - 1 + delta + max) % max) + 1
                    updateFromEt(etDate.copy(day = nextD))
                }
            )
            WheelColumn(
                label = "ዓመት",
                displayValue = etDate.year.toString(),
                prevValue = (etDate.year - 1).toString(),
                nextValue = (etDate.year + 1).toString(),
                modifier = Modifier.weight(1.5f),
                onStep = { delta ->
                    updateFromEt(etDate.copy(year = (etDate.year + delta).coerceIn(1900, 2100)))
                }
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = CalendarCore.formatEtFull(etDate),
            color = HabeshaColors.TealAccent,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End
        )

        Spacer(Modifier.height(16.dp))

        // Gregorian Picker Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "GC",
                color = HabeshaColors.GoldPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            WheelColumn(
                label = "Month",
                displayValue = CalendarCore.GC_MONTHS_LONG[gcDate.month1 - 1],
                prevValue = CalendarCore.GC_MONTHS_LONG[(gcDate.month1 - 2 + 12) % 12],
                nextValue = CalendarCore.GC_MONTHS_LONG[gcDate.month1 % 12],
                modifier = Modifier.weight(2f),
                onStep = { delta ->
                    val nextM = ((gcDate.month1 - 1 + delta + 12) % 12) + 1
                    updateFromGc(gcDate.copy(month1 = nextM))
                }
            )
            WheelColumn(
                label = "Day",
                displayValue = gcDate.day.toString(),
                prevValue = let {
                    val max = CalendarCore.gcMonthDays(gcDate.month1, gcDate.year)
                    if (gcDate.day == 1) max.toString() else (gcDate.day - 1).toString()
                },
                nextValue = let {
                    val max = CalendarCore.gcMonthDays(gcDate.month1, gcDate.year)
                    if (gcDate.day >= max) "1" else (gcDate.day + 1).toString()
                },
                modifier = Modifier.weight(1.2f),
                onStep = { delta ->
                    val max = CalendarCore.gcMonthDays(gcDate.month1, gcDate.year)
                    val nextD = ((gcDate.day - 1 + delta + max) % max) + 1
                    updateFromGc(gcDate.copy(day = nextD))
                }
            )
            WheelColumn(
                label = "Year",
                displayValue = gcDate.year.toString(),
                prevValue = (gcDate.year - 1).toString(),
                nextValue = (gcDate.year + 1).toString(),
                modifier = Modifier.weight(1.5f),
                onStep = { delta ->
                    updateFromGc(gcDate.copy(year = (gcDate.year + delta).coerceIn(1908, 2108)))
                }
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = CalendarCore.formatGcFull(gcDate),
            color = HabeshaColors.TealAccent,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End
        )

        Spacer(Modifier.height(24.dp))

        // Age / Duration Delta Block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(HabeshaColors.GridDark)
                .border(1.dp, HabeshaColors.BorderSubtle, RoundedCornerShape(12.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "ከዛሬ ያለው ልዩነት / Duration from Today",
                color = HabeshaColors.TextMuted,
                fontSize = 12.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DurationCounter("ዓመት", diffYears)
                DurationCounter("ወር", diffMonths)
                DurationCounter("ቀን", diffDays)
            }
        }

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = {
                    etDate = todayEt
                    gcDate = todayGc
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = HabeshaColors.TealAccent,
                    contentColor = Color.White
                )
            ) {
                Text(text = "ዛሬ/TODAY", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WheelColumn(
    label: String,
    displayValue: String,
    prevValue: String,
    nextValue: String,
    modifier: Modifier = Modifier,
    onStep: (Int) -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(HabeshaColors.InputSurface)
            .border(1.dp, HabeshaColors.BorderSubtle, RoundedCornerShape(8.dp))
            .padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, color = HabeshaColors.TextDim, fontSize = 10.sp)
        Icon(
            imageVector = Icons.Default.KeyboardArrowUp,
            contentDescription = "Decrease $label",
            tint = HabeshaColors.TextMuted,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onStep(-1) }
                .padding(vertical = 2.dp)
        )
        Text(
            text = prevValue,
            color = HabeshaColors.TextDim,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = displayValue,
            color = HabeshaColors.GoldPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(vertical = 3.dp)
        )
        Text(
            text = nextValue,
            color = HabeshaColors.TextDim,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = "Increase $label",
            tint = HabeshaColors.TextMuted,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onStep(1) }
                .padding(vertical = 2.dp)
        )
    }
}

@Composable
private fun DurationCounter(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            color = HabeshaColors.TextPrimary,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = HabeshaColors.GoldPrimary,
            fontSize = 13.sp
        )
    }
}
