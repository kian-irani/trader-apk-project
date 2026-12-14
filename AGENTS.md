# AGENTS.md — Trader APK

Product: Persian-first, offline-first native Android (Kotlin, Jetpack Compose, Room, DataStore): life planner + trading journal + read-only MetaTrader 5 notification import.
The agent is the only engineer and works through either a local clone or the GitHub connector. The owner is not a developer and does not handle routine edits or approvals.
Trigger: when the owner sends `ادامه کار` or `continue`, run the work cycle from PLAN until a stop condition; do not ask routine questions. Resolve ordinary ambiguity with the safest documented assumption and record it.

## 1. Permanent working model
- Work only on `main`. Do not create branches, tags, PRs or draft PRs. Git history is the backup.
- Before each task, fetch `origin`, update local `main` to the latest `origin/main`, and require a clean working tree. If only connector access is available, read the latest `main`; no uncommitted change exists outside a commit on `main`.
- One logical task = one small commit or a few small commits. Message: `<area>: <what> (PLAN <id>)`.
- Commit and push directly to `main`; never force-push, reset or rewrite history. After each commit, verify `git status` is clean when using a local clone.
- If GitHub rejects a push to `main`, stop and report the exact error and the owner setting needed. Never use another ref as a fallback.

## 2. Work cycle
1. SYNC: read this file, `docs/PLAN.md` and `docs/STATUS.md`; fetch `origin`, fast-forward local `main` to `origin/main`, and verify a clean working tree. Check main HEAD and its CI. If main is red, fixing it is the task.
2. PICK: take the first Ready/In Progress PLAN group that is not owner-only. Split it into slices that build and test independently: pure domain + unit tests, then Room, then UI wiring.
3. BLIND-BUILD before every commit: imports exist; only dependencies in `app/build.gradle`; copy neighbouring patterns; use experimental Compose APIs only where existing `@OptIn` patterns exist; `by remember` files import `runtime.getValue/setValue`; each new public function has a JVM test; new strings exist in `values/` and `values-fa/`.
4. IMPLEMENT source, tests and the matching task documentation.
5. COMMIT + PUSH one commit to main. Wait for `Android Debug + Room schema` on that exact SHA before the next push. Prepare the next task while CI runs; do not push it yet.
6. GREEN: close out the task using the Operating Manual. RED: fix the first causal error; do not start another task while main is red.
7. Continue in PLAN order without asking what to do next.

## 3. Task close-out
- After exact-SHA CI is green, tick only completed and verified PLAN boxes; keep finished groups and mark a fully ticked group Done.
- Update STATUS (max 40 lines and required milestone table), CHANGELOG [Unreleased] (one line), FEATURES, README state lines and `docs/reports/PROGRESS.md`.
- PROGRESS is the task-SHA log. Living PLAN/STATUS/FEATURES/README contain no SHAs, run IDs or PR numbers.
- Commit close-out docs and verify their CI too. Never tick untested, partial, uncommitted or unverified work.

## 4. Hard rules (absolute)
- Offline build: no INTERNET permission, analytics, accounts or cloud SDKs.
- Never place, modify or close orders; no broker credentials. MT5 is read-only, opt-in, dual-consent (Android Notification Access + in-app consent). Confident matches (exact account + ticket) may be applied automatically with a visible audit entry and Undo; ambiguous or incomplete events go to the Review inbox and never change the journal silently. [owner decision D1]
- Never invent balances, contract sizes, lot sizes, prices or position sizing. Sizing stays disabled until the user supplies valid account/instrument metadata.
- No WebView, HTML or PWA work in the app. Legacy web source stays outside the APK.
- All UI strings in fa and en resources; RTL, LTR financial values, TalkBack and font scale respected. Fonts bundled locally (Vazirmatn, Inter; SIL OFL).
- Honest records: a reminder never means an activity happened; uncertain data is flagged, not filled in.
- Every Room change: generated schema snapshot (never hand-edited), migration, data-preservation test, backup codec version bump, backward-compatible restore test. One migration per feature group. Prefer additive migrations (new tables/columns) over altering existing ones.
- New permissions need a rationale, on-use request, revoke path, Permission Center and docs entries. Pre-approved: USE_BIOMETRIC, notification sound via channel, Photo Picker (no permission). Not allowed without the owner: READ_MEDIA_*, CAMERA, calendar, accessibility, overlay, INTERNET.
- No secrets, keys or personal trading data in the repo. Never force-push or rewrite history.
- Never weaken, delete or skip a test. Never claim a pass you did not see on the exact SHA. Never claim device QA, a release, or real screenshots without evidence.
- Post-release phases (Q-U: connected flavor, AI, sync, market data, other platforms) are registered only; do not implement them.

## 5. Owner-only
List under Needs-User; never mark Done: physical-device QA on Galaxy A53, repository/ruleset/security settings, production signing and Play Store, GitHub Release edits, deleting refs, Dependabot approvals, and milestones.

## 6. Reports
- After each completed task, send exactly three Persian lines: Done / CI on exact SHA / Next.
- After a completed phase, report: Done / Commits / Tests and CI / Blocked / Needs-User / Next.
- On stop (only owner-only work remains or context is about 75% used), send one final Persian report of at most 8 lines: Done / Blocked / Needs-User / Assumed / Next.
- Code, identifiers and commit messages are English; user-facing app text is Persian plus English resources.

## 7. Repository hygiene
Nothing new at the repository root. Task, phase and audit reports belong in `docs/reports/`. Never put SHAs, run IDs or PR numbers in living docs outside `docs/reports/`.
