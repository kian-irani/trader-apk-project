<div align="center">

<img src="docs/brand/hero.svg" alt="Life & Trading Assistant — Plan. Trade. Reflect." width="100%">

[![Android CI](https://github.com/kian-irani/trader-apk-project/actions/workflows/android-build.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/android-build.yml)
[![JavaScript Regression](https://github.com/kian-irani/trader-apk-project/actions/workflows/javascript-tests.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/javascript-tests.yml)
[![CodeQL](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml)

**[فارسی](README.fa.md) · [Releases](https://github.com/kian-irani/trader-apk-project/releases) · [Documentation](docs/)**

</div>

---

# Life & Trading Assistant

**A native Android workspace for everyday structure and disciplined trading.**

Life & Trading Assistant combines personal planning, routines, wellness tracking and a structured trading journal in one Persian-first, RTL-friendly application. It is built around a practical cycle:

<p align="center"><b>PLAN → REMIND → ACT → RECORD → REVIEW → IMPROVE</b></p>

The product is designed to help users manage the whole day—not just trading sessions. Life planning remains the foundation; trading tools are an integrated, safety-bounded module.

<blockquote>
<strong>Project state — 7 December 2026</strong><br>
Native milestones NATIVE-01 through NATIVE-09 are integrated into <code>main</code>. NATIVE-09 adds the first Native trading journal and risk-planning foundation. NATIVE-10 through NATIVE-15 remain open. No Native public preview, production-signed APK or physical-device QA is claimed.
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
| Trading — NATIVE-09 | Manual trade journal CRUD, trading checklist, directional risk-level validation and R-multiple metrics |

The table describes Native functionality integrated in the repository—not a claim that every planned product feature is complete. For the precise inventory, see [FEATURES.md](docs/FEATURES.md).

## What is still being built?

| Milestone | Scope | State |
|---|---|---|
| NATIVE-10 | Opt-in, read-only MetaTrader 5 notification ingestion, review queue and Room integration | Next |
| NATIVE-11 | Unified app-wide backup, restore, import and export | Planned |
| NATIVE-12 | Life, trading, risk and behavior analytics/reports | Planned |
| NATIVE-13 | Security, accessibility, performance and quality assurance | Planned |
| NATIVE-14 | Remove legacy WebView/runtime assets after Native feature parity | Planned |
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

## Download & installation

- **[Open GitHub Releases](https://github.com/kian-irani/trader-apk-project/releases)**
- **[Android build and installation guide](README-APK.md)**

There is currently **no published Native Android preview**. Older APK releases in this repository are legacy Hybrid/WebView previews and must not be mistaken for the current Native application. A future Native preview will be clearly labelled as an unsigned Debug/test build unless a release explicitly documents production signing. No production-signed APK or Play Store release is currently claimed.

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
| [Support & donations](DONATE.md) | Optional support channels and TRON address |
| [Repository profile](docs/REPOSITORY_PROFILE.md) | Prepared GitHub description, topics and social-preview handoff |

## Project workflow

Development uses short-lived topic branches and Pull Requests into the sole canonical `main` branch. A milestone is complete only after implementation, relevant tests, exact-head CI, merge and post-merge verification. Historical notes in the Plan/Roadmap are retained for traceability; the latest status snapshot is authoritative.

- [Issues & task tracking](https://github.com/kian-irani/trader-apk-project/issues)
- [Pull requests](https://github.com/kian-irani/trader-apk-project/pulls)
- [GitHub Actions](https://github.com/kian-irani/trader-apk-project/actions)
- [Releases](https://github.com/kian-irani/trader-apk-project/releases)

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

[💝 Full donation details](DONATE.md) · [Telegram support](https://t.me/Kian_irani_t)

> **Transfer safety:** use the TRON network and TRC20 only. Verify the complete address and network in your wallet before confirming. Blockchain transfers are generally irreversible; send only what you can comfortably afford. This is a voluntary donation, not a purchase, investment or promise of return.

---

<div align="center">

**Built by [Kian Irani](https://github.com/kian-irani)**

[GitHub](https://github.com/kian-irani) · [Telegram](https://t.me/kian_irani_cdn_f) · [Support](https://t.me/Kian_irani_t) · [فارسی](README.fa.md)

</div>
