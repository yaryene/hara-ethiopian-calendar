# 01 — Architecture & Tech Stack

## 1. Application Entry & Package Structure

- **Application class**: `e_lexicon_tech_solution.habesha_calendar.CalendarApplication`
- **Launcher Activity**: `SplashActivity` → checks EULA (`com.habeshabreweries.calendar.USER_READ_AGREED_LICENSE`) and launches `HomeActivity`.
- **Primary UI Packages**:
  - `e_lexicon_tech_solution.habesha_calendar.*` — Core user-facing activities (`HomeActivity`, `YearActivity`, `ConvertorActivity`, `NationalDaysActivity`, `NationalDayDetailsActivity`, `UserEventsActivity`, `MyPreferenceActivity`, `UserFeedbackActivity`, `AboutActivity`, `LicenseActivity`).
  - `e_lexicon_tech_solution.habesha_calendar.UserActivity.*` — Branded content hub (`ClientMenuActivity`, `IconicArticleClientActivity`, `HabeshaEventClientActivity`, `GreetingClientActivity`, `NotificationClientActivity`).
  - `e_lexicon_tech_solution.habesha_calendar.AdminActivities.*` — Bundled CMS/Admin utilities (`EndUserLicenseAdminActivity`, plus admin layouts `activity_admin_*.xml`).
  - `e_lexicon_tech_solution.habesha_calendar.Classes.*` — Domain engine (`CalendarCore`, `Common`, `Utility`, `AlarmManagement`, `Month`, `NationalDaysInMonth`, `UserEvent`, `AppActivation`).
  - `e_lexicon_tech_solution.habesha_calendar.Entities.*` & `Models.*` — SQLite ORM/DAOs (`HabeshaDb` + `*Data` / `*Cloud` / `*Model`).
  - `e_lexicon_tech_solution.habesha_calendar.Adapters.*` — `GridView` / `ListView` / `RecyclerView` adapters (`MonthAdapter`, `YearAdapter`, `NationalDaysAdapter`, `UserEventAdapter`, `SlideUpAdapter`).
  - `e_lexicon_tech_solution.habesha_calendar.Widgets.*` — 3 home screen widgets (`WidgetSmallProvider`, `WidgetProvider`, `WidgetLargeProvider` + `WidgetLargeService` / `WidgetLargeListAdapter`).
  - `e_lexicon_tech_solution.habesha_calendar.RemoteReceivers.*` — `AlarmReceiver`, `BootReceiver`, `ShutdownReceiver`.

---

## 2. Manifest Components & Permissions

### Permissions (`AndroidManifest.xml`)
| Permission | Purpose |
|---|---|
| `RECEIVE_BOOT_COMPLETED` | Re-register pending event alarms after device reboot (`BootReceiver`). |
| `SET_ALARM` / `WAKE_LOCK` | Schedule exact local event reminder alarms (`AlarmManager.setExactAndAllowWhileIdle` on API 23+, `setExact` on API 19+). |
| `VIBRATE` | Haptic alert on notification trigger. |
| `INTERNET` / `ACCESS_NETWORK_STATE` | Firebase Firestore sync, feedback submission, remote image/article updates, Tag Manager, Crashlytics. |
| `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` | Cache/save downloaded month hero images or article media via Picasso. |
| `com.google.android.c2dm.permission.RECEIVE` | Firebase Cloud Messaging / Instance ID push support. |

### Third-Party Libraries & Services (from APK metadata & properties)
- **Android Support Library (`android.support.v4` / `v7` / `design`)** — `DrawerLayout`, `NavigationView`, `AppCompatActivity`, `CardView`.
- **Firebase Suite**: `firebase-auth`, `firebase-ui-auth`, `firebase-firestore`, `firebase-storage`, `firebase-analytics`, `firebase-iid`, Crashlytics (`assets/crashlytics-build.properties`).
- **Google Play Services**: `play-services-auth`, `play-services-tagmanager`, `play-services-measurement`.
- **Facebook SDK**: `FacebookActivity`, `CustomTabActivity` (`facebook_app_id = 2141913815902212`).
- **Picasso**: `com.squareup.picasso.Picasso` for image caching (`Utility.cacheImageViaPicasso`).

