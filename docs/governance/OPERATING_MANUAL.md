# OPERATING MANUAL — Revision 4

Project: github.com/kian-irani/trader-apk-project

This manual implements `AGENTS.md`. The owner is not a developer and never approves, confirms or chooses anything during routine work. Never end a message with a question or a request for approval. Decide with the safest documented assumption, record it in one line, and continue. If a capability is missing, choose the best available alternative, record it and move to the next item. Only GitHub Settings problems and physical-device QA are outside the agent's reach; report each once under Needs-User with the exact error.

## 1. Delivery model

- `main` is the only branch of this repository: the owner deleted every other branch on 2026-12-15 (D14). Work only on `main`. Never create any other ref (branch, tag, fork, PR or draft PR), not for backup, testing or a fix. One logical task is delivered in small commit slices with message `<area>: <what> (PLAN <id>)`.
- The agent may work through a local clone or the GitHub connector. In a local clone, only `main` is writable: uncommitted changes are temporary and every delivered change must be committed and pushed to `main`. With connector-only access, a change not committed on `main` does not exist. Git history is the backup.
- Commit and push directly to main. Never force-push, reset, rewrite history or use another ref as a fallback. After each commit, verify `git status` is clean in a local clone.
- If GitHub rejects a push, stop and report the exact error and the owner setting required. For example, an active ruleset requiring a pull request must be changed by the owner; do not work around it.
- CI is the only compiler/validator available to the agent. After every push, wait for `Android Debug + Room schema` on that exact SHA before the next push. A green result on another SHA is not evidence.
- If main is red, fixing main is the task. Owner-only work is never marked Done.
- Dependabot is disabled by the owner (D15). The agent does not create, merge or manage dependency-update branches or PRs. Dependency and toolchain upgrades are made only as explicit PLAN tasks, with exact-SHA CI.
- A push made by the `github-actions[bot]` identity with `GITHUB_TOKEN` (the Room snapshot recorder) does not trigger CI. Verify its result with the next real commit.

## 2. Work cycle and speed model

1. **SYNC:** Fetch `origin`, sync to latest `main`, commit and push unpushed work, and report the full 40-character main SHA with its CI result. If main is red, read the first causal error from the failed job or JUnit before changing anything.
2. **ORDER:** Follow PLAN order; skip owner-only boxes and never mark them Done.
3. **SLICE:** One screen or feature with its tests, about 300–800 changed lines. A Room feature still follows the Room rules in section 10.
4. **PUSH:** Push one code slice to `main`, then wait for `Android Debug + Room schema` on that exact SHA. Prepare the next slice locally while CI runs, but do not push it.
5. **CONTINUE:** After three failed attempts, create one `git revert` commit for the breaking commits and redo the work in smaller slices. Continue in PLAN order; do not start a later task while main is red.

## 3. Validation and recovery

- Never guess a failure: inspect the first causal error in the failed job or JUnit. Do not edit production code just to make a test pass; never weaken, delete or skip a test.
- Run local Gradle before pushing when available. Otherwise use this blind-build checklist:
  - Imports resolve; only dependencies already in `app/build.gradle` are used; copy neighbouring patterns.
  - Use `@OptIn` only where existing patterns use it; delegated Compose state imports `getValue` and `setValue`.
  - Every new public function has a JVM test; every new UI string exists in both `values/` and `values-fa/`.

## 4. Task close-out

After green CI on the exact code SHA, make one docs close-out commit for all green tasks since the previous close-out. It updates PLAN, STATUS (maximum 40 lines), the MASTER_ROADMAP phase row only when phase state changes, one CHANGELOG line under `## Unreleased`, and one PROGRESS line:

`date | task | full SHA | CI result | outcome. Docs: <files updated>`

Do not wait for the docs commit's CI. The next code push covers it; if that CI fails at docs-sync, fix docs first.

## 5. PLAN-group completion and finish

When every box in a PLAN group is verified and green, mark the group Done, update its MASTER_ROADMAP phase row and STATUS milestone row, and create `docs/reports/phases/<GROUP>.md` from the template.

