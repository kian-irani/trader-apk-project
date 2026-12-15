# فهرست قابلیت‌ها — وضعیت Native

> بازبینی: 2026-12-15  
> این سند بین قابلیت ادغام‌شده، پذیرش باز و برنامه‌ریزی‌شده تمایز می‌گذارد. وجود کد به‌تنهایی اثبات کیفیت یا تکمیل محصول نیست.

## راهنمای وضعیت

- **Integrated:** کد Native در main ادغام شده است.
- **Partial / QA open:** پیاده‌سازی پایه وجود دارد، اما معیار UX، Device QA یا پذیرش نهایی باز است.
- **Planned:** هنوز نباید به‌عنوان قابلیت تحویل‌شده معرفی شود.
- **Out of scope:** در هدف محصول نیست.

## پلتفرم و زیرساخت

| قابلیت | وضعیت | توضیح |
|---|---|---|
| Android app runtime | Integrated | Kotlin/Compose؛ `NativeMainActivity` تنها launcher |
| WebView / JavaScript Bridge | Removed from Android runtime | Legacy source و ۱۰ suite فقط زیر docs/archive/legacy-web؛ build/release/Heavy آن‌ها را از مسیر آرشیو اجرا می‌کنند؛ هیچ WebView یا asset mirror در APK نیست |
| Room / DataStore | Integrated | Room schema v15 با migration افزایشی 14→15 و snapshotهای پیوستهٔ 1..15 تولیدشده فقط با KSP؛ پروفایل‌های حساب/ابزار و لینک nullable معامله به‌صورت local-only اضافه شده‌اند؛ full-app backup codec v12 پروفایل‌های حساب/ابزار و referenceهای معامله را ذخیره می‌کند و decode سازگار نسخه‌های قبلی v1 تا v11 را حفظ می‌کند؛ تست‌های encrypted restore و v1–v11 compatibility در Fast Gate روی SHA دقیق تأیید شده‌اند؛ repository mapping/persistence و رابط دوزبانهٔ ایجاد/ویرایش/بایگانی و confirmation profile ادغام شده‌اند؛ trade-editor active/confirmed profile selection، fail-closed advisory sizing preview و multi-account reporting با stable profile-ID grouping، legacy alias fallback و جداسازی currency ادغام شده‌اند؛ state قفل/PIN و تصاویر معامله در backup وارد نمی‌شوند |
| Offline/local-first | Architecture baseline | Backend و Cloud Sync جزو MVP نیستند |
| Onboarding / Settings | Complete | Welcome tour مستقل، wizard resumable، انتخاب template و preview واقعی generator، ذخیره template ID، Settings گروه‌بندی‌شده، reset تأییدشده preferences و Permission Center opt-in ادغام شده‌اند؛ حذف داده‌های Room خارج از دامنه است |
| Module registry | Complete | Registry واحد برای ۹ ماژول، validation شناسه‌ها، ترمیم DataStore قدیمی، dependency-aware Settings/Onboarding، navigation gating، پیام دقیق وابستگی‌ها و تست‌های مسیر/بازیابی state؛ حذف داده انجام نمی‌شود |
| Design system | Partial; P4 in progress | `TraderStateHost` قرارداد مشترک state با semantics و testTag پایدار را در Planner/Checklist/Life/Wellness/Reports/Trading list فراهم می‌کند؛ Empty و NoData جدا هستند؛ Welcome guide از Settings قابل بازگشایی و Backup busy/error دارد؛ adoption سایر مقصدها، Heavy/TalkBack و Device QA باز است |
| Navigation iconography | Integrated | مقصدهای primary و secondary از Material vector ImageVector استفاده می‌کنند؛ متن glyph/کاراکتر در bottom navigation حذف شده است |
| UI localization | Partial; UI-I18N in progress | Navigation و Wellness و Life/Sleep/Habits/Reminders از resources جفت‌شدهٔ English/Persian استفاده می‌کنند؛ settings.localeTag Android Resources/LocalContext و RTL/LTR را هم‌زمان تنظیم می‌کند؛ scanner scope به Navigation + Wellness + Life گسترش یافته؛ Dashboard و سایر screenها و full-tree gate باز هستند |
| Adaptive layouts | Blocked; O4 blocked | Material3 Navigation Suite در dependency baseline پین‌شده موجود نیست؛ نسخهٔ adaptive 1.3.0 نیازمند AGP 9.1/compileSdk 37 است، بنابراین جایگزین سازگار با compileSdk 36/AGP 8.13 باید بدون ارتقای toolchain طراحی و تست شود |
| Motion / reduced motion | Partial; UI-MOTION in progress | ترجیح محلی reduceMotion در DataStore و Settings، Observer تنظیم Android Animator duration scale، list entrance، hero progress و skeleton در policy مشترک؛ تست policy/persistence/system observer افزوده شده؛ audit صفحه‌های باقی‌مانده و Heavy UI suite هنوز باز است |
| Accessibility | Partial; UI-A11Y in progress | SettingSwitch با label/state/action واحد، TraderEmptyState گروه‌بندی‌شده و TraderErrorState با polite live region؛ Compose regression مشترک اضافه شد؛ audit صفحه‌ای، font scale 1.8 و TalkBack فیزیکی باز است |
| Screenshot evidence | Partial | فقط دو Roborazzi/Robolectric Compose render با provenance مستند است؛ این‌ها emulator یا physical-device screenshot نیستند؛ سایر PNG/previewها نیازمند audit منشأ هستند |