---

## 3. Local SQLite Database (`HabeshaDb`)

- **Database Name**: `USER_EVENT_DATABASE`
- **Version**: `2` (`SQLiteOpenHelper`)
- **Offline-First & CMS Sync**: Personal events live strictly locally in `USER_EVENT_TABLE`, while cloud-synced tables store Habesha Brewery content (articles, events, holiday greetings, custom holiday descriptions, monthly artwork URLs, notifications, feedback, and EULA updates).

### Tables DDL (Extracted from `HabeshaDb.createTablesIfNotExist`)

#### 1. `USER_EVENT_TABLE` (Local Personal Plans & Reminders)
```sql
CREATE TABLE IF NOT EXISTS USER_EVENT_TABLE(
  id INTEGER PRIMARY KEY,
  name TEXT,
  place TEXT,
  year INTEGER,
  month INTEGER,
  day INTEGER,
  hour INTEGER,
  minute INTEGER,
  magnitude INTEGER,             -- 0=ጠዋት (Morning), 1=ቀን (Day), 2=ምሽት (Evening), 3=ሌሊት (Midnight)
  notifyme INTEGER,              -- 1=alarm enabled, 0=disabled
  notify_this_year_only INTEGER, -- 1=one-time for planned year, 0=recurring annually
  notified INTEGER,              -- 0=pending, 1=already triggered
  url TEXT
);
```

#### 2. `IMAGE_RESOURCES_TABLE` (Dynamic Monthly Hero Images)
```sql
CREATE TABLE IF NOT EXISTS IMAGE_RESOURCES_TABLE(
  id INTEGER PRIMARY KEY,
  thm TEXT, dsc TEXT, rp TEXT,
  msUrl TEXT, tkUrl TEXT, hdUrl TEXT, thUrl TEXT, trUrl TEXT, ykUrl TEXT,
  mgUrl TEXT, mzUrl TEXT, gnUrl TEXT, snUrl TEXT, hmUrl TEXT, nhUrl TEXT, pgUrl TEXT,
  cb TEXT, cImei TEXT, cd DATE, ub TEXT, uImei TEXT, ud DATE,
  ab TEXT, aImei TEXT, ad DATE, db TEXT, dImei TEXT, dd DATE,
  st INTEGER, ntfy INTEGER
);
```
*(Columns `msUrl..pgUrl` correspond to the 13 Ethiopian months: Meskerem, Tikimt, Hidar, Tahsas, Tir, Yekatit, Megabit, Miazia, Ginbot, Sene, Hamle, Nehase, Pagume.)*

#### 3. `HABESHA_EVENTS_TABLE` & 4. `ICONIC_ARTICLES_TABLE`
```sql
CREATE TABLE IF NOT EXISTS HABESHA_EVENTS_TABLE(
  id INTEGER PRIMARY KEY, thm TEXT, pl TEXT, evd DATE,
  iUrl TEXT, vUrl TEXT, wUrl TEXT, dtl TEXT, frD DATE, toD DATE,
  cb TEXT, cImei TEXT, cd DATE, ub TEXT, uImei TEXT, ud DATE,
  ab TEXT, aImei TEXT, ad DATE, db TEXT, dImei TEXT, dd DATE,
  st INTEGER, ntfy INTEGER
);
-- ICONIC_ARTICLES_TABLE has identical schema
```

#### 5. `HOLIDAY_GREETING_TABLE`
```sql
CREATE TABLE IF NOT EXISTS HOLIDAY_GREETING_TABLE(
  id INTEGER PRIMARY KEY, hd TEXT, grt TEXT, iUrl TEXT, frD DATE, toD DATE,
  cb TEXT, cImei TEXT, cd DATE, ub TEXT, uImei TEXT, ud DATE,
  ab TEXT, aImei TEXT, ad DATE, db TEXT, dImei TEXT, dd DATE,
  st INTEGER, ntfy INTEGER
);
```

