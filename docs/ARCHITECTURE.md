# معماری پروژه

## وضعیت فعلی (As-Is)

ساختار فعلی یک اپ اندرویدی سبک با رابط HTML/JavaScript در WebView است.

| لایه | اجزای مشاهده‌شده | مسئولیت |
|---|---|---|
| رابط | `app/src/main/assets/index.html` | رابط کاربری و منطق اصلی سمت وب |
| منطق خالص | `mt.js`، `dashboard.js`، `planner.js`، `sleep.js`، `habits.js`، `workouts.js`، `workout-store.js`، `workout-ui.js`، `backup.js` | پارسر MT5، داشبورد، برنامه‌ریز، خواب و عادت‌ها |
| پوسته اندروید | `MainActivity.java` | WebView، مجوزها، پل Native و انتخاب/ذخیره فایل |
| اعلان MT5 | `MtListener.java` | فیلتر اعلان‌های MT5 و نگهداری صف محلی |
| یادآورها | `Alarms.java`، `Notes.java` | یادآورهای هفتگی و یک‌باره، حذف پس از اجرا و جلوگیری از اعلان تکراری |
| تست‌ها | `tests/mt.js`، `tests/dashboard.js`، `tests/planner.js`، `tests/sleep.js`، `tests/habits.js`، `tests/workouts.js`، `tests/workout-ui.js`، `tests/workout-store.js`، `tests/backup.js`، `tests/static-assets.js` | تست پارسر، داشبورد، برنامه‌ریز، خواب، عادت‌ها و ورزش |
| ساخت | Gradle و GitHub Actions | ساخت APK و اجرای CI |

### جریان اعلان MT5

1. کاربر مجوز Notification Listener را در اندروید فعال می‌کند.
2. `MtListener` اعلان‌های بسته‌های MetaTrader را بررسی می‌کند.
3. فقط متن‌هایی که با الگوی معاملاتی شناخته‌شده مطابقت دارند وارد صف محلی می‌شوند.
4. صف در SharedPreferences نگهداری می‌شود و حداکثر ۵۰۰ رویداد اخیر حفظ می‌شود.
5. رابط برنامه داده صف را از پل Native دریافت می‌کند.
6. `mt.js` متن رویدادها را پردازش می‌کند و اطلاعات قابل استخراج را برای ژورنال آماده می‌سازد.

### جریان یادآورها

رابط، برنامه یادآورها را از طریق پل Native ثبت می‌کند. `Alarms` زمان‌بندی را با منطقه زمانی `Asia/Tehran` انجام می‌دهد و در زمان مقرر اعلان اندروید را نمایش می‌دهد. رفتار مجوز آلارم دقیق و محدودیت‌های نسخه‌های مختلف اندروید باید در فاز سخت‌سازی روی دستگاه واقعی آزموده شود.

### پل Native

کلاس `MainActivity` یک شیء JavaScript با نام `Native` در اختیار WebView قرار می‌دهد. متدهای این پل شامل خواندن صف اعلان، بررسی/بازکردن تنظیمات Notification Listener، درخواست اعلان، تنظیم آلارم، نمایش اعلان و ذخیره فایل است.

این پل مرز امنیتی مهمی است؛ ورودی‌های JavaScript باید اعتبارسنجی شوند و هیچ صفحه یا محتوای غیرقابل اعتماد نباید به محیط دارای پل Native بارگذاری شود.

## معماری هدف (To-Be)

معماری هدف باید تا حد امکان ساده و قابل نگهداری بماند:

- **Presentation:** صفحات و اجزای UI با ساختار ماژولار و سیستم طراحی مشترک.
- **Application logic:** منطق برنامه‌ریزی روز، عادت‌ها، وظایف، ژورنال و گزارش‌ها.
- **Domain models:** مدل‌های مستقل برای فعالیت، یادآور، معامله، رویداد و هزینه.
- **Persistence:** لایه ذخیره‌سازی با قرارداد روشن، مهاجرت داده و پشتیبان‌گیری.
- **Android adapter:** پل محدود و مستند برای اعلان، آلارم، فایل و قابلیت‌های سیستم.
- **Import/Export:** قالب‌های قابل نسخه‌بندی برای پشتیبان و خروجی داده.

## راهبرد تکامل

- بازنویسی یک‌باره `index.html` انجام نشود.
- پیش از شکستن فایل بزرگ رابط، رفتار و وابستگی هر بخش نقشه‌برداری شود.
- منبع اصلی کد وب باید یکتا باشد؛ از نگهداری دو نسخه دستی و واگرا از `index.html` یا `mt.js` جلوگیری شود.
- هر استخراج ماژول با تست یا آزمون رگرسیون همراه باشد.
- ذخیره‌سازی فعلی بدون برنامه مهاجرت تغییر نکند.
- API پل Native نسخه‌بندی یا دست‌کم مستند شود.
- اتصال MT5 در محدوده خواندن اعلان و ثبت داده باقی بماند.

