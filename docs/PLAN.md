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

### 1. P1-A — تکمیل grammar و هویت رویدادهای MT5
**دامنه:** مدل و parser مستقل از Room برای Order، Deal و Position Modified.
- Account login، alias کاربر و server هویت‌های جدا باشند؛ server فقط از metadata صریح اعلان/عنوان معتبر استخراج شود و در نبود آن Unknown بماند.
- عنوان و متن اعلان فقط پس از عبور هر دو consent gate خوانده شوند؛ raw text، login کامل و title خام وارد log، Room یا backup نشوند.
- grammar صریح Position Modified را برای تغییر هم‌زمان/مجزای SL و TP پیاده کن؛ Modified Order هرگز Position Modified تلقی نشود.
- سه حالت SL/TP یعنی Unspecified، Set(value) و Remove(0 صریح) را مستقل مدل کن؛ مقدار غایب به صفر تبدیل نشود.
- حجم سفارش، حجم deal، حجم بسته‌شده و حجم باقی‌مانده را مستقل نگه دار؛ partial close به close کامل تبدیل نشود.
- event model نوع‌دار، diagnostics محدود و ماتریس parser مثبت/منفی/تکراری/چندخطی/عدد نامعتبر را تکمیل کن.
**پذیرش:** parser و tests مستقل از Room؛ نبود یا ابهام identity باعث Reject/Pending شود، نه auto-match؛ هیچ داده خام حساس ذخیره نشود.

### 2. P1-B — تطبیق قطعی، replay و چرخه بازبینی ژورنال
**دامنه:** matcher و lifecycle فقط با identity/ticket معتبر.
- تطبیق دقیق بر پایه account + server + order/deal/position ticket؛ symbol/side/volume/time فقط candidate کمکی باشند.
- duplicate، out-of-order، reconnect replay و event زودرس را idempotent و قابل resolve مجدد کن؛ چند candidate همیشه Ambiguous و فقط در Review نمایش داده شود.
- Initial و Current SL/TP را جدا نگه دار؛ history به‌شکل append-only شامل before/after، زمان و source event باشد.
- Preview تغییرات ژورنال، تأیید/رد/ویرایش کاربر و apply اتمیک؛ هیچ mutation خودکار انجام نشود.
- partial close و چند deal خروجی را بدون عبور مجموع حجم از حجم اولیه مدیریت کن؛ R اولیه فقط از Initial values محاسبه شود.
- تمام نیازهای Room/backup این گروه یک‌جا طراحی و در یک migration پیاده شوند؛ فیلدهای semantic price inbox و import guard نیز در همین طراحی لحاظ شوند.
**وضعیت:** بخش persistence فعلاً Blocked است؛ migration fixtureها و سازگاری restore نسخه قبلی در Fast Gate شکست داشته‌اند. پس از دو چرخه ناموفق، علت باید با کوچک‌کردن دامنه مستقل شود؛ تکرار همان تغییر بدون علت تازه ممنوع است.

### 3. P2 — موتور قالب و تولید خودکار برنامه
**دامنه:** template catalog، generator، preview و regeneration آفلاین.
- مدل Typed برای بیداری/خواب، روزهای فعال، تمرین/استراحت، روز معاملاتی/بدون معامله، timezone، پنجره بازار، تعهد ثابت و provenance هر Activity.
- قالب‌های versioned برای Trading، No-trade، Practice/Backtest، Pre/Post-market، Rest و Personal؛ ویرایش نسخه کاربر، پیش‌فرض داخلی را mutate نکند.
- generator قطعی با یک ورودی و نسخه قالب یکسان؛ constraints خواب/خانواده/تعهد ثابت، conflict detection و گزارش دلیل جابه‌جایی.
- Preview قابل ویرایش و Apply اتمیک؛ Cancel هیچ تغییری ندهد.
- regeneration فقط آیتم‌های generated آینده و دست‌نخورده را تغییر دهد؛ Completed، Skipped، Historical، Manual و Personal محافظت شوند.
- reminder با ID پایدار reconcile شود؛ DST، نیمه‌شب، هفته شنبه‌محور، timezone و duplicate تست شوند.
**پذیرش:** هیچ اینترنت/AI/market feed؛ حفظ تاریخچه و داده شخصی؛ testهای domain/repository و در صورت تغییر Room یک migration واحد.

