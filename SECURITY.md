# Security Policy / سیاست امنیتی

## Supported scope
Security reports are welcome for the Android application, Web/PWA, build workflows and repository configuration.

## Reporting a vulnerability
Please do not publish exploit details, broker credentials, tokens, keystores, account identifiers or private notification contents in a public Issue.

Use GitHub's private vulnerability reporting feature when it is enabled for this repository. Otherwise contact the maintainer directly through [@Kian_irani_t](https://t.me/Kian_irani_t) and share only the minimum information needed to reproduce the issue.

## Data and trading safety
- The application must never request a broker password.
- The application must not place, close or modify trading orders or positions.
- Personal and trading data should remain local unless the user explicitly exports or opts into a clearly documented feature.
- Debug APKs are preview builds and are not production-signed.

## فارسی
برای گزارش آسیب‌پذیری، جزئیات سوءاستفاده، رمز بروکر، توکن، Keystore، شناسه حساب یا متن خصوصی اعلان‌ها را در Issue عمومی منتشر نکنید.

در صورت فعال بودن، از گزارش خصوصی آسیب‌پذیری GitHub استفاده کنید؛ در غیر این صورت از طریق [پشتیبانی مستقیم](https://t.me/Kian_irani_t) تماس بگیرید و فقط حداقل اطلاعات لازم برای بازتولید مشکل را ارسال کنید.


## MT5 Auto Journal consent
- MT5 notification ingestion must remain off until the user explicitly enables Auto Journal.
- Android Notification Listener permission alone is not consent to ingest trade notifications.
- Legacy enabled preferences without the separate consent marker must be treated as not opted in.
- Disabling ingestion must preserve notifications already stored locally.
- Deleting the stored notification queue requires a separate confirmation action that states the item count and irreversible effect.
- See [MT5 Auto Journal consent and queue handling](docs/MT5_AUTO_JOURNAL.md).
