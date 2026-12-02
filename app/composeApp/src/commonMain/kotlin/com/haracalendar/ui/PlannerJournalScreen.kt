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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.haracalendar.core.CalendarCore
import com.haracalendar.core.ProductivityCore
import com.haracalendar.localization.HaraStrings
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppSettings
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.DateNote
import com.haracalendar.model.EtDate
import com.haracalendar.model.JournalEntry
import com.haracalendar.model.JournalMood
import com.haracalendar.model.NationalHoliday
import com.haracalendar.model.NoteColorTag
import com.haracalendar.model.PlannerBlock
import com.haracalendar.model.TimeMagnitude
import com.haracalendar.model.TodoItem
import com.haracalendar.model.UserEvent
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
fun PlannerJournalScreen(
    todayEt: EtDate,
    initialDate: EtDate,
    initialTab: Int = 0,
    settings: AppSettings,
    plannerBlocks: List<PlannerBlock>,
    journalEntries: List<JournalEntry>,
    dateNotes: List<DateNote> = emptyList(),
    allEvents: List<UserEvent>,
    todos: List<TodoItem>,
    onOpenDrawer: () -> Unit,
    onChangeCalendarSystem: (CalendarSystem) -> Unit,
    onAddBlock: (PlannerBlock) -> Unit,
    onUpdateBlock: (PlannerBlock) -> Unit,
    onDeleteBlock: (Long) -> Unit,
    onUpsertJournal: (JournalEntry) -> Unit,
    onDeleteJournal: (Int) -> Unit,
    onAddDateNote: (DateNote) -> Unit = {},
    onUpdateDateNote: (DateNote) -> Unit = {},
    onDeleteDateNote: (Long) -> Unit = {},
    onShowMessage: (String) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val todayJdn = remember(todayEt) { CalendarCore.etToJdn(todayEt.day, todayEt.month0, todayEt.year) }
    val initialJdn = remember(initialDate) { CalendarCore.etToJdn(initialDate.day, initialDate.month0, initialDate.year) }

    var selectedJdn by remember { mutableIntStateOf(initialJdn) }
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    LaunchedEffect(initialJdn, initialTab) {
        selectedJdn = initialJdn
        selectedTab = initialTab.coerceIn(0, 2)
    }

    var showBlockEditor by remember { mutableStateOf(false) }
    var editingBlock by remember { mutableStateOf<PlannerBlock?>(null) }
    var blockPendingDelete by remember { mutableStateOf<PlannerBlock?>(null) }
    var journalJdnPendingDelete by remember { mutableStateOf<Int?>(null) }
    var showNoteEditor by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<DateNote?>(null) }
    var notePendingDelete by remember { mutableStateOf<DateNote?>(null) }

    val selectedEt = remember(selectedJdn) { CalendarCore.jdnToEt(selectedJdn) }
    val selectedGc = remember(selectedJdn) { CalendarCore.jdnToGc(selectedJdn) }

    val dayBlocks = remember(plannerBlocks, selectedJdn) {
        ProductivityCore.sortPlannerBlocks(plannerBlocks.filter { it.dateJdn == selectedJdn })
    }
    val dayNotes = remember(dateNotes, selectedJdn) {
        ProductivityCore.notesForDate(dateNotes, selectedJdn)
    }
    val dayHolidays = remember(selectedEt) { CalendarCore.getHolidaysOnDate(selectedEt) }
    val dayEvents = remember(allEvents, selectedEt) {
        allEvents.filter {
            it.month0 == selectedEt.month0 && it.day == selectedEt.day &&
                (!it.notifyThisYearOnly || it.year == selectedEt.year)
        }
    }
    val dayTodos = remember(todos, selectedJdn) {
        todos.filter { it.dueJdn == selectedJdn }
    }
    val currentEntry = remember(journalEntries, selectedJdn) {
        journalEntries.firstOrNull { it.dateJdn == selectedJdn }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        HaraTopBar(
            title = strings.plannerJournalTitle,
            subtitle = strings.plannerJournalSubtitle,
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

        DaySelectorCard(
            selectedJdn = selectedJdn,
            todayJdn = todayJdn,
            selectedEt = selectedEt,
            selectedGc = selectedGc,
            settings = settings,
            doneBlocksCount = dayBlocks.count { it.isDone },
            totalBlocksCount = dayBlocks.size,
            dayNotesCount = dayNotes.size,
            journalCount = journalEntries.size,
            onPrevDay = { selectedJdn -= 1 },
            onNextDay = { selectedJdn += 1 },
            onResetToday = { selectedJdn = todayJdn }
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = tokens.surface,
            contentColor = tokens.warmGoldText,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = tokens.warmGoldText
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${strings.tabDailyPlanner} (${dayBlocks.size})",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                selectedContentColor = tokens.warmGoldText,
                unselectedContentColor = tokens.textMuted
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${strings.tabJournal} (${journalEntries.size})",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                selectedContentColor = tokens.warmGoldText,
                unselectedContentColor = tokens.textMuted
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${strings.tabDateNotes} (${dayNotes.size})",
                            fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                selectedContentColor = tokens.warmGoldText,
                unselectedContentColor = tokens.textMuted
            )
        }

        when (selectedTab) {
            0 -> DailyPlannerTabContent(
                dayBlocks = dayBlocks,
                dayHolidays = dayHolidays,
                dayEvents = dayEvents,
                dayTodos = dayTodos,
                settings = settings,
                onAddBlock = {
                    editingBlock = null
                    showBlockEditor = true
                },
                onToggleBlockDone = { block ->
                    onUpdateBlock(block.copy(isDone = !block.isDone))
                },
                onEditBlock = { block ->
                    editingBlock = block
                    showBlockEditor = true
                },
                onDeleteBlock = { block -> blockPendingDelete = block }
            )

            1 -> JournalTabContent(
                selectedJdn = selectedJdn,
                currentEntry = currentEntry,
                allEntries = journalEntries,
                settings = settings,
                onSaveEntry = { entry ->
                    onUpsertJournal(entry)
                    onShowMessage(strings.msgJournalSaved)
                },
                onRequestDeleteEntry = { jdn -> journalJdnPendingDelete = jdn },
                onSelectHistoryEntry = { jdn -> selectedJdn = jdn },
                onValidationError = { msg -> onShowMessage(msg) }
            )

            else -> DateNotesTabContent(
                selectedJdn = selectedJdn,
                dayNotes = dayNotes,
                allNotes = dateNotes,
                settings = settings,
                onAddNote = {
                    editingNote = null
                    showNoteEditor = true
                },
                onEditNote = { note ->
                    editingNote = note
                    showNoteEditor = true
                },
                onTogglePin = { note ->
                    onUpdateDateNote(note.copy(isPinned = !note.isPinned, updatedJdn = todayJdn))
                },
                onDeleteNote = { note -> notePendingDelete = note },
                onJumpToDate = { jdn -> selectedJdn = jdn }
            )
        }
    }

    if (showBlockEditor) {
        PlannerBlockEditorDialog(
            initialBlock = editingBlock,
            dateJdn = selectedJdn,
            settings = settings,
            onDismiss = {
                showBlockEditor = false
                editingBlock = null
            },
            onSave = { savedBlock ->
                if (editingBlock == null) {
                    onAddBlock(savedBlock)
                } else {
                    onUpdateBlock(savedBlock)
                }
                showBlockEditor = false
                editingBlock = null
                onShowMessage(strings.msgBlockSaved)
            }
        )
    }

    blockPendingDelete?.let { block ->
        AlertDialog(
            onDismissRequest = { blockPendingDelete = null },
            containerColor = tokens.surfaceElevated,
            title = {
                Text(
                    text = block.title,
                    color = tokens.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strings.deleteBlockConfirmBody,
                    color = tokens.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteBlock(block.id)
                        blockPendingDelete = null
                        onShowMessage(strings.msgBlockDeleted)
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
                TextButton(onClick = { blockPendingDelete = null }) {
                    Text(strings.cancel, color = tokens.textMuted)
                }
            }
        )
    }

    journalJdnPendingDelete?.let { targetJdn ->
        AlertDialog(
            onDismissRequest = { journalJdnPendingDelete = null },
            containerColor = tokens.surfaceElevated,
            title = {
                Text(
                    text = strings.clearJournalCta,
                    color = tokens.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strings.deleteJournalConfirmBody,
                    color = tokens.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteJournal(targetJdn)
                        journalJdnPendingDelete = null
                        onShowMessage(strings.msgJournalDeleted)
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
                TextButton(onClick = { journalJdnPendingDelete = null }) {
                    Text(strings.cancel, color = tokens.textMuted)
                }
            }
        )
    }

    if (showNoteEditor) {
        DateNoteEditorDialog(
            initialNote = editingNote,
            dateJdn = selectedJdn,
            todayJdn = todayJdn,
            language = settings.language,
            onDismiss = {
                showNoteEditor = false
                editingNote = null
            },
            onSave = { savedNote ->
                if (editingNote == null) {
                    onAddDateNote(savedNote)
                } else {
                    onUpdateDateNote(savedNote)
                }
                showNoteEditor = false
                editingNote = null
                onShowMessage(strings.msgNoteSaved)
            },
            onDelete = editingNote?.let { existing ->
                {
                    showNoteEditor = false
                    editingNote = null
                    notePendingDelete = existing
                }
            }
        )
    }

    notePendingDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { notePendingDelete = null },
            containerColor = tokens.surfaceElevated,
            title = {
                Text(
                    text = note.title.ifBlank { strings.tabDateNotes },
                    color = tokens.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strings.deleteNoteConfirmBody,
                    color = tokens.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDateNote(note.id)
                        notePendingDelete = null
                        onShowMessage(strings.msgNoteDeleted)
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
                TextButton(onClick = { notePendingDelete = null }) {
                    Text(strings.cancel, color = tokens.textMuted)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DaySelectorCard(
    selectedJdn: Int,
    todayJdn: Int,
    selectedEt: EtDate,
    selectedGc: com.haracalendar.model.GcDate,
    settings: AppSettings,
    doneBlocksCount: Int,
    totalBlocksCount: Int,
    dayNotesCount: Int,
    journalCount: Int,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onResetToday: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val isToday = selectedJdn == todayJdn

    val primaryDate = remember(selectedEt, selectedGc, settings) {
        if (settings.calendarSystem == CalendarSystem.ETHIOPIAN) {
            CalendarCore.formatEtLocalized(selectedEt, settings.language, settings.useGeezInApp)
        } else {
            CalendarCore.formatGcLocalized(selectedGc, settings.language)
        }
    }
    val secondaryDate = remember(selectedEt, selectedGc, settings) {
        if (settings.calendarSystem == CalendarSystem.ETHIOPIAN) {
            CalendarCore.formatGcLocalized(selectedGc, settings.language)
        } else {
            CalendarCore.formatEtLocalized(selectedEt, settings.language, settings.useGeezInApp)
        }
    }

    HaraCard(
        modifier = Modifier.padding(horizontal = HaraSpacing.lg, vertical = HaraSpacing.sm),
        elevated = true,
        accentBorder = if (isToday) tokens.warmGold.copy(alpha = 0.65f) else tokens.borderAccent,
        contentPadding = HaraSpacing.md
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPrevDay,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(tokens.surface)
                    .border(1.dp, tokens.border, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = strings.prevMonthDesc,
                    tint = tokens.textPrimary
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = HaraSpacing.sm)
                    .clickable(onClick = onResetToday),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = primaryDate,
                    color = tokens.warmGoldText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = secondaryDate,
                    color = tokens.lakeTana,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onNextDay,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(tokens.surface)
                    .border(1.dp, tokens.border, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = strings.nextMonthDesc,
                    tint = tokens.textPrimary
                )
            }
        }
        Spacer(Modifier.height(HaraSpacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HaraStatusPill(
                    text = "${strings.plannedBlocksMetric}: $doneBlocksCount/$totalBlocksCount",
                    containerColor = tokens.lakeTanaContainer,
                    contentColor = tokens.lakeTana
                )
                HaraStatusPill(
                    text = "${strings.tabDateNotes}: $dayNotesCount",
                    containerColor = tokens.warmGoldContainer,
                    contentColor = tokens.warmGoldText
                )
                HaraStatusPill(
                    text = "${strings.journalEntriesMetric}: $journalCount",
                    containerColor = tokens.highlandGreenContainer,
                    contentColor = tokens.highlandGreen
                )
            }
            if (!isToday) {
                TextButton(onClick = onResetToday) {
                    Text(
                        text = strings.todayChip,
                        color = tokens.warmGoldText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                HaraStatusPill(
                    text = strings.todayChip,
                    containerColor = tokens.warmGoldContainer,
                    contentColor = tokens.warmGoldText
                )
            }
        }
    }
}

@Composable
private fun DailyPlannerTabContent(
    dayBlocks: List<PlannerBlock>,
    dayHolidays: List<NationalHoliday>,
    dayEvents: List<UserEvent>,
    dayTodos: List<TodoItem>,
    settings: AppSettings,
    onAddBlock: () -> Unit,
    onToggleBlockDone: (PlannerBlock) -> Unit,
    onEditBlock: (PlannerBlock) -> Unit,
    onDeleteBlock: (PlannerBlock) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = HaraSpacing.lg, vertical = HaraSpacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onAddBlock,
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
                    text = strings.addBlockCta.removePrefix("+ ").trim(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(HaraSpacing.sm))

        if (dayBlocks.isEmpty() && dayHolidays.isEmpty() && dayEvents.isEmpty() && dayTodos.isEmpty()) {
            HaraEmptyState(
                icon = Icons.Default.Schedule,
                title = strings.noBlocksEmptyTitle,
                subtitle = strings.noBlocksEmptySubtitle,
                actionLabel = strings.addBlockCta,
                onAction = onAddBlock,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(HaraSpacing.sm)
            ) {
                if (dayBlocks.isEmpty()) {
                    item {
                        HaraCard(elevated = false) {
                            Text(
                                text = strings.noBlocksEmptySubtitle,
                                color = tokens.textMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    items(dayBlocks, key = { it.id }) { block ->
                        PlannerBlockCard(
                            block = block,
                            language = settings.language,
                            onToggleDone = { onToggleBlockDone(block) },
                            onEdit = { onEditBlock(block) },
                            onDelete = { onDeleteBlock(block) }
                        )
                    }
                }

                if (dayHolidays.isNotEmpty() || dayEvents.isNotEmpty() || dayTodos.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(HaraSpacing.sm))
                        Text(
                            text = strings.alsoOnThisDayHeader,
                            color = tokens.warmGoldText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(dayHolidays, key = { "h_${it.id}" }) { holiday ->
                        val title = if (settings.language == AppLanguage.AMHARIC) {
                            holiday.amharicTitle
                        } else {
                            holiday.englishTitle
                        }
                        HaraCard(
                            elevated = false,
                            accentBorder = tokens.warmGold.copy(alpha = 0.4f),
                            contentPadding = HaraSpacing.md
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = tokens.warmGoldText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = title,
                                    color = tokens.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    items(dayEvents, key = { "e_${it.id}" }) { ev ->
                        val period = if (settings.language == AppLanguage.AMHARIC) {
                            ev.magnitude.amharicLabel
                        } else {
                            ev.magnitude.englishLabel
                        }
                        val minStr = ev.minute.toString().padStart(2, '0')
                        val placeSuffix = if (ev.place.isNotBlank()) " • ${ev.place}" else ""
                        HaraCard(elevated = false, contentPadding = HaraSpacing.md) {
                            Text(
                                text = "• ${ev.name}",
                                color = tokens.highlandGreen,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${ev.hour}:$minStr $period$placeSuffix",
                                color = tokens.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                    items(dayTodos, key = { "t_${it.id}" }) { todo ->
                        val prefix = if (todo.isCompleted) "☑" else "☐"
                        HaraCard(elevated = false, contentPadding = HaraSpacing.md) {
                            Text(
                                text = "$prefix ${todo.title}",
                                color = if (todo.isCompleted) tokens.textMuted else tokens.lakeTana,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(HaraSpacing.xl)) }
            }
        }
    }
}

@Composable
private fun PlannerBlockCard(
    block: PlannerBlock,
    language: AppLanguage,
    onToggleDone: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val minStr = block.minute.toString().padStart(2, '0')
    val period = if (language == AppLanguage.AMHARIC) block.magnitude.amharicLabel else block.magnitude.englishLabel

    HaraCard(
        elevated = !block.isDone,
        accentBorder = if (block.isDone) tokens.highlandGreen.copy(alpha = 0.5f) else tokens.borderAccent,
        contentPadding = HaraSpacing.md
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (block.isDone) tokens.highlandGreen else tokens.surface)
                    .border(
                        width = 2.dp,
                        color = if (block.isDone) tokens.highlandGreen else tokens.warmGold,
                        shape = CircleShape
                    )
                    .clickable(onClick = onToggleDone),
                contentAlignment = Alignment.Center
            ) {
                if (block.isDone) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.width(HaraSpacing.md))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onToggleDone)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HaraStatusPill(
                        text = "${block.hour12}:$minStr $period",
                        containerColor = tokens.warmGoldContainer,
                        contentColor = tokens.warmGoldText
                    )
                    HaraStatusPill(
                        text = "${block.durationMinutes} ${strings.minutesUnit}",
                        containerColor = tokens.lakeTanaContainer,
                        contentColor = tokens.lakeTana
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = block.title,
                    color = if (block.isDone) tokens.textMuted else tokens.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (block.isDone) TextDecoration.LineThrough else TextDecoration.None
                )
                if (block.notes.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = block.notes,
                        color = tokens.textMuted,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row {
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = strings.edit,
                        tint = tokens.lakeTana,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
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
private fun JournalTabContent(
    selectedJdn: Int,
    currentEntry: JournalEntry?,
    allEntries: List<JournalEntry>,
    settings: AppSettings,
    onSaveEntry: (JournalEntry) -> Unit,
    onRequestDeleteEntry: (Int) -> Unit,
    onSelectHistoryEntry: (Int) -> Unit,
    onValidationError: (String) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    var mood by remember(selectedJdn, currentEntry) {
        mutableStateOf(currentEntry?.mood ?: JournalMood.GRATEFUL)
    }
    var title by remember(selectedJdn, currentEntry) {
        mutableStateOf(currentEntry?.title ?: "")
    }
    var body by remember(selectedJdn, currentEntry) {
        mutableStateOf(currentEntry?.body ?: "")
    }
    var gratitude by remember(selectedJdn, currentEntry) {
        mutableStateOf(currentEntry?.gratitude ?: "")
    }
    var searchQuery by remember { mutableStateOf("") }

    val filteredHistory = remember(allEntries, searchQuery) {
        ProductivityCore.searchJournalEntries(allEntries, searchQuery)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = HaraSpacing.lg, vertical = HaraSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(HaraSpacing.md)
    ) {
        item {
            HaraCard(elevated = true, accentBorder = tokens.borderAccent) {
                Text(
                    text = strings.journalMoodLabel,
                    color = tokens.warmGoldText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    JournalMood.entries.forEach { m ->
                        val label = if (settings.language == AppLanguage.AMHARIC) {
                            "${m.emoji} ${m.amharicLabel}"
                        } else {
                            "${m.emoji} ${m.englishLabel}"
                        }
                        HaraFilterPill(
                            label = label,
                            selected = mood == m,
                            onClick = { mood = m }
                        )
                    }
                }

                Spacer(Modifier.height(HaraSpacing.md))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.journalTitleLabel) },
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

                Spacer(Modifier.height(HaraSpacing.sm))
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text(strings.journalBodyLabel) },
                    minLines = 3,
                    maxLines = 8,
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
                OutlinedTextField(
                    value = gratitude,
                    onValueChange = { gratitude = it },
                    label = { Text(strings.journalGratitudeLabel) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.highlandGreen,
                        unfocusedBorderColor = tokens.border,
                        focusedTextColor = tokens.textPrimary,
                        unfocusedTextColor = tokens.textPrimary,
                        focusedLabelColor = tokens.highlandGreen,
                        unfocusedLabelColor = tokens.textMuted
                    )
                )

                Spacer(Modifier.height(HaraSpacing.md))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (currentEntry != null) {
                        OutlinedButton(
                            onClick = { onRequestDeleteEntry(selectedJdn) },
                            shape = RoundedCornerShape(HaraRadius.md),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.error)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(strings.delete, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Button(
                        onClick = {
                            if (title.isBlank() && body.isBlank() && gratitude.isBlank()) {
                                onValidationError(strings.msgJournalMissingContent)
                                return@Button
                            }
                            onSaveEntry(
                                JournalEntry(
                                    dateJdn = selectedJdn,
                                    mood = mood,
                                    title = title.trim(),
                                    body = body.trim(),
                                    gratitude = gratitude.trim()
                                )
                            )
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.warmGold,
                            contentColor = tokens.onWarmGold
                        ),
                        shape = RoundedCornerShape(HaraRadius.md)
                    ) {
                        Text(strings.saveJournalCta, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            HorizontalDivider(color = tokens.border)
            Spacer(Modifier.height(HaraSpacing.sm))
            Text(
                text = strings.recentEntriesHeader,
                color = tokens.warmGoldText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(HaraSpacing.xs))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchJournalHint, color = tokens.textMuted) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = tokens.lakeTana)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = strings.reset, tint = tokens.textMuted)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(HaraRadius.md),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.warmGold,
                    unfocusedBorderColor = tokens.border,
                    focusedTextColor = tokens.textPrimary,
                    unfocusedTextColor = tokens.textPrimary
                )
            )
        }

        if (filteredHistory.isEmpty()) {
            item {
                HaraCard(elevated = false) {
                    Text(
                        text = strings.noJournalEntriesEmpty,
                        color = tokens.textMuted,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(filteredHistory, key = { it.dateJdn }) { entry ->
                JournalHistoryCard(
                    entry = entry,
                    isSelected = entry.dateJdn == selectedJdn,
                    settings = settings,
                    onClick = { onSelectHistoryEntry(entry.dateJdn) }
                )
            }
        }
        item { Spacer(Modifier.height(HaraSpacing.xl)) }
    }
}

@Composable
private fun JournalHistoryCard(
    entry: JournalEntry,
    isSelected: Boolean,
    settings: AppSettings,
    onClick: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val et = remember(entry.dateJdn) { CalendarCore.jdnToEt(entry.dateJdn) }
    val gc = remember(entry.dateJdn) { CalendarCore.jdnToGc(entry.dateJdn) }
    val dateLabel = remember(et, gc, settings) {
        if (settings.calendarSystem == CalendarSystem.ETHIOPIAN) {
            CalendarCore.formatEtLocalized(et, settings.language, settings.useGeezInApp)
        } else {
            CalendarCore.formatGcLocalized(gc, settings.language)
        }
    }
    val moodLabel = if (settings.language == AppLanguage.AMHARIC) {
        "${entry.mood.emoji} ${entry.mood.amharicLabel}"
    } else {
        "${entry.mood.emoji} ${entry.mood.englishLabel}"
    }

    HaraCard(
        elevated = isSelected,
        accentBorder = if (isSelected) tokens.warmGold else tokens.border,
        onClick = onClick,
        contentPadding = HaraSpacing.md
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dateLabel,
                color = tokens.warmGoldText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(8.dp))
            HaraStatusPill(
                text = moodLabel,
                containerColor = tokens.lakeTanaContainer,
                contentColor = tokens.lakeTana
            )
        }
        if (entry.title.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = entry.title,
                color = tokens.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        if (entry.body.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = entry.body,
                color = tokens.textSecondary,
                fontSize = 13.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (entry.gratitude.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = tokens.highlandGreen,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = entry.gratitude,
                    color = tokens.highlandGreen,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlannerBlockEditorDialog(
    initialBlock: PlannerBlock?,
    dateJdn: Int,
    settings: AppSettings,
    onDismiss: () -> Unit,
    onSave: (PlannerBlock) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    var title by remember(initialBlock) { mutableStateOf(initialBlock?.title ?: "") }
    var notes by remember(initialBlock) { mutableStateOf(initialBlock?.notes ?: "") }
    var hour12 by remember(initialBlock) { mutableIntStateOf(initialBlock?.hour12 ?: 3) }
    var minute by remember(initialBlock) { mutableIntStateOf(initialBlock?.minute ?: 0) }
    var magnitude by remember(initialBlock) { mutableStateOf(initialBlock?.magnitude ?: TimeMagnitude.MORNING) }
    var duration by remember(initialBlock) { mutableIntStateOf(initialBlock?.durationMinutes ?: 60) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
                text = if (initialBlock == null) strings.newBlockTitle else strings.editBlockTitle,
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
                label = { Text(strings.blockTitleLabel) },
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
            Spacer(Modifier.height(HaraSpacing.sm))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.blockNotesLabel) },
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

            Spacer(Modifier.height(HaraSpacing.md))
            Text(
                text = strings.eventTimeSection,
                color = tokens.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HaraSpacing.sm)
            ) {
                PlannerStepper(
                    label = strings.hourLabel,
                    value = hour12.toString(),
                    onDec = { hour12 = if (hour12 <= 1) 12 else hour12 - 1 },
                    onInc = { hour12 = if (hour12 >= 12) 1 else hour12 + 1 },
                    modifier = Modifier.weight(1f)
                )
                PlannerStepper(
                    label = strings.minuteLabel,
                    value = minute.toString().padStart(2, '0'),
                    onDec = { minute = if (minute < 15) 45 else minute - 15 },
                    onInc = { minute = (minute + 15) % 60 },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TimeMagnitude.entries.forEach { mag ->
                    val label = if (settings.language == AppLanguage.AMHARIC) mag.amharicLabel else mag.englishLabel
                    HaraFilterPill(
                        label = label,
                        selected = magnitude == mag,
                        onClick = { magnitude = mag }
                    )
                }
            }

            Spacer(Modifier.height(HaraSpacing.md))
            Text(
                text = strings.durationLabel,
                color = tokens.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(15, 30, 45, 60, 90, 120).forEach { mins ->
                    HaraFilterPill(
                        label = "$mins ${strings.minutesUnit}",
                        selected = duration == mins,
                        onClick = { duration = mins }
                    )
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
                            errorMessage = strings.msgBlockMissingTitle
                            return@Button
                        }
                        onSave(
                            PlannerBlock(
                                id = initialBlock?.id ?: 0L,
                                dateJdn = dateJdn,
                                title = trimmed,
                                notes = notes.trim(),
                                hour12 = hour12,
                                minute = minute,
                                magnitude = magnitude,
                                durationMinutes = duration,
                                isDone = initialBlock?.isDone ?: false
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
private fun PlannerStepper(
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
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, color = tokens.textMuted, fontSize = 10.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onDec, modifier = Modifier.size(34.dp)) {
                Text("−", color = tokens.lakeTana, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = value,
                color = tokens.warmGoldText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onInc, modifier = Modifier.size(34.dp)) {
                Text("+", color = tokens.lakeTana, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DateNotesTabContent(
    selectedJdn: Int,
    dayNotes: List<DateNote>,
    allNotes: List<DateNote>,
    settings: AppSettings,
    onAddNote: () -> Unit,
    onEditNote: (DateNote) -> Unit,
    onTogglePin: (DateNote) -> Unit,
    onDeleteNote: (DateNote) -> Unit,
    onJumpToDate: (Int) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    var searchQuery by remember { mutableStateOf("") }

    val filteredAllNotes = remember(allNotes, searchQuery) {
        ProductivityCore.searchAndSortDateNotes(allNotes, searchQuery)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = HaraSpacing.lg, vertical = HaraSpacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.attachedNotesSectionTitle,
                color = tokens.warmGoldText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = onAddNote,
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
                    text = strings.attachNoteShort.removePrefix("+ ").trim(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(HaraSpacing.sm))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(HaraSpacing.sm)
        ) {
            if (dayNotes.isEmpty()) {
                item(key = "notes_empty") {
                    HaraEmptyState(
                        icon = Icons.Default.Description,
                        title = strings.dateNotesEmptyTitle,
                        subtitle = strings.dateNotesEmptyBody,
                        actionLabel = strings.attachNoteShort,
                        onAction = onAddNote,
                        modifier = Modifier.padding(vertical = HaraSpacing.md)
                    )
                }
            } else {
                items(dayNotes, key = { "day_note_${it.id}" }) { note ->
                    DateNoteCard(
                        note = note,
                        dateBadge = null,
                        language = settings.language,
                        onClick = { onEditNote(note) },
                        onTogglePin = { onTogglePin(note) },
                        onDelete = { onDeleteNote(note) },
                        onJumpToDate = null
                    )
                }
            }

            if (allNotes.isNotEmpty()) {
                item(key = "all_notes_header") {
                    Spacer(Modifier.height(HaraSpacing.sm))
                    HorizontalDivider(color = tokens.border)
                    Spacer(Modifier.height(HaraSpacing.md))
                    Text(
                        text = "${strings.allNotesHeader} (${allNotes.size})",
                        color = tokens.lakeTana,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(HaraSpacing.sm))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchNotesHint, fontSize = 13.sp) },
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
                            focusedBorderColor = tokens.lakeTana,
                            unfocusedBorderColor = tokens.border,
                            focusedTextColor = tokens.textPrimary,
                            unfocusedTextColor = tokens.textPrimary
                        )
                    )
                }

                if (filteredAllNotes.isEmpty()) {
                    item(key = "all_notes_no_match") {
                        Text(
                            text = strings.noNotesSearchMatch,
                            color = tokens.textMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = HaraSpacing.sm)
                        )
                    }
                } else {
                    items(filteredAllNotes, key = { "all_note_${it.id}" }) { note ->
                        val noteEt = remember(note.dateJdn) { CalendarCore.jdnToEt(note.dateJdn) }
                        val noteGc = remember(note.dateJdn) { CalendarCore.jdnToGc(note.dateJdn) }
                        val dateBadge = remember(noteEt, noteGc, settings) {
                            if (settings.calendarSystem == CalendarSystem.ETHIOPIAN) {
                                CalendarCore.formatEtLocalized(noteEt, settings.language, settings.useGeezInApp)
                            } else {
                                CalendarCore.formatGcLocalized(noteGc, settings.language)
                            }
                        }
                        val isCurrentDay = note.dateJdn == selectedJdn
                        DateNoteCard(
                            note = note,
                            dateBadge = dateBadge,
                            highlightDateBadge = isCurrentDay,
                            language = settings.language,
                            onClick = { onEditNote(note) },
                            onTogglePin = { onTogglePin(note) },
                            onDelete = { onDeleteNote(note) },
                            onJumpToDate = { onJumpToDate(note.dateJdn) }
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(HaraSpacing.xl)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DateNoteCard(
    note: DateNote,
    dateBadge: String?,
    highlightDateBadge: Boolean = false,
    language: AppLanguage,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    onJumpToDate: (() -> Unit)?
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val tagColor = Color(note.colorTag.tintArgb)
    val tagLabel = if (language == AppLanguage.AMHARIC) note.colorTag.amharicLabel else note.colorTag.englishLabel

    HaraCard(
        elevated = note.isPinned,
        accentBorder = tagColor.copy(alpha = if (note.isPinned) 0.7f else 0.35f),
        contentPadding = HaraSpacing.md
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(tagColor)
            )
            Spacer(Modifier.width(HaraSpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HaraStatusPill(
                        text = tagLabel,
                        containerColor = tagColor.copy(alpha = 0.16f),
                        contentColor = tagColor
                    )
                    if (note.isPinned) {
                        HaraStatusPill(
                            text = strings.pinnedBadge,
                            containerColor = tokens.warmGoldContainer,
                            contentColor = tokens.warmGoldText
                        )
                    }
                    if (dateBadge != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(HaraRadius.pill))
                                .background(
                                    if (highlightDateBadge) tokens.abbayBlue else tokens.lakeTanaContainer
                                )
                                .then(
                                    if (onJumpToDate != null) Modifier.clickable(onClick = onJumpToDate)
                                    else Modifier
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = dateBadge,
                                color = if (highlightDateBadge) tokens.onAbbayBlue else tokens.lakeTana,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (note.title.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = note.title,
                        color = tokens.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = note.content,
                    color = tokens.textSecondary,
                    fontSize = 13.sp,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onTogglePin, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = strings.pinNoteLabel,
                        tint = if (note.isPinned) tokens.warmGoldText else tokens.textMuted,
                        modifier = Modifier.size(17.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = strings.delete,
                        tint = tokens.error,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DateNoteEditorDialog(
    initialNote: DateNote?,
    dateJdn: Int,
    todayJdn: Int,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (DateNote) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    var title by remember(initialNote) { mutableStateOf(initialNote?.title ?: "") }
    var content by remember(initialNote) { mutableStateOf(initialNote?.content ?: "") }
    var colorTag by remember(initialNote) { mutableStateOf(initialNote?.colorTag ?: NoteColorTag.GOLD) }
    var isPinned by remember(initialNote) { mutableStateOf(initialNote?.isPinned ?: false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val etDate = remember(dateJdn) { CalendarCore.jdnToEt(dateJdn) }
    val gcDate = remember(dateJdn) { CalendarCore.jdnToGc(dateJdn) }
    val dateHeader = remember(etDate, gcDate, language) {
        "${CalendarCore.formatEtLocalized(etDate, language, false)} • ${CalendarCore.formatGcLocalized(gcDate, language)}"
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
                text = if (initialNote == null) strings.addNoteTitle else strings.editNoteTitle,
                color = tokens.warmGoldText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = dateHeader,
                color = tokens.lakeTana,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(HaraSpacing.md))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(strings.noteTitleLabel) },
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
            Spacer(Modifier.height(HaraSpacing.sm))

            OutlinedTextField(
                value = content,
                onValueChange = {
                    content = it
                    errorMessage = null
                },
                label = { Text(strings.noteContentLabel) },
                minLines = 3,
                maxLines = 6,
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
                text = strings.noteColorLabel,
                color = tokens.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NoteColorTag.entries.forEach { tag ->
                    val label = if (language == AppLanguage.AMHARIC) tag.amharicLabel else tag.englishLabel
                    val tagColor = Color(tag.tintArgb)
                    val selected = colorTag == tag
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(HaraRadius.pill))
                            .background(if (selected) tagColor.copy(alpha = 0.22f) else tokens.surface)
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) tagColor else tokens.border,
                                shape = RoundedCornerShape(HaraRadius.pill)
                            )
                            .clickable { colorTag = tag }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(tagColor)
                        )
                        Text(
                            text = label,
                            color = if (selected) tagColor else tokens.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(HaraSpacing.md))
            HaraFilterPill(
                label = strings.pinNoteLabel,
                selected = isPinned,
                onClick = { isPinned = !isPinned }
            )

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text(strings.delete, color = tokens.error, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onDismiss) {
                        Text(strings.cancel, color = tokens.textMuted)
                    }
                    Button(
                        onClick = {
                            val trimmedContent = content.trim()
                            if (trimmedContent.isEmpty()) {
                                errorMessage = strings.msgNoteMissingContent
                                return@Button
                            }
                            onSave(
                                DateNote(
                                    id = initialNote?.id ?: 0L,
                                    dateJdn = dateJdn,
                                    title = title.trim(),
                                    content = trimmedContent,
                                    colorTag = colorTag,
                                    isPinned = isPinned,
                                    updatedJdn = todayJdn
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
}
