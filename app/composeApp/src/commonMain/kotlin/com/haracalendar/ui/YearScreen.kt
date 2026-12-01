package com.haracalendar.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haracalendar.core.CalendarCore
import com.haracalendar.localization.HaraStrings
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppSettings
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.EtDate
import com.haracalendar.model.GcDate
import com.haracalendar.model.NationalHoliday
import com.haracalendar.theme.HaraPalette
import com.haracalendar.theme.HaraRadius
import com.haracalendar.theme.HaraSpacing
import com.haracalendar.theme.HaraTheme
import com.haracalendar.theme.monthHeroDrawable
import com.haracalendar.ui.components.HaraCalendarSystemPill
import com.haracalendar.ui.components.HaraCard
import com.haracalendar.ui.components.HaraTopBar
import org.jetbrains.compose.resources.painterResource

@Composable
fun YearScreen(
    initialEtYear: Int,
    initialGcYear: Int,
    todayEt: EtDate,
    todayGc: GcDate,
    settings: AppSettings,
    onOpenDrawer: () -> Unit,
    onChangeCalendarSystem: (CalendarSystem) -> Unit,
    onSelectEtMonth: (month0: Int, year: Int) -> Unit,
    onSelectGcMonth: (month1: Int, year: Int) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val isEthiopian = settings.calendarSystem == CalendarSystem.ETHIOPIAN

    var etYear by remember { mutableIntStateOf(initialEtYear) }
    var gcYear by remember { mutableIntStateOf(initialGcYear) }

    val etYearHolidays = remember(etYear) { CalendarCore.getHolidaysForYear(etYear) }
    val gcYearHolidays = remember(gcYear) { CalendarCore.getHolidaysForGcYear(gcYear) }

    val yearDisplayTitle = if (isEthiopian) {
        val yr = if (settings.useGeezInApp) CalendarCore.formatGeezYear(etYear) else etYear.toString()
        "$yr ${strings.yearSuffixEc}"
    } else {
        "$gcYear ${strings.yearSuffixGc}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        HaraTopBar(
            title = strings.yearOverviewTitle,
            subtitle = strings.tapMonthHint,
            onOpenDrawer = onOpenDrawer,
            menuContentDescription = strings.menuOpenDesc,
            trailingContent = {
                HaraCalendarSystemPill(
                    activeSystem = settings.calendarSystem,
                    ethiopianLabel = strings.ethiopianShort,
                    gregorianLabel = strings.gregorianShort,
                    onSelect = onChangeCalendarSystem
                )
            }
        )

        // Year Stepper Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(tokens.surfaceElevated)
                .padding(horizontal = HaraSpacing.md, vertical = HaraSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { if (isEthiopian) etYear -= 1 else gcYear -= 1 },
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = strings.prevMonthDesc,
                    tint = tokens.textPrimary
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = yearDisplayTitle,
                    color = tokens.warmGoldText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                val pairedSubtitle = if (isEthiopian) {
                    "${etYear + 7} – ${etYear + 8} GC"
                } else {
                    "${gcYear - 8} – ${gcYear - 7} ${strings.yearSuffixEc}"
                }
                Text(
                    text = pairedSubtitle,
                    color = tokens.textMuted,
                    fontSize = 11.sp
                )
            }
            IconButton(
                onClick = { if (isEthiopian) etYear += 1 else gcYear += 1 },
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = strings.nextMonthDesc,
                    tint = tokens.textPrimary
                )
            }
        }

        val monthCount = if (isEthiopian) 13 else 12
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = HaraSpacing.sm, vertical = HaraSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(HaraSpacing.sm)
        ) {
            items(monthCount) { index ->
                val isOdd = index % 2 == 1
                val holidaysInMonth = if (isEthiopian) {
                    etYearHolidays.filter { it.etDate.month0 == index }
                } else {
                    gcYearHolidays.filter { CalendarCore.ecToGc(it.etDate).month1 == index + 1 }
                }
                val heroIdx = if (isEthiopian) index else CalendarCore.heroMonthIndexForGcMonth(index + 1)
                val onJump: () -> Unit = {
                    if (isEthiopian) onSelectEtMonth(index, etYear) else onSelectGcMonth(index + 1, gcYear)
                }

                HaraCard(contentPadding = HaraSpacing.xs) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp),
                        horizontalArrangement = Arrangement.spacedBy(HaraSpacing.xs)
                    ) {
                        if (isOdd) {
                            YearMonthHeroCard(
                                heroMonth0 = heroIdx,
                                holidays = holidaysInMonth,
                                language = settings.language,
                                isEthiopian = isEthiopian,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                onJump = onJump
                            )
                            YearMonthMiniGrid(
                                isEthiopian = isEthiopian,
                                monthIndex0 = index,
                                year = if (isEthiopian) etYear else gcYear,
                                todayEt = todayEt,
                                todayGc = todayGc,
                                useGeez = settings.useGeezInApp,
                                language = settings.language,
                                holidayDays = holidaysInMonth.map {
                                    if (isEthiopian) it.etDate.day else CalendarCore.ecToGc(it.etDate).day
                                }.toSet(),
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                onJump = onJump
                            )
                        } else {
                            YearMonthMiniGrid(
                                isEthiopian = isEthiopian,
                                monthIndex0 = index,
                                year = if (isEthiopian) etYear else gcYear,
                                todayEt = todayEt,
                                todayGc = todayGc,
                                useGeez = settings.useGeezInApp,
                                language = settings.language,
                                holidayDays = holidaysInMonth.map {
                                    if (isEthiopian) it.etDate.day else CalendarCore.ecToGc(it.etDate).day
                                }.toSet(),
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                onJump = onJump
                            )
                            YearMonthHeroCard(
                                heroMonth0 = heroIdx,
                                holidays = holidaysInMonth,
                                language = settings.language,
                                isEthiopian = isEthiopian,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                onJump = onJump
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun YearMonthHeroCard(
    heroMonth0: Int,
    holidays: List<NationalHoliday>,
    language: AppLanguage,
    isEthiopian: Boolean,
    modifier: Modifier = Modifier,
    onJump: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(HaraRadius.md))
            .combinedClickable(onClick = onJump, onLongClick = onJump)
    ) {
        Image(
            painter = painterResource(monthHeroDrawable(heroMonth0)),
            contentDescription = CalendarCore.landmarkForMonth(heroMonth0, language),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            HaraPalette.AbbayBlue950.copy(alpha = 0.65f),
                            Color.Transparent,
                            HaraPalette.AbbayBlue950.copy(alpha = 0.55f)
                        )
                    )
                )
        )
        if (holidays.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                holidays.take(2).forEach { h ->
                    val dayNum = if (isEthiopian) h.etDate.day else CalendarCore.ecToGc(h.etDate).day
                    val title = if (language == AppLanguage.AMHARIC) h.amharicTitle else h.englishTitle
                    Text(
                        text = "★ $dayNum • $title",
                        color = HaraPalette.WarmGold400,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (heroMonth0 == 1 || heroMonth0 == 9 || heroMonth0 == 12) {
            Text(
                text = CalendarCore.landmarkForMonth(heroMonth0, language),
                color = HaraPalette.WarmGold400,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun YearMonthMiniGrid(
    isEthiopian: Boolean,
    monthIndex0: Int,
    year: Int,
    todayEt: EtDate,
    todayGc: GcDate,
    useGeez: Boolean,
    language: AppLanguage,
    holidayDays: Set<Int>,
    modifier: Modifier = Modifier,
    onJump: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val firstJdn = if (isEthiopian) {
        CalendarCore.etToJdn(1, monthIndex0, year)
    } else {
        CalendarCore.gcToJdn(1, monthIndex0 + 1, year)
    }
    val startOffset = CalendarCore.weekdayMon0FromJdn(firstJdn)
    val daysCount = if (isEthiopian) {
        CalendarCore.etMonthDays(monthIndex0, year)
    } else {
        CalendarCore.gcMonthDays(monthIndex0 + 1, year)
    }
    val monthTitle = if (isEthiopian) {
        CalendarCore.etMonthName(monthIndex0, language)
    } else {
        CalendarCore.GC_MONTHS_LONG[monthIndex0]
    }
    val weekdays = if (language == AppLanguage.AMHARIC) {
        CalendarCore.ET_WEEKDAYS_SHORT
    } else {
        listOf("M", "T", "W", "T", "F", "S", "S")
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(HaraRadius.md))
            .background(tokens.surfaceElevated)
            .combinedClickable(onClick = onJump, onLongClick = onJump)
            .padding(6.dp)
    ) {
        Text(
            text = monthTitle,
            color = tokens.warmGoldText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(3.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdays.forEachIndexed { idx, w ->
                Text(
                    text = w,
                    color = if (idx == 6) tokens.sundayText else tokens.textMuted,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.SemiBold,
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
                        val isToday = if (isEthiopian) {
                            year == todayEt.year && monthIndex0 == todayEt.month0 && dayNum == todayEt.day
                        } else {
                            year == todayGc.year && (monthIndex0 + 1) == todayGc.month1 && dayNum == todayGc.day
                        }
                        val isGold = col == 6 || holidayDays.contains(dayNum)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (isToday) {
                                        Modifier
                                            .clip(CircleShape)
                                            .background(tokens.todayFill)
                                            .border(1.dp, tokens.todayBorder, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isEthiopian && useGeez) CalendarCore.formatGeezDay(dayNum) else dayNum.toString(),
                                color = when {
                                    isToday -> tokens.onAbbayBlue
                                    isGold -> tokens.sundayText
                                    else -> tokens.textPrimary
                                },
                                fontSize = 9.sp,
                                fontWeight = if (isToday || isGold) FontWeight.Bold else FontWeight.Normal,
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
