package com.habeshacalendar.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habeshacalendar.core.CalendarCore
import com.habeshacalendar.model.EtDate
import com.habeshacalendar.theme.HabeshaColors
import com.habeshacalendar.theme.monthHeroDrawable
import org.jetbrains.compose.resources.painterResource

@Composable
fun YearScreen(
    initialYear: Int,
    todayEt: EtDate,
    useGeez: Boolean,
    onOpenDrawer: () -> Unit,
    onSelectMonth: (month0: Int, year: Int) -> Unit
) {
    var year by remember { mutableIntStateOf(initialYear) }
    val yearHolidays = remember(year) { CalendarCore.getHolidaysForYear(year) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HabeshaColors.CanvasBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header Bar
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

        // Staggered 13-month list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(13) { month0 ->
                val monthHolidays = yearHolidays.filter { it.etDate.month0 == month0 }
                val isOdd = month0 % 2 == 1
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .background(HabeshaColors.GridDark)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isOdd) {
                        YearMonthHeroCard(
                            month0 = month0,
                            holidays = monthHolidays,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onJump = { onSelectMonth(month0, year) }
                        )
                        YearMonthMiniGrid(
                            month0 = month0,
                            year = year,
                            todayEt = todayEt,
                            useGeez = useGeez,
                            holidayDays = monthHolidays.map { it.etDate.day }.toSet(),
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onJump = { onSelectMonth(month0, year) }
                        )
                    } else {
                        YearMonthMiniGrid(
                            month0 = month0,
                            year = year,
                            todayEt = todayEt,
                            useGeez = useGeez,
                            holidayDays = monthHolidays.map { it.etDate.day }.toSet(),
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onJump = { onSelectMonth(month0, year) }
                        )
                        YearMonthHeroCard(
                            month0 = month0,
                            holidays = monthHolidays,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onJump = { onSelectMonth(month0, year) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun YearMonthHeroCard(
    month0: Int,
    holidays: List<com.habeshacalendar.model.NationalHoliday>,
    modifier: Modifier = Modifier,
    onJump: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .combinedClickable(
                onClick = onJump,
                onLongClick = onJump
            )
    ) {
        Image(
            painter = painterResource(monthHeroDrawable(month0)),
            contentDescription = CalendarCore.ET_MONTHS_AMHARIC[month0],
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().alpha(0.85f)
        )
        if (holidays.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .background(HabeshaColors.OverlayBlack50)
                    .padding(6.dp)
            ) {
                holidays.take(2).forEach { h ->
                    Text(
                        text = "${CalendarCore.ET_MONTHS_SHORT_AMHARIC[month0]} ${h.etDate.day}: ${h.amharicTitle}",
                        color = HabeshaColors.GoldPrimary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun YearMonthMiniGrid(
    month0: Int,
    year: Int,
    todayEt: EtDate,
    useGeez: Boolean,
    holidayDays: Set<Int>,
    modifier: Modifier = Modifier,
    onJump: () -> Unit
) {
    val firstJdn = CalendarCore.etToJdn(1, month0, year)
    val startOffset = CalendarCore.weekdayMon0FromJdn(firstJdn)
    val daysCount = CalendarCore.etMonthDays(month0, year)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(HabeshaColors.CanvasBlack)
            .combinedClickable(onClick = onJump, onLongClick = onJump)
            .padding(6.dp)
    ) {
        Text(
            text = CalendarCore.ET_MONTHS_AMHARIC[month0],
            color = HabeshaColors.GoldPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(3.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            CalendarCore.ET_WEEKDAYS_SHORT.forEach { w ->
                Text(
                    text = w,
                    color = HabeshaColors.TextWeekday,
                    fontSize = 9.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        for (row in 0 until 6) {
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (col in 0 until 7) {
                    val idx = row * 7 + col
                    val dayNum = idx - startOffset + 1
                    if (dayNum in 1..daysCount) {
                        val isToday = year == todayEt.year && month0 == todayEt.month0 && dayNum == todayEt.day
                        val isGold = col == 6 || holidayDays.contains(dayNum)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (isToday) Modifier.border(1.dp, HabeshaColors.GoldPrimary, CircleShape)
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (useGeez) CalendarCore.formatGeezDay(dayNum) else dayNum.toString(),
                                color = if (isGold) HabeshaColors.GoldPrimary else HabeshaColors.TextSecondary,
                                fontSize = 9.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
