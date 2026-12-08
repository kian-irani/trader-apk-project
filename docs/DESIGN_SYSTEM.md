# استاندارد طراحی UI/UX

## وضعیت و دامنه Native — 2026-12-06

این سند شامل دو نوع مرجع است: خط پایه بصری و رفتار رابط Legacy مبتنی بر WebView، و اصولی که باید در Native بازپیاده‌سازی شوند. وضعیت‌های شاخه‌های قدیمی و CSS موجود به‌معنای تحویل Compose نیستند.

- ADR-0001 معماری Kotlin-first و Jetpack Compose را تثبیت کرده است.
- پیاده‌سازی پایه Compose Theme، Typography و Navigation در NATIVE-02 انجام شده است. NATIVE-03 صفحات Onboarding، Settings و Permission Center را به‌صورت Native اضافه کرده؛ Today، Planner، Checklist، Trading و Reports هنوز placeholder هستند.
- جهت بصری قابل استفاده مجدد: Navy/Charcoal و Teal/Emerald. فونت Vazirmatn در Legacy Web استفاده شده؛ Compose فعلاً از SansSerif سیستم و fallback Android استفاده می‌کند و فونت اختصاصی bundle نشده است.
- هدف دسترس‌پذیری Native: حداقل Touch Target برابر 48dp، پشتیبانی Font Scaling، TalkBack، فوکوس صفحه‌کلید، کنتراست و RTL/LTR ترکیبی.
- تم روشن/تیره باید با انتخاب کاربر و وضعیت سیستم سازگار باشد؛ رنگ‌ها نباید Hardcode پراکنده در Screenها شوند.


ظاهر محصول یکی از معیارهای اصلی کیفیت است. رابط باید حس یک محصول حرفه‌ای، منسجم، سریع و قابل اعتماد را منتقل کند؛ نه مجموعه‌ای از فرم‌ها و کارت‌های پراکنده.

## خط پایه بصری موجود (As-Is)

بررسی مستقیم سورس app/src/main/assets/index.html نشان می‌دهد:
- رابط فارسی و RTL است و فونت Vazirmatn دارد.
- عرض محتوای فعلی حداکثر ۶۴۰ پیکسل است.
- توکن‌های CSS برای پس‌زمینه، سطح، متن، مرز، رنگ تأکیدی و وضعیت تعریف شده‌اند.
- تم روشن/تیره وجود دارد و تم تیره از تنظیم سیستم یا data-theme استفاده می‌کند.
- رنگ تأکیدی فعلی طلایی/کهربایی است.
- ساختار محتوایی فعلی ۸ بخش دارد؛ ناوبری در شاخه ui/five-tab-navigation به پنج مقصد اصلی و زیرصفحه‌های گروهی تبدیل شده است.
- تب‌ها افقی پیمایش می‌شوند.
- کنترل‌ها حداقل ارتفاع ۴۴ پیکسل دارند.
- رابط از کارت، جدول، فرم و نمودار داخلی استفاده می‌کند.

این موارد از سورس کد استخراج شده‌اند. برای شروع بازطراحی، بررسی کد، منابع تصویری موجود در docs و اجرای تست‌ها کافی است؛ دریافت اسکرین‌شات از کاربر پیش‌شرط توسعه نیست.

## اصول طراحی

1. **Mobile-first:** طراحی برای گوشی و استفاده با یک دست.
2. **Persian RTL واقعی:** ترتیب آیکون، متن، اعداد، نمودار، ورودی و حرکت‌ها درست باشد.
3. **وضوح سلسله‌مراتب:** اولویت روز و اقدام بعدی سریع دیده شود.
4. **تراکم کنترل‌شده:** داشبورد شلوغ نشود؛ جزئیات در صفحات تخصصی بمانند.
5. **بازخورد فوری:** ذخیره، تکمیل، خطا، تعویق و وضعیت یادآور روشن باشد.
6. **ثبات:** رنگ، تایپوگرافی، فاصله و رفتار اجزا یکپارچه باشد.
7. **دسترس‌پذیری:** کنتراست، اندازه لمس و خوانایی رعایت شود.
8. **عدم پسرفت:** هیچ جریان فعلی به‌خاطر تغییر ظاهر حذف یا مختل نشود.

## جهت بصری

**Professional, Minimal, Dark Trading & Productivity**

- زمینه‌های Navy و Charcoal با سطوح لایه‌ای روشن‌تر
- رنگ تأکیدی Teal/Emerald؛ طلایی فقط در صورت معنای واقعی و محدود
- رنگ موفقیت، هشدار و خطا فقط برای وضعیت واقعی
- نمودار ساده با برچسب و واحد روشن
- آیکون‌های هم‌خانواده و معنادار
- انیمیشن کوتاه و کاربردی، بدون حرکت تزئینی مداوم

