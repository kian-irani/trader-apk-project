# وضعیت جاری پروژه — 2026-12-10

> این فایل فقط وضعیت فعلی را نگه می‌دارد؛ تاریخچه commit/PR/Run در GitHub است و در این سند کپی نمی‌شود.
> وضعیت CI روی آخرین main بررسی‌شده: Android CI، CodeQL، Documentation Link Check و Safe topic branch cleanup موفق بوده‌اند. این نتیجه به head شاخه‌های دیگر تعمیم داده نمی‌شود.

## خلاصه محصول

- محصول هدف: اپلیکیشن Native Android فارسی‌محور و Offline-first با Kotlin، Jetpack Compose، Room و DataStore.
- WebView، HTML، JavaScript Bridge و PWA خارج از Runtime و مسیر توسعه هستند.
- هسته Life Planner، Planner دستی/تکرارشونده، Journal دستی، Reports، Health Connect read-only و Backup/Restore در Native وجود دارند؛ تکمیل UX و پذیرش واقعی همچنان باز است.
- Room schema فعلی v7 است؛ هر تغییر Room نیازمند snapshot تولیدشده، migration، data-preservation test، backup version bump و backward-compatible restore test است.
- هیچ INTERNET permission، Analytics، cloud SDK، broker credential یا اجرای سفارش MT5 مجاز نیست.

## وضعیت دامنه مصوب P0 تا P4 و فازهای K تا U

| مرحله | وضعیت | خروجی باقی‌مانده |
|---|---|---|
| P0 — Legacy audit | ممیزی مستقیم ZIP انجام شد | fixtureهای Kotlin، تکمیل تست‌های parity و بستن gapهای ثبت‌شده |
| P1 — MT5 engine | Planned | parser کامل Order/Deal/Position Modified، ticket matching، replay، SL/TP history و review |
| P2 — Automatic planner | Planned | قالب‌های آماده، generator قطعی، conflict preview و regeneration امن |
| P3 — Welcome/Settings | Partial | Welcome چندمرحله‌ای، guided setup، Preview برنامه و Settings جامع |
| P4 — UX/QA | Partial | یکپارچگی صفحات، state matrix، RTL/LTR، TalkBack، font scale و APK آزمایشی |

## یافته‌های تأییدشده از ZIP و تصاویر اعلان

- آرشیو 35 ورودی داشت؛ MtListener.java، mt.js، tests/mt.js، index.html، MainActivity.java، Alarms.java و Manifest مستقیماً بررسی شدند.
- Legacy Listener package را با substring فیلتر می‌کرد، متن خام را در صف SharedPreferences تا 500 مورد نگه می‌داشت و صف را acknowledge نمی‌کرد.
- Legacy parser سه خانواده Order، Deal و Position Modified را تشخیص می‌داد؛ عملیات سفارش و چهار نوع Market/Limit/Stop/Stop Limit را در Regex داشت.
- matching قدیمی از چهار رقم آخر حساب و انتخاب candidate اول استفاده می‌کرد؛ این رفتار مبهم و ناامن است و نباید به Native منتقل شود.
- تست Legacy صریحاً می‌گوید رشته‌ها از اعلان‌های واقعی LiteFinance گوشی مالک آمده و login در fixture به مقدار ساختگی تبدیل شده است؛ اجرای مستقیم node tests/mt.js در این بازبینی 20 assertion را PASS کرد.
- خود ZIP سه تصویر رابط Today/MT5/Journal داشت؛ علاوه بر آن، مالک دو Screenshot جداگانه از Notification Shade گوشی فرستاد. هر دو تصویر، اعلان‌های واقعی LiteFinance-MT5-Demo شامل Added Market، Deal، Position Modified و Added/Canceled Sell Limit را نشان می‌دهند؛ login کامل فقط در تصویر دیده می‌شود و در سورس/Log/fixture ذخیره نمی‌شود.
- جزئیات grammar، ایرادهای state machine، رفتار آلارم و ماتریس Legacy→Native در [تحلیل WebView قدیمی](LEGACY-WEBVIEW-ANALYSIS.md) ثبت شده‌اند.

## وضعیت واقعی Native

