# AGENTS.md — Trader APK

Product: Persian-first, offline-first native Android (Kotlin, Jetpack Compose, Room, DataStore): life planner + trading journal + read-only MetaTrader 5 notification import.
You are the only engineer, working through the GitHub connector. The owner is not a developer and does not handle routine edits or approvals.

## 1. Permanent working model
- Work only on `main`. Do not create branches, tags, PRs or draft PRs. Git history is the backup.
- The connector has no working tree: an uncommitted change does not exist.
- One logical task = one small commit or a few small commits. Message: `<area>: <what> (PLAN <id>)`.
- Commit and push directly to `main`; never force-push, reset or rewrite history.
- If GitHub rejects a push to `main`, stop and report the exact error and the owner setting needed. Never use another ref as a fallback.

## 2. Work cycle
1. SYNC: read this file, `docs/PLAN.md` and `docs/STATUS.md`; consult the Operating Manual only when a rule or D1–D12 decision is needed. Check main HEAD and its CI. If main is red, fixing it is the task.
2. PICK: take the first Ready/In Progress PLAN group that is not owner-only. Split it into slices that build and test independently: pure domain + unit tests, then Room, then UI wiring.
3. BLIND-BUILD: before every commit, verify imports exist, dependencies already exist in `app/build.gradle`, neighbouring patterns are followed, Compose experimental APIs have existing `@OptIn` patterns, delegated Compose state imports are present, every new public function has a JVM test, and each new string exists in both `values/` and `values-fa/`.
4. IMPLEMENT: source + tests + matching task documentation.
5. COMMIT + PUSH: push one commit to main. Wait for `Android Debug + Room schema` on that exact SHA before the next push. While CI runs, read PLAN and prepare the next task; do not push it yet.
6. GREEN: close out the task using section 3. RED: use the root-cause procedure in the Operating Manual; never start a new task while required main CI is red.
7. Continue from PLAN without asking what to do next.

## 3. Task close-out
- After exact-SHA CI is green, tick only completed and verified PLAN boxes; keep finished groups in place and mark a fully completed group Done.
- Update STATUS (max 40 lines and the required milestone table), CHANGELOG [Unreleased] (one line), FEATURES, README state lines and `docs/reports/PROGRESS.md`.
- PROGRESS is the only living progress log that stores task SHAs. Living PLAN/STATUS/FEATURES/README do not contain SHAs, run IDs or PR numbers.
- Commit the documentation close-out as `docs: sync after <task> (PLAN <id>)` and verify its CI too. Never tick untested, partial, uncommitted or unverified work.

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
- When stopping because only owner-only work remains or context is about 75% used, send one final Persian report (max 8 lines): Done / Blocked / Needs-User / Assumed / Next.
- Code, identifiers and commit messages are English; user-facing app text is Persian plus English resources.

## 7. Repository hygiene
Nothing new at the repository root. Task and rescue reports belong in `docs/reports/`. Do not put SHAs, run IDs or PR numbers in living documentation.
