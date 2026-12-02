package com.haracalendar.ui

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.haracalendar.core.AnniversaryCore
import com.haracalendar.core.BirthdayCore
import com.haracalendar.core.CalendarCore
import com.haracalendar.core.ProductivityCore
import com.haracalendar.localization.HaraStrings
import com.haracalendar.model.AnniversaryEntry
import com.haracalendar.model.AnniversaryOccurrence
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppSettings
import com.haracalendar.model.BirthdayEntry
import com.haracalendar.model.BirthdayOccurrence
import com.haracalendar.model.CalendarCell
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.DateNote
import com.haracalendar.model.EtDate
import com.haracalendar.model.GcDate
import com.haracalendar.model.Habit
import com.haracalendar.model.NationalHoliday
import com.haracalendar.model.TodoItem
import com.haracalendar.model.UserEvent
import com.haracalendar.theme.HaraPalette
import com.haracalendar.theme.HaraRadius
import com.haracalendar.theme.HaraSpacing
import com.haracalendar.theme.HaraTheme
import com.haracalendar.theme.monthHeroDrawable
import com.haracalendar.ui.components.HaraCalendarSystemPill
import com.haracalendar.ui.components.HaraEmptyState
import com.haracalendar.ui.components.HaraStatusPill
import com.haracalendar.ui.components.TiletMotifStrip
import org.jetbrains.compose.resources.painterResource

