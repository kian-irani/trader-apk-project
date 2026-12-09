# Contributing

Thank you for considering a contribution to Life & Trading Assistant.

For the detailed Persian-first Native Android workflow and QA policy, see [docs/CONTRIBUTING.md](docs/CONTRIBUTING.md).

## Before you start
- Read [AGENTS.md](AGENTS.md), [the Plan](docs/PLAN.md) and [the architecture](docs/ARCHITECTURE.md).
- Open an issue or discussion for substantial proposals.
- Keep changes focused and use a short-lived branch with a pull request into `main`.

## Native development rules
- The target is Kotlin + Jetpack Compose. Do not add product features to the legacy WebView/PWA.
- Preserve local-first/offline behavior; no INTERNET permission, backend or analytics without an explicit reviewed decision.
- Do not add broker credentials or automated order execution.
- Treat MT5 notification ingestion as disabled until consent, parser, durable queue and review flow are implemented.
- Room schema changes require generated snapshots, migrations and compatibility tests.
- Do not hand-edit generated Room schema JSON.

## Validation
```bash
python3 scripts/validate-room-schemas.py
python3 scripts/validate-native-safety.py
./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug
```
Run checks relevant to changed paths and report skipped checks honestly.

## Commit and pull request
Use conventional prefixes such as `feat:`, `fix:`, `test:`, `docs:`, `ci:` and `refactor:`. Include scope, tests, risks and screenshots where relevant. Never upload real trade, health or personal data.

## فارسی
برای مشارکت، ابتدا [AGENTS.md](AGENTS.md)، [برنامه اجرایی](docs/PLAN.md) و [معماری](docs/ARCHITECTURE.md) را بخوان. تغییرات را محدود و در شاخه مستقل انجام بده و از طریق Pull Request به `main` بفرست.

- قابلیت جدید فقط در Kotlin و Jetpack Compose توسعه داده شود؛ WebView قدیمی مرجع است، نه مقصد توسعه.
- اصل ذخیره‌سازی محلی و آفلاین حفظ شود.
- رمز بروکر، سفارش خودکار یا داده واقعی سلامت و معاملات وارد مخزن نشود.
- تغییر دیتابیس به Migration و تست سازگاری نیاز دارد.
- تست‌های مرتبط را اجرا کن و تست اجرا‌نشده را PASS اعلام نکن.