## زندگی روزمره و بهره‌وری

| قابلیت | وضعیت | توضیح |
|---|---|---|
| Today dashboard | Integrated; UX/device QA open | خلاصه روز، پیشرفت و اقدام بعدی |
| Planner / weekly schedule | Complete | قالب‌های versioned، generator قطعی، wake/sleep/training/trading-window constraints، conflict report، preview اثر reminder، apply اتمیک، regeneration امن آینده و reconcile پایدار با حفاظت ویرایش/disable/snooze ادغام شده‌اند |
| Calendar / events | Integrated; QA open | ناوبری تقویم و رویدادهای شخصی |
| Checklist / daily status | Integrated; QA open | وضعیت روزانه و ثبت اقدام |
| Routines / reminders | Integrated; device QA open | زمان‌بندی محلی، وضعیت‌ها و receiverهای reboot/timezone؛ اتصال قالب‌های روزانه به تولید خودکار برنامه Planned است |
| Built-in planner templates | Integrated; UX/device QA open | روز معاملاتی، بدون معامله، تمرین/Backtest، Pre-market/Post-market، استراحت و شخصی؛ قالب داخلی immutable و قالب کاربر versioned، قابل ویرایش/حذف و ذخیره از فعالیت روز است |
| Automatic planner regeneration | Complete | فقط taskهای آینده و دست‌نخورده همان قالب جایگزین/حذف می‌شوند؛ Completed، Skipped، Manual، Personal و موارد ویرایش‌شده محافظت می‌شوند؛ شناسه یادآور پایدار و reconcile idempotent با حفظ reminder دستی/ویرایش‌شده/خاموش/snoozed |
| Sleep | Integrated; device QA open | واردسازی اختیاری و read-only از Health Connect؛ ثبت دستی خواب مسیر اصلی نیست |
| Habits | Integrated; UX/device QA open | تعریف عادت، ثبت روزانه و تاریخچه |
| Fitness | Integrated; QA open | برنامه تمرین، جلسه و ست |
| Hydration | Integrated; QA open | ثبت و ویرایش آب |
| Nutrition | Integrated; QA open | ثبت اختیاری و user-entered؛ بدون تخمین یا توصیه پزشکی |
| Study / Focus | Integrated; scope extension open | جلسه تمرکز و تاریخچه؛ کتابخانه کامل مطالعه/Pomodoro پیشرفته هنوز برنامه‌ریزی‌شده است |
| Personal tasks / Finance | Integrated; QA open | وظایف، رویدادها و امور مالی شخصی |

