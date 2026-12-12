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

### 1. P1-B — تطبیق قطعی، replay و چرخه بازبینی ژورنال
**دامنه:** matcher و lifecycle فقط با identity/ticket معتبر.
- تطبیق دقیق بر پایه account + server + order/deal/position ticket؛ symbol/side/volume/time فقط candidate کمکی باشند.
- duplicate، out-of-order، reconnect replay و event زودرس را idempotent و قابل resolve مجدد کن؛ چند candidate همیشه Ambiguous و فقط در Review نمایش داده شود.
- Initial و Current SL/TP را جدا نگه دار؛ history به‌شکل append-only شامل before/after، زمان و source event باشد.
- Preview تغییرات ژورنال، تأیید/رد/ویرایش کاربر و apply اتمیک؛ هیچ mutation خودکار انجام نشود.
- partial close و چند deal خروجی را بدون عبور مجموع حجم از حجم اولیه مدیریت کن؛ R اولیه فقط از Initial values محاسبه شود.
- تمام نیازهای Room/backup این گروه یک‌جا طراحی و در یک migration پیاده شوند؛ فیلدهای semantic price inbox و import guard نیز در همین طراحی لحاظ شوند.
**وضعیت:** بخش persistence فعلاً Blocked است؛ migration fixtureها و سازگاری restore نسخه قبلی در Fast Gate شکست داشته‌اند. پس از دو چرخه ناموفق، علت باید با کوچک‌کردن دامنه مستقل شود؛ تکرار همان تغییر بدون علت تازه ممنوع است.

### 4. P4 — انسجام UI/UX و پوشش کیفیت Native
**دامنه:** بستن ناوبری و stateهای واقعی در تمام مقصدهای اصلی، بدون ادعای جایگزینی QA دستگاه.
- route inventory را با `AppDestination` و `AppNavigation` تطبیق بده؛ route مستقل Welcome باید از Settings قابل بازگشایی باشد و Back/Skip فقط به صفحه قبلی برگردد؛ هیچ setup ذخیره‌شده‌ای overwrite نشود.
- Loading فقط تا رسیدن داده واقعی نمایش داده شود؛ Empty برای نبود داده ثبت‌شده باشد؛ archived habit history و active focus session به‌اشتباه Empty تلقی نشوند؛ خطای Backup/Restore و busy state پیام semantic و کنترل تکرار عملیات داشته باشند.
- برای Planner، Life، Calendar/Personal، Wellness، Trading/MT5 Inbox، Reports، Backup، Settings و Onboarding، actionهای اصلی testTag پایدار و حالت‌های Disabled/Permission-denied/Success/Failure با پیام روشن حفظ شوند؛ Empty هرگز به معنی انجام‌شدن فعالیت نیست.
- تست‌های Compose موجود و جدید باید RTL/LTR، اعداد مالی LTR، فونت 1.0/1.3/1.8 و TalkBack semantics را با assert معنادار پوشش دهند؛ Heavy suite شامل full destination matrix و screenshot review است.
- Debug APK unsigned فقط با provenance دقیق CI؛ نه CI و نه APK جایگزین پذیرش فیزیکی Galaxy A53 نیست.
**پذیرش:** Fast Gate سبز روی exact head؛ Heavy UI suite طبق سیاست روی SHA معتبر؛ Galaxy A53 فقط با اقدام مالک.

### 5. DOC-03 / K1 — سازگاری و اعتبارسنجی مستندات
**دامنه:** docs-sync منبع واحد وضعیت و schema باشد.
- README، FEATURES، STATUS و PLAN در schema version، milestone state و محصول Offline-first سازگار بمانند.
- validator محلی در Fast Gate نسخه Room و full-app backup codec را از سورس استخراج و با README دو زبانه، FEATURES، STATUS و BUILD_AND_TEST تطبیق دهد؛ milestone IDs/stateها و parity آدرس donation را هم بررسی کند.
- منطق parsing و policy در helperهای خالص و مستقل از IO باشد؛ regression برای version mismatch، source constant ambiguity، milestone range/state drift و wallet mismatch در همان Fast Gate اجرا شود.
- لینک‌های نسبی در docs gate باقی بمانند؛ PR/SHA existence فقط در Heavy validation بررسی شود؛ living docs فقط وضعیت جاری را نشان دهند.
**پذیرش:** baseline واقعی سبز؛ هر drift واقعی به فایل دقیق اشاره کند و fail شود؛ تغییر script، unit tests، validator و docs در یک گروه.

