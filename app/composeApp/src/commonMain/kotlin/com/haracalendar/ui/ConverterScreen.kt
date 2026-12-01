package com.haracalendar.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haracalendar.core.CalendarCore
import com.haracalendar.localization.AppStrings
import com.haracalendar.localization.HaraStrings
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppSettings
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.DateParseResult
import com.haracalendar.model.EtDate
import com.haracalendar.model.GcDate
import com.haracalendar.model.UserEvent
import com.haracalendar.theme.HaraRadius
import com.haracalendar.theme.HaraSpacing
import com.haracalendar.theme.HaraTheme
import com.haracalendar.ui.components.HaraCalendarSystemPill
import com.haracalendar.ui.components.HaraCard
import com.haracalendar.ui.components.HaraStatusPill
import com.haracalendar.ui.components.HaraTopBar
import kotlin.math.abs

private fun formatAsDdMmYyyy(et: EtDate): String =
    "${et.day.toString().padStart(2, '0')}/${(et.month0 + 1).toString().padStart(2, '0')}/${et.year}"

private fun formatAsDdMmYyyy(gc: GcDate): String =
    "${gc.day.toString().padStart(2, '0')}/${gc.month1.toString().padStart(2, '0')}/${gc.year}"

private fun parseErrorText(result: DateParseResult, strings: AppStrings): String? = when (result) {
    is DateParseResult.Success -> null
    DateParseResult.InvalidFormat -> strings.errInvalidDateFormat
    is DateParseResult.InvalidYear -> strings.errInvalidYearRange
        .replace("{min}", result.minYear.toString())
        .replace("{max}", result.maxYear.toString())
    is DateParseResult.InvalidMonth -> strings.errInvalidMonthRange
        .replace("{max}", result.maxMonth.toString())
    is DateParseResult.InvalidDay -> strings.errInvalidDayRange
        .replace("{max}", result.maxDay.toString())
}

