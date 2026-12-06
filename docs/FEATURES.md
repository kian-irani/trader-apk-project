# فهرست قابلیت‌ها

این فهرست بین وضعیت فعلی کد و هدف محصول تمایز می‌گذارد. وجود یک عنوان در این سند به‌معنای کامل‌بودن یا تست‌شدن آن قابلیت نیست.

راهنمای وضعیت:
- **موجود در کد:** ردپای قابلیت در فایل‌های فعلی دیده شده است؛ کیفیت و پوشش تست جداگانه بررسی می‌شود.
- **نیازمند ممیزی:** بخشی از قابلیت دیده شده اما رفتار کامل یا محدودیت‌ها باید بررسی شوند.
- **برنامه‌ریزی‌شده:** در چشم‌انداز محصول قرار دارد و هنوز نباید موجود فرض شود.

## هسته و زیرساخت

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| پوسته Android و WebView | موجود در کد | `MainActivity`؛ مقصد خانه اکنون داشبورد Native دارد و سایر صفحات هنوز WebView هستند |
| داشبورد خانه Native | در حال توسعه | `NativeDashboard.java`؛ داده زنده از Bridge خوانده می‌شود؛ ویرایش برنامه/خواب در WebView حفظ شده؛ Device QA و مهاجرت صفحات دیگر باز است |
| اصلاح سربرگ‌های تکراری | کد و تست موجود | عنوان‌های گزارش/تحلیل از Toolbar متمایز شدند؛ فقط متن تغییر کرده و ناوبری/داده دست‌نخورده است |
| پل JavaScript/Java | موجود در کد | باید مرز امنیتی آن بررسی شود |
| ذخیره‌سازی محلی | موجود در کد | ساختار و مهاجرت داده نیازمند ممیزی |
| پشتیبان و بازیابی | موجود در کد؛ CI سبز | Backup نسخه‌بندی‌شده، allowlist، validation، حفظ داده ورزش در legacy backup، Import اتمیک، journal، rollback و recovery؛ QA واقعی Restore روی گوشی باز است |
| رابط ماژولار | برنامه‌ریزی‌شده | ابتدا نقشه‌برداری، سپس استخراج تدریجی |

## زندگی روزمره

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| برنامه روز و چک‌لیست | موجود در کد | رفتار فعلی ثبت و ارزیابی شود |
| روتین و یادآورها | موجود در کد | پایداری آلارم روی دستگاه واقعی بررسی شود |
| برنامه هفتگی | نیازمند ممیزی | تکرارها و ویرایش برنامه تست شوند |
| خواب و بیداری | برنامه‌ریزی‌شده | قابل تنظیم و بدون فرض انجام خودکار |
| عادت‌ها با ثبت انجام/رد/تعویق | برنامه‌ریزی‌شده | چرخه کامل اقدام |
| ورزش و تحرک | موجود در کد؛ توسعه تکمیلی باز | کاتالوگ، برنامه هفتگی، ثبت قدرتی/هوازی، تاریخچه، storage نسخه‌بندی‌شده و Backup/Restore در PR #39 ادغام شده‌اند؛ یادآور تمرین و Device QA باز است |
| مطالعه و یادگیری | برنامه‌ریزی‌شده | هدف و زمان واقعی |
| آب و تغذیه | برنامه‌ریزی‌شده | یادآوری و ثبت اختیاری، بدون ادعای پزشکی |
| وظایف و رویدادها | برنامه‌ریزی‌شده | تاریخ، اولویت و یادآور |
| هزینه‌های شخصی | برنامه‌ریزی‌شده | ثبت و مرور دوره‌ای |

## ترید و MT5

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| دریافت اعلان MT5 | موجود در کد | نیازمند مجوز Notification Listener |
| فیلتر اعلان‌های معاملاتی | موجود در کد | در `MtListener` |
| پارسر اعلان | موجود در کد | `mt.js` و `tests/mt.js` |
| ژورنال معاملات | موجود در کد | سناریوهای ورود/خروج و اصلاح تست شوند |
| محاسبه R و آمار | نیازمند ممیزی | صحت محاسبات و داده ناقص بررسی شود |
| تصاویر و خروجی CSV | موجود در کد | آزمون رفت و برگشت داده لازم است |
| برنامه جلسات بازار | موجود در کد | زمان‌ها و تغییر منطقه زمانی ممیزی شوند |
| چک‌لیست معامله | موجود در کد | معیارهای تکمیل و تجربه کاربری بررسی شود |
| قوانین ریسک قابل تنظیم | نیازمند ممیزی | هیچ مقدار پیش‌فرض بدون تأیید قطعی نشود |
| تطبیق خودکار رویدادهای MT5 | نیازمند ممیزی | خروج جزئی، netting و قالب بروکر تست شوند |
| اجرای خودکار سفارش | خارج از محدوده | برنامه نباید معامله را باز/بسته/ویرایش کند |

