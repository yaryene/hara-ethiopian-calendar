package com.haracalendar.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.haracalendar.model.AppLanguage

interface AppStrings {
    val appTitle: String
    val appSubtitle: String
    val menuOpenDesc: String
    val prevMonthDesc: String
    val nextMonthDesc: String
    val ethiopianShort: String
    val gregorianShort: String
    val ethiopianCalendarName: String
    val gregorianCalendarName: String
    val todayChip: String
    val holidaysAndPlans: String
    val addPlanCta: String
    val addEventShort: String
    val close: String
    val ok: String
    val cancel: String
    val delete: String
    val edit: String
    val save: String
    val update: String
    val reset: String
    val home: String

    // Splash greetings
    val greetingMorning: String
    val greetingLateMorning: String
    val greetingDay: String
    val greetingEvening: String

    // Drawer
    val navHome: String
    val navYear: String
    val navConverter: String
    val navNationalDays: String
    val navUserEvents: String
    val navProductivity: String
    val navPlannerJournal: String
    val navConnectSection: String
    val navShare: String
    val navSettings: String
    val navAbout: String
    val navUsage: String
    val navLicense: String

    // Home & Day Popup
    val noMonthHolidaysOrEvents: String
    val dayPopupEtBadge: String
    val dayPopupGcBadge: String
    val tapToReturnToday: String
    val homeProductivityCta: String
    val dayPopupTodosHeader: String
    val openDayPlannerCta: String

    // Year Screen
    val yearOverviewTitle: String
    val yearSuffixEc: String
    val yearSuffixGc: String
    val tapMonthHint: String

    // Converter Screen
    val converterTitle: String
    val converterSubtitle: String
    val ethiopianDateLabel: String
    val gregorianDateLabel: String
    val monthLabel: String
    val dayLabel: String
    val yearLabel: String
    val durationFromToday: String
    val yearsUnit: String
    val monthsUnit: String
    val daysUnit: String
    val totalDaysLabel: String
    val resetToToday: String
    val quickDateLookupTitle: String
    val enterDateLabel: String
    val enterDateHint: String
    val lookupAction: String
    val dayDetailsTitle: String
    val weekdayNameLabel: String
    val seasonLabel: String
    val dayOfYearLabel: String
    val leapYearBadge: String
    val normalYearBadge: String
    val pagumeDaysFormat: String
    val relativeTodayLabel: String
    val relativeFutureLabel: String
    val relativePastLabel: String
    val holidaysOnDateLabel: String
    val eventsOnDateLabel: String
    val errInvalidDateFormat: String
    val errInvalidYearRange: String
    val errInvalidMonthRange: String
    val errInvalidDayRange: String

    // National Days
    val nationalDaysTitle: String
    val searchHolidaysHint: String
    val filterAll: String
    val filterChristian: String
    val filterIslamic: String
    val filterCivic: String
    val noHolidaysMatch: String

    // User Events
    val eventsTitle: String
    val tabNewEvent: String
    val tabAllEvents: String
    val eventNameLabel: String
    val eventPlaceLabel: String
    val eventDateSection: String
    val eventDateEcHint: String
    val eventTimeSection: String
    val hourLabel: String
    val minuteLabel: String
    val periodLabel: String
    val notifyMeLabel: String
    val thisYearOnlyLabel: String
    val selectedDayEventsHeader: String
    val noEventsEmptyTitle: String
    val noEventsEmptySubtitle: String
    val searchEventsHint: String
    val deleteConfirmTitle: String
    val deleteConfirmBody: String
    val msgMissingName: String
    val msgPastDate: String
    val msgSaved: String
    val msgUpdated: String
    val msgDeleted: String
    val recurringBadge: String
    val oneTimeBadge: String

    // Settings
    val settingsTitle: String
    val sectionAppearance: String
    val sectionCalendar: String
    val sectionLanguage: String
    val sectionBehavior: String
    val themeModeLabel: String
    val themeDark: String
    val themeLight: String
    val themeSystem: String
    val defaultCalendarLabel: String
    val languageLabel: String
    val languageAmharic: String
    val languageEnglish: String
    val toggleGeezApp: String
    val toggleGeezWidget: String
    val toggleSound: String
    val toggleDayPopup: String

    // About, Usage, License
    val aboutTitle: String
    val aboutVersionSubtitle: String
    val aboutFeaturesTitle: String
    val aboutFeatures: List<String>
    val aboutPrivacyTitle: String
    val aboutPrivacyBody: String
    val usageTitle: String
    val usageTips: List<String>
    val licenseTitle: String
    val licenseHeading: String
    val licenseBodyAmharic: String
    val licenseBodyEnglish: String
    val licenseAcceptCta: String

    // Personal Productivity (To-Do & Habits)
    val productivityTitle: String
    val productivitySubtitle: String
    val tabTodos: String
    val tabHabits: String
    val dailyMomentumLabel: String
    val openTasksMetric: String
    val habitsDoneMetric: String
    val addTodoCta: String
    val addHabitCta: String
    val filterPending: String
    val filterCompleted: String
    val clearCompletedCta: String
    val todoTitleLabel: String
    val todoNotesLabel: String
    val priorityLabel: String
    val dueDateLabel: String
    val dueNoneOption: String
    val dueTodayOption: String
    val dueTomorrowOption: String
    val dueCustomOption: String
    val overdueBadge: String
    val dueTodayBadge: String
    val noTodosEmptyTitle: String
    val noTodosEmptySubtitle: String
    val newTodoTitle: String
    val editTodoTitle: String
    val msgTodoMissingTitle: String
    val msgTodoSaved: String
    val msgTodoDeleted: String
    val habitNameLabel: String
    val habitCategoryLabel: String
    val habitFrequencyLabel: String
    val currentStreakLabel: String
    val bestStreakLabel: String
    val thisWeekLabel: String
    val last7DaysLabel: String
    val checkInTodayCta: String
    val checkedTodayCta: String
    val streakDaysUnit: String
    val streakWeeksUnit: String
    val newHabitTitle: String
    val editHabitTitle: String
    val noHabitsEmptyTitle: String
    val noHabitsEmptySubtitle: String
    val msgHabitMissingName: String
    val msgHabitSaved: String
    val msgHabitDeleted: String
    val deleteTodoConfirmBody: String
    val deleteHabitConfirmBody: String

    // Daily Planner & Journal
    val plannerJournalTitle: String
    val plannerJournalSubtitle: String
    val tabDailyPlanner: String
    val tabJournal: String
    val addBlockCta: String
    val newBlockTitle: String
    val editBlockTitle: String
    val blockTitleLabel: String
    val blockNotesLabel: String
    val durationLabel: String
    val minutesUnit: String
    val plannedBlocksMetric: String
    val journalEntriesMetric: String
    val alsoOnThisDayHeader: String
    val noBlocksEmptyTitle: String
    val noBlocksEmptySubtitle: String
    val msgBlockMissingTitle: String
    val msgBlockSaved: String
    val msgBlockDeleted: String
    val deleteBlockConfirmBody: String
    val journalMoodLabel: String
    val journalTitleLabel: String
    val journalBodyLabel: String
    val journalGratitudeLabel: String
    val saveJournalCta: String
    val clearJournalCta: String
    val recentEntriesHeader: String
    val searchJournalHint: String
    val noJournalEntriesEmpty: String
    val msgJournalMissingContent: String
    val msgJournalSaved: String
    val msgJournalDeleted: String
    val deleteJournalConfirmBody: String

    // Custom Themes & Widgets
    val themePresetLabel: String
    val customPrimaryLabel: String
    val customAccentLabel: String
    val customHexHint: String
    val themePreviewLabel: String
    val resetThemeColorsCta: String

    // Natural Language Smart Event Creation
    val smartEventTitle: String
    val smartEventHint: String
    val smartEventFillForm: String
    val smartEventQuickSave: String
    val repeatLabel: String
    val smartNoDateNotice: String
    val smartIssueInvalidDate: String
    val smartIssuePastDate: String
    val smartIssueUnclearDate: String
    val smartIssueUnsupportedRepeat: String
    val smartPickDateHint: String
    val discardEventTitle: String
    val discardEventBody: String
    val discardEventConfirm: String
    val keepEditing: String