### 4. P3 — Welcome، onboarding و Settings یکپارچه
**دامنه:** مسیر راه‌اندازی قابل‌برگشت و تنظیمات با منبع حقیقت واحد.
- Welcome و tour برای Life Planner، Journal و قابلیت‌های اختیاری؛ فارسی/انگلیسی، RTL/LTR و قابل Skip.
- Wizard برای profile، routine، timezone، training، trading windows و انتخاب template؛ Back/Next/Skip/Resume و process recreation.
- permissionها فقط پس از rationale و هنگام استفاده؛ ردکردن MT5/Health/Notification مانع هسته Life Planner نشود.
- generated-plan preview پیش از Confirm؛ ذخیره تنظیمات و برنامه به‌صورت atomic؛ ورود مجدد Welcome تنظیمات موجود را overwrite نکند.
- Settings گروه‌بندی‌شده با Typed DataStore و Repository واحد؛ reset preferences/template/user data مستقل و پاک‌سازی داده نیازمند تأیید باشد.
- Permission Center وضعیت واقعی، rationale، مسیر بازکردن تنظیمات Android و revoke handling را نمایش دهد؛ هیچ permission تازه‌ای بدون owner approval.
**پذیرش:** تست state/process recreation، عدم overwrite و عدم پاک‌سازی ضمنی؛ همه رشته‌ها در fa/en resources.

### 5. P4 — انسجام UI/UX و پوشش کیفیت Native
**دامنه:** یکپارچگی مقصدها و stateهای قابل استفاده.
- navigation/screen inventory را با کد فعلی تطبیق بده؛ duplicate headers/tabs، dead ends و کنترل بی‌عملکرد حذف شوند.
- Design System مشترک در Planner، Calendar، Personal، Wellness، Trading، Reports، MT5 Inbox، Backup، Settings و Onboarding.
- برای هر screen حالت‌های Loading/Empty/Error/Disabled/Permission denied/No data/Success و مسیر شروع روشن.
- تست Compose/domain برای جریان‌های اصلی، فارسی/انگلیسی، RTL/LTR، اعداد مالی، font scale و TalkBack semantics در Heavy suite.
- Debug APK unsigned با provenance از CI قابل‌دریافت شود؛ APK یا CI معادل device QA یا Release نیست.
**پذیرش:** Fast Gate سبز؛ Heavy UI suite طبق سیاست اجرا؛ پذیرش فیزیکی Galaxy A53 فقط توسط مالک.

### 6. REPO-01 — بازنشستگی Legacy از مخزن
**دامنه:** تکمیل dependency proof برای NATIVE-14 و جابه‌جایی یکپارچه.
- workflowهای build/release/phase/heavy و تمام scriptها را برای مصرف‌کننده‌های Legacy archive paths نقشه‌برداری کن.
- ده suite تاریخی، Web/PWA، Android asset mirror، helperها و workflow قدیمی را فقط پس از صفرشدن ارجاعات فعال به docs/archive/legacy-web منتقل کن.
- require/importها را به مسیر آرشیو تثبیت کن؛ runner مستقل از working directory و path-filtered regression را نگه دار.
- validatorها و docs را هم‌زمان اصلاح کن؛ هیچ suite خاموش یا تضعیف نشود.
**پذیرش:** صفر ارجاع فعال به مسیر قدیمی در APK/build/CI، Fast Gate و workflow policy tests سبز.