| Manifest و Service Worker برای PWA | در کد ارجاع شده اما فایل‌ها موجود نیستند | index.html به manifest.webmanifest و sw.js اشاره می‌کند؛ در PHASE 23 باید اضافه و تست شوند |

## گزارش و کیفیت

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| آمار ژورنال | موجود در کد | تعریف شاخص و صحت فرمول بررسی شود |
| گزارش هفتگی عادت‌ها | برنامه‌ریزی‌شده | پس از MVP زندگی روزمره |
| تحلیل رفتار معاملاتی | برنامه‌ریزی‌شده | مبتنی بر داده معتبر و قابل توضیح |
| Habit Tracker | موجود در کد | PHASE 06 تحویل شد؛ مدل دودویی/مقداری، ثبت روزانه، Streak، روند ۷/۳۰روزه، یادآوری و Backup؛ تست‌های واحد و Debug APK موفق |
| ثبت خواب و بیداری | موجود در کد | ثبت شروع/بیداری، محاسبه خواب شبانه، کیفیت خوداظهاری، اصلاح دستی، خلاصه هفتگی و یادآوری قابل تنظیم؛ Snooze و QA دستگاه باقی است |
| فعالیت‌های تکرارشونده | موجود در کد | CRUD، دسته‌بندی، روزهای تکرار، ساعت/مدت، اولویت، یادآوری، وضعیت‌های روزانه، نمای هفتگی، تعویق یک‌روزه با Alarm یک‌باره، چک‌لیست و Backup؛ Snooze اعلان در PHASE 20 |
| خلاصه داشبورد روزانه | پایه موجود در کد | تاریخ تهران، فعالیت بعدی، خواب برنامه‌ریزی‌شده، تعداد فعالیت و وضعیت سشن؛ اتصال داده‌های سلامت/مالی/عادت‌ها در فازهای بعد |
| طراحی بصری یکپارچه | موجود در کد | تم تاریک Navy/Teal، پنج مقصد اصلی، زیرصفحه‌ها، تاریخ تهران و کارت‌های داشبورد؛ QA بصری دستگاه در PHASE 24 |
| تست رگرسیون UI و Native | نیازمند ممیزی | پوشش تست فعلی محدود است |
| CI و Release | تکمیل‌شده برای PHASE 26 | PR #18 تا #21 ادغام؛ JavaScript/Debug/CodeQL/actionlint سبز روی main؛ Previewهای `v0.26.0-preview.1` و `.2` منتشر؛ Production Release همچنان دستی و نیازمند Secret امضا |

## قاعده به‌روزرسانی

پس از هر تغییر مهم، وضعیت قابلیت، مسیر کد، تست مرتبط و محدودیت شناخته‌شده در همین سند اصلاح شود.


## زیرساخت توسعه و انتشار

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| JavaScript CI | موجود و سبز روی main | بررسی نحوی و شش مجموعه تست Node |
| Android Debug CI | موجود و سبز روی main | اجرا روی Push و Pull Request، مستقل از Secret امضا |
| Signed Production Release | موجود؛ اجرای دستی | نیازمند Secretهای امن و معتبر Keystore |
| Phase Preview Release | دو انتشار موفق | `v0.26.0-preview.1` و `v0.26.0-preview.2`؛ APK Debug بدون امضای Production، Tag نسخه‌بندی‌شده، SHA-256 و GitHub Prerelease |
| GitHub agent skill | موجود در مخزن | `.github/skills/github-project-phase-delivery/SKILL.md` |


| Static HTML/CSS validation | پیاده‌سازی و CI سبز | `tests/static-assets.js`؛ توازن تگ‌ها، IDهای تکراری و CSS braces |
| GitHub Actions lint | CI سبز | actionlint در JavaScript workflow تمام YAMLهای workflow را lint می‌کند |
| CodeQL | CI سبز | Java/Kotlin و JavaScript/TypeScript؛ جزئیات alert باید در Security tab بازبینی شوند |
| Dependency Review | محدودیت مستند | GitHub Dependency Graph برای این مخزن فعال/پشتیبانی‌شده نیست؛ با اضافه‌شدن dependency بازبینی شود |
| Progress reporting policy | ثبت‌شده در Plan و Agent Skill | گزارش پس از هر ۳ تسک و پایان فاز؛ بازبینی مداوم Plan و ثبت بدهی فنی |


## PHASE 29 — Native Planner

| قابلیت | وضعیت | مسیر/محدودیت |
|---|---|---|
| نمای Native برنامه امروز | پیاده‌سازی و CI سبز | `NativePlannerDashboard.java`؛ snapshot از برنامه واقعی |
| نمایش فعالیت جاری و تعداد برنامه | پیاده‌سازی | داده از Planner موجود؛ متن شمارنده فارسی |
| مدیریت فعالیت‌ها و نمای هفتگی | حفظ‌شده در WebView | از دکمه جزئیات باز می‌شود؛ CRUD و storage فعلی حفظ شده |
| Back navigation | پیاده‌سازی و تست ایستا | جزئیات ← Native Planner ← خانه |
| QA واقعی Native Planner | باز | نیازمند نصب و آزمون روی گوشی/شبیه‌ساز |
| انتشار وب GitHub Pages | مسدود | Deploy run `47581287425` در configure-pages به علت Pages site ناموجود/عدم مجوز ایجاد شکست خورد |


