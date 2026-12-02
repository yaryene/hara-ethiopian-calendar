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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.haracalendar.core.BirthdayCore
import com.haracalendar.core.CalendarCore
import com.haracalendar.localization.HaraStrings
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppSettings
import com.haracalendar.model.BirthdayEntry
import com.haracalendar.model.BirthdayOccurrence
import com.haracalendar.model.BirthdayRelation
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.EtDate
import com.haracalendar.theme.HaraRadius
import com.haracalendar.theme.HaraSpacing
import com.haracalendar.theme.HaraTheme
import com.haracalendar.ui.components.HaraCalendarSystemPill
import com.haracalendar.ui.components.HaraCard
import com.haracalendar.ui.components.HaraEmptyState
import com.haracalendar.ui.components.HaraFilterPill
import com.haracalendar.ui.components.HaraStatusPill
import com.haracalendar.ui.components.HaraTopBar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BirthdaysScreen(
    todayEt: EtDate,
    birthdays: List<BirthdayEntry>,
    settings: AppSettings,
    onOpenDrawer: () -> Unit,
    onChangeCalendarSystem: (CalendarSystem) -> Unit,
    onAddBirthday: (BirthdayEntry) -> Unit,
    onUpdateBirthday: (BirthdayEntry) -> Unit,
    onDeleteBirthday: (Long) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    var searchQuery by remember { mutableStateOf("") }
    var relationFilter by remember { mutableStateOf<BirthdayRelation?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var editingBirthday by remember { mutableStateOf<BirthdayEntry?>(null) }
    var birthdayPendingDelete by remember { mutableStateOf<BirthdayEntry?>(null) }

    val allOccurrences = remember(birthdays, todayEt) {
        BirthdayCore.upcomingBirthdays(birthdays, todayEt)
    }
    val filteredOccurrences = remember(birthdays, todayEt, searchQuery, relationFilter) {
        BirthdayCore.upcomingBirthdays(
            entries = birthdays,
            todayEt = todayEt,
            query = searchQuery,
            relationFilter = relationFilter
        )
    }
    val nextOccurrence = allOccurrences.firstOrNull()
    val within30DaysCount = remember(allOccurrences) {
        allOccurrences.count { it.daysRemaining in 0..30 }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        HaraTopBar(
            title = strings.birthdaysTitle,
            subtitle = strings.birthdaysSubtitle,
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

        // Summary + Next Birthday Scorecard
        HaraCard(
            modifier = Modifier.padding(horizontal = HaraSpacing.lg, vertical = HaraSpacing.sm),
            elevated = true,
            accentBorder = tokens.borderAccent,
            contentPadding = HaraSpacing.md
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.birthdayNextUpcomingLabel,
                        color = tokens.warmGoldText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    if (nextOccurrence != null) {
                        val cdLabel = when (nextOccurrence.daysRemaining) {
                            0 -> strings.birthdayTodayBadge
                            1 -> strings.birthdayTomorrowBadge
                            else -> "${nextOccurrence.daysRemaining} ${strings.birthdayDaysLeftSuffix}"
                        }
                        Text(
                            text = "${nextOccurrence.entry.relation.emoji} ${nextOccurrence.entry.personName} • $cdLabel",
                            color = tokens.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = strings.birthdaysEmptyTitle,
                            color = tokens.textMuted,
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(Modifier.width(HaraSpacing.sm))
                Button(
                    onClick = {
                        editingBirthday = null
                        showEditor = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.warmGold,
                        contentColor = tokens.onWarmGold
                    ),
                    shape = RoundedCornerShape(HaraRadius.md)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = strings.addBirthdayCta.removePrefix("+ ").trim(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(HaraSpacing.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HaraStatusPill(
                    text = "${strings.birthdayTotalSavedMetric}: ${birthdays.size}",
                    containerColor = tokens.lakeTanaContainer,
                    contentColor = tokens.lakeTana
                )
                HaraStatusPill(
                    text = "${strings.birthdayThisMonthMetric}: $within30DaysCount",
                    containerColor = tokens.warmGoldContainer,
                    contentColor = tokens.warmGoldText
                )
            }
        }

        // Search & Relation Filter Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HaraSpacing.lg, vertical = HaraSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.birthdaySearchHint, fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = tokens.textMuted
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = strings.close,
                                tint = tokens.textMuted
                            )
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.warmGold,
                    unfocusedBorderColor = tokens.border,
                    focusedTextColor = tokens.textPrimary,
                    unfocusedTextColor = tokens.textPrimary
                )
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HaraFilterPill(
                    label = strings.filterAll,
                    selected = relationFilter == null,
                    onClick = { relationFilter = null }
                )
                BirthdayRelation.entries.forEach { rel ->
                    val label = if (settings.language == AppLanguage.AMHARIC) {
                        "${rel.emoji} ${rel.amharicLabel}"
                    } else {
                        "${rel.emoji} ${rel.englishLabel}"
                    }
                    HaraFilterPill(
                        label = label,
                        selected = relationFilter == rel,
                        onClick = { relationFilter = if (relationFilter == rel) null else rel }
                    )
                }
            }
        }

        if (filteredOccurrences.isEmpty()) {
            HaraEmptyState(
                icon = Icons.Default.Cake,
                title = strings.birthdaysEmptyTitle,
                subtitle = strings.birthdaysEmptySubtitle,
                actionLabel = strings.addBirthdayCta,
                onAction = {
                    editingBirthday = null
                    showEditor = true
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(HaraSpacing.lg)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = HaraSpacing.lg, vertical = HaraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(HaraSpacing.sm)
            ) {
                items(filteredOccurrences, key = { it.entry.id }) { occ ->
                    BirthdayCard(
                        occurrence = occ,
                        settings = settings,
                        onEdit = {
                            editingBirthday = occ.entry
                            showEditor = true
                        },
                        onDelete = { birthdayPendingDelete = occ.entry }
                    )
                }
                item { Spacer(Modifier.height(HaraSpacing.xl)) }
            }
        }
    }

    if (showEditor) {
        BirthdayEditorDialog(
            initialEntry = editingBirthday,
            todayEt = todayEt,
            settings = settings,
            onDismiss = {
                showEditor = false
                editingBirthday = null
            },
            onSave = { saved ->
                if (editingBirthday == null) {
                    onAddBirthday(saved)
                } else {
                    onUpdateBirthday(saved)
                }
                showEditor = false
                editingBirthday = null
                onShowMessage(strings.msgBirthdaySaved)
            }
        )
    }

    birthdayPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { birthdayPendingDelete = null },
            containerColor = tokens.surfaceElevated,
            title = {
                Text(
                    text = target.personName,
                    color = tokens.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strings.deleteBirthdayConfirmBody,
                    color = tokens.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteBirthday(target.id)
                        birthdayPendingDelete = null
                        onShowMessage(strings.msgBirthdayDeleted)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.error,
                        contentColor = tokens.onError
                    )
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { birthdayPendingDelete = null }) {
                    Text(strings.cancel, color = tokens.textMuted)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BirthdayCard(
    occurrence: BirthdayOccurrence,
    settings: AppSettings,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val entry = occurrence.entry
    val isToday = occurrence.daysRemaining == 0

    val relLabel = if (settings.language == AppLanguage.AMHARIC) {
        "${entry.relation.emoji} ${entry.relation.amharicLabel}"
    } else {
        "${entry.relation.emoji} ${entry.relation.englishLabel}"
    }
    val countdownLabel = when (occurrence.daysRemaining) {
        0 -> strings.birthdayTodayBadge
        1 -> strings.birthdayTomorrowBadge
        else -> "${occurrence.daysRemaining} ${strings.birthdayDaysLeftSuffix}"
    }
    val etLabel = CalendarCore.formatEtLocalized(occurrence.nextEtDate, settings.language, settings.useGeezInApp)
    val gcLabel = CalendarCore.formatGcLocalized(occurrence.nextGcDate, settings.language)
    val originLabel = BirthdayCore.formatBirthDateLabel(entry, settings.language, settings.useGeezInApp)

    HaraCard(
        elevated = isToday || occurrence.daysRemaining <= 7,
        accentBorder = when {
            isToday -> Color(0xFFE07A5F)
            occurrence.daysRemaining <= 7 -> tokens.warmGold.copy(alpha = 0.65f)
            else -> tokens.borderAccent
        },
        contentPadding = HaraSpacing.md
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onEdit),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HaraStatusPill(
                        text = countdownLabel,
                        containerColor = if (isToday) Color(0xFFE07A5F).copy(alpha = 0.22f) else tokens.warmGoldContainer,
                        contentColor = if (isToday) Color(0xFFE07A5F) else tokens.warmGoldText
                    )
                    HaraStatusPill(
                        text = relLabel,
                        containerColor = tokens.lakeTanaContainer,
                        contentColor = tokens.lakeTana
                    )
                    occurrence.turningAge?.let { age ->
                        HaraStatusPill(
                            text = "${strings.birthdayTurningPrefix} $age ${strings.birthdayYearsOldSuffix}",
                            containerColor = tokens.highlandGreenContainer,
                            contentColor = tokens.highlandGreen
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = entry.personName,
                    color = tokens.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (settings.calendarSystem == CalendarSystem.ETHIOPIAN) {
                        "$etLabel • $gcLabel"
                    } else {
                        "$gcLabel • $etLabel"
                    },
                    color = tokens.lakeTana,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = originLabel,
                    color = tokens.textMuted,
                    fontSize = 11.sp
                )
                if (entry.notes.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "🎁 ${entry.notes}",
                        color = tokens.textSecondary,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (entry.notifyMe) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = tokens.highlandGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = entry.reminderDaysBefore.sortedDescending().joinToString(" • ") {
                                BirthdayCore.formatReminderDayLabel(it, settings.language)
                            },
                            color = tokens.highlandGreen,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = strings.edit,
                        tint = tokens.lakeTana,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = strings.delete,
                        tint = tokens.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BirthdayEditorDialog(
    initialEntry: BirthdayEntry?,
    todayEt: EtDate,
    settings: AppSettings,
    onDismiss: () -> Unit,
    onSave: (BirthdayEntry) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val todayGc = remember(todayEt) { CalendarCore.ecToGc(todayEt) }

    var personName by remember(initialEntry) { mutableStateOf(initialEntry?.personName ?: "") }
    var relation by remember(initialEntry) { mutableStateOf(initialEntry?.relation ?: BirthdayRelation.FAMILY) }
    var calendarSystem by remember(initialEntry) {
        mutableStateOf(initialEntry?.calendarSystem ?: settings.calendarSystem)
    }
    var monthNumber by remember(initialEntry) {
        mutableIntStateOf(
            initialEntry?.monthNumber ?: if (calendarSystem == CalendarSystem.ETHIOPIAN) {
                todayEt.month0 + 1
            } else {
                todayGc.month1
            }
        )
    }
    var day by remember(initialEntry) {
        mutableIntStateOf(
            initialEntry?.day ?: if (calendarSystem == CalendarSystem.ETHIOPIAN) {
                todayEt.day
            } else {
                todayGc.day
            }
        )
    }
    var birthYearInput by remember(initialEntry) {
        mutableStateOf(initialEntry?.birthYear?.toString() ?: "")
    }
    var notes by remember(initialEntry) { mutableStateOf(initialEntry?.notes ?: "") }
    var notifyMe by remember(initialEntry) { mutableStateOf(initialEntry?.notifyMe ?: true) }
    var reminderDays by remember(initialEntry) {
        mutableStateOf(initialEntry?.reminderDaysBefore?.toSet() ?: setOf(1, 0))
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val maxMonth = if (calendarSystem == CalendarSystem.ETHIOPIAN) 13 else 12
    val clampedMonth = monthNumber.coerceIn(1, maxMonth)
    val parsedYear = birthYearInput.trim().toIntOrNull()
    val maxDay = if (calendarSystem == CalendarSystem.ETHIOPIAN) {
        if (clampedMonth == 13) 6 else 30
    } else {
        CalendarCore.gcMonthDays(clampedMonth, parsedYear ?: 2000)
    }
    val clampedDay = day.coerceIn(1, maxDay)

    val monthName = if (calendarSystem == CalendarSystem.ETHIOPIAN) {
        CalendarCore.etMonthName(clampedMonth - 1, settings.language)
    } else {
        CalendarCore.GC_MONTHS_LONG[clampedMonth - 1]
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(HaraRadius.xl))
                .background(tokens.surfaceElevated)
                .border(1.dp, tokens.borderAccent, RoundedCornerShape(HaraRadius.xl))
                .padding(HaraSpacing.lg)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = if (initialEntry == null) {
                    strings.addBirthdayCta.removePrefix("+ ").trim()
                } else {
                    strings.editBirthdayTitle
                },
                color = tokens.warmGoldText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(HaraSpacing.md))

            OutlinedTextField(
                value = personName,
                onValueChange = {
                    personName = it
                    errorMessage = null
                },
                label = { Text(strings.birthdayNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.warmGold,
                    unfocusedBorderColor = tokens.border,
                    focusedTextColor = tokens.textPrimary,
                    unfocusedTextColor = tokens.textPrimary,
                    focusedLabelColor = tokens.warmGoldText,
                    unfocusedLabelColor = tokens.textMuted
                )
            )
            Spacer(Modifier.height(HaraSpacing.md))

            Text(
                text = strings.birthdayRelationLabel,
                color = tokens.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BirthdayRelation.entries.forEach { rel ->
                    val label = if (settings.language == AppLanguage.AMHARIC) {
                        "${rel.emoji} ${rel.amharicLabel}"
                    } else {
                        "${rel.emoji} ${rel.englishLabel}"
                    }
                    HaraFilterPill(
                        label = label,
                        selected = relation == rel,
                        onClick = { relation = rel }
                    )
                }
            }

            Spacer(Modifier.height(HaraSpacing.md))
            Text(
                text = strings.birthdayCalendarTrackLabel,
                color = tokens.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HaraFilterPill(
                    label = strings.ethiopianCalendarName,
                    selected = calendarSystem == CalendarSystem.ETHIOPIAN,
                    onClick = {
                        if (calendarSystem != CalendarSystem.ETHIOPIAN) {
                            calendarSystem = CalendarSystem.ETHIOPIAN
                            monthNumber = monthNumber.coerceIn(1, 13)
                            day = day.coerceIn(1, if (monthNumber == 13) 6 else 30)
                        }
                    }
                )
                HaraFilterPill(
                    label = strings.gregorianCalendarName,
                    selected = calendarSystem == CalendarSystem.GREGORIAN,
                    onClick = {
                        if (calendarSystem != CalendarSystem.GREGORIAN) {
                            calendarSystem = CalendarSystem.GREGORIAN
                            monthNumber = monthNumber.coerceIn(1, 12)
                            day = day.coerceIn(1, CalendarCore.gcMonthDays(monthNumber, parsedYear ?: 2000))
                        }
                    }
                )
            }

            Spacer(Modifier.height(HaraSpacing.md))
            Text(
                text = strings.birthdayDateSection,
                color = tokens.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HaraSpacing.sm)
            ) {
                AnnualDateStepper(
                    label = strings.monthLabel,
                    value = monthName,
                    onDec = {
                        monthNumber = if (clampedMonth <= 1) maxMonth else clampedMonth - 1
                        day = day.coerceIn(1, if (calendarSystem == CalendarSystem.ETHIOPIAN && monthNumber == 13) 6 else maxDay)
                    },
                    onInc = {
                        monthNumber = if (clampedMonth >= maxMonth) 1 else clampedMonth + 1
                        day = day.coerceIn(1, if (calendarSystem == CalendarSystem.ETHIOPIAN && monthNumber == 13) 6 else maxDay)
                    },
                    modifier = Modifier.weight(1.3f)
                )
                AnnualDateStepper(
                    label = strings.dayLabel,
                    value = clampedDay.toString(),
                    onDec = { day = if (clampedDay <= 1) maxDay else clampedDay - 1 },
                    onInc = { day = if (clampedDay >= maxDay) 1 else clampedDay + 1 },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(HaraSpacing.sm))
            OutlinedTextField(
                value = birthYearInput,
                onValueChange = { raw ->
                    birthYearInput = raw.filter { it.isDigit() }.take(4)
                },
                label = { Text(strings.birthdayBirthYearLabel) },
                placeholder = {
                    Text(
                        if (calendarSystem == CalendarSystem.ETHIOPIAN) "e.g. 1990" else "e.g. 1998",
                        fontSize = 13.sp
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.lakeTana,
                    unfocusedBorderColor = tokens.border,
                    focusedTextColor = tokens.textPrimary,
                    unfocusedTextColor = tokens.textPrimary,
                    focusedLabelColor = tokens.lakeTana,
                    unfocusedLabelColor = tokens.textMuted
                )
            )

            Spacer(Modifier.height(HaraSpacing.sm))
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.birthdayNotesLabel) },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.warmGold,
                    unfocusedBorderColor = tokens.border,
                    focusedTextColor = tokens.textPrimary,
                    unfocusedTextColor = tokens.textPrimary,
                    focusedLabelColor = tokens.warmGoldText,
                    unfocusedLabelColor = tokens.textMuted
                )
            )

            Spacer(Modifier.height(HaraSpacing.sm))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(HaraRadius.md))
                    .clickable { notifyMe = !notifyMe }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = notifyMe,
                    onCheckedChange = { notifyMe = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = tokens.warmGold,
                        checkmarkColor = tokens.onWarmGold,
                        uncheckedColor = tokens.textMuted
                    )
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = strings.birthdayRemindMeLabel,
                    color = tokens.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (notifyMe) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.birthdayReminderTimingLabel,
                    color = tokens.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BirthdayCore.REMINDER_DAY_OPTIONS.forEach { d ->
                        val selected = d in reminderDays
                        HaraFilterPill(
                            label = BirthdayCore.formatReminderDayLabel(d, settings.language),
                            selected = selected,
                            onClick = {
                                val next = reminderDays.toMutableSet()
                                if (selected && next.size > 1) {
                                    next.remove(d)
                                } else {
                                    next.add(d)
                                }
                                reminderDays = next
                            }
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Spacer(Modifier.height(HaraSpacing.sm))
                Text(
                    text = errorMessage!!,
                    color = tokens.error,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(HaraSpacing.lg))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text(strings.cancel, color = tokens.textMuted)
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        val trimmedName = personName.trim()
                        if (trimmedName.isEmpty()) {
                            errorMessage = strings.msgBirthdayMissingName
                            return@Button
                        }
                        val validYear = parsedYear?.takeIf { it in 1850..2150 }
                        onSave(
                            BirthdayEntry(
                                id = initialEntry?.id ?: 0L,
                                personName = trimmedName,
                                relation = relation,
                                calendarSystem = calendarSystem,
                                monthNumber = clampedMonth,
                                day = clampedDay,
                                birthYear = validYear,
                                notes = notes.trim(),
                                notifyMe = notifyMe,
                                reminderDaysBefore = reminderDays.sortedDescending().ifEmpty { listOf(0) }
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.warmGold,
                        contentColor = tokens.onWarmGold
                    ),
                    shape = RoundedCornerShape(HaraRadius.md)
                ) {
                    Text(strings.save, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun AnnualDateStepper(
    label: String,
    value: String,
    onDec: () -> Unit,
    onInc: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = HaraTheme.tokens
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(HaraRadius.md))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(HaraRadius.md))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, color = tokens.textMuted, fontSize = 10.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onDec, modifier = Modifier.size(32.dp)) {
                Text("−", color = tokens.lakeTana, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = value,
                color = tokens.warmGoldText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            TextButton(onClick = onInc, modifier = Modifier.size(32.dp)) {
                Text("+", color = tokens.lakeTana, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