#### 6. `HOLIDAY_CONTENT_MANAGEMENT_TABLE`
```sql
CREATE TABLE IF NOT EXISTS HOLIDAY_CONTENT_MANAGEMENT_TABLE(
  id INTEGER PRIMARY KEY, ref TEXT, dsc TEXT,
  tNyr TEXT, iNyr TEXT, tMes TEXT, iMes TEXT, tGen TEXT, iGen TEXT,
  tTim TEXT, iTim TEXT, tSik TEXT, iSik TEXT, tFas TEXT, iFas TEXT,
  tAdw TEXT, iAdw TEXT, tArb TEXT, iArb TEXT, tLab TEXT, iLab TEXT,
  tGin TEXT, iGin TEXT, tFit TEXT, iFit TEXT, tMew TEXT, iMew TEXT,
  tAdh TEXT, iAdh TEXT,
  cb TEXT, cImei TEXT, cd DATE, ub TEXT, uImei TEXT, ud DATE,
  ab TEXT, aImei TEXT, ad DATE, db TEXT, dImei TEXT, dd DATE,
  st INTEGER, ntfy INTEGER
);
```

#### 7. `SIMPLE_NOTIFICATIONS_TABLE`
```sql
CREATE TABLE IF NOT EXISTS SIMPLE_NOTIFICATIONS_TABLE(
  id INTEGER PRIMARY KEY, ti TEXT, ct TEXT, iUrl TEXT, frD DATE, toD DATE, nio INTEGER,
  cb TEXT, cImei TEXT, cd DATE, ub TEXT, uImei TEXT, ud DATE,
  ab TEXT, aImei TEXT, ad DATE, db TEXT, dImei TEXT, dd DATE,
  st INTEGER, ntfy INTEGER
);
```

#### 8. `USERS_FEEDBACK_TABLE`
```sql
CREATE TABLE IF NOT EXISTS USERS_FEEDBACK_TABLE(
  id INTEGER PRIMARY KEY, nm TEXT, sx INTEGER, ag INTEGER, ph TEXT, em TEXT,
  fe DATE, fd DATE, rt INTEGER, rd DATE, rb TEXT, rbImei TEXT, rc TEXT, st INTEGER
);
```

#### 9. `TERMS_OF_SERVICE_TABLE`
```sql
CREATE TABLE IF NOT EXISTS TERMS_OF_SERVICE_TABLE(
  id INTEGER PRIMARY KEY, ref TEXT, dsc TEXT, trm TEXT, wUrl TEXT,
  cb TEXT, cImei TEXT, cd DATE, ub TEXT, uImei TEXT, ud DATE,
  ab TEXT, aImei TEXT, ad DATE, db TEXT, dImei TEXT, dd DATE,
  st INTEGER, ntfy INTEGER
);
```

---

## 4. Background Alarms & Battery-Saver Resilience

1. **Exact Alarm Scheduling (`AlarmManagement.setAlarm`)**:
   - Converts Ethiopian event date `(eDay, eMonth, eYear)` to Gregorian via `CalendarCore.ECtoGC_Converter`.
   - Converts Ethiopian time `(eMagnitude, eHoure)` to 24-hour via `Utility.get24HourFormat`.
   - Builds `PendingIntent.getBroadcast` targeting `AlarmReceiver` with extras `NotificationId`, `Title` (`"የሐበሻ ቀን ማስታወሻ"`), `Message` (`eName`), and `RedirectPage`.
   - Uses `setExactAndAllowWhileIdle` (API ≥ 23), `setExact` (API ≥ 19), or `set`.
2. **Reboot Recovery (`BootReceiver`)**:
   - Listens to `android.intent.action.BOOT_COMPLETED` and calls `AlarmManagement.reSetNoneTriggeredNotifications(context)`.
3. **Widget Heartbeat Recovery**:
   - All 3 `appwidget-provider` XMLs (`widget_small_info.xml`, `widget_info.xml`, `widget_large_info.xml`) specify `updatePeriodMillis="300000"` (and the in-app Help notes ~30-minute OS-throttled ticks), which re-registers pending reminders that OEM battery savers may have cleared.
