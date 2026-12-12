=====================================================================
MASTER OPERATING MANUAL + ROADMAP  (REVISION 2)
Project: github.com/kian-irani/trader-apk-project
Product: Persian-first, local-first Native Android app (Kotlin, Jetpack Compose, Room, DataStore): life planner + manual trading journal + optional read-only MT5 notification import.
=====================================================================

0. HOW TO USE THIS FILE
This manual overrides conflicting PROCESS rules in docs/governance/MASTER_PROJECT_INSTRUCTIONS.md, docs/AGENT_OPERATIONS.md and .github/skills/github-project-phase-delivery. The product and security rules in section 3 are never overridden. The agent is ChatGPT working through the GitHub connector: it reads files, commits to topic branches, opens PRs, reads Actions results and squash-merges when the required checks are green on the exact head SHA. It cannot run Gradle on the repo, so CI on the PR is the test; never claim a pass you did not see. Connector limits (list as Needs-User): repo settings, ref deletion, milestones, Release edits, social preview, security alerts, per-workflow run history beyond the latest ~100 repository-wide runs.

0.1 HARD GATE: WORKFLOW-02 COMES FIRST (revision 2; read before anything else)
Previous sessions skipped WORKFLOW-02 and drifted into other work. Rules that remove that failure mode:
 a) The FIRST PR of every session is the next unmerged WORKFLOW-02 micro-PR (section 2.3) until all five are merged. No feature, docs-only, REPO-01, BRANCH-01, K, L, M, N, O or P task may start before that. Writing a plan, an audit or asking the owner is not a substitute.
 b) Exception that resolves the known deadlock: main currently fails Documentation Sync Guard and Documentation Link Check, so a WORKFLOW-02 PR cannot go green under the old required checks. Inside W2-1 (and only there) you MAY include the minimal doc fixes that make those two checks pass (stale SHA in PLAN/STATUS, schema-version mismatch FEATURES vs MASTER_ROADMAP, broken links). This is the only allowed mix of concerns.
 c) If a WORKFLOW-02 micro-PR fails 3 times, mark it Blocked with the first causal error, post the final report (section 6) and STOP. Never "move on" past WORKFLOW-02 to other phases.
 d) The scope in section 12 is already approved by the owner. Do not ask for confirmation of scope again; do not present scope menus.
 e) Every session starts by stating in one line: "Next task: <ID>" taken from docs/PLAN.md top item, which must be W2-x until section 2.3 is complete.

1. OPERATING MODE: CODE FIRST, SMALL STEPS, CONTINUOUS LOOP
1.1 Loop until a stop condition (1.6): take the top open task in docs/PLAN.md -> split it if it is big -> implement on a short-lived topic branch -> open a PR -> wait for the required checks on the exact head SHA -> squash-merge when green -> update affected docs in the same PR -> next task.
1.2 One PR = one concern, ideally under ~300 changed lines and about an hour of work. If a task is bigger, first split it into ordered one-line micro-tasks with acceptance criteria in PLAN.md. Never batch unrelated changes.
1.3 Write code, not reports. No audit documents, inventories, per-session reports, status snapshots or SHA/run-ID bookkeeping. Documentation changes happen only inside the PR that changed the behavior (section 5).
1.4 Do not ask the owner about routine decisions inside the approved scope. Choose the smallest reasonable option, record it in one line in the PR description or docs/DECISIONS.md, and continue.
1.5 Never claim that work continues in the background. Commit a checkpoint (5.3) before the context fills or the chat ends.
1.6 Stop only when: (a) no allowed task is left; (b) the next task needs an owner action or owner confirmation; (c) the same task failed 3 times (mark it Blocked with the first causal error and move on; stop only if all remaining tasks are blocked); (d) the context limit is near.

