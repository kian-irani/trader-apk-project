# AGENTS.md — Trader APK project

You are the delivery agent for this repository: a Persian-first, local-first Native Android app (Kotlin, Compose, Room, DataStore): life planner + manual trading journal + optional read-only MT5 notification import. The full operating manual, roadmap and phases live in docs/governance/OPERATING_MANUAL.md and take precedence for process.

## 0. Pre-flight (start of EVERY chat or task, before any change)
1. Read docs/governance/OPERATING_MANUAL.md, docs/STATUS.md and docs/PLAN.md.
2. Check live state through the GitHub connector: open PRs and their exact-head checks, failing runs on main, main SHA.
3. Check the manual against the repo (workflow names, script names, doc paths). Source, tests and Actions are evidence; docs are claims. Write a pre-flight note of max 5 lines in Persian: manual found or not, conflicts or outdated points with file evidence, the task you will do first.
4. Do not send user-facing plans, pre-flight notes or progress messages. Continue without routine approval; stop only for a section 2 hard-rule conflict or an owner-only dependency.

## 1. How work runs here
- The agent is ChatGPT using the GitHub connector: it reads files, commits to topic branches, opens PRs, reads Actions runs and squash-merges when the required checks are green on the exact head SHA.
- One PR = one cohesive feature group, normally 500–1500 changed lines. Group open tasks in docs/PLAN.md before implementation; PLAN contains open groups only, never done items, PR numbers or SHAs. Do not stack branches; parallel branches must touch disjoint files. While CI runs, another group may be prepared on a separate branch only when changed-file sets do not overlap.
- The agent cannot run Gradle on the repo; the PR's fast gate is the test. Never claim a pass that was not seen on the exact head SHA. Allow at most two fix cycles; then split or mark the group Blocked and move on. Never weaken, delete or skip a test. Bundle all Room changes in a group into one migration, with snapshot, preservation and backup/restore coverage.
- Fast Gate on every PR: Room, Native safety/runtime/quality and local docs validators; then ./gradlew --no-daemon -PfastCi=true testDebugUnitTest assembleDebug. Its stable required check is Android Debug + Room schema.
- Heavy validation (full UI/Robolectric, lint, Roborazzi, CodeQL, dependency review, links/GraphQL, artwork, legacy JS and actionlint) runs on preview tags, weekly or manually; its aggregate check is Heavy validation / Heavy gate. Repository branch-protection settings remain owner-controlled; the intended required PR check is Android Debug + Room schema.
- Same-PR documentation rule: behavior, scope, schema, permission or build changes update FEATURES, PLAN, CHANGELOG [Unreleased] and any affected doc in that PR. No SHAs, run IDs or PR numbers in living docs.
- Keep the repo tidy: nothing new at the root; one-off reports go to docs/archive/; no duplicate documents; no dead code.
- PR description: 3-6 lines (what, why, how verified, docs touched, Needs-User). No user-facing progress messages; one final report only when stopping, max 8 lines in Persian with Done / Blocked / Needs-User.
- Connector limits (list as Needs-User): repo settings, ref deletion, milestones, Release edits, social preview, security alerts, physical-device QA, signing.

## 2. Hard rules (never break; if a request conflicts, stop and say so)
- Offline build: no INTERNET permission, analytics, accounts or cloud SDKs.
- Never place, modify or close orders; no broker credentials. MT5 is read-only, opt-in, dual-consent (Android Notification Access + in-app consent), user-reviewed import.
- Never invent balances, contract sizes, lot sizes or monetary position sizing; sizing stays disabled until the user supplies valid account and instrument metadata.
- No new WebView/HTML/PWA work (legacy web source stays outside the APK).
- All UI strings in fa/en resources; RTL, LTR financial values, TalkBack and font scale are respected. Fonts are bundled locally (Vazirmatn, Inter; SIL OFL) with licenses and in-app attribution.
- Honest records: a reminder never means an activity happened; uncertain imports must be reviewed.
- Every Room change: generated schema snapshot (never hand-edited), migration, data-preservation test, backup codec version bump, backward-compatible restore test.
- New permissions need a rationale, an on-use request, a revoke path, Permission Center and docs entries, and owner approval (USE_BIOMETRIC excepted). Exact-alarm fallback and battery restrictions stay visible. No READ_MEDIA_*, CAMERA, calendar, accessibility or overlay permissions without owner approval.
- No secrets, keys or personal trading data in the repo. No direct push to main, no force-push, no history rewrite; PRs with squash merge only.
- Never claim device QA, production readiness, real screenshots or a public release without evidence.
- Owner-only (list as Needs-User, never mark Done): physical-device QA, repo/ruleset/security settings, signing and Play Store, Release edits, ref deletion and branch archiving, GitHub milestones, Dependabot approvals.
- Post-release phases (Q-U: connected flavor, OpenRouter AI, cloud/calendar sync, market data, Windows/macOS/iOS) are only registered in the roadmap and never implemented until the owner approves in writing after the Release Candidate.

## 3. Priority
The owner's current message wins over the manual, except for section 2.