# وضعیت جاری پروژه — 2026-12-12

> این سند فقط وضعیت جاری و موانع را نگه می‌دارد؛ SHA، Run ID و تاریخچه کامل در GitHub هستند.
> آخرین main بررسی‌شده: Fast Gate، Workflow lint، Legacy JS path check و Safe topic branch cleanup موفق بوده‌اند. Heavy suite طبق سیاست جدید روی preview tag، schedule هفتگی یا dispatch اجرا می‌شود و هنوز اجرای end-to-end آن در این handoff ثبت نشده است.

## خلاصه محصول
- محصول: Native Android فارسی‌محور و Offline-first با Kotlin، Jetpack Compose، Room و DataStore.
- WebView/HTML/JavaScript Bridge/PWA از Runtime خارج‌اند؛ asset mirror قدیمی اکنون زیر docs/archive/legacy-web است و در APK بسته‌بندی نمی‌شود.
- Life Planner، Planner دستی، Journal، Reports، Health Connect read-only و Backup/Restore در Native وجود دارند؛ UX و پذیرش نهایی باز است.
- Room schema v11؛ Migration 10→11 برای metadata حساب/نماد و snapshot KSP تولیدشده در CI؛ Backup codec v8 با decode سازگار نسخه v7؛ هر تغییر Room نیازمند generated snapshot، migration، حفظ داده و backup/restore سازگار است.
- INTERNET، Analytics، cloud SDK، broker credentials و هرگونه اجرای سفارش MT5 ممنوع‌اند.

## وضعیت CI و تحویل
- Fast Gate روی هر PR و push به main اجرا می‌شود: Room schema، Native safety/runtime/quality، docs-sync محلی، تست‌های fast و Debug APK.
- نام check پایدار PR: Android Debug + Room schema. Compose UI suite، lint، Roborazzi، CodeQL، Dependency Review، GraphQL/link، Artwork، Legacy JS و Actionlint در Heavy validation یا workflowهای path-filtered قرار دارند.
- Heavy aggregate check: Heavy validation / Heavy gate؛ triggerها preview tag، schedule هفتگی و workflow_dispatch هستند. Preview و signed/phase release پیش از انتشار یا دسترسی به signing secrets، Heavy gate همان SHA را لازم دارند.
- Actionlint و policy validator روی تغییر Workflow/Gradle/CI policy اجرا شدند؛ Fast Gate روی PR و main موفق شد. Heavy suite هنوز end-to-end روی tag/dispatch اجرا نشده است.

## وضعیت دامنه مصوب P0 تا P4
| مرحله | وضعیت | خروجی باقی‌مانده |
|---|---|---|
| P0 — Legacy audit | Complete | هشت تصویر با grammar مصنوعی map شده‌اند؛ parser boundary و structured-field assertions تثبیت شده‌اند |
| P1 — MT5 engine | In progress; persistence Blocked | parser و domain core خالص برای account/ticket matcher، partial-close ledger، append-only SL/TP history و review preview اضافه شده‌اند؛ Room/Backup هنوز identity و semantic fields را نگه نمی‌دارند و Inbox همچنان fail-closed است |
| P2 — Automatic planner | Complete | قالب‌های versioned، generator قطعی، routine constraints، preview اثر task/reminder، regeneration آینده‌محور، reconcile پایدار و حفاظت snooze/user edits؛ Backup v6 با restore سازگار v5 |
| P3 — Welcome/Settings | Complete | Welcome tour، wizard resumable، انتخاب template با preview واقعی generator، ذخیره انتخاب، Settings گروه‌بندی‌شده و reset تأییدشده preferences؛ حذف داده‌های Room عمداً جدا نگه داشته شده است |
| P4 — UX/QA | In progress | `TraderStateHost` در Planner/Checklist/Life/Wellness/Reports/Trading list و پیش‌نمایش read-only خروج MT5 پس از انتخاب صریح معامله؛ Today/Personal/TradingReports item-scope/Backup/Onboarding/Settings/MT5 Inbox، Heavy/TalkBack و Device QA بازند |

