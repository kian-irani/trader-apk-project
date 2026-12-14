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
1. SYNC: read this file, `docs/PLAN.md`, `docs/STATUS.md` and `docs/reports/PROGRESS.md` (never redo a task logged green there); fast-forward to `origin/main`; check main HEAD and its CI. If main is red, fixing it is the task.
2. PICK: take the first Ready/In Progress PLAN group that is not owner-only. Split it into slices that build and test independently: pure domain + unit tests, then Room, then UI wiring.
3. BLIND-BUILD before every commit: imports exist; only dependencies in `app/build.gradle`; copy neighbouring patterns; experimental Compose APIs only where existing `@OptIn` patterns exist; `by remember` files import `runtime.getValue/setValue`; each new public function has a JVM test; new strings exist in `values/` and `values-fa/`.
4. IMPLEMENT source, tests and the matching documentation.
5. COMMIT + PUSH one commit to main. Wait for `Android Debug + Room schema` on that exact SHA before the next push.
6. GREEN: close out the task (section 3). RED: find the first causal error and fix the root cause; never rerun an unchanged failure; after 3 failed attempts change approach; if main stays red, `git revert` the breaking commit as a new commit. Do not start another task while main is red.
7. Continue in PLAN order without asking what to do next. Do not write new validators or tests for the process itself.

## 3. Task close-out (every task, every affected document)
- After exact-SHA CI is green, close the task in all documents it touches, using the matrix in `docs/governance/OPERATING_MANUAL.md` section 7. Always: PLAN (tick only completed and verified boxes; keep finished groups; Done only when every box is ticked), STATUS (max 40 lines, one milestone table), CHANGELOG `## Unreleased` (one line), `docs/reports/PROGRESS.md` (`date | task | SHA | CI result | outcome. Docs: <files>`). When touched: FEATURES, both READMEs, ARCHITECTURE, USER-GUIDE, METATRADER-LOGGING, DESIGN_SYSTEM, BUILD_AND_TEST, DECISIONS, etc.
- Commit the close-out as its own docs commit right after the code commit is green, and verify its CI before the next code push.
- Living docs contain no SHAs, run IDs or PR numbers; only `docs/reports/` may. When a PLAN group is complete, write `docs/reports/phases/<GROUP-ID>.md` from the template.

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
