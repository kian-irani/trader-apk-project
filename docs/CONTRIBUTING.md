# راهنمای مشارکت و توسعه

این راهنما همراه با `AGENTS.md` و بخش «قوانین اجباری اجرا» در `docs/PLAN.md` برای تمام توسعه‌دهندگان و ایجنت‌ها الزام‌آور است.

## شروع هر نشست
1. `AGENTS.md`، `docs/PLAN.md`، `docs/MASTER_ROADMAP.md`، `docs/PROJECT_STATUS.md`، `docs/FEATURES.md`، `docs/ARCHITECTURE.md` و `docs/BUILD_AND_TEST.md` را بخوانید.
2. Branch، آخرین Commit، PR و آخرین Actions را بررسی کنید.
3. اولین تسک باز در Plan را انتخاب کنید؛ اگر تسک لازم تعریف نشده، قبل از کدنویسی آن را به Plan اضافه کنید.
4. کد، تست‌ها، محل ذخیره داده و Backup/Restore مرتبط را بررسی کنید.

## قواعد شاخه و Commit
- تغییر مستقیم روی `main` ممنوع است.
- برای هر موضوع یک شاخه کوتاه و روشن بسازید؛ نمونه: `fix/ci-release-trigger` یا `feat/workout-ui`.
- هر تغییر کد، تست، Workflow، تنظیمات یا مستندات باید Commit شود.
- Commitها کوچک و اتمیک باشند و از پیشوندهای `feat:`، `fix:`، `test:`، `ci:`، `docs:` و `refactor:` استفاده کنند.
- هر PR یک هدف اصلی، معیار پذیرش، تست‌های اجراشده و محدودیت‌های باقی‌مانده داشته باشد.
- ادغام فقط پس از موفقیت همه بررسی‌های الزامی PR مجاز است.

## چرخه اجباری هر تسک
- پیش از تغییر: تسک، وابستگی، فایل‌ها، معیار پذیرش و تست در `docs/PLAN.md` مشخص باشد.
- پس از تغییر: تست‌های مرتبط، تست رگرسیون، اعتبارسنجی نحوی/استاتیک و Build متناسب اجرا شوند.
- پس از تأیید واقعی: چک‌باکس همان لحظه تیک بخورد و Commit/Run ID ثبت شود.
- در صورت شکست: لاگ کامل Job/Step خوانده و علت ریشه‌ای رفع شود؛ تسک تا عبور مجدد باز بماند.
- در صورت ناتمام‌ماندن: فایل/تابع، آخرین اقدام، علت، وضعیت تست و اقدام بعدی در handoff Plan ثبت شود.

## دستورات تست پایه
```bash
node tests/mt.js
node tests/dashboard.js
node tests/planner.js
node tests/sleep.js
node tests/habits.js
node tests/workouts.js
gradle --no-daemon clean assembleDebug
```

تست Release به Keystore معتبر و Secretهای امن نیاز دارد؛ Debug Build نباید به آن‌ها وابسته باشد.

## دروازه‌های CI
- JavaScript Tests و Android Debug APK باید روی Pull Request اجرا شوند.
- Release امضاشده فقط با trigger کنترل‌شده/دستی اجرا شود.
- نبود `KEYSTORE_B64` یا `KEYSTORE_PASS` نباید Push عادی یا Debug Build را قرمز کند.
- برای هر شکست، Job، Step و لاگ واقعی بررسی شود.
- تست اجرا‌نشده یا Run بدون نتیجه، PASS محسوب نمی‌شود.

## چک‌لیست Pull Request
- [ ] مسئله و معیار پذیرش در Plan ثبت شده است.
- [ ] تغییرات محدود به دامنه PR هستند.
- [ ] تست مرتبط و تست رگرسیون اجرا شده‌اند.
- [ ] Android Debug Build در صورت اثرگذاری بر Android موفق است.
- [ ] رفتار فعلی ژورنال، MT5، اعلان‌ها، آلارم‌ها، WebView و Backup بررسی شده است.
- [ ] رابط فارسی و RTL بررسی شده است.
- [ ] مستندات و چک‌باکس‌های Plan به‌روز هستند.
- [ ] هیچ داده حساس، رمز، Token یا کلید امضا وارد مخزن نشده است.
- [ ] محدودیت‌ها و QA انجام‌نشده صریحاً ثبت شده‌اند.
- [ ] تمام Workflowهای PR سبز هستند.

## امنیت
- Secretها فقط در GitHub Actions Secrets نگهداری شوند.
- فایل keystore و مقدار Secret هرگز Commit یا Log نشود.
- Notification Listener فقط با رضایت کاربر فعال شود.
- محتوای غیرقابل اعتماد به WebView دارای پل Native دسترسی نداشته باشد.
- برنامه نباید سفارش معاملاتی ارسال یا تغییر دهد.

## پایان هر فاز/نشست
- وضعیت واقعی کد و تست‌ها را در Plan ثبت کنید.
- پس از هر فاز، `PROJECT_STATUS.md`، `FEATURES.md`، `ARCHITECTURE.md` و `BUILD_AND_TEST.md` و اسناد مرتبط را به‌روز کنید.
- در انتهای هر نشست، Branch، آخرین Commit، PR، فایل‌های تغییرکرده، نتایج تست و اقدام بعدی دقیق را در بخش handoff از `docs/PLAN.md` بنویسید.
