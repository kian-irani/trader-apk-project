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

### 1. L4 + L6 — فیلتر، خروجی و جست‌وجوی محلی
- saved filters برای نماد/تاریخ/setup/session/account و ترکیب فیلترها.
- export CSV/Markdown فقط از طریق SAF و با preview/redaction مناسب.
- هسته `PersianTextNormalizer` برای ی/ي، ک/ك، ارقام، اعراب و ZWNJ در domain موجود است؛ آن را به جست‌وجوی notes/tags/symbol و saved filters متصل کن؛ بدون network.
- هر تغییر Room در این گروه یک migration تجمیعی و تست سازگاری واحد داشته باشد.

### 2. M1-M2 — قوانین ریسک و پیگیری Prop Firm
- `TradeRiskRuleEvaluator` برای daily loss، max trades/day و cooldown در domain موجود است؛ wiring به DataStore، rule editor، bannerهای Trading/Today و تست rehydrate لازم است؛ weekly loss و Prop Firm profile هنوز open هستند.
- پروفایل Prop Firm فقط دستی؛ thresholdهای daily/overall drawdown و هشدار با منبع ورودی نمایش داده شوند.
- هیچ سفارش یا پوزیشن اجرا/تغییر نمی‌شود و هیچ عدد فرضی ساخته نمی‌شود.

### 3. M3-M4 — metadata و چندحسابی محلی
- account/instrument metadata فقط user-entered و nullable؛ منبع و زمان تأیید مشخص باشد.
- position sizing تا تکمیل balance/equity، tick/contract size، tick value، lot step/min/max و currency معتبر disabled بماند.
- محاسبه فقط با metadata کامل، synthetic fixtures و rounding/currency-unavailable tests فعال شود.
- چندحسابی و currency isolation را در repository/reporting و backup تست کن؛ credentials ممنوع.

### 4. N1-N3 — بینش و مرور هفتگی آفلاین
- correlation توصیفی sleep/habit/focus/hydration با trade outcomes، minimum sample و missing-data policy.
- readiness/discipline score با formula versioned و وزن‌های قابل تنظیم و bounded.
- weekly review محلی و قابل ویرایش؛ timezone و داده ناقص صریح؛ هیچ medical advice یا causal claim تولید نشود.

### 5. O1 — قفل محلی اپ
- `AppLockPolicy` هسته lockout/backoff، timeout، clock rollback و PIN validation را دارد؛ BiometricPrompt، hash امن PIN با API پلتفرم، نگهداری state، Permission Center و مسیر recovery هنوز open هستند؛ هیچ biometric data یا plaintext PIN ذخیره نشود.
- biometric unavailable/enrollment changed، background/resume و recovery tests؛ permission rationale/revoke guidance.

### 6. O2 — Widget، quick capture و Tile
- Today/Next task snapshot با empty/stale state؛ quick capture فقط task یا trade note.
- Quick Settings Tile فقط navigation یا quick capture بی‌خطر؛ هیچ order action یا متن حساس روی lock screen.
- process death، update و privacy tests؛ permission جدید اضافه نشود.


### 7. O4 — Tablet/Foldable و تنظیمات حرکتی
- window size classes، fold/unfold، multi-window و adaptive navigation.
- dynamic color opt-in با contrast semantic؛ reduced-motion preference رعایت شود.
- RTL/LTR و font scale در Heavy UI suite پوشش داده شود.

### 8. O6 — پشتیبان‌گیری زمان‌بندی‌شده
- WorkManager محلی و بدون foreground service؛ SAF URI با grant قابل revoke و recovery.
- atomic temp/replace، آخرین backup status و هشدار عدم پشتیبان برای N روز.
- retry/process death/reboot/storage full/SAF revoke/restore tests؛ بدون INTERNET.

### 9. O7 — یادآور زمینه‌ای
- ruleهای opt-in از داده محلی و rate-limited؛ quiet hours، dedupe، timezone و notification channel.
- snooze/disable/revoke tests؛ reminder هیچ‌وقت completion را ثبت نکند.

## Blocked / Needs-User

- **Local data deletion:** پاک‌سازی کامل داده‌های Room در این گروه ارائه نمی‌شود؛ پیش از پیاده‌سازی به طراحی جداگانه برای تأیید صریح، پشتیبان‌گیری و بازیابی نیاز دارد.
- **P1-B persistence:** Room/Backup wiring برای semantic price، exact identity، partial-close fills و Initial/Current SL/TP همچنان Blocked است؛ migrationهای 7→8 و 8→9 و decode نسخه قدیمی Backup سه root-cause مستقل دارند؛ patch قبلی تکرار نشود و فقط پس از جداسازی fixture-level علت‌ها بازگشایی شود.
- **P4 / K2 UI acceptance:** تغییرهای پایه route/state و RTL/font-scale در main هستند؛ full destination matrix، Roborazzi و TalkBack در Heavy validation فقط برای release preparation اجرا می‌شوند؛ Galaxy A53 و TalkBack واقعی Needs-User/مالک‌محور است؛ تا پیش از آن QA دستگاه Done نمی‌شود.
- **K2:** فقط با دستور مالک در Release preparation و Heavy suite.
- **K5 و QA فیزیکی:** Galaxy A53 و دسترسی‌های واقعی، فقط توسط مالک.
- **L5:** پیوست screenshot تا ADR اندازه/backup و تأیید مالک متوقف است.
- **N4:** permissionهای اضافی Health Connect نیازمند rationale، بررسی Play declaration و approval کتبی.
- **O5:** encryption-at-rest فقط ADR و تصمیم کتبی مالک؛ هیچ dependency یا schema change تا آن زمان.
- **BRANCH-01 ref deletion، main ruleset/security settings، Release edits، signing و Play Store:** مالک‌محور.
- **Q-U:** پس از Release Candidate و approval کتبی؛ در این برنامه اجرایی نیستند.

## اقدام بعدی
L3 statistics v2 تکمیل شد؛ P1-B persistence همچنان تا جداسازی مستقل خطاهای migration/backup Blocked است و P4 Heavy/TalkBack و Galaxy A53 در گروه پذیرش مالک‌محور می‌مانند؛ گروه اجرایی بعدی L4 + L6 است.
