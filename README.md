<div align="center">

<img src="docs/brand/hero.svg" alt="Life & Trading Assistant — Plan. Trade. Reflect." width="100%">

[![Android Build](https://github.com/kian-irani/trader-apk-project/actions/workflows/android-build.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/android-build.yml)
[![JavaScript Tests](https://github.com/kian-irani/trader-apk-project/actions/workflows/javascript-tests.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/javascript-tests.yml)
[![CodeQL](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml)
[![Latest Preview](https://img.shields.io/github/v/release/kian-irani/trader-apk-project?include_prereleases&label=latest%20preview&color=76B900)](https://github.com/kian-irani/trader-apk-project/releases)

**[فارسی](README.fa.md) · [Web App](https://kian-irani.github.io/trader-apk-project/) · [Android Releases](https://github.com/kian-irani/trader-apk-project/releases) · [Documentation](docs/)**

</div>

---

## A calmer system for life and trading

**Life & Trading Assistant** brings daily planning and trading discipline into one mobile-first workspace. It is designed around a simple loop:

<p align="center">
  <b>PLAN</b> → <b>REMIND</b> → <b>ACT</b> → <b>RECORD</b> → <b>REVIEW</b> → <b>IMPROVE</b>
</p>

The Android app is a Persian-first, RTL application built with a lightweight Android WebView shell and local web assets. The installable Web/PWA is maintained in this same repository under [web/](web/).

> **Project status:** Active development. Workout planning, session logging, versioned local storage and safe Backup/Restore are implemented and covered by CI. A native-first Android UX migration is under review in [PR #42](https://github.com/kian-irani/trader-apk-project/pull/42); it is not included in the published Preview APK yet. The PR's automated checks pass on its validated code/test commit, but branch reconciliation and physical-device QA remain open. The web PWA is separate and cross-device synchronization is not provided.

## Product preview

<div align="center">

| Today & routine | MT5 & positions | Trading journal |
|:---:|:---:|:---:|
| <img src="docs/today.png" alt="Today dashboard" width="250"> | <img src="docs/mt5.png" alt="MT5 activity" width="250"> | <img src="docs/journal.png" alt="Trading journal" width="250"> |

<sub>Repository screenshots are illustrative snapshots of the current interface; see the app and release notes for the exact state of each build.</sub>

</div>

## What is available

| Area | Current state |
|---|---|
| Trading journal | Trade records, editing, screenshots, R-multiple fields, CSV and backup workflows in the existing interface |
| MetaTrader 5 | Read-only parsing of supported trade notifications through Android notification access |
| Daily planner | Recurring activities, daily status, weekly view and Android reminders |
| Sleep | Sleep/wake records, duration summaries and configurable reminders |
| Habits | Binary/quantitative tracking, streak and history foundations |
| Workouts | Exercise catalog, weekly plans, strength/cardio session logs, versioned local storage and Backup/Restore; workout reminders and device QA remain open |
| Reports & risk | Existing journal calculations and reporting tools; validate against your own broker statements before relying on them |

See [FEATURES](docs/FEATURES.md) for the verified feature inventory and [PLAN](docs/PLAN.md) for the live task board.

## Safety, privacy & product principles

- **No automated trading:** the app does not place, close, or modify MT5 orders or positions.
- **No broker password:** trading-account credentials are not requested.
- **Local-first:** personal and trading data are intended to remain on the device unless an explicit export or future opt-in feature says otherwise.
- **Quiet during trading:** routine and fitness prompts should not interrupt an active trading session; notification behavior is configurable and must remain context-aware.
- **Honest activity tracking:** a reminder is not proof that an activity was completed.
- **No false synchronization:** Android and Web currently maintain separate local data. Export/backup is the supported transfer path unless a future sync feature is explicitly implemented.

## Get the app

<div align="center">

[![Download Android Preview](https://img.shields.io/badge/Android-Preview%20Releases-76B900?style=for-the-badge&logo=android&logoColor=white)](https://github.com/kian-irani/trader-apk-project/releases)
[![Open Web App](https://img.shields.io/badge/Web-Open%20PWA-1F6FEB?style=for-the-badge&logo=pwa&logoColor=white)](https://kian-irani.github.io/trader-apk-project/)

</div>

- Android downloads are currently **unsigned Debug Preview builds** unless a release explicitly states otherwise. They are for testing, not production distribution.
- The web app is a separately maintained PWA. Install it from a supported browser when the live site is available.
- Read [Android build & install guide](README-APK.md) before installing an APK.

## Documentation

| Document | Purpose |
|---|---|
| [Product scope](docs/PRODUCT_SCOPE.md) | Product mission, boundaries and non-goals |
| [Execution plan](docs/PLAN.md) | Prioritized, checkable task board |
| [Master roadmap](docs/MASTER_ROADMAP.md) | Full product phases and acceptance criteria |
| [Project status](docs/PROJECT_STATUS.md) | Verified state, risks and technical debt |
| [Feature inventory](docs/FEATURES.md) | Implemented vs planned functionality |
| [Architecture](docs/ARCHITECTURE.md) | Android/WebView/JavaScript architecture |
| [Repository roles](docs/REPOSITORY_ROLES.md) | Canonical Android/Web sources, versioning and platform boundaries |
| [Design system](docs/DESIGN_SYSTEM.md) | UI tokens, RTL and component guidance |
| [Build & test](docs/BUILD_AND_TEST.md) | Reproducible local and CI validation |
| [Changelog](CHANGELOG.md) | Version history |
| [Contribution guide](docs/CONTRIBUTING.md) | Branch, commit, tests and PR workflow |

## Development

The Android project uses Java, Gradle and HTML/CSS/JavaScript assets. GitHub Actions is the canonical build and validation environment.

Run the notification parser tests:

\`\`\`bash
node tests/mt.js
\`\`\`

Build a local Debug APK (requires a compatible JDK/Android SDK and Gradle installation):

\`\`\`bash
gradle --no-daemon clean assembleDebug
\`\`\`

Do not add signing keys, passwords, tokens or other secrets to the repository. Production signing is handled separately through protected GitHub Actions Secrets.

## Roadmap & project operations

The live execution board is [docs/PLAN.md](docs/PLAN.md). Product work is organized into phases with explicit acceptance criteria, tests and release evidence. Work is delivered through topic branches and Pull Requests; a task is marked complete only after its actual validation.

- [Open Issues](https://github.com/kian-irani/trader-apk-project/issues)
- [Pull Requests](https://github.com/kian-irani/trader-apk-project/pulls)
- [GitHub Actions](https://github.com/kian-irani/trader-apk-project/actions)
- [Releases](https://github.com/kian-irani/trader-apk-project/releases)

## Community & contact

- **Telegram channel:** [@kian_irani_cdn_f](https://t.me/kian_irani_cdn_f)
- **Direct support:** [@Kian_irani_t](https://t.me/Kian_irani_t)
- **Source code:** [GitHub · kian-irani](https://github.com/kian-irani)

## Support the work

The app is intended to remain useful without a donation. If you choose to support development and infrastructure costs, see the optional [Support & Donation page](DONATE.md). Donations do not unlock features or affect support priority.

---

<div align="center">

**Built with care by [Kian Irani](https://github.com/kian-irani)**

[فارسی](README.fa.md) · [Telegram](https://t.me/kian_irani_cdn_f) · [Support](https://t.me/Kian_irani_t)

</div>


## Web application

The canonical browser app is in [`web/`](web/), deployed with GitHub Pages at https://kian-irani.github.io/trader-apk-project/. Android's WebView assets are synchronized from this source. Browser and Android data remain separate; use the in-app backup/export flow to move data. See [Web/PWA documentation](docs/WEB_PWA.md).


Latest preview: [Trader Journal 0.7.0-preview.1](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1) · [Download APK](https://github.com/kian-irani/trader-apk-project/releases/download/v0.7.0-preview.1/app-debug.apk).


## Native Android migration status

The Android-first navigation and native overview screens are under review in [PR #42](https://github.com/kian-irani/trader-apk-project/pull/42). Its validated code/test commit has passing JavaScript, Android Debug, Web PWA and CodeQL workflows. The PR is **not merged**; detailed CRUD and some secondary screens remain in WebView, and physical-device QA is still pending. No new preview release is claimed for this work.


## Current development branch — PR #42

The open Native UX branch includes a resumable first-run setup wizard, a fully native Android Settings/permissions dashboard, a separate MT5 Notification Listener permission and Auto Journal switch, and optional Health Connect sleep import. These changes are implemented in source but are **not merged or included in the published Preview APK**. Automated checks passed on the preceding code head; the latest sleep-navigation fix and regression assertions still require fresh CI. Physical-device QA remains pending.


## Settings and onboarding (open PR #42)

The current development branch adds a resumable first-run wizard, Native Settings, separate MT5 listener/Auto Journal controls, and Health Connect READ_SLEEP import with optional once-daily foreground sync. These features remain in open PR #42 and are not in the published APK. The latest sleep-navigation fix and its new static regression checks require fresh CI; physical-device QA remains pending.


## واردکردن خواب از Health Connect (PR باز شماره ۴۲)

در شاخه توسعه، واردکردن دستی و با اقدام کاربر برای خواب ۳۰ روز اخیر از Health Connect اضافه شده است. برنامه فقط داده جلسه خواب را می‌خواند، منبع و زمان‌ها را محلی نگه می‌دارد، از ورود تکراری جلوگیری می‌کند و اطلاعات دستی قبلی را بازنویسی نمی‌کند. برنامه‌هایی مانند Samsung Health فقط در صورتی قابل خواندن‌اند که داده خواب را به Health Connect همگام کرده باشند. همگام‌سازی پس‌زمینه هنوز وجود ندارد و تست گوشی باقی است.


## Health Connect sync options (development branch)

Users can manually import sleep sessions, or opt into foreground auto-sync after granting READ_SLEEP. Auto-sync runs only when the app is opened/resumed and at most once per local day; no background service is used. The auto-sync implementation is in open PR #42, not the published APK. The latest sleep-navigation and MT5 Auto Journal/package-policy changes passed exact-head CI on 2026-12-06; physical-device QA remains pending.


## تنظیمات Native اندروید (PR باز شماره ۴۲)

صفحه تنظیمات APK اکنون یک صفحه Native واقعی با رابط راست‌چین است و وضعیت/دکمه‌های واقعی مجوز اعلان برنامه، ژورنال MT5 و Health Connect را نشان می‌دهد. نسخه وب/PWA صفحه تنظیمات HTML خودش را حفظ می‌کند. صفحه خوش‌آمدگویی هنوز با WebView رندر می‌شود، اما به‌صورت تمام‌صفحه روی پوسته Native نمایش داده می‌شود. تست خودکار موفق است؛ تست گوشی باقی مانده و این تغییر هنوز در APK منتشرشده نیست.


### Sleep form navigation fix (open PR #42)

The Settings > Sleep shortcut now reveals the editable WebView details before scrolling to the sleep form. The previous navigation path could keep the WebView hidden behind Native Home. Static regression checks cover the route and the date/time/reminder/quality/notes/save controls. Exact-head CI and device verification are still pending.


## Latest audit and CI — 2026-12-06

The full source/UI/UX audit is recorded in [docs/REPOSITORY_AUDIT_2026-12-06.md](docs/REPOSITORY_AUDIT_2026-12-06.md). The audit HEAD passed JavaScript Tests, Web PWA Validation, Android Debug/JUnit/APK and both CodeQL language analyses. PR #42 remains open and unmerged; the APK is a test artifact, not a public release. Physical-device QA is pending. P0 #48 explicit opt-in and queue-preservation implementation is complete in PR #42 and passed exact-head CI; Issue #48 remains open only for physical-device QA and owner review. P1 #49 has begun with an exact official MT4/MT5 package allowlist; event dedupe and queue reliability remain in progress.


## Latest exact-head CI — 2026-12-06

Branch `feat/native-ux-finalization`, commit `14107bab29fc2c34595edf3ba6eb819738f49f8b`: JavaScript Tests #47640258623, Web PWA #47640258630, Android Debug/JUnit/APK #47640258571 and CodeQL #47640258577 all passed. Test APK artifact #15983653065 (SHA-256 `58dfa1bc13b05dc870c91312c1caae9c9f8b15379ed2c98a03731d25113ea1f3`) is a CI artifact only, not a public release. PR #42 remains open/unmerged; physical-device QA remains pending.


## Reliable long-running development workflow

Repository work follows the Resilient Task Execution Protocol (RTEP): large tasks are split into verifiable units without reducing scope; progress is checkpointed in `docs/PLAN.md` and committed to a topic branch; user-facing updates stay concise; and interrupted sessions resume from the latest committed handoff. Checkpointing is not a reason to stop work. See [AGENTS.md](AGENTS.md), the [delivery skill](.github/skills/github-project-phase-delivery/SKILL.md), and [the execution plan](docs/PLAN.md). This workflow improves recoverability but does not guarantee that the ChatGPT client itself will not freeze or crash.


## Project and agent instructions
The project-level collaboration charter is [MASTER_PROJECT_INSTRUCTIONS.md](MASTER_PROJECT_INSTRUCTIONS.md). Repository execution policy, live task state and evidence remain in [AGENTS.md](AGENTS.md), [docs/AGENT_OPERATIONS.md](docs/AGENT_OPERATIONS.md), the [delivery Skill](.github/skills/github-project-phase-delivery/SKILL.md) and [docs/PLAN.md](docs/PLAN.md). Validation follows a risk-based policy: run the smallest relevant checks and reserve full suites/builds for integration, high-risk and release gates; required PR CI is never bypassed.


## HC-50 Health Connect import hardening (open PR #42)

The development branch now reads all Health Connect sleep pages with bounded pagination, timeout and cancellation. Start/end offsets determine local time independently; epoch timestamps preserve actual duration across DST. Missing offsets are rejected, legacy entries are retained with a review warning, and duplicate/conflict/invalid counts appear in Native and Web Settings. Manual entries are never overwritten. All four required workflows passed on SHA `3ca0497f5da5862da8b6ace14e9776340b1e34bf` (JS #47650218363, Android/JUnit #47650218287, Web PWA #47650218280, CodeQL #47650218306). Galaxy A53 device QA remains pending; this is not in the published APK.
