---
name: github-project-phase-delivery
description: Maintain this GitHub repository across sessions and agents. Use for any issue, feature, bug fix, CI/build failure, phase delivery, documentation update, APK preview release, or handoff in this project.
---

# GitHub Project Phase Delivery

## Mandatory source of truth

At the start of every session, before any GitHub maintenance or code change, read in this exact order:
1. `AGENTS.md` — repository-wide rules and mandatory source-of-truth sequence.
2. `.github/skills/github-project-phase-delivery/SKILL.md` — this reusable procedure; reread the current branch version if it changed.
3. `docs/PLAN.md` from its opening session-start protocol through the final handoff — mandatory rules, executable tasks, current phase and exact next action.
4. `docs/MASTER_ROADMAP.md` — complete product scope and acceptance criteria.
5. `docs/PROJECT_STATUS.md` — verified implementation and known risks.
6. `docs/FEATURES.md` — actual feature state.
7. `docs/ARCHITECTURE.md` — architecture and boundaries.
8. `docs/BUILD_AND_TEST.md` — reproducible commands and CI evidence.
9. Relevant source files, callers, persistence/backup paths and tests.

The opening section of `docs/PLAN.md` is the permanent reminder for this sequence. In the first progress report of each session, explicitly confirm that both `AGENTS.md` and this Skill were read in the current session.

Do not trust a previous chat summary over the current repository, commit history, PR state or Actions results. If documents conflict, inspect source, tests and the latest CI evidence, then reconcile the documents in the same branch.

## User authorization and working autonomy

The repository owner has explicitly authorized the agent to perform repository work without routine approval: create/edit/delete files, write code and tests, create branches and commits, update plans and documentation, create PRs, merge after all required checks pass, build APKs, and publish appropriate preview/prerelease packages.

Do not ask for screenshots or routine permission when repository contents, CI logs and connected GitHub operations provide the needed evidence. Ask only when a genuinely irreversible product/business choice, missing credential, or decision outside the granted scope blocks safe progress. Never invent credentials or bypass security controls.

## Session-start protocol

1. Read the default branch head and repository metadata.
2. Inspect open and recently closed PRs; confirm whether each relevant PR was merged.
3. Inspect the latest workflow runs, jobs, failed steps, logs, artifacts and commit SHAs.
4. Read the current Plan handoff and select its exact next task.
5. If a required task is missing, add its acceptance criteria to `docs/PLAN.md` before implementation.
6. Inspect actual source, callers, persistence, backup/restore and tests before changing code.

## Plan-first, commit-as-you-go rules

- `docs/PLAN.md` is the executable task board, not an informal summary.
- No work outside the Plan: add the task first, then implement it.
- Work on a dedicated topic branch. Never commit directly to `main`.
- Make small, atomic commits with conventional prefixes: `feat:`, `fix:`, `test:`, `ci:`, `docs:`, `refactor:`.
- Run the relevant tests before editing when possible and again after each meaningful change.
- Immediately after completing each task, tick its checkbox, record test/CI evidence and commit the Plan update. Do not defer Plan maintenance until the end of a session.
- Do not mark work complete based on code inspection alone; require executed tests or explicitly record why execution is unavailable.
- On failure, inspect the exact workflow, job, step and full log; determine the root cause, fix it and rerun. Never label every red build as a compiler failure.
- Do not leave uncommitted work or undocumented partial work.

## Progress reporting and continuous plan reconciliation

- **After every genuinely completed task**, immediately send the user a concise Persian report before proceeding. Include task result, commit SHA, tests/CI evidence, PR state and unresolved limitations. Never leave completed work unreported.
- After every **three genuinely completed tasks**, send a consolidated progress report with the three task names, commit IDs, test/CI state and the next task. Continue immediately without waiting for a reply.
- Send a separate report after each completed phase, including PR/merge, main-branch CI, preview release URL, APK checksum and known limitations.
- The per-task report does not replace the three-task consolidated report; both are required at their respective boundaries.
- At the start of every continuation, reconcile open Plan tasks against the Master Roadmap, current source, tests, PRs and Actions. Correct stale or inaccurate task status before proceeding.
- Every newly discovered defect, limitation or technical debt must be written into the relevant technical document and converted into an actionable Plan task with acceptance criteria, affected paths and validation steps.
- Do not claim autonomous timed/background notifications; progress reports are emitted at task, three-task and phase boundaries during active work. Continue without user input unless a real blocker, missing secret, or irreversible product decision requires it.

## Documentation synchronization after three tasks or a phase

After every **three completed tasks OR completion of any phase, whichever occurs first**, perform a full documentation synchronization before beginning the next task. Review and reconcile all canonical project documents, not only the Plan: `docs/PLAN.md`, `docs/MASTER_ROADMAP.md`, `docs/PROJECT_STATUS.md`, `docs/FEATURES.md`, `docs/ARCHITECTURE.md`, `docs/BUILD_AND_TEST.md`, root `README.md` and language variants, `CHANGELOG.md`, release notes, data-model/user-guide/privacy docs and affected technical/workflow docs. Update every document whose claims are affected; explicitly record why an inspected document needs no change when appropriate. Verify feature states, checkboxes, test counts, current commit/PR SHAs, Actions run/job/artifact IDs, version numbers, checksums and URLs against live repository evidence. Commit this documentation pass and report its commit SHA and the documents reviewed/updated.