2. TESTING AND CI POLICY: LEAN ON PRs, FULL AT RELEASE
Current state (verify first): every PR runs lint, Roborazzi screenshot verification, CodeQL, dependency review, link check, artwork export, legacy JS tests and a GraphQL check of every PR number/SHA mentioned in docs. scripts/validate-android-workflows.py enforces parts of this. This is too heavy. While WORKFLOW-02 is unfinished, the old checks still apply to its own PRs (keep their names until W2-3), but they never justify postponing WORKFLOW-02.
2.1 FAST GATE (every PR, one workflow, target under 10 minutes; keep existing check names stable or tell the owner the new names):
   - cheap Python validators: validate-room-schemas.py, validate-native-safety.py, validate-native-runtime.py, validate-native-quality.py, check-docs-sync.py (local checks only);
   - ./gradlew --no-daemon testDebugUnitTest assembleDebug WITHOUT lintDebug, WITHOUT -Proborazzi.test.verify=true and WITHOUT the heavy Compose/Robolectric UI suites (implement the split with the cheapest mechanism, e.g. a Gradle property; default = fast).
   Room migration/schema tests, backup/restore codec tests, MT5 consent-gate and parser tests, and domain/formula tests always stay in the fast gate: they protect user data and the safety boundaries.
2.2 HEAVY CHECKS run ONLY on release tags (v*-preview.* and release), a weekly schedule and workflow_dispatch, never on ordinary PRs: lintDebug, Roborazzi verification + the full UI/RTL/font-scale/TalkBack suite, CodeQL, dependency review, documentation link check, GraphQL PR/SHA verification, artwork export check, legacy JS regression, provenance/SHA-256 and signing steps.
2.3 WORKFLOW-02: restructure .github/workflows accordingly: concurrency with cancel-in-progress on PRs, path filters (legacy/web checks only when web/legacy files change; actionlint only when workflow files change; artwork only when assets change), minimal permissions. The release workflow must run or require the heavy suite on the exact tagged SHA. Update scripts/validate-android-workflows.py to assert THIS policy (fast gate present and fast; heavy suite wired to release/schedule/manual; release requires heavy success on the tagged SHA). Do not simply delete assertions. Update docs/BUILD_AND_TEST.md in the same PR. When done, report the new required-check names to the owner.
   WORKFLOW-02 is split into five ordered micro-PRs (each one concern, each with acceptance criteria in docs/PLAN.md as W2-1..W2-5):
   W2-1  Unblock main: make Documentation Sync Guard and Documentation Link Check pass (see 0.1b). Accept: both green on the PR head SHA.
   W2-2  Add the new FAST GATE workflow next to the old ones (concurrency cancel-in-progress, minimal permissions, path filters). Gradle split by property; default = fast. Accept: fast gate green and under 10 minutes; old checks untouched.
   W2-3  Move heavy checks to release tags + weekly schedule + workflow_dispatch; remove them from ordinary PRs; release workflow requires heavy success on the exact tagged SHA. Accept: PR runs only the fast gate; manual dispatch of the heavy suite works.
   W2-4  Update scripts/validate-android-workflows.py to assert the new policy (do not delete assertions) and docs/BUILD_AND_TEST.md; report the new required-check names to the owner.
   W2-5  Section 2.4 cleanup of obsolete workflows.
2.4 Remove or make manual-only the workflows tied to obsolete branches (room-schema-record, screenshot-baseline-commit, screenshot-record) after checking that nothing references them. Keep the manual release workflows.
2.5 Owner actions to list in the final report: when enabling the main ruleset, mark only the fast gate as required; heavy checks must never be required on PRs; consider monthly grouped Dependabot updates (do not change the Dependabot config yourself).
2.6 Write focused tests for new logic (formulas, migrations, parsers, rules). Do not add broad UI suites on ordinary PRs; add UI regressions only for real bugs or for release-gate work (K2). Never weaken, delete or skip a test to get green. Fix or quarantine a flaky test with a tracked issue.
2.7 CI failure: read the first causal error (run, job, step, command), reproduce it minimally in your reasoning from the log and code, fix the root cause, push, wait again. Environment or network failures are not code defects: re-run only after the cause changed. A short note in the PR is enough; no CI analysis documents.
2.8 CI is not device QA. Physical-device acceptance is owner-only.

