# فهرست قابلیت‌ها — وضعیت Native

> بازبینی: 2026-12-10  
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
| WebView / JavaScript Bridge | Removed from Android runtime | PR #156؛ هیچ توسعه جدیدی مجاز نیست |
| Room / DataStore | Integrated | Room schema فعلی v7؛ Migration و snapshotهای تولیدشده |
| Offline/local-first | Architecture baseline | Backend و Cloud Sync جزو MVP نیستند |
| Onboarding / Settings | Partial; completion planned | هسته راه‌اندازی، تنظیمات پایدار و Permission Center موجود است؛ Welcome معرفی‌محور، setup هدایت‌شده کامل و گروه‌بندی جامع Settings هنوز Planned است |
| Module registry | Partial | Registry و جست‌وجوی Settings ادغام شده‌اند؛ تمام dependency/navigation/typed preference acceptance هنوز نیازمند بازبینی است |
| Design system | Partial | semantic theme، typography، spacing/shape/motion و component gallery؛ پوشش همه صفحه‌ها و visual QA باز است |

## زندگی روزمره و بهره‌وری

| قابلیت | وضعیت | توضیح |
|---|---|---|
| Today dashboard | Integrated; UX/device QA open | خلاصه روز، پیشرفت و اقدام بعدی |
| Planner / weekly schedule | Partial; automatic generation planned | ایجاد/ویرایش/حذف، تاریخ/هفته، زمان و تکرار موجود است؛ تولید خودکار برنامه از قالب‌های آماده و بازتنظیم ایمن هنوز Planned است |
| Calendar / events | Integrated; QA open | ناوبری تقویم و رویدادهای شخصی |
| Checklist / daily status | Integrated; QA open | وضعیت روزانه و ثبت اقدام |
| Routines / reminders | Integrated; device QA open | زمان‌بندی محلی، وضعیت‌ها و receiverهای reboot/timezone؛ اتصال قالب‌های روزانه به تولید خودکار برنامه Planned است |
| Built-in planner templates | Planned | قالب روز معاملاتی، بدون معامله، Pre-market، تمرین/Backtest، Post-market، استراحت و روز شخصی با Preview و امکان شخصی‌سازی |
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
| Trade checklist | Integrated; QA open | چک‌لیست پایدار |
| Risk / R metrics | Integrated; correctness QA open | محاسبات R و اعتبارسنجی جهت SL/TP؛ position sizing پولی غیرفعال |
| Account / P&L currency | Integrated | alias محلی و nullable ISO-4217؛ داده قدیمی نامشخص باقی می‌ماند؛ گروه‌بندی گزارش جداگانه |
| Trading reports | Integrated; final QA open | گزارش‌های بسته‌شده، برد/باخت و P/L تفکیک‌شده بر اساس حساب/ارز |
| Native MT5 NotificationListener | Implemented; physical lifecycle QA open | Android Notification Access + رضایت داخل برنامه؛ هر دو Gate لازم‌اند |
| MT5 package filter | Implemented; real-device format QA open | فیلتر منبع MetaTrader و دفاع در مرز callback |
| MT5 parser | Partial; event grammar expansion planned | parser محافظه‌کارانه برای قالب مشخص؛ تشخیص کامل operation/type سفارش، position modification و تغییرات قبل/بعد SL/TP هنوز Planned است |
| MT5 inbox | Integrated; device QA open | Room، dedupe، صف pending، review/edit/discard و تاریخچه محدود |
| MT5 trade import | Integrated; user confirmation required | ثبت معامله باز یا خروج روی معامله انتخاب‌شده؛ رویداد مبهم خودکار وارد ژورنال نمی‌شود |
| MT5 automatic matching and SL/TP lifecycle | Planned | تطبیق مبتنی بر ticket/account/server، تشخیص تغییرات SL/TP، حفظ Initial/Current values و اعمال پس از Review کاربر |
| Clear reviewed history | Integrated | حذف فقط رویدادهای بررسی‌شده با تأیید کاربر؛ pending حفظ می‌شود |
| Automatic order execution | Out of scope | برنامه هرگز سفارش یا پوزیشن را باز/بسته/ویرایش نمی‌کند |

## Backup، Reports و QA

| قابلیت | وضعیت | توضیح |
|---|---|---|
| Full app backup | Integrated; physical QA open | Room + DataStore، نسخه‌دار و رمزگذاری‌شده |
| SAF import/export | Integrated; physical QA open | انتخاب فایل از Storage Access Framework |
| Restore preview/confirmation | Integrated; physical QA open | اعتبارسنجی و تأیید صریح پیش از جایگزینی |
| Crash recovery | Integrated; physical QA open | AtomicFile pre-restore journal و startup rollback |
| Life / Wellness / Finance reports | Integrated; final QA open | مبتنی بر داده ثبت‌شده؛ مقادیر ناموجود تخمین زده نمی‌شوند |
| Security guardrails | Partial | consent/privacy guards پایه؛ ممیزی جامع باقی است |
| RTL / large-font tests | Partial | پوشش خودکار برای Today، Planner و Trading در چند مقیاس فونت؛ PRهای #257 و #258 آزمون‌های 1.3x با assert صریح RTL برای Today و Trading افزودند؛ پوشش همه مقصدها و Device QA/TalkBack همچنان باز است |
| TalkBack / device performance | Planned / QA open | تست واقعی روی گوشی لازم است |
| Native Preview publisher | In review | PR #179؛ انتشار Preview کامل هنوز Gate دارد |
| Production-signed release | Not released | نیازمند workflow مجزا و Secretهای امن |

## خارج از Scope

- WebView، Hybrid Android و JavaScript Bridge.
- PWA و قابلیت‌های وب به‌عنوان مسیر محصول Android.
- Desktop client.
- Backend، حساب آنلاین، Cloud Sync و Analytics tracking.
- Broker credentials، order execution و auto-trading.
- تخمین خودکار داده سلامت، تغذیه، ارز یا contract metadata ناموجود.

## مرجع وضعیت

برای آخرین شواهد CI، PR، محدودیت‌ها و Device QA به [STATUS.md](STATUS.md) مراجعه کنید. تسک‌های باز در [PLAN.md](PLAN.md) و ترتیب فازها در [MASTER_ROADMAP.md](MASTER_ROADMAP.md) قرار دارند.
