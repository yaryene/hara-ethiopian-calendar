package com.haracalendar.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.haracalendar.core.CalendarCore
import com.haracalendar.localization.HaraStrings
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppSettings
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.HolidayCategory
import com.haracalendar.model.NationalHoliday
import com.haracalendar.theme.HaraPalette
import com.haracalendar.theme.HaraRadius
import com.haracalendar.theme.HaraSpacing
import com.haracalendar.theme.HaraTheme
import com.haracalendar.theme.monthHeroDrawable
import com.haracalendar.ui.components.HaraCalendarSystemPill
import com.haracalendar.ui.components.HaraCard
import com.haracalendar.ui.components.HaraEmptyState
import com.haracalendar.ui.components.HaraStatusPill
import com.haracalendar.ui.components.HaraTopBar
import org.jetbrains.compose.resources.painterResource

@Composable
fun NationalDaysScreen(
    initialEtYear: Int,
    initialGcYear: Int,
    settings: AppSettings,
    onOpenDrawer: () -> Unit,
    onChangeCalendarSystem: (CalendarSystem) -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val isEthiopian = settings.calendarSystem == CalendarSystem.ETHIOPIAN

    var etYear by remember { mutableIntStateOf(initialEtYear) }
    var gcYear by remember { mutableIntStateOf(initialGcYear) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<HolidayCategory?>(null) }
    var selectedHoliday by remember { mutableStateOf<NationalHoliday?>(null) }

    val allHolidays = remember(isEthiopian, etYear, gcYear) {
        if (isEthiopian) {
            CalendarCore.getHolidaysForYear(etYear)
        } else {
            CalendarCore.getHolidaysForGcYear(gcYear)
        }
    }

    val filteredHolidays = remember(allHolidays, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        allHolidays.filter { h ->
            val catOk = selectedCategory == null || h.category == selectedCategory
            val queryOk = q.isEmpty() ||
                h.amharicTitle.lowercase().contains(q) ||
                h.englishTitle.lowercase().contains(q)
            catOk && queryOk
        }
    }

    val yearLabel = if (isEthiopian) {
        val yr = if (settings.useGeezInApp) CalendarCore.formatGeezYear(etYear) else etYear.toString()
        "$yr ${strings.yearSuffixEc}"
    } else {
        "$gcYear ${strings.yearSuffixGc}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        HaraTopBar(
            title = strings.nationalDaysTitle,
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

        // Year Selector Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(tokens.surfaceElevated)
                .padding(horizontal = HaraSpacing.md, vertical = HaraSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { if (isEthiopian) etYear -= 1 else gcYear -= 1 },
                modifier = Modifier.size(44.dp)
            ) {
                Icon(Icons.Default.ChevronLeft, contentDescription = strings.prevMonthDesc, tint = tokens.textPrimary)
            }
            Text(
                text = yearLabel,
                color = tokens.warmGoldText,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = { if (isEthiopian) etYear += 1 else gcYear += 1 },
                modifier = Modifier.size(44.dp)
            ) {
                Icon(Icons.Default.ChevronRight, contentDescription = strings.nextMonthDesc, tint = tokens.textPrimary)
            }
        }

        // Search + Category Filter Chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HaraSpacing.md, vertical = HaraSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(HaraSpacing.xs)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchHolidaysHint, color = tokens.textMuted, fontSize = 13.sp) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = tokens.textMuted)
                },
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(HaraSpacing.xs)
            ) {
                val categories = listOf(
                    null to strings.filterAll,
                    HolidayCategory.CHRISTIAN to strings.filterChristian,
                    HolidayCategory.ISLAMIC to strings.filterIslamic,
                    HolidayCategory.CIVIC to strings.filterCivic
                )
                categories.forEach { (cat, label) ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = tokens.abbayBlue,
                            selectedLabelColor = tokens.onAbbayBlue,
                            containerColor = tokens.surface,
                            labelColor = tokens.textSecondary
                        )
                    )
                }
            }
        }

        if (filteredHolidays.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                HaraEmptyState(
                    icon = Icons.Default.Star,
                    title = strings.nationalDaysTitle,
                    subtitle = strings.noHolidaysMatch
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = HaraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(HaraSpacing.sm)
            ) {
                items(filteredHolidays, key = { "${it.id}_${it.etDate}" }) { holiday ->
                    val gc = remember(holiday.etDate) { CalendarCore.ecToGc(holiday.etDate) }
                    val primaryTitle = if (settings.language == AppLanguage.AMHARIC) {
                        holiday.amharicTitle
                    } else {
                        holiday.englishTitle
                    }
                    val secondaryTitle = if (settings.language == AppLanguage.AMHARIC) {
                        holiday.englishTitle
                    } else {
                        holiday.amharicTitle
                    }
                    val etDateStr = CalendarCore.formatEtLocalized(holiday.etDate, settings.language, settings.useGeezInApp)
                    val gcDateStr = CalendarCore.formatGcLocalized(gc, settings.language)

                    HaraCard(
                        onClick = { selectedHoliday = holiday },
                        contentPadding = HaraSpacing.md
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(tokens.warmGoldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = tokens.warmGoldText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(HaraSpacing.md))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = primaryTitle,
                                    color = tokens.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = secondaryTitle,
                                    color = tokens.textMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (isEthiopian) etDateStr else gcDateStr,
                                    color = tokens.warmGoldText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (isEthiopian) gcDateStr else etDateStr,
                                    color = tokens.lakeTana,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(HaraSpacing.md)) }
            }
        }
    }

    selectedHoliday?.let { holiday ->
        HolidayDetailDialog(
            holiday = holiday,
            language = settings.language,
            useGeez = settings.useGeezInApp,
            onDismiss = { selectedHoliday = null }
        )
    }
}