### 6. K3 — صحت گزارش‌ها و فرمول‌ها
**دامنه:** صحت آمار فقط بر داده‌های بسته‌شده و ثبت‌شده، در هر گروه account + explicit P/L currency؛ هیچ تبدیل ارز، balance، leverage یا position sizing تخمین زده نشود.
- **P/L metrics:** برد = P/L مثبت؛ باخت = P/L منفی؛ سربه‌سر = صفر؛ win-rate مخرجش همه معاملات بسته دارای P/L معتبر است؛ expectancy = مجموع P/L تقسیم بر همان تعداد؛ profit factor = gross profit ÷ absolute gross loss و در نبود gross loss مقدار null/—.
- **Monetary drawdown:** منحنی تجمعی P/L به ترتیب close-time، high-water mark از صفر، بیشترین افت مطلق از peak؛ درصد drawdown ممنوع چون initial balance معتبر در مدل وجود ندارد.
- **R metrics:** realized R فقط وقتی entry، جهت، stop و exit معتبرند؛ R = حرکت خالص جهت‌دار ÷ فاصله entry تا stop ثبت‌شده. maximum drawdown R از منحنی تجمعی همین Rهای معتبر و با حفظ close order؛ streak فقط از P/Lهای بسته معتبر محاسبه شود؛ win یا breakeven streak را reset می‌کند. تعداد Rهای معتبر جدا از تعداد P/Lهای معتبر نمایش داده شود.
- **Time windows:** هفته/ماه گزارش بر اساس روزهای تقویمی محلی و ZoneId کاربر؛ بازه ۷ روز شامل امروز و شش روز قبل از نیمه‌شب محلی است؛ DST، تغییر نیمه‌شب، داده دقیقاً روی boundary و تمام‌سوابق تست شوند.
- **Sample policy:** در هر گروه حساب/ارز، ۱ تا ۲۹ معامله بسته دارای P/L معتبر هشدار کم‌نمونه؛ صفر معامله = no data؛ ۳۰ به بالا بدون هشدار. هشدار توصیفی است، نه پیش‌بینی یا تضمین.
- تست‌های synthetic/property برای invariantهای count، gross/net، expectancy، profit factor، ordering، unknown currency، missing SL، DST gap/overlap و boundary. هیچ مقایسه‌ای بین currencyهای متفاوت یا unknown انجام نشود.
- Breakdownهای symbol و weekday از داده ثبت‌شده؛ session فقط با ورودی صریح و مستند، نه inference از ساعت بروکر یا بازار. Heatmap و آمار پیشرفته‌تر در L3 جدا می‌ماند.
**پذیرش:** Fast Gate سبز؛ فرمول‌ها و sample policy مستند؛ مقادیر غایب null/—؛ currencyها جدا؛ هیچ balance یا درصد DD ساختگی.

### 7. K4 — تاب‌آوری Backup و Restore
- corrupt/truncated/wrong-password/large dataset/interrupted restore/old-version cases را پوشش بده.
- atomicity و crash recovery را تضمین کن؛ فایل ناقص جایگزین آخرین backup سالم نشود.
- backward compatibility و عدم حذف فیلدهای ناشناخته در restore را با fixtureهای نسخه‌دار تست کن.

### 8. K6 — تقویم جلالی و ارقام فارسی
- تبدیل تاریخ/نمایش جلالی، ارقام فارسی و ورودی مختلط را با مرز روز، leap year و timezone تست کن.
- اگر dependency جدید لازم شد، قبل از افزودن آن ADR و approval لازم است.

### 9. L1-L2 — Playbook و روان‌شناسی ژورنال
- setupهای کاربرساخته، rule checklist نرم، setup tags و خلاصه عملکرد هر setup را اضافه کن؛ ناقص‌بودن checklist هرگز ذخیره معامله را مسدود نکند.
- emotion قبل/بعد، mistake tags و plan-adherence را اختیاری و محلی ثبت کن.
- تمام فیلدهای Room این گروه با هم طراحی و در یک migration واحد پیاده شوند؛ snapshot، preservation، backup bump و restore سازگار اجباری.
- تست کن رکورد قدیمی بدون tag/emotion معتبر بماند و آمار کم‌نمونه هشدار دهد.

### 10. L3 — آمار حرفه‌ای ژورنال
- expectancy، profit factor، max drawdown بر حسب R، streak و breakdown نماد/session/weekday را از داده ثبت‌شده محاسبه کن.
- heatmap ساعت×روز با timezone محلی و minimum-sample warning؛ نتیجه خالی/نامعتبر صریح باشد.
- property/edge tests و توضیح فرمول‌ها را اضافه کن.

### 11. L4 + L6 — فیلتر، خروجی و جست‌وجوی محلی
- saved filters برای نماد/تاریخ/setup/session/account و ترکیب فیلترها.
- export CSV/Markdown فقط از طریق SAF و با preview/redaction مناسب.
- جست‌وجوی notes/tags/symbol با Persian normalization برای ی/ي، ک/ك، ارقام و ZWNJ؛ بدون network.
- هر تغییر Room در این گروه یک migration تجمیعی و تست سازگاری واحد داشته باشد.

