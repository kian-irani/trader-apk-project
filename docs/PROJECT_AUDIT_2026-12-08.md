# ممیزی مستندات و ریپو — 2026-12-08

## دامنه و روش

بررسی روی مخزن `kian-irani/trader-apk-project`، شاخه `main` با Commit مرجع `bd3ddbc60f9c30bc817dc2599e132d18b87c7abe` انجام شد. منابع بررسی‌شده شامل AGENTS، Skill اجرایی، Plan، Master Roadmap، Status، Architecture، Features، Build/Test، Structure، ADR-0001، Product Scope، MetaTrader Logging، Privacy، Security، Install، READMEهای دوزبانه، Changelog، Manifest، Gradle scripts، Wrapper properties، Native MT5 service، parser و repository بود. وضعیت PRها و GitHub Actions نیز با SHA دقیق بررسی شد.

## یافته‌های تأییدشده

| شناسه | شدت | یافته | اقدام |
|---|---|---|---|
| AUD-01 | High | `docs/PLAN.md` حدود 141,878 بایت، 152 heading و 518 checkbox داشت؛ handoffهای متعدد و snapshotهای superseded با برد زنده مخلوط شده بودند. | Plan به برد جاری فشرده تبدیل شد؛ سابقه در Git history باقی است. |
| AUD-02 | High | Roadmap شامل PHASEهای Web/PWA و هدف وب در کنار تصمیم Native-only بود؛ تعریف NATIVE-14 نیز با حذف Runtime در PR #156 تناقض داشت. | Roadmap حول Native بازچینی شد؛ NATIVE-14 فقط parity/dependency/device audit است. |
| AUD-03 | High | Status چند Snapshot تاریخی با SHA و وضعیت PR قدیمی داشت که می‌توانست مرجع جاری را مبهم کند. | Status به یک checkpoint با main SHA، Run IDها، PRهای باز و موانع جاری تبدیل شد. |
| AUD-04 | High | Build/Test شامل تاریخچه طولانی و وضعیت‌های منسوخ در کنار دستورهای جاری بود. | راهنمای اجرایی Native و root-cause CI بازنویسی شد. |
| AUD-05 | High | MetaTrader Logging می‌گفت Listener غیرفعال/پیاده‌سازی‌نشده است؛ اما Manifest سرویس Native را تعریف می‌کند و سورس `Mt5NotificationListenerService` دو Gate Android و in-app consent را قبل از خواندن متن بررسی می‌کند. | راهنمای MT5 و Privacy با سورس فعلی تطبیق داده شد؛ Device QA همچنان باز است. |
| AUD-06 | High | Features/Architecture تکرار NATIVE-12 و وضعیت‌های قدیمی Schema/PR داشتند؛ بعضی متن‌ها با account/currency v5 و PR #165 سازگار نبودند. | Feature inventory و Architecture یکپارچه و وضعیت‌محور بازنویسی شدند. |
| AUD-07 | Medium | README انگلیسی در جدول milestoneها یک literal `\\n` داشت که ردیف‌های Markdown را به‌هم می‌ریخت؛ وضعیت UX و PR #157 نیز کهنه بود. | جدول‌های README دوزبانه و توضیحات وضعیت به‌روز شدند. |
| AUD-08 | Medium | Structure سندهای root build را با پسوند `.kts` معرفی می‌کرد، در حالی که سورس واقعی از Groovy DSL یعنی `build.gradle` و `settings.gradle` استفاده می‌کند. | مسیرهای واقعی در Structure اصلاح شدند. |
| AUD-09 | Medium | Changelog دو عنوان سطح اول `# Changelog` داشت و یک بخش Unreleased تاریخی به‌صورت عنوان تکراری درج شده بود. | عنوان تکراری به بخش تاریخی governance تبدیل شد. |
| AUD-10 | High | ADR-0001 شامل snapshot پیش از مهاجرت بود (نبود Wrapper، Java/WebView و MtListener disabled) اما بدون هشدار تاریخی قابل اشتباه با وضعیت امروز بود. | یادداشت صریح تاریخی/منسوخ در ابتدای ADR افزوده شد. |
| AUD-11 | High | PR #178 تست Trading RTL/large-font را اضافه کرده اما Android CI روی assertion خط 64 شکست خورده است؛ 200 تست، 1 failure و 1 skipped. | در Plan/Status به‌عنوان QA-01 ثبت شد؛ علت نهایی هنوز باید با بازتولید بررسی شود. |
| AUD-12 | Medium | PRهای Dependabot باز شامل ارتقاهای Major Toolchain و Actions هستند؛ چند PR base قدیمی و non-mergeable دارند. | CI-02 برای triage هماهنگ و کنترل‌شده ثبت شد؛ هیچ ارتقای عمده‌ای بدون ماتریس سازگاری ادغام نمی‌شود. |

## شواهد CI و PR در زمان ممیزی

### main

- SHA: `bd3ddbc60f9c30bc817dc2599e132d18b87c7abe`
- Android CI: Run `48045750118` — success.
- CodeQL: Run `48045750113` — success.

