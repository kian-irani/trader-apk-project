# AI Development Instructions

This repository is the Life & Trading Assistant project (current Android app: Trader Journal).

## Reusable agent skill

Before any GitHub maintenance, read `.github/skills/github-project-phase-delivery/SKILL.md`. It is the reusable operating procedure for session recovery, Plan-first implementation, commit discipline, phase completion, versioned preview releases and handoff. `docs/PLAN.md` remains the live task board and overrides no evidence from the current repository/CI.

## Mandatory source of truth (read at the start of every session)
Read in this exact order before any repository operation:
1. `AGENTS.md` — this repository-wide policy.
2. `.github/skills/github-project-phase-delivery/SKILL.md` — mandatory reusable delivery procedure.
3. `docs/PLAN.md` from its opening protocol through the final handoff — executable task board, phase checkboxes and next action.
4. `docs/MASTER_ROADMAP.md` — complete product scope and acceptance criteria.
5. `docs/PROJECT_STATUS.md` — verified implementation, CI state and risks.
6. `docs/FEATURES.md` — implemented/developing/planned feature inventory.
7. `docs/ARCHITECTURE.md` — actual architecture and integration boundaries.
8. `docs/BUILD_AND_TEST.md` — reproducible commands and verified build evidence.
9. Relevant source files, callers, persistence/backup paths and tests — source is authoritative for runtime behavior.

If documents disagree, do not silently guess: inspect source, tests and latest GitHub Actions evidence, then reconcile the documents in the same work branch.

## Required session-start procedure
- Inspect the default branch head, current branch, uncommitted changes, open PRs and latest Actions runs.
- Read the mandatory rules and the current-session handoff at the end of `docs/PLAN.md`.
- Select the first actionable unchecked task in the active phase. If a necessary task is missing, add it to `docs/PLAN.md` before implementation.
- Inspect the target code, callers, persistence, backup/restore and existing tests before editing.
- Do not ask the user for screenshots, routine confirmations or permission for repository work when the connected repository tools already authorize the action.

## Canonical branch and safe cleanup policy
- `main` is the only canonical integration, release and recovery branch; no parallel long-lived development branches are maintained.
- Every task uses one short-lived topic branch from the latest verified `main`, then a focused PR and Squash Merge. Direct commits to `main` remain prohibited.
- Never bulk-delete legacy branches. Compare each branch with `main`, inspect open PRs and file-level diffs. Squash-merged history may appear ancestry-diverged, so `ahead_by > 0` is not proof of unique code and requires review.
- Delete a legacy branch only after its work is merged or when `ahead_by == 0`, it is unprotected and has no open PR. The manual cleanup path in `.github/workflows/delete-merged-topic-branch.yml` enforces these checks; diverged branches are preserved.
- `main` branch protection must require the Android Debug, JavaScript Tests and CodeQL checks; if Admin settings are unavailable, record the limitation and do not claim protection is active.

## Non-negotiable implementation and Git protocol
1. Never commit directly to `main`. Create or reuse a dedicated topic branch.
2. Every code, test, workflow, configuration and documentation change must be committed. No uncommitted work may be left behind.
3. Keep commits atomic and descriptive: `feat:`, `fix:`, `test:`, `ci:`, `docs:`, `refactor:`.
4. Before coding, ensure the task and acceptance criteria are in `docs/PLAN.md`.
5. Run relevant tests before and after the change. Never mark a task complete based only on code inspection or an unexecuted test.
6. When a test fails, inspect the failing job, step and full logs; identify the root cause, fix it, rerun and record the evidence.
7. After each completed task, immediately update its checkbox and evidence in `docs/PLAN.md`, then commit that update.
8. For unfinished work, record exact file/function, last completed action, reason it remains open, test state and the next concrete action in the handoff section.
9. Open a PR for integration. Merge only after all required PR checks pass. Verify the resulting main-branch workflows after merge.
10. Do not claim a build, test, release, merge or device QA succeeded unless the corresponding result is visible and verified.

## Phase and documentation protocol
- Every phase and subtask in `docs/MASTER_ROADMAP.md` must have an executable checklist in `docs/PLAN.md`.
- A phase is complete only when its acceptance criteria, tests, integration and required documentation are complete.
- At phase completion, update `PLAN.md`, `PROJECT_STATUS.md`, `FEATURES.md`, `ARCHITECTURE.md`, `BUILD_AND_TEST.md`, and where relevant `README.md`, `ROADMAP.md`, design/data-model docs and release notes.
- After each completed phase, publish a versioned GitHub prerelease containing a clearly labelled unsigned Debug APK preview; record tag, source SHA, run, artifact, checksum and URL. Never overwrite a published version. Production-signed Release remains a separate manual workflow and requires secure Actions Secrets.
- Correct stale claims, broken Markdown, wrong test counts, obsolete run IDs and inaccurate feature states when encountered.
- End every session by updating the handoff in `docs/PLAN.md`: branch, latest commit, PR/status, changed files, test results, blockers and exact next task.


