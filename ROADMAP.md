# Life & Trading Assistant — Roadmap

> Status snapshot: 7 December 2026. Native milestones NATIVE-01 through NATIVE-09 are integrated into `main`. No public Native APK, production signing or physical-device QA is claimed.

## Native foundation
- [x] NATIVE-01 — Product/architecture audit and ADR
- [x] NATIVE-02 — Native Kotlin/Compose shell and toolchain
- [x] NATIVE-03 — Onboarding, settings and permission explanations
- [x] NATIVE-04 — Room/DataStore foundation
- [x] NATIVE-05 — Today dashboard, Planner, Calendar navigation and Checklist
- [x] NATIVE-06 — Sleep, habits and local reminders
- [x] NATIVE-07 — Fitness, hydration, optional nutrition and Study/Focus
- [x] NATIVE-08 — Personal tasks, events and finance records
- [x] NATIVE-09 — Manual trading journal, checklist and R metrics

## Completion milestones
- [ ] NATIVE-10 — Read-only, opt-in MetaTrader notification pipeline
  - [ ] Notification Access UX and revocation handling
  - [ ] Conservative versioned parser and synthetic fixtures
  - [ ] Durable Room inbox, idempotency and bounded retention
  - [ ] Review/edit/discard flow
  - [ ] Service remains fail-closed until all gates pass
- [ ] NATIVE-11 — Unified full-app backup, restore, import and export
- [ ] NATIVE-12 — Life, trading, risk and behavior reports
- [ ] NATIVE-13 — Security, accessibility, performance and physical-device QA
- [ ] NATIVE-14 — Retire WebView/legacy runtime after Native parity
- [ ] NATIVE-15 — Native release candidate, release validation and preview

## Release gates
- Exact-head PR CI passes and PR is merged.
- Post-merge CI on `main` passes.
- Release artifact source SHA and SHA-256 are published.
- Debug/test and production-signed builds are clearly distinguished.
- Device QA is recorded separately from automated CI.
