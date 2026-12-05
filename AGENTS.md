# AI Development Instructions

This repository is the Life & Trading Assistant project (current Android app: Trader Journal).

## Reusable agent skill

Before any GitHub maintenance, read `.github/skills/github-project-phase-delivery/SKILL.md`. It is the reusable operating procedure for session recovery, Plan-first implementation, commit discipline, phase completion, versioned preview releases and handoff. `docs/PLAN.md` remains the live task board and overrides no evidence from the current repository/CI.

## Mandatory source of truth (read at the start of every session)
1. `docs/PLAN.md` — executable task board, mandatory agent protocol, phase checkboxes and next-session handoff.
2. `docs/MASTER_ROADMAP.md` — complete product scope and acceptance criteria for all phases.
3. `docs/PROJECT_STATUS.md` — verified current implementation, CI state and known risks.
4. `docs/FEATURES.md` — feature inventory; distinguish implemented, under development and planned.
5. `docs/ARCHITECTURE.md` — actual architecture and integration boundaries.
6. `docs/BUILD_AND_TEST.md` — test commands and verified build evidence.
7. Relevant source files and tests — actual code is authoritative for runtime behavior.

If documents disagree, do not silently guess: inspect source, tests and latest GitHub Actions evidence, then reconcile the documents in the same work branch.

## Required session-start procedure
- Inspect the default branch head, current branch, uncommitted changes, open PRs and latest Actions runs.
- Read the mandatory rules and the current-session handoff at the end of `docs/PLAN.md`.
- Select the first actionable unchecked task in the active phase. If a necessary task is missing, add it to `docs/PLAN.md` before implementation.
- Inspect the target code, callers, persistence, backup/restore and existing tests before editing.
- Do not ask the user for screenshots, routine confirmations or permission for repository work when the connected repository tools already authorize the action.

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