## Trading و MT5

| قابلیت | وضعیت | توضیح |
|---|---|---|
| Manual trade journal | Integrated; UX QA open | CRUD محلی و فیلدهای معامله |
| Trade edit dialog content | Integrated; stateless content, host state and callback contracts; TradingScreen wired | فرم/تاریخچهٔ ویرایش معاملهٔ بسته و ثبت قیمت دستی/پاک‌سازی با state/callback تزریقی؛ host state فقط یک dialog معتبر را فعال می‌کند؛ ۱۱ تست direct Compose/host/callback در Fast Gate؛ Dialog-window check فقط Heavy و QA گوشی باز است |
| Trade photo attachments | Integrated; device QA open | Android Photo Picker؛ ذخیره JPEG در app-private storage با حداکثر ۱۶۰۰px و ۲۰ تصویر برای هر معامله؛ metadata و فایل‌ها از full-app backup خارج‌اند؛ حذف و پاک‌سازی orphan تست شده‌اند |
| Trade checklist | Integrated; QA open | چک‌لیست پایدار |
| Risk / R metrics | Integrated; correctness QA open | محاسبات R و اعتبارسنجی جهت SL/TP؛ advisory volume preview فقط با دو profile کامل و منطبق و entry/stop معتبر؛ volume دستی خودکار تغییر نمی‌کند |
| Advisory trade rules | Domain core integrated; settings/banner wiring open | daily loss، max trades/day و cooldown فقط با thresholdهای user-defined؛ UNKNOWN در نبود P/L/currency؛ هشدار محلی و غیرمسدودکننده؛ weekly rule هنوز open |
| Account / P&L currency | Integrated | alias محلی و nullable ISO-4217؛ داده قدیمی نامشخص باقی می‌ماند؛ گروه‌بندی گزارش جداگانه |
| Account / instrument profile management | Partial; CRUD and trade-editor links integrated | پروفایل‌های user-entered با فیلدهای nullable، draft، تأیید صریح مبتنی بر validator، ویرایش و archive؛ trade editor فقط profile فعال/تأییدشده با symbol/currency دقیق را می‌پذیرد و advisory sizing preview را بدون تغییر volume نشان می‌دهد؛ گزارش‌ها با شناسهٔ پایدار profile و P/L currency گروه‌بندی می‌شوند و برای legacy از alias نرمال‌شده استفاده می‌کنند |
| Trading reports | Integrated; K3 + L3 statistics v2 | expectancy/PF، drawdown مطلق P/L و R، loss streak و R معتبر؛ breakdown نماد/سشن/روز؛ heatmap کامل ۷×۲۴ بر پایه زمان بسته‌شدن و timezone انتخابی، خانه‌های خالی صریح و هشدار نمونه کم برای هر سلول/سشن؛ profile-linked accounts با شناسهٔ profile از legacy alias جدا می‌مانند و ارزهای متفاوت هرگز تجمیع نمی‌شوند |
| Market session clocks | Integrated; local-only | ساعت‌های محلی London/New York/Tokyo با IANA/DST، ساعت تهران و broker offset ذخیره‌شده؛ ساعت کاری تقریبی و غیررسمی؛ بدون network یا market data |
| Native MT5 NotificationListener | Implemented; physical lifecycle QA open | Android Notification Access + رضایت داخل برنامه؛ هر دو Gate لازم‌اند |
| MT5 package filter | Implemented; real-device format QA open | فیلتر منبع MetaTrader و دفاع در مرز callback |
| MT5 parser | Partial; normalized semantic parser and structured inbox persistence integrated; physical notification lifecycle QA open | ورودی Unicode/whitespace/case و decimal mark فارسی/عربی در حافظه normalize می‌شود؛ broker symbol prefix/suffix حفظ می‌شود؛ order operation با aliasهای Added/Modified/Canceled/Cancelled/Expired و UNKNOWN/Pending پشتیبانی می‌شود؛ Limit/Stop/Stop Limit و Buy/Sell مستقل parse می‌شوند؛ tail فقط DONE/SL/TP/PROFIT و metadata شناخته‌شده `based on order #ticket` را می‌پذیرد؛ profit با هزارگان معتبر فاصله/کاما و مقادیر مثبت/منفی/صفر parse می‌شود؛ currency فقط در صورت ISO-4217 معتبر نگه داشته می‌شود؛ grouping نامعتبر، suffix ناشناخته یا marker تکمیل تکراری رد می‌شود؛ Market بدون quote به‌صورت `price=null` در صف Pending ذخیره می‌شود؛ Migration 7→8 و Room schema فعلی v15/Backup v12؛ Migrationهای قبلی سازگاری backward را حفظ می‌کنند؛ Position Modified به‌صورت domain event parse می‌شود؛ old/new SL/TP مستقل‌اند و Unspecified، Set(value) و Remove(0 صریح) از هم تفکیک می‌شوند؛ position ticket فقط اگر صریحاً در payload باشد استخراج می‌شود؛ parser domain اکنون `entryPrice` را فقط برای LIMIT، `triggerPrice` را فقط برای STOP و `dealPrice` را برای DEAL جدا می‌کند؛ `executionPrice`، STOP_LIMIT و order type ناشناخته بدون marker/معنای کافی null می‌مانند؛ order/deal ticket در فیلدهای مستقل String نگه داشته می‌شود و `based on order #ticket` به‌عنوان `relatedOrderTicket` صریح استخراج می‌شود؛ ticketهای بلند و صفرهای ابتدایی حفظ و metadata تکراری رد می‌شود؛ Room Inbox رویداد parser را به‌صورت JSON ساختاریافته و بدون متن خام نگه می‌دارد؛ ticketها به‌صورت String بدون حذف صفرهای ابتدایی ثبت می‌شوند؛ Position Modified با old/new SL/TP مستقل برای Review و backup حفظ می‌شود و خودکار journal را تغییر نمی‌دهد |
| MT5 inbox | Partial; structured event + audit fields, dedupe, review/edit/discard and audit trail integrated; physical lifecycle QA open | Room، dedupe، صف review، edit/discard، شناسه‌های صریح ticket و تاریخچه قابل Undo؛ متن خام اعلان هرگز در Room ذخیره نمی‌شود |
| MT5 trade import | Partial; manual import and exact-match full-close path integrated; physical notification lifecycle QA open | ثبت دستی معامله باز/خروج؛ بستن خودکار فقط برای DEAL کامل با حساب و ticket یکتای منبع‌دار؛ ORDER، POSITION_MODIFIED، ناقص و مبهم در Review می‌مانند |
| MT5 automatic matching and audit lifecycle | Partial; exact account/ticket matching, eligible full-volume DEAL apply, before/after audit and guarded Undo integrated; physical lifecycle QA open | تطبیق یکتا فقط با account + ticket منبع‌دار؛ server فقط وقتی هر دو طرف مقدار دارند مقایسه می‌شود؛ symbol/side/volume فقط hint هستند؛ فقط DEAL خروج کامل و واجد شرایط auto-apply می‌شود؛ before/after audit، Undo اتمیک و محافظت در برابر ویرایش بعدی؛ رویدادهای مبهم، ناقص، ORDER، POSITION_MODIFIED و currency متعارض در Review می‌مانند؛ partial close و auto SL/TP write در این گروه پشتیبانی نمی‌شوند |
| Clear reviewed history | Integrated | حذف فقط رویدادهای بررسی‌شده با تأیید کاربر؛ pending حفظ می‌شود |
| Automatic order execution | Out of scope | برنامه هرگز سفارش یا پوزیشن را باز/بسته/ویرایش نمی‌کند |