### 7. DOC-03 / K1 — سازگاری و اعتبارسنجی مستندات
**دامنه:** docs-sync منبع واحد وضعیت و schema باشد.
- README، FEATURES، STATUS و PLAN در schema version، milestone state و محصول Offline-first سازگار بمانند.
- validator محلی در Fast Gate اختلاف schema/milestone و parity donation address را تشخیص دهد؛ بررسی PR/SHA فقط در Heavy باقی بماند.
- لینک‌ها و مسیرهای تغییرکرده را در صورت تغییر ساختار اصلاح کن؛ living docs فقط وضعیت جاری را نشان دهند.
**پذیرش:** validator برای drift واقعی fail و برای وضعیت صحیح pass شود؛ تغییر script و fixture در یک گروه.

### 8. K3 — صحت گزارش‌ها و فرمول‌ها
- R، win rate، expectancy، profit factor، P/L گروه‌بندی‌شده، drawdown بر حسب R، streak و مرزهای روز/هفته را با synthetic/property tests بررسی کن.
- timezone/DST، داده خالی/نامعتبر، currencyهای متفاوت و حداقل sample size را پوشش بده.
- فرمول هر شاخص و معنای ورودی/خروجی را مستند کن؛ هیچ داده یا balance ناموجود تخمین زده نشود.

### 9. K4 — تاب‌آوری Backup و Restore
- corrupt/truncated/wrong-password/large dataset/interrupted restore/old-version cases را پوشش بده.
- atomicity و crash recovery را تضمین کن؛ فایل ناقص جایگزین آخرین backup سالم نشود.
- backward compatibility و عدم حذف فیلدهای ناشناخته در restore را با fixtureهای نسخه‌دار تست کن.

### 10. K6 — تقویم جلالی و ارقام فارسی
- تبدیل تاریخ/نمایش جلالی، ارقام فارسی و ورودی مختلط را با مرز روز، leap year و timezone تست کن.
- اگر dependency جدید لازم شد، قبل از افزودن آن ADR و approval لازم است.

### 11. L1-L2 — Playbook و روان‌شناسی ژورنال
- setupهای کاربرساخته، rule checklist نرم، setup tags و خلاصه عملکرد هر setup را اضافه کن؛ ناقص‌بودن checklist هرگز ذخیره معامله را مسدود نکند.
- emotion قبل/بعد، mistake tags و plan-adherence را اختیاری و محلی ثبت کن.
- تمام فیلدهای Room این گروه با هم طراحی و در یک migration واحد پیاده شوند؛ snapshot، preservation، backup bump و restore سازگار اجباری.
- تست کن رکورد قدیمی بدون tag/emotion معتبر بماند و آمار کم‌نمونه هشدار دهد.

### 12. L3 — آمار حرفه‌ای ژورنال
- expectancy، profit factor، max drawdown بر حسب R، streak و breakdown نماد/session/weekday را از داده ثبت‌شده محاسبه کن.
- heatmap ساعت×روز با timezone محلی و minimum-sample warning؛ نتیجه خالی/نامعتبر صریح باشد.
- property/edge tests و توضیح فرمول‌ها را اضافه کن.

### 13. L4-L6 — فیلتر، خروجی و جست‌وجوی محلی
- saved filters برای نماد/تاریخ/setup/session/account و ترکیب فیلترها.
- export CSV/Markdown فقط از طریق SAF و با preview/redaction مناسب.
- جست‌وجوی notes/tags/symbol با Persian normalization برای ی/ي، ک/ك، ارقام و ZWNJ؛ بدون network.
- هر تغییر Room در این گروه یک migration تجمیعی و تست سازگاری واحد داشته باشد.

### 14. M1-M2 — قوانین ریسک و پیگیری Prop Firm
- حد ضرر روزانه/هفتگی، حداکثر معامله و cooldown به‌صورت ruleهای user-defined و هشدار محلی.
- پروفایل Prop Firm فقط دستی؛ thresholdهای daily/overall drawdown و هشدار با منبع ورودی نمایش داده شوند.
- هیچ سفارش یا پوزیشن اجرا/تغییر نمی‌شود و هیچ عدد فرضی ساخته نمی‌شود.