The three-task threshold is cumulative within the active work stream and must not be reset merely because the agent changed files, branches or subtasks.

## Phase completion and release policy

A phase is complete only when:
1. Every acceptance criterion in the Master Roadmap has an executable Plan item.
2. Implementation and regression tests pass.
3. Required CI workflows pass on the final PR head.
4. The PR is merged and the resulting `main` commit is verified.
5. `PLAN.md`, `PROJECT_STATUS.md`, `FEATURES.md`, `ARCHITECTURE.md`, `BUILD_AND_TEST.md`, `README.md` and relevant release notes are reconciled.
6. A versioned build has been produced and its exact source SHA, version, workflow run, artifact/release URL, checksum and validation state are recorded.

At each completed phase, publish a **GitHub prerelease** containing an installable Debug APK unless the phase changes release-critical signing/build infrastructure. Debug APKs are unsigned and must be clearly labelled preview/test builds; never describe them as production-signed releases. The signed production Release remains a separate controlled workflow and requires valid GitHub Actions Secrets. Never commit keystores or secrets.

Use the phase release naming convention:
- Android `versionName`: `0.<phase>.0-preview.<sequence>`
- GitHub prerelease tag: `v0.<phase>.0-preview.<sequence>`
- Increase the sequence for another preview of the same phase; do not overwrite a published version.
- Increment the next phase version only after the previous phase is complete.
- Release only from a verified `main` commit after required tests pass.
- The preview workflow must build, run the full JavaScript test suite, upload the APK, calculate SHA-256, and publish the APK as a GitHub prerelease.
- If the release workflow or publication fails, keep the phase open and record the exact failure and next action.

## PR, merge and main verification

- Open a PR for integration and include summary, tests, risks, and exact CI expectations.
- Merge only when all required checks for the latest head SHA are green.
- After merge, verify the PR merge SHA and inspect workflows triggered on `main`.
- Confirm that normal push/PR validation does not depend on signing secrets.
- Keep artifacts associated with their exact source commit; do not cite an artifact from a different head as proof for the current one.

## Documentation and handoff

After each completed phase, update all relevant project documents, feature states, architecture notes, test instructions, README and changelog/release notes. Remove stale claims, incorrect test counts and outdated run IDs.

Before ending any session, update the handoff at the end of `docs/PLAN.md` with:
- current branch and latest commit SHA;
- phase/task in progress;
- PR URL, state, merge SHA if applicable;
- files changed;
- exact test commands and results;
- workflow run/job/artifact/release IDs and SHA-256;
- unresolved risks/blockers;
- one exact next task, with file/function and acceptance criteria.

## Safety and product constraints

- Never place, close, modify or automate MT5 orders or positions.
- Never request broker credentials.
- Never expose secrets in code, logs, commits, artifacts or documentation.
- Preserve user data; schema changes require migration plus backup/restore tests.
- A reminder is not evidence that an activity was completed.
- Preserve local-first/offline behavior unless the product Plan explicitly changes.
- Validate imported data and Native bridge inputs; restrict WebView origins and bridge exposure.
- Do not claim device QA unless a real device/emulator test was run and recorded.
- Keep Persian-first RTL, mobile-first accessibility and touch targets.

## Definition of done for every task

A task is done only when its implementation, tests, Plan checkbox, evidence, documentation impact and commit are all complete. A phase is not done until the versioned preview release is published and the release record is committed.


## Resilient Task Execution Protocol (RTEP)

Apply this section whenever a task is large, multi-file, expected to take a long time, or likely to produce a large response.

1. Before implementation, create/update a Plan entry with a stable task ID, scope, acceptance criteria, affected files, dependencies and validation commands.
2. Split the work into small deliverable units that preserve the full requested scope. This is sequencing, not scope reduction.
3. Keep the chat payload compact: no full-file dumps, giant diffs, repeated logs or verbose narration. Store detailed findings, test logs and decisions in repository files or GitHub Actions.
4. After each meaningful unit, commit the completed changes and record commit SHA, changed paths, tests and remaining criteria in Plan/handoff.
5. After each completed task, report briefly in Persian. After three tasks or a phase, synchronize all affected canonical documents and report that synchronization. Continue without waiting for user confirmation unless genuinely blocked.
6. If the client disconnects, freezes or restarts, do not assume execution continued. On the next turn/session, inspect GitHub branch/PR/Actions and recover from the latest committed Plan checkpoint. Resume the first incomplete criterion; never redo completed work unnecessarily.
7. Do not stop after checkpointing merely to reduce chat load. Continue the planned work until the task/phase is complete or a real blocker is documented.
8. End a session only with a committed handoff containing branch, commit, PR/CI state, files changed, tests, limitations and the exact next action.
9. Never claim this protocol prevents all ChatGPT Android crashes; it makes project progress recoverable and reduces oversized chat rendering.

### Skill inventory rule

At session start, inspect `.github/skills/` and identify each available `SKILL.md`. Read the skill relevant to the task in full and record its name, scope and invocation path in the Plan when new skills are discovered. Do not invent skills or assume a skill exists because a tool or general capability is available. The currently verified repository skill is `.github/skills/github-project-phase-delivery/SKILL.md`.