    // Smart Reminders
    val eventImportanceLabel: String
    val smartRecommendationTitle: String
    val applyRecommendationCta: String
    val reminderLeadTimesLabel: String

    // Weekly Review
    val tabWeeklyReview: String
    val thisWeekTitle: String
    val lastWeekTitle: String
    val weekCompletionRateLabel: String
    val completedTasksLabel: String
    val missedTasksLabel: String
    val upcomingTasksLabel: String
    val completedOnTimeBadge: String
    val completedLateBadge: String
    val priorityBreakdownLabel: String
    val weeklyHabitsMetric: String
    val weeklyPlannerMetric: String
    val weeklyJournalMetric: String
    val missedTasksSectionTitle: String
    val completedTasksSectionTitle: String
    val moveToTodayCta: String
    val noMissedTasksBody: String
    val noCompletedTasksBody: String
    val daysOverdueSuffix: String

    // Date Notes
    val tabDateNotes: String
    val attachNoteShort: String
    val addNoteTitle: String
    val editNoteTitle: String
    val noteTitleLabel: String
    val noteContentLabel: String
    val noteColorLabel: String
    val pinNoteLabel: String
    val pinnedBadge: String
    val dateNotesEmptyTitle: String
    val dateNotesEmptyBody: String
    val allNotesHeader: String
    val searchNotesHint: String
    val noNotesSearchMatch: String
    val msgNoteSaved: String
    val msgNoteDeleted: String
    val msgNoteMissingContent: String
    val deleteNoteConfirmBody: String
    val attachedNotesSectionTitle: String

    // Birthday Manager
    val navBirthdays: String
    val birthdaysTitle: String
    val birthdaysSubtitle: String
    val addBirthdayCta: String
    val editBirthdayTitle: String
    val birthdayNameLabel: String
    val birthdayRelationLabel: String
    val birthdayCalendarTrackLabel: String
    val birthdayDateSection: String
    val birthdayBirthYearLabel: String
    val birthdayNotesLabel: String
    val birthdayRemindMeLabel: String
    val birthdayReminderTimingLabel: String
    val birthdayTurningPrefix: String
    val birthdayYearsOldSuffix: String
    val birthdayTodayBadge: String
    val birthdayTomorrowBadge: String
    val birthdayDaysLeftSuffix: String
    val birthdaySearchHint: String
    val birthdaysEmptyTitle: String
    val birthdaysEmptySubtitle: String
    val birthdayNextUpcomingLabel: String
    val birthdayTotalSavedMetric: String
    val birthdayThisMonthMetric: String
    val msgBirthdaySaved: String
    val msgBirthdayDeleted: String
    val msgBirthdayMissingName: String
    val deleteBirthdayConfirmBody: String

    // Anniversary Tracker
    val navAnniversaries: String
    val anniversariesTitle: String
    val anniversariesSubtitle: String
    val addAnniversaryCta: String
    val editAnniversaryTitle: String
    val anniversaryTitleLabel: String
    val anniversarySubtitleLabel: String
    val anniversaryCategoryLabel: String
    val anniversaryDateSection: String
    val anniversaryOriginYearLabel: String
    val anniversaryRemindMeLabel: String
    val anniversaryDaysSinceSuffix: String
    val anniversaryTodayBadge: String
    val anniversaryMilestoneBadge: String
    val anniversarySearchHint: String
    val anniversariesEmptyTitle: String
    val anniversariesEmptySubtitle: String
    val anniversaryNextUpcomingLabel: String
    val msgAnniversarySaved: String
    val msgAnniversaryDeleted: String
    val msgAnniversaryMissingTitle: String
    val deleteAnniversaryConfirmBody: String
}

