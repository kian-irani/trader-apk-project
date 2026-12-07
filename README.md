<div align="center">

<img src="docs/brand/hero.svg" alt="Life & Trading Assistant — Plan. Trade. Reflect." width="100%">

[![Android Build](https://github.com/kian-irani/trader-apk-project/actions/workflows/android-build.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/android-build.yml)
[![JavaScript Tests](https://github.com/kian-irani/trader-apk-project/actions/workflows/javascript-tests.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/javascript-tests.yml)
[![CodeQL](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml)
[![Latest Preview](https://img.shields.io/github/v/release/kian-irani/trader-apk-project?include_prereleases&label=latest%20preview&color=76B900)](https://github.com/kian-irani/trader-apk-project/releases)

**[فارسی](README.fa.md) · [Android Releases](https://github.com/kian-irani/trader-apk-project/releases) · [Documentation](docs/)**

</div>

---

## A calmer system for life and trading

**Life & Trading Assistant** brings daily planning and trading discipline into one mobile-first workspace. It is designed around a simple loop:

<p align="center">
  <b>PLAN</b> → <b>REMIND</b> → <b>ACT</b> → <b>RECORD</b> → <b>REVIEW</b> → <b>IMPROVE</b>
</p>

The product target is a comprehensive **native Android application** with a Persian-first, RTL interface. The Native app now includes onboarding/settings, Today and Planner, daily Checklist, sleep and habits, local reminders, workout plans and sessions, hydration and optional nutrition logs, and study/focus sessions. Trading and Reports remain unfinished Native destinations. The legacy WebView Activity remains non-exported; its assets remain transition/reference code until NATIVE-14. Web/PWA is deferred.

> **Project status:** Native product reset approved. There are no active users or operational data, so the Native data model can be designed cleanly without migration from experimental WebView storage. Existing Hybrid code is a reference only; reuse business logic only after audit and tests.

## Product preview

<div align="center">

| Today & routine | MT5 & positions | Trading journal |
|:---:|:---:|:---:|
| <img src="docs/today.png" alt="Today dashboard" width="250"> | <img src="docs/mt5.png" alt="MT5 activity" width="250"> | <img src="docs/journal.png" alt="Trading journal" width="250"> |

<sub>Repository screenshots are illustrative snapshots of the current interface; see the app and release notes for the exact state of each build.</sub>

</div>

## Existing codebase (legacy reference)

The items below describe the current legacy Hybrid codebase, not completed features in the new Native Android application. Native replacements are tracked in PHASE 29 and must not be assumed available until implemented and tested.

| Area | Current state |
|---|---|
| Trading journal | Trade records, editing, screenshots, R-multiple fields, CSV and backup workflows in the existing interface |
| MetaTrader 5 | Read-only parsing of supported trade notifications through Android notification access |
| Daily planner | Recurring activities, daily status, weekly view and Android reminders |
| Sleep | Sleep/wake records, duration summaries and configurable reminders |
| Habits | Binary/quantitative tracking, streak and history foundations |
| Workouts | Exercise catalog, weekly plans, strength/cardio session logs, versioned local storage and Backup/Restore; workout reminders and device QA remain open |
| Reports & risk | Existing journal calculations and reporting tools; validate against your own broker statements before relying on them |

See [FEATURES](docs/FEATURES.md) for the verified feature inventory and [PLAN](docs/PLAN.md) for the live task board. Agent workflow is documented in [Agent Operations](docs/AGENT_OPERATIONS.md), with the verified Skill index in [.github/skills/README.md](.github/skills/README.md).

## Safety, privacy & product principles

- **No automated trading:** the app does not place, close, or modify MT5 orders or positions.
- **No broker password:** trading-account credentials are not requested.
- **Local-first:** personal and trading data are intended to remain on the device unless an explicit export or future opt-in feature says otherwise.
- **Quiet during trading:** routine and fitness prompts should not interrupt an active trading session; notification behavior is configurable and must remain context-aware.
- **Honest activity tracking:** a reminder is not proof that an activity was completed.
- **Legacy platform boundary:** Web/PWA artifacts are deferred and are not part of the Native MVP. The legacy Web and Android stores are separate; no cross-device sync is claimed.

## Get the app

<div align="center">

[![Download Android Preview](https://img.shields.io/badge/Android-Preview%20Releases-76B900?style=for-the-badge&logo=android&logoColor=white)](https://github.com/kian-irani/trader-apk-project/releases)

</div>

- Android downloads are currently **unsigned Debug Preview builds** unless a release explicitly states otherwise. They are for testing, not production distribution.
- No Native Preview has been published yet. Existing APK releases are legacy Hybrid previews and are not the new Native product.
- Read [Android build & install guide](README-APK.md) before installing an APK.

## Documentation

| Document | Purpose |
|---|---|
| [Product scope](docs/PRODUCT_SCOPE.md) | Product mission, boundaries and non-goals |
| [Execution plan](docs/PLAN.md) | Prioritized, checkable task board |
| [Master roadmap](docs/MASTER_ROADMAP.md) | Full product phases and acceptance criteria |
| [Project status](docs/PROJECT_STATUS.md) | Verified state, risks and technical debt |
| [Feature inventory](docs/FEATURES.md) | Implemented vs planned functionality |
| [Architecture](docs/ARCHITECTURE.md) | Native target architecture and legacy baseline |
| [Design system](docs/DESIGN_SYSTEM.md) | UI tokens, RTL and component guidance |
| [Build & test](docs/BUILD_AND_TEST.md) | Reproducible local and CI validation |
| [Changelog](CHANGELOG.md) | Version history |
| [Contribution guide](docs/CONTRIBUTING.md) | Branch, commit, tests and PR workflow |

## Development

The approved stack is Kotlin + Jetpack Compose. The current Native runtime includes Compose screens backed by Room v2 and DataStore for life planning, routines and wellness. Trading and Reports are not yet implemented. See [ADR-0001](docs/adr/ADR-0001-native-android-architecture.md) and [Project Status](docs/PROJECT_STATUS.md). GitHub Actions is the canonical build and validation environment.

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

The live execution board is [docs/PLAN.md](docs/PLAN.md). Product work is organized into phases with explicit acceptance criteria, tests and release evidence. Work is delivered through short-lived topic branches and Pull Requests into the sole canonical `main`; a task is marked complete only after its actual validation.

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


## Platform direction

Web/PWA is deferred and is not part of the Native Android product roadmap. Existing `web/` and WebView assets are legacy references only; no new product capability will be built on them.


Latest legacy Hybrid preview (not Native): [Trader Journal 0.7.0-preview.1](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1) · [Download APK](https://github.com/kian-irani/trader-apk-project/releases/download/v0.7.0-preview.1/app-debug.apk).


## Native Android migration status

PR #42 and PR #23 are closed without merge. Their Hybrid/WebView and JavaScript changes are reference material only; independently testable business logic may be ported selectively after review. NATIVE-02 through NATIVE-06 are merged; NATIVE-07 wellness CRUD completion is in PR #73 with exact-head Android and legacy workflow checks passing. Trading, MT5 ingestion, full backup/restore, analytics and WebView retirement remain future milestones. No claim of full Native completion or physical-device QA is made.


## Reliable long-running development workflow

Repository work follows the Resilient Task Execution Protocol (RTEP): large tasks are split into verifiable units without reducing scope; progress is checkpointed in `docs/PLAN.md` and committed to a topic branch; user-facing updates stay concise; and interrupted sessions resume from the latest committed handoff. Checkpointing is not a reason to stop work. See [AGENTS.md](AGENTS.md), the [delivery skill](.github/skills/github-project-phase-delivery/SKILL.md), and [the execution plan](docs/PLAN.md). This workflow improves recoverability but does not guarantee that the ChatGPT client itself will not freeze or crash.


## Project and agent instructions
The project-level collaboration charter is [MASTER_PROJECT_INSTRUCTIONS.md](MASTER_PROJECT_INSTRUCTIONS.md). Repository execution policy, live task state and evidence remain in [AGENTS.md](AGENTS.md), [docs/AGENT_OPERATIONS.md](docs/AGENT_OPERATIONS.md), the [delivery Skill](.github/skills/github-project-phase-delivery/SKILL.md) and [docs/PLAN.md](docs/PLAN.md). Validation follows a risk-based policy: run the smallest relevant checks and reserve full suites/builds for integration, high-risk and release gates; required PR CI is never bypassed.