## ریسک‌های معماری

- منطق و رابط در فایل HTML بزرگ درهم‌تنیده‌اند.
- پل JavaScript/Java به‌دلیل دسترسی Native حساس است.
- اعلان‌های MT5 ممکن است ناقص، تکراری یا وابسته به قالب بروکر باشند.
- محدودیت‌های باتری و مجوزهای اندروید می‌توانند تحویل اعلان و آلارم را مختل کنند.
- تغییر ساختار ذخیره‌سازی می‌تواند داده‌های کاربر را از بین ببرد.

## تست‌های ضروری

- تست واحد پارسر و سناریوهای مرزی.
- تست ذخیره و بازیابی داده.
- تست صف اعلان، رویداد تکراری و رویداد ناقص.
- تست آلارم در منطقه زمانی ایران، تغییر زمان و راه‌اندازی مجدد.
- تست پل Native فقط با ورودی‌های معتبر و مسیرهای مجاز.
- تست UI در اندازه‌های مختلف صفحه و راست‌چین.


## معماری CI و انتشار

- JavaScript CI و Android Debug Build روی Pull Request و Push به main اجرا می‌شوند؛ Debug به کلید امضا وابسته نیست.
- Workflow انتشار Production امضاشده فقط با اجرای دستی و GitHub Actions Secrets فعال می‌شود.
- Workflow انتشار فاز، با Push به شاخه‌ای به قالب `release/phase-N-vX.Y.Z-preview.N`، تست‌های کامل را اجرا می‌کند و APK نسخه‌بندی‌شده Debug را به‌صورت GitHub Prerelease منتشر می‌کند. دو اجرای موفق: `v0.26.0-preview.1` (run `47574052781`) و `v0.26.0-preview.2` (run `47575354843`).
- هر انتشار به Commit مشخص، Run ID و SHA-256 متصل است؛ Tag منتشرشده قابل بازنویسی نیست.
- Skill مشترک ایجنت‌ها در `.github/skills/github-project-phase-delivery/SKILL.md` قرار دارد؛ Plan زنده همچنان مرجع وضعیت تسک‌هاست.


## CI/CD و تحویل فاز

- JavaScript workflow تست‌های Node، بررسی ساختار assetها و actionlint را اجرا می‌کند.
- Android Debug workflow APK بدون نیاز به کلید امضا می‌سازد.
- CodeQL زبان‌های Java/Kotlin و JavaScript/TypeScript را تحلیل می‌کند.
- انتشار Preview از شاخه نسخه‌بندی‌شده، APK Debug را همراه SHA-256 به GitHub Prerelease متصل می‌کند؛ Production Release امضاشده فقط دستی و با Secrets امن است.
- وضعیت فازها و قواعد تحویل در `docs/PLAN.md` و رفتار مشترک ایجنت‌ها در `.github/skills/github-project-phase-delivery/SKILL.md` نگهداری می‌شوند.

## Static and security validation

- `tests/static-assets.js` checks basic HTML document structure, tag balance, duplicate IDs and CSS block balance for the WebView entry asset.
- `actionlint` validates every GitHub Actions YAML workflow as part of JavaScript CI.
- CodeQL analyzes Java/Kotlin and JavaScript/TypeScript. Java analysis uses an explicit Gradle build because no Gradle wrapper is committed.
- GitHub Dependency Review is unavailable while repository Dependency Graph is disabled/unsupported; this is a documented constraint, not a green dependency scan.


## جریان Backup/Restore و داده ورزش

- `web/backup.js` منطق خالص نسخه‌بندی Backup، allowlist و اعتبارسنجی فایل واردشده را نگهداری می‌کند؛ Android از mirror همگام‌شده استفاده می‌کند.
- داده ورزش شامل `exercises`، `workoutPlans`، `workoutSessions` و `workoutSchemaVersion` در Backup مجاز است؛ journalهای داخلی Export نمی‌شوند.
- فایل واردشده پیش از هر نوشتن اعتبارسنجی می‌شود. Backup قدیمی فاقد Storeهای ورزش نباید داده فعلی ورزش را پاک کند.
- Import با journal بازیابی‌پذیر اجرا می‌شود؛ در شکست write، داده قبلی rollback و journal نیمه‌کاره پیش از initialize رابط بازیابی می‌شود.
- تأیید Restore از دیالوگ داخلی رابط استفاده می‌کند و به `window.confirm` وابسته نیست.
- ده مجموعه تست JavaScript/Static در CI اجرا می‌شوند؛ Device QA مستقل است.


