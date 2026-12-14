# Contributing

Thank you for your interest in Life & Trading Assistant.

This repository is maintained by one engineer who works through either a local clone or the GitHub connector. Product maintenance is committed directly to the canonical `main` branch in small, task-scoped changes. The owner is not a developer and does not perform routine source edits.

## Before you start

- Read [AGENTS.md](AGENTS.md), [the execution plan](docs/PLAN.md), [current status](docs/STATUS.md) and [architecture](docs/ARCHITECTURE.md).
- Before each task, fetch `origin`, fast-forward local `main` to `origin/main`, and confirm the working tree is clean. Never work from a stale local main.
- Use GitHub Issues or Discussions for bug reports, feature proposals and design feedback.
- All work is delivered on `main`. Do not create topic branches, tags, pull requests or draft pull requests; Git history is the backup.

## Native development rules

- The product is Kotlin + Jetpack Compose. Do not add product features to the archived WebView/PWA sources.
- Preserve local-first/offline behavior: no INTERNET permission, backend, analytics, account service or cloud SDK in the offline build.
- Do not add broker credentials or automated order execution.
- MT5 notification ingestion is read-only, opt-in and requires Android Notification Access plus separate in-app consent.
- Room schema changes require a generated snapshot, migration, data-preservation tests, backup codec update and backward-compatible restore tests.
- Do not hand-edit generated Room schema JSON.
- Every visible app string must have English and Persian resources; preserve RTL and LTR financial values, TalkBack and font-scale behavior.

## Validation and delivery

- When a local clone is available, run `python3 scripts/validate-native-safety.py`, `python3 scripts/validate-native-runtime.py`, `python3 scripts/validate-native-quality.py`, `python3 scripts/test-docs-sync-policy.py` and `DOCS_SYNC_LOCAL_ONLY=1 python3 scripts/check-docs-sync.py` before every push. The docs-sync check also runs local link and repository-showcase validation.
- When the Android SDK and dependencies are available, also run `./gradlew --no-daemon -PfastCi=true testDebugUnitTest assembleDebug`. If the local environment is unavailable, do not fight it: report that local checks were not run and use GitHub CI as the compiler.
- The required GitHub check is `Android Debug + Room schema` on the exact `main` commit. A task is not verified until that check succeeds on its exact SHA.
- Use small commits with messages in the format `<area>: <what> (PLAN <id>)`.
- Never weaken, delete or skip tests. Do not claim device QA, a release or real screenshots without evidence.
- If a direct push to `main` is rejected, stop and report the exact error and the repository setting the owner must change.

## فارسی

این مخزن توسط یک مهندس با clone محلی یا GitHub connector نگهداری می‌شود و تغییرات محصول مستقیماً با commitهای کوچک روی `main` قرار می‌گیرند. پیش از هر task، `origin/main` باید fetch و fast-forward شود و working tree تمیز باشد؛ هیچ شاخه، tag یا Pull Request جدیدی ساخته نمی‌شود. برای گزارش خطا، پیشنهاد قابلیت یا بازخورد طراحی از Issues یا Discussions استفاده کنید؛ گردش‌کار شاخهٔ موقت یا Pull Request در این پروژه استفاده نمی‌شود.

- ابتدا [AGENTS.md](AGENTS.md)، [برنامه اجرایی](docs/PLAN.md)، [وضعیت جاری](docs/STATUS.md) و [معماری](docs/ARCHITECTURE.md) را بخوانید.
- محصول فقط Native Android با Kotlin و Jetpack Compose است؛ WebView/PWA آرشیوی مقصد توسعه نیست.
- اصل آفلاین و ذخیره‌سازی محلی حفظ شود؛ مجوز INTERNET، backend، analytics، حساب کاربری یا cloud SDK اضافه نشود.
- دریافت اعلان MT5 فقط‌خواندنی و با دو رضایت مستقل است؛ هیچ سفارش معاملاتی ثبت، ویرایش یا بسته نمی‌شود.
- تغییر Room به snapshot تولیدشده، migration، تست حفظ داده، افزایش backup codec و تست restore سازگار نیاز دارد.
- تست‌ها را ضعیف، حذف یا skip نکنید و نتیجهٔ تأییدنشده را PASS اعلام نکنید.