## PHASE 29 — داشبوردهای Native در شاخه PR #33

| قابلیت | وضعیت | مسیر/محدودیت |
|---|---|---|
| Home Native | پیاده‌سازی در شاخه PR؛ CI روی HEAD جدید pending | `NativeDashboard.java`؛ snapshot فقط‌خواندنی از وضعیت روز |
| Planner Native | پیاده‌سازی در شاخه PR؛ CI روی HEAD جدید pending | `NativePlannerDashboard.java`؛ برنامه امروز از داده فعلی؛ CRUD/هفتگی در WebView |
| Checklist Native | پیاده‌سازی در شاخه PR؛ CI روی HEAD جدید pending | `NativeChecklistDashboard.java`؛ ۶ گروه، پیشرفت و sync زنده؛ ویرایش در WebView |
| Trading Native | پیاده‌سازی در شاخه PR؛ CI روی HEAD جدید pending | `NativeTradingDashboard.java`؛ آمار امروز، وضعیت ریسک، پوزیشن‌های باز و پنج معامله اخیر؛ فقط‌خواندنی |
| Reports Native | پیاده‌سازی در شاخه PR؛ CI روی HEAD جدید pending | `NativeReportsDashboard.java`؛ آمار کلی، ۳۰ روز و پنجره‌ها؛ گزارش تفصیلی در WebView |
| Native Bridge | پیاده‌سازی در شاخه PR؛ اعتبارسنجی ایستا اضافه شده، اجرا pending | متدهای فقط‌خواندنی با payload محدود؛ بدون نوشتن storage یا سفارش MT5 |
| Back و مسیر جزئیات | پیاده‌سازی در شاخه PR؛ CI/Device QA pending | Back از WebView به داشبورد Native مقصد برمی‌گردد |
| وب عمومی با برچسب‌های اصلاح‌شده | در شاخه PR موجود، در main منتشر نشده | main هنوز «گزارش» را در سطح گروه و زیرصفحه تکرار می‌کند؛ Pages deployment نیز مسدود است |
| Device QA Native | باز | نیازمند Emulator/گوشی؛ CI به‌تنهایی کافی نیست |


| Checklist Native interaction | پیاده‌سازی در شاخه PR؛ CI/Device QA pending | Android CheckBoxها از مسیر TraderApp.setChecklistItem به handler و localStorage فعلی وصل‌اند؛ storage مستقل ساخته نشده است |

| Planner Native interaction | پیاده‌سازی در شاخه PR؛ CI/Device QA pending | CheckBox بومی برای done/planned؛ ذخیره از مسیر Planner.taskKey و کلیدهای rtd/rtst فعلی؛ سایر وضعیت‌ها و CRUD در WebView |

## اصلاح وضعیت پس از PR #40 و تعاملات Native — 2026-12-06

- اصلاح سربرگ‌های وب در PR #40 ادغام شده است؛ برچسب parent «گزارش» و زیرصفحه «آمار» هستند. Deploy Pages روی main با run 47592366686 موفق شد؛ HTTP مستقل pending است.
- Planner Native و Checklist Native دیگر صرفاً read-only نیستند: کنترل تکمیل Android از مسیر handlerهای فعلی WebView/localStorage استفاده می‌کند.
- Home، Trading و Reports همچنان داشبوردهای خلاصه فقط‌خواندنی‌اند؛ فرم‌ها و CRUD در WebView باقی مانده‌اند.
- CI روی head فعلی PR #33 و Device QA هنوز pending است.


| Native toggle failure handling | پیاده‌سازی در شاخه PR؛ CI/Device QA pending | نتیجه ذخیره بررسی می‌شود؛ در شکست، checkbox وب/Native rollback و پیام خطا نمایش داده می‌شود |

| WorkoutStore (PR #38) | ادغام‌شده در main | ذخیره‌سازی محلی نسخه‌بندی‌شده برای exercises/workoutPlans/workoutSessions؛ canonical web و mirror Android |
| Backup/Restore (PR #39) | ادغام‌شده در main | allowlist، validation، legacy preservation، journal rollback/recovery و تست رگرسیون |
| Reports navigation fix (PR #40) | ادغام‌شده در main | گروه «گزارش»، زیرصفحه «آمار»، H2های متمایز |

| Native PR #33 main synchronization | انجام شد؛ PR همچنان Draft | شاخه Native اکنون WorkoutStore، Backup/Restore و اصلاح سربرگ‌ها را نیز دارد؛ CI روی head جدید و Device QA pending |

| Native manual trade journal entry | پیاده‌سازی در شاخه PR؛ CI/Device QA pending | Native dialog با validation؛ ذخیره از مسیر TraderApp.saveTrade و handler فعلی sv.onclick؛ بدون ارسال سفارش MT5 |
