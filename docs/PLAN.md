# برنامه اجرای پروژه — گروه‌های باز

> این سند فقط گروه‌های اجراییِ باز را به ترتیب اولویت نگه می‌دارد؛ تاریخچه، موارد تکمیل‌شده، شماره PR و SHA در آن ثبت نمی‌شوند.
> مبنا: Native Android، Kotlin/Compose، Room و DataStore، Persian-first و Offline-first. جزئیات رفتار نسخه Legacy در [تحلیل Legacy](LEGACY-WEBVIEW-ANALYSIS.md) است.

## قواعد تحویل

- یک PR برای یک گروه قابلیت کامل و منسجم؛ اندازه معمول ۵۰۰ تا ۱۵۰۰ خط تغییر.
- گروه‌ها پیش از کدنویسی تعریف می‌شوند؛ شاخه‌ها از main ساخته می‌شوند و روی فایل‌های مشترک هم‌پوشانی ندارند.
- هنگام اجرای CI یک گروه مستقل می‌تواند روی شاخه جدا آماده شود؛ شاخه‌ها stack نمی‌شوند.
- برای هر خطای CI حداکثر دو چرخه اصلاح؛ سپس گروه Split یا Blocked و گروه بعدی آغاز می‌شود.
- تغییرهای Room یک گروه با هم طراحی و در یک migration تحویل می‌شوند؛ snapshot تولیدی، preservation test، افزایش backup codec و restore سازگار اجباری‌اند.
- اسناد همان PR به‌روز می‌شوند؛ تغییر هر سند معمولاً یک خط است. فقط گروه‌های باز در این فایل می‌مانند.
- هیچ سفارش MT5 اجرا/ویرایش/بسته نمی‌شود؛ Notification import فقط read-only، دو رضایت و بازبینی/تأیید کاربر دارد.

## گروه‌های اجرایی به ترتیب

### 1. P1-B — ماندگارسازی و اتصال چرخه MT5
**دامنه:** domain core مستقل از Room برای matching، partial-close ledger، append-only SL/TP history و preview تأیید کاربر اضافه شده است؛ این گروه اکنون فقط اتصال پایدار آن به Inbox/Journal/Backup را شامل می‌شود.
- در یک migration واحد، semantic priceها، identityهای account/server/order/deal/position و SL/TP history را به Room اضافه کن؛ تا زمانی که منبع server در هر دو طرف معلوم نیست، تطبیق server-specific نباید ادعا یا حدس زده شود.
- import guard را با exact ticket identity متصل کن؛ symbol/side/volume/time فقط hint بمانند؛ چند نتیجه همیشه Ambiguous و فقط قابل انتخاب در Review باشد.
- partial-close fillها را با deal-ticket idempotency و محدودیت مجموع حجم در storage پایدار کن؛ duplicate/replay/out-of-order و تعارض ticket در transaction پوشش داده شوند.
- Preview باید قبل از هر write، event و pending را تطبیق دهد؛ خروج، زمان و P/L/currency per-field تأیید شوند؛ P/L و currency با هم اعمال شوند؛ SL/TP تا وجود ستون‌های Initial/Current فقط history-only بمانند.
- Room schema snapshot تولیدی، migration test، data-preservation test، backup codec version bump و backward-compatible restore test را در همان گروه پیاده کن؛ v7→v8، v8→v9 و legacy backup fixtures را به‌عنوان سه علت مستقل بررسی کن.
**وضعیت:** domain core در این شاخه پیاده و unit-tested است؛ persistence/backup همچنان Blocked می‌ماند. تلاش قبلی پس از دو چرخه اصلاح با خطاهای مستقل fixture مهاجرت‌های 7→8 و 8→9 و decode نسخه قدیمی Backup بسته شد؛ همان patch تکرار نشود و فقط پس از جداسازی علت‌ها شاخه تازه ساخته شود.

### 4. P4 — انسجام UI/UX و پوشش کیفیت Native
**دامنه:** بستن ناوبری و stateهای واقعی در تمام مقصدهای اصلی، بدون ادعای جایگزینی QA دستگاه.
- route inventory را با `AppDestination` و `AppNavigation` تطبیق بده؛ route مستقل Welcome باید از Settings قابل بازگشایی باشد و Back/Skip فقط به صفحه قبلی برگردد؛ هیچ setup ذخیره‌شده‌ای overwrite نشود.
- Loading فقط تا رسیدن داده واقعی نمایش داده شود؛ Empty برای نبود داده ثبت‌شده باشد؛ archived habit history و active focus session به‌اشتباه Empty تلقی نشوند؛ خطای Backup/Restore و busy state پیام semantic و کنترل تکرار عملیات داشته باشند.
- برای Planner، Life، Calendar/Personal، Wellness، Trading/MT5 Inbox، Reports، Backup، Settings و Onboarding، actionهای اصلی testTag پایدار و حالت‌های Disabled/Permission-denied/Success/Failure با پیام روشن حفظ شوند؛ Empty هرگز به معنی انجام‌شدن فعالیت نیست.
- تست‌های Compose موجود و جدید باید RTL/LTR، اعداد مالی LTR، فونت 1.0/1.3/1.8 و TalkBack semantics را با assert معنادار پوشش دهند؛ Heavy suite شامل full destination matrix و screenshot review است.
- Debug APK unsigned فقط با provenance دقیق CI؛ نه CI و نه APK جایگزین پذیرش فیزیکی Galaxy A53 نیست.
**پذیرش:** Fast Gate سبز روی exact head؛ Heavy UI suite طبق سیاست روی SHA معتبر؛ Galaxy A53 فقط با اقدام مالک.