### PR #179 — Native Preview publisher

- Head: `92c16b63497ebea29a5b6b076084d9aaa780cb71`.
- Android CI `48045889074`, Dependency Review `48045888934`, Documentation Link Check `48045888967` و Artwork `48045889100` موفق بودند.
- CodeQL `48045889060` در زمان بررسی در حال اجرا بود.
- نتیجه: هنوز Merge-ready اعلام نمی‌شود تا CodeQL و بازبینی Diff تکمیل شوند.

### PR #178 — Trading accessibility regression

- Head: `7a9022150108d6039e486d37294a390069ea559c`.
- Android CI: Run `48045732333` — failure.
- Job `147406289731`, Step 11؛ فرمان شامل `testDebugUnitTest lintDebug assembleDebug`.
- 200 tests completed, 1 failed, 1 skipped.
- Assertion شکست‌خورده: `onNodeWithText("XAUUSD • خرید").performScrollTo()` در خط 64.
- `LocalLayoutDirection.Rtl` در CompositionLocal صریحاً تنظیم شده است؛ بنابراین فرضیه قبلی مبنی بر نبود RTL در Robolectric علت اثبات‌شده نیست. بررسی باید روی semantics، lazy item composition، nested scroll و fixture متمرکز شود.

## وضعیت PRهای باز

- #179: انتشار Native Preview؛ در انتظار تکمیل CodeQL/بازبینی.
- #178: تست Trading؛ CI شکست دارد.
- #78–#88 (شامل #81): مجموعه Dependabot با baseهای قدیمی/تداخل احتمالی؛ #87 AGP 9.5.3، #88 Kotlin 2.5.0 و #85 Gradle 9.9.3 تغییرات Major هستند.
- #65: Workflow قدیمی prune شاخه؛ non-mergeable و نیازمند ارزیابی مجدد.

## محدودیت‌ها و مواردی که هنوز اثبات نشده‌اند

- این ممیزی جای تست فیزیکی گوشی را نمی‌گیرد.
- وضعیت Branch protection باید در تنظیمات مالک GitHub دوباره تأیید شود؛ اتصال فعلی مجوز Admin را اثبات نکرده است.
- همه لینک‌های مستندات باید توسط Documentation Link Check شاخه PR تأیید شوند؛ صرف وجود مسیر در Markdown اثبات لینک معتبر نیست.
- هیچ ادعایی درباره Production signing، Play Store release یا تکمیل کامل UX/Native محصول مطرح نمی‌شود.
- بررسی source/Manifest نشان می‌دهد سرویس MT5 Native دو Gate رضایت را اعمال می‌کند؛ اثبات کامل چرخه revoke/restart روی دستگاه واقعی همچنان باز است.

## خروجی این ممیزی

اسناد جاری `PLAN.md`, `MASTER_ROADMAP.md`, `STATUS.md`, `BUILD_AND_TEST.md`, `ARCHITECTURE.md`, `FEATURES.md`, `METATRADER-LOGGING.md`, `PRIVACY.md`, `INSTALL.md`, `README.md`, `README.fa.md`, `STRUCTURE.md` و `CHANGELOG.md` بازنویسی/همگام شدند. این گزارش ممیزی، دلیل تغییرات و شواهد زمان بررسی را نگه می‌دارد؛ وضعیت زنده همچنان فقط در STATUS است.

## GitHub Issue backlog reconciliation

در ادامه ممیزی، ۱۶ Issue باز مرتبط با پروژه بررسی شدند:

- ۱۲ Issue Native به‌روزرسانی شدند: #52, #49, #48, #51, #50, #32, #47, #46, #45, #44, #31 و #4.
- Issue #48 اکنون implementation را تکمیل‌شده ثبت می‌کند و فقط lifecycle/device QA باز است؛ default DataStore برابر false و دو Gate مستقل در capture coordinator بررسی شدند.
- Issue #49 با exact package allowlist، consent recheck، digest dedupe، Room inbox و confirmed import همگام شد؛ queue failure/reconnect/device QA باز است.
- Issue #51 پس از بررسی مستقیم `TradeRecord.init` و `TradeRiskCalculatorTest` اصلاح دامنه یافت: اعتبارسنجی جهت BUY/SELL از قبل در Domain وجود دارد؛ فقط پوشش Compose برای نمایش خطا و عدم ذخیره رکورد نامعتبر باز است.
- Issue #50 از مسیر قدیمی JavaScript به Kotlin/Native تغییر دامنه یافت؛ pagination بیش از ۱۰۰ session باید در سورس جاری اثبات شود.
- Issueهای #53 و #29 مربوط به PWA، #2 مربوط به Legacy baseline و #30 مربوط به انتقال مخزن قدیمی با دلیل `not_planned` بسته شدند. بستن #30 هیچ تغییری در مخزن قدیمی ایجاد نکرد.
- هیچ Issue یا سابقه‌ای حذف نشده است؛ شرح و معیارهای جدید در GitHub حفظ شده‌اند.


