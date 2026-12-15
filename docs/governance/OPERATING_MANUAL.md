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

## 2. The work cycle for every task

1. **SYNC:** Read `AGENTS.md`, `docs/PLAN.md`, `docs/STATUS.md` and `docs/reports/PROGRESS.md`; never redo a task that PROGRESS already logs as green. In a local clone, run `git fetch origin`, switch to `main`, fast-forward with `git pull --ff-only origin main`, and confirm `git status` is clean. With connector-only access, inspect the latest `main` and its files. Check current main HEAD, its CI and the latest workflow outcomes. If main is red, fix it first.
2. **PICK:** Select the first Ready/In Progress group in PLAN that is not owner-only. Preserve group order, priorities and acceptance criteria.
3. **SLICE:** Split work so each slice builds/tests alone: pure domain + unit tests, then Room, then UI wiring. Do not begin an unrelated group while a dependency is incomplete.
4. **BLIND-BUILD CHECK:** Complete the checklist in section 3 before every commit.
5. **IMPLEMENT:** Change only the authorized scope; include required tests and matching documentation. Never silently widen scope.
6. **COMMIT + PUSH:** Commit a small slice directly to main with the PLAN ID. Do not push another commit while the required check for this exact SHA is pending.
7. **WAIT FOR CI:** Require `Android Debug + Room schema` to complete successfully on the exact pushed SHA.
8. **CLOSE OUT:** After green CI, perform the task close-out in section 4. If the group is complete, also perform phase close-out in section 5.
9. **NEXT:** Return to PLAN and continue in order. When the owner sends `ادامه کار` or `continue`, resume this cycle without a routine clarification question.

## 3. Fix-red playbook

- Open the failing run and identify the first causal error: workflow/job, step/command and file:line or exact validator message. Correct the root cause, not a later symptom.
- Do not rerun an unchanged failure. Do not patch symptoms, weaken/delete/skip tests, change unrelated files or move a required test out of Fast Gate.
- After three failed attempts on the same error, change the approach. Prefer a smaller slice, additive schema change, domain-first implementation or isolated component test.
- If main remains red, revert the breaking commit as a normal new commit; do not reset or rewrite history. Rebuild the feature in a smaller slice.
- **Blocked** has one strict meaning: three genuinely different approaches have been tried, and each approach plus its exact error is recorded in STATUS. A retry of the same approach is not a different approach. Reopen only when a new approach is recorded in STATUS.

**Blind-build checklist before every commit**
- Every import resolves to a symbol that exists in the repository.
- Only dependencies already declared in `app/build.gradle` are used.
- Copy neighbouring code patterns; do not invent APIs.
- Use experimental Compose APIs with `@OptIn` only where the repository already uses that API/pattern.
- Every file using Compose delegated state `by remember` imports `androidx.compose.runtime.getValue`; mutable state also imports `setValue`.
- Every new public function has a JVM test.
- Every new user-visible string exists in both `app/src/main/res/values/strings.xml` and `app/src/main/res/values-fa/strings.xml`.

**Local validation before every push (when a local clone is available)**

Run the validators from the repository root:

```bash
python3 scripts/validate-native-safety.py
python3 scripts/validate-native-runtime.py
python3 scripts/validate-native-quality.py
python3 scripts/test-docs-sync-policy.py
DOCS_SYNC_LOCAL_ONLY=1 python3 scripts/check-docs-sync.py
```

The docs-sync command also runs the local link and repository-showcase checks. When the Android SDK and dependencies are available, also run `./gradlew --no-daemon -PfastCi=true testDebugUnitTest assembleDebug`. If the clone, Python dependencies, Android SDK or Gradle dependencies are unavailable, do not fight the environment: report what was not run and use GitHub CI as the compiler. Never state a local check passed unless it was run.

## 4. Task close-out

Only after CI is green on the task's exact SHA. Close the task in every document it affects, not only in PLAN.

a. In `docs/PLAN.md`, tick exactly the acceptance boxes completed and verified by source/tests/CI. Do not tick partial, untested or uncommitted work. Keep finished items and groups; set a group to Done only when every box is ticked and verified.

b. Update the always-required documents: `docs/STATUS.md` (maximum 40 lines; preserve the single canonical three-column milestone table; one Next action), `CHANGELOG.md` under the single `## Unreleased` heading (one line) and `docs/reports/PROGRESS.md`.

c. Update every other document that the change touches, using the matrix in section 7. State only what exists today. A document that the change does not touch stays unchanged; list the documents you updated in the PROGRESS line.