## Backup، Reports و QA

| قابلیت | وضعیت | توضیح |
|---|---|---|
| Full app backup | Integrated; K4 resilience tests merged; physical QA open | Room + DataStore، encrypted/versioned؛ encoder/decoder bound یکسان، legacy v4 repository restore، fail-closed corrupt/future-version rejection، Room transaction rollback و retry journal recovery |
| SAF import/export | Integrated; physical QA open | انتخاب فایل از Storage Access Framework |
| Restore preview/confirmation | Integrated; physical QA open | اعتبارسنجی و تأیید صریح پیش از جایگزینی |
| Crash recovery | Integrated; physical QA open | AtomicFile pre-restore journal و startup rollback |
| Life / Wellness / Finance reports | Integrated; final QA open | مبتنی بر داده ثبت‌شده؛ مقادیر ناموجود تخمین زده نمی‌شوند |
| Local app-lock policy | Domain core integrated; secure storage/UI wiring open | lockout/backoff، background timeout، clock rollback و PIN validation؛ هیچ PIN خام یا biometric data ذخیره نمی‌شود |
| Persian search normalization | Domain core integrated; screen adoption open | یکسان‌سازی ی/ي، ک/ك، ارقام عربی/فارسی، اعراب و ZWNJ؛ کاملاً offline |
| Security guardrails | Partial | consent/privacy guards پایه؛ ممیزی جامع باقی است |
| RTL / large-font tests | Partial | علاوه بر Today/Planner/Trading، Compose regressions با RTL و fontScale 1.8 برای Personal، Wellness، Reports، Backup و Welcome/Onboarding افزوده شده‌اند؛ پوشش همه screenها در Heavy suite، TalkBack واقعی و Device QA همچنان باز است |
| TalkBack / device performance | Planned / QA open | تست واقعی روی گوشی لازم است |
| Native Preview publisher | Integrated | workflow publisher در main است؛ انتشار هر Preview همچنان به Heavy/Fast exact-SHA gates و تأیید صریح نیاز دارد |
| Production-signed release | Not released | نیازمند workflow مجزا و Secretهای امن |


