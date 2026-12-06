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


## Resilient Task Execution Protocol (RTEP) — mandatory for long-running work

The purpose of this protocol is to prevent a long chat response or mobile-app session from becoming the only place where project progress exists. It MUST NOT be used to reduce scope, skip tests, abandon tasks, or stop useful work merely to keep a chat responsive.

- **Separate execution from narration.** Perform repository work in bounded, independently verifiable task units. Keep user-facing reports concise; do not stream large file dumps, full logs or repeated source excerpts into chat. Put detailed evidence in the repository and link to it.
- **Checkpoint at durable boundaries.** Before starting a substantial task, record its ID, scope, acceptance criteria, affected paths and validation in `docs/PLAN.md`. After each meaningful completed unit, commit code/tests/docs and update the Plan with the exact commit, test status and remaining work.
- **No false background-work claims.** A chat/app disconnect does not mean work continued. Never claim background execution, persistence in the model, or task completion unless repository/CI evidence confirms it.
- **Recover from Git, not chat scrollback.** On resume, reread AGENTS and Skill, inspect default branch/active branch/PR/Actions, then recover the latest committed checkpoint from Plan and the relevant branch. Continue at the first incomplete acceptance criterion; do not restart completed work or silently drop unfinished work.
- **Use task-sized commits.** Prefer one atomic commit per completed task or tightly coupled documentation batch. Keep work on a topic branch; never commit directly to main. Do not leave uncommitted changes at a handoff.
- **Report at boundaries, not continuously.** Send a concise Persian report after every completed task; send a consolidated report after every three tasks and a separate phase report. During long tasks, report only at meaningful checkpoint boundaries. Do not wait for a user reply unless a real blocker or irreversible decision exists.
- **Avoid chat-rendering overload.** Keep progress messages short (result, commit, tests/CI, PR, next action). Do not paste huge diffs, full logs, or entire documents. Use repository links and compact summaries. This is a communication mitigation, not a guarantee against client crashes.
- **Keep work moving after a checkpoint.** Saving a checkpoint is not a stopping condition. Immediately continue to the next planned unit unless the user explicitly asks to stop or a genuine blocker prevents safe progress.
- **Recovery acceptance.** Every unfinished task handoff must identify the last durable commit, exact file/function or workflow, completed criteria, failed/skipped tests, blocker, and one concrete next action.

The protocol reduces loss of progress and chat rendering load, but cannot repair an OpenAI client/server defect or guarantee the Android app will remain stable. The repository is the durable source of truth.
