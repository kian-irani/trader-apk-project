# وضعیت جاری پروژه — 2026-12-10

> این فایل فقط وضعیت فعلی را نگه می‌دارد؛ تاریخچه commit/PR/Run در GitHub است و در این سند کپی نمی‌شود.
> وضعیت CI روی آخرین main بررسی‌شده: Android CI، CodeQL، Documentation Link Check و Safe topic branch cleanup موفق بوده‌اند. این نتیجه به head شاخه‌های دیگر تعمیم داده نمی‌شود.

## خلاصه محصول

- محصول هدف: اپلیکیشن Native Android فارسی‌محور و Offline-first با Kotlin، Jetpack Compose، Room و DataStore.
- WebView، HTML، JavaScript Bridge و PWA خارج از Runtime و مسیر توسعه هستند.
- هسته Life Planner، Planner دستی/تکرارشونده، Journal دستی، Reports، Health Connect read-only و Backup/Restore در Native وجود دارند؛ تکمیل UX و پذیرش واقعی همچنان باز است.
- Room schema فعلی v7 است؛ هر تغییر Room نیازمند snapshot تولیدشده، migration، data-preservation test، backup version bump و backward-compatible restore test است.
- هیچ INTERNET permission، Analytics، cloud SDK، broker credential یا اجرای سفارش MT5 مجاز نیست.

## وضعیت دامنه مصوب P0 تا P4

| مرحله | وضعیت | خروجی باقی‌مانده |
|---|---|---|
| P0 — Legacy audit | ممیزی مستقیم ZIP انجام شد | fixtureهای Kotlin، تکمیل تست‌های parity و بستن gapهای ثبت‌شده |
| P1 — MT5 engine | Planned | parser کامل Order/Deal/Position Modified، ticket matching، replay، SL/TP history و review |
| P2 — Automatic planner | Planned | قالب‌های آماده، generator قطعی، conflict preview و regeneration امن |
| P3 — Welcome/Settings | Partial | Welcome چندمرحله‌ای، guided setup، Preview برنامه و Settings جامع |
| P4 — UX/QA | Partial | یکپارچگی صفحات، state matrix، RTL/LTR، TalkBack، font scale و APK آزمایشی |

## یافته‌های تأییدشده از ZIP اولیه

- آرشیو 35 ورودی داشت؛ MtListener.java، mt.js، tests/mt.js، index.html، MainActivity.java، Alarms.java و Manifest مستقیماً بررسی شدند.
- Legacy Listener package را با substring فیلتر می‌کرد، متن خام را در صف SharedPreferences تا 500 مورد نگه می‌داشت و صف را acknowledge نمی‌کرد.
- Legacy parser سه خانواده Order، Deal و Position Modified را تشخیص می‌داد؛ عملیات سفارش و چهار نوع Market/Limit/Stop/Stop Limit را در Regex داشت.
- matching قدیمی از چهار رقم آخر حساب و انتخاب candidate اول استفاده می‌کرد؛ این رفتار مبهم و ناامن است و نباید به Native منتقل شود.
- تست Legacy از اعلان‌های واقعی گوشی مالک به‌عنوان رشته متنی ناشناس‌شده یاد می‌کند؛ اجرای محلی آن 19 assertion را PASS کرد.
- ZIP سه تصویر رابط Today/MT5/Journal داشت، نه تصویر خام اعلان MT5؛ تطبیق بصری با عکس اعلان هنوز قابل تأیید نیست.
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

1. تکمیل fixtureهای ناشناس Kotlin برای تمام grammarهای Legacy و malformed cases؛ هیچ شماره حساب واقعی یا raw payload وارد repo نشود.
2. توسعه Parser مستقل و typed event model؛ تست Operation، Order Type، Deal entry/exit و Position Modified.
3. ساخت matcher قطعی بر اساس account/server/ticket؛ ambiguity فقط به Review برود.
4. پیاده‌سازی replay، history و Initial/Current SL/TP با حفظ محاسبه R اولیه.
5. تکمیل Planner generator و سپس Welcome/Settings طبق PLAN.md بخش 4A.
6. پس از هر PR، Required Checks روی exact head و سپس CI روی main بررسی شود.

## موانع پذیرش و مالکیت

- Galaxy A53 physical QA: grant/revoke Notification Access، MT5 واقعی، Health Connect، SAF backup/restore، Doze/reboot/timezone، RTL/TalkBack/font scale و install/upgrade — **Needs-User**.
- Production signing، Play Store، Release/RC approval، repo rulesets/security settings و تغییرات owner-only — **Needs-User**.
- Debug APK از CI فقط artifact آزمایشی unsigned است؛ ساخت آن Device QA، Production readiness یا انتشار عمومی را اثبات نمی‌کند.