## توکن‌های طراحی

| توکن | قاعده |
|---|---|
| Background | Navy/Charcoal در تم تاریک؛ سطح خنثی و آرام در تم روشن |
| Surface | چند لایه سطح با اختلاف روشنایی کنترل‌شده |
| Accent | Teal/Emerald برای اقدام اصلی و وضعیت فعال |
| Semantic | سبز/قرمز/کهربایی فقط برای موفقیت/زیان/هشدار |
| Typography | Vazirmatn؛ سلسله‌مراتب مشخص برای عنوان، متن و داده |
| Spacing | مقیاس محدود و تکرارشونده |
| Radius | چند اندازه ثابت و محدود |
| Elevation | سایه کم؛ تفکیک عمدتاً با سطح و مرز |
| Motion | کوتاه، هدفمند و قابل کاهش |
| Touch target | Legacy وب حداقل ۴۴ پیکسل؛ Native Android حداقل ۴۸dp |

## پیاده‌سازی تاریخی Legacy در شاخه ui/design-system-refresh (مرجع وب؛ نه وضعیت Native main)

- تم تاریک Navy/Charcoal اکنون ظاهر پیش‌فرض است؛ تم روشن با data-theme="light" قابل override است.
- Accent اصلی Teal/Emerald است و رنگ‌های معنایی برای هشدار، خطا و موفقیت جدا هستند.
- سربرگ Life & Trading Assistant با نشان برند، زیرعنوان و نماد فعال اضافه شده است.
- ناوبری اصلی اکنون پنج مقصد دارد: خانه، برنامه، چک‌لیست، ترید و گزارش. زیرصفحه‌های ژورنال/قوانین/پوزیشن و گزارش/تحلیل در نوار دوم نمایش داده می‌شوند؛ هر هشت بخش قبلی قابل دسترسی مانده‌اند.
- کارت زنده «اقدام بعدی» از برنامه موجود محاسبه می‌شود؛ تاریخ شمسی بر مبنای Asia/Tehran، بازه زمانی فعالیت‌ها، نوار پیشرفت چک‌لیست و سه کارت خلاصه خواب برنامه‌ریزی‌شده/تعداد فعالیت/وضعیت سشن از داده واقعی نمایش داده می‌شوند.
- CSS مشترک برای کارت‌ها، فرم‌ها، دکمه‌ها، جداول، focus، disabled، loading، empty، error، success، reduced-motion و عرض‌های کوچک اعمال شده است.
- منطق MT5، JavaScript Bridge، ذخیره‌سازی و کلاس‌های Java در این مرحله تغییر نکرده‌اند.

این مرحله پایه Design System است، نه پایان فاز. بازآرایی کامل ناوبری پنج‌بخشی، پوشش حالت‌های اجزا و اعتبارسنجی Android هنوز باقی است.

## وضعیت پیاده‌سازی Native Compose در main — NATIVE-02

Snapshot: `629ce6d88a88f34de746b7aad4b7e522da706492`.

- `TraderJournalTheme` از Material 3 `darkColorScheme` و `LocalLayoutDirection.Rtl` استفاده می‌کند.
- رنگ‌های واقعی Compose: Primary `#35C7B4`، Teal Soft `#8AE0D4`، Background `#09131F`، Surface `#111E2B`، Surface Variant `#1B2B3A`، Text Primary `#EAF0F6`، Text Secondary `#B7C4D0` و Border `#34485A`.
- Typography tokens برای headline/title/body/label تعریف شده‌اند؛ FontFamily فعلی `SansSerif` است. Vazirmatn هنوز در منابع Native قرار نگرفته است.
- Navigation shell پنج مقصد اصلی دارد: Today، Planner، Checklist، Trading و Reports. Onboarding/Settings در NATIVE-03 پیاده‌سازی شده‌اند؛ Today/Planner/Checklist در NATIVE-05، Trading در NATIVE-09 و Reports در NATIVE-12 تکمیل می‌شوند.
- Theme روشن، Design System کامل، اجزای فرم/کارت مشترک، Font QA و Compose UI tests هنوز تکمیل نشده‌اند.
- Android Debug/JUnit، JavaScript Tests و CodeQL روی SHA فوق موفق‌اند؛ این شواهد رندر واقعی فونت/RTL یا Device QA را تأیید نمی‌کنند.

## معماری اطلاعات و ناوبری هدف

