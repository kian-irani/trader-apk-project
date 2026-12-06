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

The Android app is evolving into a hybrid Native/ WebView experience. The Android-first redesign in [PR #33](https://github.com/kian-irani/trader-apk-project/pull/33) currently implements five Native dashboards (Home, Planner, Checklist, Trading and Reports); Planner and Checklist include native completion controls, while Home, Trading and Reports remain read-only summaries with the existing editable forms retained in WebView. This PR is still Draft; its latest dashboard additions have not yet passed CI or device QA. The installable Web/PWA is maintained separately in this repository under [web/](web/).

> **Project status:** Active development. The Android-first Native shell and five read-only destination dashboards are under review in Draft PR #33. Trade editing, planner CRUD, detailed reports and other unfinished screens remain in WebView. The latest Native additions still require CI and Emulator/device QA. Android and Web PWA keep separate local data stores; cross-device synchronization is not provided.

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
| Workouts | Workout planning and session UI in active development; device QA and remaining persistence/reminder work are tracked in the plan |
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

The canonical browser app is in [`web/`](web/), configured for GitHub Pages at https://kian-irani.github.io/trader-apk-project/. The latest Pages deployment workflow on main passed (run 47592366686); independent HTTP/browser verification is still pending. Android's WebView assets are synchronized from this source. Browser and Android data remain separate; use the in-app backup/export flow to move data. See [Web/PWA documentation](docs/WEB_PWA.md).

> **Latest status update (2026-12-06):** PR #40 has been merged and the Pages deployment workflow passed (run 47592366686); independent HTTP verification remains pending. In the Native redesign branch, Planner and Checklist now have native completion controls backed by the existing WebView storage handlers. The Native PR still requires CI on its current head and device QA.


**Merged main baseline:** WorkoutStore (PR #38), Backup/Restore (PR #39) and the reports navigation fix (PR #40) are merged. GitHub Pages deployment and PWA validation passed on main (runs 47593215606 and 47593215623). Native redesign PR #33 remains Draft until its branch is synchronized, CI rerun and device QA completed.

> **Native branch synchronization:** PR #33 now includes the latest main baseline (WorkoutStore, Backup/Restore and the reports navigation fix). Branch head: 556c07c0ea1a7b6d1288913c0260887c57c34f1a; it is mergeable and remains Draft. CI on this new head and device QA are still pending. Native branch PWA cache is v5.

> **Native Trading update:** a native manual journal-entry dialog is now available from the Trading dashboard. It saves through the existing WebView journal handler; it does not place or modify MT5 orders. CI and device QA for this change are pending.


## Latest preview
[Trader Journal 0.7.0-preview.1](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1) · [Download APK](https://github.com/kian-irani/trader-apk-project/releases/download/v0.7.0-preview.1/app-debug.apk). This is an unsigned Debug preview for testing, not a production-signed release.

> **Native input update:** the manual journal form accepts Persian and Arabic numerals and has dedicated JUnit parser coverage. The latest Native branch adds Android unit tests to the build workflow; CI on the final synchronized head is pending.
