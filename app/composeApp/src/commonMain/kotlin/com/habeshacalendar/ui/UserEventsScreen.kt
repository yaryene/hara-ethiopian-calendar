package com.habeshacalendar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habeshacalendar.core.CalendarCore
import com.habeshacalendar.model.EtDate
import com.habeshacalendar.model.TimeMagnitude
import com.habeshacalendar.model.UserEvent
import com.habeshacalendar.platform.isPastEthiopianDateTime
import com.habeshacalendar.theme.HabeshaColors

@Composable
fun UserEventsScreen(
    preselectedDate: EtDate,
    allEvents: List<UserEvent>,
    onOpenDrawer: () -> Unit,
    onGoHome: () -> Unit,
    onSaveEvent: (UserEvent) -> Unit,
    onUpdateEvent: (UserEvent) -> Unit,
    onDeleteEvent: (Long) -> Unit,
    onShowMessage: (String) -> Unit
) {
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
    }

    val dayEvents = remember(allEvents, etDate) {
        allEvents.filter {
            it.month0 == etDate.month0 && it.day == etDate.day &&
                (!it.notifyThisYearOnly || it.year == etDate.year)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HabeshaColors.CanvasBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HabeshaColors.GridDark)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
            }
            Text(
                text = "ልዩ ክንዋኔ",
                color = HabeshaColors.GoldPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.size(48.dp))
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = HabeshaColors.GridDark,
            contentColor = HabeshaColors.GoldPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = HabeshaColors.GoldPrimary
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("አዲስ ክንዋኔ", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("ዝርዝር ክንዋኔዎች (${allEvents.size})", fontWeight = FontWeight.SemiBold) }
            )
        }

        if (selectedTab == 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ክንዋኔው *") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HabeshaColors.GoldPrimary,
                        unfocusedBorderColor = HabeshaColors.BorderSubtle,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = HabeshaColors.GoldPrimary,
                        unfocusedLabelColor = HabeshaColors.TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = place,
                    onValueChange = { place = it },
                    label = { Text("የክንዋኔው ቦታ") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HabeshaColors.GoldPrimary,
                        unfocusedBorderColor = HabeshaColors.BorderSubtle,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = HabeshaColors.GoldPrimary,
                        unfocusedLabelColor = HabeshaColors.TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Ethiopian Date Stepper Row
                Text(text = "ቀን (የኢትዮጵያ)", color = HabeshaColors.TextMuted, fontSize = 12.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactStepper(
                        label = "ወር",
                        value = CalendarCore.ET_MONTHS_AMHARIC[etDate.month0],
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
                        label = "ቀን",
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
                        label = "ዓመት",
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

                // Ethiopian Time Stepper Row
                Text(text = "ሰዓት (የኢትዮጵያ 12-ሰዓት)", color = HabeshaColors.TextMuted, fontSize = 12.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactStepper(
                        label = "ሰዓት",
                        value = hour12.toString(),
                        modifier = Modifier.weight(1f),
                        onDec = { hour12 = if (hour12 <= 1) 12 else hour12 - 1 },
                        onInc = { hour12 = if (hour12 >= 12) 1 else hour12 + 1 }
                    )
                    CompactStepper(
                        label = "ደቂቃ",
                        value = minute.toString().padStart(2, '0'),
                        modifier = Modifier.weight(1f),
                        onDec = { minute = (minute + 55) % 60 },
                        onInc = { minute = (minute + 5) % 60 }
                    )
                    Column(
                        modifier = Modifier
                            .weight(1.3f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(HabeshaColors.GridDark)
                            .border(1.dp, HabeshaColors.GoldPrimary, RoundedCornerShape(8.dp))
                            .clickable {
                                val nextCode = (magnitude.code + 1) % TimeMagnitude.entries.size
                                magnitude = TimeMagnitude.fromCode(nextCode)
                            }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "ክፍለ ጊዜ", color = HabeshaColors.TextDim, fontSize = 10.sp)
                        Text(
                            text = magnitude.amharicLabel,
                            color = HabeshaColors.GoldPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Checkboxes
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
                            colors = CheckboxDefaults.colors(checkedColor = HabeshaColors.GoldPrimary)
                        )
                        Text("አስታውሰኝ", color = Color.White, fontSize = 13.sp)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { thisYearOnly = !thisYearOnly }
                    ) {
                        Checkbox(
                            checked = thisYearOnly,
                            onCheckedChange = { thisYearOnly = it },
                            colors = CheckboxDefaults.colors(checkedColor = HabeshaColors.GoldPrimary)
                        )
                        Text("ለታቀደበት ዓመት ብቻ ይታይ", color = Color.White, fontSize = 12.sp)
                    }
                }

                // Action Bar: Home | Reset | Save (+)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(HabeshaColors.GridDark)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onGoHome) {
                        Icon(Icons.Default.Home, contentDescription = "Home", tint = HabeshaColors.TextMuted)
                    }
                    IconButton(onClick = ::resetForm) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = HabeshaColors.TextMuted)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(HabeshaColors.GreenBadge)
                            .clickable {
                                val trimmedName = name.trim()
                                if (trimmedName.isEmpty()) {
                                    onShowMessage("እባክዎን ክንዋኔውን ያስገቡ...")
                                    return@clickable
                                }
                                val hour24 = CalendarCore.to24Hour(hour12, magnitude)
                                if (notifyMe && isPastEthiopianDateTime(etDate.day, etDate.month0, etDate.year, hour24, minute)) {
                                    onShowMessage("ይቅርታ፤ ያስገቡት ቀን/ሰዓት ያለፈ ነው።")
                                    return@clickable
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
                                    notified = false
                                )
                                if (editingId == null) {
                                    onSaveEvent(item)
                                    onShowMessage("ክንዋኔው በተሳካ ሁኔታ ተቀምጧል።")
                                } else {
                                    onUpdateEvent(item)
                                    onShowMessage("ክንዋኔው በተሳካ ሁኔታ ተቀይሮ ተቀምጧል።")
                                }
                                resetForm()
                            }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (editingId == null) "አስቀምጥ" else "ለውጥ",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                // Inline Day Table
                if (dayEvents.isNotEmpty()) {
                    Text(
                        text = "የተመረጠው ቀን ዕቅዶች (${CalendarCore.ET_MONTHS_AMHARIC[etDate.month0]} ${etDate.day})",
                        color = HabeshaColors.GoldPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    dayEvents.forEach { ev ->
                        EventRowCard(
                            event = ev,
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
                            },
                            onDelete = {
                                onDeleteEvent(ev.id)
                                onShowMessage("ክንዋኔው በተሳካ ሁኔታ ተሰርዟል።")
                            }
                        )
                    }
                }
            }
        } else {
            if (allEvents.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "እስካሁን ምንም የግል ክንዋኔ አልተመዘገበም።",
                        color = HabeshaColors.TextMuted,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allEvents, key = { it.id }) { ev ->
                        EventRowCard(
                            event = ev,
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
                                selectedTab = 0
                            },
                            onDelete = {
                                onDeleteEvent(ev.id)
                                onShowMessage("ክንዋኔው በተሳካ ሁኔታ ተሰርዟል።")
                            }
                        )
                    }
                }
            }
        }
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
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(HabeshaColors.GridDark)
            .border(1.dp, HabeshaColors.BorderSubtle, RoundedCornerShape(8.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, color = HabeshaColors.TextDim, fontSize = 10.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "−",
                color = HabeshaColors.TextMuted,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable(onClick = onDec)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
            Text(
                text = value,
                color = HabeshaColors.GoldPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "+",
                color = HabeshaColors.TextMuted,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable(onClick = onInc)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun EventRowCard(
    event: UserEvent,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val minStr = event.minute.toString().padStart(2, '0')
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(HabeshaColors.GridDark)
            .border(1.dp, HabeshaColors.BorderSubtle, RoundedCornerShape(10.dp))
            .padding(12.dp),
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = event.name,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (event.notifyMe) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "Reminder enabled",
                        tint = HabeshaColors.GoldPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            val placePart = if (event.place.isNotBlank()) " • ${event.place}" else ""
            Text(
                text = "${CalendarCore.ET_MONTHS_AMHARIC[event.month0]} ${event.day}, ${event.year} • ${event.hour}:$minStr ${event.magnitude.amharicLabel}$placePart",
                color = HabeshaColors.TextMuted,
                fontSize = 12.sp
            )
        }
        IconButton(onClick = onEdit) {
            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = HabeshaColors.TealAccent)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFE57373))
        }
    }
}
