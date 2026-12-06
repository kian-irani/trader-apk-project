# گزارش ممیزی جامع مخزن — 2026-12-06

## خلاصه اجرایی

- مخزن canonical: `kian-irani/trader-apk-project`؛ هیچ توسعه‌ای در `Trader-j-p-w-L` انجام نمی‌شود.
- شاخه بررسی: `feat/native-ux-finalization`.
- HEAD مبنای ممیزی: `b95b02673eff04d8c214f5df215eb264f131b400`.
- PR: [#42](https://github.com/kian-irani/trader-apk-project/pull/42)، باز و ادغام‌نشده.
- درخت مخزن: 128 ورودی؛ شامل Android Java/Kotlin، Web/PWA، تست‌ها، workflowها و مستندات.
- PR #42 شامل 41 فایل تغییر یافته است.
- این ممیزی بر پایه خواندن سورس، تست‌های موجود، ساختار مخزن و وضعیت GitHub Actions انجام شد. تست بصری روی گوشی/شبیه‌ساز در این نشست اجرا نشده است؛ بنابراین درباره ظاهر رندرشده ادعای QA تصویری نداریم.

## وضعیت اعتبارسنجی در HEAD ممیزی

| بررسی | Run | وضعیت |
|---|---:|---|
| Web PWA Validation | 47636921262 | PASS |
| JavaScript Tests | 47636921259 | PASS |
| Android Debug/JUnit/APK | 47636921253 | در حال اجرا هنگام ثبت گزارش |
| CodeQL Java/Kotlin + JS/TS | 47636921268 | در حال اجرا هنگام ثبت گزارش |

دو اجرای قبلی JavaScript در همین نشست به علت نادرستی assertionهای تازه‌نوشته‌شده شکست خوردند؛ نه به علت شکست رفتار برنامه. assertionها اصلاح شدند تا کامنت‌ها را از کد اجرایی جدا کنند و selector واقعی DOM را بررسی کنند. اجرای نهایی JS روی HEAD بالا PASS شد. نتیجه نهایی Android و CodeQL باید پس از پایان Runها ثبت شود.

CI سبز پیشین روی Commitهای قدیمی‌تر، جایگزین اعتبارسنجی HEAD فعلی نیست. Device QA همچنان مسئولیت مالک محصول است.

## پوشش ممیزی

1. ساختار و نقش مخزن، branch/PR و هم‌ترازی مستندات.
2. Android shell، navigation، WebView، JavaScript Bridge و چرخه حیات Activity.
3. Native dashboards: Home، Planner، Checklist، Trading، Reports و Settings.
4. Native trade-entry dialog و parser اعداد فارسی/عربی.
5. MT5 Notification Listener، صف اعلان‌ها، parser معاملات و تطبیق رویدادها.
6. Health Connect permission/read/import و مدل ثبت خواب.
7. Web HTML/CSS/JS، storage، ماژول‌های planner/sleep/habits/workouts/backup/MT5.
8. PWA manifest، Service Worker، asset mirror و GitHub Pages workflows.
9. تست‌های JavaScript/JUnit/static و CodeQL workflows.
10. READMEها، Design System، Architecture، Features، Plan و Build/Test docs.

## یافته‌های تأییدشده

### P0 — رضایت کاربر و حفظ داده در MT5 Auto Journal

**شواهد:** `MainActivity.java` در خواندن مقدار `auto_journal` مقدار پیش‌فرض `true` دارد؛ `Bridge.isAutoJournalEnabled()` نیز همین پیش‌فرض را دارد. `MtListener.handle()` در نبود preference، ثبت خودکار را روشن فرض می‌کند. HTML نیز مقدار native را هنگام شروع به تنظیمات وب منتقل می‌کند. در نتیجه نصب تازه می‌تواند بدون opt-in صریح، اعلان‌های MT5 را جمع‌آوری کند.

**شواهد دوم:** `setAutoJournalEnabledNative(false)` هنگام خاموش‌کردن سوییچ، صف `q` را به آرایه خالی تبدیل می‌کند. این کار می‌تواند رویدادهای معاملاتی بررسی‌نشده را حذف کند.

**ریسک:** رضایت ضمنی برای جمع‌آوری اعلان و حذف داده کاربر.

**راهکار:** پیش‌فرض خاموش؛ مهاجرت روشن و شفاف برای نصب‌های قبلی؛ خاموش‌کردن فقط ingestion آینده را متوقف کند؛ پاک‌سازی صف یک عمل مستقل با تأیید و شمارش رکوردها باشد.

**Task:** [Issue #48](https://github.com/kian-irani/trader-apk-project/issues/48)

### P1 — صحت تطبیق رویدادهای MT5 و دوام صف

**شواهد:** `MtListener` اعلان‌های فعال را هنگام اتصال مجدد دوباره بررسی می‌کند؛ dedupe بر اساس متن و پنجره ۶۰ ثانیه‌ای است. فیلتر package از substring استفاده می‌کند. نتیجه `SharedPreferences.commit()` بررسی نمی‌شود. در `mt.js` در برخی حالت‌های چند پوزیشن مشابه، انتخاب fallback می‌تواند اولین پوزیشن را انتخاب کند؛ این رفتار برای معاملات Hedging/Partial خطر تطبیق اشتباه دارد.

**ریسک:** duplicate، از دست‌رفتن بی‌صدای داده یا نسبت‌دادن خروج به پوزیشن اشتباه و تولید R نادرست.

**راهکار:** allowlist شناسه package، شناسه پایدار event، کنترل نتیجه ذخیره، و وضعیت Needs Review برای ابهام به‌جای انتخاب خودکار.

**Task:** [Issue #49](https://github.com/kian-irani/trader-apk-project/issues/49)

### P1 — کامل‌بودن Health Connect import

**شواهد:** `HealthConnectBridge.readSleepSessions()` فقط یک درخواست با `pageSize=100` انجام می‌دهد و page token را دنبال نمی‌کند.

**ریسک:** در صورت بیش از ۱۰۰ session در بازه ۳۰ روزه، داده‌ها بدون هشدار ناقص می‌مانند. رفتار تاریخ محلی، DST و offsetهای مفقود نیز تست پوششی کافی ندارد.

**راهکار:** pagination تا انتهای صفحات، سقف/timeout امن، سیاست مستند timezone، اعتبارسنجی sessionهای هم‌پوشان و تست مرز روز/DST.

**Task:** [Issue #50](https://github.com/kian-irani/trader-apk-project/issues/50)

### P1 — اعتبارسنجی فرم Native معامله

**شواهد:** فرم Native مثبت‌بودن SL و TP را بررسی می‌کند، اما هندسه جهت معامله را بررسی نمی‌کند. برای Buy باید SL < Entry < TP و برای Sell باید TP < Entry < SL باشد. hintهای ریسک و Plan R خالی را اختیاری معرفی می‌کنند، ولی parser خالی را صفر می‌کند و قرارداد JS نیز صفر را می‌پذیرد.

**ریسک:** ثبت معامله با حدضرر/هدف نامعتبر یا برداشت متفاوت از مقدار پیش‌فرض ریسک و R.

**راهکار:** اعتبارسنجی جهت‌دار، تعریف nullable/omitted برای فیلدهای اختیاری و یکسان‌سازی قرارداد Native/Web.

**Task:** [Issue #51](https://github.com/kian-irani/trader-apk-project/issues/51)

### P1 — یکپارچگی Design System و دسترس‌پذیری

**شواهد:** رنگ‌ها و اندازه‌ها در Native dashboards به‌صورت hardcoded تکرار شده‌اند و از theme سیستم تبعیت نمی‌کنند. در CSS وب، لایه قدیمی و overrideهای متعدد باقی مانده‌اند. تم واقعی Teal با `#25c6b5` است، اما theme-color/manifest هنوز `#76B900` اعلام می‌کند. مستند Design System عرض ۶۴۰ پیکسل را ذکر می‌کند، درحالی‌که CSS نهایی ۷۶۰ پیکسل است. بعضی کنترل‌های Native ارتفاع ۳۶ تا ۴۰dp و متن کوچک دارند؛ تست TalkBack/font scale/عرض‌های مختلف موجود نیست.

**ریسک:** تجربه بصری ناهماهنگ Android/Web، کنترل دشوار روی گوشی کوچک و مشکلات دسترس‌پذیری.

**راهکار:** توکن‌های مشترک، حذف CSS تکراری با visual regression، همسان‌سازی theme metadata و QA در اندازه‌ها/فونت‌ها/RTL/TalkBack.

**Task:** [Issue #52](https://github.com/kian-irani/trader-apk-project/issues/52)

### P2 — Service Worker و انتشار PWA

**شواهد:** Service Worker فهرست precache دستی و نسخه cache ثابت دارد؛ در fetch failure برای همه درخواست‌های GET هم‌مبدأ، fallback به index.html انجام می‌شود. برای درخواست فایل JS یا تصویر ناموجود، پاسخ HTML می‌تواند خطای MIME را پنهان کند. روند update-ready/reload کاربرمحور نیز وجود ندارد.

**راهکار:** fallback فقط برای navigation، پاسخ واقعی 404 برای asset، اعتبارسنجی فهرست precache، نسخه‌گذاری و تست upgrade/offline.

**Task:** [Issue #53](https://github.com/kian-irani/trader-apk-project/issues/53)

## نقاط قوت و رفتارهای صحیح مشاهده‌شده

- Web source و Android asset mirror در آخرین بررسی با hash یکسان بودند و PWA Validation این برابری را PASS کرد.
- WebView از AndroidX WebKit asset origin یعنی `appassets.androidplatform.net` استفاده می‌کند؛ file access خاموش است؛ لینک‌های خارج از host در مرورگر باز می‌شوند.
- Native dashboards از Viewهای Android واقعی استفاده می‌کنند؛ ادعای Native بودن CRUDهای جزئیات صحیح نیست و بخش‌هایی همچنان WebView-backed هستند.
- داده‌های Planner/Checklist از مسیر persistence فعلی عبور می‌کنند و برای شکست ذخیره‌سازی rollback دارند.
- Health Connect فقط READ_SLEEP درخواست می‌کند؛ write permission مشاهده نشد.
- تست‌های pure JS برای planner، sleep، habits، workouts و backup پوشش قابل‌توجهی دارند.
- Service Worker و manifest وب و Android mirror همگام بودند.
- Workflowهای Web validation و JavaScript در HEAD ممیزی سبز شدند.

## بدهی‌ها و شکاف‌های دیگر برای فازهای بعد

- Bridge متدهایی مانند pending queue و saveFile ورودی/خروجی‌های حجیم دارند؛ برای اندازه payload، اعتبارسنجی MIME/filename و خطاهای ذخیره‌سازی باید قرارداد محدود و تست‌شده تعریف شود.
- Android و Web دو لایه UI مستقل دارند؛ typography، تم روشن/تیره، ارتفاع کنترل و رفتار system bars هنوز یک قرارداد مشترک ندارند.
- فایل index.html حدود ۱۷۳KB است و بخش بزرگی از UI/logic در یک فایل inline باقی مانده؛ استخراج تدریجی component/module با حفظ تست‌ها و بدون migration ناگهانی پیشنهاد می‌شود.
- تست‌های فعلی عمدتاً pure JS و static assertions هستند؛ تست instrumentation برای WebView/Bridge/permission return و visual snapshots لازم است.
- screenshots فعلی اسناد باید با خروجی APK معتبر و UI جاری جایگزین شوند؛ تصویر مستندات به‌تنهایی سند QA نیست.
- گزارش دقیق performance (startup, memory, CPU, APK size) و تست چندچرخه‌ای اعلان/آلارم هنوز وجود ندارد.
- نسخه/وضعیت Release و توضیحات PR #42 در چند نقطه تاریخچه‌های قدیمی را نقل می‌کنند؛ باید در پایان CI یک منبع وضعیت واحد و تازه داشته باشند.

## اولویت‌بندی اجرای بعدی

1. **P0 / Issue #48:** اصلاح opt-in و عدم حذف صف MT5 پیش از هر انتشار عمومی.
2. **P1 / Issue #49:** جلوگیری از تطبیق اشتباه و duplicate در MT5.
3. **P1 / Issue #50:** pagination و صحت timezone در Health Connect.
4. **P1 / Issue #51:** اعتبارسنجی Native trade dialog.
5. **P1 / Issue #52:** Design System مشترک، accessibility و QA واقعی گوشی.
6. **P2 / Issue #53:** Service Worker و lifecycle انتشار PWA.
7. پس از موارد فوق: Bridge hardening، refactor تدریجی index.html، تست instrumentation و performance baseline.

## محدودیت‌های این ممیزی

- این گزارش ممیزی سورس و workflow است، نه تأیید عملکرد روی Samsung Galaxy A53.
- CI روی HEAD گزارش‌شده در زمان نگارش در حال اجرا بوده است؛ نتایج نهایی Android و CodeQL باید در بخش status ثبت شوند.
- حذف واقعی Repository ثانویه از طریق اتصال GitHub در دسترس نبود؛ آن مخزن از گردش توسعه خارج شده و حذف نهایی باید از GitHub Settings توسط مالک انجام شود.


## وضعیت اصلاح یافته‌های ممیزی — 2026-12-06

- **P0 #48:** اصلاح رضایت صریح Auto Journal، پیش‌فرض خاموش، حفظ صف هنگام OFF و پاک‌سازی تأییدشده در PR #42 پیاده‌سازی شده و روی HEAD `14107bab29fc2c34595edf3ba6eb819738f49f8b` تمام CIها PASS شده‌اند. Issue به‌دلیل QA واقعی دستگاه و بررسی مالک باز است؛ یافته بخش As-Is بالا وضعیت baseline ممیزی است و نباید به‌عنوان وضعیت فعلی کد خوانده شود.
- **P1 #49:** اولین زیرتسک، allowlist دقیق packageهای رسمی MetaQuotes با تست واحد انجام شده است. سایر موارد dedupe، reconnect replay، queue/storage failure و ambiguity matching همچنان بازند.
- **CI دقیق HEAD:** JS #47640258623 PASS؛ Web PWA #47640258630 PASS؛ Android Debug/JUnit/APK #47640258571 PASS؛ CodeQL #47640258577 PASS.
- **Artifact تست:** #15983653065، SHA-256 `58dfa1bc13b05dc870c91312c1caae9c9f8b15379ed2c98a03731d25113ea1f3`؛ این artifact انتشار عمومی نیست.
- PR #42 باز و ادغام‌نشده است؛ QA فیزیکی Samsung Galaxy A53 انجام نشده است.