@Composable
fun HomeScreen(
    viewMonth0: Int,
    viewYear: Int,
    gcViewMonth1: Int,
    gcViewYear: Int,
    todayEt: EtDate,
    todayGc: GcDate,
    settings: AppSettings,
    allEvents: List<UserEvent>,
    todos: List<TodoItem> = emptyList(),
    habits: List<Habit> = emptyList(),
    dateNotes: List<DateNote> = emptyList(),
    birthdays: List<BirthdayEntry> = emptyList(),
    anniversaries: List<AnniversaryEntry> = emptyList(),
    onOpenDrawer: () -> Unit,
    onShiftMonth: (Int) -> Unit,
    onResetToday: () -> Unit,
    onChangeCalendarSystem: (CalendarSystem) -> Unit,
    onLongPressDay: (EtDate) -> Unit,
    onOpenEventsTab: () -> Unit,
    onOpenProductivity: () -> Unit = {},
    onOpenPlannerForDate: (EtDate) -> Unit = {},
    onOpenNotesForDate: (EtDate) -> Unit = {},
    onAddDateNote: (DateNote) -> Unit = {},
    onUpdateDateNote: (DateNote) -> Unit = {},
    onDeleteDateNote: (Long) -> Unit = {},
    onOpenBirthdays: () -> Unit = {},
    onOpenAnniversaries: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onDrawerSoundCue: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val isEthiopianMode = settings.calendarSystem == CalendarSystem.ETHIOPIAN
    val todayJdnHome = remember(todayEt) { CalendarCore.etToJdn(todayEt.day, todayEt.month0, todayEt.year) }

    var selectedCellForPopup by remember { mutableStateOf<CalendarCell?>(null) }
    var noteDialogTargetJdn by remember { mutableStateOf<Int?>(null) }
    var editingNote by remember { mutableStateOf<DateNote?>(null) }
    var isBottomSheetOpen by remember { mutableStateOf(false) }

    val dateNoteJdns = remember(dateNotes) { ProductivityCore.noteDateJdnSet(dateNotes) }

    val gridCells = remember(isEthiopianMode, viewMonth0, viewYear, gcViewMonth1, gcViewYear, todayEt, todayGc, allEvents, dateNoteJdns, birthdays, anniversaries) {
        if (isEthiopianMode) {
            CalendarCore.buildMonthGrid(
                month0 = viewMonth0,
                etYear = viewYear,
                todayEt = todayEt,
                userEvents = allEvents,
                dateNoteJdns = dateNoteJdns,
                birthdays = birthdays,
                anniversaries = anniversaries
            )
        } else {
            CalendarCore.buildGregorianMonthGrid(
                month1 = gcViewMonth1,
                gcYear = gcViewYear,
                todayGc = todayGc,
                userEvents = allEvents,
                dateNoteJdns = dateNoteJdns,
                birthdays = birthdays,
                anniversaries = anniversaries
            )
        }
    }

    val monthHolidays = remember(isEthiopianMode, viewMonth0, viewYear, gcViewMonth1, gcViewYear) {
        if (isEthiopianMode) {
            CalendarCore.getHolidaysInMonth(viewMonth0, viewYear)
        } else {
            CalendarCore.getHolidaysInGcMonth(gcViewMonth1, gcViewYear)
        }
    }

    val monthEvents = remember(isEthiopianMode, viewMonth0, viewYear, gcViewMonth1, gcViewYear, allEvents, gridCells) {
        if (isEthiopianMode) {
            allEvents.filter {
                it.month0 == viewMonth0 && (!it.notifyThisYearOnly || it.year == viewYear)
            }
        } else {
            val currentEtDatesInGrid = gridCells.filter { it.isCurrentMonth }.map { it.etDate }.toSet()
            allEvents.filter { ev ->
                currentEtDatesInGrid.any { et ->
                    ev.month0 == et.month0 && ev.day == et.day && (!ev.notifyThisYearOnly || ev.year == et.year)
                }
            }
        }
    }

    val heroMonth0 = if (isEthiopianMode) viewMonth0 else CalendarCore.heroMonthIndexForGcMonth(gcViewMonth1)
    val landmark = CalendarCore.landmarkForMonth(heroMonth0, settings.language)

    val monthTitle = if (isEthiopianMode) {
        val monthName = CalendarCore.etMonthName(viewMonth0, settings.language)
        val yearLabel = if (settings.useGeezInApp) {
            CalendarCore.formatGeezYear(viewYear)
        } else {
            viewYear.toString()
        }
        val suffix = if (settings.language == AppLanguage.AMHARIC) "ዓ.ም" else "EC"
        "$monthName $yearLabel $suffix"
    } else {
        "${CalendarCore.GC_MONTHS_LONG[gcViewMonth1 - 1]} $gcViewYear"
    }

    val secondarySpanTitle = remember(isEthiopianMode, gridCells, settings.language) {
        val activeCells = gridCells.filter { it.isCurrentMonth }
        val first = activeCells.firstOrNull()
        val last = activeCells.lastOrNull()
        if (first == null || last == null) {
            ""
        } else if (isEthiopianMode) {
            val m1 = CalendarCore.GC_MONTHS_SHORT[first.gcDate.month1 - 1]
            val m2 = CalendarCore.GC_MONTHS_SHORT[last.gcDate.month1 - 1]
            if (first.gcDate.year == last.gcDate.year) {
                if (m1 == m2) "$m1 ${first.gcDate.year}" else "$m1 – $m2 ${last.gcDate.year}"
            } else {
                "$m1 ${first.gcDate.year} – $m2 ${last.gcDate.year}"
            }
        } else {
            val em1 = CalendarCore.etMonthName(first.etDate.month0, settings.language)
            val em2 = CalendarCore.etMonthName(last.etDate.month0, settings.language)
            val suffix = if (settings.language == AppLanguage.AMHARIC) "ዓ.ም" else "EC"
            if (first.etDate.year == last.etDate.year) {
                if (em1 == em2) "$em1 ${first.etDate.year} $suffix" else "$em1 – $em2 ${last.etDate.year} $suffix"
            } else {
                "$em1 ${first.etDate.year} – $em2 ${last.etDate.year} $suffix"
            }
        }
    }

    val todayBanner = remember(todayEt, todayGc, settings.language) {
        val etMonth = CalendarCore.etMonthName(todayEt.month0, settings.language)
        val gcMonth = CalendarCore.GC_MONTHS_SHORT[todayGc.month1 - 1]
        "${strings.todayChip}: $etMonth ${todayEt.day}, ${todayEt.year} • $gcMonth ${todayGc.day}, ${todayGc.year}"
    }

    val weekdayLabels = remember(settings.language) {
        if (settings.language == AppLanguage.AMHARIC) {
            CalendarCore.ET_WEEKDAYS_LONG
        } else {
            CalendarCore.GC_WEEKDAYS_SHORT
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvas)
            .navigationBarsPadding()
    ) {
        // 1. Hero Banner (weight 4.6f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(4.6f)
        ) {
            Image(
                painter = painterResource(monthHeroDrawable(heroMonth0)),
                contentDescription = landmark,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Top subtle gradient scrim for controls legibility
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(HaraPalette.AbbayBlue950.copy(alpha = 0.72f), Color.Transparent)
                        )
                    )
            )

            // Top Controls Row: Drawer | EC/GC Switcher | Prev/Next
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = HaraSpacing.sm, vertical = HaraSpacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(HaraPalette.AbbayBlue950.copy(alpha = 0.58f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = strings.menuOpenDesc,
                        tint = Color.White
                    )
                }

                HaraCalendarSystemPill(
                    activeSystem = settings.calendarSystem,
                    ethiopianLabel = strings.ethiopianShort,
                    gregorianLabel = strings.gregorianShort,
                    onSelect = onChangeCalendarSystem,
                    onHeroOverlay = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { onShiftMonth(-1) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(HaraPalette.AbbayBlue950.copy(alpha = 0.58f))
                            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = strings.prevMonthDesc,
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = { onShiftMonth(1) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(HaraPalette.AbbayBlue950.copy(alpha = 0.58f))
                            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = strings.nextMonthDesc,
                            tint = Color.White
                        )
                    }
                }
            }

            // Bottom-pinned scrim with Month Title, Today Pill, Landmark & Weekdays
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                HaraPalette.AbbayBlue950.copy(alpha = 0.80f),
                                HaraPalette.AbbayBlue950.copy(alpha = 0.96f)
                            )
                        )
                    )
                    .padding(top = HaraSpacing.xl, bottom = HaraSpacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val showLandmarkCaption = landmark.isNotBlank() &&
                    (settings.language == AppLanguage.ENGLISH || heroMonth0 == 1 || heroMonth0 == 9 || heroMonth0 == 12)
                if (showLandmarkCaption) {
                    Text(
                        text = landmark,
                        color = HaraPalette.SoftIvory200,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                }

                Text(
                    text = monthTitle,
                    color = HaraPalette.WarmGold400,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable(onClick = onResetToday)
                        .padding(horizontal = HaraSpacing.md)
                )

                if (secondarySpanTitle.isNotBlank()) {
                    Text(
                        text = secondarySpanTitle,
                        color = HaraPalette.LakeTana100,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(HaraRadius.pill))
                        .background(HaraPalette.AbbayBlue700.copy(alpha = 0.85f))
                        .border(1.dp, HaraPalette.WarmGold400.copy(alpha = 0.45f), RoundedCornerShape(HaraRadius.pill))
                        .clickable(onClick = onResetToday)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = todayBanner,
                        color = HaraPalette.SoftIvory50,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(HaraSpacing.sm))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = HaraSpacing.xs),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    weekdayLabels.forEachIndexed { idx, dayName ->
                        Text(
                            text = dayName,
                            color = if (idx == 6) HaraPalette.WarmGold400 else HaraPalette.SoftIvory100,
                            fontSize = 11.sp,
                            fontWeight = if (idx == 6) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        TiletMotifStrip(height = 3.dp)

        // 2. Calendar Grid Area (weight 4.5f) with Holidays & Plans Sliding Drawer Overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(4.5f)
                .background(tokens.surface)
        ) {
            var dragAccumulator by remember { mutableFloatStateOf(0f) }
            val transitionKey = if (isEthiopianMode) {
                viewYear * 13 + viewMonth0
            } else {
                1_000_000 + gcViewYear * 12 + gcViewMonth1
            }

            AnimatedContent(
                targetState = transitionKey,
                transitionSpec = {
                    val dir = if (targetState >= initialState) 1 else -1
                    (slideInHorizontally { it * dir / 2 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it * dir / 2 } + fadeOut())
                },
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isEthiopianMode, viewMonth0, viewYear, gcViewMonth1, gcViewYear) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccumulator = 0f },
                            onHorizontalDrag = { _, dragAmount -> dragAccumulator += dragAmount },
                            onDragEnd = {
                                if (dragAccumulator < -70f) {
                                    onShiftMonth(1)
                                } else if (dragAccumulator > 70f) {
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
                        .padding(horizontal = HaraSpacing.xs, vertical = HaraSpacing.xs),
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
                                    isEthiopianMode = isEthiopianMode,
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
                    headerTitle = "$monthTitle — ${strings.holidaysAndPlans}",
                    holidays = monthHolidays,
                    events = monthEvents,
                    language = settings.language,
                    isEthiopianMode = isEthiopianMode,
                    onClose = { isBottomSheetOpen = false },
                    onAddPlan = {
                        isBottomSheetOpen = false
                        onOpenEventsTab()
                    }
                )
            }
        }

        // 3. Bottom Handle Bar (Holidays & Plans + Personal Productivity Super-App Shortcut)
        val totalItems = monthHolidays.size + monthEvents.size
        val pendingTodoCount = remember(todos) { todos.count { !it.isCompleted } }
        val todayJdn = remember(todayEt) { CalendarCore.etToJdn(todayEt.day, todayEt.month0, todayEt.year) }
        val pendingHabitsToday = remember(habits, todayJdn) { habits.count { todayJdn !in it.completedJdns } }
        val productivityOpenCount = pendingTodoCount + pendingHabitsToday

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(tokens.surfaceElevated)
                .border(1.dp, tokens.border),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isBottomSheetOpen) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { isBottomSheetOpen = false },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.close,
                            tint = tokens.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.close,
                            color = tokens.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable {
                            onDrawerSoundCue()
                            isBottomSheetOpen = true
                        }
                        .padding(horizontal = HaraSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = null,
                        tint = tokens.warmGoldText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = strings.holidaysAndPlans,
                        color = tokens.warmGoldText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (totalItems > 0) {
                        Spacer(Modifier.width(6.dp))
                        HaraStatusPill(
                            text = totalItems.toString(),
                            containerColor = tokens.abbayBlue,
                            contentColor = tokens.onAbbayBlue
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(tokens.border)
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(onClick = onOpenProductivity)
                        .padding(horizontal = HaraSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = tokens.highlandGreen,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.homeProductivityCta,
                        color = tokens.highlandGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (productivityOpenCount > 0) {
                        Spacer(Modifier.width(6.dp))
                        HaraStatusPill(
                            text = productivityOpenCount.toString(),
                            containerColor = tokens.highlandGreenContainer,
                            contentColor = tokens.highlandGreen
                        )
                    }
                }
            }
        }
    }

    selectedCellForPopup?.let { cell ->
        val dayHolidays = remember(cell.etDate) { CalendarCore.getHolidaysOnDate(cell.etDate) }
        val dayEvents = remember(allEvents, cell.etDate) {
            allEvents.filter {
                it.month0 == cell.etDate.month0 && it.day == cell.etDate.day &&
                    (!it.notifyThisYearOnly || it.year == cell.etDate.year)
            }
        }
        val cellJdn = remember(cell.etDate) {
            CalendarCore.etToJdn(cell.etDate.day, cell.etDate.month0, cell.etDate.year)
        }
        val dayTodos = remember(todos, cellJdn) {
            todos.filter { !it.isCompleted && it.dueJdn == cellJdn }
        }
        val dayNotes = remember(dateNotes, cellJdn) {
            ProductivityCore.notesForDate(dateNotes, cellJdn)
        }
        val dayBirthdays = remember(birthdays, cell.etDate, cell.gcDate) {
            BirthdayCore.birthdaysOnDate(birthdays, cell.etDate, cell.gcDate)
        }
        val dayAnniversaries = remember(anniversaries, cell.etDate, cell.gcDate) {
            AnniversaryCore.anniversariesOnDate(anniversaries, cell.etDate, cell.gcDate)
        }
        DayDetailDualCardDialog(
            cell = cell,
            holidaysOnDay = dayHolidays,
            eventsOnDay = dayEvents,
            todosOnDay = dayTodos,
            notesOnDay = dayNotes,
            birthdaysOnDay = dayBirthdays,
            anniversariesOnDay = dayAnniversaries,
            language = settings.language,
            onDismiss = { selectedCellForPopup = null },
            onAddEvent = {
                selectedCellForPopup = null
                onLongPressDay(cell.etDate)
            },
            onAttachNote = {
                editingNote = null
                noteDialogTargetJdn = cellJdn
            },
            onEditNote = { note ->
                editingNote = note
                noteDialogTargetJdn = cellJdn
            },
            onOpenPlanner = {
                selectedCellForPopup = null
                onOpenPlannerForDate(cell.etDate)
            },
            onOpenBirthdays = {
                selectedCellForPopup = null
                onOpenBirthdays()
            },
            onOpenAnniversaries = {
                selectedCellForPopup = null
                onOpenAnniversaries()
            }
        )
    }

    noteDialogTargetJdn?.let { targetJdn ->
        DateNoteEditorDialog(
            initialNote = editingNote,
            dateJdn = targetJdn,
            todayJdn = todayJdnHome,
            language = settings.language,
            onDismiss = {
                noteDialogTargetJdn = null
                editingNote = null
            },
            onSave = { saved ->
                if (editingNote == null) {
                    onAddDateNote(saved)
                } else {
                    onUpdateDateNote(saved)
                }
                noteDialogTargetJdn = null
                editingNote = null
                onShowMessage(strings.msgNoteSaved)
            },
            onDelete = editingNote?.let { existing ->
                {
                    onDeleteDateNote(existing.id)
                    noteDialogTargetJdn = null
                    editingNote = null
                    onShowMessage(strings.msgNoteDeleted)
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DayGridCell(
    cell: CalendarCell,
    isEthiopianMode: Boolean,
    useGeez: Boolean,
    modifier: Modifier = Modifier,
    onTap: () -> Unit,
    onLongPress: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val hasHoliday = cell.holidayTitles.isNotEmpty()
    val isHolidayOrSunday = cell.isSunday || hasHoliday

    val etNumText = if (useGeez) CalendarCore.formatGeezDay(cell.etDate.day) else cell.etDate.day.toString()
    val gcNumText = cell.gcDate.day.toString()

    val primaryText = if (isEthiopianMode) etNumText else gcNumText
    val secondaryText = if (isEthiopianMode) gcNumText else etNumText

    val primaryColor = when {
        cell.isToday -> tokens.onAbbayBlue
        !cell.isCurrentMonth -> tokens.textOverflow
        hasHoliday -> tokens.holidayText
        cell.isSunday -> tokens.sundayText
        else -> tokens.textPrimary
    }
    val secondaryColor = when {
        cell.isToday -> HaraPalette.WarmGold400
        !cell.isCurrentMonth -> tokens.textOverflow
        isHolidayOrSunday -> tokens.warmGoldText.copy(alpha = 0.85f)
        else -> tokens.textMuted
    }

    Box(
        modifier = modifier
            .padding(2.dp)
            .clip(RoundedCornerShape(HaraRadius.md))
            .then(
                when {
                    cell.isToday -> Modifier
                        .background(tokens.todayFill)
                        .border(1.5.dp, tokens.todayBorder, RoundedCornerShape(HaraRadius.md))
                    hasHoliday && cell.isCurrentMonth -> Modifier
                        .background(tokens.warmGoldContainer)
                    else -> Modifier
                }
            )
            .combinedClickable(
                onClick = onTap,
                onLongClick = onLongPress
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = primaryText,
                color = primaryColor,
                fontSize = if (isEthiopianMode && useGeez) 15.sp else 16.sp,
                fontWeight = if (cell.isToday || isHolidayOrSunday) FontWeight.Bold else FontWeight.Medium,
                lineHeight = 17.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = secondaryText,
                    color = secondaryColor,
                    fontSize = 9.sp,
                    lineHeight = 10.sp
                )
                if (cell.hasUserEvent && cell.isCurrentMonth) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(tokens.eventDot)
                    )
                }
                if (cell.hasDateNote && cell.isCurrentMonth) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(tokens.warmGoldText)
                    )
                }
                if (cell.hasBirthday && cell.isCurrentMonth) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE07A5F))
                    )
                }
                if (cell.hasAnniversary && cell.isCurrentMonth) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFA78BFA))
                    )
                }
            }
        }
    }
}

