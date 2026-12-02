package com.haracalendar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haracalendar.core.CalendarCore
import com.haracalendar.core.EventRecurrence
import com.haracalendar.core.NaturalLanguageEventParser
import com.haracalendar.core.ParseIssue
import com.haracalendar.core.ParsedNaturalEvent
import com.haracalendar.core.SmartReminderEngine
import com.haracalendar.localization.HaraStrings
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppSettings
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.EtDate
import com.haracalendar.model.EventImportance
import com.haracalendar.model.EventRepeat
import com.haracalendar.model.TimeMagnitude
import com.haracalendar.model.UserEvent
import com.haracalendar.platform.isPastEthiopianDateTime
import com.haracalendar.theme.HaraPalette
import com.haracalendar.theme.HaraRadius
import com.haracalendar.theme.HaraSpacing
import com.haracalendar.theme.HaraTheme
import com.haracalendar.ui.components.HaraCalendarSystemPill
import com.haracalendar.ui.components.HaraCard
import com.haracalendar.ui.components.HaraEmptyState
import com.haracalendar.ui.components.HaraFilterPill
import com.haracalendar.ui.components.HaraStatusPill
import com.haracalendar.ui.components.HaraTopBar

@Composable
fun UserEventsScreen(
    preselectedDate: EtDate,
    todayEt: EtDate = preselectedDate,
    allEvents: List<UserEvent>,
    settings: AppSettings,
    onOpenDrawer: () -> Unit,
    onChangeCalendarSystem: (CalendarSystem) -> Unit,
    onGoHome: () -> Unit,
    onSaveEvent: (UserEvent) -> Unit,
    onUpdateEvent: (UserEvent) -> Unit,
    onDeleteEvent: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    onUnsavedInputChange: (Boolean) -> Unit = {}
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val isEthiopian = settings.calendarSystem == CalendarSystem.ETHIOPIAN

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingId by remember { mutableStateOf<Long?>(null) }

    var name by remember { mutableStateOf("") }
    var place by remember { mutableStateOf("") }
    var etDate by remember(preselectedDate) { mutableStateOf(preselectedDate) }
    var hour12 by remember { mutableIntStateOf(3) }
    var minute by remember { mutableIntStateOf(0) }
    var magnitude by remember { mutableStateOf(TimeMagnitude.MORNING) }
    var notifyMe by remember { mutableStateOf(true) }
    var thisYearOnly by remember { mutableStateOf(false) }
    var repeat by remember { mutableStateOf(EventRepeat.NONE) }
    var importance by remember { mutableStateOf(EventImportance.NORMAL) }
    var reminderOffsets by remember { mutableStateOf(EventImportance.NORMAL.defaultOffsetsMinutes) }

    var searchQuery by remember { mutableStateOf("") }
    var smartInput by remember { mutableStateOf("") }
    var eventPendingDelete by remember { mutableStateOf<UserEvent?>(null) }

    val hasUnsavedInput = editingId != null || name.isNotBlank() || place.isNotBlank() || smartInput.isNotBlank()
    LaunchedEffect(hasUnsavedInput) { onUnsavedInputChange(hasUnsavedInput) }
    DisposableEffect(Unit) { onDispose { onUnsavedInputChange(false) } }

    val parsedSmartEvent = remember(smartInput, todayEt, settings.calendarSystem) {
        NaturalLanguageEventParser.parse(
            rawInput = smartInput,
            todayEt = todayEt,
            activeSystem = settings.calendarSystem
        )
    }

    val smartRecommendation = remember(name, place) {
        SmartReminderEngine.recommend(name, place)
    }

    LaunchedEffect(preselectedDate) {
        etDate = preselectedDate
    }

    fun resetForm() {
        editingId = null
        name = ""
        place = ""
        etDate = preselectedDate
        hour12 = 3
        minute = 0
        magnitude = TimeMagnitude.MORNING
        notifyMe = true
        thisYearOnly = false
        repeat = EventRepeat.NONE
        importance = EventImportance.NORMAL
        reminderOffsets = EventImportance.NORMAL.defaultOffsetsMinutes
    }

    val gcDate = remember(etDate) { CalendarCore.ecToGc(etDate) }
    val dayEvents = remember(allEvents, etDate) {
        allEvents.filter { EventRecurrence.occursOn(it, etDate) }
    }
    val filteredEvents = remember(allEvents, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) allEvents
        else allEvents.filter {
            it.name.lowercase().contains(q) || it.place.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        HaraTopBar(
            title = strings.eventsTitle,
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

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = tokens.surface,
            contentColor = tokens.warmGoldText,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = tokens.warmGold
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Text(
                        text = if (editingId == null) strings.tabNewEvent else strings.update,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        text = "${strings.tabAllEvents} (${allEvents.size})",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            )
        }

        if (selectedTab == 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(HaraSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(HaraSpacing.md)
            ) {
                if (editingId == null) {
                    SmartNaturalEventCard(
                        smartInput = smartInput,
                        parsed = parsedSmartEvent,
                        settings = settings,
                        onInputChange = { smartInput = it },
                        onFillForm = { parsed ->
                            val rec = SmartReminderEngine.recommend(parsed.title, parsed.place)
                            name = parsed.title
                            place = parsed.place
                            if (parsed.issue == null) etDate = parsed.etDate
                            hour12 = parsed.hour12
                            minute = parsed.minute
                            magnitude = parsed.magnitude
                            notifyMe = parsed.notifyMe
                            thisYearOnly = !parsed.repeatsYearly
                            repeat = parsed.repeat
                            importance = rec.importance
                            reminderOffsets = rec.recommendedOffsetsMinutes
                            smartInput = ""
                            if (parsed.issue != null) onShowMessage(strings.smartPickDateHint)
                        },
                        onQuickSave = { parsed ->
                            val candidate = parsed.toUserEvent()
                            val h24 = CalendarCore.to24Hour(candidate.hour, candidate.magnitude)
                            if (candidate.notifyMe && candidate.repeat == EventRepeat.NONE && isPastEthiopianDateTime(
                                    day = candidate.day,
                                    month0 = candidate.month0,
                                    etYear = candidate.year,
                                    hour24 = h24,
                                    minute = candidate.minute
                                )
                            ) {
                                onShowMessage(strings.msgPastDate)
                            } else {
                                onSaveEvent(candidate)
                                etDate = parsed.etDate
                                smartInput = ""
                                onShowMessage(strings.msgSaved)
                            }
                        }
                    )
                }

                HaraCard(contentPadding = HaraSpacing.md) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.eventNameLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(HaraRadius.md),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = tokens.abbayBlue,
                            unfocusedBorderColor = tokens.border,
                            focusedTextColor = tokens.textPrimary,
                            unfocusedTextColor = tokens.textPrimary,
                            focusedLabelColor = tokens.warmGoldText,
                            unfocusedLabelColor = tokens.textMuted
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(HaraSpacing.sm))

                    OutlinedTextField(
                        value = place,
                        onValueChange = { place = it },
                        label = { Text(strings.eventPlaceLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(HaraRadius.md),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = tokens.abbayBlue,
                            unfocusedBorderColor = tokens.border,
                            focusedTextColor = tokens.textPrimary,
                            unfocusedTextColor = tokens.textPrimary,
                            focusedLabelColor = tokens.warmGoldText,
                            unfocusedLabelColor = tokens.textMuted
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Date Picker Card (supports picking in EC or GC, stored canonically in EC)
                HaraCard(contentPadding = HaraSpacing.md) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isEthiopian) strings.eventDateSection else strings.gregorianDateLabel,
                            color = tokens.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        HaraStatusPill(
                            text = if (isEthiopian) strings.ethiopianShort else strings.gregorianShort,
                            containerColor = if (isEthiopian) tokens.warmGoldContainer else tokens.lakeTanaContainer,
                            contentColor = if (isEthiopian) tokens.warmGoldText else tokens.lakeTana
                        )
                    }
                    Spacer(Modifier.height(HaraSpacing.sm))
                    if (isEthiopian) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompactStepper(
                                label = strings.monthLabel,
                                value = CalendarCore.etMonthName(etDate.month0, settings.language),
                                modifier = Modifier.weight(1.6f),
                                onDec = {
                                    val m = (etDate.month0 + 12) % 13
                                    val d = etDate.day.coerceIn(1, CalendarCore.etMonthDays(m, etDate.year))
                                    etDate = etDate.copy(month0 = m, day = d)
                                },
                                onInc = {
                                    val m = (etDate.month0 + 1) % 13
                                    val d = etDate.day.coerceIn(1, CalendarCore.etMonthDays(m, etDate.year))
                                    etDate = etDate.copy(month0 = m, day = d)
                                }
                            )
                            CompactStepper(
                                label = strings.dayLabel,
                                value = etDate.day.toString(),
                                modifier = Modifier.weight(1f),
                                onDec = {
                                    val max = CalendarCore.etMonthDays(etDate.month0, etDate.year)
                                    val d = if (etDate.day <= 1) max else etDate.day - 1
                                    etDate = etDate.copy(day = d)
                                },
                                onInc = {
                                    val max = CalendarCore.etMonthDays(etDate.month0, etDate.year)
                                    val d = if (etDate.day >= max) 1 else etDate.day + 1
                                    etDate = etDate.copy(day = d)
                                }
                            )
                            CompactStepper(
                                label = strings.yearLabel,
                                value = etDate.year.toString(),
                                modifier = Modifier.weight(1.2f),
                                onDec = {
                                    val y = (etDate.year - 1).coerceAtLeast(1900)
                                    val d = etDate.day.coerceIn(1, CalendarCore.etMonthDays(etDate.month0, y))
                                    etDate = etDate.copy(year = y, day = d)
                                },
                                onInc = {
                                    val y = (etDate.year + 1).coerceAtMost(2100)
                                    val d = etDate.day.coerceIn(1, CalendarCore.etMonthDays(etDate.month0, y))
                                    etDate = etDate.copy(year = y, day = d)
                                }
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompactStepper(
                                label = strings.monthLabel,
                                value = CalendarCore.GC_MONTHS_SHORT[gcDate.month1 - 1],
                                modifier = Modifier.weight(1.4f),
                                onDec = {
                                    val m = ((gcDate.month1 - 2 + 12) % 12) + 1
                                    val d = gcDate.day.coerceIn(1, CalendarCore.gcMonthDays(m, gcDate.year))
                                    etDate = CalendarCore.gcToEc(gcDate.copy(month1 = m, day = d))
                                },
                                onInc = {
                                    val m = (gcDate.month1 % 12) + 1
                                    val d = gcDate.day.coerceIn(1, CalendarCore.gcMonthDays(m, gcDate.year))
                                    etDate = CalendarCore.gcToEc(gcDate.copy(month1 = m, day = d))
                                }
                            )
                            CompactStepper(
                                label = strings.dayLabel,
                                value = gcDate.day.toString(),
                                modifier = Modifier.weight(1f),
                                onDec = {
                                    val max = CalendarCore.gcMonthDays(gcDate.month1, gcDate.year)
                                    val d = if (gcDate.day <= 1) max else gcDate.day - 1
                                    etDate = CalendarCore.gcToEc(gcDate.copy(day = d))
                                },
                                onInc = {
                                    val max = CalendarCore.gcMonthDays(gcDate.month1, gcDate.year)
                                    val d = if (gcDate.day >= max) 1 else gcDate.day + 1
                                    etDate = CalendarCore.gcToEc(gcDate.copy(day = d))
                                }
                            )
                            CompactStepper(
                                label = strings.yearLabel,
                                value = gcDate.year.toString(),
                                modifier = Modifier.weight(1.2f),
                                onDec = {
                                    val y = (gcDate.year - 1).coerceAtLeast(1908)
                                    val d = gcDate.day.coerceIn(1, CalendarCore.gcMonthDays(gcDate.month1, y))
                                    etDate = CalendarCore.gcToEc(gcDate.copy(year = y, day = d))
                                },
                                onInc = {
                                    val y = (gcDate.year + 1).coerceAtMost(2108)
                                    val d = gcDate.day.coerceIn(1, CalendarCore.gcMonthDays(gcDate.month1, y))
                                    etDate = CalendarCore.gcToEc(gcDate.copy(year = y, day = d))
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(HaraSpacing.xs))
                    Text(
                        text = if (isEthiopian) {
                            "${strings.eventDateEcHint}: ${CalendarCore.formatGcLocalized(gcDate, settings.language)}"
                        } else {
                            "${strings.ethiopianDateLabel}: ${CalendarCore.formatEtLocalized(etDate, settings.language, settings.useGeezInApp)}"
                        },
                        color = tokens.lakeTana,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Ethiopian Time Stepper Card
                val hour24 = CalendarCore.to24Hour(hour12, magnitude)
                val periodText = if (settings.language == AppLanguage.AMHARIC) magnitude.amharicLabel else magnitude.englishLabel
                HaraCard(contentPadding = HaraSpacing.md) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.eventTimeSection,
                            color = tokens.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${hour24.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')} (24h)",
                            color = tokens.textMuted,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(Modifier.height(HaraSpacing.sm))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompactStepper(
                            label = strings.hourLabel,
                            value = hour12.toString(),
                            modifier = Modifier.weight(1f),
                            onDec = { hour12 = if (hour12 <= 1) 12 else hour12 - 1 },
                            onInc = { hour12 = if (hour12 >= 12) 1 else hour12 + 1 }
                        )
                        CompactStepper(
                            label = strings.minuteLabel,
                            value = minute.toString().padStart(2, '0'),
                            modifier = Modifier.weight(1f),
                            onDec = { minute = (minute + 55) % 60 },
                            onInc = { minute = (minute + 5) % 60 }
                        )
                        Column(
                            modifier = Modifier
                                .weight(1.3f)
                                .clip(RoundedCornerShape(HaraRadius.md))
                                .background(tokens.warmGoldContainer)
                                .border(1.dp, tokens.warmGold, RoundedCornerShape(HaraRadius.md))
                                .clickable {
                                    val nextCode = (magnitude.code + 1) % TimeMagnitude.entries.size
                                    magnitude = TimeMagnitude.fromCode(nextCode)
                                }
                                .padding(vertical = 11.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = strings.periodLabel, color = tokens.textMuted, fontSize = 10.sp)
                            Text(
                                text = periodText,
                                color = tokens.warmGoldText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(HaraSpacing.sm))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { notifyMe = !notifyMe }
                        ) {
                            Checkbox(
                                checked = notifyMe,
                                onCheckedChange = { notifyMe = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = tokens.warmGold,
                                    checkmarkColor = tokens.onWarmGold
                                )
                            )
                            Text(strings.notifyMeLabel, color = tokens.textPrimary, fontSize = 13.sp)
                        }
                        // Daily/weekly events have no yearly option
                        if (repeat == EventRepeat.NONE) Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { thisYearOnly = !thisYearOnly }
                        ) {
                            Checkbox(
                                checked = thisYearOnly,
                                onCheckedChange = { thisYearOnly = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = tokens.warmGold,
                                    checkmarkColor = tokens.onWarmGold
                                )
                            )
                            Text(strings.thisYearOnlyLabel, color = tokens.textPrimary, fontSize = 12.sp)
                        }
                    }

                    Spacer(Modifier.height(HaraSpacing.sm))
                    Text(
                        text = strings.repeatLabel,
                        color = tokens.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        EventRepeat.entries.forEach { option ->
                            HaraFilterPill(
                                label = if (settings.language == AppLanguage.AMHARIC) option.amharicLabel else option.englishLabel,
                                selected = repeat == option,
                                onClick = { repeat = option }
                            )
                        }
                    }

                    Spacer(Modifier.height(HaraSpacing.sm))
                    SmartReminderSelectorSection(
                        titleText = name,
                        placeText = place,
                        notifyMe = notifyMe,
                        importance = importance,
                        reminderOffsets = reminderOffsets,
                        recommendation = smartRecommendation,
                        language = settings.language,
                        onImportanceSelected = { imp ->
                            importance = imp
                            reminderOffsets = imp.defaultOffsetsMinutes
                        },
                        onApplyRecommendation = { rec ->
                            importance = rec.importance
                            reminderOffsets = rec.recommendedOffsetsMinutes
                            notifyMe = true
                        },
                        onToggleOffset = { offset ->
                            val next = if (offset in reminderOffsets) {
                                reminderOffsets - offset
                            } else {
                                (reminderOffsets + offset).distinct().sortedDescending()
                            }
                            reminderOffsets = next.ifEmpty { listOf(0) }
                        }
                    )
                }

                // Action Bar: Home | Reset | Save
                HaraCard(elevated = true, contentPadding = HaraSpacing.sm) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onGoHome) {
                            Icon(Icons.Default.Home, contentDescription = strings.home, tint = tokens.textSecondary)
                        }
                        IconButton(onClick = ::resetForm) {
                            Icon(Icons.Default.Refresh, contentDescription = strings.reset, tint = tokens.textSecondary)
                        }
                        Button(
                            onClick = {
                                val trimmedName = name.trim()
                                if (trimmedName.isEmpty()) {
                                    onShowMessage(strings.msgMissingName)
                                    return@Button
                                }
                                val checkHour24 = CalendarCore.to24Hour(hour12, magnitude)
                                if (notifyMe && repeat == EventRepeat.NONE && isPastEthiopianDateTime(etDate.day, etDate.month0, etDate.year, checkHour24, minute)) {
                                    onShowMessage(strings.msgPastDate)
                                    return@Button
                                }
                                val item = UserEvent(
                                    id = editingId ?: 0L,
                                    name = trimmedName,
                                    place = place.trim(),
                                    year = etDate.year,
                                    month0 = etDate.month0,
                                    day = etDate.day,
                                    hour = hour12,
                                    minute = minute,
                                    magnitude = magnitude,
                                    notifyMe = notifyMe,
                                    notifyThisYearOnly = thisYearOnly,
                                    notified = false,
                                    importance = importance,
                                    reminderOffsetsMinutes = reminderOffsets,
                                    repeat = repeat
                                )
                                if (editingId == null) {
                                    onSaveEvent(item)
                                    onShowMessage(strings.msgSaved)
                                } else {
                                    onUpdateEvent(item)
                                    onShowMessage(strings.msgUpdated)
                                }
                                resetForm()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HaraPalette.HighlandGreen600,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(HaraRadius.md)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (editingId == null) strings.save else strings.update,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                // Inline Day Table
                if (dayEvents.isNotEmpty()) {
                    Text(
                        text = "${strings.selectedDayEventsHeader} (${CalendarCore.etMonthName(etDate.month0, settings.language)} ${etDate.day})",
                        color = tokens.warmGoldText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    dayEvents.forEach { ev ->
                        EventRowCard(
                            event = ev,
                            language = settings.language,
                            isEthiopian = isEthiopian,
                            onEdit = {
                                editingId = ev.id
                                name = ev.name
                                place = ev.place
                                etDate = EtDate(ev.day, ev.month0, ev.year)
                                hour12 = ev.hour
                                minute = ev.minute
                                magnitude = ev.magnitude
                                notifyMe = ev.notifyMe
                                thisYearOnly = ev.notifyThisYearOnly
                                repeat = ev.repeat
                                importance = ev.importance
                                reminderOffsets = ev.reminderOffsetsMinutes
                            },
                            onDelete = { eventPendingDelete = ev }
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(HaraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(HaraSpacing.sm)
            ) {
                if (allEvents.isNotEmpty()) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchEventsHint, color = tokens.textMuted, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = tokens.textMuted) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = strings.close, tint = tokens.textMuted)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(HaraRadius.md),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = tokens.abbayBlue,
                            unfocusedBorderColor = tokens.border,
                            focusedTextColor = tokens.textPrimary,
                            unfocusedTextColor = tokens.textPrimary,
                            focusedContainerColor = tokens.surface,
                            unfocusedContainerColor = tokens.surface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (filteredEvents.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        HaraEmptyState(
                            icon = Icons.AutoMirrored.Filled.EventNote,
                            title = strings.noEventsEmptyTitle,
                            subtitle = strings.noEventsEmptySubtitle,
                            actionLabel = strings.tabNewEvent,
                            onAction = { selectedTab = 0 }
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(HaraSpacing.sm)
                    ) {
                        items(filteredEvents, key = { it.id }) { ev ->
                            EventRowCard(
                                event = ev,
                                language = settings.language,
                                isEthiopian = isEthiopian,
                                onEdit = {
                                    editingId = ev.id
                                    name = ev.name
                                    place = ev.place
                                    etDate = EtDate(ev.day, ev.month0, ev.year)
                                    hour12 = ev.hour
                                    minute = ev.minute
                                    magnitude = ev.magnitude
                                    notifyMe = ev.notifyMe
                                    thisYearOnly = ev.notifyThisYearOnly
                                repeat = ev.repeat
                                    importance = ev.importance
                                    reminderOffsets = ev.reminderOffsetsMinutes
                                    selectedTab = 0
                                },
                                onDelete = { eventPendingDelete = ev }
                            )
                        }
                    }
                }
            }
        }
    }

    eventPendingDelete?.let { ev ->
        AlertDialog(
            onDismissRequest = { eventPendingDelete = null },
            containerColor = tokens.surface,
            titleContentColor = tokens.textPrimary,
            textContentColor = tokens.textSecondary,
            title = { Text(strings.deleteConfirmTitle, fontWeight = FontWeight.Bold) },
            text = { Text("${ev.name}\n\n${strings.deleteConfirmBody}", fontSize = 13.sp) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteEvent(ev.id)
                        onShowMessage(strings.msgDeleted)
                        if (editingId == ev.id) resetForm()
                        eventPendingDelete = null
                    }
                ) {
                    Text(strings.delete, color = tokens.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { eventPendingDelete = null }) {
                    Text(strings.cancel, color = tokens.textMuted)
                }
            }
        )
    }
}

@Composable
private fun CompactStepper(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onDec: () -> Unit,
    onInc: () -> Unit
) {
    val tokens = HaraTheme.tokens
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(HaraRadius.md))
            .background(tokens.surfaceElevated)
            .border(1.dp, tokens.border, RoundedCornerShape(HaraRadius.md))
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, color = tokens.textMuted, fontSize = 10.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "−",
                color = tokens.textSecondary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(HaraRadius.sm))
                    .clickable(onClick = onDec)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
            Text(
                text = value,
                color = tokens.warmGoldText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "+",
                color = tokens.textSecondary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(HaraRadius.sm))
                    .clickable(onClick = onInc)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun EventRowCard(
    event: UserEvent,
    language: AppLanguage,
    isEthiopian: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val minStr = event.minute.toString().padStart(2, '0')
    val periodLabel = if (language == AppLanguage.AMHARIC) event.magnitude.amharicLabel else event.magnitude.englishLabel
    val etDate = EtDate(event.day, event.month0, event.year)
    val gcDate = remember(etDate) { CalendarCore.ecToGc(etDate) }
    val datePart = if (isEthiopian) {
        "${CalendarCore.etMonthName(event.month0, language)} ${event.day}, ${event.year}"
    } else {
        "${CalendarCore.GC_MONTHS_SHORT[gcDate.month1 - 1]} ${gcDate.day}, ${gcDate.year}"
    }
    val placePart = if (event.place.isNotBlank()) " • ${event.place}" else ""

    HaraCard(contentPadding = HaraSpacing.md) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(tokens.highlandGreen)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = event.name,
                        color = tokens.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (event.notifyMe) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = strings.notifyMeLabel,
                            tint = tokens.warmGoldText,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$datePart • ${event.hour}:$minStr $periodLabel$placePart",
                    color = tokens.textMuted,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HaraStatusPill(
                        text = when {
                            event.repeat != EventRepeat.NONE ->
                                if (language == AppLanguage.AMHARIC) event.repeat.amharicLabel else event.repeat.englishLabel
                            event.notifyThisYearOnly -> strings.oneTimeBadge
                            else -> strings.recurringBadge
                        },
                        containerColor = tokens.lakeTanaContainer,
                        contentColor = tokens.lakeTana
                    )
                    val impLabel = if (language == AppLanguage.AMHARIC) {
                        event.importance.amharicLabel
                    } else {
                        event.importance.englishLabel
                    }
                    val impColor = when (event.importance) {
                        EventImportance.CRITICAL -> tokens.error
                        EventImportance.HIGH -> tokens.warmGoldText
                        EventImportance.NORMAL -> tokens.highlandGreen
                        EventImportance.LOW -> tokens.textMuted
                    }
                    HaraStatusPill(
                        text = impLabel,
                        containerColor = impColor.copy(alpha = 0.14f),
                        contentColor = impColor
                    )
                }
                if (event.notifyMe) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "🔔 ${SmartReminderEngine.formatOffsetsSummary(event.reminderOffsetsMinutes, language)}",
                        color = tokens.warmGoldText,
                        fontSize = 11.sp
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = strings.edit, tint = tokens.lakeTana)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = tokens.error)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmartNaturalEventCard(
    smartInput: String,
    parsed: ParsedNaturalEvent?,
    settings: AppSettings,
    onInputChange: (String) -> Unit,
    onFillForm: (ParsedNaturalEvent) -> Unit,
    onQuickSave: (ParsedNaturalEvent) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    HaraCard(
        elevated = true,
        accentBorder = tokens.warmGold.copy(alpha = 0.55f),
        contentPadding = HaraSpacing.md
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = tokens.warmGoldText,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = strings.smartEventTitle,
                color = tokens.warmGoldText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(HaraSpacing.sm))

        OutlinedTextField(
            value = smartInput,
            onValueChange = onInputChange,
            placeholder = {
                Text(
                    text = strings.smartEventHint,
                    color = tokens.textMuted,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            },
            trailingIcon = {
                if (smartInput.isNotEmpty()) {
                    IconButton(onClick = { onInputChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = strings.reset, tint = tokens.textMuted)
                    }
                }
            },
            maxLines = 3,
            shape = RoundedCornerShape(HaraRadius.md),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = tokens.warmGold,
                unfocusedBorderColor = tokens.border,
                focusedTextColor = tokens.textPrimary,
                unfocusedTextColor = tokens.textPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (parsed != null) {
            val minStr = parsed.minute.toString().padStart(2, '0')
            val periodLabel = if (settings.language == AppLanguage.AMHARIC) {
                parsed.magnitude.amharicLabel
            } else {
                parsed.magnitude.englishLabel
            }
            val stdHour = when {
                parsed.hour24 == 0 -> 12
                parsed.hour24 > 12 -> parsed.hour24 - 12
                else -> parsed.hour24
            }
            val amPm = if (parsed.hour24 >= 12) "PM" else "AM"
            val etStr = CalendarCore.formatEtLocalized(parsed.etDate, settings.language, settings.useGeezInApp)
            val gcStr = CalendarCore.formatGcLocalized(parsed.gcDate, settings.language)

            Spacer(Modifier.height(HaraSpacing.sm))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(HaraRadius.md))
                    .background(tokens.surface)
                    .border(1.dp, tokens.border, RoundedCornerShape(HaraRadius.md))
                    .padding(HaraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = parsed.title,
                    color = tokens.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                if (parsed.issue == null) {
                    Text(
                        text = "$etStr • $gcStr",
                        color = tokens.lakeTana,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                val notice = when (parsed.issue) {
                    ParseIssue.INVALID_DATE -> strings.smartIssueInvalidDate
                    ParseIssue.PAST_DATE -> strings.smartIssuePastDate
                    ParseIssue.UNCLEAR_DATE -> strings.smartIssueUnclearDate
                    ParseIssue.UNSUPPORTED_REPEAT -> strings.smartIssueUnsupportedRepeat
                    null -> if (parsed.hasExplicitDate) null else strings.smartNoDateNotice
                }
                if (notice != null) {
                    Text(
                        text = "⚠ $notice",
                        color = if (parsed.issue != null) tokens.error else tokens.warmGoldText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HaraStatusPill(
                        text = "${parsed.hour12}:$minStr $periodLabel ($stdHour:$minStr $amPm)",
                        containerColor = tokens.warmGoldContainer,
                        contentColor = tokens.warmGoldText
                    )
                    if (parsed.repeat != EventRepeat.NONE || parsed.repeatsYearly) {
                        HaraStatusPill(
                            text = "🔁 " + when {
                                parsed.repeat == EventRepeat.NONE -> strings.recurringBadge
                                settings.language == AppLanguage.AMHARIC -> parsed.repeat.amharicLabel
                                else -> parsed.repeat.englishLabel
                            },
                            containerColor = tokens.lakeTanaContainer,
                            contentColor = tokens.lakeTana
                        )
                    }
                    if (parsed.place.isNotBlank()) {
                        HaraStatusPill(
                            text = parsed.place,
                            containerColor = tokens.lakeTanaContainer,
                            contentColor = tokens.lakeTana
                        )
                    }
                    if (parsed.notifyMe) {
                        val rec = SmartReminderEngine.recommend(parsed.title, parsed.place)
                        val recSummary = SmartReminderEngine.formatOffsetsSummary(
                            rec.recommendedOffsetsMinutes,
                            settings.language
                        )
                        HaraStatusPill(
                            text = "🔔 ${rec.importance.let { if (settings.language == AppLanguage.AMHARIC) it.amharicLabel else it.englishLabel }} ($recSummary)",
                            containerColor = tokens.highlandGreenContainer,
                            contentColor = tokens.highlandGreen
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onFillForm(parsed) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(HaraRadius.md)
                    ) {
                        Text(
                            text = strings.smartEventFillForm,
                            color = tokens.lakeTana,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = { onQuickSave(parsed) },
                        enabled = parsed.issue == null,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.warmGold,
                            contentColor = tokens.onWarmGold
                        ),
                        shape = RoundedCornerShape(HaraRadius.md)
                    ) {
                        Text(
                            text = strings.smartEventQuickSave,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmartReminderSelectorSection(
    titleText: String,
    placeText: String,
    notifyMe: Boolean,
    importance: EventImportance,
    reminderOffsets: List<Int>,
    recommendation: com.haracalendar.core.ReminderRecommendation,
    language: AppLanguage,
    onImportanceSelected: (EventImportance) -> Unit,
    onApplyRecommendation: (com.haracalendar.core.ReminderRecommendation) -> Unit,
    onToggleOffset: (Int) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = strings.eventImportanceLabel,
            color = tokens.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EventImportance.entries.forEach { level ->
                val label = if (language == AppLanguage.AMHARIC) level.amharicLabel else level.englishLabel
                HaraFilterPill(
                    label = label,
                    selected = importance == level,
                    onClick = { onImportanceSelected(level) }
                )
            }
        }

        if (titleText.isNotBlank() || placeText.isNotBlank()) {
            val matchesRec = importance == recommendation.importance &&
                reminderOffsets.toSet() == recommendation.recommendedOffsetsMinutes.toSet()
            val reason = if (language == AppLanguage.AMHARIC) {
                recommendation.reasonAmharic
            } else {
                recommendation.reasonEnglish
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(HaraRadius.md))
                    .background(tokens.warmGoldContainer)
                    .border(1.dp, tokens.warmGold.copy(alpha = 0.45f), RoundedCornerShape(HaraRadius.md))
                    .padding(HaraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💡 ${strings.smartRecommendationTitle}",
                        color = tokens.warmGoldText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (!matchesRec) {
                        TextButton(
                            onClick = { onApplyRecommendation(recommendation) }
                        ) {
                            Text(
                                text = strings.applyRecommendationCta,
                                color = tokens.lakeTana,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = reason,
                    color = tokens.textSecondary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }

        if (notifyMe) {
            Text(
                text = strings.reminderLeadTimesLabel,
                color = tokens.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SmartReminderEngine.AVAILABLE_OFFSET_OPTIONS.forEach { offsetMin ->
                    HaraFilterPill(
                        label = SmartReminderEngine.formatOffsetLabel(offsetMin, language),
                        selected = offsetMin in reminderOffsets,
                        onClick = { onToggleOffset(offsetMin) }
                    )
                }
            }
        }
    }
}
