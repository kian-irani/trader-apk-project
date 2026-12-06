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


## مسیر مهاجرت Android-first — PR #42 (2026-12-06)

PR #42 لایه presentation بومی را در کنار WebView معرفی می‌کند: Native toolbar، Bottom Navigation پنج‌مقصدی و overview screenهای بومی برای Home، Planner، Checklist، Trading و Reports. این صفحات از snapshotهای محدود داده استفاده می‌کنند. عملیات تکمیل Planner/Checklist به مسیر ذخیره‌سازی موجود در WebView متصل می‌شود؛ UI در صورت شکست write باید وضعیت را rollback کند. فرم Native ترید صرفاً یک رکورد دستی ژورنال ایجاد می‌کند و به API سفارش/پوزیشن MT5 متصل نیست.

این الگو یک مهاجرت تدریجی Hybrid است، نه جایگزینی کامل WebView. CRUD کامل، ویرایش معامله و تصویر و بعضی زیرصفحه‌ها فعلاً در WebView باقی می‌مانند. PR #42 هنوز ادغام نشده است؛ HEAD آن 65f7c59c80316f13ac53263f83bf7a3916e55863 و چهار CI آن موفق‌اند. بررسی چرخه‌عمر Activity، back navigation، حفظ داده در نصب/ارتقا و تعامل واقعی RTL روی دستگاه باید در QA مالک محصول تکمیل شود.


## Operational architecture: recoverable agent execution

Repository maintenance follows RTEP. The durable state is GitHub (topic branch, atomic commits, Plan, technical docs, PR and Actions evidence); the chat is an interaction/reporting surface, not the task database or a background worker. Task state transitions are: planned → in progress → checkpointed/committed → validated → completed, with blockers and skipped tests explicitly represented. On reconnect, the agent rehydrates state from the repository and resumes the first incomplete acceptance criterion. Detailed logs and large artifacts stay in GitHub Actions or repository documents; user-facing reports contain only concise status and links. This is an operational workflow, not an application runtime feature.