## Follow-up بعد از ممیزی اولیه

- PR #178 پس از اصلاح semantics/scroll با head `fd64f695e2745884a61f1c1d16fa9fc2accf44be` و پنج Check موفق ادغام شد؛ merge SHA: `98d51cc31821ec4045e29357ad16b5076ecac0a8`.
- Post-merge main CI `48049541320` و CodeQL `48049541305` در زمان این به‌روزرسانی هنوز در حال اجرا بودند.
- PR #179 روی head `491e16db893d9c06008bdfe96a7a818ebd4d27a2` تمام پنج Check را پاس کرده، اما پس از پیشروی main به‌علت PR #178 شاخه آن behind/non-mergeable شده است. باید تغییرات release workflow و validator روی آخرین main بازسازی و دوباره اعتبارسنجی شوند.
- PR #180 مستندات نیز بر مبنای main پیش از PR #178 ساخته شده و باید روی آخرین main تأییدشده بازسازی شود؛ تغییرات محتوایی آن حفظ می‌شوند.

## بررسی تکمیلی راهنماها و سیاست‌های مخزن

در دور دوم، `AGENTS.md`، Skill تحویل، Agent Operations، Master Project Instructions، Design System، Getting Started، FAQ، Troubleshooting، Building، User Guide، Contributing، Brand، Store Listing، Repository Profile و Repository Settings بررسی شدند.

یافته‌ها و اصلاحات:
- راهنمای Agent هنوز می‌گفت NotificationListener تا آینده غیرفعال بماند؛ این دستور با capture coordinator fail-closed و consent دوگانه فعلی ناسازگار بود. اکنون الزام دقیق «عدم Capture بدون هر دو Gate» جایگزین شده است؛ Device QA همچنان باز است.
- Skill و Governance به `PROJECT_STATUS.md` اشاره می‌کردند؛ منبع زنده اکنون `STATUS.md` است و لینک‌ها اصلاح شدند.
- دستورالعمل‌ها از WebView origins/Native bridge و PWA validation به مرزهای واقعی Native (imports، external intents/deep links و NotificationListener payloads) تغییر کردند.
- Design System قدیمی Web/CSS و placeholderهای اولیه Native را به‌عنوان وضعیت جاری معرفی می‌کرد؛ سند با tokenهای Compose، paletteهای Light/Dark/AMOLED، Vazirmatn/Inter، TraderSpacing و QA ماتریس Native بازنویسی شد.
- Brand Guide از رنگ سبز قدیمی `#76B900` استفاده می‌کرد؛ palette واقعی در `ui/theme/Color.kt` اکنون مرجع برند است.
- FAQ، Troubleshooting، Getting Started و User Guide ادعا می‌کردند Native APK یا MT5 pipeline در دسترس نیست/غیرفعال است؛ وضعیت Preview محدود Wellness-only و MT5 opt-in با QA فیزیکی باز جایگزین شد.
- Contributing هنوز دستورات Gradle سیستمی و checklist مبتنی بر WebView/PWA داشت؛ با فرمان‌های Wrapper و Gateهای Native بازنویسی شد.
- Store listing و Repository Profile اکنون MT5 dual-consent و محدودیت Preview را صادقانه بیان می‌کنند. GitHub Pages صرفاً صفحه معرفی ثابت و مستقل است، نه کلاینت وب/PWA محصول.


### اصلاح یافته Issue #51 پس از بررسی مستقیم سورس

بازبینی `app/src/main/java/ir/trader/journal/domain/model/Models.kt` نشان داد `TradeRecord.init` از قبل قیمت‌های مثبت/finite و هندسه BUY/SELL را enforce می‌کند؛ `TradeRiskCalculatorTest` نیز تست‌های Domain برای هر دو جهت دارد. بنابراین توصیف قبلی Issue #51 که آن را نقص واقعی منطق Domain معرفی می‌کرد، از Legacy form به ارث رسیده و برای Native نادرست بود. Issue و Plan اصلاح شدند تا فقط Compose-level error feedback، عدم فراخوانی onSave و optional/open-trade UX را پوشش دهند. از افزودن validator تکراری خودداری شد.

## Follow-up نهایی انتشار Native Preview

- PR #181 شامل `.github/workflows/release.yml`، `scripts/validate-android-workflows.py` و قالب Release Notes بود و با شش Check موفق ادغام شد.
- Merge SHA: `3b006eea20df654e5209beb713e7d733c762ede0`.
- Post-merge main Android CI `48051405629`, CodeQL `48051405663` و Documentation Link Check `48051405493` همگی PASS شدند.
- PR #179 به‌دلیل تکراری/قدیمی بودن پس از انتقال تغییرات به PR #181 بسته شد.
- PR #180 شاخه مستندات قدیمی بر مبنای main قبل از PR #178 بود؛ محتوای آن روی شاخه تازه از main جدید بازسازی می‌شود و PR قدیمی بسته خواهد شد.
