<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/banner.svg">
  <source media="(prefers-color-scheme: light)" srcset="assets/banner-light.svg">
  <img src="assets/banner.svg" alt="Life & Trading Assistant — Plan your day, build routines and trade with discipline" width="100%">
</picture>

<p align="center"><img src="assets/logo-mark.svg" alt="Life & Trading Assistant app mark" width="76"></p>

[![CI](https://img.shields.io/github/actions/workflow/status/kian-irani/trader-apk-project/ci.yml?branch=main&style=for-the-badge&label=CI)](https://github.com/kian-irani/trader-apk-project/actions/workflows/ci.yml)
[![License](https://img.shields.io/badge/license-MIT-58A6FF?style=for-the-badge)](LICENSE)
[![Min SDK](https://img.shields.io/badge/Android-min%2026-3FB950?style=for-the-badge)](docs/INSTALL.md)
[![Stars](https://img.shields.io/github/stars/kian-irani/trader-apk-project?style=for-the-badge)](https://github.com/kian-irani/trader-apk-project/stargazers)
[![Issues](https://img.shields.io/github/issues/kian-irani/trader-apk-project?style=for-the-badge)](https://github.com/kian-irani/trader-apk-project/issues)
[![Last commit](https://img.shields.io/github/last-commit/kian-irani/trader-apk-project/main?style=for-the-badge)](https://github.com/kian-irani/trader-apk-project/commits/main)
![Native Preview](https://img.shields.io/badge/Native%20Preview-Wellness%20only-2EA043?style=for-the-badge)
[![CodeQL](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml)

**[English](README.md) · [فارسی](README.fa.md)**

[⬇️ Download / Releases](https://github.com/kian-irani/trader-apk-project/releases) · [🌐 Landing page (Pages activation pending)](https://kian-irani.github.io/trader-apk-project/) · [📚 Docs](docs/README.md) · [🗺️ Roadmap](docs/MASTER_ROADMAP.md) · [📢 Telegram](https://t.me/kian_irani_cdn_f) · [💝 Donate · TRON/TRC20](docs/community/DONATE.md)

</div>

---

# Life & Trading Assistant

**A native Android workspace for everyday structure and disciplined trading.**

## What is it?

A Persian-first native Android application that combines a personal day planner, routines, wellness records and a manual trading journal in one local-first workspace.

## Why it exists

Trading discipline is affected by the full day: sleep, preparation, focus, exercise, responsibilities and post-trade review. The app keeps those routines visible alongside manual trade records, without acting as a broker or automated trading system.

Life & Trading Assistant combines personal planning, routines, wellness tracking and a structured trading journal in one Persian-first, RTL-friendly application. It is built around a practical cycle:

<p align="center"><b>PLAN → REMIND → ACT → RECORD → REVIEW → IMPROVE</b></p>

The product is designed to help users manage the whole day—not just trading sessions. Life planning remains the foundation; trading tools are an integrated, safety-bounded module.

<blockquote>
<strong>Project state — 8 December 2026</strong><br>
NATIVE-01 through NATIVE-09 are integrated. NATIVE-10 includes opt-in MT5 notification capture, independent Android/in-app consent, a Room review inbox, explicit user-confirmed open/close trade import and bounded history. A confirmed clear-reviewed-history action is in PR #157 with Android CI in progress; physical-device listener lifecycle and MT5 format QA remain open. NATIVE-11 full-app Room + DataStore backup/restore is integrated: passphrase-encrypted export, SAF import/export, restore preview/confirmation, Settings entry and AtomicFile-backed rollback after process death. Automated migration, corrupted/truncated file, wrong-password, process-death and large-data tests (1,500 trades + 300 reminders) are covered; physical-device recovery QA remains open. NATIVE-12 Trading, Life, Wellness and Finance reports are integrated; account/currency normalization and final QA remain open. NATIVE-13 security hardening is in progress. PR #156 removed the Android WebView Activity, JavaScript bridge, legacy listener/alarm classes and web asset mirror; device smoke and parity QA remain open. UX-00…UX-07 are partially integrated, not complete. The published Native preview remains a limited Wellness-only unsigned Debug APK, not a full-product or production-signed release.
</blockquote>

## What is already in the Native app?

| Area | Integrated functionality |
|---|---|
| Foundation | Kotlin-first Android app, Jetpack Compose navigation, design foundation and local data layer |
| Onboarding & settings | First-run onboarding, persistent preferences, timezone/locale/units/theme/module settings and permission explanations |
| Today & planning | Today dashboard, Planner, calendar navigation, recurring tasks and daily checklist |
| Sleep & habits | Opt-in, read-only Health Connect sleep import; habit tracking and timezone-aware local reminders |
| Wellness | Workout plans and sessions/sets, hydration records, optional nutrition logs and study/focus sessions |
| Personal management | Personal tasks, events, calendar and finance records |
| Backup & restore | Encrypted full-app Room/DataStore backup, SAF export/import, restore preview and crash-recovery rollback; physical-device QA remains open |
| Trading — NATIVE-09/10 | Manual journal, checklist/R metrics, opt-in MT5 inbox, review/edit/discard and user-confirmed transactional import; permission/consent regression tests |

The table describes Native functionality integrated in the repository—not a claim that every planned product feature is complete. For the precise inventory, see [FEATURES.md](docs/FEATURES.md).

### Feature visuals

<picture><img src="assets/feature-planner.svg" alt="Daily planner illustration with tasks, routines and reminders" width="49%"></picture>
<picture><img src="assets/feature-journal.svg" alt="Manual trading journal illustration with synthetic sample R metrics" width="49%"></picture>
<picture><img src="assets/feature-wellness.svg" alt="Wellness and focus illustration for workout, hydration and study" width="49%"></picture>
<picture><img src="assets/feature-privacy.svg" alt="Privacy illustration for local records and user-controlled access" width="49%"></picture>

### Native UI previews

These are illustrative vector mockups derived from current Compose labels and flows, not screenshots captured from a running device.

![Three-screen showcase collage](assets/showcase-collage.svg)

Desktop layout concept: [desktop-preview.svg](docs/screenshots/desktop-preview.svg) — this is not an implemented desktop client.

| Today dashboard | Trading journal | Settings |
|---|---|---|
| ![Today dashboard UI preview](docs/screenshots/dashboard-preview.svg) | ![Trading journal UI preview](docs/screenshots/trading-preview.svg) | ![Settings UI preview](docs/screenshots/settings-preview.svg) |

## What is still being built?

| Milestone | Scope | State |
|---|---|---|
| UX-00…UX-07 | Native design system, module registry, native Settings, onboarding, dashboard, trading UX, planner and quality pass | In progress — UX-00 PR #91 |\n| NATIVE-10 | Opt-in MT5 notification ingestion, review queue, confirmed import and history controls | Integrated; PR #157 clear-reviewed-history UI in CI; physical-device lifecycle QA remains |
| NATIVE-11 | Unified encrypted Room + DataStore backup/restore orchestration | Integrated with automated migration/corruption/process-death/large-data tests; physical-device recovery QA remains |
| NATIVE-12 | Life, trading, risk and behavior analytics/reports | Trading, life, wellness and finance reports integrated; account/currency normalization and QA remain |
| NATIVE-13 | Security, accessibility, performance and quality assurance | Security guardrails integrated; full accessibility/performance/device audit remains |
| NATIVE-14 | Remove legacy WebView/runtime assets after Native feature parity | WebView Activity/bridge and APK web assets removed in PR #156; device smoke and parity QA remain |
| NATIVE-15 | Native release candidate, final validation and preview release | Planned |

**Important trading boundary:** monetary position sizing remains disabled until the user supplies valid account and instrument contract metadata. The MT5 integration is intended to read supported notifications only. The app must never request broker passwords or place, modify or close orders.

## Product principles

- **Native Android:** Kotlin, Jetpack Compose and native Android APIs; WebView/HTML/JavaScript are legacy reference material, not the target runtime.
- **Local-first and offline-first:** personal and trading records are stored locally. No backend, account system or cloud synchronization is part of the current MVP.
- **Persian-first and RTL:** Persian is a first-class interface language; symbols, prices and technical values retain correct LTR presentation.
- **Consent-based permissions:** explain each permission, request it only when needed and show how to revoke it.
- **No automated trading:** no broker credentials, order placement, position modification or automatic execution.
- **Honest records:** a reminder does not mean an activity was completed; uncertain imported events must be reviewed.
- **No invented financial or health targets:** user-defined values remain configurable and missing risk metadata is not guessed.

## Architecture & development

| Component | Current direction |
|---|---|
| Language & UI | Kotlin · Jetpack Compose · Material 3 |
| Persistence | Room · DataStore · Repository layer |
| Platform | Native Android APIs; local notifications and opt-in Health Connect |
| Build | JDK 17 · Gradle Wrapper 8.14.8 · Android SDK 36 |
| Quality gates | Android unit/Compose tests, Android lint, Room schema preflight, legacy regression checks and CodeQL |

The app is offline-first. Do not add network access, cloud sync, analytics collection or third-party transmission without an explicit product decision and privacy review.

<picture><img src="assets/diagram-architecture.svg" alt="Native architecture showing Compose, domain, repositories, Room, DataStore and Android services" width="100%"></picture>

## How it works in 60 seconds

1. Configure language, timezone, preferences and enabled modules.
2. Plan tasks and routines for the day.
3. Track habits, sleep, workouts, hydration and focus.
4. Record trades manually and review checklist/R metrics.
5. Review records and improve the next plan.

<picture><img src="assets/diagram-how-it-works.svg" alt="Workflow from configure and plan through action, recording, review and improvement" width="100%"></picture>

```mermaid
flowchart LR
  A[Configure] --> B[Plan] --> C[Act] --> D[Record] --> E[Review] --> F[Improve]
```

## Downloads & installation

| Platform | File | Notes |
|---|---|---|
| Android Native | [v0.7.0-preview.2](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.2) | Limited PHASE 07 Wellness-only unsigned Debug APK; not the full product |
| Historical Android preview | [GitHub Releases](https://github.com/kian-irani/trader-apk-project/releases) | Legacy Hybrid/WebView previews; not the current Native app |
| Desktop | Not available | No desktop client is implemented |

A limited **PHASE 07 Wellness Native preview** is published as an unsigned Debug APK for testing. It does not include the full product, MT5 journaling or unified app-wide Backup/Restore. No production-signed APK or Play Store release is claimed.

### Quick start for users

1. Open [GitHub Releases](https://github.com/kian-irani/trader-apk-project/releases).
2. Install only a release explicitly labelled **Native Preview**.
3. Review the release notes and SHA-256 checksum before installation.
4. Grant Android permissions only when enabling the feature that needs them.

### System requirements

| Target | Requirement | Status |
|---|---|---|
| Android | Android 8.0 / API 26 or newer | Supported minimum in build configuration |
| Build environment | JDK 17 · Android SDK 36 | Required to build from source |
| Desktop | No desktop client | Not implemented | 

### Build from source

Requirements: JDK 17, Android SDK Platform 36 and the committed Gradle Wrapper.

```bash
git clone https://github.com/kian-irani/trader-apk-project.git
cd trader-apk-project
./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug
```

The Debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. It is debug-signed and intended for testing, not production distribution. See [BUILDING.md](docs/BUILDING.md).

## Repository layout

```text
app/                 Native Android app (Kotlin / Compose)
app/src/main/        Manifest, UI, domain and data layers
app/src/test/        JVM, repository and Compose tests
app/schemas/         Room schema snapshots
docs/                Product, architecture and user documentation
docs-site/           Static bilingual project landing page
assets/              Original brand artwork and diagrams
store/               Store listing drafts and feature artwork
scripts/             Validation and artwork export scripts
.github/workflows/   CI, security, Pages and release automation
web/                 Legacy web/PWA reference; not the Native runtime
```

## MetaTrader notification logging

**Not active in the current Native build.** The legacy `MtListener.java` filters MetaTrader package names and a narrow quoted-ticket notification pattern, then queues text in SharedPreferences. The manifest keeps the listener disabled. This legacy pattern is not a supported-format guarantee.

Before Native activation, the project requires explicit Notification Access consent, conservative tested parsing, durable idempotent Room queueing, and a user review/edit/discard flow. Notification text can contain sensitive trading data; no broker credentials or order execution are involved. See [METATRADER-LOGGING.md](docs/METATRADER-LOGGING.md).

## Documentation

| Document | What it contains |
|---|---|
| [Product scope](docs/PRODUCT_SCOPE.md) | Mission, boundaries and non-goals |
| [Execution plan](docs/PLAN.md) | Prioritized tasks, acceptance criteria and next handoff |
| [Master roadmap](docs/MASTER_ROADMAP.md) | Product phases and milestone definitions |
| [Current status](docs/STATUS.md) | Verified implementation state and blockers |
| [Feature inventory](docs/FEATURES.md) | Implemented, partial and planned features |
| [Architecture](docs/ARCHITECTURE.md) | Native architecture and legacy boundary |
| [Design system](docs/DESIGN_SYSTEM.md) | Visual tokens, RTL and UI guidance |
| [Build & test](docs/BUILD_AND_TEST.md) | Local and CI validation instructions |
| [Changelog](CHANGELOG.md) | Version and milestone history |
| [Support & donations](docs/community/DONATE.md) | Optional support channels and TRON address |
| [Project plan entry point](docs/PLAN.md) | Root-level pointer to the detailed execution plan |
| [Reading guide](docs/GETTING_STARTED.md) | Recommended contributor and user reading order |
| [Documentation index](docs/README.md) | Full user, developer and repository guides |
| [Brand guide](docs/BRAND.md) | Product identity and visual system |
| [Routine planner](docs/ROUTINE-PLANNER.md) | Planning inputs and current schedule boundaries |
| [MetaTrader logging](docs/METATRADER-LOGGING.md) | Current disabled state and future read-only design |
| [Repository settings](docs/REPO-SETTINGS.md) | GitHub metadata and owner-only actions |
| [Repository profile](docs/REPOSITORY_PROFILE.md) | Prepared GitHub description, topics and social-preview handoff |

## Privacy & security

- Local-first storage with Room and DataStore; no backend account or cloud sync in the current Native MVP.
- Optional Health Connect sleep import is read-only and permission-based.
- MT5 NotificationListener is disabled until the safe opt-in pipeline is complete.
- No broker passwords, order placement or automatic position management.
- Read [PRIVACY.md](PRIVACY.md) and [SECURITY.md](SECURITY.md).

## Project workflow

Development uses short-lived topic branches and Pull Requests into the sole canonical `main` branch. A milestone is complete only after implementation, relevant tests, exact-head CI, merge and post-merge verification. Historical notes in the Plan/Roadmap are retained for traceability; the latest status snapshot is authoritative.

- [Issues & task tracking](https://github.com/kian-irani/trader-apk-project/issues)
- [Pull requests](https://github.com/kian-irani/trader-apk-project/pulls)
- [GitHub Actions](https://github.com/kian-irani/trader-apk-project/actions)
- [Releases](https://github.com/kian-irani/trader-apk-project/releases)

## Repository activity

![Star History Chart](https://api.star-history.com/svg?repos=kian-irani/trader-apk-project&type=Date)

[GitHub activity pulse](https://github.com/kian-irani/trader-apk-project/pulse) · [Star history](https://star-history.com/#kian-irani/trader-apk-project&Date)

A Repobeats embed is not configured for this repository; no project-specific embed URL is fabricated.

## License & credits

Released under the [MIT License](LICENSE). Built with Kotlin, Jetpack Compose, AndroidX, Room and DataStore. See the project source and [architecture guide](docs/ARCHITECTURE.md) for implementation details.

## Contributing

Bug reports, reproducible test cases and focused contributions are welcome. Before opening a large change, review [AGENTS.md](AGENTS.md), the [contribution guide](docs/CONTRIBUTING.md) and the [delivery workflow](.github/skills/github-project-phase-delivery/SKILL.md). Never commit credentials, signing keys, tokens or personal trading data.

## Community & contact

- **GitHub profile:** [kian-irani](https://github.com/kian-irani)
- **Telegram channel:** [@kian_irani_cdn_f](https://t.me/kian_irani_cdn_f)
- **Direct support:** [@Kian_irani_t](https://t.me/Kian_irani_t)
- **Instagram:** [@kian_ghoroneh_t](https://www.instagram.com/kian_ghoroneh_t/)

## 💝 Support / Donate

Life & Trading Assistant is free to use. Donations are **optional** and do not unlock features, change the roadmap or guarantee priority support. If this independent project is useful to you, you can support development:

**TRON network — TRC20**

```text
TEVuoZ7574341zbc8pc5jrrBrgqGGMys5q
```

[💝 Full donation details](docs/community/DONATE.md) · [Telegram support](https://t.me/Kian_irani_t)

> **Transfer safety:** use the TRON network and TRC20 only. Verify the complete address and network in your wallet before confirming. Blockchain transfers are generally irreversible; send only what you can comfortably afford. This is a voluntary donation, not a purchase, investment or promise of return.

---

## Disclaimer

This is a personal planning and trade-journaling tool, not financial advice, a broker, a signal service or an automated trading system. Trading involves substantial risk, including loss of capital. Verify calculations independently and never rely on the app as the sole basis for a financial decision.

<div align="center">

**Built by [Kian Irani](https://github.com/kian-irani)**

[GitHub](https://github.com/kian-irani) · [Telegram](https://t.me/kian_irani_cdn_f) · [Support](https://t.me/Kian_irani_t) · [فارسی](README.fa.md)

</div>
