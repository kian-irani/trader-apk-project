# معماری پروژه

## وضعیت فعلی (As-Is)

ساختار فعلی یک اپ اندرویدی سبک با رابط HTML/JavaScript در WebView است.

| لایه | اجزای مشاهده‌شده | مسئولیت |
|---|---|---|
| رابط | `app/src/main/assets/index.html` | رابط کاربری و منطق اصلی سمت وب |
| منطق خالص | `mt.js`، `dashboard.js`، `planner.js`، `sleep.js`، `habits.js`، `workouts.js`، `workout-store.js`، `workout-ui.js`، `backup.js` | پارسر MT5، داشبورد، برنامه‌ریز، خواب و عادت‌ها |
| پوسته اندروید | `MainActivity.java` | Toolbar/Bottom Navigation، نمایش Native Home، WebView برای صفحات مهاجرت‌نیافته، مجوزها و پل Native |
| داشبورد بومی | `NativeDashboard.java` | نمایش فقط‌خواندنی خلاصه خانه با Viewهای Android؛ داده از DOM از طریق `Native.dashboard(JSON)` می‌آید؛ هیچ persistence مستقلی ندارد |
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


## PHASE 29 — مرز معماری داشبورد Native

- مقصد خانه در Android با `NativeDashboard` رندر می‌شود؛ WebView در همان Activity نگه داشته شده و برای جزئیات قابل‌ویرایش برنامه/خواب و سایر مقصدها استفاده می‌شود.
- پل `dashboard(String json)` فقط snapshot متنی نمایشی را دریافت می‌کند. هیچ کلید localStorage، مدل داده، سفارش یا پوزیشن MT5 از این پل قابل تغییر نیست.
- دکمه جزئیات، WebView داخلی را به صفحه خانه و بخش خواب می‌برد؛ Back سخت‌افزاری به داشبورد Native بازمی‌گردد.
- مهاجرت بعدی باید به‌تدریج انجام شود و منبع داده/ذخیره‌سازی فعلی را حفظ کند. Device QA و بررسی امنیتی مرز WebView/Bridge همچنان باز هستند.


### اصلاح عنوان صفحات در PHASE 29
- عنوان‌های صفحه گزارش و تحلیل از عنوان Toolbar تفکیک شده‌اند تا سلسله‌مراتب بصری دو بار یک عبارت را نشان ندهد.
- تغییر فقط در متن headingهاست؛ ساختار DOM، شناسه‌ها، handlerها و ذخیره‌سازی تغییر نکرده‌اند.
- ورودی snapshot داشبورد Native در Bridge با سقف 4096 کاراکتر محدود شده است.


## PHASE 29 — Native Planner boundary

- Destination 7 renders `NativePlannerDashboard` using Android Views while the existing WebView remains available for editable planner details and weekly management.
- The planner bridge accepts a bounded read-only JSON snapshot derived from the canonical JavaScript schedule array `S`; it does not write storage or mutate planner data.
- Back navigation returns from WebView planner details to the native overview, then to the native home destination.
- Empty/invalid planner snapshots clear the native view rather than retaining stale activities. Device QA remains outstanding.

## GitHub Pages deployment boundary

- `.github/workflows/deploy-web.yml` deploys only pushes to `main` (or manual dispatch); PR branch changes do not publish the public site.
- The first deployment attempt on main (`47581287425`) passed asset parity and JavaScript syntax checks but failed in `actions/configure-pages@v5`: Pages site lookup returned Not Found and the integration token was not permitted to create the site. Artifact upload and deploy were skipped.
- A successful PWA validation workflow does not establish that the public Pages URL is deployed or reachable. Keep public-site availability as a separate release gate.

## PHASE 29 — معماری پنج داشبورد Native و Bridgeهای خواندنی

- MainActivity مالک پوسته Native، Toolbar، Bottom Navigation، نمایش مقصدهای Native و مدیریت Back است.
- پنج مقصد اصلی با Android Views رندر می‌شوند: NativeDashboard، NativePlannerDashboard، NativeChecklistDashboard، NativeTradingDashboard و NativeReportsDashboard.
- WebView برای فرم‌های قابل‌ویرایش و قابلیت‌هایی که هنوز مهاجرت نکرده‌اند باقی می‌ماند؛ بازگشت از جزئیات به Native overview از طریق stateهای showing*Details مدیریت می‌شود.
- پل JavaScript متدهای dashboard، planner، checklist، trading و reports را ارائه می‌دهد. همه snapshotها فقط‌خواندنی‌اند؛ هیچ Bridge جدیدی به localStorage نمی‌نویسد یا سفارش MT5 ارسال/ویرایش نمی‌کند.
- اندازه payload هر مقصد محدود است؛ Checklist ساختار گروه/آیتم و طول برچسب را قبل از جایگزینی snapshot قبلی اعتبارسنجی می‌کند؛ Trading/Reports نیز تعداد فهرست‌ها و طول رشته‌ها را محدود می‌کنند.
- هیچ Schema ذخیره‌سازی یا کلید localStorage در این مهاجرت تغییر نکرده است؛ Android و Web همچنان ذخیره‌سازی محلی جداگانه دارند.
- قراردادها در tests/static-assets.js به‌صورت ایستا پوشش داده شده‌اند. اجرای CI روی HEAD جدید و Device QA هنوز لازم است.
- در Android، .app-header و #nav وب مخفی می‌شوند؛ Native Toolbar/Bottom Navigation مرجع اصلی ناوبری‌اند و #subnav فقط برای جزئیات WebView باقی می‌ماند.