پوسته Native فعلی پنج مقصد placeholder دارد:
- **Today:** خلاصه روز، تاریخ انتخاب‌شده، اقدام بعدی و پیشرفت روزانه؛ Native Compose در NATIVE-05 پیاده‌سازی شده است.
- **Planner:** انتخاب تاریخ/هفته، فعالیت‌ها با زمان/مدت/اولویت/تکرار و CRUD؛ Native Compose در NATIVE-05 پیاده‌سازی شده است.
- **Checklist:** وضعیت روزانه فعالیت‌ها (برنامه‌ریزی‌شده، شروع‌شده، انجام‌شده، ردشده)؛ Native Compose در NATIVE-05 پیاده‌سازی شده است.
- **Trading:** برنامه‌ریز و ژورنال؛ تکمیل در NATIVE-09.
- **Reports:** گزارش‌ها و تحلیل‌ها؛ تکمیل در NATIVE-12.
- **Settings:** مسیر جداگانه و دائمی؛ تکمیل در NATIVE-03.

این نگاشت اولیه پنج‌گانه پیاده‌سازی شده است. هنگام اضافه‌شدن ماژول‌های جدید، گروه‌بندی باید بدون حذف قابلیت‌های قبلی تکامل یابد.

## داشبورد امروز

ترتیب اطلاعات:
1. تاریخ و وضعیت کلی روز
2. مهم‌ترین اولویت یا اقدام بعدی
3. برنامه زمانی نزدیک
4. پیشرفت فعالیت‌ها و عادت‌ها
5. یادآور بعدی و اقدام سریع
6. وضعیت جلسه معاملاتی و هشدار ریسک، فقط وقتی مرتبط است

تمام آمارها و نمودارها نباید در صفحه اول نمایش داده شوند.

## وضعیت‌های اجباری اجزا

- عادی، انتخاب‌شده و غیرفعال
- بارگذاری، موفقیت و خطا
- خالی یا بدون داده
- مجوز لازم یا ردشده در قابلیت‌های وابسته به Android
- فعالیت برنامه‌ریزی‌شده، شروع‌شده، انجام‌شده، ردشده و تعویق‌شده

## معیار پذیرش بصری

- متن فارسی بریده، وارونه یا ناهم‌تراز نباشد.
- عرض کوچک بدون اسکرول افقی ناخواسته کار کند.
- کنترل‌ها برای لمس انگشت مناسب باشند.
- رنگ به‌تنهایی حامل معنی نباشد.
- زمان، تاریخ، اعداد و واحدها روشن باشند.
- نمودار عنوان، برچسب و مقیاس داشته باشد.
- حالت خالی و خطا نیز طراحی شده باشد.
- تمام صفحات از یک Design System مشترک پیروی کنند.
- ذخیره‌سازی، ژورنال، آلارم، Notification Listener و Native Bridge رگرسیون نداشته باشند.

## روش بازبینی و اعتبارسنجی

1. سورس HTML/CSS/JS و تصاویر موجود مخزن را ممیزی کن.
2. نقشه صفحات و مسیرهای اصلی را استخراج کن.
3. داشبورد و یک جریان کامل را بازطراحی کن.
4. از تست خودکار و Build برای کشف رگرسیون استفاده کن.
5. در صورت وجود محیط شبیه‌ساز یا دستگاه، تست بصری را نیز اجرا کن؛ نبود آن نباید کار روی کد و تست‌های قابل اجرا را متوقف کند.
6. پس از تأیید معیارهای فنی، الگو را به سایر صفحات گسترش بده.


## NATIVE-05 implementation note

Today, Planner and Checklist use the shared Native Compose design system and the existing Room repository boundary. Automated Compose tests cover primary flows and status states. RTL rendering, narrow-device scrolling, touch targets and accessibility still require physical-device QA; passing CI is not a visual-device sign-off.

## Shared spacing token adoption — Native Compose (2026-12-08)

Use `TraderSpacing` for repeated layout gaps and content insets in feature screens. The established exact-value mapping is: 4dp → `xs`, 8dp → `sm`, 12dp → `md`, 16dp → `lg`, 20dp → `xl`, 24dp → `xxl`, and 32dp → `xxxl`. Prefer token values in `Arrangement.spacedBy`, `Modifier.padding` and spacer heights rather than introducing screen-local spacing constants.

This rule does not turn every dimension into spacing: icon/ring geometry, divider thickness, bounded heights, touch targets, and bespoke values such as 5dp/6dp/14dp remain explicit until their component contract is reviewed. Material 3 semantic color roles remain the source for foreground, surface and status colors. Token adoption is a consistency/refactoring step; it does not by itself establish visual sign-off or physical-device QA.
