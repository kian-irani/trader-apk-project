# OPERATING MANUAL

Project: github.com/kian-irani/trader-apk-project
This manual implements the permanent working model and work cycle in `AGENTS.md`. PLAN is the ordered task queue; STATUS is the current checkpoint; MASTER_ROADMAP defines product scope and phases.

## 1. Permanent working model

1.1 Work only on `main`. Never create branches, tags, PRs or draft PRs. Git history is the backup.

1.2 The GitHub connector has no working tree. A change not committed on `main` does not exist.

1.3 One logical task is one small commit or a few small commits. Use `<area>: <what> (PLAN <id>)`. Include source, tests and task-specific document changes in that task.

1.4 Push directly to `main`. Never force-push, reset, rewrite history or fall back to another ref. If the push is rejected, stop and report the exact error plus the owner setting that must change (for example, a rule requiring a pull request).

1.5 CI is the only compiler. The required check is `Android Debug + Room schema` on the exact current commit SHA. Push one commit, wait for its CI to finish, then push the next. While CI runs, read PLAN and prepare the next task, but do not push it.

1.6 If the required main check is red, fixing it is the current task. Never begin unrelated work while main remains red.

1.7 Owner-only work is never marked Done. Record it under Needs-User.

## 2. Work cycle

1. SYNC: read `AGENTS.md`, `docs/PLAN.md` and `docs/STATUS.md`. Read this manual only when a rule or pre-approved D1–D12 decision is needed. Check the current main HEAD and CI.
2. PICK: take the first Ready/In Progress group in PLAN that is not owner-only. Break it into slices that build and test alone: pure domain + unit tests first, Room next, UI wiring last.
3. BLIND-BUILD before every commit:
   - Every imported symbol exists in the repository (search it).
   - Only dependencies already declared in `app/build.gradle` are used.
   - Copy neighbouring implementation patterns; do not invent APIs.
   - Use experimental Compose APIs only where the repository already uses them with `@OptIn`.
   - Files using Compose `by remember` import `runtime.getValue`; mutable state also imports `runtime.setValue`.
   - Every new public function has a JVM unit test.
   - Every new UI string exists in both `values/` and `values-fa/`.
4. IMPLEMENT the slice: source + tests + matching task documentation.
5. COMMIT and PUSH the small commit to `main`.
6. GREEN: close out the task under section 4. RED: find and fix its first causal error under section 3.
7. Continue with the next slice or task selected by PLAN.

## 3. CI failure procedure

- Open the failing run and identify the first causal error: job, step, command and file:line. Fix the root cause, not a later symptom.
- Never rerun an unchanged failure and never change unrelated files.
- After three failed attempts on the same error, change the approach (for example: a smaller slice, additive schema change, pure-domain logic before UI wiring, or an isolated component test).
- If main is still red after three genuinely different approaches, revert the breaking commit as a normal new commit; then redo the work as a smaller slice.
- BLOCKED means three genuinely different approaches were attempted and each exact error is written in STATUS. Only then move on; reopen with a new approach recorded in STATUS.
- Do not weaken, delete, skip or move a test out of the Fast Gate.

## 4. Documentation and task close-out

After every task has a green `Android Debug + Room schema` result on its exact SHA:

a. In `docs/PLAN.md`, tick exactly what was completed and verified. Finished work stays in PLAN. Set a group to Done only when every box in that group is ticked.

b. Update `docs/STATUS.md` (maximum 40 lines; preserve the machine-parsed milestone table), `CHANGELOG.md` [Unreleased] (one line), `docs/FEATURES.md` and README state lines. Describe the actual implemented state. Room schema and backup codec versions must agree across README, README.fa, FEATURES and STATUS.

c. Append one line to `docs/reports/PROGRESS.md` (create on first use): `date | task id | SHA | CI result | one-sentence outcome`. PROGRESS is the only living progress log allowed to contain task SHAs. PLAN, STATUS, FEATURES and READMEs contain no SHAs, run IDs or PR numbers.

d. Commit the close-out as `docs: sync after <task> (PLAN <id>)`; the docs commit must also pass CI on its exact SHA.

e. Send a three-line Persian report: Done / CI on exact SHA / Next.

Never tick a box for work that is untested, partial, uncommitted or not green. Do not remove finished groups from PLAN.

## 5. CI policy

- Fast Gate runs on pushes to `main` and has the stable required check name `Android Debug + Room schema`. It validates Room snapshots, Native safety/runtime/quality, local docs consistency, then runs `./gradlew --no-daemon -PfastCi=true testDebugUnitTest assembleDebug`.
- Heavy validation (full Compose/Robolectric UI, lint, Roborazzi, CodeQL, dependency review, external documentation links, artwork, legacy JavaScript regression and actionlint) runs on versioned preview tags, weekly schedule or manual dispatch. Aggregate check: `Heavy validation / Heavy gate`.
- Room migration, backup/restore, MT5 consent/parser and domain/formula tests stay in the Fast Gate.
- A check counts as PASS only after its conclusion is successful on the exact SHA. Queued, skipped, cancelled, in-progress and stale-commit runs are not PASS.
- CI is not physical-device QA.