## پوسته Native-first در Android — PR #42 (در حال بازبینی)

- طرح فعلی مهاجرت مرحله‌ای، یک پوسته Android بومی شامل Toolbar و Bottom Navigation پنج‌مقصدی را در بالای منطق و دارایی‌های WebView قرار می‌دهد.
- صفحات خلاصه Home، Planner، Checklist، Trading و Reports از snapshotهای محدودشده تغذیه می‌شوند؛ برخی CRUDها، ویرایش معاملات/تصاویر و صفحات ثانویه همچنان در WebView باقی می‌مانند.
- کنترل‌های Planner/Checklist از مسیر persistence موجود استفاده می‌کنند؛ تغییرات Native باید در صورت شکست write rollback شوند.
- فرم Native فقط journal entry دستی می‌سازد و هیچ عملیات سفارش/پوزیشن MT5 ندارد.
- اصلاح navigation پس از ذخیره ژورنال: callback موفق به‌جای full `syncNative()` از `TraderApp.navigate(2)` استفاده می‌کند تا تب Trading reset نشود.
- این معماری در PR #42 پیاده‌سازی شده ولی هنوز ادغام نشده است؛ CI روی کد/تست SHA `75f2c092f91f63f2e9dd650d6aa5f6b5d29f8e8f` موفق است. Device QA و همگام‌سازی branch هنوز gate هستند.


## Planned integration architecture — 2026-12-06

### Settings and permission center
A dedicated Android Settings surface will act as the integration registry. The UI must query actual Android state through narrow Native bridge methods; it must not treat a stored preference as proof that a system permission is granted. Permission requests are user initiated and scoped to the requested integration. Web/PWA must show unsupported status rather than fake Android permissions.

### MT5 notification ingestion
`MtListener` already filters MetaTrader package notifications and stores a bounded local queue. The in-app Auto Journal preference and Android Notification Listener permission are separate controls and statuses. When ingestion is disabled, newly received notifications must not be added to the journal queue. Only MT5 trade messages are eligible for storage.

### Sleep and Health Connect (implemented in PR #42)
Health Connect is the Android aggregation boundary; third-party sources such as Samsung Health are available only if they publish/sync records into Health Connect. The app requests only sleep read access, queries a bounded 30-day range, deduplicates sessions, retains source identifiers and timezone, and keeps imported data local. Manual entry remains available. No quality score or subjective sleep note is inferred from session duration/stages.

### First-run setup
Onboarding completion and progress must be stored separately from profile values so that skipping a step does not falsely mark a permission as granted. Existing installs must migrate without resetting local data.


## Current Settings, onboarding and integrations — 2026-12-06

- First-run onboarding is a local-only, resumable three-step WebView flow displayed within the Android shell. Native toolbar and bottom navigation are hidden while the wizard is active. Existing installs with prior profile/routine data are not forced into the wizard; they can reopen it from Settings.
- Settings is a separate navigation destination opened by the Native toolbar gear. Android section 10 renders `NativeSettingsDashboard` and hides the WebView; the HTML Settings section remains the browser/PWA fallback.
- Notification permission is requested only after user action. The Android POST_NOTIFICATIONS permission and MetaTrader Notification Listener permission are distinct.
- MT5 Auto Journal requires an explicit `auto_journal_consent` marker plus `auto_journal=true`; fresh installs default off and legacy enabled values without the marker are treated as not consented. Android Notification Listener permission and user consent are independent requirements. Disabling ingestion stops new collection but preserves the local notification queue; deletion is available only through a separate confirmation-gated Settings action. See `docs/MT5_AUTO_JOURNAL.md`.
- `HealthConnectBridge.kt` integrates the Health Connect aggregator with read-only `READ_SLEEP`, explicit 30-day import and opt-in foreground auto-sync at most once per local day. Source/timezone provenance is retained locally; manual sleep entry remains available. Background sync is not implemented. See Issue #46.


## Health Connect build and validation — 2026-12-06

Health Connect client `1.1.0` requires compileSdk 36. Project compileSdk is now 36; targetSdk remains 34 and minSdk 26. The Debug, signed Release and Phase Preview workflows install `platforms;android-36` and `build-tools;36.0.0`.

Validated head `0910a07d370cba534f8ac1923a36d88fcc869dc0`:
- JavaScript tests `47631666994` PASS (includes Health Connect import model tests).
- Android Debug `47631667060` PASS (JUnit + APK build).
- Web PWA `47631666985` PASS.
- CodeQL `47631666980` PASS.

