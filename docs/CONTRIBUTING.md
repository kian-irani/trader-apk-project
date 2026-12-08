# راهنمای مشارکت و توسعه — Native Android

این راهنما همراه با `AGENTS.md`، Skill تحویل و [Plan جاری](PLAN.md) برای تمام توسعه‌دهندگان و Agentها الزام‌آور است.

## شروع هر نشست

1. `AGENTS.md`، Skill مرتبط، `docs/STATUS.md`، `docs/PLAN.md` و `docs/MASTER_ROADMAP.md` را بخوانید.
2. وضعیت واقعی branch، Commit، PR و Actions را بررسی کنید.
3. اولین تسک باز در Plan را انتخاب کنید؛ اگر تسک لازم تعریف نشده، Scope و معیار پذیرش را قبل از کدنویسی اضافه کنید.
4. سورس Native، callerها، Room/DataStore، Backup/Restore، permission و تست‌های مرتبط را بررسی کنید.

## مرز پلتفرم

- محصول فقط اپلیکیشن جامع Native Android با Kotlin/Jetpack Compose است.
- WebView، JavaScript Bridge و web asset mirror از Android Runtime حذف شده‌اند؛ HTML/PWA مسیر توسعه قابلیت نیست.
- Legacy web source و JavaScript regression tests فقط برای نگهداری تاریخی/تست‌های محافظتی باقی می‌مانند؛ قابلیت جدیدی در آن‌ها ساخته نشود.
- Static landing page مخزن، در صورت فعال بودن، فقط صفحه معرفی مستقل است و کلاینت وب محصول محسوب نمی‌شود.

## قواعد شاخه و Commit

- تغییر مستقیم روی `main` ممنوع است.
- برای هر تسک شاخه کوتاه‌مدت از آخرین main تأییدشده بسازید.
- Commitها کوچک، اتمیک و با پیشوندهای `feat:`، `fix:`، `test:`، `ci:`، `docs:` یا `refactor:` باشند.
- هر PR یک هدف اصلی، Scope، معیار پذیرش، تست و محدودیت‌های باقی‌مانده داشته باشد.
- ادغام فقط پس از سبزشدن همه Checkهای لازم روی آخرین SHA مجاز است.
- بعد از Merge، SHA ادغام و CI شاخه main را بررسی کنید.

## چرخه اجباری هر تسک

- پیش از تغییر: تسک، وابستگی، فایل‌های مجاز، معیار پذیرش و تست در `docs/PLAN.md` روشن باشد.
- پیش از تغییر shared code: callerها، lifecycle، permission، data path و migration بررسی شوند.
- پس از تغییر: تست هدفمند و Regression، static checks و Build متناسب با ریسک اجرا شوند.
- فقط پس از شواهد واقعی، چک‌باکس تکمیل شود و Commit/Run ID ثبت گردد.
- در صورت شکست: Job/Step و نخستین خطای علّی بررسی شود؛ علت ریشه‌ای رفع و همان تست دوباره اجرا شود.
- تست اجرا‌نشده، skipped، queued یا Run متعلق به SHA قدیمی PASS نیست.
- اگر کار ناقص ماند، آخرین Commit، مسیر فایل، علت و اقدام بعدی در handoff ثبت شود.

## دستورات تست پایه

```bash
./gradlew --no-daemon testDebugUnitTest
./gradlew --no-daemon lintDebug
./gradlew --no-daemon assembleDebug
./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug --stacktrace

python3 scripts/validate-room-schemas.py
python3 scripts/validate-native-architecture.py
python3 scripts/validate-native-runtime.py
python3 scripts/validate-native-safety.py
python3 scripts/validate-native-quality.py
```

Legacy JavaScript regression scripts فقط زمانی اجرا می‌شوند که فایل‌های Legacy منجمد یا Workflowهای مشترک تغییر کنند؛ آن‌ها تست Runtime Native نیستند.

## دروازه‌های CI

- Android Debug/Room schema، CodeQL، Dependency Review، Documentation Link Check و سایر Required Checks روی exact PR head اجرا شوند.
- Release Preview فقط از tag نسخه‌دار و HEAD دقیق main تأییدشده اجرا شود.
- Production signing مسیر جداگانه با GitHub Actions Secrets دارد؛ Secret/Keystore هرگز Commit یا Log نشود.
- هیچ ادعای Device QA، Production signing یا انتشار عمومی بدون مدرک انجام نشود.

## چک‌لیست Pull Request

- [ ] مسئله و معیار پذیرش در Plan ثبت شده است.
- [ ] تغییرات محدود به دامنه PR هستند و فایل خارج از Scope دلیل دارد.
- [ ] تست مرتبط و Regression اجرا شده‌اند.
- [ ] تغییر Room شامل snapshot تولیدشده، Migration و تست حفظ داده است.
- [ ] Permission/Notification/Backup/Restore lifecycle بررسی شده است.
- [ ] فارسی RTL، انگلیسی LTR، اعداد مالی و Font Scale بررسی شده‌اند.
- [ ] UI stateهای Empty/Loading/Error/Disabled/Permission-denied پوشش دارند.
- [ ] مستندات متأثر و Changelog به‌روز هستند.
- [ ] هیچ داده حساس، رمز، Token یا کلید امضا وارد مخزن نشده است.
- [ ] محدودیت‌ها و QA انجام‌نشده صریح ثبت شده‌اند.
- [ ] تمام Workflowهای لازم روی آخرین SHA سبز هستند.

## امنیت

- Secretها فقط در GitHub Actions Secrets نگهداری شوند.
- NotificationListener فقط پس از Android Notification Access و رضایت مستقل داخل برنامه Capture کند؛ لغو هر Gate باید Capture را متوقف کند.
- متن خام اعلان MT5، اطلاعات حساب، سلامت و داده شخصی در Log/Artifact عمومی قرار نگیرد.
- ورودی فایل Import، external intents/deep links و payloadهای NotificationListener در مرز Native اعتبارسنجی شوند.
- هیچ سفارش MT5 ارسال، باز، بسته یا ویرایش نشود.
- تغییرات مخرب داده نیازمند Backup، Migration و Recovery plan هستند.

## پایان هر فاز/نشست

پس از هر سه تسک یا پایان فاز، STATUS، PLAN، MASTER_ROADMAP، FEATURES، ARCHITECTURE، BUILD_AND_TEST، READMEها و اسناد متأثر را با سورس و CI تطبیق دهید. در handoff، Branch، Commit، PR، Run IDها، محدودیت‌ها و یک اقدام بعدی دقیق ثبت شود.