- MT5: NotificationListener، دو Gate رضایت، فیلتر منبع، parser محدود ORDER/DEAL، dedupe، Room Inbox و import با اقدام صریح کاربر موجودند.
- MT5 gap: Added/Modified/Canceled/Expired، Market/Limit/Stop/Stop Limit، based-on-order ticket، Position Modified old→new، حذف SL/TP با صفر صریح و ticket-based auto-matching هنوز پیاده‌سازی نشده‌اند.
- MT5 close import فعلی full-volume و با انتخاب صریح معامله است؛ partial close باید Pending بماند.
- Planner: task، recurring item و checklist موجودند؛ template catalog و auto-generation/regeneration هنوز Planned هستند.
- Onboarding/Settings: هسته اولیه و Permission Center موجود است؛ Welcome معرفی‌محور، wizard قابل Resume و Settings کامل باقی مانده‌اند.
- Backup/Restore: پیاده‌سازی و تست خودکار موجود است؛ پذیرش SAF، فایل خراب/رمز اشتباه و recovery روی دستگاه باز است.
- UI/UX: Design System و برخی regressionهای RTL/font scale ادغام شده‌اند؛ تمام صفحات، TalkBack، فونت بزرگ و performance هنوز پذیرفته نشده‌اند.

## ترتیب اجرای بعدی

1. Step A طبق Manual: WORKFLOW-02، سپس REPO-01، BRANCH-01 و DOC-03؛ ریزتسک و معیار پذیرش در PLAN بخش 4B ثبت شده است.
2. Step B: K1، K3، K4، K6، L1، L2، L3، L4، L6 و سپس K5؛ K2 فقط در Release preparation.
3. Step C: M1–M4، N1–N3، O1–O4، O6 و O7؛ L5/N4/O5 تا ADR و approval مالک Needs-Owner.
4. دامنه مصوب P0–P4 شامل تطبیق Legacy، موتور MT5، Planner خودکار، Onboarding/Settings و UX همچنان فعال است و در PLAN بخش‌های 4 و 4A نگهداری می‌شود.
5. Q–U صرفاً Post-release و Owner approval required هستند؛ هیچ‌کدام در offline build فعلی اجرا نمی‌شوند.
6. پس از هر PR، Required Checks روی exact head و سپس CI روی main بررسی شود.


## Milestone states — canonical docs-sync table

| شناسه | وضعیت نرمال‌شده | شاهد / خروجی باقی‌مانده |
|---|---|---|
| NATIVE-09/10 | Partial | ژورنال دستی و MT5 Inbox وجود دارند؛ grammar کامل، order lifecycle و ticket matching باز است. |
| NATIVE-10 | Partial | parser Native فقط بخشی از ORDER/DEAL را می‌خواند؛ operation/type، Position Modified و exact ticket matching باز است. |
| NATIVE-10.9 | Implemented | eligibility فیلتر candidate خروج پیاده‌سازی و regression آن ادغام شده است. |
| NATIVE-11 | Implemented | Room/DataStore backup و restore recovery تست خودکار دارند؛ پذیرش فیزیکی SAF باز است. |
| NATIVE-12 | Implemented | گزارش‌های Life/Trading/Wellness/Finance وجود دارند؛ صحت نهایی فرمول‌ها و UX باز است. |
| NATIVE-13 | Partial | guardهای امنیتی و بخشی از accessibility موجودند؛ audit کامل و device QA باز است. |
| NATIVE-13.1 | Implemented | regression دسترس‌پذیری component مشترک اضافه شده؛ device QA باز است. |
| NATIVE-14 | Partial | WebView/JS از runtime حذف شده؛ dependency audit و device smoke هنوز باز است. |
| NATIVE-15 | Blocked | RC/Preview تا عبور تمام gateهای کیفیت و Device QA آماده اعلام نمی‌شود. |
| UX-00…UX-07 | Partial | Design System، module/settings، onboarding، dashboard، trading، planner و accessibility پیاده‌سازی پایه دارند؛ acceptance criteria باز است. |

## موانع پذیرش و مالکیت

- WORKFLOW-02، REPO-01، BRANCH-01 و DOC-03 هنوز در صف اجرا هستند؛ CI فعلی هنوز Heavy checks را روی PR اجرا می‌کند.
- K–O در دامنه فعلی و Q–U فقط پس از RC/Preview/Device QA و approval کتبی مالک هستند؛ K2 فقط release-heavy و L5/N4/O5 نیازمند ADR/Owner هستند.

- Galaxy A53 physical QA: grant/revoke Notification Access، MT5 واقعی، Health Connect، SAF backup/restore، Doze/reboot/timezone، RTL/TalkBack/font scale و install/upgrade — **Needs-User**.
- Owner-only: main ruleset (فقط Fast Gate required)، branch archive/delete script، Dependabot PR review، repo security settings، Production signing، Play Store و Release/RC approval — **Needs-User**.
- پیشنهاد نگهداری: grouped Dependabot updates ماهانه بررسی شود؛ فایل تنظیمات توسط Agent تغییر نمی‌کند.
- Debug APK از CI فقط artifact آزمایشی unsigned است؛ ساخت آن Device QA، Production readiness یا انتشار عمومی را اثبات نمی‌کند.