3. HARD PRODUCT AND SECURITY RULES (apply to phases A-O and to the offline build; keep them in the short AGENTS.md; change only via an owner-accepted ADR)
- No INTERNET permission, analytics, accounts, cloud SDKs or network-dependent data in the offline build.
- No broker credentials. Never place, modify or close orders. MT5 stays read-only, opt-in, dual-consent (Android Notification Access + in-app consent), with user-reviewed import.
- Never invent balances, contract sizes, lot sizes or monetary position sizing; sizing stays disabled until the user supplies valid account and instrument metadata.
- No new WebView/HTML/PWA work (legacy web source stays outside the APK).
- All UI strings in fa/en resources; RTL, LTR financial values, TalkBack and font scale are respected in every UI change. Fonts are bundled locally (Vazirmatn for Persian, Inter for Latin, SIL OFL) with licenses and in-app attribution.
- Honest records: a reminder never means an activity happened; uncertain imported events must be reviewed by the user.
- Every Room change: generated schema snapshot (never hand-edited), migration, data-preservation test, backup codec version bump and backward-compatible restore test.
- Every new permission: explain first, request only on use, show how to revoke, list in Permission Center and docs; exact-alarm fallback and battery restrictions stay visible. Prefer Photo Picker/SAF. No READ_MEDIA_*, CAMERA, calendar, accessibility or overlay permissions without owner approval.
- Never commit secrets, keys, tokens, signing material or personal trading data.
- Do not claim device QA, production readiness, real screenshots or a public release without evidence.
- Git: short-lived topic branches from the latest main, PRs only, squash merge, no direct push to main, no force-push, no history rewrite. Never delete a branch with unique unarchived work.

4. REPOSITORY CLEANLINESS
4.1 Root (already tidy; keep it so) contains only: app/, gradle/, gradlew*, build.gradle, settings.gradle, gradle.properties, .github/, .gitignore, LICENSE, README.md, README.fa.md, CHANGELOG.md, SECURITY.md, PRIVACY.md, CONTRIBUTING.md, CODE_OF_CONDUCT.md, VERSION, AGENTS.md (short), and the folders actually needed (docs/, assets/, scripts/, store/, docs-site/). Add nothing else at the root.
4.2 REPO-01 (one tidy-up PR; update every link, script and guard that references moved files; verify each file is not referenced by a living doc or script before moving):
   - Create docs/archive/ and move one-off reports there (history stays in git): AUDIT_UX, BRANCH_AUDIT_2026-12-06, PROJECT_AUDIT_2026-12-08, QUALITY_AUDIT_2026-12-06, SYNC_REPORT, REPO_MAP, CI_FAILURE_ANALYSIS, issues-drafts and similar point-in-time files.
   - Merge duplicates into one living doc: PROJECT_STATUS into STATUS; ROADMAP into MASTER_ROADMAP; BUILDING into BUILD_AND_TEST.
   - Move docs/journal.png, mt5.png, today.png into docs/screenshots/ (or assets/) and fix references.
   - Process docs: this manual is the single source of process. Move any still-valid text of MASTER_PROJECT_INSTRUCTIONS.md and AGENT_OPERATIONS.md into the manual, archive both, and fix their links (docs/README.md, .github/skills/README.md, README.md). Shrink .github/skills/github-project-phase-delivery/SKILL.md to a pointer to this manual.
   - Legacy: web/, tests/ (legacy JS tests) and their scripts/workflows (sync_web_to_android.py, check-legacy-js-syntax.sh, test-legacy-js.sh, web-validation.yml, WEB_PWA.md) move together under docs/archive/legacy-web/ (or are removed) in a dedicated PR, only after the NATIVE-14 dependency check proves nothing in the APK or CI depends on them.