### تعامل Native چک‌لیست با ذخیره‌سازی موجود
- NativeChecklistDashboard از CheckBoxهای Android واقعی استفاده می‌کند و پیشرفت گروه/کل را بلافاصله محاسبه می‌کند.
- snapshot شامل group id از allowlist c0 تا c5 و index ترتیبی هر checkbox است؛ Java پیش از نمایش، id/index/label و اندازه payload را اعتبارسنجی می‌کند.
- callback Native فقط از MainActivity به TraderApp.setChecklistItem می‌رسد؛ تابع JS ورودی را محدود می‌کند و رویداد change را روی checkbox موجود dispatch می‌کند.
- همان handler موجود WebView، localStorage را به‌روزرسانی می‌کند؛ Native هیچ SharedPreferences یا storage موازی ایجاد نمی‌کند.
- برای جلوگیری از reset شدن scroll/focus، sync بازگشتی snapshot هنگام تغییر از Native موقتاً مهار می‌شود؛ تغییرات انجام‌شده در WebView همچنان snapshot را refresh می‌کنند.
- CI روی head فعلی PR #33 و Device QA هنوز pending است؛ این تعامل تا اجرای واقعی تست‌ها Done نهایی محسوب نمی‌شود.


### تعامل Native برنامه روزانه با status store موجود
- NativePlannerDashboard از CheckBoxهای Android برای تغییر done/planned استفاده می‌کند.
- snapshot برنامه کلید پایدار Planner.taskKey و status نرمال‌شده را از همان دو کلید روزانه rtdYYYY-MM-DD و rtstYYYY-MM-DD می‌گیرد.
- MainActivity کلید را با JSONObject.quote به TraderApp.setPlannerDone می‌فرستد؛ Java مستقیماً localStorage یا SharedPreferences را تغییر نمی‌دهد.
- تابع JS فقط کلیدی را می‌پذیرد که در برنامه امروز موجود باشد؛ سپس همان rtd/rtst موجود را به‌روزرسانی و نمای WebView را refresh می‌کند.
- Native progress از روی CheckBoxهای خود صفحه به‌روز می‌شود؛ payload cache از rebuild غیرضروری و پرش scroll جلوگیری می‌کند.
- تغییر وضعیت‌های دیگر (started/skipped/cancelled/rescheduled)، ویرایش و CRUD همچنان در فرم WebView باقی می‌مانند.


### Rollback تعاملات Native در شکست ذخیره‌سازی
- TraderApp.setChecklistItem نتیجه sto را به caller برمی‌گرداند؛ در صورت شکست localStorage، checkbox وب و سپس checkbox Native به حالت قبلی برمی‌گردند.
- TraderApp.setPlannerDone هر دو کلید روزانه rtd/rtst را می‌نویسد؛ اگر نوشتن کلید دوم شکست بخورد، مقدار قبلی کلید اول rollback می‌شود.
- MainActivity نتیجه evaluateJavascript را بررسی می‌کند؛ در پاسخ false، NativePlannerDashboard/NativeChecklistDashboard کنترل را به حالت قبلی بازمی‌گردانند و Toast خطا نمایش می‌دهد.
- این مسیرها همچنان storage موجود را استفاده می‌کنند و هیچ دیتابیس/SharedPreferences موازی اضافه نمی‌کنند.


### WorkoutStore و Backup/Restore در main
- WorkoutStore سه مجموعه exercises، workoutPlans و workoutSessions را با schema version ذخیره و validate می‌کند؛ ماژول canonical در web/workout-store.js است و script sync آن را به app/src/main/assets می‌برد.
- Backup/Restore از allowlist صریح استفاده می‌کند؛ workoutStoreJournal و backupRestoreJournal هرگز export نمی‌شوند.
- Import ابتدا کامل validate می‌شود، سپس با Journal قابل‌بازیابی نوشته می‌شود؛ خطای نوشتن باعث rollback و recovery در شروع بعدی می‌شود.
- Backup قدیمی فاقد کلیدهای ورزش نباید داده تمرین فعلی را حذف کند.

### Native Trade Journal entry flow
- NativeTradingDashboard opens NativeTradeEntryDialog for a manual journal entry; full editing and image attachments remain in the existing WebView form.
- Dialog validates numeric fields, symbol/direction/window/emotion/mistake allowlists, evidence flags and text length before sending a JSONObject payload to MainActivity.
- MainActivity serializes the payload safely and calls TraderApp.saveTrade through evaluateJavascript; Java does not write journal storage.
- TraderApp.saveTrade fills the existing WebView fields and invokes the existing sv.onclick handler. The handler builds a candidate journal array and commits it to localStorage before replacing in-memory J; storage failure leaves the prior journal and form intact.
- The dialog closes only when the handler reports a successful journal save; otherwise it stays open and displays an error.
- This is manual journal logging only. It does not send MT5 orders or open/close/modify positions.