## Mandatory progress reports and documentation synchronization
- Immediately after **every genuinely completed task**, send the user a concise Persian report before moving to the next task. Include the task result, commit SHA, tests/CI evidence, PR state and any remaining limitation. Do not silently accumulate completed work.
- After every **three completed tasks**, or immediately after a phase is completed (whichever occurs first), perform a full project-documentation synchronization before starting another task.
- That synchronization must inspect and update, where relevant, all canonical project documents: `docs/PLAN.md`, `docs/MASTER_ROADMAP.md`, `docs/PROJECT_STATUS.md`, `docs/FEATURES.md`, `docs/ARCHITECTURE.md`, `docs/BUILD_AND_TEST.md`, root `README.md` (and language variants), `CHANGELOG.md`, release notes, data-model/user-guide/privacy docs and any affected workflow/technical docs. Do not update only the Plan and call it a full documentation pass.
- Reconcile every claim with source, tests, current PR head, Actions, artifacts and release state. Correct stale links, phase/task checkboxes, test counts, run IDs, version numbers and unsupported completion claims.
- Commit the documentation synchronization, then send the user a report listing documents reviewed/updated and the documentation commit SHA. If a document is genuinely unaffected, record that decision in the Plan/handoff rather than inventing edits.
- At session end, leave a durable handoff in `docs/PLAN.md` and report the exact next action. Never end a session with uncommitted changes or an undocumented completed task.

## CI/build gates
- JavaScript unit tests and Android Debug APK must run for pull requests.
- Android Debug APK must not require signing secrets.
- Signed Release must use a controlled/manual trigger and GitHub Actions Secrets only.
- Missing release secrets must never make an ordinary push or debug validation fail.
- Before merge, verify all PR workflows and inspect failed logs rather than assuming a red run is a compiler failure.
- Keep artifacts associated with the exact source commit and document their run/artifact IDs.

## Product safety, data and privacy
- Do not place, close, modify or automate MT5 orders or positions.
- Never request broker credentials.
- Never commit or log keystores, passwords, tokens, API keys or secrets.
- Preserve user data; schema changes require a migration and backup/restore tests.
- A reminder does not mean an activity was completed; only valid user action/evidence may mark it done.
- Keep local-first/offline behavior unless the product plan explicitly changes.
- Validate imported files and every Native bridge input; restrict WebView origins and bridge exposure.

## UI quality
- Persian-first, RTL, mobile-first, accessible contrast and touch targets.
- Follow the shared design system and preserve existing functional paths.
- Verify empty, loading, success, error, disabled, permission-denied and reduced-motion states.
- Do not claim physical-device QA when only source-level or emulator checks ran.


## Resilient Task Execution Protocol (RTEP)

For large or multi-step work, follow [docs/AGENT_OPERATIONS.md](docs/AGENT_OPERATIONS.md) and [.github/skills/github-project-phase-delivery/SKILL.md](.github/skills/github-project-phase-delivery/SKILL.md).

Non-negotiable summary:
- Do not reduce scope, omit validation, or stop useful work to shorten chat output.
- Keep chat reports concise; store detailed evidence and recovery state in Git.
- Checkpoint at meaningful task boundaries, not after every tool call.
- Resume only from verified repository/CI state; never imply background work continued after disconnect.
- Continue after a checkpoint unless the user asks to stop or a genuine blocker requires a decision.
- Repository files are the durable project source of truth; ChatGPT account Memory is not a substitute.

The Skill inventory and discovery procedure are maintained in [.github/skills/README.md](.github/skills/README.md).


## Master project charter and risk-based testing
The Project ChatGPT collaboration charter is `MASTER_PROJECT_INSTRUCTIONS.md`; repository execution details are governed by this file, `docs/AGENT_OPERATIONS.md` and the mandatory delivery Skill. Select tests by changed behavior and risk: avoid redundant full builds/suites for documentation-only or isolated changes, but never bypass required PR checks or release gates. See the detailed policy in `docs/BUILD_AND_TEST.md`.