## Governance and future phases

| فاز | وضعیت | قابلیت‌ها / محدودیت |
|---|---|---|
| WORKFLOW-02 / REPO-01 / BRANCH-01 / DOC-03 | Partial | AGENTS، Operating Manual، contribution guides، bilingual README، build/roadmap، settings/profile و گزارش فاز با مدل direct-main هم‌راستا شده‌اند؛ ممیزی هر ۶۶ شاخه با C0–C4 کامل است: C1=32، C2=6، C4=28، C0/C3=0؛ شش C2 tip قابل‌بازیابی‌اند و فقط sliceهای پذیرفته‌شده در PLAN مستقیماً روی main بازاستخراج می‌شوند؛ manifest عمداً comment-only می‌ماند و هیچ branchی بازسازی نمی‌شود |
| K — Quality closure | Partial | schema/docs-sync، گزارش‌های دقیق و backup resilience پیاده شده‌اند؛ K6 تقویم Jalali و ارقام فارسی در Native ادغام شده؛ K2 فقط Heavy release suite و K5 مالک‌محور است |
| L — Professional journal | Partial | L1/L2 داده‌ها در Room schema جاری v15 / full-app backup codec v12 حفظ می‌شوند؛ L3 statistics v2 و L4/L6 saved filters، جست‌وجوی فارسی محلی، فیلتر ترکیبی و CSV/Markdown با SAF ادغام شده‌اند؛ soft-delete checklist حفظ می‌شود؛ screenshot evidence هنوز open است |
| M — Risk / Prop-firm | Partial | مدل پروفایل دستی account/instrument، provenance/confirmation، محاسبه‌گر offline fail-closed، Room v15 و backup codec v12/restore compatibility، repository mapping، رابط دوزبانهٔ مدیریت profile، trade-editor active/confirmed selection و گزارش profile-ID/currency-isolated روی Fast Gate دقیق سبز هستند؛ معیارهای M3-M4 کامل‌اند |
| N — Life-trading insights | Planned | correlation شفاف، readiness score و weekly review؛ Health Connect اضافی Needs-Owner |
| O — Daily UX/security | Partial | O1 `AppLockPolicy` و PIN hash محافظت‌شدهٔ محلی در main هستند؛ BiometricPrompt/lifecycle/recovery و Device QA بازند؛ O4 با NavigationBar/NavigationRail پایدار و بدون ارتقای toolchain قابل‌پیاده‌سازی است؛ O2/O6/O7 همچنان open هستند |
| Q — Connected foundation | Post-release; owner approval required | دو flavor و opt-in network؛ offline flavor بدون INTERNET و network library |
| R — OpenRouter AI | Post-release; owner approval required | BYO key، payload preview/redaction، draft-only journal/planning و safety evals |
| S — Sync/data services | Post-release; owner approval required | E2E sync، cloud backup، calendar sync و read-only market/news |
| T — Other platforms | Post-release; owner approval required | Multiplatform ADR، Windows/macOS و iOS؛ owner-only dependencies |
| U — Deferred ideas | Deferred; individual ADR required | sharing، billing، broker connectors، OCR، Wear OS و permissionهای پرریسک |

