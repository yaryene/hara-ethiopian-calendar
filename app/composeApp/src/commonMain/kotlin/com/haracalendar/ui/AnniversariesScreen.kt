package com.haracalendar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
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
import com.haracalendar.core.AnniversaryCore
import com.haracalendar.core.BirthdayCore
import com.haracalendar.core.CalendarCore
import com.haracalendar.localization.HaraStrings
import com.haracalendar.model.AnniversaryCategory
import com.haracalendar.model.AnniversaryEntry
import com.haracalendar.model.AnniversaryOccurrence
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppSettings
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
fun AnniversariesScreen(
    todayEt: EtDate,
    anniversaries: List<AnniversaryEntry>,
    settings: AppSettings,
    onOpenDrawer: () -> Unit,
    onChangeCalendarSystem: (CalendarSystem) -> Unit,
    onAddAnniversary: (AnniversaryEntry) -> Unit,
    onUpdateAnniversary: (AnniversaryEntry) -> Unit,
    onDeleteAnniversary: (Long) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    var searchQuery by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf<AnniversaryCategory?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<AnniversaryEntry?>(null) }
    var entryPendingDelete by remember { mutableStateOf<AnniversaryEntry?>(null) }

    val allOccurrences = remember(anniversaries, todayEt) {
        AnniversaryCore.upcomingAnniversaries(anniversaries, todayEt)
    }
    val filteredOccurrences = remember(anniversaries, todayEt, searchQuery, categoryFilter) {
        AnniversaryCore.upcomingAnniversaries(
            entries = anniversaries,
            todayEt = todayEt,
            query = searchQuery,
            categoryFilter = categoryFilter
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
            title = strings.anniversariesTitle,
            subtitle = strings.anniversariesSubtitle,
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

        // Hero Summary Card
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
                        text = strings.anniversaryNextUpcomingLabel,
                        color = tokens.warmGoldText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    if (nextOccurrence != null) {
                        val cdLabel = when (nextOccurrence.daysRemaining) {
                            0 -> strings.anniversaryTodayBadge
                            1 -> strings.birthdayTomorrowBadge
                            else -> "${nextOccurrence.daysRemaining} ${strings.birthdayDaysLeftSuffix}"
                        }
                        Text(
                            text = "${nextOccurrence.entry.category.emoji} ${nextOccurrence.entry.title} • $cdLabel",
                            color = tokens.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = strings.anniversariesEmptyTitle,
                            color = tokens.textMuted,
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(Modifier.width(HaraSpacing.sm))
                Button(
                    onClick = {
                        editingEntry = null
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
                        text = strings.addAnniversaryCta.removePrefix("+ ").trim(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(HaraSpacing.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HaraStatusPill(
                    text = "${strings.birthdayTotalSavedMetric}: ${anniversaries.size}",
                    containerColor = tokens.lakeTanaContainer,
                    contentColor = tokens.lakeTana
                )
                HaraStatusPill(
                    text = "${strings.birthdayThisMonthMetric}: $within30DaysCount",
                    containerColor = Color(0xFFA78BFA).copy(alpha = 0.16f),
                    contentColor = Color(0xFFC4B5FD)
                )
            }
        }

        // Search & Category Filters
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HaraSpacing.lg, vertical = HaraSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.anniversarySearchHint, fontSize = 13.sp) },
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
                    selected = categoryFilter == null,
                    onClick = { categoryFilter = null }
                )
                AnniversaryCategory.entries.forEach { cat ->
                    val label = if (settings.language == AppLanguage.AMHARIC) {
                        "${cat.emoji} ${cat.amharicLabel}"
                    } else {
                        "${cat.emoji} ${cat.englishLabel}"
                    }
                    HaraFilterPill(
                        label = label,
                        selected = categoryFilter == cat,
                        onClick = { categoryFilter = if (categoryFilter == cat) null else cat }
                    )
                }
            }
        }

        if (filteredOccurrences.isEmpty()) {
            HaraEmptyState(
                icon = Icons.Default.AutoAwesome,
                title = strings.anniversariesEmptyTitle,
                subtitle = strings.anniversariesEmptySubtitle,
                actionLabel = strings.addAnniversaryCta,
                onAction = {
                    editingEntry = null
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
                    AnniversaryCard(
                        occurrence = occ,
                        settings = settings,
                        onEdit = {
                            editingEntry = occ.entry
                            showEditor = true
                        },
                        onDelete = { entryPendingDelete = occ.entry }
                    )
                }
                item { Spacer(Modifier.height(HaraSpacing.xl)) }
            }
        }
    }

    if (showEditor) {
        AnniversaryEditorDialog(
            initialEntry = editingEntry,
            todayEt = todayEt,
            settings = settings,
            onDismiss = {
                showEditor = false
                editingEntry = null
            },
            onSave = { saved ->
                if (editingEntry == null) {
                    onAddAnniversary(saved)
                } else {
                    onUpdateAnniversary(saved)
                }
                showEditor = false
                editingEntry = null
                onShowMessage(strings.msgAnniversarySaved)
            }
        )
    }

    entryPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { entryPendingDelete = null },
            containerColor = tokens.surfaceElevated,
            title = {
                Text(
                    text = target.title,
                    color = tokens.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strings.deleteAnniversaryConfirmBody,
                    color = tokens.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAnniversary(target.id)
                        entryPendingDelete = null
                        onShowMessage(strings.msgAnniversaryDeleted)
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
                TextButton(onClick = { entryPendingDelete = null }) {
                    Text(strings.cancel, color = tokens.textMuted)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnniversaryCard(
    occurrence: AnniversaryOccurrence,
    settings: AppSettings,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val entry = occurrence.entry
    val isToday = occurrence.daysRemaining == 0
    val isMilestone = AnniversaryCore.isMilestoneYear(occurrence.anniversaryYears)

    val catLabel = if (settings.language == AppLanguage.AMHARIC) {
        "${entry.category.emoji} ${entry.category.amharicLabel}"
    } else {
        "${entry.category.emoji} ${entry.category.englishLabel}"
    }
    val countdownLabel = when (occurrence.daysRemaining) {
        0 -> strings.anniversaryTodayBadge
        1 -> strings.birthdayTomorrowBadge
        else -> "${occurrence.daysRemaining} ${strings.birthdayDaysLeftSuffix}"
    }
    val etLabel = CalendarCore.formatEtLocalized(occurrence.nextEtDate, settings.language, settings.useGeezInApp)
    val gcLabel = CalendarCore.formatGcLocalized(occurrence.nextGcDate, settings.language)
    val originLabel = AnniversaryCore.formatOriginDateLabel(entry, settings.language, settings.useGeezInApp)

    HaraCard(
        elevated = isToday || occurrence.daysRemaining <= 7,
        accentBorder = when {
            isToday -> Color(0xFFA78BFA)
            isMilestone -> tokens.warmGold.copy(alpha = 0.7f)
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
                        containerColor = if (isToday) Color(0xFFA78BFA).copy(alpha = 0.22f) else tokens.warmGoldContainer,
                        contentColor = if (isToday) Color(0xFFC4B5FD) else tokens.warmGoldText
                    )
                    HaraStatusPill(
                        text = catLabel,
                        containerColor = tokens.lakeTanaContainer,
                        contentColor = tokens.lakeTana
                    )
                    occurrence.anniversaryYears?.let { yrs ->
                        val ordinal = AnniversaryCore.formatOrdinalYears(yrs, settings.language)
                        HaraStatusPill(
                            text = if (isMilestone) "★ $ordinal" else ordinal,
                            containerColor = tokens.highlandGreenContainer,
                            contentColor = tokens.highlandGreen
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = entry.title,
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
                val originLine = buildString {
                    append(originLabel)
                    occurrence.totalDaysSinceOrigin?.let { elapsed ->
                        if (elapsed > 0) {
                            append(" • $elapsed ${strings.anniversaryDaysSinceSuffix}")
                        }
                    }
                }
                Text(
                    text = originLine,
                    color = tokens.textMuted,
                    fontSize = 11.sp
                )
                if (entry.subtitle.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = entry.subtitle,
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
private fun AnniversaryEditorDialog(
    initialEntry: AnniversaryEntry?,
    todayEt: EtDate,
    settings: AppSettings,
    onDismiss: () -> Unit,
    onSave: (AnniversaryEntry) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val todayGc = remember(todayEt) { CalendarCore.ecToGc(todayEt) }

    var title by remember(initialEntry) { mutableStateOf(initialEntry?.title ?: "") }
    var subtitle by remember(initialEntry) { mutableStateOf(initialEntry?.subtitle ?: "") }
    var category by remember(initialEntry) { mutableStateOf(initialEntry?.category ?: AnniversaryCategory.WEDDING) }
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
    var originYearInput by remember(initialEntry) {
        mutableStateOf(initialEntry?.originYear?.toString() ?: "")
    }
    var notifyMe by remember(initialEntry) { mutableStateOf(initialEntry?.notifyMe ?: true) }
    var reminderDays by remember(initialEntry) {
        mutableStateOf(initialEntry?.reminderDaysBefore?.toSet() ?: setOf(7, 1, 0))
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val maxMonth = if (calendarSystem == CalendarSystem.ETHIOPIAN) 13 else 12
    val clampedMonth = monthNumber.coerceIn(1, maxMonth)
    val parsedYear = originYearInput.trim().toIntOrNull()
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
                    strings.addAnniversaryCta.removePrefix("+ ").trim()
                } else {
                    strings.editAnniversaryTitle
                },
                color = tokens.warmGoldText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(HaraSpacing.md))

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMessage = null
                },
                label = { Text(strings.anniversaryTitleLabel) },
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
                text = strings.anniversaryCategoryLabel,
                color = tokens.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AnniversaryCategory.entries.forEach { cat ->
                    val label = if (settings.language == AppLanguage.AMHARIC) {
                        "${cat.emoji} ${cat.amharicLabel}"
                    } else {
                        "${cat.emoji} ${cat.englishLabel}"
                    }
                    HaraFilterPill(
                        label = label,
                        selected = category == cat,
                        onClick = { category = cat }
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
                text = strings.anniversaryDateSection,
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
                value = originYearInput,
                onValueChange = { raw ->
                    originYearInput = raw.filter { it.isDigit() }.take(4)
                },
                label = { Text(strings.anniversaryOriginYearLabel) },
                placeholder = {
                    Text(
                        if (calendarSystem == CalendarSystem.ETHIOPIAN) "e.g. 2012" else "e.g. 2020",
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
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text(strings.anniversarySubtitleLabel) },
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
                    text = strings.anniversaryRemindMeLabel,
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
                        val trimmed = title.trim()
                        if (trimmed.isEmpty()) {
                            errorMessage = strings.msgAnniversaryMissingTitle
                            return@Button
                        }
                        val validYear = parsedYear?.takeIf { it in 1850..2150 }
                        onSave(
                            AnniversaryEntry(
                                id = initialEntry?.id ?: 0L,
                                title = trimmed,
                                subtitle = subtitle.trim(),
                                category = category,
                                calendarSystem = calendarSystem,
                                monthNumber = clampedMonth,
                                day = clampedDay,
                                originYear = validYear,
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
