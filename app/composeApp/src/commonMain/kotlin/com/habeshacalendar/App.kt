package com.habeshacalendar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habeshacalendar.core.CalendarCore
import com.habeshacalendar.model.AppScreen
import com.habeshacalendar.model.EtDate
import com.habeshacalendar.platform.AppDependencies
import com.habeshacalendar.platform.currentLocalGcDate
import com.habeshacalendar.platform.currentLocalHour24
import com.habeshacalendar.theme.HabeshaCalendarTheme
import com.habeshacalendar.theme.HabeshaColors
import com.habeshacalendar.ui.AboutScreen
import com.habeshacalendar.ui.ConverterScreen
import com.habeshacalendar.ui.HabeshaDrawerSheet
import com.habeshacalendar.ui.HomeScreen
import com.habeshacalendar.ui.LicenseScreen
import com.habeshacalendar.ui.NationalDaysScreen
import com.habeshacalendar.ui.SettingsScreen
import com.habeshacalendar.ui.UsageHelpDialog
import com.habeshacalendar.ui.UserEventsScreen
import com.habeshacalendar.ui.YearScreen
import habeshacalendar.composeapp.generated.resources.Res
import habeshacalendar.composeapp.generated.resources.lucy_transparent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
fun HabeshaCalendarRoot(
    deps: AppDependencies,
    initialOpenEvents: Boolean = false
) {
    HabeshaCalendarTheme {
        val todayGc = remember { currentLocalGcDate() }
        val todayEt = remember(todayGc) { CalendarCore.gcToEc(todayGc) }

        var settings by remember { mutableStateOf(deps.settings.loadSettings()) }
        var showSplash by remember { mutableStateOf(true) }
        var currentScreen by remember {
            mutableStateOf(if (initialOpenEvents) AppScreen.USER_EVENTS else AppScreen.HOME)
        }
        var viewMonth0 by remember { mutableIntStateOf(todayEt.month0) }
        var viewYear by remember { mutableIntStateOf(todayEt.year) }
        var eventTargetDate by remember { mutableStateOf(todayEt) }
        var allEvents by remember { mutableStateOf(deps.events.getAllEvents()) }
        var showUsageHelp by remember { mutableStateOf(false) }

        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()

        LaunchedEffect(Unit) {
            delay(850)
            showSplash = false
        }

        fun refreshEvents() {
            allEvents = deps.events.getAllEvents()
            deps.actions.notifyWidgetsUpdated()
        }

        if (showSplash) {
            SplashOverlay()
        } else if (!settings.eulaAccepted) {
            LicenseScreen(
                isOnboardingGate = true,
                onOpenDrawer = {},
                onAccept = {
                    val updated = settings.copy(eulaAccepted = true)
                    settings = updated
                    deps.settings.saveSettings(updated)
                }
            )
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    HabeshaDrawerSheet(
                        currentScreen = currentScreen,
                        onNavigate = { target ->
                            currentScreen = target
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
                val monthEvents = remember(allEvents, viewMonth0, viewYear) {
                    allEvents.filter {
                        it.month0 == viewMonth0 && (!it.notifyThisYearOnly || it.year == viewYear)
                    }
                }

                when (currentScreen) {
                    AppScreen.HOME -> HomeScreen(
                        viewMonth0 = viewMonth0,
                        viewYear = viewYear,
                        todayEt = todayEt,
                        todayGc = todayGc,
                        settings = settings,
                        monthEvents = monthEvents,
                        onOpenDrawer = openDrawer,
                        onShiftMonth = { delta ->
                            val (m, y) = CalendarCore.shiftEtMonth(viewMonth0, viewYear, delta)
                            viewMonth0 = m
                            viewYear = y
                        },
                        onResetToday = {
                            viewMonth0 = todayEt.month0
                            viewYear = todayEt.year
                        },
                        onLongPressDay = { date ->
                            eventTargetDate = date
                            currentScreen = AppScreen.USER_EVENTS
                        },
                        onOpenEventsTab = {
                            eventTargetDate = EtDate(todayEt.day, viewMonth0, viewYear)
                            currentScreen = AppScreen.USER_EVENTS
                        },
                        onDrawerSoundCue = {
                            if (settings.soundEffectEnabled) deps.sound.playDrawerCue()
                        }
                    )

                    AppScreen.YEAR -> YearScreen(
                        initialYear = viewYear,
                        todayEt = todayEt,
                        useGeez = settings.useGeezInApp,
                        onOpenDrawer = openDrawer,
                        onSelectMonth = { m0, y ->
                            viewMonth0 = m0
                            viewYear = y
                            currentScreen = AppScreen.HOME
                        }
                    )

                    AppScreen.CONVERTER -> ConverterScreen(
                        todayEt = todayEt,
                        todayGc = todayGc,
                        onOpenDrawer = openDrawer
                    )

                    AppScreen.NATIONAL_DAYS -> NationalDaysScreen(
                        initialYear = viewYear,
                        onOpenDrawer = openDrawer
                    )

                    AppScreen.USER_EVENTS -> UserEventsScreen(
                        preselectedDate = eventTargetDate,
                        allEvents = allEvents,
                        onOpenDrawer = openDrawer,
                        onGoHome = { currentScreen = AppScreen.HOME },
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
                        onShowMessage = { msg -> deps.actions.showToast(msg) }
                    )

                    AppScreen.SETTINGS -> SettingsScreen(
                        settings = settings,
                        onOpenDrawer = openDrawer,
                        onUpdateSettings = { updated ->
                            settings = updated
                            deps.settings.saveSettings(updated)
                            deps.actions.notifyWidgetsUpdated()
                        }
                    )

                    AppScreen.ABOUT -> AboutScreen(
                        onOpenDrawer = openDrawer,
                        onOpenUrl = { deps.actions.openUrl(it) }
                    )

                    AppScreen.LICENSE -> LicenseScreen(
                        isOnboardingGate = false,
                        onOpenDrawer = openDrawer,
                        onAccept = {}
                    )
                }
            }

            if (showUsageHelp) {
                UsageHelpDialog(onDismiss = { showUsageHelp = false })
            }
        }
    }
}

@Composable
private fun SplashOverlay() {
    val hour24 = remember { currentLocalHour24() }
    val greeting = when (hour24) {
        in 5..9 -> "እንደምን አደሩ"
        in 10..11 -> "እንደምን አረፈዱ"
        in 12..17 -> "እንደምን ዋሉ"
        else -> "እንደምን አመሹ"
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HabeshaColors.CanvasBlack),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(Res.drawable.lucy_transparent),
                contentDescription = "Hara Calendar - Geez",
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Hara Calendar - Geez",
                color = HabeshaColors.GoldPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = greeting,
                color = HabeshaColors.TextSecondary,
                fontSize = 16.sp
            )
        }
    }
}
