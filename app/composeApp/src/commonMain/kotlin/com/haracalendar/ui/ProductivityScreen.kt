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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.TrackChanges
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
import androidx.compose.ui.text.input.KeyboardType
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
import com.haracalendar.model.DateParseResult
import com.haracalendar.model.EtDate
import com.haracalendar.model.GcDate
import com.haracalendar.model.Habit
import com.haracalendar.model.HabitCategory
import com.haracalendar.model.HabitFrequency
import com.haracalendar.model.JournalEntry
import com.haracalendar.model.PlannerBlock
import com.haracalendar.model.TodoItem
import com.haracalendar.model.TodoPriority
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

private enum class TodoFilter {
    PENDING,
    ALL,
    COMPLETED
}

private enum class DuePreset {
    NONE,
    TODAY,
    TOMORROW,
    CUSTOM
}

@Composable
fun ProductivityScreen(
    todayEt: EtDate,
    todayGc: GcDate,
    settings: AppSettings,
    todos: List<TodoItem>,
    habits: List<Habit>,
    plannerBlocks: List<PlannerBlock> = emptyList(),
    journalEntries: List<JournalEntry> = emptyList(),
    initialTab: Int = 0,
    onOpenDrawer: () -> Unit,
    onChangeCalendarSystem: (CalendarSystem) -> Unit,
    onAddTodo: (TodoItem) -> Unit,
    onUpdateTodo: (TodoItem) -> Unit,
    onDeleteTodo: (Long) -> Unit,
    onClearCompletedTodos: () -> Unit,
    onAddHabit: (Habit) -> Unit,
    onUpdateHabit: (Habit) -> Unit,
    onToggleHabitCheckIn: (Long, Int) -> Unit,
    onDeleteHabit: (Long) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val todayJdn = remember(todayEt) { CalendarCore.etToJdn(todayEt.day, todayEt.month0, todayEt.year) }

    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    LaunchedEffect(initialTab) {
        selectedTab = initialTab.coerceIn(0, 2)
    }

    var todoFilter by remember { mutableStateOf(TodoFilter.PENDING) }
    var showTodoEditor by remember { mutableStateOf(false) }
    var editingTodo by remember { mutableStateOf<TodoItem?>(null) }
    var todoPendingDelete by remember { mutableStateOf<TodoItem?>(null) }

    var showHabitEditor by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }
    var habitPendingDelete by remember { mutableStateOf<Habit?>(null) }

    val sortedTodos = remember(todos) { ProductivityCore.sortTodos(todos) }
    val pendingTodoCount = remember(todos) { todos.count { !it.isCompleted } }
    val completedTodoCount = remember(todos) { todos.count { it.isCompleted } }
    val habitsDoneTodayCount = remember(habits, todayJdn) {
        habits.count { todayJdn in it.completedJdns }
    }

    val filteredTodos = remember(sortedTodos, todoFilter) {
        when (todoFilter) {
            TodoFilter.PENDING -> sortedTodos.filter { !it.isCompleted }
            TodoFilter.COMPLETED -> sortedTodos.filter { it.isCompleted }
            TodoFilter.ALL -> sortedTodos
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
            title = strings.productivityTitle,
            subtitle = strings.productivitySubtitle,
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

        // Daily Momentum Summary Strip
        DailyMomentumCard(
            todayEt = todayEt,
            todayGc = todayGc,
            settings = settings,
            pendingTodoCount = pendingTodoCount,
            habitsDoneToday = habitsDoneTodayCount,
            totalHabits = habits.size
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
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TaskAlt,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${strings.tabTodos} ($pendingTodoCount)",
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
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
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrackChanges,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${strings.tabHabits} (${habits.size})",
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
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
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = strings.tabWeeklyReview,
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Medium,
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
            0 -> TodoTabContent(
                filteredTodos = filteredTodos,
                todoFilter = todoFilter,
                completedCount = completedTodoCount,
                todayJdn = todayJdn,
                settings = settings,
                onFilterChange = { todoFilter = it },
                onAddClick = {
                    editingTodo = null
                    showTodoEditor = true
                },
                onClearCompleted = onClearCompletedTodos,
                onToggleTodo = { item ->
                    val nowCompleted = !item.isCompleted
                    onUpdateTodo(
                        item.copy(
                            isCompleted = nowCompleted,
                            completedJdn = if (nowCompleted) todayJdn else null
                        )
                    )
                },
                onEditTodo = { item ->
                    editingTodo = item
                    showTodoEditor = true
                },
                onDeleteTodo = { item -> todoPendingDelete = item }
            )

            1 -> HabitsTabContent(
                habits = habits,
                todayJdn = todayJdn,
                settings = settings,
                onAddClick = {
                    editingHabit = null
                    showHabitEditor = true
                },
                onToggleCheckIn = onToggleHabitCheckIn,
                onEditHabit = { habit ->
                    editingHabit = habit
                    showHabitEditor = true
                },
                onDeleteHabit = { habit -> habitPendingDelete = habit }
            )

            else -> WeeklyReviewTabContent(
                todayJdn = todayJdn,
                settings = settings,
                todos = todos,
                habits = habits,
                plannerBlocks = plannerBlocks,
                journalEntries = journalEntries,
                onMarkDone = { item ->
                    onUpdateTodo(item.copy(isCompleted = true, completedJdn = todayJdn))
                    onShowMessage(strings.msgTodoSaved)
                },
                onMoveToToday = { item ->
                    onUpdateTodo(item.copy(dueJdn = todayJdn))
                    onShowMessage(strings.msgTodoSaved)
                }
            )
        }
    }

    if (showTodoEditor) {
        TodoEditorDialog(
            initialTodo = editingTodo,
            todayEt = todayEt,
            todayGc = todayGc,
            todayJdn = todayJdn,
            settings = settings,
            onDismiss = {
                showTodoEditor = false
                editingTodo = null
            },
            onSave = { savedTodo ->
                if (editingTodo == null) {
                    onAddTodo(savedTodo)
                } else {
                    onUpdateTodo(savedTodo)
                }
                showTodoEditor = false
                editingTodo = null
                onShowMessage(strings.msgTodoSaved)
            }
        )
    }

    if (showHabitEditor) {
        HabitEditorDialog(
            initialHabit = editingHabit,
            todayJdn = todayJdn,
            settings = settings,
            onDismiss = {
                showHabitEditor = false
                editingHabit = null
            },
            onSave = { savedHabit ->
                if (editingHabit == null) {
                    onAddHabit(savedHabit)
                } else {
                    onUpdateHabit(savedHabit)
                }
                showHabitEditor = false
                editingHabit = null
                onShowMessage(strings.msgHabitSaved)
            }
        )
    }

    todoPendingDelete?.let { item ->
        val tokens2 = HaraTheme.tokens
        AlertDialog(
            onDismissRequest = { todoPendingDelete = null },
            containerColor = tokens2.surfaceElevated,
            title = {
                Text(
                    text = item.title,
                    color = tokens2.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strings.deleteTodoConfirmBody,
                    color = tokens2.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTodo(item.id)
                        todoPendingDelete = null
                        onShowMessage(strings.msgTodoDeleted)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens2.error,
                        contentColor = tokens2.onError
                    )
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { todoPendingDelete = null }) {
                    Text(strings.cancel, color = tokens2.textMuted)
                }
            }
        )
    }

    habitPendingDelete?.let { habit ->
        val tokens2 = HaraTheme.tokens
        AlertDialog(
            onDismissRequest = { habitPendingDelete = null },
            containerColor = tokens2.surfaceElevated,
            title = {
                Text(
                    text = habit.name,
                    color = tokens2.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strings.deleteHabitConfirmBody,
                    color = tokens2.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteHabit(habit.id)
                        habitPendingDelete = null
                        onShowMessage(strings.msgHabitDeleted)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens2.error,
                        contentColor = tokens2.onError
                    )
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { habitPendingDelete = null }) {
                    Text(strings.cancel, color = tokens2.textMuted)
                }
            }
        )
    }
}