## شواهد Legacy
- ZIP با ۳۵ ورودی استخراج شد؛ MtListener.java، mt.js، docs/archive/legacy-web/tests/mt.js، index.html، MainActivity.java، Alarms.java و Manifest بررسی شدند.
- Dependency proof برای NATIVE-14 تکمیل شد: root Web/PWA، Android asset mirror و workflow قدیمی دیگر در مسیرهای فعال وجود ندارند؛ build/release/phase/heavy و validatorها به docs/archive/legacy-web ارجاع می‌دهند و suiteهای تاریخی بدون حذف یا skip حفظ شده‌اند. فقط smoke روی دستگاه واقعی باقی است.
- Listener قدیمی متن خام را در SharedPreferences نگه می‌داشت؛ این روش به Native منتقل نمی‌شود. Parser سه خانواده Order/Deal/Position Modified را تشخیص می‌داد.
- اجرای مستقیم node docs/archive/legacy-web/tests/mt.js تعداد ۲۰ assertion را PASS کرد؛ این فقط baseline Legacy است، نه تست Kotlin یا Android CI.
- Fixtureهای Kotlin هشت اعلان تصویری را به grammarهای مصنوعی نگاشت می‌کنند. Market Buy/Sell اکنون به‌صورت MARKET با قیمت null در صف Pending ذخیره می‌شوند؛ دو Position Modified با before/after SL/TP در domain parse می‌شوند؛ تا schema جدید در Inbox ذخیره نمی‌شوند؛ Deal entry/exit و Added/Canceled Sell Limit با assert فیلدهای ساختاریافته پوشش دارند. تست مسیر واقعی Coordinator→Repository→Room، تحویل ترتیبی، batch هم‌زمان، معکوس و reconnect replay را پوشش می‌دهد؛ replay فقط یک ردیف می‌سازد، ترتیب بر اساس postedAt حفظ می‌شود، TradeRecord خودکار ساخته نمی‌شود و رویدادهای پشتیبانی‌شده تا Review در حالت PENDING می‌مانند. Position Modified در domain پذیرفته می‌شود اما به‌دلیل نبود ستون‌های سازگار در Room v8 در capture رد می‌شود؛ grouped و malformed همچنان رد می‌شوند.
- دو Screenshot مستقل گوشی، هشت اعلان MetaTrader 5/LiteFinance-MT5-Demo را نشان می‌دهند: Market Buy/Sell، Deal، دو Position Modified (تغییر مستقل SL و TP)، و Added/Canceled Sell Limit. login، ticket و مقادیر مالی تصویرها در repo ذخیره نمی‌شوند.