@Composable
private fun HolidaysAndPlansDrawer(
    headerTitle: String,
    holidays: List<NationalHoliday>,
    events: List<UserEvent>,
    language: AppLanguage,
    isEthiopianMode: Boolean,
    onClose: () -> Unit,
    onAddPlan: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.surface.copy(alpha = 0.98f))
            .padding(horizontal = HaraSpacing.md, vertical = HaraSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = headerTitle,
                color = tokens.warmGoldText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(HaraRadius.pill))
                    .background(tokens.lakeTanaContainer)
                    .clickable(onClick = onAddPlan)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = strings.addPlanCta,
                    color = tokens.lakeTana,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(HaraSpacing.sm))
        HorizontalDivider(color = tokens.border)
        Spacer(Modifier.height(HaraSpacing.sm))

        if (holidays.isEmpty() && events.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                HaraEmptyState(
                    icon = Icons.Default.EventAvailable,
                    title = strings.holidaysAndPlans,
                    subtitle = strings.noMonthHolidaysOrEvents,
                    actionLabel = strings.addPlanCta,
                    onAction = onAddPlan
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(HaraSpacing.sm)
            ) {
                items(holidays) { h ->
                    val gc = CalendarCore.ecToGc(h.etDate)
                    val title = if (language == AppLanguage.AMHARIC) h.amharicTitle else h.englishTitle
                    val subtitle = if (isEthiopianMode) {
                        "${CalendarCore.etMonthName(h.etDate.month0, language)} ${CalendarCore.formatGeezDay(h.etDate.day)}/${h.etDate.day} • ${CalendarCore.GC_MONTHS_SHORT[gc.month1 - 1]} ${gc.day}"
                    } else {
                        "${CalendarCore.GC_MONTHS_LONG[gc.month1 - 1]} ${gc.day}, ${gc.year} • ${CalendarCore.etMonthName(h.etDate.month0, language)} ${h.etDate.day}"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(HaraRadius.md))
                            .background(tokens.surfaceElevated)
                            .border(1.dp, tokens.borderAccent, RoundedCornerShape(HaraRadius.md))
                            .padding(HaraSpacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(tokens.warmGoldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = tokens.warmGoldText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(HaraSpacing.md))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                color = tokens.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = subtitle,
                                color = tokens.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
                items(events) { ev ->
                    val minStr = ev.minute.toString().padStart(2, '0')
                    val placeStr = if (ev.place.isNotBlank()) " • ${ev.place}" else ""
                    val period = if (language == AppLanguage.AMHARIC) ev.magnitude.amharicLabel else ev.magnitude.englishLabel
                    val monthName = CalendarCore.etMonthName(ev.month0, language)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(HaraRadius.md))
                            .background(tokens.surfaceElevated)
                            .border(1.dp, tokens.border, RoundedCornerShape(HaraRadius.md))
                            .padding(HaraSpacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(tokens.eventDot)
                        )
                        Spacer(Modifier.width(HaraSpacing.md))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ev.name,
                                color = tokens.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$monthName ${ev.day} • ${ev.hour}:$minStr $period$placeStr",
                                color = tokens.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DayDetailDualCardDialog(
    cell: CalendarCell,
    holidaysOnDay: List<NationalHoliday>,
    eventsOnDay: List<UserEvent>,
    todosOnDay: List<TodoItem>,
    notesOnDay: List<DateNote>,
    birthdaysOnDay: List<BirthdayOccurrence>,
    anniversariesOnDay: List<AnniversaryOccurrence>,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onAddEvent: () -> Unit,
    onAttachNote: () -> Unit,
    onEditNote: (DateNote) -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenBirthdays: () -> Unit,
    onOpenAnniversaries: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val et = cell.etDate
    val gc = cell.gcDate
    val etMonthName = CalendarCore.etMonthName(et.month0, language)
    val gcMonthName = CalendarCore.GC_MONTHS_LONG[gc.month1 - 1]
    val wdIdx = CalendarCore.weekdayMon0(et)
    val etWeekday = CalendarCore.ET_WEEKDAYS_LONG[wdIdx]
    val gcWeekday = CalendarCore.GC_WEEKDAYS_LONG[wdIdx]

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(HaraRadius.xl))
                .background(tokens.surface)
                .border(1.dp, tokens.border, RoundedCornerShape(HaraRadius.xl))
                .padding(HaraSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HaraSpacing.sm)
            ) {
                // Left Card: Ethiopian (Abbay Blue & Warm Gold)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(HaraRadius.lg))
                        .background(HaraPalette.AbbayBlue900)
                        .border(1.5.dp, HaraPalette.WarmGold400, RoundedCornerShape(HaraRadius.lg))
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.dayPopupEtBadge,
                        color = HaraPalette.WarmGold400,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "$etMonthName ${et.day}",
                        color = HaraPalette.SoftIvory50,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = CalendarCore.formatGeezDay(et.day),
                        color = HaraPalette.WarmGold400,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${et.year} ${strings.yearSuffixEc}",
                        color = HaraPalette.SoftIvory100,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = etWeekday,
                        color = HaraPalette.LakeTana100,
                        fontSize = 11.sp
                    )
                }

                // Right Card: Gregorian (Soft Ivory & Lake Tana Blue)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(HaraRadius.lg))
                        .background(HaraPalette.SoftIvory50)
                        .border(1.5.dp, HaraPalette.LakeTana500, RoundedCornerShape(HaraRadius.lg))
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.dayPopupGcBadge,
                        color = HaraPalette.LakeTana600,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = gcMonthName,
                        color = HaraPalette.AbbayBlue800,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = gc.day.toString(),
                        color = HaraPalette.CharcoalText,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = gc.year.toString(),
                        color = HaraPalette.LakeTana600,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = gcWeekday,
                        color = HaraPalette.CharcoalSubtext,
                        fontSize = 11.sp
                    )
                }
            }

            if (holidaysOnDay.isNotEmpty() || eventsOnDay.isNotEmpty() || todosOnDay.isNotEmpty() || notesOnDay.isNotEmpty() || birthdaysOnDay.isNotEmpty() || anniversariesOnDay.isNotEmpty()) {
                Spacer(Modifier.height(HaraSpacing.md))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 210.dp)
                        .clip(RoundedCornerShape(HaraRadius.md))
                        .background(tokens.surfaceElevated)
                        .border(1.dp, tokens.border, RoundedCornerShape(HaraRadius.md))
                        .verticalScroll(rememberScrollState())
                        .padding(HaraSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    holidaysOnDay.forEach { holiday ->
                        val title = if (language == AppLanguage.AMHARIC) holiday.amharicTitle else holiday.englishTitle
                        Text(
                            text = "★ $title",
                            color = tokens.warmGoldText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    birthdaysOnDay.forEach { occ ->
                        val ageNote = occ.turningAge?.let { " (${strings.birthdayTurningPrefix} $it)" } ?: ""
                        Text(
                            text = "🎂 ${occ.entry.personName}$ageNote",
                            color = Color(0xFFE07A5F),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenBirthdays)
                        )
                    }
                    anniversariesOnDay.forEach { occ ->
                        val yrNote = occ.anniversaryYears?.let { y ->
                            " (${AnniversaryCore.formatOrdinalYears(y, language)})"
                        } ?: ""
                        Text(
                            text = "${occ.entry.category.emoji} ${occ.entry.title}$yrNote",
                            color = Color(0xFFC4B5FD),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenAnniversaries)
                        )
                    }
                    eventsOnDay.forEach { ev ->
                        val minStr = ev.minute.toString().padStart(2, '0')
                        val period = if (language == AppLanguage.AMHARIC) ev.magnitude.amharicLabel else ev.magnitude.englishLabel
                        Text(
                            text = "• ${ev.name} (${ev.hour}:$minStr $period)",
                            color = tokens.highlandGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    todosOnDay.forEach { todo ->
                        Text(
                            text = "☐ ${todo.title}",
                            color = tokens.lakeTana,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    notesOnDay.forEach { note ->
                        val noteColor = Color(note.colorTag.tintArgb)
                        val label = if (note.title.isNotBlank()) note.title else note.content
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(HaraRadius.sm))
                                .background(noteColor.copy(alpha = 0.10f))
                                .clickable { onEditNote(note) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(noteColor)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (note.isPinned) {
                                        Icon(
                                            imageVector = Icons.Default.PushPin,
                                            contentDescription = null,
                                            tint = noteColor,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                    Text(
                                        text = label,
                                        color = tokens.textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (note.title.isNotBlank()) {
                                    Text(
                                        text = note.content,
                                        color = tokens.textSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(HaraSpacing.md))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TextButton(onClick = onAddEvent) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = tokens.lakeTana,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = strings.addEventShort,
                        color = tokens.lakeTana,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                TextButton(onClick = onAttachNote) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = tokens.highlandGreen,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = strings.attachNoteShort,
                        color = tokens.highlandGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                TextButton(onClick = onOpenPlanner) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = tokens.warmGoldText,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = strings.openDayPlannerCta,
                        color = tokens.warmGoldText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = strings.close,
                        color = tokens.textMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