این جدول برنامه را نشان می‌دهد، نه پیاده‌سازی موجود. فازهای Q–U در Native offline build فعلی اجرا نمی‌شوند و فقط پس از Governance gate و approval کتبی مالک قابل شروع‌اند. تصمیم پیشنهادی در [ADR Connected features after release](ADR-CONNECTED-FEATURES-AFTER-RELEASE.md) با وضعیت Proposed ثبت شده است.

## خارج از Scope

- WebView، Hybrid Android و JavaScript Bridge.
- PWA و قابلیت‌های وب به‌عنوان مسیر محصول Android.
- Desktop client.
- Backend، حساب آنلاین، Cloud Sync و Analytics tracking.
- Broker credentials، order execution و auto-trading.
- تخمین خودکار داده سلامت، تغذیه، ارز یا contract metadata ناموجود.

## مرجع وضعیت

برای وضعیت CI، گزارش تصمیم شاخه‌ها، محدودیت‌ها و Device QA به [STATUS.md](STATUS.md) و گزارش‌های جاری مراجعه کنید. تسک‌های باز در [PLAN.md](PLAN.md) و ترتیب فازها در [MASTER_ROADMAP.md](MASTER_ROADMAP.md) قرار دارند.

## Approved product-completion scope — detailed backlog

| شناسه | قابلیت | وضعیت واقعی | وابستگی/معیار |
|---|---|---|---|
| SCOPE-02.1–02.5، 02.7–02.8 | استخراج ZIP، تحلیل مستقیم سورس، ماتریس، baseline Legacy و تطبیق دو تصویر اعلان | Audit integrated; Kotlin fixture implementation planned | docs/LEGACY-WEBVIEW-ANALYSIS.md؛ 20 assertion Legacy PASS؛ فقط synthetic fixtures به Native منتقل می‌شوند؛ login تصویرها در repo ذخیره نمی‌شود |
| MT5-01.1–01.10 | Grammar، operation/type، ticket، identity، position old/new، null/zero و volume | Planned | Parser unit matrix؛ بدون raw text persistence |
| MT5-02.1–02.3 | Typed event model و parse diagnostics | Planned | Parser مستقل از Room و Journal |
| MT5-03.1–03.6 | Lifecycle، identity guard، exact ticket matching، idempotency و replay | Partial; exact account + source-backed ticket matching, ambiguity rejection and restricted full-volume DEAL auto-apply with audit/Undo integrated; Fast Gate green, physical lifecycle QA open | نتیجهٔ Exact فقط با account و ticket منبع‌دار یکتا؛ collision مبهم می‌ماند؛ replay و capture lifecycle تکمیل‌پذیر با تست‌های PLAN هستند |
| MT5-04.1–04.6 | Initial/Current SL/TP، append-only history، review، atomic apply و partial close | Partial; parsed Position Modified old/new details persist in inbox/backup; no automatic journal SL/TP write; Fast Gate green, feature scope incomplete | old/new SL/TP ساختاریافته و قابل بازبینی است؛ Position Modified خودکار ژورنال را تغییر نمی‌دهد و partial close هنوز اعمال نمی‌شود |
| MT5-05.1–05.5 | Schema/backup impact، inbox UI، device/privacy QA | Partial; Room schema v15, full-app backup codec v12 and visible audit/Undo integrated; physical QA open | backward decode v1–v11 و migrationها در Fast Gate؛ Notification Access revoke/restart و رفتار واقعی دستگاه هنوز نیازمند QA است |
| PLAN-01.1–01.4 | ورودی‌ها، timezone/session، fixed commitments و provenance | Planned | Local-first؛ هیچ مقدار مالی حدس زده نشود |
| PLAN-02.1–02.4 | کاتالوگ قالب‌ها و بلوک‌های قابل ویرایش | Complete | قالب‌های built-in و user-defined، versioning، ویرایش نام/فعالیت، routine constraints و حذف امن ادغام شدند |
| PLAN-03.1–03.5 | Generator، constraints، conflict، preview و atomic apply | Complete | generator قطعی، routine constraints، conflict توضیح‌دار، preview اثر reminder و apply اتمیک؛ Cancel بدون side effect |
| PLAN-04.1–04.4 | Safe regeneration، حفظ تاریخچه و diff preview | Partial | فقط generated future untouched همان template regenerate می‌شود؛ user edits و وضعیت‌های محافظت‌شده می‌مانند؛ نمایش کامل diff و reminder reconcile باز است |
| PLAN-05.1–05.3 | DST، reminder identity و data preservation | Complete | stable one-time reminder IDs، reconcile اتمیک، حفاظت ویرایش/disable/snooze، DST gap/overlap و Backup v5→v6 compatibility tests |
| ONB-01.1–ONB-03.2 | Welcome، tour، setup، resume/skip، preview و optional permissions | Complete | tour مستقل، wizard قابل Resume، انتخاب template، preview/apply و permissionهای اختیاری با امکان ردکردن |
| SET-01.1–SET-03.2 | taxonomy، typed settings، single source، reset و Permission Center | Complete | DataStore source of truth؛ گروه‌های تنظیمات و reset تأییدشده preferences؛ پاک‌سازی سوابق Room در دامنه نیست |
| UX-15.1–UX-16.1 | route inventory، design coverage، navigation و state matrix | Planned | تمام صفحه‌ها و stateها |
| QA-15.1–QA-17.2 | تست‌های دامنه/DB/Compose/accessibility/CI و Galaxy A53 | Planned / Needs-User | Debug APK unsigned فقط برای تست |

جزئیات کامل در PLAN.md بخش 4A و تحلیل رفتار نسخه قبلی در LEGACY-WEBVIEW-ANALYSIS.md است.


## Direct legacy ZIP audit (2026-12-10)

- ZIP با ۳۵ ورودی مستقیماً استخراج و Listener، Parser، Legacy tests، MainActivity/Bridge، Alarms، Manifest و HTML بررسی شدند؛ گزارش کامل در [تحلیل Legacy](LEGACY-WEBVIEW-ANALYSIS.md) است.
- `node docs/archive/legacy-web/tests/mt.js` تمام assertionهای موجود را PASS کرد؛ این نتیجه فقط baseline نسخه قدیمی است.
- صف خام اعلان و WebView Bridge از نظر معماری Legacy هستند و نباید به Native منتقل شوند. مسیر قیمت خارجی XAUUSD، INTERNET، Web Notification، PWA و JavaScript bridge خارج از Scope آفلاین Native هستند.
- گپ‌های parser/matcher و planner/reminder در بخش 4A برنامه اجرایی به‌صورت micro-taskهای مستقل ثبت شده‌اند.
