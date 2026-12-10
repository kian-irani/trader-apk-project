# Agent Operations — single operational reference

This document defines the practical workflow shared by repository agents. It complements the repository-wide constraints in AGENTS.md and the delivery recipe in the GitHub Project Delivery Skill.

## Authority and conflict resolution
Apply platform safety/security constraints first, then AGENTS.md, then the relevant Skill, then live task state in docs/PLAN.md. Product documents describe intended behavior; source, tests and current Actions are evidence of actual behavior. If sources conflict, inspect evidence, record the conflict and reconcile affected documents. Never silently choose the convenient instruction.

## Session startup
- Confirm repository, default branch, topic branch and current commit.
- Inspect relevant open PRs, exact head SHAs, changed files, reviews and required checks.
- Inspect current Actions runs/jobs and failure logs; stale-SHA success is not current evidence.
- Read AGENTS, relevant Skill and Plan handoff; inspect other product docs based on task scope.
- Discover actual repository Skills and instruction files. Read relevant Skills in full; maintain the inventory.
- Select the first actionable Plan task. Add missing acceptance criteria before implementation.

## Git branch model — canonical main, ephemeral topic branches
- `main` is the only canonical integration, release and recovery branch. Do not maintain parallel long-lived development branches.
- Each task uses one short-lived topic branch created from the latest verified `main`; use a concise prefix such as `native/`, `fix/`, `docs/` or `ci/`.
- Never commit directly to `main`. Open a focused PR, require the exact-head checks, and use Squash Merge so `main` receives one coherent task commit.
- Delete a topic branch only after its PR is merged. A cleanup workflow may delete only the merged PR's same-repository head branch; never delete `main`, an unmerged branch, or a branch with unique unreviewed work.
- Legacy branches must be audited individually before deletion. Branch names alone, age, or apparent duplication are not proof that their commits are already in `main`. Squash merges may produce ancestry-diverged refs even when much of the content is already present; inspect file diffs and commit intent.
- Manual cleanup in `.github/workflows/delete-merged-topic-branch.yml` deletes only unprotected branches with `ahead_by == 0` and no open same-repository PR. It preserves all diverged branches. Run it manually from `main` only, after reviewing `docs/archive/BRANCH_AUDIT_2026-12-06.md`.
- The 2026-12-06 inventory found 40 non-main refs: 7 behind-only candidates and 33 ancestry-diverged refs. This inventory is a point-in-time snapshot; refresh before cleanup.
- Do not merge Hybrid/WebView PRs #42 or #23 directly; both are closed unmerged. Follow ADR-0001 and selectively port independently verified business logic into Native modules.

## Work unit contract
Each user-level task must have a stable ID/priority, scope and exclusions, objective acceptance criteria, affected paths/dependencies, exact validation, evidence/commit SHA and remaining limitations.
Use TODO, IN_PROGRESS, BLOCKED and DONE consistently. DONE requires all acceptance criteria and validation. If validation cannot run, leave open or BLOCKED and explain why.

## Efficient execution
- A task is a verifiable outcome, not a tool call or file edit.
- Split broad work into deliverables with clear dependencies; never reduce scope.
- Batch independent reads and safe tests. Serialize dependent writes and Git ref updates.
- Prefer one atomic commit for a coherent set of related files instead of one commit per file.
- Checkpoint before long/high-risk work and after each meaningful completed deliverable; avoid noisy checkpoints after every command.
- Keep user-facing reports compact. Put full logs, audit tables and large diffs in GitHub files/Actions.
- Do not paste whole source files or documents into chat unless explicitly requested.
- Continue after checkpointing. Stop only when complete, explicitly asked to stop or genuinely blocked.

## Validation and evidence
- Run baseline tests before changes when practical and relevant tests after changes.
- Choose validation by impact: Native Android unit/Compose tests, lint, Room schema and Debug APK; legacy JavaScript regression only when frozen reference assets/shared workflows are touched; CodeQL/actionlint; physical-device QA only on a real device.
- Record command/workflow, exact SHA, run ID and PASS/FAIL/SKIPPED. Missing runs or runs for another SHA are not PASS.
- For failures, inspect job, step and logs, fix root cause and rerun. Keep task open until required validation passes.
- Never infer runtime behavior from documentation alone.

## Progress reporting
- Immediately after each completed user-level task, send a concise Persian report with outcome, commit SHA, validation, PR state and limitations.
- After three completed tasks or a phase, whichever comes first, synchronize all affected canonical documents before proceeding.
- Phase reports additionally include merge SHA, main CI, preview URL and checksum where applicable.
- No scheduled/background progress is implied. Reports occur only while the agent is actively working.