At session finish, only owner-only items may remain. Update STATUS, MASTER_ROADMAP and both READMEs to the true final state and list Needs-User. Never mark owner-only items Done.

## 6. Reporting formats

**Per-task chat report — exactly three lines**
`Done: <what shipped>`
`CI on exact SHA: <success/failure and SHA>`
`Next: <one concrete PLAN action>`

**Phase report — Persian chat fields**
`Done:` completed phase and acceptance result
`Commits:` shipped commits
`Tests and CI:` test names, exact SHA and result
`Blocked:` exact errors and genuinely different approaches, or none
`Needs-User:` owner-only decisions/evidence
`Next:` one concrete action

**Final session report — at most eight lines**
`Done:` verified and committed work
`Blocked:` only valid three-approach blockers
`Needs-User:` owner-only actions
`Assumed:` documented assumptions
`Next:` one next action or no agent-owned work

## 7. Documentation policy

A normal close-out touches only PLAN, STATUS, the MASTER_ROADMAP phase row if its state changed, CHANGELOG and PROGRESS. When an entire PLAN group completes, update both READMEs, FEATURES, USER-GUIDE, ARCHITECTURE, DESIGN_SYSTEM, TRANSLATIONS and other docs affected by that group once, together with its phase report. PROGRESS records the date, task, full SHA, exact-SHA CI result, outcome and updated docs. Living docs contain no SHAs or run IDs.

Do not create new audits, rescue tasks, process validators or process tests. Keep task and phase reports under `docs/reports/`.

## 8. CI policy

- Fast Gate runs on pushes to `main` and has the stable required check name `Android Debug + Room schema`. It validates Room snapshots, Native safety/runtime/quality and local docs consistency, then runs `./gradlew --no-daemon -PfastCi=true testDebugUnitTest assembleDebug`. Its only Compose UI exception is the isolated `TradeEditDialogContentTest`; all other Compose UI test classes remain in Heavy.
- Heavy validation (the remaining/full Compose/Robolectric UI suite, lint, Roborazzi, CodeQL, dependency review, external documentation links, artwork, legacy JavaScript regression and actionlint) runs on versioned preview tags, weekly schedule or manual dispatch. Aggregate check: `Heavy validation / Heavy gate`.
- Room migration, backup/restore, MT5 consent/parser and domain/formula tests stay in Fast Gate; the focused Trade Edit content class is the sole Compose UI exception, not a transfer of the full UI suite.
- A check counts as PASS only after its conclusion is successful on the exact SHA. Queued, skipped, cancelled, in-progress and stale-commit runs are not PASS.
- Pushes to main must not cancel earlier main CI runs. Cancellation may apply only to pull_request events where the workflow supports that event.
- CI is not physical-device QA. It does not prove Galaxy A53 behavior, accessibility hardware testing, production signing or Play Store readiness.

## 9. Pre-approved owner decisions (D1–D15)

- **D1 MT5 auto-logging:** exact account + ticket; unambiguous events may be applied automatically with audit and Undo; ambiguous/incomplete events go to Review; raw notification text stays transient; no orders.
- **D2 Trade screenshots:** Android Photo Picker (no permission); app-private copy, max 1600 px JPEG and max 20 per trade; exclude from backup by default; no CAMERA or READ_MEDIA permission.
- **D3 Alert sound:** notification channels and system ringtone picker; no new permission.
- **D4 Goals:** weekly/monthly goals (R, per-currency P/L, trade count, discipline) in Room, Today and Reports; missing data is unknown, never zero.
- **D5 Live price:** user-entered current price for an open position may show floating R offline; never infer a price.
- **D6 Closed-trade editing:** append-only edit history; R recomputed from initial SL; deletion requires confirmation.
- **D7 Modules:** Settings may enable/disable modules; disabling hides module and dependents but never deletes data.
- **D8 UI:** native Jetpack Compose + Material 3; no WebView.
- **D9 Owner interaction:** no manual coding; prefer pickers, chips, steppers, time/duration pickers, templates and smart defaults; free text stays optional.
- **D10 Onboarding:** templates build routines, plans and checklists with few taps; the owner can adjust afterwards.
- **D11 Repository presentation:** bilingual README, banner, diagrams and screenshots are generated from repository sources; do not ask the owner for images.
- **D12 Permission boundary:** USE_BIOMETRIC is pre-approved. Every other permission not already listed in AGENTS section 4 requires the owner.
- **D13 Delivery:** the agent commits directly to main; no PRs or topic branches.
- **D14 Single branch:** on 2026-12-15 the owner deleted every branch except `main`. No other ref is ever created; old work is recovered only by reading commits by SHA and porting them onto `main` as small commits.
- **D15 Dependency updates:** Dependabot is disabled (no `.github/dependabot.yml`, alerts and security updates off in GitHub settings). Dependency and toolchain changes are explicit PLAN tasks; the agent never touches the dependency-update bot.

