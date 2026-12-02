package com.haracalendar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haracalendar.core.CalendarCore
import com.haracalendar.localization.HaraLocalization
import com.haracalendar.localization.HaraStrings
import com.haracalendar.localization.LocalHaraStrings
import com.haracalendar.model.AppScreen
import com.haracalendar.model.AppSettings
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.EtDate
import com.haracalendar.platform.AppDependencies
import com.haracalendar.platform.SystemBarAppearance
import com.haracalendar.platform.OnAppResumed
import com.haracalendar.platform.PlatformBackHandler
import com.haracalendar.platform.currentLocalGcDate
import com.haracalendar.platform.currentLocalHour24
import com.haracalendar.theme.HaraCalendarTheme
import com.haracalendar.theme.HaraPalette
import com.haracalendar.theme.HaraRadius
import com.haracalendar.theme.HaraTheme
import com.haracalendar.ui.AboutScreen
import com.haracalendar.ui.AnniversariesScreen
import com.haracalendar.ui.BirthdaysScreen
import com.haracalendar.ui.ConverterScreen
import com.haracalendar.ui.HaraDrawerSheet
import com.haracalendar.ui.HomeScreen
import com.haracalendar.ui.LicenseScreen
import com.haracalendar.ui.NationalDaysScreen
import com.haracalendar.ui.PlannerJournalScreen
import com.haracalendar.ui.ProductivityScreen
import com.haracalendar.ui.SettingsScreen
import com.haracalendar.ui.UsageHelpDialog
import com.haracalendar.ui.UserEventsScreen
import com.haracalendar.ui.YearScreen
import com.haracalendar.ui.components.TiletMotifStrip
import haracalendar.composeapp.generated.resources.Res
import haracalendar.composeapp.generated.resources.hara_icon
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
fun HaraCalendarRoot(
    deps: AppDependencies,
    initialOpenEvents: Boolean = false
) {
    var settings by remember { mutableStateOf(deps.settings.loadSettings()) }
    val strings = remember(settings.language) { HaraLocalization.forLanguage(settings.language) }

    CompositionLocalProvider(LocalHaraStrings provides strings) {
        HaraCalendarTheme(
            themeMode = settings.themeMode,
            themePreset = settings.themePreset,
            customPrimaryArgb = settings.customPrimaryArgb,
            customAccentArgb = settings.customAccentArgb
        ) {
            var todayGc by remember { mutableStateOf(currentLocalGcDate()) }
            val todayEt = remember(todayGc) { CalendarCore.gcToEc(todayGc) }

            var showSplash by remember { mutableStateOf(true) }
            var currentScreen by remember {
                mutableStateOf(if (initialOpenEvents) AppScreen.USER_EVENTS else AppScreen.HOME)
            }
            var viewMonth0 by remember { mutableIntStateOf(todayEt.month0) }
            var viewYear by remember { mutableIntStateOf(todayEt.year) }
            var gcViewMonth1 by remember { mutableIntStateOf(todayGc.month1) }
            var gcViewYear by remember { mutableIntStateOf(todayGc.year) }
            var eventTargetDate by remember { mutableStateOf(todayEt) }
            var plannerTargetDate by remember { mutableStateOf(todayEt) }
            var plannerInitialTab by remember { mutableIntStateOf(0) }
            var allEvents by remember { mutableStateOf(deps.events.getAllEvents()) }
            var todos by remember { mutableStateOf(deps.productivity.getTodos()) }
            var habits by remember { mutableStateOf(deps.productivity.getHabits()) }
            var plannerBlocks by remember { mutableStateOf(deps.productivity.getAllPlannerBlocks()) }
            var journalEntries by remember { mutableStateOf(deps.productivity.getJournalEntries()) }
            var dateNotes by remember { mutableStateOf(deps.productivity.getDateNotes()) }
            var birthdays by remember { mutableStateOf(deps.productivity.getBirthdays()) }
            var anniversaries by remember { mutableStateOf(deps.productivity.getAnniversaries()) }
            var showUsageHelp by remember { mutableStateOf(false) }

            val drawerState = rememberDrawerState(DrawerValue.Closed)
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            val tokens = HaraTheme.tokens

            SystemBarAppearance(
                useLightIcons = tokens.isDark || showSplash || !settings.eulaAccepted || currentScreen == AppScreen.HOME
            )

            LaunchedEffect(Unit) {
                delay(850)
                showSplash = false
            }

            // Keep "today" current: on return to the foreground and while the app stays open
            fun refreshToday() {
                val newGc = currentLocalGcDate()
                if (newGc == todayGc) return
                val newEt = CalendarCore.gcToEc(newGc)
                if (viewMonth0 == todayEt.month0 && viewYear == todayEt.year) {
                    viewMonth0 = newEt.month0
                    viewYear = newEt.year
                }
                if (gcViewMonth1 == todayGc.month1 && gcViewYear == todayGc.year) {
                    gcViewMonth1 = newGc.month1
                    gcViewYear = newGc.year
                }
                todayGc = newGc
                deps.actions.notifyWidgetsUpdated()
            }
            OnAppResumed { refreshToday() }
            LaunchedEffect(Unit) {
                while (true) {
                    delay(15_000)
                    refreshToday()
                }
            }

            // Move the default date of a screen forward only while that screen is closed,
            // so a form being filled in across midnight keeps the date the user sees
            var eventDefaultDate by remember { mutableStateOf(todayEt) }
            var plannerDefaultDate by remember { mutableStateOf(todayEt) }
            LaunchedEffect(todayEt, currentScreen) {
                if (currentScreen != AppScreen.USER_EVENTS) {
                    if (eventTargetDate == eventDefaultDate) eventTargetDate = todayEt
                    eventDefaultDate = todayEt
                }
                if (currentScreen != AppScreen.PLANNER_JOURNAL) {
                    if (plannerTargetDate == plannerDefaultDate) plannerTargetDate = todayEt
                    plannerDefaultDate = todayEt
                }
            }

            var eventFormHasUnsavedInput by remember { mutableStateOf(false) }
            var pendingLeaveTarget by remember { mutableStateOf<AppScreen?>(null) }
            fun navigateTo(target: AppScreen) {
                if (currentScreen == AppScreen.USER_EVENTS && target != currentScreen && eventFormHasUnsavedInput) {
                    pendingLeaveTarget = target
                } else {
                    currentScreen = target
                }
            }

            fun refreshEvents() {
                allEvents = deps.events.getAllEvents()
                deps.actions.notifyWidgetsUpdated()
            }

            fun refreshProductivity() {
                todos = deps.productivity.getTodos()
                habits = deps.productivity.getHabits()
                plannerBlocks = deps.productivity.getAllPlannerBlocks()
                journalEntries = deps.productivity.getJournalEntries()
                dateNotes = deps.productivity.getDateNotes()
                birthdays = deps.productivity.getBirthdays()
                anniversaries = deps.productivity.getAnniversaries()
                deps.actions.notifyWidgetsUpdated()
            }

            fun updateSettings(updated: AppSettings) {
                settings = updated
                deps.settings.saveSettings(updated)
                deps.actions.notifyWidgetsUpdated()
            }

            fun switchCalendarSystem(target: CalendarSystem) {
                if (target == settings.calendarSystem) return
                if (target == CalendarSystem.GREGORIAN) {
                    if (viewMonth0 == todayEt.month0 && viewYear == todayEt.year) {
                        gcViewMonth1 = todayGc.month1
                        gcViewYear = todayGc.year
                    } else {
                        val midDay = (CalendarCore.etMonthDays(viewMonth0, viewYear) / 2).coerceAtLeast(1)
                        val mappedGc = CalendarCore.ecToGc(EtDate(midDay, viewMonth0, viewYear))
                        gcViewMonth1 = mappedGc.month1
                        gcViewYear = mappedGc.year
                    }
                } else {
                    if (gcViewMonth1 == todayGc.month1 && gcViewYear == todayGc.year) {
                        viewMonth0 = todayEt.month0
                        viewYear = todayEt.year
                    } else {
                        val mappedEt = CalendarCore.gcToEc(
                            com.haracalendar.model.GcDate(15, gcViewMonth1, gcViewYear)
                        )
                        viewMonth0 = mappedEt.month0
                        viewYear = mappedEt.year
                    }
                }
                updateSettings(settings.copy(calendarSystem = target))
            }

            fun showFeedback(message: String) {
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(message)
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (showSplash) {
                    SplashOverlay()
                } else if (!settings.eulaAccepted) {
                    LicenseScreen(
                        isOnboardingGate = true,
                        onOpenDrawer = {},
                        onAccept = {
                            updateSettings(settings.copy(eulaAccepted = true))
                        }
                    )
                } else {
                    PlatformBackHandler(enabled = currentScreen != AppScreen.HOME) { navigateTo(AppScreen.HOME) }
                    // Composed only while open so that it takes priority over the screens' own handlers
                    if (drawerState.isOpen) {
                        PlatformBackHandler { scope.launch { drawerState.close() } }
                    }
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            HaraDrawerSheet(
                                currentScreen = currentScreen,
                                settings = settings,
                                onNavigate = { target ->
                                    navigateTo(target)
                                    scope.launch { drawerState.close() }
                                },
                                onShare = {
                                    scope.launch { drawerState.close() }
                                    deps.actions.shareApp()
                                },
                                onShowUsageHelp = {
                                    scope.launch { drawerState.close() }
                                    showUsageHelp = true
                                }
                            )
                        }
                    ) {
                        val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }

                        when (currentScreen) {
                            AppScreen.HOME -> HomeScreen(
                                viewMonth0 = viewMonth0,
                                viewYear = viewYear,
                                gcViewMonth1 = gcViewMonth1,
                                gcViewYear = gcViewYear,
                                todayEt = todayEt,
                                todayGc = todayGc,
                                settings = settings,
                                allEvents = allEvents,
                                todos = todos,
                                habits = habits,
                                dateNotes = dateNotes,
                                birthdays = birthdays,
                                anniversaries = anniversaries,
                                onOpenDrawer = openDrawer,
                                onShiftMonth = { delta ->
                                    if (settings.calendarSystem == CalendarSystem.ETHIOPIAN) {
                                        val (m, y) = CalendarCore.shiftEtMonth(viewMonth0, viewYear, delta)
                                        viewMonth0 = m
                                        viewYear = y
                                    } else {
                                        val (m, y) = CalendarCore.shiftGcMonth(gcViewMonth1, gcViewYear, delta)
                                        gcViewMonth1 = m
                                        gcViewYear = y
                                    }
                                },
                                onResetToday = {
                                    viewMonth0 = todayEt.month0
                                    viewYear = todayEt.year
                                    gcViewMonth1 = todayGc.month1
                                    gcViewYear = todayGc.year
                                },
                                onChangeCalendarSystem = ::switchCalendarSystem,
                                onLongPressDay = { date ->
                                    eventTargetDate = date
                                    currentScreen = AppScreen.USER_EVENTS
                                },
                                onOpenEventsTab = {
                                    eventTargetDate = if (settings.calendarSystem == CalendarSystem.ETHIOPIAN) {
                                        val clampedDay = todayEt.day.coerceIn(1, CalendarCore.etMonthDays(viewMonth0, viewYear))
                                        EtDate(clampedDay, viewMonth0, viewYear)
                                    } else {
                                        val clampedDay = todayGc.day.coerceIn(1, CalendarCore.gcMonthDays(gcViewMonth1, gcViewYear))
                                        CalendarCore.gcToEc(
                                            com.haracalendar.model.GcDate(clampedDay, gcViewMonth1, gcViewYear)
                                        )
                                    }
                                    currentScreen = AppScreen.USER_EVENTS
                                },
                                onOpenProductivity = { currentScreen = AppScreen.PRODUCTIVITY },
                                onOpenPlannerForDate = { target ->
                                    plannerTargetDate = target
                                    plannerInitialTab = 0
                                    currentScreen = AppScreen.PLANNER_JOURNAL
                                },
                                onOpenNotesForDate = { target ->
                                    plannerTargetDate = target
                                    plannerInitialTab = 2
                                    currentScreen = AppScreen.PLANNER_JOURNAL
                                },
                                onAddDateNote = { note ->
                                    deps.productivity.insertDateNote(note)
                                    refreshProductivity()
                                },
                                onUpdateDateNote = { note ->
                                    deps.productivity.updateDateNote(note)
                                    refreshProductivity()
                                },
                                onDeleteDateNote = { id ->
                                    deps.productivity.deleteDateNote(id)
                                    refreshProductivity()
                                },
                                onOpenBirthdays = { currentScreen = AppScreen.BIRTHDAYS },
                                onOpenAnniversaries = { currentScreen = AppScreen.ANNIVERSARIES },
                                onShowMessage = ::showFeedback,
                                onDrawerSoundCue = {
                                    if (settings.soundEffectEnabled) deps.sound.playDrawerCue()
                                }
                            )

                            AppScreen.YEAR -> YearScreen(
                                initialEtYear = viewYear,
                                initialGcYear = gcViewYear,
                                todayEt = todayEt,
                                todayGc = todayGc,
                                settings = settings,
                                onOpenDrawer = openDrawer,
                                onChangeCalendarSystem = ::switchCalendarSystem,
                                onSelectEtMonth = { m0, y ->
                                    viewMonth0 = m0
                                    viewYear = y
                                    currentScreen = AppScreen.HOME
                                },
                                onSelectGcMonth = { m1, y ->
                                    gcViewMonth1 = m1
                                    gcViewYear = y
                                    currentScreen = AppScreen.HOME
                                }
                            )

                            AppScreen.CONVERTER -> ConverterScreen(
                                todayEt = todayEt,
                                todayGc = todayGc,
                                settings = settings,
                                allEvents = allEvents,
                                onOpenDrawer = openDrawer
                            )

                            AppScreen.NATIONAL_DAYS -> NationalDaysScreen(
                                initialEtYear = viewYear,
                                initialGcYear = gcViewYear,
                                settings = settings,
                                onOpenDrawer = openDrawer,
                                onChangeCalendarSystem = ::switchCalendarSystem
                            )

                            AppScreen.USER_EVENTS -> UserEventsScreen(
                                preselectedDate = eventTargetDate,
                                todayEt = todayEt,
                                allEvents = allEvents,
                                settings = settings,
                                onOpenDrawer = openDrawer,
                                onChangeCalendarSystem = ::switchCalendarSystem,
                                onGoHome = { navigateTo(AppScreen.HOME) },
                                onUnsavedInputChange = { eventFormHasUnsavedInput = it },
                                onSaveEvent = { ev ->
                                    val id = deps.events.insertEvent(ev)
                                    val saved = ev.copy(id = id)
                                    if (saved.notifyMe) deps.reminders.scheduleEvent(saved)
                                    refreshEvents()
                                },
                                onUpdateEvent = { ev ->
                                    deps.events.updateEvent(ev)
                                    deps.reminders.cancelEvent(ev.id)
                                    if (ev.notifyMe) deps.reminders.scheduleEvent(ev)
                                    refreshEvents()
                                },
                                onDeleteEvent = { id ->
                                    deps.reminders.cancelEvent(id)
                                    deps.events.deleteEvent(id)
                                    refreshEvents()
                                },
                                onShowMessage = ::showFeedback
                            )

                            AppScreen.PRODUCTIVITY -> ProductivityScreen(
                                todayEt = todayEt,
                                todayGc = todayGc,
                                settings = settings,
                                todos = todos,
                                habits = habits,
                                plannerBlocks = plannerBlocks,
                                journalEntries = journalEntries,
                                onOpenDrawer = openDrawer,
                                onChangeCalendarSystem = ::switchCalendarSystem,
                                onAddTodo = { todo ->
                                    deps.productivity.insertTodo(todo)
                                    refreshProductivity()
                                },
                                onUpdateTodo = { todo ->
                                    deps.productivity.updateTodo(todo)
                                    refreshProductivity()
                                },
                                onDeleteTodo = { id ->
                                    deps.productivity.deleteTodo(id)
                                    refreshProductivity()
                                },
                                onClearCompletedTodos = {
                                    deps.productivity.clearCompletedTodos()
                                    refreshProductivity()
                                },
                                onAddHabit = { habit ->
                                    deps.productivity.insertHabit(habit)
                                    refreshProductivity()
                                },
                                onUpdateHabit = { habit ->
                                    deps.productivity.updateHabit(habit)
                                    refreshProductivity()
                                },
                                onToggleHabitCheckIn = { habitId, jdn ->
                                    deps.productivity.toggleHabitCheckIn(habitId, jdn)
                                    refreshProductivity()
                                },
                                onDeleteHabit = { id ->
                                    deps.productivity.deleteHabit(id)
                                    refreshProductivity()
                                },
                                onShowMessage = ::showFeedback
                            )

                            AppScreen.PLANNER_JOURNAL -> PlannerJournalScreen(
                                todayEt = todayEt,
                                initialDate = plannerTargetDate,
                                initialTab = plannerInitialTab,
                                settings = settings,
                                plannerBlocks = plannerBlocks,
                                journalEntries = journalEntries,
                                dateNotes = dateNotes,
                                allEvents = allEvents,
                                todos = todos,
                                onOpenDrawer = openDrawer,
                                onChangeCalendarSystem = ::switchCalendarSystem,
                                onAddBlock = { block ->
                                    deps.productivity.insertPlannerBlock(block)
                                    refreshProductivity()
                                },
                                onUpdateBlock = { block ->
                                    deps.productivity.updatePlannerBlock(block)
                                    refreshProductivity()
                                },
                                onDeleteBlock = { id ->
                                    deps.productivity.deletePlannerBlock(id)
                                    refreshProductivity()
                                },
                                onUpsertJournal = { entry ->
                                    deps.productivity.upsertJournalEntry(entry)
                                    refreshProductivity()
                                },
                                onDeleteJournal = { jdn ->
                                    deps.productivity.deleteJournalEntry(jdn)
                                    refreshProductivity()
                                },
                                onAddDateNote = { note ->
                                    deps.productivity.insertDateNote(note)
                                    refreshProductivity()
                                },
                                onUpdateDateNote = { note ->
                                    deps.productivity.updateDateNote(note)
                                    refreshProductivity()
                                },
                                onDeleteDateNote = { id ->
                                    deps.productivity.deleteDateNote(id)
                                    refreshProductivity()
                                },
                                onShowMessage = ::showFeedback
                            )

                            AppScreen.BIRTHDAYS -> BirthdaysScreen(
                                todayEt = todayEt,
                                birthdays = birthdays,
                                settings = settings,
                                onOpenDrawer = openDrawer,
                                onChangeCalendarSystem = ::switchCalendarSystem,
                                onAddBirthday = { b ->
                                    val newId = deps.productivity.insertBirthday(b)
                                    val saved = b.copy(id = newId)
                                    if (saved.notifyMe) deps.reminders.scheduleBirthday(saved)
                                    refreshProductivity()
                                },
                                onUpdateBirthday = { b ->
                                    deps.productivity.updateBirthday(b)
                                    deps.reminders.cancelBirthday(b.id)
                                    if (b.notifyMe) deps.reminders.scheduleBirthday(b)
                                    refreshProductivity()
                                },
                                onDeleteBirthday = { id ->
                                    deps.reminders.cancelBirthday(id)
                                    deps.productivity.deleteBirthday(id)
                                    refreshProductivity()
                                },
                                onShowMessage = ::showFeedback
                            )

                            AppScreen.ANNIVERSARIES -> AnniversariesScreen(
                                todayEt = todayEt,
                                anniversaries = anniversaries,
                                settings = settings,
                                onOpenDrawer = openDrawer,
                                onChangeCalendarSystem = ::switchCalendarSystem,
                                onAddAnniversary = { a ->
                                    val newId = deps.productivity.insertAnniversary(a)
                                    val saved = a.copy(id = newId)
                                    if (saved.notifyMe) deps.reminders.scheduleAnniversary(saved)
                                    refreshProductivity()
                                },
                                onUpdateAnniversary = { a ->
                                    deps.productivity.updateAnniversary(a)
                                    deps.reminders.cancelAnniversary(a.id)
                                    if (a.notifyMe) deps.reminders.scheduleAnniversary(a)
                                    refreshProductivity()
                                },
                                onDeleteAnniversary = { id ->
                                    deps.reminders.cancelAnniversary(id)
                                    deps.productivity.deleteAnniversary(id)
                                    refreshProductivity()
                                },
                                onShowMessage = ::showFeedback
                            )

                            AppScreen.SETTINGS -> SettingsScreen(
                                settings = settings,
                                onOpenDrawer = openDrawer,
                                onUpdateSettings = ::updateSettings
                            )

                            AppScreen.ABOUT -> AboutScreen(
                                onOpenDrawer = openDrawer
                            )

                            AppScreen.LICENSE -> LicenseScreen(
                                isOnboardingGate = false,
                                onOpenDrawer = openDrawer,
                                onAccept = {}
                            )
                        }
                    }

                    pendingLeaveTarget?.let { target ->
                        AlertDialog(
                            onDismissRequest = { pendingLeaveTarget = null },
                            containerColor = tokens.surface,
                            titleContentColor = tokens.textPrimary,
                            textContentColor = tokens.textSecondary,
                            title = { Text(strings.discardEventTitle, fontWeight = FontWeight.Bold) },
                            text = { Text(strings.discardEventBody, fontSize = 13.sp) },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        pendingLeaveTarget = null
                                        currentScreen = target
                                    }
                                ) {
                                    Text(strings.discardEventConfirm, color = tokens.error, fontWeight = FontWeight.Bold)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { pendingLeaveTarget = null }) {
                                    Text(strings.keepEditing, color = tokens.lakeTana)
                                }
                            }
                        )
                    }

                    if (showUsageHelp) {
                        UsageHelpDialog(onDismiss = { showUsageHelp = false })
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) { data ->
                    val tokens = HaraTheme.tokens
                    Snackbar(
                        snackbarData = data,
                        containerColor = tokens.abbayBlue,
                        contentColor = tokens.onAbbayBlue,
                        shape = RoundedCornerShape(HaraRadius.md)
                    )
                }
            }
        }
    }
}

@Composable
private fun SplashOverlay() {
    val strings = HaraStrings.current
    val hour24 = remember { currentLocalHour24() }
    val greeting = when (hour24) {
        in 5..9 -> strings.greetingMorning
        in 10..11 -> strings.greetingLateMorning
        in 12..17 -> strings.greetingDay
        else -> strings.greetingEvening
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        HaraPalette.AbbayBlue950,
                        HaraPalette.AbbayBlue900,
                        HaraPalette.AbbayBlue800
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(Res.drawable.hara_icon),
                contentDescription = strings.appTitle,
                modifier = Modifier
                    .size(124.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, HaraPalette.WarmGold400, CircleShape)
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = strings.appTitle,
                color = HaraPalette.SoftIvory50,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.appSubtitle,
                color = HaraPalette.WarmGold400,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(14.dp))
            TiletMotifStrip(
                modifier = Modifier.width(160.dp),
                height = 5.dp
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = greeting,
                color = HaraPalette.LakeTana100,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
