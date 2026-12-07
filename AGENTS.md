# Agent guide

This is the only repository-root agent instruction file. Long-form policy lives in [docs/governance/MASTER_PROJECT_INSTRUCTIONS.md](docs/governance/MASTER_PROJECT_INSTRUCTIONS.md).

## Start and source of truth
1. Read this file and [docs/STATUS.md](docs/STATUS.md).
2. Read the relevant skill in `.github/skills/` before using its workflow.
3. Use [docs/PLAN.md](docs/PLAN.md) for executable tasks and [docs/MASTER_ROADMAP.md](docs/MASTER_ROADMAP.md) for scope and sequencing.
4. Source code, tests, generated schemas and exact-head GitHub Actions are evidence. Old handoffs are historical, not current state.
5. After a disconnect, resume only from the latest committed branch/PR checkpoint. Never claim background work continued.

## Workflow
- Use a short-lived topic branch from latest verified `main`; one coherent milestone per PR. Never commit directly to `main`, force-push, or overwrite owner work.
- Plan each task with scope, acceptance criteria, files and validation. Commit completed slices and keep the handoff in `docs/STATUS.md`.
- Inspect the exact failed job, step and log before fixing CI. Queued or skipped checks are not passes.
- Preserve user data. Every Room schema change needs a generated snapshot, migration and migration test. Never hand-edit Room schema JSON.
- Keep documentation aligned with code; avoid new documents unless a code/governance change requires one.
- Do not put commit SHAs or Actions run IDs in long-lived plan text except dated current-status checkpoints.

## Product and security constraints
- Native Android target: Kotlin, Jetpack Compose, Room and DataStore. No new WebView/HTML features; legacy runtime remains only until NATIVE-14.
- Offline-first/local-only: no `INTERNET` permission, analytics, tracking, accounts, cloud SDKs or network-dependent market data.
- MT5 is read-only and opt-in. Never store broker credentials or place, modify or close orders. Keep NotificationListener disabled until the complete consent/privacy path is enforced.
- Never invent account balances, contract sizes, lot sizes or monetary position sizing. Keep sizing disabled until valid account and instrument metadata exist.
- Explain permissions before requesting them; exact-alarm fallback and battery restrictions must be visible.
- Every user-visible string belongs in localized Android resources (fa/en). Keep RTL, LTR financial values and accessibility in scope.
- Bundle SIL OFL fonts locally: Vazirmatn for Persian and Inter for Latin; include licenses and in-app attribution.
- Do not claim device QA, production readiness, Native public release or real screenshots without evidence.

## Root and docs layout
See [docs/STRUCTURE.md](docs/STRUCTURE.md). Keep root limited to platform-required build/runtime files, GitHub configuration, bilingual primary README, standard legal/community entry points and this AGENTS file. Plans, policies, guides, release notes and operational records belong under `docs/`.

## Session handoff
At session end update `docs/STATUS.md` with completed work, exact branch/PR state, checks/failures, unverified items, Needs-User and one precise next action. Update `docs/PLAN.md` and `docs/MASTER_ROADMAP.md` when scope or sequencing changes. Report only committed and verified work.