## وضعیت Native
- MT5 parser/domain mapping، account-scoped ticket matcher، idempotent partial-close ledger، append-only Initial/Current SL/TP history و per-field review preview در لایه خالص domain پیاده شده‌اند؛ matcher فقط با ticket دقیق Exact می‌دهد و server را فقط وقتی هر دو طرف آن را دارند مقایسه می‌کند؛ hints خودکار اعمال نمی‌شوند. Inbox persistence برای semantic price و before/after SL/TP همچنان Blocked است و capture این eventها fail-closed می‌ماند. Room v9/Backup v6 هنوز این داده‌ها را ذخیره نمی‌کنند.
- MT5 ticket parsing now separates order and deal header tickets as String values and extracts only the explicit `based on order #ticket` relationship; long values and leading zeroes are preserved. Position Modified grammar is now explicit; a position ticket remains null unless the notification itself includes one.
- MT5: NotificationListener، دو Gate رضایت، فیلتر منبع، parser ORDER/DEAL/POSITION_MODIFIED (domain only)، Room Inbox محدود به ORDER/DEAL و import با تأیید کاربر موجودند.
- MT5 gap: domain core برای matcher/ledger/history/preview اکنون موجود است؛ اتصال آن به identity پایدار account/server/ticket، import guard، Room/Backup و history storage باز و Blocked است؛ Position Modified و semantic price تا migration سازگار در Inbox ذخیره نمی‌شوند.
- Planner: task، recurring item و checklist، template catalog/versioning، generator قطعی، routine constraints، preview/apply، regeneration آینده‌محور و reminder reconcile پایدار با حفاظت snooze و user edits کامل‌اند؛ Backup codec v7 با پشتیبانی از بازیابی نسخه‌های قدیمی.
- Onboarding/Settings: Welcome مستقل، wizard قابل Resume، انتخاب قالب با preview واقعی generator، ذخیره template ID، تنظیمات گروه‌بندی‌شده، reset تأییدشده preferences و Permission Center opt-in پیاده شده‌اند؛ Welcome guide اکنون از گروه General در Settings دوباره باز می‌شود؛ پاک‌سازی داده‌های Room خارج از این مسیر است.
- Market sessions: ساعت محلی London/New York/Tokyo با IANA/DST و ساعت مستقل تهران در Trading نمایش داده می‌شود؛ ساعت کاری صرفاً تخمینی و برچسب‌خورده است؛ زمان سرور فقط از broker offset ذخیره‌شده در Settings خوانده می‌شود؛ بدون شبکه یا market data.
- M3/M4 metadata: حساب‌ها و مشخصات نماد فقط با ورودی، منبع و زمان تأیید کاربر ذخیره می‌شوند؛ sizing با داده ناقص، ارز ناسازگار، tick distance نامعتبر یا metadata تأییدنشده disabled می‌ماند؛ محاسبه پولی تبدیل ارز انجام نمی‌دهد و هیچ سفارش MT5 ارسال/ویرایش/بسته نمی‌شود؛ Fast Gate و generated Room schema روی PR در حال بررسی است.
- K3 Reports: محاسبات پایه expectancy/PF، absolute P/L و stop-based R drawdown، longest loss streak، شمار R معتبر، هشدار نمونه و جداسازی account/currency در Fast Gate پوشش دارند.
- L3 Statistics v2: heatmap واقعی ۷×۲۴ شنبه‌محور بر اساس زمان بسته‌شدن و IANA timezone؛ شمار معاملات و شدت رنگ (نه سود/زیان)، محتوای TalkBack برای هر خانه، حالت خالی open-only، هشدار نمونه کم برای سلول/سشن و آزمون DST/هم‌پوشانی سشن‌ها؛ بدون تغییر Room/Backup.
- L4/L6 Journal filters, search and export: فیلتر ترکیبی نماد/حساب/ستاپ/سشن/بازه تاریخ، saved filters در DataStore محلی، جست‌وجوی فارسی نرمال‌شده در یادداشت/نماد/ستاپ/برچسب‌ها و CSV/Markdown از SAF با preview؛ شناسه‌ها، account label، ticket بروکر، یادداشت و metadata روان‌شناسی در خروجی پیش‌فرض حذف‌اند؛ بدون Room migration یا network.
- M1/M2 risk advisories: daily/weekly realized-loss limits، max trades/day و cooldown در DataStore محلی با account scope؛ Rule Editor در Settings و هشدارهای Trading/Today؛ پروفایل دستی از موجودی اولیه و currency واردشده، فقط بر اساس P/L ثبت‌شده، و داده ناقص UNKNOWN؛ هیچ سفارش یا پوزیشنی تغییر نمی‌کند.
- Domain cores: `TradeRiskRuleEvaluator` و wiring هشدارهای ریسک DataStore، `AppLockPolicy` برای fail-closed local lock و `PersianTextNormalizer` برای جست‌وجوی آفلاین در domain main هستند؛ local trade-journal search به normalizer متصل شده و saved filters/risk rules در DataStore هستند؛ biometric UI همچنان باز است و هیچ order action یا permission تازه‌ای اضافه نشده است.
- K4 Backup: سقف encode/decode یکسان، رد ورودی‌های خراب بدون mutation، legacy v4 repository restore، rollback تراکنش Room و retry recovery journal در main ادغام شده‌اند؛ Fast Gate فعلی main موفق است.
- L1-L2 Playbook/Psychology: کاتالوگ ستاپ‌های کاربرساخته و قابل‌بایگانی، snapshot قوانین هر معامله، چک‌لیست نرم، emotion قبل/بعد، mistake tags و plan-adherence در Room v10 / Backup v7 ذخیره می‌شوند؛ همه فیلدهای جدید اختیاری‌اند و checklist ذخیره معامله را مسدود نمی‌کند.
- Docs sync: validator خالصِ schema/milestone/offline-first و parity اسناد/آدرس donation در Fast Gate اجرا می‌شود؛ بررسی existence مربوط به PR/SHA در Heavy باقی می‌ماند.
- P4 UI/UX: `TraderStateHost` حالت‌های Loading/Empty/NoData/Error/Disabled/PermissionDenied/Success را با semantics و testTag پایدار رندر می‌کند؛ Planner/Checklist/Life/Wellness/Reports/Trading list به آن متصل‌اند؛ پیش‌نمایش تغییرات خروج MT5 فقط پس از انتخاب صریح معامله به‌صورت read-only نمایش داده می‌شود و عملیات ثبت خروج همچنان به تأیید مستقل کاربر نیاز دارد؛ Today/Personal/TradingReports item-scope/Backup/Onboarding/Settings/MT5 Inbox، Heavy UI/TalkBack و Device QA بازند.
- Backup/Restore و گزارش‌ها پیاده‌سازی شده‌اند؛ تست‌های خرابی/سازگاری و پذیرش فیزیکی بازند.