@Composable
private fun DailyMomentumCard(
    todayEt: EtDate,
    todayGc: GcDate,
    settings: AppSettings,
    pendingTodoCount: Int,
    habitsDoneToday: Int,
    totalHabits: Int
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val todaySubtitle = remember(todayEt, todayGc, settings.calendarSystem, settings.language, settings.useGeezInApp) {
        if (settings.calendarSystem == CalendarSystem.ETHIOPIAN) {
            CalendarCore.formatEtLocalized(todayEt, settings.language, settings.useGeezInApp)
        } else {
            CalendarCore.formatGcLocalized(todayGc, settings.language)
        }
    }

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
                    text = strings.dailyMomentumLabel,
                    color = tokens.warmGoldText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = todaySubtitle,
                    color = tokens.textMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(HaraSpacing.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip(
                    value = pendingTodoCount.toString(),
                    label = strings.openTasksMetric,
                    containerColor = tokens.lakeTanaContainer,
                    contentColor = tokens.lakeTana
                )
                MetricChip(
                    value = if (totalHabits > 0) "$habitsDoneToday/$totalHabits" else "0/0",
                    label = strings.habitsDoneMetric,
                    containerColor = tokens.highlandGreenContainer,
                    contentColor = tokens.highlandGreen
                )
            }
        }
        if (totalHabits > 0) {
            Spacer(Modifier.height(HaraSpacing.sm))
            val fraction = (habitsDoneToday.toFloat() / totalHabits.toFloat()).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(HaraRadius.pill))
                    .background(tokens.border)
            ) {
                if (fraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(6.dp)
                            .clip(RoundedCornerShape(HaraRadius.pill))
                            .background(tokens.highlandGreen)
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricChip(
    value: String,
    label: String,
    containerColor: Color,
    contentColor: Color
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(HaraRadius.md))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = contentColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = contentColor.copy(alpha = 0.85f),
            fontSize = 9.sp,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TodoTabContent(
    filteredTodos: List<TodoItem>,
    todoFilter: TodoFilter,
    completedCount: Int,
    todayJdn: Int,
    settings: AppSettings,
    onFilterChange: (TodoFilter) -> Unit,
    onAddClick: () -> Unit,
    onClearCompleted: () -> Unit,
    onToggleTodo: (TodoItem) -> Unit,
    onEditTodo: (TodoItem) -> Unit,
    onDeleteTodo: (TodoItem) -> Unit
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HaraFilterPill(
                    label = strings.filterPending,
                    selected = todoFilter == TodoFilter.PENDING,
                    onClick = { onFilterChange(TodoFilter.PENDING) }
                )
                HaraFilterPill(
                    label = strings.filterAll,
                    selected = todoFilter == TodoFilter.ALL,
                    onClick = { onFilterChange(TodoFilter.ALL) }
                )
                HaraFilterPill(
                    label = strings.filterCompleted,
                    selected = todoFilter == TodoFilter.COMPLETED,
                    onClick = { onFilterChange(TodoFilter.COMPLETED) }
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onAddClick,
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
                    text = strings.addTodoCta.removePrefix("+ ").trim(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (completedCount > 0 && todoFilter != TodoFilter.PENDING) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onClearCompleted) {
                    Text(
                        text = "${strings.clearCompletedCta} ($completedCount)",
                        color = tokens.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            Spacer(Modifier.height(HaraSpacing.sm))
        }

        if (filteredTodos.isEmpty()) {
            HaraEmptyState(
                icon = Icons.Default.CheckCircle,
                title = strings.noTodosEmptyTitle,
                subtitle = strings.noTodosEmptySubtitle,
                actionLabel = strings.addTodoCta,
                onAction = onAddClick,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(HaraSpacing.sm)
            ) {
                items(filteredTodos, key = { it.id }) { item ->
                    TodoRowCard(
                        item = item,
                        todayJdn = todayJdn,
                        settings = settings,
                        onToggle = { onToggleTodo(item) },
                        onEdit = { onEditTodo(item) },
                        onDelete = { onDeleteTodo(item) }
                    )
                }
                item { Spacer(Modifier.height(HaraSpacing.xl)) }
            }
        }
    }
}

@Composable
private fun TodoRowCard(
    item: TodoItem,
    todayJdn: Int,
    settings: AppSettings,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val isOverdue = ProductivityCore.isTodoOverdue(item, todayJdn)
    val isDueToday = ProductivityCore.isTodoDueToday(item, todayJdn)

    val priorityColor = when (item.priority) {
        TodoPriority.HIGH -> tokens.error
        TodoPriority.MEDIUM -> tokens.warmGoldText
        TodoPriority.LOW -> tokens.lakeTana
    }
    val priorityLabel = if (settings.language == AppLanguage.AMHARIC) {
        item.priority.amharicLabel
    } else {
        item.priority.englishLabel
    }

    val dueText = remember(item.dueJdn, settings.calendarSystem, settings.language, settings.useGeezInApp, todayJdn) {
        val jdn = item.dueJdn ?: return@remember null
        when {
            jdn == todayJdn -> strings.dueTodayBadge
            settings.calendarSystem == CalendarSystem.ETHIOPIAN -> {
                val et = CalendarCore.jdnToEt(jdn)
                val m = CalendarCore.etMonthName(et.month0, settings.language)
                val d = if (settings.useGeezInApp) CalendarCore.formatGeezDay(et.day) else et.day.toString()
                "$m $d, ${et.year}"
            }
            else -> {
                val gc = CalendarCore.jdnToGc(jdn)
                "${CalendarCore.GC_MONTHS_SHORT[gc.month1 - 1]} ${gc.day}, ${gc.year}"
            }
        }
    }

    HaraCard(
        elevated = !item.isCompleted,
        accentBorder = if (isOverdue) tokens.error.copy(alpha = 0.5f) else null,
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
                    .background(if (item.isCompleted) tokens.highlandGreen else tokens.surface)
                    .border(
                        width = 2.dp,
                        color = if (item.isCompleted) tokens.highlandGreen else priorityColor,
                        shape = CircleShape
                    )
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (item.isCompleted) {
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
                    .clickable(onClick = onToggle)
            ) {
                Text(
                    text = item.title,
                    color = if (item.isCompleted) tokens.textMuted else tokens.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                if (item.notes.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.notes,
                        color = tokens.textMuted,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HaraStatusPill(
                        text = priorityLabel,
                        containerColor = priorityColor.copy(alpha = 0.14f),
                        contentColor = priorityColor
                    )
                    if (dueText != null) {
                        val badgeBg = when {
                            isOverdue -> tokens.error.copy(alpha = 0.15f)
                            isDueToday -> tokens.warmGoldContainer
                            else -> tokens.lakeTanaContainer
                        }
                        val badgeFg = when {
                            isOverdue -> tokens.error
                            isDueToday -> tokens.warmGoldText
                            else -> tokens.lakeTana
                        }
                        val label = if (isOverdue) "${strings.overdueBadge} • $dueText" else dueText
                        HaraStatusPill(
                            text = label,
                            containerColor = badgeBg,
                            contentColor = badgeFg
                        )
                    }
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

@Composable
private fun HabitsTabContent(
    habits: List<Habit>,
    todayJdn: Int,
    settings: AppSettings,
    onAddClick: () -> Unit,
    onToggleCheckIn: (Long, Int) -> Unit,
    onEditHabit: (Habit) -> Unit,
    onDeleteHabit: (Habit) -> Unit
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.last7DaysLabel,
                color = tokens.textMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Button(
                onClick = onAddClick,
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
                    text = strings.addHabitCta.removePrefix("+ ").trim(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(HaraSpacing.sm))

        if (habits.isEmpty()) {
            HaraEmptyState(
                icon = Icons.Default.TrackChanges,
                title = strings.noHabitsEmptyTitle,
                subtitle = strings.noHabitsEmptySubtitle,
                actionLabel = strings.addHabitCta,
                onAction = onAddClick,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(HaraSpacing.md)
            ) {
                items(habits, key = { it.id }) { habit ->
                    HabitRowCard(
                        habit = habit,
                        todayJdn = todayJdn,
                        settings = settings,
                        onToggleDay = { jdn -> onToggleCheckIn(habit.id, jdn) },
                        onEdit = { onEditHabit(habit) },
                        onDelete = { onDeleteHabit(habit) }
                    )
                }
                item { Spacer(Modifier.height(HaraSpacing.xl)) }
            }
        }
    }
}

@Composable
private fun HabitRowCard(
    habit: Habit,
    todayJdn: Int,
    settings: AppSettings,
    onToggleDay: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val isDoneToday = todayJdn in habit.completedJdns
    val currentStreak = remember(habit, todayJdn) { ProductivityCore.currentStreak(habit, todayJdn) }
    val bestStreak = remember(habit, todayJdn) { ProductivityCore.bestStreak(habit, todayJdn) }
    val (weekDone, weekTarget) = remember(habit, todayJdn) { ProductivityCore.weeklyProgress(habit, todayJdn) }
    val sevenDays = remember(todayJdn) { ProductivityCore.lastSevenDays(todayJdn) }

    val categoryColor = when (habit.category) {
        HabitCategory.HEALTH -> tokens.highlandGreen
        HabitCategory.SPIRITUAL -> tokens.warmGoldText
        HabitCategory.LEARNING -> tokens.lakeTana
        HabitCategory.WORK -> if (tokens.isDark) HaraPalette.LakeTana400 else tokens.abbayBlue
    }
    val categoryLabel = if (settings.language == AppLanguage.AMHARIC) {
        habit.category.amharicLabel
    } else {
        habit.category.englishLabel
    }
    val freqLabel = if (settings.language == AppLanguage.AMHARIC) {
        habit.frequency.amharicLabel
    } else {
        habit.frequency.englishLabel
    }
    val streakUnit = if (habit.frequency == HabitFrequency.THREE_PER_WEEK) {
        strings.streakWeeksUnit
    } else {
        strings.streakDaysUnit
    }

    HaraCard(
        elevated = true,
        accentBorder = if (isDoneToday) tokens.highlandGreen.copy(alpha = 0.65f) else tokens.border,
        contentPadding = HaraSpacing.md
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    color = tokens.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HaraStatusPill(
                        text = categoryLabel,
                        containerColor = categoryColor.copy(alpha = 0.16f),
                        contentColor = categoryColor
                    )
                    HaraStatusPill(
                        text = freqLabel,
                        containerColor = tokens.surface,
                        contentColor = tokens.textMuted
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

        Spacer(Modifier.height(HaraSpacing.sm))

        // Streak and weekly summary bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = if (currentStreak > 0) tokens.warmGoldText else tokens.textMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${strings.currentStreakLabel}: $currentStreak $streakUnit",
                    color = if (currentStreak > 0) tokens.warmGoldText else tokens.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "${strings.bestStreakLabel}: $bestStreak • ${strings.thisWeekLabel}: $weekDone/$weekTarget",
                color = tokens.textMuted,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(HaraSpacing.sm))
        HorizontalDivider(color = tokens.border)
        Spacer(Modifier.height(HaraSpacing.sm))

        // 7-day rolling interactive grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            sevenDays.forEach { jdn ->
                val wd = CalendarCore.weekdayMon0FromJdn(jdn)
                val wdLabel = if (settings.language == AppLanguage.AMHARIC) {
                    CalendarCore.ET_WEEKDAYS_SHORT[wd]
                } else {
                    CalendarCore.GC_WEEKDAYS_SHORT[wd].take(2)
                }
                val dayNumText = if (settings.calendarSystem == CalendarSystem.ETHIOPIAN) {
                    val et = CalendarCore.jdnToEt(jdn)
                    if (settings.useGeezInApp) CalendarCore.formatGeezDay(et.day) else et.day.toString()
                } else {
                    CalendarCore.jdnToGc(jdn).day.toString()
                }
                val isChecked = jdn in habit.completedJdns
                val isToday = jdn == todayJdn

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(HaraRadius.md))
                        .clickable { onToggleDay(jdn) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = wdLabel,
                        color = if (isToday) tokens.warmGoldText else tokens.textMuted,
                        fontSize = 10.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isChecked -> tokens.highlandGreen
                                    else -> tokens.surface
                                }
                            )
                            .border(
                                width = if (isToday) 2.dp else 1.dp,
                                color = when {
                                    isToday && isChecked -> tokens.warmGold
                                    isToday -> tokens.warmGold
                                    isChecked -> tokens.highlandGreen
                                    else -> tokens.border
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isChecked) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = dayNumText,
                                color = if (isToday) tokens.textPrimary else tokens.textMuted,
                                fontSize = 11.sp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(HaraSpacing.sm))

        if (isDoneToday) {
            OutlinedButton(
                onClick = { onToggleDay(todayJdn) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(HaraRadius.md),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = tokens.highlandGreenContainer,
                    contentColor = tokens.highlandGreen
                )
            ) {
                Text(
                    text = strings.checkedTodayCta,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Button(
                onClick = { onToggleDay(todayJdn) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(HaraRadius.md),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.abbayBlue,
                    contentColor = tokens.onAbbayBlue
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = strings.checkInTodayCta,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TodoEditorDialog(
    initialTodo: TodoItem?,
    todayEt: EtDate,
    todayGc: GcDate,
    todayJdn: Int,
    settings: AppSettings,
    onDismiss: () -> Unit,
    onSave: (TodoItem) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val activeCalendar = settings.calendarSystem

    var title by remember(initialTodo) { mutableStateOf(initialTodo?.title ?: "") }
    var notes by remember(initialTodo) { mutableStateOf(initialTodo?.notes ?: "") }
    var priority by remember(initialTodo) { mutableStateOf(initialTodo?.priority ?: TodoPriority.MEDIUM) }

    val initialPreset = when (initialTodo?.dueJdn) {
        null -> DuePreset.NONE
        todayJdn -> DuePreset.TODAY
        todayJdn + 1 -> DuePreset.TOMORROW
        else -> DuePreset.CUSTOM
    }
    var duePreset by remember(initialTodo) { mutableStateOf(initialPreset) }

    val initialDateInput = remember(initialTodo, activeCalendar, todayEt, todayGc) {
        val targetJdn = initialTodo?.dueJdn ?: todayJdn
        if (activeCalendar == CalendarSystem.ETHIOPIAN) {
            val et = CalendarCore.jdnToEt(targetJdn)
            "${et.day.toString().padStart(2, '0')}/${(et.month0 + 1).toString().padStart(2, '0')}/${et.year}"
        } else {
            val gc = CalendarCore.jdnToGc(targetJdn)
            "${gc.day.toString().padStart(2, '0')}/${gc.month1.toString().padStart(2, '0')}/${gc.year}"
        }
    }
    var customDateText by remember(initialTodo) { mutableStateOf(initialDateInput) }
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
                text = if (initialTodo == null) strings.newTodoTitle else strings.editTodoTitle,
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
                label = { Text(strings.todoTitleLabel) },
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
                label = { Text(strings.todoNotesLabel) },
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
                text = strings.priorityLabel,
                color = tokens.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TodoPriority.entries.forEach { p ->
                    val label = if (settings.language == AppLanguage.AMHARIC) p.amharicLabel else p.englishLabel
                    HaraFilterPill(
                        label = label,
                        selected = priority == p,
                        onClick = { priority = p }
                    )
                }
            }

            Spacer(Modifier.height(HaraSpacing.md))
            Text(
                text = strings.dueDateLabel,
                color = tokens.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HaraFilterPill(
                    label = strings.dueNoneOption,
                    selected = duePreset == DuePreset.NONE,
                    onClick = {
                        duePreset = DuePreset.NONE
                        errorMessage = null
                    }
                )
                HaraFilterPill(
                    label = strings.dueTodayOption,
                    selected = duePreset == DuePreset.TODAY,
                    onClick = {
                        duePreset = DuePreset.TODAY
                        errorMessage = null
                    }
                )
                HaraFilterPill(
                    label = strings.dueTomorrowOption,
                    selected = duePreset == DuePreset.TOMORROW,
                    onClick = {
                        duePreset = DuePreset.TOMORROW
                        errorMessage = null
                    }
                )
                HaraFilterPill(
                    label = strings.dueCustomOption,
                    selected = duePreset == DuePreset.CUSTOM,
                    onClick = {
                        duePreset = DuePreset.CUSTOM
                        errorMessage = null
                    }
                )
            }

            if (duePreset == DuePreset.CUSTOM) {
                Spacer(Modifier.height(HaraSpacing.sm))
                val calBadge = if (activeCalendar == CalendarSystem.ETHIOPIAN) strings.ethiopianShort else strings.gregorianShort
                OutlinedTextField(
                    value = customDateText,
                    onValueChange = {
                        customDateText = it
                        errorMessage = null
                    },
                    label = { Text("${strings.enterDateLabel} ($calBadge)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                            errorMessage = strings.msgTodoMissingTitle
                            return@Button
                        }
                        val resolvedDueJdn: Int? = when (duePreset) {
                            DuePreset.NONE -> null
                            DuePreset.TODAY -> todayJdn
                            DuePreset.TOMORROW -> todayJdn + 1
                            DuePreset.CUSTOM -> {
                                when (val parsed = CalendarCore.parseDdMmYyyy(customDateText, activeCalendar)) {
                                    is DateParseResult.Success -> {
                                        CalendarCore.etToJdn(parsed.etDate.day, parsed.etDate.month0, parsed.etDate.year)
                                    }
                                    DateParseResult.InvalidFormat -> {
                                        errorMessage = strings.errInvalidDateFormat
                                        return@Button
                                    }
                                    is DateParseResult.InvalidYear -> {
                                        errorMessage = strings.errInvalidYearRange
                                            .replace("{min}", parsed.minYear.toString())
                                            .replace("{max}", parsed.maxYear.toString())
                                        return@Button
                                    }
                                    is DateParseResult.InvalidMonth -> {
                                        errorMessage = strings.errInvalidMonthRange
                                            .replace("{max}", parsed.maxMonth.toString())
                                        return@Button
                                    }
                                    is DateParseResult.InvalidDay -> {
                                        errorMessage = strings.errInvalidDayRange
                                            .replace("{max}", parsed.maxDay.toString())
                                        return@Button
                                    }
                                }
                            }
                        }

                        val result = TodoItem(
                            id = initialTodo?.id ?: 0L,
                            title = trimmed,
                            notes = notes.trim(),
                            priority = priority,
                            dueJdn = resolvedDueJdn,
                            isCompleted = initialTodo?.isCompleted ?: false,
                            createdJdn = initialTodo?.createdJdn ?: todayJdn,
                            completedJdn = initialTodo?.completedJdn
                        )
                        onSave(result)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HabitEditorDialog(
    initialHabit: Habit?,
    todayJdn: Int,
    settings: AppSettings,
    onDismiss: () -> Unit,
    onSave: (Habit) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    var name by remember(initialHabit) { mutableStateOf(initialHabit?.name ?: "") }
    var category by remember(initialHabit) { mutableStateOf(initialHabit?.category ?: HabitCategory.HEALTH) }
    var frequency by remember(initialHabit) { mutableStateOf(initialHabit?.frequency ?: HabitFrequency.DAILY) }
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
                text = if (initialHabit == null) strings.newHabitTitle else strings.editHabitTitle,
                color = tokens.warmGoldText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(HaraSpacing.md))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMessage = null
                },
                label = { Text(strings.habitNameLabel) },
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
                text = strings.habitCategoryLabel,
                color = tokens.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HabitCategory.entries.forEach { cat ->
                    val label = if (settings.language == AppLanguage.AMHARIC) cat.amharicLabel else cat.englishLabel
                    HaraFilterPill(
                        label = label,
                        selected = category == cat,
                        onClick = { category = cat }
                    )
                }
            }

            Spacer(Modifier.height(HaraSpacing.md))
            Text(
                text = strings.habitFrequencyLabel,
                color = tokens.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HabitFrequency.entries.forEach { freq ->
                    val label = if (settings.language == AppLanguage.AMHARIC) freq.amharicLabel else freq.englishLabel
                    HaraFilterPill(
                        label = label,
                        selected = frequency == freq,
                        onClick = { frequency = freq }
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
                        val trimmed = name.trim()
                        if (trimmed.isEmpty()) {
                            errorMessage = strings.msgHabitMissingName
                            return@Button
                        }
                        val result = Habit(
                            id = initialHabit?.id ?: 0L,
                            name = trimmed,
                            category = category,
                            frequency = frequency,
                            createdJdn = initialHabit?.createdJdn ?: todayJdn,
                            completedJdns = initialHabit?.completedJdns ?: emptySet()
                        )
                        onSave(result)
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
private fun WeeklyReviewTabContent(
    todayJdn: Int,
    settings: AppSettings,
    todos: List<TodoItem>,
    habits: List<Habit>,
    plannerBlocks: List<PlannerBlock>,
    journalEntries: List<JournalEntry>,
    onMarkDone: (TodoItem) -> Unit,
    onMoveToToday: (TodoItem) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    var weekOffset by remember { mutableIntStateOf(0) }

    val summary = remember(todayJdn, weekOffset, todos, habits, plannerBlocks, journalEntries) {
        ProductivityCore.computeWeeklyReview(
            todayJdn = todayJdn,
            weekOffset = weekOffset,
            todos = todos,
            habits = habits,
            blocks = plannerBlocks,
            journalEntries = journalEntries
        )
    }

    val weekRangeText = remember(summary.weekStartJdn, summary.weekEndJdn, settings) {
        val startEt = CalendarCore.jdnToEt(summary.weekStartJdn)
        val endEt = CalendarCore.jdnToEt(summary.weekEndJdn)
        val startGc = CalendarCore.jdnToGc(summary.weekStartJdn)
        val endGc = CalendarCore.jdnToGc(summary.weekEndJdn)
        if (settings.calendarSystem == CalendarSystem.ETHIOPIAN) {
            val sm = CalendarCore.etMonthName(startEt.month0, settings.language)
            val em = CalendarCore.etMonthName(endEt.month0, settings.language)
            "$sm ${startEt.day} – $em ${endEt.day}, ${endEt.year}"
        } else {
            val sm = CalendarCore.GC_MONTHS_SHORT[startGc.month1 - 1]
            val em = CalendarCore.GC_MONTHS_SHORT[endGc.month1 - 1]
            "$sm ${startGc.day} – $em ${endGc.day}, ${endGc.year}"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = HaraSpacing.lg, vertical = HaraSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(HaraSpacing.md)
    ) {
        // 1. Week Navigator Card
        item {
            HaraCard(elevated = true, accentBorder = tokens.borderAccent, contentPadding = HaraSpacing.md) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { weekOffset -= 1 },
                        modifier = Modifier
                            .size(34.dp)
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
                            .clickable { weekOffset = 0 },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val badge = when (weekOffset) {
                            0 -> strings.thisWeekTitle
                            -1 -> strings.lastWeekTitle
                            else -> if (weekOffset < 0) "${-weekOffset}w" else "+${weekOffset}w"
                        }
                        Text(
                            text = badge,
                            color = tokens.warmGoldText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = weekRangeText,
                            color = tokens.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(
                        onClick = { if (weekOffset < 1) weekOffset += 1 },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(tokens.surface)
                            .border(1.dp, tokens.border, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = strings.nextMonthDesc,
                            tint = if (weekOffset < 1) tokens.textPrimary else tokens.textMuted
                        )
                    }
                }
            }
        }

        // 2. Execution Scorecard Card
        item {
            HaraCard(elevated = true, contentPadding = HaraSpacing.md) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.weekCompletionRateLabel,
                            color = tokens.textMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${summary.completionRatePercent}%",
                            color = tokens.warmGoldText,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MetricChip(
                            value = summary.completedTasks.size.toString(),
                            label = strings.completedTasksLabel,
                            containerColor = tokens.highlandGreenContainer,
                            contentColor = tokens.highlandGreen
                        )
                        MetricChip(
                            value = summary.missedTasks.size.toString(),
                            label = strings.missedTasksLabel,
                            containerColor = tokens.error.copy(alpha = 0.14f),
                            contentColor = tokens.error
                        )
                        MetricChip(
                            value = summary.upcomingOpenTasks.size.toString(),
                            label = strings.upcomingTasksLabel,
                            containerColor = tokens.lakeTanaContainer,
                            contentColor = tokens.lakeTana
                        )
                    }
                }

                Spacer(Modifier.height(HaraSpacing.sm))
                val concluded = (summary.completedTasks.size + summary.missedTasks.size).coerceAtLeast(1)
                val greenFrac = (summary.completedTasks.size.toFloat() / concluded.toFloat()).coerceIn(0f, 1f)
                val missFrac = (summary.missedTasks.size.toFloat() / concluded.toFloat()).coerceIn(0f, 1f - greenFrac)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(HaraRadius.pill))
                        .background(tokens.border)
                ) {
                    if (greenFrac > 0f) {
                        Box(
                            modifier = Modifier
                                .weight(greenFrac)
                                .height(8.dp)
                                .background(tokens.highlandGreen)
                        )
                    }
                    if (missFrac > 0f) {
                        Box(
                            modifier = Modifier
                                .weight(missFrac)
                                .height(8.dp)
                                .background(tokens.error)
                        )
                    }
                    val rem = 1f - greenFrac - missFrac
                    if (rem > 0.001f) {
                        Spacer(Modifier.weight(rem))
                    }
                }

                if (summary.completedTasks.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HaraStatusPill(
                            text = "${strings.completedOnTimeBadge}: ${summary.completedOnTimeCount}",
                            containerColor = tokens.highlandGreenContainer,
                            contentColor = tokens.highlandGreen
                        )
                        if (summary.completedLateCount > 0) {
                            HaraStatusPill(
                                text = "${strings.completedLateBadge}: ${summary.completedLateCount}",
                                containerColor = tokens.warmGoldContainer,
                                contentColor = tokens.warmGoldText
                            )
                        }
                    }
                }
            }
        }

        // 3. Insight Card
        item {
            val insight = if (settings.language == AppLanguage.AMHARIC) {
                summary.insightAmharic
            } else {
                summary.insightEnglish
            }
            HaraCard(
                elevated = false,
                accentBorder = tokens.warmGold.copy(alpha = 0.5f),
                contentPadding = HaraSpacing.md
            ) {
                Text(
                    text = "💡 $insight",
                    color = tokens.textPrimary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // 4. Priority Breakdown + Weekly Habits/Planner/Journal Metrics
        item {
            HaraCard(elevated = false, contentPadding = HaraSpacing.md) {
                Text(
                    text = strings.priorityBreakdownLabel,
                    color = tokens.warmGoldText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(HaraSpacing.sm))
                TodoPriority.entries.forEach { pri ->
                    val doneCount = summary.completedByPriority[pri] ?: 0
                    val missedCount = summary.missedByPriority[pri] ?: 0
                    val priLabel = if (settings.language == AppLanguage.AMHARIC) pri.amharicLabel else pri.englishLabel
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = priLabel,
                            color = tokens.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HaraStatusPill(
                                text = "✓ $doneCount",
                                containerColor = tokens.highlandGreenContainer,
                                contentColor = tokens.highlandGreen
                            )
                            HaraStatusPill(
                                text = "✕ $missedCount",
                                containerColor = tokens.error.copy(alpha = 0.14f),
                                contentColor = tokens.error
                            )
                        }
                    }
                }
                Spacer(Modifier.height(HaraSpacing.sm))
                HorizontalDivider(color = tokens.border)
                Spacer(Modifier.height(HaraSpacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricChip(
                        value = "${summary.habitCheckInsThisWeek}/${summary.habitTargetTotalThisWeek}",
                        label = strings.weeklyHabitsMetric,
                        containerColor = tokens.highlandGreenContainer,
                        contentColor = tokens.highlandGreen
                    )
                    MetricChip(
                        value = "${summary.plannerDoneCount}/${summary.plannerTotalCount}",
                        label = strings.weeklyPlannerMetric,
                        containerColor = tokens.lakeTanaContainer,
                        contentColor = tokens.lakeTana
                    )
                    MetricChip(
                        value = summary.journalDaysCount.toString(),
                        label = strings.weeklyJournalMetric,
                        containerColor = tokens.warmGoldContainer,
                        contentColor = tokens.warmGoldText
                    )
                }
            }
        }

        // 5. Missed Tasks Section (Actionable)
        item {
            Text(
                text = "${strings.missedTasksSectionTitle} (${summary.missedTasks.size})",
                color = tokens.error,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (summary.missedTasks.isEmpty()) {
            item {
                HaraCard(elevated = false, contentPadding = HaraSpacing.md) {
                    Text(text = strings.noMissedTasksBody, color = tokens.highlandGreen, fontSize = 13.sp)
                }
            }
        } else {
            items(summary.missedTasks, key = { "missed_${it.id}" }) { task ->
                val overdueDays = (todayJdn - (task.dueJdn ?: todayJdn)).coerceAtLeast(1)
                val priLabel = if (settings.language == AppLanguage.AMHARIC) {
                    task.priority.amharicLabel
                } else {
                    task.priority.englishLabel
                }
                HaraCard(
                    elevated = true,
                    accentBorder = tokens.error.copy(alpha = 0.45f),
                    contentPadding = HaraSpacing.md
                ) {
                    Text(
                        text = task.title,
                        color = tokens.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HaraStatusPill(
                            text = priLabel,
                            containerColor = tokens.warmGoldContainer,
                            contentColor = tokens.warmGoldText
                        )
                        HaraStatusPill(
                            text = "$overdueDays ${strings.daysOverdueSuffix}",
                            containerColor = tokens.error.copy(alpha = 0.14f),
                            contentColor = tokens.error
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onMoveToToday(task) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(HaraRadius.md)
                        ) {
                            Text(
                                text = strings.moveToTodayCta,
                                color = tokens.lakeTana,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = { onMarkDone(task) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.highlandGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(HaraRadius.md)
                        ) {
                            Text(
                                text = "✓ ${strings.filterCompleted}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 6. Completed Tasks Section
        item {
            Spacer(Modifier.height(HaraSpacing.xs))
            Text(
                text = "${strings.completedTasksSectionTitle} (${summary.completedTasks.size})",
                color = tokens.highlandGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (summary.completedTasks.isEmpty()) {
            item {
                HaraCard(elevated = false, contentPadding = HaraSpacing.md) {
                    Text(text = strings.noCompletedTasksBody, color = tokens.textMuted, fontSize = 13.sp)
                }
            }
        } else {
            items(summary.completedTasks, key = { "done_${it.id}" }) { task ->
                val wasLate = task.dueJdn != null && task.completedJdn != null && task.completedJdn > task.dueJdn
                val statusLabel = if (wasLate) strings.completedLateBadge else strings.completedOnTimeBadge
                HaraCard(
                    elevated = false,
                    accentBorder = tokens.highlandGreen.copy(alpha = 0.4f),
                    contentPadding = HaraSpacing.md
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✓ ${task.title}",
                            color = tokens.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(8.dp))
                        HaraStatusPill(
                            text = statusLabel,
                            containerColor = if (wasLate) tokens.warmGoldContainer else tokens.highlandGreenContainer,
                            contentColor = if (wasLate) tokens.warmGoldText else tokens.highlandGreen
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(HaraSpacing.xl)) }
    }
}
