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

[⬇️ Download / Releases](https://github.com/kian-irani/trader-apk-project/releases) · [🌐 Landing page](https://kian-irani.github.io/trader-apk-project/) · [📚 Docs](docs/README.md) · [🗺️ Roadmap](docs/MASTER_ROADMAP.md) · [📢 Telegram](https://t.me/kian_irani_cdn_f) · [💝 Donate · TRON/TRC20](docs/community/DONATE.md)

</div>

---

# Life & Trading Assistant

**A native Android workspace for everyday structure and disciplined trading.**

## What is it?

A Persian-first native Android application that combines a personal day planner, routines, wellness records and a manual trading journal in one local-first workspace.

## Why it exists

Trading discipline is affected by the full day: sleep, preparation, focus, exercise, responsibilities and post-trade review. The app keeps those routines visible alongside manual trade records, without acting as a broker or automated trading system.


<p align="center"><b>PLAN → REMIND → ACT → RECORD → REVIEW → IMPROVE</b></p>

The product is designed to help users manage the whole day—not just trading sessions. Life planning remains the foundation; trading tools are an integrated, safety-bounded module.

> **Current delivery status**
> For the latest verified repository state, milestones, blockers and main CI evidence, see [docs/STATUS.md](docs/STATUS.md); exact per-task verification history is in [docs/reports/PROGRESS.md](docs/reports/PROGRESS.md), with the current source/branch truth audit in [docs/reports/DOCS-AUDIT.md](docs/reports/DOCS-AUDIT.md).
> The feature tables below summarize integrated capabilities; milestone acceptance remains governed by STATUS. Room schema v15 and generated snapshots 1..15 are committed on main; full-app backup codec v12 now serializes account/instrument profiles and trade references while retaining v1–v11 decode compatibility. The codec v12 restore and v1–v11 compatibility tests passed the exact-SHA Fast Gate; profile repository validation, bilingual local profile-management UI and trade-editor active/confirmed profile selection with fail-closed advisory sizing preview are integrated; multi-account reporting remains open.
> Repository review: all 66 non-main branches have evidence-backed C0–C4 dispositions; six unique PLAN candidates remain for direct-main re-derivation. No deleted branch is recreated and no archive tag is removed.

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
| Trading — NATIVE-09/10 | Manual journal, account/instrument profile draft/confirmation management, profile-linked trade selection and advisory sizing preview (manual volume is never filled), profile-ID/currency-isolated multi-account reports, checklist/R metrics and opt-in MT5 inbox; only a unique full-volume DEAL close with exact account + source-backed ticket may auto-apply, with visible audit and guarded Undo; ambiguous/unsupported events stay in Review |

The table describes Native functionality integrated in the repository—not a claim that every planned product feature is complete. For the precise inventory, see [FEATURES.md](docs/FEATURES.md).

### Feature visuals

<picture><img src="assets/feature-planner.svg" alt="Daily planner illustration with tasks, routines and reminders" width="49%"></picture>
<picture><img src="assets/feature-journal.svg" alt="Manual trading journal illustration with synthetic sample R metrics" width="49%"></picture>
<picture><img src="assets/feature-wellness.svg" alt="Wellness and focus illustration for workout, hydration and study" width="49%"></picture>
<picture><img src="assets/feature-privacy.svg" alt="Privacy illustration for local records and user-controlled access" width="49%"></picture>

### Native UI previews

These are illustrative vector mockups derived from current Compose labels and flows, not screenshots captured from a running device.

![Three-screen showcase collage](assets/showcase-collage.svg)

Desktop layout concept: [desktop-preview.svg](docs/screenshots/desktop-preview.svg) — illustration only; no desktop client is planned or implemented.

| Today dashboard | Trading journal | Settings |
|---|---|---|
| ![Today dashboard UI preview](docs/screenshots/dashboard-preview.svg) | ![Trading journal UI preview](docs/screenshots/trading-preview.svg) | ![Settings UI preview](docs/screenshots/settings-preview.svg) |

## What is still being built?

| Milestone | Scope | State |
|---|---|---|
| UX-00…UX-07 | Native design system, modules/settings, onboarding, dashboard, trading, planner and accessibility | Partial; acceptance criteria remain open |
| NATIVE-10 | MT5 notification listener, exact-match close import and audit trail | Partial; structured event persistence, exact account + source-backed ticket matching for eligible full-volume DEAL closes, visible before/after audit and conflict-safe Undo are integrated; broader event lifecycle and physical-device QA remain open |
| NATIVE-10.9 | Close candidate eligibility | Implemented; candidate selection is guarded by domain policy and regression tests |
| NATIVE-11 | Encrypted Room/DataStore backup and restore | Implemented with automated recovery tests; physical-device QA remains |
| NATIVE-12 | Life, trading, wellness and finance reports | Integrated; final calculation and UX review remain |
| NATIVE-13 | Security, accessibility and performance | Partial; full audit and device QA remain |
| NATIVE-13.1 | Shared component accessibility regression | Implemented; semantics and large-font regressions are covered; device QA remains |
| NATIVE-14 | Native parity and legacy retirement | Legacy source, asset mirror and all 10 regression suites are archived outside APK; physical-device smoke remains |
| NATIVE-15 | Native Release Candidate and Preview | Blocked until all quality and device gates pass |
| TRADE-EDIT | Closed-trade editing, append-only revisions and offline manual floating R | Slice A/B1 and B2 transactional repository/manual-mark persistence are integrated; Slice C Compose content, immutable host/state/callbacks and TradingScreen wiring are integrated; Fast Gate is green; Dialog-window checks are Heavy-only and device QA remains open |
| M3-M4 | User-entered account/instrument metadata and offline position sizing | Complete; domain validator/sizer, Room v15, codec v12, repository, bilingual profile-management UI, fail-closed trade-editor preview and profile-ID/currency-isolated multi-account reporting passed exact-SHA Fast Gate |

**Important trading boundary:** an advisory volume preview is available only after user-created account and instrument profiles are complete and explicitly confirmed, symbol/currency values match exactly, and valid entry/stop prices are supplied. The preview never fills or changes manual trade volume. No broker balance, contract value, price, FX conversion or lot size is inferred. MT5 is read-only; the app must never request broker passwords or place, modify or close orders.

## Product principles

- **Native Android:** Kotlin, Jetpack Compose and native Android APIs; WebView, HTML and JavaScript are outside the Android product roadmap; no new feature development is performed there.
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
| Persistence | Room schema v15 · DataStore · Repository layer · full-app backup codec v12 |
| Platform | Native Android APIs; local notifications and opt-in Health Connect |
| Build | JDK 17 · Gradle Wrapper 8.14.8 · Android SDK 36 |
| Quality gates | Main-push Fast Gate: Room/data/domain tests and Debug build; Heavy validation: Compose UI, lint, Roborazzi, CodeQL and legacy regression |

The app is offline-first. Do not add network access, cloud sync, analytics collection or third-party transmission without an explicit product decision and privacy review.

<picture><img src="assets/diagram-architecture.svg" alt="Native architecture showing Compose, domain, repositories, Room, DataStore and Android services" width="100%"></picture>

## How it works in 60 seconds

1. Configure language, timezone, preferences and enabled modules.
2. Plan tasks and routines for the day.
3. Track habits, sleep, workouts, hydration and focus.
4. Record trades manually and review checklist/R metrics.
5. Review records and improve the next plan.

<picture><img src="assets/diagram-how-it-works.svg" alt="Workflow from configure and plan through action, recording, review and improvement" width="100%"></picture>

<picture><img src="assets/diagram-routine-planner.svg" alt="Planner inputs from user-defined trading windows, available time, sleep schedule and one-off events feeding a local daily plan" width="100%"></picture>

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
./gradlew --no-daemon -PfastCi=true testDebugUnitTest assembleDebug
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
docs/archive/legacy-web/ Frozen Web/PWA + regression sources; excluded from APK
```

## MetaTrader notification logging

The Native listener is opt-in and requires both Android Notification Access and explicit in-app consent. Parsed semantic fields, source-backed ticket identity and a deduplication digest are stored locally; raw notification text is transient and is never persisted. A close is auto-applied only when it is a unique, full-volume DEAL matching the exact account and a source-backed ticket. The app records before/after audit data and offers guarded Undo; an Undo is refused if the trade changed later. Ambiguous, incomplete, unsupported, ORDER and POSITION_MODIFIED events remain in the Review inbox, and manual trade imports still require explicit confirmation. This feature never places or modifies broker orders. Physical-device permission grant/revoke/restart and real-format QA remain open. See [METATRADER-LOGGING.md](docs/METATRADER-LOGGING.md).

## Documentation

| Document | What it contains |
|---|---|
| [Product scope](docs/PRODUCT_SCOPE.md) | Mission, boundaries and non-goals |
| [Execution plan](docs/PLAN.md) | Live task board, acceptance criteria and next action |
| [Master roadmap](docs/MASTER_ROADMAP.md) | Product phases and milestone definitions |
| [Current status](docs/STATUS.md) | Verified implementation state and blockers |
| [Feature inventory](docs/FEATURES.md) | Implemented, partial and planned features |
| [Architecture](docs/ARCHITECTURE.md) | Native architecture and legacy boundary |
| [Design system](docs/DESIGN_SYSTEM.md) | Visual tokens, RTL and UI guidance |
| [Build & test](docs/BUILD_AND_TEST.md) | Local and CI validation instructions |
| [Changelog](CHANGELOG.md) | Version and milestone history |
| [Support & donations](docs/community/DONATE.md) | Optional support channels and TRON address |
| [Reading guide](docs/GETTING_STARTED.md) | Recommended contributor and user reading order |
| [Documentation index](docs/README.md) | Full user, developer and repository guides |
| [Brand guide](docs/BRAND.md) | Product identity and visual system |
| [Routine planner](docs/ROUTINE-PLANNER.md) | Planning inputs and current schedule boundaries |
| [MetaTrader logging](docs/METATRADER-LOGGING.md) | Implemented Native opt-in listener, structured inbox and physical QA |
| [Repository settings](docs/REPO-SETTINGS.md) | GitHub metadata and owner-only actions |
| [Repository profile](docs/REPOSITORY_PROFILE.md) | Prepared GitHub description, topics and social-preview handoff |
| [Project audit](docs/archive/PROJECT_AUDIT_2026-12-08.md) | Documentation and repository findings from 8 December 2026 |

## Privacy & security

- Local-first storage with Room and DataStore; no backend account or cloud sync in the current Native MVP.
- Optional Health Connect sleep import is read-only and permission-based.
- MT5 notification capture requires both Android Notification Access and explicit in-app consent; only structured events are retained locally.
- No broker passwords, order placement or automatic position management.
- Read [PRIVACY.md](PRIVACY.md) and [SECURITY.md](SECURITY.md).

## Project workflow

Development follows direct delivery to the sole canonical `main` branch. Each task is committed directly on `main`; do not create topic branches, tags or Pull Requests. A task is complete only after implementation, relevant tests and the `Android Debug + Room schema` check succeed on that exact pushed SHA. Git history is the backup; the live Plan and Roadmap contain current work, and STATUS records the verified state.

- [Issues & task tracking](https://github.com/kian-irani/trader-apk-project/issues)
- [Commits on main](https://github.com/kian-irani/trader-apk-project/commits/main)
- [GitHub Actions](https://github.com/kian-irani/trader-apk-project/actions)
- [Releases](https://github.com/kian-irani/trader-apk-project/releases)

## Repository activity

![Star History Chart](https://api.star-history.com/svg?repos=kian-irani/trader-apk-project&type=Date)

[GitHub activity pulse](https://github.com/kian-irani/trader-apk-project/pulse) · [Star history](https://star-history.com/#kian-irani/trader-apk-project&Date)

A Repobeats embed is not configured for this repository; no project-specific embed URL is fabricated.

## License & credits

Released under the [MIT License](LICENSE). Built with Kotlin, Jetpack Compose, AndroidX, Room and DataStore. See the project source and [architecture guide](docs/ARCHITECTURE.md) for implementation details.

## Contributing

Bug reports, reproducible test cases and focused contributions are welcome. Before opening a large change, review [AGENTS.md](AGENTS.md), the [contribution guide](docs/CONTRIBUTING.md) and the [operating manual](docs/governance/OPERATING_MANUAL.md). Never commit credentials, signing keys, tokens or personal trading data.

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