object AmharicStrings : AppStrings {
    override val appTitle = "ሓራ ቀን መቁጠሪያ"
    override val appSubtitle = "Hara Calendar • Ethiopian & Gregorian"
    override val menuOpenDesc = "ማውጫ ክፈት"
    override val prevMonthDesc = "ያለፈው ወር"
    override val nextMonthDesc = "ቀጣዩ ወር"
    override val ethiopianShort = "ኢት"
    override val gregorianShort = "GC"
    override val ethiopianCalendarName = "የኢትዮጵያ (EC)"
    override val gregorianCalendarName = "ግሪጎሪያን (GC)"
    override val todayChip = "ዛሬ"
    override val holidaysAndPlans = "በዓላትና ዕቅዶች"
    override val addPlanCta = "+ አዲስ ዕቅድ"
    override val addEventShort = "አዲስ ክንዋኔ"
    override val close = "ዝጋ"
    override val ok = "እሺ"
    override val cancel = "ይቅር"
    override val delete = "ሰርዝ"
    override val edit = "አስተካክል"
    override val save = "አስቀምጥ"
    override val update = "ለውጥ አስቀምጥ"
    override val reset = "አጽዳ"
    override val home = "መነሻ"
    override val greetingMorning = "እንደምን አደሩ"
    override val greetingLateMorning = "እንደምን አረፈዱ"
    override val greetingDay = "እንደምን ዋሉ"
    override val greetingEvening = "እንደምን አመሹ"
    override val navHome = "መነሻ (ወር)"
    override val navYear = "ዓመት"
    override val navConverter = "የቀን መቀየሪያ"
    override val navNationalDays = "ብሔራዊ ቀናት"
    override val navUserEvents = "ልዩ ክንዋኔ"
    override val navProductivity = "ተግባራት እና ልማዶች"
    override val navPlannerJournal = "ዕለታዊ ዕቅድ እና ማስታወሻ"
    override val navConnectSection = "ክእኛ ጋር ይቀራረቡ"
    override val navShare = "መተግበሪያውን ያጋሩ"
    override val navSettings = "አማራጭ"
    override val navAbout = "ስለ መተግበሪያው"
    override val navUsage = "አጠቃቀም"
    override val navLicense = "ደንብና ሁኔታዎች"
    override val noMonthHolidaysOrEvents = "በዚህ ወር ምንም ብሔራዊ ቀን ወይም የግል ክንዋኔ አልተገኘም።"
    override val dayPopupEtBadge = "የኢትዮጵያ ቀን"
    override val dayPopupGcBadge = "Gregorian"
    override val tapToReturnToday = "ወደ ዛሬ ለመመለስ ይጫኑ"
    override val homeProductivityCta = "ተግባራት/ልማድ"
    override val dayPopupTodosHeader = "የዕለቱ ተግባራት"
    override val openDayPlannerCta = "ዕቅድ/ማስታወሻ"
    override val yearOverviewTitle = "የዓመት ዕይታ"
    override val yearSuffixEc = "ዓ.ም"
    override val yearSuffixGc = "GC"
    override val tapMonthHint = "ወርን በመጫን ወደ ዝርዝር ይግቡ"
    override val converterTitle = "የቀን መቀየሪያ"
    override val converterSubtitle = "የኢትዮጵያ ↔ ግሪጎሪያን እና የጊዜ ልዩነት"
    override val ethiopianDateLabel = "የኢትዮጵያ ቀን"
    override val gregorianDateLabel = "የግሪጎሪያን ቀን"
    override val monthLabel = "ወር"
    override val dayLabel = "ቀን"
    override val yearLabel = "ዓመት"
    override val durationFromToday = "ከዛሬ ያለው ልዩነት"
    override val yearsUnit = "ዓመት"
    override val monthsUnit = "ወር"
    override val daysUnit = "ቀን"
    override val totalDaysLabel = "ጠቅላላ ቀናት"
    override val resetToToday = "ዛሬ / TODAY"
    override val quickDateLookupTitle = "በቀን ፍለጋ (dd/mm/yyyy)"
    override val enterDateLabel = "ቀን ያስገቡ (dd/mm/yyyy)"
    override val enterDateHint = "ለምሳሌ 22/03/2019"
    override val lookupAction = "ፈልግ"
    override val dayDetailsTitle = "የዕለቱ ዝርዝር መረጃ"
    override val weekdayNameLabel = "ዕለት"
    override val seasonLabel = "ወቅት"
    override val dayOfYearLabel = "የዓመቱ ቀን"
    override val leapYearBadge = "ዘመነ ሉቃስ (ጳጉሜ 6)"
    override val normalYearBadge = "መደበኛ ዓመት (ጳጉሜ 5)"
    override val pagumeDaysFormat = "ጳጉሜ: %d ቀናት"
    override val relativeTodayLabel = "ዛሬ"
    override val relativeFutureLabel = "ከ{days} ቀናት በኋላ"
    override val relativePastLabel = "ከ{days} ቀናት በፊት"
    override val holidaysOnDateLabel = "በዚህ ቀን ያለ በዓል"
    override val eventsOnDateLabel = "የግል ክንዋኔዎች"
    override val errInvalidDateFormat = "እባክዎን ቀኑን በ dd/mm/yyyy መልክ ያስገቡ (ለምሳሌ 22/03/2019)።"
    override val errInvalidYearRange = "ዓመቱ ከ {min} እስከ {max} መሆን አለበት።"
    override val errInvalidMonthRange = "ወሩ ከ 1 እስከ {max} መሆን አለበት።"
    override val errInvalidDayRange = "ለዚህ ወር ቀኑ ከ 1 እስከ {max} መሆን አለበት።"
    override val nationalDaysTitle = "ብሔራዊ ቀናት"
    override val searchHolidaysHint = "በዓል ይፈልጉ..."
    override val filterAll = "ሁሉም"
    override val filterChristian = "ክርስቲያናዊ"
    override val filterIslamic = "እስላማዊ"
    override val filterCivic = "ብሔራዊ"
    override val noHolidaysMatch = "ከፍለጋዎ ጋር የሚዛመድ በዓል አልተገኘም።"
    override val eventsTitle = "ልዩ ክንዋኔ"
    override val tabNewEvent = "አዲስ ክንዋኔ"
    override val tabAllEvents = "ዝርዝር ክንዋኔዎች"
    override val eventNameLabel = "ክንዋኔው *"
    override val eventPlaceLabel = "የክንዋኔው ቦታ"
    override val eventDateSection = "ቀን (የኢትዮጵያ)"
    override val eventDateEcHint = "ግሪጎሪያን አቻ"
    override val eventTimeSection = "ሰዓት (የኢትዮጵያ 12-ሰዓት)"
    override val hourLabel = "ሰዓት"
    override val minuteLabel = "ደቂቃ"
    override val periodLabel = "ክፍለ ጊዜ"
    override val notifyMeLabel = "አስታውሰኝ"
    override val thisYearOnlyLabel = "ለታቀደበት ዓመት ብቻ ይታይ"
    override val selectedDayEventsHeader = "የተመረጠው ቀን ዕቅዶች"
    override val noEventsEmptyTitle = "ምንም የግል ክንዋኔ የለም"
    override val noEventsEmptySubtitle = "በዚህ ወይም በቀጣዮቹ ቀናት አዲስ ዕቅድና ማስታወሻ ይመዝግቡ።"
    override val searchEventsHint = "ክንዋኔ ወይም ቦታ ይፈልጉ..."
    override val deleteConfirmTitle = "ክንዋኔውን ይሰርዙ?"
    override val deleteConfirmBody = "ይህ ክንዋኔ እና የአስታዋሽ ማንቂያው በቋሚነት ይሰረዛል።"
    override val msgMissingName = "እባክዎን ክንዋኔውን ያስገቡ..."
    override val msgPastDate = "ይቅርታ፤ ያስገቡት ቀን/ሰዓት ያለፈ ነው።"
    override val msgSaved = "ክንዋኔው በተሳካ ሁኔታ ተቀምጧል።"
    override val msgUpdated = "ክንዋኔው በተሳካ ሁኔታ ተቀይሮ ተቀምጧል።"
    override val msgDeleted = "ክንዋኔው በተሳካ ሁኔታ ተሰርዟል።"
    override val recurringBadge = "በየዓመቱ"
    override val oneTimeBadge = "አንድ ጊዜ"
    override val settingsTitle = "ምርጫዎች"
    override val sectionAppearance = "ገጽታ (Theme)"
    override val sectionCalendar = "የቀን መቁጠሪያ እና ቁጥሮች"
    override val sectionLanguage = "ቋንቋ / Language"
    override val sectionBehavior = "ድምጽና ዕይታ"
    override val themeModeLabel = "የቀለም ገጽታ"
    override val themeDark = "ዓባይ ምሽት"
    override val themeLight = "ነጭ ዝሆን ጥርስ"
    override val themeSystem = "የስልክ"
    override val defaultCalendarLabel = "ዋና የቀን መቁጠሪያ"
    override val languageLabel = "የመተግበሪያ ቋንቋ"
    override val languageAmharic = "አማርኛ"
    override val languageEnglish = "English"
    override val toggleGeezApp = "የግዕዝ ቁጥሮችን ለመተግበሪያው ተጠቀም"
    override val toggleGeezWidget = "የግዕዝ ቁጥሮችን ለመግብር (Widget) ተጠቀም"
    override val toggleSound = "ድምጽ ይኑር"
    override val toggleDayPopup = "ቀንን በመጫን ተጨማሪ ዕይታ"
    override val aboutTitle = "ስለ አፕሊኬሽኑ"
    override val aboutVersionSubtitle = "Version 1.0.0 • ከመስመር ውጭ (Offline-First)"
    override val aboutFeaturesTitle = "ዋና ዋና ባህሪያት"
    override val aboutFeatures = listOf(
        "የኢትዮጵያ 13 ወራት እና ግሪጎሪያን 12 ወራት የተቀናጀ ቀን መቁጠሪያ",
        "የግዕዝ (፩–፴) እና የአረብኛ ቁጥሮች ምርጫ",
        "12 ብሔራዊና ሃይማኖታዊ በዓላት (ባሕረ ሐሳብ እና የጨረቃ ስሌት)",
        "የኢትዮጵያ ↔ ግሪጎሪያን የቀን መቀየሪያ እና የጊዜ ልዩነት ማስያ",
        "የግል ክንዋኔዎችና የአስታዋሽ ማንቂያዎች (በኢትዮጵያ 12-ሰዓት አቆጣጠር)",
        "የግል ምርታማነት፡ የሚሠሩ ተግባራት (To-Do) እና የልማድ መከታተያ",
        "ዕለታዊ የጊዜ ዕቅድ (Planner) እና የግል ማስታወሻ ደብተር (Journal)",
        "ብጁ የቀለም ገጽታዎች (Custom Themes) እና የመነሻ ስክሪን መግብሮች (ወር፣ የዕለቱ መርሐግብር፣ ቆጠራ)"
    )
    override val aboutPrivacyTitle = "ግላዊነትና ከመስመር ውጭ አሰራር"
    override val aboutPrivacyBody = "ሓራ ቀን መቁጠሪያ ሙሉ በሙሉ ከመስመር ውጭ የሚሰራ ሲሆን፣ ክንዋኔዎችዎ እና ምርጫዎችዎ በራስዎ መሳሪያ ላይ ብቻ ይቀመጣሉ።"
    override val usageTitle = "አጠቃቀም"
    override val usageTips = listOf(
        "ወደ ግራና ቀኝ በማንሸራተት ወራትን ይቀይሩ።",
        "ከላይ ያለውን ኢት / GC ቁልፍ በመጫን የቀን መቁጠሪያ ስርዓት ይቀይሩ።",
        "የወሩን ርዕስ ወይም 'ዛሬ' የሚለውን በመጫን ወደ ዛሬ ይመለሱ።",
        "ማንኛውንም ቀን አንድ ጊዜ በመጫን የኢትዮጵያና የግሪጎሪያን ካርድ ይመልከቱ።",
        "ማንኛውንም ቀን በረጅሙ በመጫን በቀጥታ የግል ክንዋኔ ይመዝግቡ።",
        "ከታች ያለውን 'በዓላትና ዕቅዶች' በመጫን የወሩን በዓላትና ዕቅዶች ይክፈቱ።"
    )
    override val licenseTitle = "ደንብና ሁኔታዎች"
    override val licenseHeading = "የአጠቃቀም ደንብና ግላዊነት"
    override val licenseBodyAmharic = "ይህ የሓራ ቀን መቁጠሪያ (Hara Calendar) መተግበሪያ ሙሉ በሙሉ ከመስመር ውጭ (Offline-First) የሚሰራ ሲሆን፣ የሚመዘግቧቸው የግል ክንዋኔዎችና የአስታዋሽ መረጃዎች በራስዎ ስልክ ውስጥ ብቻ ይቀመጣሉ።"
    override val licenseBodyEnglish = "All personal events, reminders, and preferences are stored strictly locally on your device. No personal calendar data is uploaded or shared externally."
    override val licenseAcceptCta = "እስማማለሁ / Accept & Continue"
    override val productivityTitle = "የግል ምርታማነት"
    override val productivitySubtitle = "ተግባራት (To-Do) እና ዕለታዊ ልማዶች"
    override val tabTodos = "የሚሠሩ ተግባራት"
    override val tabHabits = "የልማድ መከታተያ"
    override val dailyMomentumLabel = "የዛሬ ግስጋሴ"
    override val openTasksMetric = "ቀሪ ተግባራት"
    override val habitsDoneMetric = "የዛሬ ልማዶች"
    override val addTodoCta = "+ አዲስ ተግባር"
    override val addHabitCta = "+ አዲስ ልማድ"
    override val filterPending = "ያልተጠናቀቁ"
    override val filterCompleted = "የተጠናቀቁ"
    override val clearCompletedCta = "የተጠናቀቁትን አጽዳ"
    override val todoTitleLabel = "የተግባሩ ርዕስ *"
    override val todoNotesLabel = "ዝርዝር ማስታወሻ (አማራጭ)"
    override val priorityLabel = "ቅድሚያ"
    override val dueDateLabel = "የማጠናቀቂያ ቀን"
    override val dueNoneOption = "ቀን የለም"
    override val dueTodayOption = "ዛሬ"
    override val dueTomorrowOption = "ነገ"
    override val dueCustomOption = "ሌላ ቀን"
    override val overdueBadge = "ጊዜው አልፏል"
    override val dueTodayBadge = "ዛሬ"
    override val noTodosEmptyTitle = "ምንም ተግባር የለም"
    override val noTodosEmptySubtitle = "የዕለት ተግባራትን እና የጊዜ ገደቦችን በመጨመር ቀንዎን ያደራጁ።"
    override val newTodoTitle = "አዲስ ተግባር"
    override val editTodoTitle = "ተግባሩን ያስተካክሉ"
    override val msgTodoMissingTitle = "እባክዎ የተግባሩን ርዕስ ያስገቡ።"
    override val msgTodoSaved = "ተግባሩ ተቀምጧል።"
    override val msgTodoDeleted = "ተግባሩ ተሰርዟል።"
    override val habitNameLabel = "የልማዱ ስም *"
    override val habitCategoryLabel = "ምድብ"
    override val habitFrequencyLabel = "ድግግሞሽ"
    override val currentStreakLabel = "ተከታታይ"
    override val bestStreakLabel = "ከፍተኛው"
    override val thisWeekLabel = "በዚህ ሳምንት"
    override val last7DaysLabel = "ያለፉት 7 ቀናት"
    override val checkInTodayCta = "ዛሬን ምልክት አድርግ"
    override val checkedTodayCta = "ዛሬ ተከናውኗል ✓"
    override val streakDaysUnit = "ቀናት"
    override val streakWeeksUnit = "ሳምንታት"
    override val newHabitTitle = "አዲስ ልማድ"
    override val editHabitTitle = "ልማዱን ያስተካክሉ"
    override val noHabitsEmptyTitle = "ምንም ልማድ አልተመዘገበም"
    override val noHabitsEmptySubtitle = "ጥሩ ዕለታዊ ልማዶችን ይፍጠሩ እና ተከታታይ ውጤትዎን ይከታተሉ።"
    override val msgHabitMissingName = "እባክዎ የልማዱን ስም ያስገቡ።"
    override val msgHabitSaved = "ልማዱ ተቀምጧል።"
    override val msgHabitDeleted = "ልማዱ ተሰርዟል።"
    override val deleteTodoConfirmBody = "ይህ ተግባር በቋሚነት ይሰረዛል።"
    override val deleteHabitConfirmBody = "ይህ ልማድ እና የተከታታይነት መዝገቡ በቋሚነት ይሰረዛል።"
    override val plannerJournalTitle = "ዕለታዊ ዕቅድ እና ማስታወሻ"
    override val plannerJournalSubtitle = "የቀኑ የጊዜ ሰሌዳ እና የልብ ማስታወሻ"
    override val tabDailyPlanner = "ዕለታዊ ዕቅድ"
    override val tabJournal = "ማስታወሻ ደብተር"
    override val addBlockCta = "+ የጊዜ ዕቅድ"
    override val newBlockTitle = "አዲስ የዕለቱ ዕቅድ"
    override val editBlockTitle = "ዕቅዱን ያስተካክሉ"
    override val blockTitleLabel = "ርዕስ *"
    override val blockNotesLabel = "ዝርዝር (አማራጭ)"
    override val durationLabel = "የሚፈጀው ጊዜ"
    override val minutesUnit = "ደቂቃ"
    override val plannedBlocksMetric = "የዕለቱ ዕቅዶች"
    override val journalEntriesMetric = "ማስታወሻዎች"
    override val alsoOnThisDayHeader = "በዚህ ቀን ያሉ ሌሎች ጉዳዮች"
    override val noBlocksEmptyTitle = "ለዚህ ቀን የጊዜ ዕቅድ የለም"
    override val noBlocksEmptySubtitle = "በኢትዮጵያ 12-ሰዓት አቆጣጠር ቀንዎን በተደራጀ የጊዜ ገደብ ያቅዱ።"
    override val msgBlockMissingTitle = "እባክዎ የዕቅዱን ርዕስ ያስገቡ።"
    override val msgBlockSaved = "የጊዜ ዕቅዱ ተቀምጧል።"
    override val msgBlockDeleted = "የጊዜ ዕቅዱ ተሰርዟል።"
    override val deleteBlockConfirmBody = "ይህ የጊዜ ዕቅድ በቋሚነት ይሰረዛል።"
    override val journalMoodLabel = "የዛሬ ስሜትዎ"
    override val journalTitleLabel = "የዕለቱ ርዕስ"
    override val journalBodyLabel = "ሐሳቦችና የቀኑ ነጸብራቅ"
    override val journalGratitudeLabel = "የዕለቱ ምስጋና / ትኩረት"
    override val saveJournalCta = "ማስታወሻውን አስቀምጥ"
    override val clearJournalCta = "ማስታወሻ ሰርዝ"
    override val recentEntriesHeader = "የቀደሙ ማስታወሻዎች"
    override val searchJournalHint = "በማስታወሻዎች ውስጥ ይፈልጉ..."
    override val noJournalEntriesEmpty = "እስካሁን ምንም ማስታወሻ አልተጻፈም።"
    override val msgJournalMissingContent = "እባክዎ ርዕስ፣ ማስታወሻ ወይም ምስጋና ይጻፉ።"
    override val msgJournalSaved = "ማስታወሻው በተሳካ ሁኔታ ተቀምጧል።"
    override val msgJournalDeleted = "ማስታወሻው ተሰርዟል።"
    override val deleteJournalConfirmBody = "የዚህ ቀን ማስታወሻ በቋሚነት ይሰረዛል።"
    override val themePresetLabel = "የቀለም ስብስብ (Theme Presets)"
    override val customPrimaryLabel = "ዋና ቀለም (Primary)"
    override val customAccentLabel = "ማድመቂያ ቀለም (Accent)"
    override val customHexHint = "Hex (#143A6B)"
    override val themePreviewLabel = "የቀለም ቅምሻ"
    override val resetThemeColorsCta = "ወደ ነባሪ መልስ"
    override val smartEventTitle = "ፈጣን ጽሑፍ መመዝገቢያ (Smart Add)"
    override val smartEventHint = "ለምሳሌ: Remind me to call my brother next Friday at 3 PM"
    override val smartEventFillForm = "ወደ ቅጽ ሙላ"
    override val smartEventQuickSave = "ፈጣን አስቀምጥ"
    override val repeatLabel = "ድግግሞሽ"
    override val smartNoDateNotice = "ቀን አልተገኘም፤ ዛሬ ተወስዷል።"
    override val smartIssueInvalidDate = "ይህ ቀን የለም። እባክዎ ያስተካክሉ።"
    override val smartIssuePastDate = "ይህ ቀን ያለፈ ነው። እባክዎ ያስተካክሉ።"
    override val smartIssueUnclearDate = "ቀኑን መረዳት አልተቻለም። እባክዎ ቀን ያስገቡ።"
    override val smartIssueUnsupportedRepeat = "ይህ ድግግሞሽ አይደገፍም። በየቀኑ፣ በየሳምንቱ ወይም በየዓመቱ ይጠቀሙ።"
    override val smartPickDateHint = "ቀኑን በቅጹ ላይ ይምረጡ።"
    override val discardEventTitle = "ያልተቀመጠ ክንዋኔ ይጣል?"
    override val discardEventBody = "ያስገቡት መረጃ አልተቀመጠም።"
    override val discardEventConfirm = "ጣል"
    override val keepEditing = "ማስተካከል ቀጥል"
    override val eventImportanceLabel = "የክንዋኔው አስፈላጊነት"
    override val smartRecommendationTitle = "ብልህ የማስታወሻ ምክር"
    override val applyRecommendationCta = "ምክሩን ተጠቀም"
    override val reminderLeadTimesLabel = "የማስታወሻ ሰዓታት"
    override val tabWeeklyReview = "ሳምንታዊ ግምገማ"
    override val thisWeekTitle = "ይህ ሳምንት"
    override val lastWeekTitle = "ያለፈው ሳምንት"
    override val weekCompletionRateLabel = "የማጠናቀቂያ መጠን"
    override val completedTasksLabel = "የተጠናቀቁ"
    override val missedTasksLabel = "ያመለጡ"
    override val upcomingTasksLabel = "ቀሪ የሳምንቱ"
    override val completedOnTimeBadge = "በወቅቱ"
    override val completedLateBadge = "ዘግይቶ ተጠናቀቀ"
    override val priorityBreakdownLabel = "በቅድሚያ ደረጃ ትንተና"
    override val weeklyHabitsMetric = "የልማድ ምልክቶች"
    override val weeklyPlannerMetric = "የጊዜ ዕቅዶች"
    override val weeklyJournalMetric = "የማስታወሻ ቀናት"
    override val missedTasksSectionTitle = "ያልተጠናቀቁ / ያመለጡ ተግባራት"
    override val completedTasksSectionTitle = "በሳምንቱ የተጠናቀቁ ተግባራት"
    override val moveToTodayCta = "ወደ ዛሬ አዛውር"
    override val noMissedTasksBody = "በዚህ ሳምንት ምንም ያመለጠ ተግባር የለም!"
    override val noCompletedTasksBody = "በዚህ ሳምንት የተጠናቀቀ ተግባር የለም።"
    override val daysOverdueSuffix = "ቀናት አልፈዋል"
    override val tabDateNotes = "የቀን ማስታወሻዎች"
    override val attachNoteShort = "+ ማስታወሻ"
    override val addNoteTitle = "ለቀኑ ማስታወሻ አያይዝ"
    override val editNoteTitle = "ማስታወሻ አስተካክል"
    override val noteTitleLabel = "ርዕስ (አማራጭ)"
    override val noteContentLabel = "ማስታወሻ *"
    override val noteColorLabel = "የቀለም መለያ"
    override val pinNoteLabel = "ከላይ ይሰካ (Pin)"
    override val pinnedBadge = "የተሰካ"
    override val dateNotesEmptyTitle = "ለዚህ ቀን የተያያዘ ማስታወሻ የለም"
    override val dateNotesEmptyBody = "ሃሳቦችን፣ ዝርዝሮችን ወይም ማሳሰቢያዎችን ከማንኛውም ቀን ጋር ያያይዙ።"
    override val allNotesHeader = "ሁሉም የቀን ማስታወሻዎች"
    override val searchNotesHint = "በቀን ማስታወሻዎች ውስጥ ይፈልጉ..."
    override val noNotesSearchMatch = "ከፍለጋው ጋር የሚመሳሰል ማስታወሻ አልተገኘም።"
    override val msgNoteSaved = "የቀኑ ማስታወሻ ተቀምጧል።"
    override val msgNoteDeleted = "ማስታወሻው ተሰርዟል።"
    override val msgNoteMissingContent = "እባክዎ የማስታወሻ ጽሑፍ ያስገቡ።"
    override val deleteNoteConfirmBody = "ይህ ከቀኑ ጋር የተያያዘ ማስታወሻ በቋሚነት ይሰረዛል።"
    override val attachedNotesSectionTitle = "የተያያዙ ማስታወሻዎች"
    override val navBirthdays = "የልደት ቀናት (Birthdays)"
    override val birthdaysTitle = "የልደት ቀናት አስታዋሽ"
    override val birthdaysSubtitle = "የቤተሰብና የጓደኞች ልደት አይርሱ"
    override val addBirthdayCta = "+ አዲስ ልደት"
    override val editBirthdayTitle = "የልደት መረጃ አስተካክል"
    override val birthdayNameLabel = "ሙሉ ስም *"
    override val birthdayRelationLabel = "ዝምድና / ምድብ"
    override val birthdayCalendarTrackLabel = "የቀን መቁጠሪያ"
    override val birthdayDateSection = "የልደት ወር እና ቀን"
    override val birthdayBirthYearLabel = "የተወለዱበት ዓመት (አማራጭ)"
    override val birthdayNotesLabel = "የስጦታ ሃሳብ / ማስታወሻ (አማራጭ)"
    override val birthdayRemindMeLabel = "ማስታወሻ ይላክልኝ"
    override val birthdayReminderTimingLabel = "መቼ ያስታውስ?"
    override val birthdayTurningPrefix = "ዕድሜ:"
    override val birthdayYearsOldSuffix = "ዓመት"
    override val birthdayTodayBadge = "ዛሬ ነው! 🎂"
    override val birthdayTomorrowBadge = "ነገ ነው"
    override val birthdayDaysLeftSuffix = "ቀን ቀረው"
    override val birthdaySearchHint = "በስም ወይም በማስታወሻ ይፈልጉ..."
    override val birthdaysEmptyTitle = "ምንም የልደት ቀን አልተመዘገበም"
    override val birthdaysEmptySubtitle = "የምትወዷቸውን ሰዎች የልደት ቀን በኢትዮጵያ ወይም በግሪጎሪያን አቆጣጠር መዝግቡ።"
    override val birthdayNextUpcomingLabel = "ቀጣይ የልደት ቀን"
    override val birthdayTotalSavedMetric = "ጠቅላላ"
    override val birthdayThisMonthMetric = "በ30 ቀን ውስጥ"
    override val msgBirthdaySaved = "የልደት ቀን በተሳካ ሁኔታ ተቀምጧል።"
    override val msgBirthdayDeleted = "የልደት ቀን ተሰርዟል።"
    override val msgBirthdayMissingName = "እባክዎ ስም ያስገቡ።"
    override val deleteBirthdayConfirmBody = "ይህ የልደት መረጃ እና የተያያዘው ማስታወሻ በቋሚነት ይሰረዛል።"
    override val navAnniversaries = "የመታሰቢያ ቀናት (Anniversaries)"
    override val anniversariesTitle = "የመታሰቢያ ቀናት መከታተያ"
    override val anniversariesSubtitle = "የጋብቻ፣ የሥራ እና የታሪካዊ ቀናት መቁጠሪያ"
    override val addAnniversaryCta = "+ አዲስ መታሰቢያ"
    override val editAnniversaryTitle = "የመታሰቢያ ቀን አስተካክል"
    override val anniversaryTitleLabel = "የቀኑ ርዕስ *"
    override val anniversarySubtitleLabel = "ዝርዝር / ማስታወሻ (አማራጭ)"
    override val anniversaryCategoryLabel = "ምድብ"
    override val anniversaryDateSection = "ወር እና ቀን"
    override val anniversaryOriginYearLabel = "የተጀመረበት ዓመት (አማራጭ)"
    override val anniversaryRemindMeLabel = "ማስታወሻ ይላክልኝ"
    override val anniversaryDaysSinceSuffix = "ቀናት አልፈዋል"
    override val anniversaryTodayBadge = "ዛሬ ይከበራል! ✨"
    override val anniversaryMilestoneBadge = "ልዩ ምዕራፍ"
    override val anniversarySearchHint = "ታሪካዊ ወይም የመታሰቢያ ቀናትን ይፈልጉ..."
    override val anniversariesEmptyTitle = "ምንም የመታሰቢያ ቀን አልተመዘገበም"
    override val anniversariesEmptySubtitle = "የጋብቻ፣ የምረቃ፣ የሥራ ወይም ልዩ የቤተሰብ ቀናትን ይከታተሉ።"
    override val anniversaryNextUpcomingLabel = "ቀጣይ የመታሰቢያ ቀን"
    override val msgAnniversarySaved = "የመታሰቢያ ቀኑ በተሳካ ሁኔታ ተቀምጧል።"
    override val msgAnniversaryDeleted = "የመታሰቢያ ቀኑ ተሰርዟል።"
    override val msgAnniversaryMissingTitle = "እባክዎ ርዕስ ያስገቡ።"
    override val deleteAnniversaryConfirmBody = "ይህ የመታሰቢያ ቀን እና ማስታወሻው በቋሚነት ይሰረዛል።"
}