### 12. M1-M2 — قوانین ریسک و پیگیری Prop Firm
- حد ضرر روزانه/هفتگی، حداکثر معامله و cooldown به‌صورت ruleهای user-defined و هشدار محلی.
- پروفایل Prop Firm فقط دستی؛ thresholdهای daily/overall drawdown و هشدار با منبع ورودی نمایش داده شوند.
- هیچ سفارش یا پوزیشن اجرا/تغییر نمی‌شود و هیچ عدد فرضی ساخته نمی‌شود.

### 13. M3-M4 — metadata و چندحسابی محلی
- account/instrument metadata فقط user-entered و nullable؛ منبع و زمان تأیید مشخص باشد.
- position sizing تا تکمیل balance/equity، tick/contract size، tick value، lot step/min/max و currency معتبر disabled بماند.
- محاسبه فقط با metadata کامل، synthetic fixtures و rounding/currency-unavailable tests فعال شود.
- چندحسابی و currency isolation را در repository/reporting و backup تست کن؛ credentials ممنوع.

### 14. N1-N3 — بینش و مرور هفتگی آفلاین
- correlation توصیفی sleep/habit/focus/hydration با trade outcomes، minimum sample و missing-data policy.
- readiness/discipline score با formula versioned و وزن‌های قابل تنظیم و bounded.
- weekly review محلی و قابل ویرایش؛ timezone و داده ناقص صریح؛ هیچ medical advice یا causal claim تولید نشود.

### 15. O1 — قفل محلی اپ
- USE_BIOMETRIC با fallback PIN محلی، timeout و fail-closed رفتار کند؛ هیچ biometric data یا secret ذخیره نشود.
- biometric unavailable/enrollment changed، background/resume و recovery tests؛ permission rationale/revoke guidance.

### 16. O2 — Widget، quick capture و Tile
- Today/Next task snapshot با empty/stale state؛ quick capture فقط task یا trade note.
- Quick Settings Tile فقط navigation یا quick capture بی‌خطر؛ هیچ order action یا متن حساس روی lock screen.
- process death، update و privacy tests؛ permission جدید اضافه نشود.

### 17. O3 — ساعت سشن‌ها
- London/New York/Tokyo/Tehran بر اساس IANA ZoneId و DST داده دستگاه؛ Tehran timezone مستقل و اختلاف broker server user-configurable.
- DST transition، نیمه‌شب و تغییر timezone با unit tests؛ بدون market data یا network.

### 18. O4 — Tablet/Foldable و تنظیمات حرکتی
- window size classes، fold/unfold، multi-window و adaptive navigation.
- dynamic color opt-in با contrast semantic؛ reduced-motion preference رعایت شود.
- RTL/LTR و font scale در Heavy UI suite پوشش داده شود.

### 19. O6 — پشتیبان‌گیری زمان‌بندی‌شده
- WorkManager محلی و بدون foreground service؛ SAF URI با grant قابل revoke و recovery.
- atomic temp/replace، آخرین backup status و هشدار عدم پشتیبان برای N روز.
- retry/process death/reboot/storage full/SAF revoke/restore tests؛ بدون INTERNET.

### 20. O7 — یادآور زمینه‌ای
- ruleهای opt-in از داده محلی و rate-limited؛ quiet hours، dedupe، timezone و notification channel.
- snooze/disable/revoke tests؛ reminder هیچ‌وقت completion را ثبت نکند.

## Blocked / Needs-User

- **Local data deletion:** پاک‌سازی کامل داده‌های Room در این گروه ارائه نمی‌شود؛ پیش از پیاده‌سازی به طراحی جداگانه برای تأیید صریح، پشتیبان‌گیری و بازیابی نیاز دارد.
- **P1-B persistence:** Inbox semantic-price migration و Backup compatibility همچنان Blocked است؛ Position Modified فقط در لایه domain parse می‌شود و تا migration سازگار ذخیره نمی‌شود؛ همان علت migration/restore دوباره تکرار نشود.
- **K2:** فقط با دستور مالک در Release preparation و Heavy suite.
- **K5 و QA فیزیکی:** Galaxy A53 و دسترسی‌های واقعی، فقط توسط مالک.
- **L5:** پیوست screenshot تا ADR اندازه/backup و تأیید مالک متوقف است.
- **N4:** permissionهای اضافی Health Connect نیازمند rationale، بررسی Play declaration و approval کتبی.
- **O5:** encryption-at-rest فقط ADR و تصمیم کتبی مالک؛ هیچ dependency یا schema change تا آن زمان.
- **BRANCH-01 ref deletion، main ruleset/security settings، Release edits، signing و Play Store:** مالک‌محور.
- **Q-U:** پس از Release Candidate و approval کتبی؛ در این برنامه اجرایی نیستند.

## اقدام بعدی
P1-B persistence همچنان Blocked است و بدون علت ریشه‌ای مستقل بازگشایی نمی‌شود؛ P4 برای Heavy UI/TalkBack و Device QA باز است؛ گروه اجرایی جاری DOC-03/K1 است.