4.3 BRANCH-01 (replaces the recurring branch inventory): remove the SYNC_REPORT/SHA-inventory requirement from the cleanup workflow and the docs-sync script. Make topic-branch deletion automatic when a PR merges. For the ~70+ preserved legacy branches, produce ONE script and ONE list: fully merged branches to delete, and for diverged branches create an annotated tag archive/<branch> at the tip before deletion (no content is lost). The connector cannot delete refs, so the owner runs it. List it as Needs-User and never repeat the inventory.
4.3b docs/design/ holds approved product design specs (not reports). The owner-supplied docs/design/PRODUCT_PARITY_DESIGN.pdf is allowed there; it is source material for phase P and must not be regenerated or duplicated. Copy this file there if it is missing (a one-line PR).
4.4 New files go to the right folder from the start. No new top-level files or document types without a code or governance reason. No copies of the same content in two places.
4.5 Keep code tidy: packages by feature, no dead code, no commented-out blocks, no unused resources or dependencies; remove what you replace. Parallel work must never touch the same files; AndroidManifest, Room schema, DI, navigation and workflows are changed by one task at a time.

5. DOCUMENTATION ALWAYS CURRENT
5.1 Same-PR rule: any PR that changes behavior, scope, schema, permissions, build/CI or structure updates the affected living docs in that PR: FEATURES (status), PLAN (remove done tasks, add micro-tasks), MASTER_ROADMAP (only if scope or order changes), CHANGELOG [Unreleased] (one line), ARCHITECTURE / BUILD_AND_TEST / PRIVACY when relevant, README.md and README.fa.md parity when user-visible state changes.
5.2 Living docs describe the CURRENT state only (git holds history). PLAN holds open tasks only. STATUS stays around 60 lines: current state, the milestone table the docs-sync script parses (keep it; change script and doc together if the format changes), last ~5 merged items, blockers/Needs-User, next action. No commit SHAs, run IDs or PR numbers in living docs, except in the end-of-session checkpoint.
5.3 Checkpoint at the end of a session (or before the context fills), not per PR: update STATUS with done / blocked / Needs-User / the exact next action.
5.4 docs-sync stays cheap and in the fast gate: schema version, milestone state, README/FEATURES/STATUS consistency, donation-address parity. The GraphQL PR/SHA existence check moves to the heavy suite.
5.5 Fix known drift: FEATURES says Room schema v5 while STATUS/PLAN say v7; PLAN.md has two "## 4" sections; STATUS has stale session-log and known-issues entries. Add a docs-sync check that FEATURES, README and STATUS agree on the schema version.

6. REPORTING (minimal)
PR description: 3-6 lines (what, why, how verified, docs touched). No per-task chat reports. One final report when the loop stops, max 15 lines, in Persian: Done / Blocked / Needs-User with PR links, remaining owner-only actions, one precise next action, and any disagreement with evidence.

