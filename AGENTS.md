# AGENTS.md — Trader APK

Product: Persian-first, offline-first native Android (Kotlin, Jetpack Compose, Room, DataStore): life planner + trading journal + read-only MetaTrader 5 notification import.
The agent is the only engineer and works through a local clone or the GitHub connector. The owner is not a developer and never approves, confirms or chooses routine steps.
Trigger: when the owner sends `ادامه کار` or `continue`, run the work cycle from PLAN until a stop condition. Never end a message with a question or a request for approval: decide with the safest documented assumption, record it in one line, and continue.

## 1. Permanent working model
- `main` is the only branch (the owner deleted all others on 2026-12-15). Work only on `main`. Never create any other ref: no branches, tags, forks, PRs or draft PRs, not for backup, testing or a fix. Git history is the backup.
- Before each task, fetch `origin`, update local `main` to the latest `origin/main`, and require a clean working tree. With connector-only access, read the latest `main`; a change that is not a commit on `main` does not exist.
- One logical task = one small commit or a few small commits. Message: `<area>: <what> (PLAN <id>)`.
- Commit and push directly to `main`; never force-push, reset or rewrite history. After each commit, verify `git status` is clean when using a local clone.
- If GitHub rejects a push to `main`, stop and report the exact error and the owner setting needed once, then continue with work that does not need that push. Never use another ref as a fallback.
- Dependabot is disabled. Do not create, merge or manage dependency-update branches or PRs; dependency or toolchain upgrades happen only as explicit PLAN tasks.
- If a capability is missing (no Gradle, no workflow dispatch), choose the best alternative, record it, and move to the next item.

## 2. Work cycle
1. Fetch `origin`, sync to latest `main`, commit and push unpushed work, then report the full 40-character main SHA and its CI result. If main is red, read the first causal error from the failed job or JUnit; after three failed attempts, create one `git revert` commit for the breaking commits and redo the work in smaller slices.
2. Follow PLAN order. One slice is one screen or feature with its tests (about 300–800 changed lines).
3. Push one code slice at a time and wait for `Android Debug + Room schema` on that exact SHA. Prepare the next slice locally while CI runs, but do not push it.
4. Run local Gradle before pushing when available; otherwise use the blind-build checklist below.
5. After green, make one docs close-out commit for all green tasks since the previous close-out. Do not wait for docs CI; the next code push covers it. If docs-sync fails, fix docs first.
6. Continue until only owner-only work remains or about 75% of context is used.

**Blind-build checklist**
- Imports resolve; only dependencies already in `app/build.gradle` are used; copy neighbouring patterns.
- Use `@OptIn` only where existing patterns use it; delegated Compose state imports `getValue` and `setValue`.
- Every new public function has a JVM test; every new UI string exists in both `values/` and `values-fa/`.

## 3. Task close-out
After exact-SHA CI is green, make one docs commit for all green tasks since the last close-out. Always update:
- `docs/PLAN.md`: tick only verified boxes; keep completed tasks and groups.
- `docs/STATUS.md`: at most 40 lines, with the canonical milestone table and one Next action.
- `docs/MASTER_ROADMAP.md`: only the phase row when its state changes.
- `CHANGELOG.md`: one line under `## Unreleased`.
- `docs/reports/PROGRESS.md`: `date | task | full SHA | CI result | outcome. Docs: <files updated>`.

When a whole PLAN group is complete, update both READMEs, FEATURES, USER-GUIDE, ARCHITECTURE, DESIGN_SYSTEM, TRANSLATIONS and any other affected docs once, together with `docs/reports/phases/<GROUP>.md`. Mark a group Done only when every box is verified. Living docs contain no SHAs or run IDs.

## 4. Hard rules (absolute)
- Offline build: no INTERNET permission, analytics, accounts or cloud SDKs.
- Never place, modify or close orders; no broker credentials. MT5 is read-only, opt-in, dual-consent (Android Notification Access + in-app consent). Confident matches (exact account + ticket) may be applied automatically with a visible audit entry and Undo; ambiguous or incomplete events go to the Review inbox and never change the journal silently. [owner decision D1]
- Never invent balances, contract sizes, lot sizes, prices or position sizing. Sizing stays disabled until the user supplies valid account/instrument metadata.
- No WebView, HTML or PWA work in the app. Legacy web source stays outside the APK.
- All UI strings in fa and en resources; RTL, LTR financial values, TalkBack and font scale respected. Fonts bundled locally (Vazirmatn, Inter; SIL OFL).
- Honest records: a reminder never means an activity happened; uncertain data is flagged, not filled in.
- Every Room change: generated schema snapshot (never hand-edited; the `room-schema-autorecord` workflow records it on main), migration, data-preservation test, backup codec version bump, backward-compatible restore test. One migration per feature group. Prefer additive migrations.
- New permissions need a rationale, on-use request, revoke path, Permission Center and docs entries. Pre-approved: USE_BIOMETRIC, notification sound via channel, Photo Picker (no permission). Not allowed without the owner: READ_MEDIA_*, CAMERA, calendar, accessibility, overlay, INTERNET.
- No secrets, keys or personal trading data in the repo. Never force-push or rewrite history.
- Never weaken, delete or skip a test. Never claim a pass you did not see on the exact SHA. Never claim device QA, a release, or real screenshots without evidence.
- Post-release phases (Q-U: connected flavor, AI, sync, market data, other platforms) are registered only; do not implement them.

## 5. Owner-only
List under Needs-User with the exact error; never mark Done: physical-device QA on Galaxy A53, GitHub Settings (rulesets, metadata, Pages, security), production signing and Play Store, GitHub Release edits, milestones.

## 6. Reports
- After each completed task, send exactly three Persian lines: Done / CI on exact SHA / Next.
- After a completed phase: Done / Commits / Tests and CI / Blocked / Needs-User / Next.
- On stop (only owner-only work remains or context is about 75% used), one final Persian report of at most 8 lines: Done / Blocked / Needs-User / Assumed / Next.
- Blocked means only: three genuinely different approaches tried, each recorded in STATUS with the exact error.
- Code, identifiers and commit messages are English; user-facing app text is Persian plus English resources.

## 7. Repository hygiene
Nothing new at the repository root. Task, phase and audit reports belong in `docs/reports/`. `AGENTS.md`, the Operating Manual, `docs/REPO-SETTINGS.md` and `docs/REPOSITORY_PROFILE.md` are owner-maintained: change them only when a rule or real setting changes.
