package com.habeshacalendar.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.habeshacalendar.core.CalendarCore
import com.habeshacalendar.model.AppSettings
import com.habeshacalendar.model.CalendarCell
import com.habeshacalendar.model.EtDate
import com.habeshacalendar.model.GcDate
import com.habeshacalendar.model.NationalHoliday
import com.habeshacalendar.model.UserEvent
import com.habeshacalendar.theme.HabeshaColors
import com.habeshacalendar.theme.monthHeroDrawable
import org.jetbrains.compose.resources.painterResource

@Composable
fun HomeScreen(
    viewMonth0: Int,
    viewYear: Int,
    todayEt: EtDate,
    todayGc: GcDate,
    settings: AppSettings,
    monthEvents: List<UserEvent>,
    onOpenDrawer: () -> Unit,
    onShiftMonth: (Int) -> Unit,
    onResetToday: () -> Unit,
    onLongPressDay: (EtDate) -> Unit,
    onOpenEventsTab: () -> Unit,
    onDrawerSoundCue: () -> Unit
) {
    var selectedCellForPopup by remember { mutableStateOf<CalendarCell?>(null) }
    var isBottomSheetOpen by remember { mutableStateOf(false) }
    var lastSwipeDir by remember { mutableStateOf(1) }

    val gridCells = remember(viewMonth0, viewYear, todayEt, monthEvents) {
        CalendarCore.buildMonthGrid(
            month0 = viewMonth0,
            etYear = viewYear,
            todayEt = todayEt,
            userEvents = monthEvents
        )
    }
    val monthHolidays = remember(viewMonth0, viewYear) {
        CalendarCore.getHolidaysInMonth(viewMonth0, viewYear)
    }

    val monthTitle = "${CalendarCore.ET_MONTHS_AMHARIC[viewMonth0]} ${CalendarCore.formatGeezYear(viewYear)}"
    val todayBanner = "ዛሬ: ${CalendarCore.ET_MONTHS_AMHARIC[todayEt.month0]} ${todayEt.day}, ${todayEt.year} | TODAY: ${CalendarCore.GC_MONTHS_SHORT[todayGc.month1 - 1]} ${todayGc.day}, ${todayGc.year}"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HabeshaColors.CanvasBlack)
            .navigationBarsPadding()
    ) {
        // 1. Hero Banner (weight 5f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(5f)
        ) {
            Image(
                painter = painterResource(monthHeroDrawable(viewMonth0)),
                contentDescription = CalendarCore.ET_MONTHS_AMHARIC[viewMonth0],
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Top bar with Hamburger + Prev/Next month arrows for convenient tapping
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(HabeshaColors.OverlayBlack50.copy(alpha = 0.35f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Open navigation drawer",
                        tint = Color.White
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = {
                            lastSwipeDir = -1
                            onShiftMonth(-1)
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(HabeshaColors.OverlayBlack50.copy(alpha = 0.35f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous month",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = {
                            lastSwipeDir = 1
                            onShiftMonth(1)
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(HabeshaColors.OverlayBlack50.copy(alpha = 0.35f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next month",
                            tint = Color.White
                        )
                    }
                }
            }

            // Bottom-pinned scrim overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    HabeshaColors.OverlayDark.copy(alpha = 0.72f),
                                    HabeshaColors.OverlayDark
                                )
                            )
                        )
                        .padding(top = 8.dp, bottom = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = monthTitle,
                        color = HabeshaColors.GoldPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable(onClick = onResetToday)
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                    Text(
                        text = todayBanner,
                        color = HabeshaColors.GoldPrimary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clickable(onClick = onResetToday)
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CalendarCore.ET_WEEKDAYS_LONG.forEach { dayName ->
                            Text(
                                text = dayName,
                                color = HabeshaColors.TextWeekday,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 2. Calendar Grid Area (weight 4.2f) with Holidays & Plans Sliding Drawer Overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(4.2f)
                .background(HabeshaColors.GridDark)
        ) {
            var dragAccumulator by remember { mutableFloatStateOf(0f) }

            AnimatedContent(
                targetState = viewYear * 13 + viewMonth0,
                transitionSpec = {
                    val dir = if (targetState >= initialState) 1 else -1
                    (slideInHorizontally { it * dir / 2 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it * dir / 2 } + fadeOut())
                },
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(viewMonth0, viewYear) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccumulator = 0f },
                            onHorizontalDrag = { _, dragAmount ->
                                dragAccumulator += dragAmount
                            },
                            onDragEnd = {
                                if (dragAccumulator < -70f) {
                                    lastSwipeDir = 1
                                    onShiftMonth(1)
                                } else if (dragAccumulator > 70f) {
                                    lastSwipeDir = -1
                                    onShiftMonth(-1)
                                }
                                dragAccumulator = 0f
                            }
                        )
                    }
            ) { _ ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (rowIdx in 0 until 6) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (colIdx in 0 until 7) {
                                val cell = gridCells[rowIdx * 7 + colIdx]
                                DayGridCell(
                                    cell = cell,
                                    useGeez = settings.useGeezInApp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onTap = {
                                        if (settings.dayClickPopupEnabled) {
                                            selectedCellForPopup = cell
                                        }
                                    },
                                    onLongPress = { onLongPressDay(cell.etDate) }
                                )
                            }
                        }
                    }
                }
            }

            // Sliding Bottom Drawer for Month Holidays & Plans
            androidx.compose.animation.AnimatedVisibility(
                visible = isBottomSheetOpen,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                HolidaysAndPlansDrawer(
                    month0 = viewMonth0,
                    etYear = viewYear,
                    holidays = monthHolidays,
                    events = monthEvents,
                    onClose = { isBottomSheetOpen = false },
                    onAddPlan = {
                        isBottomSheetOpen = false
                        onOpenEventsTab()
                    }
                )
            }
        }

        // 3. Bottom Handle Bar (weight 0.5f / min height)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(HabeshaColors.CanvasBlack)
                .clickable {
                    if (!isBottomSheetOpen) {
                        onDrawerSoundCue()
                    }
                    isBottomSheetOpen = !isBottomSheetOpen
                },
            contentAlignment = Alignment.Center
        ) {
            if (isBottomSheetOpen) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close holidays drawer",
                    tint = HabeshaColors.TextMuted,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(HabeshaColors.GridDark)
                        .padding(6.dp)
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropUp,
                        contentDescription = null,
                        tint = HabeshaColors.GoldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "በዓላትና ዕቅዶች",
                        color = HabeshaColors.GoldPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    selectedCellForPopup?.let { cell ->
        DayDetailDualCardDialog(
            cell = cell,
            eventsOnDay = monthEvents.filter {
                it.month0 == cell.etDate.month0 && it.day == cell.etDate.day &&
                    (!it.notifyThisYearOnly || it.year == cell.etDate.year)
            },
            onDismiss = { selectedCellForPopup = null },
            onAddEvent = {
                selectedCellForPopup = null
                onLongPressDay(cell.etDate)
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DayGridCell(
    cell: CalendarCell,
    useGeez: Boolean,
    modifier: Modifier = Modifier,
    onTap: () -> Unit,
    onLongPress: () -> Unit
) {
    val isHolidayOrSunday = cell.isSunday || cell.holidayTitles.isNotEmpty()
    val primaryColor = when {
        !cell.isCurrentMonth -> HabeshaColors.OverflowDay
        isHolidayOrSunday -> HabeshaColors.GoldPrimary
        else -> HabeshaColors.TextSecondary
    }
    val secondaryColor = when {
        !cell.isCurrentMonth -> HabeshaColors.OverflowDay
        isHolidayOrSunday -> HabeshaColors.GoldPrimary.copy(alpha = 0.85f)
        else -> HabeshaColors.TextMuted
    }

    val primaryText = if (useGeez) {
        CalendarCore.formatGeezDay(cell.etDate.day)
    } else {
        cell.etDate.day.toString()
    }

    Box(
        modifier = modifier
            .padding(2.dp)
            .clip(CircleShape)
            .then(
                if (cell.isToday) {
                    Modifier.border(2.dp, HabeshaColors.GoldPrimary, CircleShape)
                } else {
                    Modifier
                }
            )
            .combinedClickable(
                onClick = onTap,
                onLongClick = onLongPress
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = primaryText,
                    color = primaryColor,
                    fontSize = if (useGeez) 16.sp else 17.sp,
                    fontWeight = if (cell.isToday || isHolidayOrSunday) FontWeight.Bold else FontWeight.Medium,
                    lineHeight = 18.sp
                )
                Text(
                    text = cell.gcDate.day.toString(),
                    color = secondaryColor,
                    fontSize = 9.sp,
                    lineHeight = 10.sp
                )
            }
            if (cell.hasUserEvent && cell.isCurrentMonth) {
                Spacer(Modifier.width(2.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(HabeshaColors.GreenBadge)
                )
            }
        }
    }
}

@Composable
private fun HolidaysAndPlansDrawer(
    month0: Int,
    etYear: Int,
    holidays: List<NationalHoliday>,
    events: List<UserEvent>,
    onClose: () -> Unit,
    onAddPlan: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HabeshaColors.OverlayDark)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${CalendarCore.ET_MONTHS_AMHARIC[month0]} ${CalendarCore.formatGeezYear(etYear)} — በዓላትና ዕቅዶች",
                color = HabeshaColors.GoldPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "+ አዲስ ዕቅድ",
                color = HabeshaColors.TealAccent,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable(onClick = onAddPlan)
                    .padding(4.dp)
            )
        }
        Spacer(Modifier.height(8.dp))

        if (holidays.isEmpty() && events.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "በዚህ ወር ምንም ብሔራዊ ቀን ወይም የግል ክንዋኔ አልተገኘም።",
                    color = HabeshaColors.TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(holidays) { h ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(HabeshaColors.RowTint)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = HabeshaColors.GoldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${CalendarCore.ET_MONTHS_AMHARIC[h.etDate.month0]} ${CalendarCore.formatGeezDay(h.etDate.day)}/${h.etDate.day} • ${h.amharicTitle}",
                                color = HabeshaColors.GoldPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${h.weekdayNameAmharic} • ${h.englishTitle}",
                                color = HabeshaColors.TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
                items(events) { ev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(HabeshaColors.RowTint)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(HabeshaColors.GreenBadge)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ev.name,
                                color = HabeshaColors.TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            val minStr = ev.minute.toString().padStart(2, '0')
                            val placeStr = if (ev.place.isNotBlank()) " • ${ev.place}" else ""
                            Text(
                                text = "${CalendarCore.ET_MONTHS_AMHARIC[ev.month0]} ${ev.day} • ${ev.hour}:$minStr ${ev.magnitude.amharicLabel}$placeStr",
                                color = HabeshaColors.TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayDetailDualCardDialog(
    cell: CalendarCell,
    eventsOnDay: List<UserEvent>,
    onDismiss: () -> Unit,
    onAddEvent: () -> Unit
) {
    val et = cell.etDate
    val gc = cell.gcDate
    val etMonthName = CalendarCore.ET_MONTHS_AMHARIC[et.month0]
    val gcMonthName = CalendarCore.GC_MONTHS_LONG[gc.month1 - 1]
    val etWeekday = CalendarCore.ET_WEEKDAYS_LONG[CalendarCore.weekdayMon0(et)]
    val gcWeekday = CalendarCore.GC_WEEKDAYS_LONG[CalendarCore.weekdayMon0(gc)]

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(HabeshaColors.CanvasBlack.copy(alpha = 0.92f))
                .border(1.dp, HabeshaColors.BorderSubtle, RoundedCornerShape(14.dp))
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Left Card: Ethiopian
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(HabeshaColors.CanvasBlack)
                        .border(1.5.dp, HabeshaColors.GoldPrimary, RoundedCornerShape(10.dp))
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$etMonthName-${et.day}",
                        color = HabeshaColors.GoldPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = CalendarCore.formatGeezDay(et.day),
                        color = HabeshaColors.TextPrimary,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${et.year} ዓ.ም",
                        color = HabeshaColors.GoldPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = etWeekday,
                        color = HabeshaColors.TextMuted,
                        fontSize = 12.sp
                    )
                }

                // Right Card: Gregorian
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF2F2F2))
                        .border(1.5.dp, HabeshaColors.TealAccent, RoundedCornerShape(10.dp))
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = gcMonthName,
                        color = HabeshaColors.TealToday,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = gc.day.toString(),
                        color = HabeshaColors.CanvasBlack,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = gc.year.toString(),
                        color = HabeshaColors.TealToday,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = gcWeekday,
                        color = Color(0xFF444444),
                        fontSize = 12.sp
                    )
                }
            }

            if (cell.holidayTitles.isNotEmpty() || eventsOnDay.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(HabeshaColors.GridDark)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    cell.holidayTitles.forEach { title ->
                        Text(
                            text = "★ $title",
                            color = HabeshaColors.GoldPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    eventsOnDay.forEach { ev ->
                        val minStr = ev.minute.toString().padStart(2, '0')
                        Text(
                            text = "• ${ev.name} (${ev.hour}:$minStr ${ev.magnitude.amharicLabel})",
                            color = HabeshaColors.GreenBadge,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "+ አዲስ ክንዋኔ",
                    color = HabeshaColors.TealAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable(onClick = onAddEvent)
                        .padding(6.dp)
                )
                Text(
                    text = "ዝጋ",
                    color = HabeshaColors.TextMuted,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(6.dp)
                )
            }
        }
    }
}