### 5. K3 — صحت گزارش‌ها و فرمول‌ها
**دامنه:** فقط معاملات بسته و داده صریح ثبت‌شده؛ تمام معیارهای پولی در گروه account + currency مستقل. هیچ balance، تبدیل ارز، leverage، contract size یا position sizing استنباط نمی‌شود.
- **P/L:** برد/باخت/سربه‌سر با علامت P/L؛ win rate و expectancy فقط روی P/L معتبر؛ profit factor = gross profit ÷ absolute gross loss و در نبود gross loss برابر null.
- **Drawdown:** منحنی cumulative P/L با close-time و high-water mark از صفر؛ فقط افت مطلق، نه درصدی چون balance مبنا موجود نیست.
- **R:** realized R فقط با entry، direction، stop و exit معتبر؛ drawdown R از همان Rهای معتبر به ترتیب زمان؛ streak از نتایج P/L معتبر، win/breakeven reset؛ شمار R معتبر جدا از P/L-scored.
- **Calendar:** بازه هفته/ماه بر اساس روز تقویمی local و IANA ZoneId؛ هفت‌روزه شامل امروز و شش روز قبل؛ DST و boundary نیمه‌شب تست شود.
- **Sample:** هشدار توصیفی برای ۱–۲۹ نتیجه معتبر در هر حساب/ارز؛ صفر = no data؛ ۳۰+ بدون هشدار.
- symbol و close-weekday breakdown فقط از داده ذخیره‌شده؛ session از ساعت بروکر/بازار حدس زده نشود؛ تمام رشته‌ها fa/en.
- Tests: formula boundaries، unknown currency/account isolation، missing SL، ordering، DST، exact local-midnight boundary و UI locale.
**پذیرش:** exact-head Fast Gate سبز؛ no inferred balance/percentage DD/cross-currency totals؛ null/— برای اطلاعات ناکافی.

### 6. K4 — تاب‌آوری Backup و Restore
- corrupt/truncated/wrong-password/large dataset/interrupted restore/old-version cases را پوشش بده.
- atomicity و crash recovery را تضمین کن؛ فایل ناقص جایگزین آخرین backup سالم نشود.
- backward compatibility و عدم حذف فیلدهای ناشناخته در restore را با fixtureهای نسخه‌دار تست کن.

### 7. K6 — تقویم جلالی و ارقام فارسی
- تبدیل تاریخ/نمایش جلالی، ارقام فارسی و ورودی مختلط را با مرز روز، leap year و timezone تست کن.
- اگر dependency جدید لازم شد، قبل از افزودن آن ADR و approval لازم است.

### 8. L1-L2 — Playbook و روان‌شناسی ژورنال
- setupهای کاربرساخته، rule checklist نرم، setup tags و خلاصه عملکرد هر setup را اضافه کن؛ ناقص‌بودن checklist هرگز ذخیره معامله را مسدود نکند.
- emotion قبل/بعد، mistake tags و plan-adherence را اختیاری و محلی ثبت کن.
- تمام فیلدهای Room این گروه با هم طراحی و در یک migration واحد پیاده شوند؛ snapshot، preservation، backup bump و restore سازگار اجباری.
- تست کن رکورد قدیمی بدون tag/emotion معتبر بماند و آمار کم‌نمونه هشدار دهد.

### 9. L3 — آمار حرفه‌ای ژورنال
- expectancy، profit factor، max drawdown بر حسب R، streak و breakdown نماد/session/weekday را از داده ثبت‌شده محاسبه کن.
- heatmap ساعت×روز با timezone محلی و minimum-sample warning؛ نتیجه خالی/نامعتبر صریح باشد.
- property/edge tests و توضیح فرمول‌ها را اضافه کن.

### 10. L4 + L6 — فیلتر، خروجی و جست‌وجوی محلی
- saved filters برای نماد/تاریخ/setup/session/account و ترکیب فیلترها.
- export CSV/Markdown فقط از طریق SAF و با preview/redaction مناسب.
- جست‌وجوی notes/tags/symbol با Persian normalization برای ی/ي، ک/ك، ارقام و ZWNJ؛ بدون network.
- هر تغییر Room در این گروه یک migration تجمیعی و تست سازگاری واحد داشته باشد.

