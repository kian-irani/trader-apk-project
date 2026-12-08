---
name: github-project-phase-delivery
description: Operational workflow for all work in this repository: issue triage, implementation, tests, CI, documentation, release and session recovery. Read before any repository operation.
---

# GitHub Project Delivery Skill

## When to use
Use this Skill for every task in this repository: bug fixes, features, audits, tests, CI, documentation, release, PR review and continuation after interruption.

## Authority and conflict resolution
1. Platform safety/security requirements.
2. AGENTS.md: repository-wide non-negotiable rules.
3. This Skill: operational procedure.
4. docs/PLAN.md: live task state, priorities and next action.
5. Product/technical documents and source code.
6. GitHub Actions, tests and PR state: evidence of what actually passed.

When references disagree, do not choose silently. Inspect source and current CI, record the discrepancy in Plan, then reconcile affected documents. A chat summary never overrides repository evidence.

## Session bootstrap (before editing)
1. Confirm repository, default branch/head and working branch.
2. Inspect relevant open PRs, exact head SHA, changed files, reviews and required Actions checks.
3. Inspect latest relevant Actions runs, jobs, failed steps and logs. A run for an older SHA is not evidence for the current head.
4. Read AGENTS.md, this Skill, and docs/PLAN.md from its opening rules through the latest handoff.
5. Read relevant sections of MASTER_ROADMAP.md, PROJECT_STATUS.md, FEATURES.md, ARCHITECTURE.md and BUILD_AND_TEST.md; read full documents when task scope requires it.
6. Discover actual repository Skills/instructions from the tree: .github/skills/**/SKILL.md and .github/instructions/**. Read relevant Skills in full. Update .github/skills/README.md when inventory changes.
7. Select the first actionable Plan task. If missing, add a stable task ID, priority, scope, acceptance criteria, affected paths, dependencies and validation before implementation.
8. Inspect relevant source, callers, persistence, backup/migration paths and tests before editing.

In the first user-facing report, briefly confirm AGENTS and the relevant Skill were read in this session. Do not paste documents into chat.

## Task execution loop
1. Baseline: run relevant tests before editing when practical; record exact commands/results.
2. Plan: ensure acceptance criteria and validation are explicit in Plan.
3. Implement: make the smallest coherent change satisfying the full scope. Preserve behavior and user data; avoid unrelated refactors.
4. Validate: run targeted/regression tests, static checks and Native Android builds appropriate to changed paths; legacy web regression scripts run only when their frozen reference assets or shared workflows are affected. Inspect failures to root cause and rerun after fixes.
5. Evidence: record PASS/FAIL/SKIPPED honestly, exact commit/head SHA, workflow run IDs and limitations. A skipped/unavailable test is never PASS.
6. Commit: update Plan and affected docs, then create a descriptive atomic commit on a topic branch. Never commit directly to main.
7. Report: immediately send a concise Persian report for each completed user-level task: outcome, commit, tests/CI, PR and limitations.
8. Continue without waiting unless blocked by missing credentials, destructive/irreversible choice or genuine product decision.

### Task sizing and checkpoints
- A task is one independently verifiable deliverable, not one tool call or one edited file.
- Split large work by independently testable outcomes; preserve all acceptance criteria and dependencies.
- Checkpoint before long/high-risk operations and after meaningful completed units. Do not create noisy commits after every read or tiny edit.
- Prefer one coherent commit for a tightly coupled documentation batch; avoid one commit per file when a single atomic commit is possible.
- Keep commits reviewable/revertible; use feat:, fix:, test:, ci:, docs: or refactor: prefixes.
- Batch independent reads and safe tests. Never parallelize conflicting writes or dependent Git ref updates.
- Keep chat compact: no full-file dumps, giant diffs or raw long logs. Store detailed evidence in repository docs or Actions.

## Reporting and documentation cadence
- Report after every completed user-level task; do not report every tiny substep.
- After every three completed tasks, or immediately after a phase completes (whichever comes first), reconcile affected canonical docs before starting another task.
- Review Plan, Master Roadmap, Project Status, Features, Architecture, Build/Test, README language variants, Changelog, release notes, data model, user guide, privacy and affected workflows. Update documents whose claims are affected; record why inspected documents remain unchanged.
- The three-task counter is cumulative across branches/subtasks in the same work stream.
- At phase completion, send a separate phase report with merge/main CI and release evidence.

## Git, PR and CI gates
- Use one short-lived topic branch per task; `main` is the sole canonical integration/release branch. Never push directly to main.
- Do not bulk-delete old branches. Check open PRs and compare/file diffs; squash-merged refs can be ancestry-diverged. Manual cleanup may delete only unprotected branches with `ahead_by == 0` and no open PR; preserve every diverged branch for review.
- Include summary, scope, tests, risks and expected checks in the PR.
- Before merge, verify required checks on the latest exact PR head SHA. Inspect failing job/step/log.
- Merge only when required checks pass and no blocking review remains. After merge, verify merge SHA and main workflows.
- Do not claim tests/build/release/device QA succeeded without direct evidence. Never tie an artifact/checksum to a different source SHA.

## Product safety
- Never place, close, modify or automate MT5 orders/positions; never request broker credentials.
- Never commit secrets, keystores, tokens, passwords or sensitive user data.
- Schema changes require migration, backward-compatibility and backup/restore tests.
- Preserve local-first/offline behavior unless explicitly changed in the approved Plan.
- Validate imported files, external intents/deep links and NotificationListener payloads at Native platform boundaries; there is no WebView bridge/origin in the Android runtime.
- A reminder does not prove an activity was completed.
- Do not claim physical-device QA from source review or emulator-only checks.

## Phase and release gate
A phase is complete only when acceptance criteria are met, required tests and PR checks pass on final head, PR is merged, main CI is verified, affected docs are synchronized and required preview evidence is recorded.
- Preview APKs are unsigned Debug/test builds, never production-signed releases.
- Use 0.<phase>.0-preview.<sequence> and v0.<phase>.0-preview.<sequence>; never overwrite a published tag.
- Publish only from verified main after required checks pass. Record source SHA, run ID, artifact/release URL and SHA-256.
- Signed production release remains a separate controlled workflow using GitHub Actions Secrets.

## Recovery after chat/app interruption
1. Do not assume work continued in the background.
2. Reopen repository and inspect branch heads, PR, latest commits and Actions.
3. Read AGENTS, this Skill and latest Plan handoff again.
4. Resume the first incomplete acceptance criterion from the latest committed checkpoint.
5. Do not repeat completed work; do not trust uncommitted chat-only progress.
6. Update handoff with exact state before ending.

## Definition of done
A task is done only when implementation, relevant validation, Plan status/evidence, affected documentation and commit are complete. A phase is not done until its PR is merged, main is verified and required preview evidence is recorded.

## Verified Skill inventory
The canonical inventory and discovery instructions are in .github/skills/README.md. Never invent a Skill or claim a capability is a repository Skill unless its file exists and has been read.

## Risk-based validation (avoid redundant test load)
Select validation from changed paths, behavior and risk. Documentation-only changes need diff/Markdown/link review, not app builds. Isolated logic uses its focused unit suite; module/UI changes use directly affected checks; storage/schema changes require compatibility and recovery validation; cross-module, high-risk and release changes use the required integration/release gates.
- Start with the narrowest relevant check; expand only when required by scope or evidence.
- Do not rerun unchanged passing checks on the same SHA/environment.
- Avoid repeated full builds/suites, duplicate scanners, parallel heavy builds and blind flaky-test retries.
- After failure, inspect job/step/log, classify root cause, fix it, then run only the proof needed.
- Required PR checks and branch protection are not waived.
- Record command/workflow, exact SHA, run ID and PASS/FAIL/SKIPPED. Skipped is never PASS.


## 2026-12-07 root-cause and parallel-delivery enforcement

Failure handling is evidence-led: capture exact SHA/run/job/step and first causal exception; classify the failure; separate primary cause from cascades; reproduce narrowly; state a falsifiable hypothesis; fix the root cause and add regression protection. Do not silence tests/lint, weaken assertions, hand-edit Room snapshots, randomly change toolchains, blindly clear caches or retry without changing the cause. Infrastructure failures are not code defects. Validate the narrow proof first and required gates on the final exact head; queued/skipped/stale-head checks never count as PASS.

Parallel phases must have disjoint file ownership and explicit dependencies. Parallelize independent inspection only; serialize conflicting edits, commits/ref updates and merges. A single integrator reconciles intended paths onto latest verified main, checks the complete added/modified/deleted path list, preserves unrelated content and runs all required checks on the final combined SHA.
