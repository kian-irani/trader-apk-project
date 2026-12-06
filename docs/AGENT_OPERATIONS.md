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
- Choose validation by impact: JS tests/static checks; Android unit tests/Debug APK; PWA validation; CodeQL/actionlint; device QA only on a real device/emulator.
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