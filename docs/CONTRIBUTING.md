# راهنمای مشارکت و توسعه — Native Android

این راهنما خلاصهٔ روش تحویل پروژه است. همهٔ commitها مستقیماً روی `main` انجام می‌شوند؛ ساخت شاخه، tag، PR یا draft PR ممنوع است و Git history نسخهٔ پشتیبان است. مرجع قواعد دائمی [AGENTS.md](../AGENTS.md)، مرجع تصمیم‌های اجرایی [Operating Manual](governance/OPERATING_MANUAL.md)، صف کار [PLAN](PLAN.md) و وضعیت واقعی [STATUS](STATUS.md) است.

## شروع کار

1. `AGENTS.md`، `docs/PLAN.md`، `docs/STATUS.md` و در صورت نیاز معماری را بخوانید.
2. در clone محلی `git fetch origin`، سپس `git switch main` و `git pull --ff-only origin main` را اجرا کنید؛ `git status --short` باید خالی باشد. با connector، آخرین `main` و CI آن را بررسی کنید.
3. اولین گروه Ready/In Progress در PLAN که owner-only نیست انتخاب شود؛ کار خارج از PLAN بدون ثبت معیار پذیرش شروع نشود.
4. callerها، lifecycle، permission، مسیر داده، Room و Backup/Restore و تست‌های مرتبط بررسی شوند.

## مدل تحویل

- تمام تغییرات روی `main` انجام می‌شوند. شاخه، tag، PR یا draft PR جدید ساخته نمی‌شود.
- کار از clone محلی یا GitHub connector انجام می‌شود؛ فقط `main` مجاز است و working tree محلی پیش از شروع باید تمیز باشد. تغییر تحویلی تنها پس از commit مستقیم روی `main` وجود دارد.
- هر task یک commit کوچک یا چند commit کوچک با قالب `<area>: <what> (PLAN <id>)` دارد؛ پس از هر commit، `git status` باید clean باشد.
- push مستقیم به `main` انجام می‌شود. در صورت رد شدن push، کار متوقف و خطای دقیق همراه با تنظیمی که مالک باید تغییر دهد گزارش می‌شود.
- هر commit باید روی SHA دقیق خودش از `Android Debug + Room schema` عبور کند؛ تا پایان نتیجهٔ آن، commit بعدی push نمی‌شود.
- هنگام اجرای CI، PLAN خوانده و task بعدی آماده می‌شود؛ اما push بعدی تا سبزشدن SHA قبلی انجام نمی‌شود.

## تقسیم و بررسی پیاده‌سازی

- قابلیت‌ها به sliceهای مستقل تقسیم شوند: domain خالص و unit tests، سپس Room، سپس اتصال UI.
- قبل از commit، وجود importها، dependencyهای موجود در `app/build.gradle`، الگوهای فایل‌های مجاور و importهای `runtime.getValue/setValue` بررسی شوند.
- API آزمایشی Compose فقط در صورت وجود الگوی قبلی `@OptIn` استفاده شود.
- هر تابع عمومی جدید تست JVM داشته باشد.
- هر متن نمایشی جدید در هر دو `values/` و `values-fa/` موجود باشد.
- تغییر Room باید snapshot تولیدشدهٔ KSP، migration، تست حفظ داده، افزایش backup codec و تست restore سازگار داشته باشد؛ schema JSON دستی ویرایش نشود.

## اعتبارسنجی

در clone محلی، پیش از هر push از ریشهٔ مخزن این فرمان‌ها را اجرا کنید:

```bash
python3 scripts/validate-native-safety.py
python3 scripts/validate-native-runtime.py
python3 scripts/validate-native-quality.py
python3 scripts/test-docs-sync-policy.py
DOCS_SYNC_LOCAL_ONLY=1 python3 scripts/check-docs-sync.py
```

فرمان docs-sync بررسی لینک‌های محلی و showcase را نیز اجرا می‌کند. اگر Android SDK و وابستگی‌ها در دسترس‌اند، `./gradlew --no-daemon -PfastCi=true testDebugUnitTest assembleDebug` را نیز اجرا کنید. اگر clone یا ابزار لازم موجود نیست، محیط را به زور تغییر ندهید؛ صریحاً بنویسید کدام بررسی محلی اجرا نشده و نتیجهٔ GitHub CI را مرجع build قرار دهید.
- Fast Gate با نام ثابت `Android Debug + Room schema` تست‌های Room، ایمنی/runtime/کیفیت Native، docs-sync و Debug assembly را روی main بررسی می‌کند.
- تست‌های Room migration، backup/restore، رضایت و parser مربوط به MT5 و فرمول‌های domain باید در Fast Gate بمانند.
- Heavy validation شامل UI/Robolectric، lint، Roborazzi، CodeQL، Dependency Review، لینک‌های مستندات، artwork، Legacy regression و actionlint است.
- CI جایگزین QA فیزیکی نیست. هیچ ادعای آزمون Galaxy A53، TalkBack واقعی، signing یا انتشار بدون مدرک انجام نشود.

## قوانین محصول

- اپ آفلاین است: بدون INTERNET permission، analytics، حساب/سرویس ابری یا WebView در runtime.
- MT5 فقط‌خواندنی، opt-in و با رضایت Notification Access و رضایت مستقل داخل برنامه است. تطبیق یکتای account + ticket می‌تواند با audit و Undo اعمال شود؛ موارد ambiguous/partial/unsupported در Review می‌مانند.
- ثبت، ویرایش یا بستن سفارش معاملاتی ممنوع است؛ credential بروکر در مخزن قرار نمی‌گیرد.
- موجودی، contract size، قیمت، lot size و sizing حدس زده نمی‌شود؛ دادهٔ نامعلوم صفر نیست و sizing تا کامل شدن metadata معتبر غیرفعال است.
- یادآور به معنی انجام فعالیت نیست؛ دادهٔ نامطمئن صریحاً نامعلوم باقی می‌ماند.
- مجوز جدید به rationale، درخواست هنگام استفاده، مسیر revoke، Permission Center و مستندات نیاز دارد؛ مجوزهای ممنوع در AGENTS را اضافه نکنید.
- متن‌های UI فارسی/انگلیسی، RTL/LTR، اعداد مالی، TalkBack و font scale را حفظ کنند.

## بستن task

پس از سبزشدن CI روی SHA دقیق:
- فقط موارد انجام‌شده و verified در PLAN tick شوند؛ گروه‌های تمام‌شده در PLAN باقی بمانند و Done شوند.
- STATUS با حداکثر ۴۰ خط، CHANGELOG [Unreleased]، FEATURES و state lineهای README با واقعیت هماهنگ شوند.
- یک خط `date | task id | SHA | CI result | outcome` به `docs/reports/PROGRESS.md` اضافه شود؛ این گزارش تنها محل نگهداری SHAهای task است.
- docs close-out با پیام `docs: sync after <task> (PLAN <id>)` commit و CI آن نیز بررسی شود.
- پس از هر task، گزارش سه‌خطی فارسی Done / CI on exact SHA / Next ارسال شود.

## امنیت و حریم خصوصی

- Secret، token، keystore، credential بروکر، متن خام اعلان MT5، دادهٔ واقعی معامله/سلامت یا اطلاعات شخصی در کد، log یا artifact عمومی قرار نگیرد.
- NotificationListener فقط با هر دو gate فعال کار کند؛ revoke هر کدام باید capture را متوقف کند.
- ورودی فایل، external intent و payload اعلان در مرز Native اعتبارسنجی شود.
- دادهٔ کاربر بدون backup، migration و recovery plan تغییر مخرب نکند.