### 11. M1-M2 — قوانین ریسک و پیگیری Prop Firm
- حد ضرر روزانه/هفتگی، حداکثر معامله و cooldown به‌صورت ruleهای user-defined و هشدار محلی.
- پروفایل Prop Firm فقط دستی؛ thresholdهای daily/overall drawdown و هشدار با منبع ورودی نمایش داده شوند.
- هیچ سفارش یا پوزیشن اجرا/تغییر نمی‌شود و هیچ عدد فرضی ساخته نمی‌شود.

### 12. M3-M4 — metadata و چندحسابی محلی
- account/instrument metadata فقط user-entered و nullable؛ منبع و زمان تأیید مشخص باشد.
- position sizing تا تکمیل balance/equity، tick/contract size، tick value، lot step/min/max و currency معتبر disabled بماند.
- محاسبه فقط با metadata کامل، synthetic fixtures و rounding/currency-unavailable tests فعال شود.
- چندحسابی و currency isolation را در repository/reporting و backup تست کن؛ credentials ممنوع.

### 13. N1-N3 — بینش و مرور هفتگی آفلاین
- correlation توصیفی sleep/habit/focus/hydration با trade outcomes، minimum sample و missing-data policy.
- readiness/discipline score با formula versioned و وزن‌های قابل تنظیم و bounded.
- weekly review محلی و قابل ویرایش؛ timezone و داده ناقص صریح؛ هیچ medical advice یا causal claim تولید نشود.

### 14. O1 — قفل محلی اپ
- USE_BIOMETRIC با fallback PIN محلی، timeout و fail-closed رفتار کند؛ هیچ biometric data یا secret ذخیره نشود.
- biometric unavailable/enrollment changed، background/resume و recovery tests؛ permission rationale/revoke guidance.

### 15. O2 — Widget، quick capture و Tile
- Today/Next task snapshot با empty/stale state؛ quick capture فقط task یا trade note.
- Quick Settings Tile فقط navigation یا quick capture بی‌خطر؛ هیچ order action یا متن حساس روی lock screen.
- process death، update و privacy tests؛ permission جدید اضافه نشود.


### 16. O4 — Tablet/Foldable و تنظیمات حرکتی
- window size classes، fold/unfold، multi-window و adaptive navigation.
- dynamic color opt-in با contrast semantic؛ reduced-motion preference رعایت شود.
- RTL/LTR و font scale در Heavy UI suite پوشش داده شود.

### 17. O6 — پشتیبان‌گیری زمان‌بندی‌شده
- WorkManager محلی و بدون foreground service؛ SAF URI با grant قابل revoke و recovery.
- atomic temp/replace، آخرین backup status و هشدار عدم پشتیبان برای N روز.
- retry/process death/reboot/storage full/SAF revoke/restore tests؛ بدون INTERNET.

### 18. O7 — یادآور زمینه‌ای
- ruleهای opt-in از داده محلی و rate-limited؛ quiet hours، dedupe، timezone و notification channel.
- snooze/disable/revoke tests؛ reminder هیچ‌وقت completion را ثبت نکند.

## Blocked / Needs-User

- **Local data deletion:** پاک‌سازی کامل داده‌های Room در این گروه ارائه نمی‌شود؛ پیش از پیاده‌سازی به طراحی جداگانه برای تأیید صریح، پشتیبان‌گیری و بازیابی نیاز دارد.
- **P1-B persistence:** Room/Backup wiring برای semantic price، exact identity، partial-close fills و Initial/Current SL/TP همچنان Blocked است؛ parser و domain core در main باقی می‌مانند و inbox این داده‌ها را تا migration سازگار fail-closed رد می‌کند.
- **K2:** فقط با دستور مالک در Release preparation و Heavy suite.
- **K5 و QA فیزیکی:** Galaxy A53 و دسترسی‌های واقعی، فقط توسط مالک.
- **L5:** پیوست screenshot تا ADR اندازه/backup و تأیید مالک متوقف است.
- **N4:** permissionهای اضافی Health Connect نیازمند rationale، بررسی Play declaration و approval کتبی.
- **O5:** encryption-at-rest فقط ADR و تصمیم کتبی مالک؛ هیچ dependency یا schema change تا آن زمان.
- **BRANCH-01 ref deletion، main ruleset/security settings، Release edits، signing و Play Store:** مالک‌محور.
- **Q-U:** پس از Release Candidate و approval کتبی؛ در این برنامه اجرایی نیستند.

## اقدام بعدی
P1-B persistence همچنان Blocked است و بدون جداسازی علت‌های migration/restore بازگشایی نمی‌شود؛ O3 و DOC-03/K1 تکمیل شده‌اند؛ K3 در حال اعتبارسنجی exact-head است و پس از CI سبز، K4 آغاز می‌شود؛ P4 Heavy UI/TalkBack و Device QA بازند.