## اقدام بعدی
1. P1-B persistence همچنان Blocked است؛ علت‌های مستقل migration 7→8، migration 8→9 و decode نسخه قدیمی backup باید جداگانه تحلیل شوند؛ patch قبلی تکرار نشود.
2. L1/L2، L3، L4/L6 و M1/M2 در main موجودند؛ M3/M4 باید metadata صریح کاربر را پیش از هر محاسبه اندازه پوزیشن الزام کند.
3. K2 فقط release preparation است؛ Heavy UI/TalkBack و Galaxy A53 باز و Needs-User هستند؛ L5/N4/O5 همچنان نیازمند ADR/مالک‌اند.

## آخرین تغییر تحویل
- MT5 Position Modified: parser دامنه‌ای old/new SL و TP را parse و Unspecified/Set/Remove را تفکیک می‌کند؛ چون Inbox schema هنوز این مقادیر را نگه نمی‌دارد، capture آن fail-closed رد می‌شود.
- Planner P2: قالب‌های versioned، generator قطعی، routine constraints، preview اثر reminder، apply اتمیک، regeneration محافظه‌کارانه و custom template CRUD؛ Room v9 / Backup v6 با restore سازگار v5.
- MT5 Market: اعلان `at market` به MARKET با قیمت null نگاشت می‌شود؛ Room v8/Migration 7→8 و Backup v4 این حالت را بدون قیمت ساختگی حفظ می‌کنند. Dealهای بدون قیمت و import ژورنال همچنان fail-closed هستند.
- BRANCH-01.1/01.2/01.4: cleanup خودکار دیگر به SYNC_REPORT وابسته نیست؛ exact PR head، reachability و حفاظت شاخه‌ها حفظ شدند و تست‌های 404/429/5xx به Workflow lint افزوده شدند.
- راهنمای عملیاتی یگانه تثبیت شد؛ نسخه‌های قبلی Agent Operations و Master Project Instructions بدون تغییر محتوا آرشیو شدند و Delivery Skill به pointer تبدیل شد.
- WORKFLOW-02 ادغام شد: Fast Gate سبک و پایدار، Heavy validation زمان‌بندی‌شده/دستی/preview-tag، validator سیاست، path filters و exact-SHA release gates. Fast Gate روی main موفق شد؛ Heavy runtime و Device QA هنوز تأیید نشده‌اند.
- SCOPE-02.6: ماتریس fixtureهای Legacy در Kotlin با هشت مثال synthetic، grammar variants و malformed cases تکمیل شد؛ رفتار unsupported عمداً import نمی‌شود. MT5-01.2: normalization امن Unicode/whitespace/case/decimal و multiline continuation افزوده شد؛ symbol suffix/prefix حفظ و grouped/ambiguous inputs رد می‌شوند. MT5-01.3: operation سفارش با alias لغو بریتانیایی و UNKNOWN/Pending پیاده شد؛ هیچ Orderی قابل import مستقیم نیست. MT5-01.4a: Limit/Stop/Stop Limit و Buy/Sell مستقل parse می‌شوند؛ Market بدون quote به‌صورت `price=null` در Room v8 و Backup v4 ذخیره می‌شود.