object EnglishStrings : AppStrings {
    override val appTitle = "Hara Calendar"
    override val appSubtitle = "ሓራ ካላንደር • Ethiopian Calendar"
    override val menuOpenDesc = "Open navigation menu"
    override val prevMonthDesc = "Previous month"
    override val nextMonthDesc = "Next month"
    override val ethiopianShort = "EC"
    override val gregorianShort = "GC"
    override val ethiopianCalendarName = "Ethiopian (EC)"
    override val gregorianCalendarName = "Gregorian (GC)"
    override val todayChip = "Today"
    override val holidaysAndPlans = "Holidays & Plans"
    override val addPlanCta = "+ New Plan"
    override val addEventShort = "New Event"
    override val close = "Close"
    override val ok = "OK"
    override val cancel = "Cancel"
    override val delete = "Delete"
    override val edit = "Edit"
    override val save = "Save Event"
    override val update = "Update Event"
    override val reset = "Reset"
    override val home = "Home"
    override val greetingMorning = "Good Morning • እንደምን አደሩ"
    override val greetingLateMorning = "Good Morning • እንደምን አረፈዱ"
    override val greetingDay = "Good Afternoon • እንደምን ዋሉ"
    override val greetingEvening = "Good Evening • እንደምን አመሹ"
    override val navHome = "Home (Month)"
    override val navYear = "Year Overview"
    override val navConverter = "Date Converter"
    override val navNationalDays = "National Holidays"
    override val navUserEvents = "Personal Events"
    override val navProductivity = "Tasks & Habits"
    override val navPlannerJournal = "Planner & Journal"
    override val navConnectSection = "Connect & Preferences"
    override val navShare = "Share App"
    override val navSettings = "Settings"
    override val navAbout = "About"
    override val navUsage = "How to Use"
    override val navLicense = "Terms & Privacy"
    override val noMonthHolidaysOrEvents = "No national holidays or personal plans recorded for this month."
    override val dayPopupEtBadge = "Ethiopian Date"
    override val dayPopupGcBadge = "Gregorian Date"
    override val tapToReturnToday = "Tap to return to today"
    override val homeProductivityCta = "Tasks & Habits"
    override val dayPopupTodosHeader = "Tasks Due"
    override val openDayPlannerCta = "Plan & Journal"
    override val yearOverviewTitle = "Year Overview"
    override val yearSuffixEc = "EC"
    override val yearSuffixGc = "GC"
    override val tapMonthHint = "Tap any month to jump to its grid"
    override val converterTitle = "Date Converter"
    override val converterSubtitle = "Ethiopian ↔ Gregorian & Age / Duration"
    override val ethiopianDateLabel = "Ethiopian Date (EC)"
    override val gregorianDateLabel = "Gregorian Date (GC)"
    override val monthLabel = "Month"
    override val dayLabel = "Day"
    override val yearLabel = "Year"
    override val durationFromToday = "Duration from Today"
    override val yearsUnit = "Years"
    override val monthsUnit = "Months"
    override val daysUnit = "Days"
    override val totalDaysLabel = "Total Days"
    override val resetToToday = "Reset to Today"
    override val quickDateLookupTitle = "Quick Date Lookup (dd/mm/yyyy)"
    override val enterDateLabel = "Enter date (dd/mm/yyyy)"
    override val enterDateHint = "e.g. 01/12/2026"
    override val lookupAction = "Lookup"
    override val dayDetailsTitle = "Day & Date Details"
    override val weekdayNameLabel = "Day of Week"
    override val seasonLabel = "Ethiopian Season"
    override val dayOfYearLabel = "Day of Year"
    override val leapYearBadge = "Leap Year (6 Pagume days)"
    override val normalYearBadge = "Standard Year (5 Pagume days)"
    override val pagumeDaysFormat = "Pagume: %d days"
    override val relativeTodayLabel = "Today"
    override val relativeFutureLabel = "In {days} days"
    override val relativePastLabel = "{days} days ago"
    override val holidaysOnDateLabel = "Holidays on this date"
    override val eventsOnDateLabel = "Personal events"
    override val errInvalidDateFormat = "Please enter date as dd/mm/yyyy (e.g. 01/12/2026)."
    override val errInvalidYearRange = "Year must be between {min} and {max}."
    override val errInvalidMonthRange = "Month must be between 1 and {max}."
    override val errInvalidDayRange = "Day must be between 1 and {max} for this month."
    override val nationalDaysTitle = "National Holidays"
    override val searchHolidaysHint = "Search holidays..."
    override val filterAll = "All"
    override val filterChristian = "Christian"
    override val filterIslamic = "Islamic"
    override val filterCivic = "Civic"
    override val noHolidaysMatch = "No holidays match your filter."
    override val eventsTitle = "Personal Events"
    override val tabNewEvent = "New Event"
    override val tabAllEvents = "All Events"
    override val eventNameLabel = "Event Title *"
    override val eventPlaceLabel = "Location / Place"
    override val eventDateSection = "Date (Ethiopian Calendar)"
    override val eventDateEcHint = "Gregorian equivalent"
    override val eventTimeSection = "Time (Ethiopian 12-Hour Clock)"
    override val hourLabel = "Hour"
    override val minuteLabel = "Min"
    override val periodLabel = "Period"
    override val notifyMeLabel = "Remind me"
    override val thisYearOnlyLabel = "This year only"
    override val selectedDayEventsHeader = "Events on selected day"
    override val noEventsEmptyTitle = "No personal events yet"
    override val noEventsEmptySubtitle = "Create an event or reminder in Ethiopian time to stay organized."
    override val searchEventsHint = "Search events or places..."
    override val deleteConfirmTitle = "Delete event?"
    override val deleteConfirmBody = "This will permanently remove the event and cancel its scheduled reminder."
    override val msgMissingName = "Please enter an event title."
    override val msgPastDate = "Selected date and time is already in the past."
    override val msgSaved = "Event saved successfully."
    override val msgUpdated = "Event updated successfully."
    override val msgDeleted = "Event deleted."
    override val recurringBadge = "Yearly"
    override val oneTimeBadge = "One-time"
    override val settingsTitle = "Settings"
    override val sectionAppearance = "Appearance"
    override val sectionCalendar = "Calendar & Numerals"
    override val sectionLanguage = "Language"
    override val sectionBehavior = "Interactions & Sound"
    override val themeModeLabel = "Color Theme"
    override val themeDark = "Abbay Night"
    override val themeLight = "Soft Ivory"
    override val themeSystem = "System"
    override val defaultCalendarLabel = "Primary Calendar"
    override val languageLabel = "App Language"
    override val languageAmharic = "አማርኛ"
    override val languageEnglish = "English"
    override val toggleGeezApp = "Use Ge'ez numerals in app"
    override val toggleGeezWidget = "Use Ge'ez numerals in widgets"
    override val toggleSound = "Enable drawer sound cue"
    override val toggleDayPopup = "Show dual-card popup on day tap"
    override val aboutTitle = "About Hara Calendar"
    override val aboutVersionSubtitle = "Version 1.0.0 • Offline-First (Android & iOS)"
    override val aboutFeaturesTitle = "Key Capabilities"
    override val aboutFeatures = listOf(
        "Dual 13-month Ethiopian & 12-month Gregorian calendar views",
        "Ge'ez (፩–፴) and Arabic numeral support",
        "12 Ethiopian National & Religious Holidays (Bahire Hasab & Hijri lunar)",
        "Bi-directional EC ↔ GC Date Converter & Duration calculator",
        "Local Personal Events & exact reminders using Ethiopian 12-hour clock",
        "Personal Productivity: To-Do lists & Habit Tracking anchored to EC/GC dates",
        "Daily Planner & Mood Journal integrated with holidays, events, and tasks",
        "Custom Ethiopian heritage themes & color builder, plus Monthly, Agenda & Countdown widgets"
    )
    override val aboutPrivacyTitle = "Offline-First Privacy"
    override val aboutPrivacyBody = "Hara Calendar works 100% offline. All personal events, reminders, and preferences stay exclusively on your device."
    override val usageTitle = "How to Use"
    override val usageTips = listOf(
        "Swipe left or right over the calendar grid to browse months.",
        "Use the EC / GC pill at the top to switch calendar systems anytime.",
        "Tap the month title or Today pill to jump back to today.",
        "Tap any day cell for the dual Ethiopian & Gregorian detail card.",
        "Long-press any day cell to quickly schedule an event for that date.",
        "Tap 'Holidays & Plans' at the bottom to inspect the month's schedule."
    )
    override val licenseTitle = "Terms & Privacy"
    override val licenseHeading = "Terms of Use & Local Privacy"
    override val licenseBodyAmharic = "ይህ የሓራ ቀን መቁጠሪያ (Hara Calendar) መተግበሪያ ሙሉ በሙሉ ከመስመር ውጭ (Offline-First) የሚሰራ ሲሆን፣ የሚመዘግቧቸው የግል ክንዋኔዎችና የአስታዋሽ መረጃዎች በራስዎ ስልክ ውስጥ ብቻ ይቀመጣሉ።"
    override val licenseBodyEnglish = "All personal events, reminders, and preferences are stored strictly locally on your device. No personal calendar data is uploaded or shared externally."
    override val licenseAcceptCta = "Accept & Continue / እስማማለሁ"
    override val productivityTitle = "Personal Productivity"
    override val productivitySubtitle = "To-Do Lists & Daily Habit Tracker"
    override val tabTodos = "To-Do List"
    override val tabHabits = "Habit Tracker"
    override val dailyMomentumLabel = "Today's Momentum"
    override val openTasksMetric = "Open Tasks"
    override val habitsDoneMetric = "Habits Done"
    override val addTodoCta = "+ New Task"
    override val addHabitCta = "+ New Habit"
    override val filterPending = "Pending"
    override val filterCompleted = "Completed"
    override val clearCompletedCta = "Clear Completed"
    override val todoTitleLabel = "Task Title *"
    override val todoNotesLabel = "Notes (optional)"
    override val priorityLabel = "Priority"
    override val dueDateLabel = "Due Date"
    override val dueNoneOption = "No due date"
    override val dueTodayOption = "Today"
    override val dueTomorrowOption = "Tomorrow"
    override val dueCustomOption = "Pick Date"
    override val overdueBadge = "Overdue"
    override val dueTodayBadge = "Today"
    override val noTodosEmptyTitle = "No tasks yet"
    override val noTodosEmptySubtitle = "Add to-do items with Ethiopian or Gregorian due dates to stay on top of your day."
    override val newTodoTitle = "New Task"
    override val editTodoTitle = "Edit Task"
    override val msgTodoMissingTitle = "Please enter a task title."
    override val msgTodoSaved = "Task saved."
    override val msgTodoDeleted = "Task deleted."
    override val habitNameLabel = "Habit Name *"
    override val habitCategoryLabel = "Category"
    override val habitFrequencyLabel = "Goal Frequency"
    override val currentStreakLabel = "Current"
    override val bestStreakLabel = "Best"
    override val thisWeekLabel = "This week"
    override val last7DaysLabel = "Last 7 Days"
    override val checkInTodayCta = "Check in Today"
    override val checkedTodayCta = "Done Today ✓"
    override val streakDaysUnit = "days"
    override val streakWeeksUnit = "weeks"
    override val newHabitTitle = "New Habit"
    override val editHabitTitle = "Edit Habit"
    override val noHabitsEmptyTitle = "No habits tracked yet"
    override val noHabitsEmptySubtitle = "Build consistent daily and weekly routines anchored to your Ethiopian calendar."
    override val msgHabitMissingName = "Please enter a habit name."
    override val msgHabitSaved = "Habit saved."
    override val msgHabitDeleted = "Habit deleted."
    override val deleteTodoConfirmBody = "This task will be permanently deleted."
    override val deleteHabitConfirmBody = "This habit and its check-in streak history will be permanently deleted."
    override val plannerJournalTitle = "Planner & Journal"
    override val plannerJournalSubtitle = "Daily Time-Blocking & Personal Reflections"
    override val tabDailyPlanner = "Daily Planner"
    override val tabJournal = "Journal"
    override val addBlockCta = "+ Time Block"
    override val newBlockTitle = "New Planner Block"
    override val editBlockTitle = "Edit Planner Block"
    override val blockTitleLabel = "Block Title *"
    override val blockNotesLabel = "Notes / Details (optional)"
    override val durationLabel = "Duration"
    override val minutesUnit = "min"
    override val plannedBlocksMetric = "Day Blocks"
    override val journalEntriesMetric = "Entries"
    override val alsoOnThisDayHeader = "Also On This Day"
    override val noBlocksEmptyTitle = "No time blocks planned"
    override val noBlocksEmptySubtitle = "Structure this day using Ethiopian 12-hour time blocks alongside your calendar events."
    override val msgBlockMissingTitle = "Please enter a title for the block."
    override val msgBlockSaved = "Planner block saved."
    override val msgBlockDeleted = "Planner block removed."
    override val deleteBlockConfirmBody = "This planned time block will be permanently deleted."
    override val journalMoodLabel = "How are you feeling?"
    override val journalTitleLabel = "Headline / Theme"
    override val journalBodyLabel = "Thoughts & Daily Reflection"
    override val journalGratitudeLabel = "Gratitude / Highlight"
    override val saveJournalCta = "Save Entry"
    override val clearJournalCta = "Delete Entry"
    override val recentEntriesHeader = "Recent Journal Entries"
    override val searchJournalHint = "Search journal entries..."
    override val noJournalEntriesEmpty = "No journal entries written yet."
    override val msgJournalMissingContent = "Write a headline, reflection, or gratitude note before saving."
    override val msgJournalSaved = "Journal entry saved."
    override val msgJournalDeleted = "Journal entry deleted."
    override val deleteJournalConfirmBody = "This day's journal entry will be permanently deleted."
    override val themePresetLabel = "Theme Style & Custom Colors"
    override val customPrimaryLabel = "Primary Color"
    override val customAccentLabel = "Accent Color"
    override val customHexHint = "Hex (#143A6B)"
    override val themePreviewLabel = "Live Theme Preview"
    override val resetThemeColorsCta = "Reset to Default"
    override val smartEventTitle = "Smart Event Input (Natural Language)"
    override val smartEventHint = "e.g. Remind me to call my brother next Friday at 3 PM"
    override val smartEventFillForm = "Fill Form"
    override val smartEventQuickSave = "Quick Save"
    override val repeatLabel = "Repeat"
    override val smartNoDateNotice = "No date found — using today."
    override val smartIssueInvalidDate = "That date does not exist. Please correct it."
    override val smartIssuePastDate = "That date is in the past. Please correct it."
    override val smartIssueUnclearDate = "Could not work out the date. Please write a date."
    override val smartIssueUnsupportedRepeat = "This repetition is not supported. Use daily, weekly or yearly."
    override val smartPickDateHint = "Choose the date in the form."
    override val discardEventTitle = "Discard unsaved event?"
    override val discardEventBody = "What you entered has not been saved."
    override val discardEventConfirm = "Discard"
    override val keepEditing = "Keep editing"
    override val eventImportanceLabel = "Event Importance"
    override val smartRecommendationTitle = "Smart Reminder Suggestion"
    override val applyRecommendationCta = "Apply"
    override val reminderLeadTimesLabel = "Alert Schedule"
    override val tabWeeklyReview = "Weekly Review"
    override val thisWeekTitle = "This Week"
    override val lastWeekTitle = "Last Week"
    override val weekCompletionRateLabel = "Completion Rate"
    override val completedTasksLabel = "Completed"
    override val missedTasksLabel = "Missed"
    override val upcomingTasksLabel = "Still Due"
    override val completedOnTimeBadge = "On time"
    override val completedLateBadge = "Completed late"
    override val priorityBreakdownLabel = "Breakdown by Priority"
    override val weeklyHabitsMetric = "Habit Check-ins"
    override val weeklyPlannerMetric = "Focus Blocks"
    override val weeklyJournalMetric = "Journal Days"
    override val missedTasksSectionTitle = "Missed Tasks"
    override val completedTasksSectionTitle = "Completed Tasks"
    override val moveToTodayCta = "Move to Today"
    override val noMissedTasksBody = "Zero missed tasks for this week!"
    override val noCompletedTasksBody = "No tasks completed in this week yet."
    override val daysOverdueSuffix = "d overdue"
    override val tabDateNotes = "Notes"
    override val attachNoteShort = "Add Note"
    override val addNoteTitle = "Attach Note to Date"
    override val editNoteTitle = "Edit Date Note"
    override val noteTitleLabel = "Title (Optional)"
    override val noteContentLabel = "Note Content *"
    override val noteColorLabel = "Color Tag"
    override val pinNoteLabel = "Pin note"
    override val pinnedBadge = "Pinned"
    override val dateNotesEmptyTitle = "No notes attached to this date"
    override val dateNotesEmptyBody = "Keep quick ideas, reminders, or context pinned directly to any date."
    override val allNotesHeader = "All Date Notes"
    override val searchNotesHint = "Search all date notes..."
    override val noNotesSearchMatch = "No notes match your search."
    override val msgNoteSaved = "Date note saved."
    override val msgNoteDeleted = "Date note deleted."
    override val msgNoteMissingContent = "Please write some note content before saving."
    override val deleteNoteConfirmBody = "This attached date note will be permanently deleted."
    override val attachedNotesSectionTitle = "Attached Notes"
    override val navBirthdays = "Birthdays"
    override val birthdaysTitle = "Birthday Manager"
    override val birthdaysSubtitle = "Never miss birthdays across EC & GC"
    override val addBirthdayCta = "+ Add Birthday"
    override val editBirthdayTitle = "Edit Birthday"
    override val birthdayNameLabel = "Person's Name *"
    override val birthdayRelationLabel = "Relationship"
    override val birthdayCalendarTrackLabel = "Celebrate by Calendar"
    override val birthdayDateSection = "Birth Month & Day"
    override val birthdayBirthYearLabel = "Birth Year (Optional)"
    override val birthdayNotesLabel = "Gift Idea or Wish Note (Optional)"
    override val birthdayRemindMeLabel = "Send birthday reminder"
    override val birthdayReminderTimingLabel = "Remind me"
    override val birthdayTurningPrefix = "Turns"
    override val birthdayYearsOldSuffix = "yrs"
    override val birthdayTodayBadge = "Today! 🎂"
    override val birthdayTomorrowBadge = "Tomorrow"
    override val birthdayDaysLeftSuffix = "d left"
    override val birthdaySearchHint = "Search birthdays or gift ideas..."
    override val birthdaysEmptyTitle = "No birthdays saved yet"
    override val birthdaysEmptySubtitle = "Add birthdays in Ethiopian or Gregorian calendar with age tracking and reminders."
    override val birthdayNextUpcomingLabel = "Next Celebration"
    override val birthdayTotalSavedMetric = "Saved"
    override val birthdayThisMonthMetric = "Within 30d"
    override val msgBirthdaySaved = "Birthday saved."
    override val msgBirthdayDeleted = "Birthday deleted."
    override val msgBirthdayMissingName = "Please enter the person's name."
    override val deleteBirthdayConfirmBody = "This birthday and its scheduled reminders will be permanently deleted."
    override val navAnniversaries = "Anniversaries"
    override val anniversariesTitle = "Anniversary Tracker"
    override val anniversariesSubtitle = "Milestones & important recurring dates"
    override val addAnniversaryCta = "+ Add Milestone"
    override val editAnniversaryTitle = "Edit Anniversary"
    override val anniversaryTitleLabel = "Milestone Title *"
    override val anniversarySubtitleLabel = "Notes or Plans (Optional)"
    override val anniversaryCategoryLabel = "Category"
    override val anniversaryDateSection = "Month & Day"
    override val anniversaryOriginYearLabel = "Starting Year (Optional)"
    override val anniversaryRemindMeLabel = "Send anniversary reminder"
    override val anniversaryDaysSinceSuffix = "days elapsed"
    override val anniversaryTodayBadge = "Today! ✨"
    override val anniversaryMilestoneBadge = "Milestone"
    override val anniversarySearchHint = "Search anniversaries or milestones..."
    override val anniversariesEmptyTitle = "No anniversaries tracked yet"
    override val anniversariesEmptySubtitle = "Track weddings, graduations, work milestones, and important annual dates."
    override val anniversaryNextUpcomingLabel = "Next Anniversary"
    override val msgAnniversarySaved = "Anniversary saved."
    override val msgAnniversaryDeleted = "Anniversary deleted."
    override val msgAnniversaryMissingTitle = "Please enter a milestone title."
    override val deleteAnniversaryConfirmBody = "This anniversary and its reminders will be permanently deleted."
}

object HaraLocalization {
    fun forLanguage(language: AppLanguage): AppStrings = when (language) {
        AppLanguage.AMHARIC -> AmharicStrings
        AppLanguage.ENGLISH -> EnglishStrings
    }
}

val LocalHaraStrings = staticCompositionLocalOf<AppStrings> { AmharicStrings }

object HaraStrings {
    val current: AppStrings
        @Composable
        @ReadOnlyComposable
        get() = LocalHaraStrings.current
}