Artifact `TraderJournal-APK` ID `15979394103`, expires 2026-12-20. Physical-device permission/provider/import QA remains required. Do not claim background sync or direct Samsung Health API access.


## Health Connect sync policy

- `healthConnectAutoSync` is an explicit opt-in local preference, separate from the OS `READ_SLEEP` grant.
- When enabled, the app checks Health Connect on foreground app resume and imports at most once per app-local day. It does not poll in the background or run a background service.
- Manual import remains available regardless of the auto-sync preference.
- If permission is revoked, auto-sync is disabled at runtime until the user grants access again; no permission dialog is launched automatically.
- The last successful/empty import date is stored locally to avoid repeated reads on every resume.


## Native Settings CI and artifact — 2026-12-06

Validated HEAD `a74a2e689cc5454c83b0c389984139202897d3aa`:
- JavaScript tests `47634124197` PASS.
- Android Debug/JUnit/APK `47634124189` PASS.
- Web PWA `47634124208` PASS.
- CodeQL `47634124188` PASS.

Artifact `TraderJournal-APK` ID `15980692770`, run `47634124189`, expires `2026-12-20T09:39:30Z`, digest `sha256:84acc5b164faf5b5cfde3bbb410ef540de3a71b1f2e354e3e5db210a672fd58b`. This is a test APK, not a Preview/Production release. Device QA remains required.


## Native Settings sleep navigation — 2026-12-06

`MainActivity.openSleepSettings()` must reveal editable Home details before attempting to scroll to the sleep form. The former call to `navigateToSection(0)` reset `showingHomeDetails` and kept the WebView hidden behind Native Home. PR #42 now sets the detail state and calls `updateNativeNavigation(0)` directly, then navigates the WebView to Home and scrolls to `.sleep-panel`. Native Home remains the default unless the user explicitly opens details. Static regression assertions were added; latest-head CI and device QA remain pending.


## MT5 notification package trust boundary — P1 #49

`MtListener` delegates package acceptance to `MtNotificationPackagePolicy`. Only the official MetaQuotes Android package IDs `net.metaquotes.metatrader5` and `net.metaquotes.metatrader4` are accepted. Broker-branded variants are not accepted by substring or display name; a new package must be independently verified and explicitly added with a regression test. Unit coverage is in `MtNotificationPackagePolicyTest`. Exact-head CI on `14107bab29fc2c34595edf3ba6eb819738f49f8b` passed. This is only the first slice of P1 #49; dedupe, queue failure handling and event reconciliation remain open.


## Operational architecture: recoverable agent execution

Repository maintenance follows RTEP. The durable state is GitHub (topic branch, atomic commits, Plan, technical docs, PR and Actions evidence); the chat is an interaction/reporting surface, not the task database or a background worker. Task state transitions are: planned → in progress → checkpointed/committed → validated → completed, with blockers and skipped tests explicitly represented. On reconnect, the agent rehydrates state from the repository and resumes the first incomplete acceptance criterion. Detailed logs and large artifacts stay in GitHub Actions or repository documents; user-facing reports contain only concise status and links. This is an operational workflow, not an application runtime feature.


## MT5 notification ingestion and reconciliation

Android NotificationListenerService accepts only exact supported MetaTrader package IDs and only when explicit Auto Journal consent and OS listener access are active. It does not replay the active notification snapshot on reconnect. A versioned SHA-256 fingerprint identifies deal/order events independently of notification timestamps; other event types use Android notification identity. The bounded dedupe ledger and pending queue are committed atomically.

The pending queue applies backpressure at 500 records and never evicts older unprocessed events. Queue-full and persistence failure are surfaced through native notifications. In the web reconciliation layer, close/modify events mutate state only when candidate selection is unique; ambiguous, oversized or unmatched events remain reviewable and do not produce closed-trade statistics or R values.


## HC-50 Health Connect contract — 2026-12-06

- `HealthConnectPagination` reads 100 records/page, up to 20 pages/2,000 records, with a 60-second timeout. Null/empty token ends traversal; repeated tokens and limit exhaustion fail atomically. No partial result is passed to storage.
- Start/end `SleepSessionRecord` offsets independently determine local date/clock values; actual duration derives from epoch elapsed time. Missing offsets, invalid timestamps and sessions over 24 hours are rejected. No IANA timezone is inferred from a fixed offset.
- Duplicate source IDs/exact intervals, overlapping intervals and same-date conflicts are distinguished. Manual records are never overwritten; legacy offset-less records are marked for review.
- Import summaries are shown in Native and Web Settings; only generic localized errors reach UI. Data remains local.