## Milestone states — canonical docs-sync table
| شناسه | وضعیت نرمال‌شده | شاهد / خروجی باقی‌مانده |
|---|---|---|
| NATIVE-09/10 | Partial | ژورنال دستی و MT5 Inbox موجود؛ grammar کامل و lifecycle باز است. |
| NATIVE-10 | Partial | parser، matcher/ledger/history/preview domain core ادغام شده‌اند؛ identity persistence، import guard و semantic inbox migration باز و fail-closed هستند. |
| NATIVE-10.9 | Implemented | eligibility فیلتر candidate خروج و regression آن ادغام شده است. |
| NATIVE-11 | Implemented | Room/DataStore Backup/Restore و recovery tests موجودند؛ پذیرش فیزیکی SAF باز است. |
| NATIVE-12 | Implemented | Reports برای Life/Trading/Wellness/Finance موجودند؛ صحت نهایی فرمول‌ها و UX باز است. |
| NATIVE-13 | Partial | بخشی از security/accessibility موجود؛ audit کامل و Device QA باز است. |
| NATIVE-13.1 | Implemented | regression دسترس‌پذیری component مشترک ادغام شده؛ Device QA باز است. |
| NATIVE-14 | Partial | dependency proof بازنشستگی کامل شد: مسیرهای قدیمی root/web/tests و asset mirror در APK وجود ندارند؛ ۱۰ suite و source فقط در docs/archive/legacy-web مانده‌اند و workflowهای build/release/heavy از مسیر آرشیو اجرا می‌کنند؛ smoke فیزیکی همچنان Needs-User است. |
| NATIVE-15 | Blocked | RC/Preview تا عبور کیفیت و Device QA آماده اعلام نمی‌شود. |
| UX-00…UX-07 | Partial | Design System، modules، onboarding، dashboard، trading، planner و accessibility پایه دارند؛ acceptance باز است. |

## Needs-User / مالک‌محور
- Galaxy A53: MT5 grant/revoke/restart، Health Connect، SAF، alarms/Doze/reboot، RTL/TalkBack/font scale و install/upgrade.
- Main ruleset: مالک باید فقط `Android Debug + Room schema` را Required Check کند؛ Heavy checks هرگز برای PR required نشوند. تنظیم Ruleset از طریق connector قابل‌تغییر نیست. grouped Dependabot updates ماهانه بررسی شود.
- BRANCH-01: workflow مستقل `archive-legacy-branches.yml` روی push به `main` برای snapshot شاخه‌های نگه‌داشته‌شده annotated tag با نام `archive/<branch>` می‌سازد و refs را حذف نمی‌کند. ۱۰۸ tag آرشیوی ثبت شده؛ یک نام snapshot‌شده از قبل حذف شده بود اما PR #279 آن را ادغام کرده و commit در main موجود است. هفت شاخه باقی‌مانده و شاخهٔ همین PR نیز به snapshot افزوده شده‌اند تا در اجرای بعدی tag شوند. حذف این refs فقط پایان پروژه و پس از dry-run با اجرای `python3 scripts/branch-cleanup-once.py --apply` توسط مالک انجام می‌شود؛ connector امکان حذف Git refs ندارد و این مرحله Needs-User است.
- اجرای فوری Heavy validation از طریق workflow_dispatch در صورت نیاز با مالک است؛ اجرای هفتگی نیز پیکربندی شده است.
- Production signing، Play Store و Release/RC approval مالک‌محورند؛ Debug APK unsigned، Device QA یا آمادگی انتشار را ثابت نمی‌کند.