@Composable
fun ConverterScreen(
    todayEt: EtDate,
    todayGc: GcDate,
    settings: AppSettings,
    allEvents: List<UserEvent> = emptyList(),
    onOpenDrawer: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current

    var etDate by remember { mutableStateOf(todayEt) }
    var gcDate by remember { mutableStateOf(todayGc) }
    var lookupSystem by remember(settings.calendarSystem) { mutableStateOf(settings.calendarSystem) }
    var dateInput by remember(settings.calendarSystem) {
        mutableStateOf(
            if (settings.calendarSystem == CalendarSystem.ETHIOPIAN) {
                formatAsDdMmYyyy(todayEt)
            } else {
                formatAsDdMmYyyy(todayGc)
            }
        )
    }
    var lookupError by remember { mutableStateOf<String?>(null) }

    fun syncInputText(et: EtDate, gc: GcDate, sys: CalendarSystem = lookupSystem) {
        dateInput = if (sys == CalendarSystem.ETHIOPIAN) formatAsDdMmYyyy(et) else formatAsDdMmYyyy(gc)
        lookupError = null
    }

    fun updateFromEt(newEt: EtDate) {
        val clampedDay = newEt.day.coerceIn(1, CalendarCore.etMonthDays(newEt.month0, newEt.year))
        val normalized = newEt.copy(day = clampedDay)
        val mappedGc = CalendarCore.ecToGc(normalized)
        etDate = normalized
        gcDate = mappedGc
        syncInputText(normalized, mappedGc)
    }

    fun updateFromGc(newGc: GcDate) {
        val clampedDay = newGc.day.coerceIn(1, CalendarCore.gcMonthDays(newGc.month1, newGc.year))
        val normalized = newGc.copy(day = clampedDay)
        val mappedEt = CalendarCore.gcToEc(normalized)
        gcDate = normalized
        etDate = mappedEt
        syncInputText(mappedEt, normalized)
    }

    fun applyLookup(explicitSubmit: Boolean) {
        val trimmed = dateInput.trim()
        if (trimmed.isEmpty()) {
            lookupError = if (explicitSubmit) strings.errInvalidDateFormat else null
            return
        }
        when (val res = CalendarCore.parseDdMmYyyy(trimmed, lookupSystem)) {
            is DateParseResult.Success -> {
                etDate = res.etDate
                gcDate = res.gcDate
                lookupError = null
            }
            else -> {
                if (explicitSubmit || trimmed.length >= 8) {
                    lookupError = parseErrorText(res, strings)
                } else {
                    lookupError = null
                }
            }
        }
    }

    val details = remember(etDate, todayGc) {
        CalendarCore.inspectDate(etDate, todayGc)
    }
    val eventsOnDate = remember(allEvents, etDate) {
        allEvents.filter {
            it.month0 == etDate.month0 && it.day == etDate.day &&
                (!it.notifyThisYearOnly || it.year == etDate.year)
        }
    }
    val (diffYears, diffMonths, diffDays) = remember(gcDate, todayGc) {
        CalendarCore.computeDateDelta(gcDate, todayGc)
    }
    val totalDays = remember(gcDate, todayGc) {
        CalendarCore.totalDaysBetween(gcDate, todayGc)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        HaraTopBar(
            title = strings.converterTitle,
            subtitle = strings.converterSubtitle,
            onOpenDrawer = onOpenDrawer,
            menuContentDescription = strings.menuOpenDesc
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(HaraSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(HaraSpacing.md)
        ) {
            // 1. Quick dd/mm/yyyy Entry Card
            HaraCard(accentBorder = tokens.abbayBlue.copy(alpha = 0.6f), contentPadding = HaraSpacing.md) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.quickDateLookupTitle,
                        color = tokens.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    HaraCalendarSystemPill(
                        activeSystem = lookupSystem,
                        ethiopianLabel = strings.ethiopianShort,
                        gregorianLabel = strings.gregorianShort,
                        onSelect = { newSys ->
                            lookupSystem = newSys
                            syncInputText(etDate, gcDate, newSys)
                        }
                    )
                }

                Spacer(Modifier.height(HaraSpacing.sm))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = dateInput,
                        onValueChange = { raw ->
                            dateInput = raw
                            val trimmed = raw.trim()
                            val parts = trimmed.split('/', '-', '.')
                            if (parts.size == 3 && parts[2].trim().length == 4) {
                                applyLookup(explicitSubmit = false)
                            } else {
                                lookupError = null
                            }
                        },
                        label = { Text(strings.enterDateLabel, fontSize = 12.sp) },
                        placeholder = { Text(strings.enterDateHint, color = tokens.textMuted, fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = tokens.lakeTana, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (dateInput.isNotEmpty()) {
                                IconButton(onClick = {
                                    dateInput = ""
                                    lookupError = null
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = strings.close, tint = tokens.textMuted)
                                }
                            }
                        },
                        isError = lookupError != null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Ascii,
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = { applyLookup(explicitSubmit = true) }
                        ),
                        shape = RoundedCornerShape(HaraRadius.md),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = tokens.abbayBlue,
                            unfocusedBorderColor = tokens.border,
                            errorBorderColor = tokens.error,
                            focusedTextColor = tokens.textPrimary,
                            unfocusedTextColor = tokens.textPrimary,
                            focusedLabelColor = tokens.warmGoldText,
                            unfocusedLabelColor = tokens.textMuted
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = { applyLookup(explicitSubmit = true) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.abbayBlue,
                            contentColor = tokens.onAbbayBlue
                        ),
                        shape = RoundedCornerShape(HaraRadius.md),
                        modifier = Modifier.height(54.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = strings.lookupAction,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (lookupError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = lookupError.orEmpty(),
                        color = tokens.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // 2. Day & Date Details Result Card
            val relativeText = when {
                details.signedDaysFromToday == 0 -> strings.relativeTodayLabel
                details.signedDaysFromToday > 0 -> strings.relativeFutureLabel.replace("{days}", details.signedDaysFromToday.toString())
                else -> strings.relativePastLabel.replace("{days}", abs(details.signedDaysFromToday).toString())
            }
            val seasonText = "${details.season.amharicLabel} • ${details.season.englishLabel}"
            val leapText = if (details.isEtLeapYear) strings.leapYearBadge else strings.normalYearBadge

            HaraCard(elevated = true, accentBorder = tokens.warmGold.copy(alpha = 0.6f), contentPadding = HaraSpacing.md) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.dayDetailsTitle,
                        color = tokens.textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    HaraStatusPill(
                        text = relativeText,
                        containerColor = if (details.signedDaysFromToday == 0) tokens.highlandGreenContainer else tokens.lakeTanaContainer,
                        contentColor = if (details.signedDaysFromToday == 0) tokens.highlandGreen else tokens.lakeTana
                    )
                }

                Spacer(Modifier.height(6.dp))

                // Prominent Day Name (Weekday in Amharic & English)
                Text(
                    text = "${details.weekdayAmharic} • ${details.weekdayEnglish}",
                    color = tokens.warmGoldText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${strings.ethiopianShort}: ${CalendarCore.formatEtLocalized(details.etDate, settings.language, settings.useGeezInApp)}",
                    color = tokens.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${strings.gregorianShort}: ${CalendarCore.formatGcLocalized(details.gcDate, settings.language)}",
                    color = tokens.lakeTana,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(HaraSpacing.sm))
                HorizontalDivider(color = tokens.border)
                Spacer(Modifier.height(HaraSpacing.sm))

                DetailInfoRow(label = strings.seasonLabel, value = seasonText)
                Spacer(Modifier.height(4.dp))
                DetailInfoRow(
                    label = strings.dayOfYearLabel,
                    value = "EC ${details.etDayOfYear}/${details.etDaysInYear} • GC ${details.gcDayOfYear}/${details.gcDaysInYear}"
                )
                Spacer(Modifier.height(4.dp))
                DetailInfoRow(
                    label = "${details.etDate.year} ${strings.yearSuffixEc}",
                    value = leapText
                )

                if (details.holidays.isNotEmpty()) {
                    Spacer(Modifier.height(HaraSpacing.sm))
                    HorizontalDivider(color = tokens.border)
                    Spacer(Modifier.height(HaraSpacing.sm))
                    Text(
                        text = strings.holidaysOnDateLabel,
                        color = tokens.warmGoldText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    details.holidays.forEach { holiday ->
                        val title = if (settings.language == AppLanguage.AMHARIC) holiday.amharicTitle else holiday.englishTitle
                        Text(
                            text = "★ $title",
                            color = tokens.warmGoldText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (eventsOnDate.isNotEmpty()) {
                    Spacer(Modifier.height(HaraSpacing.sm))
                    HorizontalDivider(color = tokens.border)
                    Spacer(Modifier.height(HaraSpacing.sm))
                    Text(
                        text = strings.eventsOnDateLabel,
                        color = tokens.highlandGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    eventsOnDate.forEach { ev ->
                        val minStr = ev.minute.toString().padStart(2, '0')
                        val period = if (settings.language == AppLanguage.AMHARIC) ev.magnitude.amharicLabel else ev.magnitude.englishLabel
                        val placeSuffix = if (ev.place.isNotBlank()) " • ${ev.place}" else ""
                        Text(
                            text = "• ${ev.name} (${ev.hour}:$minStr $period)$placeSuffix",
                            color = tokens.highlandGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // 3. Ethiopian Date Wheel Card
            HaraCard(accentBorder = tokens.warmGold.copy(alpha = 0.55f), contentPadding = HaraSpacing.md) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HaraStatusPill(
                        text = "${strings.ethiopianShort} • ${strings.ethiopianDateLabel}",
                        containerColor = tokens.warmGoldContainer,
                        contentColor = tokens.warmGoldText
                    )
                    if (settings.useGeezInApp) {
                        Text(
                            text = "${CalendarCore.formatGeezDay(etDate.day)} • ${CalendarCore.formatGeezYear(etDate.year)}",
                            color = tokens.warmGoldText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(HaraSpacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WheelColumn(
                        label = strings.monthLabel,
                        displayValue = CalendarCore.etMonthName(etDate.month0, settings.language),
                        prevValue = CalendarCore.etMonthName((etDate.month0 + 12) % 13, settings.language),
                        nextValue = CalendarCore.etMonthName((etDate.month0 + 1) % 13, settings.language),
                        accentColor = tokens.warmGoldText,
                        modifier = Modifier.weight(1.9f),
                        onStep = { delta ->
                            val nextM = (etDate.month0 + delta + 13) % 13
                            updateFromEt(etDate.copy(month0 = nextM))
                        }
                    )
                    WheelColumn(
                        label = strings.dayLabel,
                        displayValue = etDate.day.toString(),
                        prevValue = let {
                            val max = CalendarCore.etMonthDays(etDate.month0, etDate.year)
                            if (etDate.day == 1) max.toString() else (etDate.day - 1).toString()
                        },
                        nextValue = let {
                            val max = CalendarCore.etMonthDays(etDate.month0, etDate.year)
                            if (etDate.day >= max) "1" else (etDate.day + 1).toString()
                        },
                        accentColor = tokens.warmGoldText,
                        modifier = Modifier.weight(1.1f),
                        onStep = { delta ->
                            val max = CalendarCore.etMonthDays(etDate.month0, etDate.year)
                            val nextD = ((etDate.day - 1 + delta + max) % max) + 1
                            updateFromEt(etDate.copy(day = nextD))
                        }
                    )
                    WheelColumn(
                        label = strings.yearLabel,
                        displayValue = etDate.year.toString(),
                        prevValue = (etDate.year - 1).toString(),
                        nextValue = (etDate.year + 1).toString(),
                        accentColor = tokens.warmGoldText,
                        modifier = Modifier.weight(1.4f),
                        onStep = { delta ->
                            updateFromEt(etDate.copy(year = (etDate.year + delta).coerceIn(1900, 2100)))
                        }
                    )
                }
                Spacer(Modifier.height(HaraSpacing.sm))
                Text(
                    text = CalendarCore.formatEtLocalized(etDate, settings.language, settings.useGeezInApp),
                    color = tokens.warmGoldText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            }

            // Sync indicator divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(HaraRadius.pill))
                        .background(tokens.lakeTanaContainer)
                        .border(1.dp, tokens.lakeTana.copy(alpha = 0.4f), RoundedCornerShape(HaraRadius.pill))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = null,
                            tint = tokens.lakeTana,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "EC ↔ GC",
                            color = tokens.lakeTana,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 4. Gregorian Date Wheel Card
            HaraCard(accentBorder = tokens.lakeTana.copy(alpha = 0.55f), contentPadding = HaraSpacing.md) {
                HaraStatusPill(
                    text = "${strings.gregorianShort} • ${strings.gregorianDateLabel}",
                    containerColor = tokens.lakeTanaContainer,
                    contentColor = tokens.lakeTana
                )
                Spacer(Modifier.height(HaraSpacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WheelColumn(
                        label = strings.monthLabel,
                        displayValue = CalendarCore.GC_MONTHS_LONG[gcDate.month1 - 1],
                        prevValue = CalendarCore.GC_MONTHS_LONG[(gcDate.month1 - 2 + 12) % 12],
                        nextValue = CalendarCore.GC_MONTHS_LONG[gcDate.month1 % 12],
                        accentColor = tokens.lakeTana,
                        modifier = Modifier.weight(1.9f),
                        onStep = { delta ->
                            val nextM = ((gcDate.month1 - 1 + delta + 12) % 12) + 1
                            updateFromGc(gcDate.copy(month1 = nextM))
                        }
                    )
                    WheelColumn(
                        label = strings.dayLabel,
                        displayValue = gcDate.day.toString(),
                        prevValue = let {
                            val max = CalendarCore.gcMonthDays(gcDate.month1, gcDate.year)
                            if (gcDate.day == 1) max.toString() else (gcDate.day - 1).toString()
                        },
                        nextValue = let {
                            val max = CalendarCore.gcMonthDays(gcDate.month1, gcDate.year)
                            if (gcDate.day >= max) "1" else (gcDate.day + 1).toString()
                        },
                        accentColor = tokens.lakeTana,
                        modifier = Modifier.weight(1.1f),
                        onStep = { delta ->
                            val max = CalendarCore.gcMonthDays(gcDate.month1, gcDate.year)
                            val nextD = ((gcDate.day - 1 + delta + max) % max) + 1
                            updateFromGc(gcDate.copy(day = nextD))
                        }
                    )
                    WheelColumn(
                        label = strings.yearLabel,
                        displayValue = gcDate.year.toString(),
                        prevValue = (gcDate.year - 1).toString(),
                        nextValue = (gcDate.year + 1).toString(),
                        accentColor = tokens.lakeTana,
                        modifier = Modifier.weight(1.4f),
                        onStep = { delta ->
                            updateFromGc(gcDate.copy(year = (gcDate.year + delta).coerceIn(1908, 2108)))
                        }
                    )
                }
                Spacer(Modifier.height(HaraSpacing.sm))
                Text(
                    text = CalendarCore.formatGcLocalized(gcDate, settings.language),
                    color = tokens.lakeTana,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            }

            // 5. Duration / Age Delta Card
            HaraCard(elevated = true) {
                Text(
                    text = strings.durationFromToday,
                    color = tokens.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(HaraSpacing.md))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    DurationCounter(strings.yearsUnit, diffYears)
                    DurationCounter(strings.monthsUnit, diffMonths)
                    DurationCounter(strings.daysUnit, diffDays)
                }
                Spacer(Modifier.height(HaraSpacing.md))
                HorizontalDivider(color = tokens.border)
                Spacer(Modifier.height(HaraSpacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.totalDaysLabel}: $totalDays",
                        color = tokens.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Button(
                        onClick = {
                            etDate = todayEt
                            gcDate = todayGc
                            syncInputText(todayEt, todayGc)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.abbayBlue,
                            contentColor = tokens.onAbbayBlue
                        ),
                        shape = RoundedCornerShape(HaraRadius.md)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Today,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(text = strings.resetToToday, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
    val tokens = HaraTheme.tokens
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = tokens.textMuted,
            fontSize = 12.sp
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            color = tokens.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun WheelColumn(
    label: String,
    displayValue: String,
    prevValue: String,
    nextValue: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onStep: (Int) -> Unit
) {
    val tokens = HaraTheme.tokens
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(HaraRadius.md))
            .background(tokens.surfaceElevated)
            .border(1.dp, tokens.border, RoundedCornerShape(HaraRadius.md))
            .padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, color = tokens.textMuted, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(HaraRadius.sm))
                .clickable { onStep(-1) }
                .padding(vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowUp,
                contentDescription = "Decrease $label",
                tint = tokens.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = prevValue,
            color = tokens.textMuted,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = displayValue,
            color = accentColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(vertical = 3.dp)
        )
        Text(
            text = nextValue,
            color = tokens.textMuted,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(HaraRadius.sm))
                .clickable { onStep(1) }
                .padding(vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Increase $label",
                tint = tokens.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun DurationCounter(label: String, value: Int) {
    val tokens = HaraTheme.tokens
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            color = tokens.textPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = tokens.warmGoldText,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
