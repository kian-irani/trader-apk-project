# وضعیت جاری پروژه — 2026-12-10

> این سند فقط وضعیت جاری و موانع را نگه می‌دارد؛ SHA، Run ID و تاریخچه کامل در GitHub هستند.
> آخرین main بررسی‌شده: Android CI، CodeQL، Documentation Link Check و Safe topic branch cleanup موفق بوده‌اند؛ این نتیجه به PRها تعمیم داده نمی‌شود.

## خلاصه محصول
- محصول: Native Android فارسی‌محور و Offline-first با Kotlin، Jetpack Compose، Room و DataStore.
- WebView/HTML/JavaScript Bridge/PWA از Runtime و مسیر توسعه خارج‌اند.
- Life Planner، Planner دستی، Journal، Reports، Health Connect read-only و Backup/Restore در Native وجود دارند؛ UX و پذیرش نهایی باز است.
- Room schema فعلی v7؛ هر تغییر Room نیازمند generated snapshot، migration، حفظ داده و backup/restore سازگار است.
- INTERNET، Analytics، cloud SDK، broker credentials و هرگونه اجرای سفارش MT5 ممنوع‌اند.

## وضعیت دامنه مصوب P0 تا P4
| مرحله | وضعیت | خروجی باقی‌مانده |
|---|---|---|
| P0 — Legacy audit | ممیزی ZIP و تصاویر انجام شد | fixtureهای Kotlin و parity tests |
| P1 — MT5 engine | Planned | parser کامل، ticket matching، replay و SL/TP history |
| P2 — Automatic planner | Planned | template catalog، generator، preview و regeneration امن |
| P3 — Welcome/Settings | Partial | wizard کامل، resume و Settings جامع |
| P4 — UX/QA | Partial | state matrix، RTL/LTR، TalkBack، font scale و APK آزمایشی |

## شواهد Legacy
- ZIP با ۳۵ ورودی استخراج شد؛ MtListener.java، mt.js، tests/mt.js، index.html، MainActivity.java، Alarms.java و Manifest بررسی شدند.
- Listener قدیمی متن خام را در SharedPreferences نگه می‌داشت؛ این روش به Native منتقل نمی‌شود. Parser سه خانواده Order/Deal/Position Modified را تشخیص می‌داد.
- اجرای مستقیم node tests/mt.js تعداد ۲۰ assertion را PASS کرد؛ این فقط baseline Legacy است، نه تست Kotlin یا Android CI.
- Baseline fixtureهای Kotlin برای grammarهای Added/Modified/Canceled/Expired، Deal مبتنی بر Order، Position Modified و pending order اضافه شده‌اند؛ fixtureها فقط شناسه و قیمت ساختگی دارند. malformed، replay/out-of-order و نگاشت کامل اعلان‌های تصویری هنوز بازند.
- دو Screenshot مستقل گوشی، هشت اعلان MetaTrader 5/LiteFinance-MT5-Demo را نشان می‌دهند: Market Buy/Sell، Deal، دو Position Modified (تغییر مستقل SL و TP)، و Added/Canceled Sell Limit. login، ticket و مقادیر مالی تصویرها در repo ذخیره نمی‌شوند.

## وضعیت Native
- MT5: NotificationListener، دو Gate رضایت، فیلتر منبع، parser محدود ORDER/DEAL، Room Inbox و import با تأیید کاربر موجودند.
- MT5 gap: operation/type کامل، based-on-order ticket، Position Modified، explicit zero/removal، matching قطعی و partial close هنوز بازند.
- Planner: task، recurring item و checklist موجودند؛ template catalog و auto-generation/regeneration بازند.
- Onboarding/Settings: هسته و Permission Center وجود دارند؛ Welcome معرفی‌محور و wizard قابل Resume کامل نیستند.
- Backup/Restore و گزارش‌ها پیاده‌سازی شده‌اند؛ تست‌های خرابی/سازگاری و پذیرش فیزیکی بازند.

## اقدام بعدی
1. Step A: WORKFLOW-02 → REPO-01 → BRANCH-01 → DOC-03.
2. Step B/C: K1، K3، K4، K6، L1–L4، L6، K5؛ سپس M1–M4، N1–N3 و O1–O4/O6/O7.
3. P0–P4 همچنان فعال‌اند و طبق PLAN بعد از تثبیت فرایند ادامه می‌یابند؛ Q–U فقط پس از RC/Preview/Device QA و approval کتبی مالک.
4. K2 فقط در Release preparation؛ L5/N4/O5 تا ADR و approval مالک Needs-Owner.

## آخرین پنج تغییر ادغام‌شده
- ترمیم لینک‌های Documentation Hub؛ همگام‌سازی STATUS/ROADMAP پس از اصلاح امنیت Backup؛ ثبت یادداشت‌های Native Preview و چک‌لیست Galaxy A53؛ پاک‌سازی داده حساس موقت Export؛ تکمیل handoff و regression فیلتر گزارش‌ها.

## Milestone states — canonical docs-sync table
| شناسه | وضعیت نرمال‌شده | شاهد / خروجی باقی‌مانده |
|---|---|---|
| NATIVE-09/10 | Partial | ژورنال دستی و MT5 Inbox موجود؛ grammar کامل و lifecycle باز است. |
| NATIVE-10 | Partial | operation/type، Position Modified و ticket matching باز است. |
| NATIVE-10.9 | Implemented | eligibility فیلتر candidate خروج و regression آن ادغام شده است. |
| NATIVE-11 | Implemented | Room/DataStore Backup/Restore و recovery tests موجودند؛ پذیرش فیزیکی SAF باز است. |
| NATIVE-12 | Implemented | Reports برای Life/Trading/Wellness/Finance موجودند؛ صحت نهایی فرمول‌ها و UX باز است. |
| NATIVE-13 | Partial | بخشی از security/accessibility موجود؛ audit کامل و Device QA باز است. |
| NATIVE-13.1 | Implemented | regression دسترس‌پذیری component مشترک ادغام شده؛ Device QA باز است. |
| NATIVE-14 | Partial | WebView/JS از Runtime حذف شده؛ dependency audit و device smoke باز است. |
| NATIVE-15 | Blocked | RC/Preview تا عبور کیفیت و Device QA آماده اعلام نمی‌شود. |
| UX-00…UX-07 | Partial | Design System، modules، onboarding، dashboard، trading، planner و accessibility پایه دارند؛ acceptance باز است. |

## Needs-User / مالک‌محور
- Galaxy A53: MT5 grant/revoke/restart، Health Connect، SAF، alarms/Doze/reboot، RTL/TalkBack/font scale و install/upgrade.
- Main ruleset: فقط Fast Gate required؛ Heavy checks هرگز برای PR required نشوند. grouped Dependabot updates ماهانه بررسی شود؛ تغییر config با مالک است.
- BRANCH-01: اسکریپت fail-closed و فهرست snapshot‌شدهٔ ۱۰۹ شاخه در PR آماده شده‌اند؛ حذف واقعی refها هنوز اجرا نشده و باید مالک پس از مشاهدهٔ dry-run، فرمان `python3 scripts/branch-cleanup-once.py --apply` را با GitHub CLI احراز‌شده اجرا کند. شاخه‌های واگرا پیش از حذف در Tag آرشیو می‌شوند.
- Production signing، Play Store و Release/RC approval مالک‌محورند؛ Debug APK unsigned، Device QA یا آمادگی انتشار را ثابت نمی‌کند.