## Session recovery
The latest committed handoff in docs/PLAN.md is the recovery pointer. It must include branch and exact latest commit SHA; active task and incomplete criteria; PR URL/state/head SHA; changed paths and commits; tests and Actions results with SHA/run IDs; blockers and skipped validations; and one precise next action.
After interruption, inspect live GitHub state first, reread AGENTS/Skill/Plan and resume the first incomplete criterion. Do not assume work continued after disconnect or redo committed work.

## Skill discovery and invocation
- Discover files under .github/skills/**/SKILL.md and .github/instructions/** from the actual repository tree.
- Read the relevant Skill in full before the task. The verified delivery Skill is .github/skills/github-project-phase-delivery/SKILL.md.
- A Skill is operational guidance read by the agent; do not claim a runtime auto-loader exists unless configured and tested.
- Update .github/skills/README.md whenever inventory or invocation guidance changes.

## Release and product safety
Follow detailed release, privacy, MT5 and data-preservation requirements in AGENTS and the delivery Skill. Never expose secrets, automate MT5 orders, lose user data or claim unperformed QA.

## Risk-based validation and test-efficiency policy
The goal is sufficient risk coverage, not maximum test volume. Before each validation command, identify the changed behavior and the risk the command covers.
- Documentation-only edits: inspect diff, Markdown and changed relative links; do not run app tests/builds.
- Isolated logic: run the smallest relevant unit suite and important boundary cases.
- UI or module changes: run the directly affected static/UI/module checks; build only when build inputs or integration paths changed.
- Persistence, schema, backup or restore changes: validate migration compatibility, rollback/recovery and data preservation.
- Permission, alarm or notification changes: validate the affected manifest/API-level behavior and scheduling path.
- Workflow/build/dependency changes: validate the changed workflow/configuration and its directly affected job.
- Broad architecture, release or high-risk changes: run the required integration/release suite once at the appropriate gate.
Do not rerun an unchanged passing test on the same code/environment. Do not repeat full builds or full suites after small unrelated edits. Avoid duplicate scanners, concurrent resource-heavy builds, and retry loops. After a failure, inspect the failed job/step/log, classify code vs environment/infrastructure, fix root cause, then run only the validation needed to prove the fix. Flaky tests must be diagnosed, not blindly retried until green.
This policy does not waive required PR checks or branch protection. Record command/workflow, exact SHA, run ID and PASS/FAIL/SKIPPED. Skipped/unavailable is never PASS. Device QA requires an actual device/emulator execution and must be labelled accurately.

## Repository-wide quality and safety guardrails
- Preserve user changes and inspect the working tree before editing.
- Never commit directly to main; use a topic branch and coherent atomic commits.
- Inspect callers, persistence, backup/restore and migration paths before changing shared behavior.
- Do not introduce unnecessary dependencies, permissions, services, abstractions or broad refactors.
- Keep MT5 integration read-only; never place, modify or close broker orders/positions or request broker credentials.
- Protect secrets and personal data; validate imported files, external intents/deep links and NotificationListener payloads at Native platform boundaries; WebView is not in the Android runtime.
- For data-destructive work, define backup, migration and recovery before implementation.
- Distinguish source inspection, emulator validation and physical-device QA.
- Keep user-facing reports compact; retain detailed logs and evidence in the repository.


## 2026-12-07 failure diagnosis and safe parallel integration

This addendum makes the failure workflow operational and mandatory:

1. Record the exact SHA, workflow/run URL and ID, failed job and step, command, and first causal error before editing.
2. Follow the first causal exception and identify downstream failures; do not treat duplicate red jobs as separate defects without evidence.
3. Classify source logic, test/assertion, Room/schema, Gradle/Workflow configuration, toolchain, dependency, runner/network, permission/secret, timeout, flaky test or screenshot-baseline failure.
4. Reproduce with the narrowest relevant command and compare against a known-good SHA and environment. Write a testable root-cause hypothesis.
5. Apply the smallest durable fix and add a regression test or preventive validator. Never disable a test, weaken an assertion, hand-edit generated Room JSON, hide errors, randomly upgrade dependencies, blindly clear caches or retry without changing the cause.
6. Run the narrow proof, then directly affected checks, then all required PR gates on the final exact head. Re-run only when the relevant code, configuration or environment changes. Queued, skipped and stale-SHA results are not PASS.
7. Classify infrastructure failures separately; keep unproven fixes open/blocked and record evidence.

For parallel delivery, define file/module ownership and dependencies before work starts. Independent reads and lightweight checks may run concurrently; overlapping edits, dependent commits, ref updates and merges must be serialized. Avoid parallel heavy builds. The integration owner starts from latest verified main, reviews every added/modified/deleted path, transplants only intended changes and preserves unrelated files. Do not apply a stale branch tree or stale documentation snapshot wholesale. One final combined SHA must pass required checks before merge; verify main again after merge.