@Composable
private fun HolidayDetailDialog(
    holiday: NationalHoliday,
    language: AppLanguage,
    useGeez: Boolean,
    onDismiss: () -> Unit
) {
    val tokens = HaraTheme.tokens
    val strings = HaraStrings.current
    val gc = CalendarCore.ecToGc(holiday.etDate)
    val categoryLabel = when (holiday.category) {
        HolidayCategory.CHRISTIAN -> strings.filterChristian
        HolidayCategory.ISLAMIC -> strings.filterIslamic
        HolidayCategory.CIVIC -> strings.filterCivic
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(HaraRadius.xl))
                .background(tokens.surface)
                .border(1.dp, tokens.borderAccent, RoundedCornerShape(HaraRadius.xl))
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                Image(
                    painter = painterResource(monthHeroDrawable(holiday.etDate.month0)),
                    contentDescription = holiday.amharicTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, HaraPalette.AbbayBlue950.copy(alpha = 0.85f))
                            )
                        )
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(HaraPalette.AbbayBlue950.copy(alpha = 0.7f))
                ) {
                    Icon(Icons.Default.Close, contentDescription = strings.close, tint = Color.White)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(HaraSpacing.md)
                ) {
                    HaraStatusPill(
                        text = categoryLabel,
                        containerColor = HaraPalette.WarmGold400,
                        contentColor = HaraPalette.Charcoal950
                    )
                }
            }
            Column(modifier = Modifier.padding(HaraSpacing.lg)) {
                Text(
                    text = if (language == AppLanguage.AMHARIC) holiday.amharicTitle else holiday.englishTitle,
                    color = tokens.warmGoldText,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (language == AppLanguage.AMHARIC) holiday.englishTitle else holiday.amharicTitle,
                    color = tokens.textMuted,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(HaraSpacing.sm))
                Text(
                    text = CalendarCore.formatEtLocalized(holiday.etDate, language, useGeez),
                    color = tokens.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = CalendarCore.formatGcLocalized(gc, language),
                    color = tokens.lakeTana,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(HaraSpacing.md))
                val desc = if (language == AppLanguage.AMHARIC || holiday.descriptionEnglish.isBlank()) {
                    holiday.descriptionAmharic
                } else {
                    holiday.descriptionEnglish
                }
                Text(
                    text = desc,
                    color = tokens.textSecondary,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
                if (language == AppLanguage.ENGLISH && holiday.descriptionAmharic.isNotBlank()) {
                    Spacer(Modifier.height(HaraSpacing.md))
                    Text(
                        text = holiday.descriptionAmharic,
                        color = tokens.textMuted,
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }
    }
}