## 6. Room, backup and MT5

- Every feature group that changes Room uses one migration, a generated KSP schema snapshot, data-preservation tests, a backup codec version bump and backward-compatible restore tests. Never hand-edit schema JSON.
- Prefer additive tables or nullable columns. Reproduce migration failures with fixture-level tests using committed schemas before changing implementation.
- Never invent balances, contract/tick values, prices, lot sizes or sizing inputs. Unknown values remain unknown and sizing remains disabled until all required user-entered metadata is valid.
- MT5 import is opt-in and requires both Android Notification Access and separate in-app consent. Parse structured events locally; raw notification text and credentials are never persisted.
- Automatic application requires a confident exact account + ticket match; record an audit entry and provide Undo. Ambiguous, partial, modified or unsupported events go to Review. Never place, modify or close orders.
- MT5 event logic preserves operation/order type, account + server + ticket identity and initial/current SL/TP history. R and initial risk do not change when a stop moves; zero SL/TP means removed.

## 7. Pre-approved owner decisions (D1–D12)

- D1 MT5 auto-logging: exact account + ticket, unambiguous events may be applied automatically with audit and Undo; ambiguous/incomplete events go to Review; raw notification text remains transient; orders are never placed, modified or closed.
- D2 Trade screenshots: Android Photo Picker (no permission); copy to app-private storage, downscale to max 1600 px JPEG, max 20 per trade; exclude from backup by default. No CAMERA or READ_MEDIA permission.
- D3 Alert sound: notification channels with user-selectable sound via system ringtone picker; no new permission.
- D4 Goals: weekly and monthly goals (R, per-currency P/L, trade count, discipline) in Room, displayed on Today and Reports. Missing data is unknown, never zero.
- D5 Live price: user may enter current price for an open position to see floating R offline; never invent prices.
- D6 Closed-trade editing is allowed with an edit-history entry; R is recomputed from initial SL. Delete requires confirmation.
- D7 Modules: modules can be switched on/off in Settings; disabling hides the module and dependents but never deletes data.
- D8 UI: native Jetpack Compose + Material 3; no WebView.
- D9 No manual coding for the owner: prefer pickers, chips, steppers, time/duration pickers, templates and smart defaults; free text stays optional and technical values are derived.
- D10 Onboarding uses templates to build routines, plans and checklists with a few taps; the owner can adjust afterwards.
- D11 Repo presentation: bilingual README, banner, diagrams and screenshots are generated from repository sources (render-artwork script, SVG assets and docs-site); do not ask the owner for images.
- D12 USE_BIOMETRIC is pre-approved. Every other permission not already listed in AGENTS.md section 4 needs the owner.

## 8. UI/UX standard

- Tokens only: use the 4/8 spacing grid, shared radii, tonal elevation and semantic profit/loss/neutral/warning colors in light and dark; dynamic color is optional.
- Typography: Vazirmatn for Persian and Inter for Latin; numerals are consistent with the locale setting.
- Use one component library in `ui/components` for cards, section headers, stat tiles, chips, steppers, sheets and empty/error/loading states. No screen builds its own visual system.
- Motion uses short, meaningful transitions (AnimatedVisibility/AnimatedContent, progress rings and list-item placement) and always respects reduced-motion.
- Key screens: Welcome (3 pages); Today (hero progress ring, next action and session clock); Trading (quick-log sheet and equity/R curve); Planner (timeline); Reports; Settings (grouped sections and search); Modules (toggles with icons).
- Keep one screen per feature-focused file and screen files near or below 400 lines; split oversized files when touching them.
- Every UI change has paired fa/en strings, RTL/LTR handling, financial-number direction, TalkBack labels and font-scale coverage from 1.0 to 1.8.

## 9. Owner-only

List under Needs-User and never mark Done: Galaxy A53 physical-device QA, repository/ruleset/security settings, production signing and Play Store, GitHub Release edits, ref deletion, Dependabot approvals and milestones.

## 10. Reporting and stop conditions

- After each completed task, report in Persian using exactly three lines: Done / CI on exact SHA / Next.
- Stop only when no actionable work remains beyond owner-only items, or context is about 75% used. Before stopping, commit all changes, update PLAN/STATUS/PROGRESS and send one final Persian report (maximum 8 lines): Done / Blocked / Needs-User / Assumed / Next.
- Never claim work continues in the background after the chat ends. Never claim physical QA, a release or real screenshots without evidence.

## Lessons

- Kotlin files using Compose `var/val ... by remember` must import `runtime.getValue`; mutable `var` also needs `runtime.setValue`. Imports do not follow declarations during extraction.
- MT5 consent validators must scan the owning feature package, not a former monolithic screen filename.

## 11. Post-release phases (registered only)

Q connected flavor/network layer; R OpenRouter AI assistant (bring-your-own key, request preview and redaction); S sync, cloud backup, calendar and market data; T Windows/macOS/iOS; U other ideas. Do not implement these phases without written owner approval after a Release Candidate.