## 10. Room/backup/MT5 rules

- Every feature group that changes Room uses one migration, a generated KSP schema snapshot, data-preservation tests, a backup codec version bump and backward-compatible restore tests. Never hand-edit schema JSON.
- `.github/workflows/room-schema-autorecord.yml` records the generated KSP snapshots on `main` as `github-actions[bot]` after a Room source push. Because a bot push does not trigger CI, verify the recorded snapshots with the next real commit. The validator requires committed snapshots for every version from 1 to the current version.
- Prefer additive tables or nullable columns. Reproduce migration failures with fixture-level tests using committed schemas before changing implementation.
- Never invent balances, contract/tick values, prices, lot sizes or sizing inputs. Unknown values remain unknown and sizing remains disabled until all required user-entered metadata is valid.
- MT5 import is opt-in and requires both Android Notification Access and separate in-app consent. Parse structured events locally; raw notification text and credentials are never persisted.
- Automatic application requires a confident exact account + ticket match; record an audit entry and provide Undo. Ambiguous, partial, modified or unsupported events go to Review. Never place, modify or close orders.
- MT5 event logic preserves operation/order type, account + server + ticket identity and initial/current SL/TP history. R and initial risk do not change when a stop moves; zero SL/TP means removed.

## 11. UI/UX standard

- Use the 4/8 spacing grid, shared radii, tonal elevation and semantic profit/loss/neutral/warning colors in light and dark; dynamic color is optional.
- Typography: Vazirmatn for Persian and Inter for Latin; numerals are consistent with locale.
- Use the shared component library in `ui/components` for cards, section headers, stat tiles, chips, steppers, sheets and empty/error/loading states. A screen must not create a separate visual system.
- Motion uses short, meaningful transitions and always respects reduced-motion.
- Key screens: Welcome, Today, Trading, Planner, Reports, Settings and Modules; preserve the current product scope and feature order in PLAN.
- Keep one screen per feature-focused file; split oversized files when touching them.
- Every UI change has paired fa/en strings, RTL/LTR handling, financial-number direction, TalkBack labels and font-scale coverage from 1.0 to 1.8.

## 12. Owner-only items

Always list under Needs-User with the exact error or requirement; never mark Done: Galaxy A53 physical-device QA; GitHub Settings (rulesets, repository metadata, Pages, social preview, security configuration); production signing and Play Store; GitHub Release edits; and milestone administration. Do not claim that any of these is complete without direct evidence. There are no other branches to delete and no dependency-update PRs to approve.

## 13. Lessons

- Kotlin files using Compose `var/val ... by remember` must import `runtime.getValue`; mutable `var` also needs `runtime.setValue`. Imports do not follow declarations during extraction.
- MT5 consent validators must scan the owning feature package, not a former monolithic screen filename.
- A Room version bump also requires updating the legacy migration fixture tests that rewind from the current version (new tables to drop, expected `user_version`) and every living document that names the Room schema version. `scripts/check-docs-sync.py` and the README showcase validator fail otherwise.
- Do not write new validators, policy tests or workflow tests for the process itself. Fix only what is broken.

## 14. Post-release phases

Q connected flavor/network layer; R OpenRouter AI assistant (BYOK, request preview and redaction); S sync, cloud backup, calendar and market data; T Windows/macOS/iOS; U other ideas. These phases are registered only. Do not implement them without written owner approval after a Release Candidate.