### 15. M3-M4 — metadata و چندحسابی محلی
- account/instrument metadata فقط user-entered و nullable؛ منبع و زمان تأیید مشخص باشد.
- position sizing تا تکمیل balance/equity، tick/contract size، tick value، lot step/min/max و currency معتبر disabled بماند.
- محاسبه فقط با metadata کامل، synthetic fixtures و rounding/currency-unavailable tests فعال شود.
- چندحسابی و currency isolation را در repository/reporting و backup تست کن؛ credentials ممنوع.

### 16. N1-N3 — بینش و مرور هفتگی آفلاین
- correlation توصیفی sleep/habit/focus/hydration با trade outcomes، minimum sample و missing-data policy.
- readiness/discipline score با formula versioned و وزن‌های قابل تنظیم و bounded.
- weekly review محلی و قابل ویرایش؛ timezone و داده ناقص صریح؛ هیچ medical advice یا causal claim تولید نشود.

### 17. O1 — قفل محلی اپ
- USE_BIOMETRIC با fallback PIN محلی، timeout و fail-closed رفتار کند؛ هیچ biometric data یا secret ذخیره نشود.
- biometric unavailable/enrollment changed، background/resume و recovery tests؛ permission rationale/revoke guidance.

### 18. O2 — Widget، quick capture و Tile
- Today/Next task snapshot با empty/stale state؛ quick capture فقط task یا trade note.
- Quick Settings Tile فقط navigation یا quick capture بی‌خطر؛ هیچ order action یا متن حساس روی lock screen.
- process death، update و privacy tests؛ permission جدید اضافه نشود.

### 19. O3 — ساعت سشن‌ها
- London/New York/Tokyo/Tehran بر اساس IANA ZoneId و DST داده دستگاه؛ Tehran timezone مستقل و اختلاف broker server user-configurable.
- DST transition، نیمه‌شب و تغییر timezone با unit tests؛ بدون market data یا network.

### 20. O4 — Tablet/Foldable و تنظیمات حرکتی
- window size classes، fold/unfold، multi-window و adaptive navigation.
- dynamic color opt-in با contrast semantic؛ reduced-motion preference رعایت شود.
- RTL/LTR و font scale در Heavy UI suite پوشش داده شود.

### 21. O6 — پشتیبان‌گیری زمان‌بندی‌شده
- WorkManager محلی و بدون foreground service؛ SAF URI با grant قابل revoke و recovery.
- atomic temp/replace، آخرین backup status و هشدار عدم پشتیبان برای N روز.
- retry/process death/reboot/storage full/SAF revoke/restore tests؛ بدون INTERNET.

### 22. O7 — یادآور زمینه‌ای
- ruleهای opt-in از داده محلی و rate-limited؛ quiet hours، dedupe، timezone و notification channel.
- snooze/disable/revoke tests؛ reminder هیچ‌وقت completion را ثبت نکند.

## Blocked / Needs-User

- **P1-B persistence:** Inbox semantic-price migration و Backup compatibility تا رفع علت‌های migration/restore Blocked است؛ بیش از دو چرخه اصلاح برای همان علت انجام نشود.
- **K2:** فقط با دستور مالک در Release preparation و Heavy suite.
- **K5 و QA فیزیکی:** Galaxy A53 و دسترسی‌های واقعی، فقط توسط مالک.
- **L5:** پیوست screenshot تا ADR اندازه/backup و تأیید مالک متوقف است.
- **N4:** permissionهای اضافی Health Connect نیازمند rationale، بررسی Play declaration و approval کتبی.
- **O5:** encryption-at-rest فقط ADR و تصمیم کتبی مالک؛ هیچ dependency یا schema change تا آن زمان.
- **BRANCH-01 ref deletion، main ruleset/security settings، Release edits، signing و Play Store:** مالک‌محور.
- **Q-U:** پس از Release Candidate و approval کتبی؛ در این برنامه اجرایی نیستند.

## اقدام بعدی
شروع با گروه P1-A؛ گروه P1-B در وضعیت Blocked می‌ماند و پس از آن P2 اجرا می‌شود.