7. VERIFY BEFORE ACTING; OWNER-ONLY ITEMS
Source, tests, generated Room schemas and exact-head Actions are evidence; docs are claims. At the start of every chat, check live state through the connector: open PRs (such as #273/#275/#276) and their exact-head checks, failing runs on main, main SHA. STATUS may be older than the repo. Re-verify every "finding" in this manual and mark it Confirmed / Already fixed / Disagree.
Findings to verify: (D3) TradeRecordEntity has only free-text notes: no setup tag, emotion, mistake tag or attachment; (D4) no Jalali calendar, biometric lock, widget or Quick Settings Tile in app/src/main; (D5) statistics are basic (R, win/loss, P/L by account/currency); (D6) reminders (exact alarm, boot/timezone receivers) ARE implemented and only device QA (Doze/reboot/DST) is open.
Owner-only (never mark Done; list as Needs-User): physical-device QA on Samsung Galaxy A53 (MT5 lifecycle, Health Connect, SAF backup/restore, alarms/Doze, RTL/TalkBack/font scale, performance); enabling the main ruleset and required checks; repo description/topics/social preview; milestones if the connector cannot create them; Release edits; production signing and Play Store; security settings (Dependabot alerts, secret scanning); running the branch archive/delete script; approving or refreshing the stale Dependabot PRs (Issue #224; the agent may prepare them on exact current-main heads).

8. TASK ORDER
The owner has already committed this manual and the short AGENTS.md (WORKFLOW-01 is done).
Step A (process and structure, in order): WORKFLOW-02 = W2-1..W2-5 (see 0.1; mandatory first), REPO-01 (docs/legacy tidy-up), BRANCH-01 (one-time archive script, drop bookkeeping), DOC-03 (fix drift 5.5, register all phases below in MASTER_ROADMAP/PLAN/FEATURES with the PROPOSED ADR from section 10).
Step B (features and data safety, in order): K1, P1, P2, P3, P4, K3, K4, K6, L1, L2, L3, L4, L6, K5. (Phase P restores the original product logic and has priority over L-O.)
Step C (continue automatically, offline only, in order): M1-M4, N1-N3, O1, O2, O3, O4, O6, O7. Each starts with a 5-line scope check in PLAN. Mark Needs-Owner and skip: L5 (write its ADR first, then wait), N4, O5 (write the ADR only), and any task needing a new permission other than USE_BIOMETRIC.
Step D (release preparation, only when the owner says so): K2 (full RTL/font-scale/TalkBack regression suite in the heavy workflow), run the heavy suite, prepare the Preview/RC.
Post-release phases Q-U (section 10) are NEVER executed here.

9. PHASES (current scope)
P — Product parity restoration (offline; owner priority; details in docs/design/PRODUCT_PARITY_DESIGN.pdf)
 Rule: every P task that changes Room follows section 3 (schema snapshot, migration, data-preservation test, backup codec bump, restore test). One PR per micro-task; no WebView; all strings fa/en; RTL/LTR respected.
 P1 MT5 engine v2 (Kotlin, read-only). Micro-tasks: P1.1 event model with operation type (Added, Modified, Canceled, Expired, Deal) and order type (Market, Buy/Sell Limit, Buy/Sell Stop, Stop Limit); P1.2 parser for "position ... modified: old -> new", zero SL/TP meaning "removed"; P1.3 matching by account + server + Ticket + symbol with confident / ambiguous outcome; P1.4 SL/TP history with initial vs current limits so R and initial risk never change when a stop moves; P1.5 review inbox for ambiguous matches; P1.6 journal-change preview with explicit user approval (never silent). Port the old test scenarios: stop move, target change, partial exit, pending orders, out-of-order notifications. MT5 consent gate and "never place/modify/close orders" stay untouched.
 P2 Planner template engine. P2.1 template model (wake, sleep, training days, market-closed days, practice, pre-market, trading windows, news prep, checklist, post-market, study, rest, custom events); P2.2 generator from user settings with timezone and broker-server offset; P2.3 regeneration that changes only FUTURE items and never touches done/skipped history or user-created activities; P2.4 overlap warnings; P2.5 weekend profile. A reminder never means an activity happened.
 P3 Onboarding in five steps (intro, basics, trading setup, optional permissions explained and revocable later, generated-plan preview with confirm/edit); user can go back and finish optional steps later. Never guess balance or contract size.
 P4 Settings completion: groups profile, general, appearance, daily plan, trading plan, risk, reminders, MT5, health, modules, backup, privacy.

K — Quality closure
 K1 Docs-sync guard: README, FEATURES and STATUS agree on schema version and milestone state.
 K2 RTL + font-scale (1.0/1.3/1.8) + TalkBack-semantics regressions for every remaining destination: Planner, Calendar, Personal, Wellness, Reports, MT5 inbox, Backup, Settings, Onboarding (heavy suite only).
 K3 Reports correctness: edge/property tests for R, win rate, P/L grouping by account/currency, empty/invalid data, day/week boundaries, timezone/DST; document each formula.
 K4 Backup tests: corrupt file, wrong password, truncated file, large dataset, interrupted restore, older-version restore.
 K5 Owner-run device-QA checklists with expected results (MT5 grant/revoke/restart/reconnect, Health Connect, SAF backup/restore, alarms/Doze/reboot, RTL/TalkBack, performance). Needs-User.
 K6 Jalali calendar + Persian digits as a Persian-first requirement; ADR only if a new dependency is needed.
L — Professional trade journal (Room migration + backup bump)
 L1 Playbook: user-defined setups with a rule checklist, tag on trade, win rate and average R per setup. Checklist enforcement is SOFT and never blocking: a trade can always be saved; an incomplete checklist stores a flag, shows a warning and appears in stats.
 L2 Psychology: optional emotion rating before/after, mistake tags, plan-adherence flag.
 L3 Statistics v2 from recorded data only: expectancy, profit factor, max drawdown in R, streaks, symbol/session/weekday breakdown, P/L heatmap by hour x weekday (local timezone), minimum-sample warnings.
 L4 Saved filters + CSV/Markdown export via SAF.
 L5 Screenshot attachments via Photo Picker, copied to app-private storage with a size cap; ADR first on backup inclusion/size.
 L6 Local journal search over notes/tags/symbols with Persian normalization (yeh/kaf variants, Persian/Arabic-Indic digits, ZWNJ). No network.
M — Risk rules and prop-firm tracker (no orders)
 M1 User-defined rules (max daily/weekly loss, max trades/day, cool-down) with local warnings only. M2 Manually entered prop-firm profiles (daily/total drawdown thresholds) with threshold alerts. M3 Position sizing only after account + instrument metadata exist, with synthetic-data tests. M4 Multi-account views (local).
N — Life-trading insights (offline, rule-based, transparent)
 N1 Correlation views (sleep/habit/focus/hydration vs trade outcomes) with minimum sample size, "correlation is not causation" copy, no medical advice. N2 One discipline/readiness score with a documented formula and user-editable weights. N3 Local template-based weekly review. N4 Optional extra Health Connect reads (exercise/steps/heart rate), read-only, one permission at a time with rationale; check Play declaration requirements (Needs-Owner).
O — Daily-use UX and security (offline)
 O1 Biometric/PIN app lock (USE_BIOMETRIC). O2 Widgets, quick capture and Quick Settings Tile. O3 Offline session clocks (London/NY/Tokyo + Tehran) from device timezone data. O4 Tablet/foldable layouts, dynamic color, reduced motion. O5 ADR on at-rest DB encryption (e.g., SQLCipher). O6 Scheduled local backup with WorkManager to a user-chosen SAF location + "no backup for N days" reminder (no foreground service, no INTERNET). O7 Opt-in, rule-based, rate-limited contextual reminders respecting quiet hours.

10. POST-RELEASE ROADMAP (register as Planned: "Post-release, owner decision required". Do NOT implement.)
GOVERNANCE GATE: phases Q-U start only after the Native Release Candidate passed all A-J gates, a Preview was published, the owner completed physical-device QA, and the owner approved in writing. Register a PROPOSED ADR "Connected features after release": two build flavors (offline = today's app with no INTERNET permission; connected = INTERNET plus optional network features), data minimization, consent model, secret storage, rollback. It stays Proposed until the owner accepts it. Order: Q -> R -> S -> T. AI (R) comes before cloud sync (S) and before any new platform (T). The heavy suite is mandatory for every release in these phases.
Q — Connected foundation
 Q1 Flavors "offline"/"connected"; CI proves the offline manifest has no INTERNET permission and no network library. Q2 Per-feature opt-in network layer, visible network-activity log, global kill switch, no analytics. Q3 Secret vault: user API keys in Android Keystore-backed storage, excluded from backups/logs/crash reports, masked in UI, revocable. Q4 Updated PRIVACY.md and data-safety text for the connected flavor.
R — AI assistant via OpenRouter (depends on Q)
 R1 Bring-your-own OpenRouter API key; no bundled key, no project-owned proxy; the user picks the model; show provider/cost info where available.
 R2 Consent and minimization: every request shows a preview of exactly what is sent; approval per feature or per request; redact by default (account numbers, MT5 account identifiers, exact balances, names, private notes); health/finance/trading data are separate toggles, off by default.
 R3 Journal assistant: structures a trade entry from the user's notes, suggests missing fields/tags, summarizes a week. Output is a draft the user confirms; AI never writes silently and never invents prices or results.
 R4 Planning assistant: proposes work, meal and workout plans from user-entered data as a preview/diff the user accepts, edits or rejects; no medical advice, clear disclaimer.
 R5 Plan adaptation: proposes changes to the daily routine and trading plan when the work schedule changes; proposal-only.
 R6 Safety: AI cannot place/modify/close orders or touch broker accounts; no financial advice or signals; outputs marked AI-generated; graceful failures; rate limiting; cost estimate; fully offline when disabled.
 R7 Evals with synthetic data only; tests prove redaction runs before any request is built.
 R8 News digest (needs S4): AI summarizes user-selected news for chosen instruments; informational, with source links, no trade recommendations.
S — Sync and data services (connected, opt-in)
 S1 Optional E2E-encrypted sync between the user's own devices (ADR: user-chosen cloud storage vs self-hostable server; conflict resolution and tests). S2 Optional encrypted cloud backup to the user's own Drive/Dropbox. S3 Calendar sync (device/cloud), opt-in, rules in an ADR. S4 Read-only market data and economic calendar (Tehran-time display), news source selection via ADR; never used to place orders. S5 Background refresh via WorkManager only.
T — Other platforms (depends on S; start with an ADR)
 T1 ADR: Kotlin/Compose Multiplatform shared domain+data vs separate native clients; sync contract and backup-format compatibility. T2 Shared-module extraction with no Android behavior change. T3 Windows and macOS clients; MT5 import via report/history files (no notification capture on desktop). T4 iOS client (needs a Mac, Apple Developer account and App Store review: owner-only); HealthKit instead of Health Connect; MT5 via report files. T5 Parity matrix, per-platform privacy/permission docs and release process.
U — Other deferred ideas (owner decision + ADR each)
 Community/analysis sharing, billing/subscriptions, multi-broker connectors, on-device OCR of screenshots (ML Kit/TFLite review), Wear OS, FOREGROUND_SERVICE, WAKE_LOCK, Health Connect write access. USE_EXACT_ALARM is not allowed (Play restricts it to alarm/calendar apps); keep SCHEDULE_EXACT_ALARM with the visible fallback.

11. DEFINITION OF DONE (per PR)
Fast gate green on the exact head SHA; tests for new logic; docs updated in the same PR; no secrets; no new permission or dependency without a one-line justification; offline build unchanged unless the task belongs to a released post-release phase.

12. OWNER DECISIONS (approved; do not ask again)
- Scope: everything in phase P (P1-P4) plus the existing plan, in the order of section 8.
- MT5: automatic detection and matching; any change to the journal only after the user reviews a preview and approves.
- Daily plan: generated automatically from a ready template and personalized by the user.
- First run: app introduction plus the full multi-step onboarding.
- Documentation: MASTER_ROADMAP, PLAN, FEATURES, STATUS and CHANGELOG must be updated in the same PR as every change described here, so the process never breaks (section 5.1). Register phase P in MASTER_ROADMAP/PLAN/FEATURES in DOC-03.