d. Append one line to `docs/reports/PROGRESS.md`:
`date | task id | commit SHA | CI result on that SHA | one-sentence outcome. Docs: <files updated>`.

e. Commit the close-out documentation as its own commit `docs: close <task id> (PLAN <id>)` immediately after the code commit is green, and verify `Android Debug + Room schema` on that docs commit's exact SHA before pushing the next code commit.

f. Send a three-line Persian chat report: **Done** / **CI on exact SHA** / **Next**.

## 5. Phase close-out and phase report

When the final acceptance box of a PLAN group is ticked and CI is green on the exact implementation SHA:

1. Create `docs/reports/phases/<GROUP-ID>.md` using `docs/reports/phases/_TEMPLATE.md`. Create a real report only for groups whose boxes are all TRUE and verified; never create a completion report for an open phase.
2. Copy that group's acceptance criteria from PLAN into the report and mark each criterion met/not met with evidence.
3. Set the PLAN group status to Done. Update its STATUS milestone row to the correct normalized state and remaining output.
4. Commit the phase report and synchronized docs together; wait for CI green on that exact documentation SHA.
5. Send a Persian phase report with: **Done** / **Commits** / **Tests and CI** / **Blocked** / **Needs-User** / **Next**.

A phase report records start/end date; commit list and SHAs; test names; the CI run and SHA proving the phase; criteria met/not met; exact blocked errors and approaches; Needs-User; assumptions; and the next action. A phase must not be declared Done because code merely exists or a test was skipped.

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

Each fact has one owner document:
- `PLAN.md`: ordered tasks, dependencies and acceptance boxes.
- `STATUS.md`: verified current state, CI state, blockers, Needs-User and one Next action.
- `MASTER_ROADMAP.md`: product scope, phases and exit criteria.
- `FEATURES.md`: feature inventory and implementation maturity.
- `CHANGELOG.md`: user-visible history under one Unreleased heading.
- `DECISIONS.md`: durable decisions and their rationale.
- `docs/reports/`: per-task progress, truth audits and phase reports.

Living docs contain no SHAs, workflow run IDs or PR numbers. Commit SHAs belong only in `docs/reports/`; exact CI run references may be recorded in a phase report under reports/. Do not duplicate the same fact across documents; link to its canonical owner.

**Documentation update matrix (used by task and phase close-out)**

| Change | Documents to update in the same close-out |
|---|---|
| Every task | `PLAN.md`, `STATUS.md`, `CHANGELOG.md`, `reports/PROGRESS.md` |
| User-visible feature or behaviour | `FEATURES.md`, `USER-GUIDE.md`; `FAQ.md` / `TROUBLESHOOTING.md` when users will ask or hit it; README feature line only for headline features |
| Room schema, migration or backup codec | `README.md`, `README.fa.md`, `FEATURES.md`, `STATUS.md` (each must name exactly one Room schema version and one backup codec version equal to the source), `ARCHITECTURE.md`, `app/schemas/README.md` only if the process changes |
| MT5 import or notification logic | `METATRADER-LOGGING.md`, `FEATURES.md`, `USER-GUIDE.md`, `TROUBLESHOOTING.md` |
| UI/UX components, tokens, motion or accessibility | `DESIGN_SYSTEM.md`, `TRANSLATIONS.md` (strings, RTL), `FEATURES.md`; `SCREENSHOTS.md` when images change |
| Build, CI, toolchain or test gates | `BUILD_AND_TEST.md`, `BUILDING.md`, `TROUBLESHOOTING.md`, the CI line of `STATUS.md`; `DECISIONS.md` if the decision is durable |
| Permissions, privacy or security | `PRIVACY.md`, `SECURITY.md`, `FEATURES.md`, `USER-GUIDE.md`; a new permission needs the owner (D12) |
| Package layering or repository layout | `ARCHITECTURE.md`, `STRUCTURE.md` |
| Phase scope or exit status | `MASTER_ROADMAP.md`, the STATUS milestone row |
| New durable decision | `DECISIONS.md` (next free D-number) |
| Phase complete (every box ticked and verified) | `reports/phases/<GROUP-ID>.md` from `_TEMPLATE.md`, PLAN group set to Done, `MASTER_ROADMAP.md`, STATUS row |

`AGENTS.md`, this manual, `REPO-SETTINGS.md` and `REPOSITORY_PROFILE.md` are owner-maintained governance documents: change them only when a rule or a real setting changes, with a minimal edit and a DECISIONS entry.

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
