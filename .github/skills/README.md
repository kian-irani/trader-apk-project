# Repository Skills and Agent Instructions

This is the discoverability index for repository-local agent guidance. It is not a substitute for reading the relevant Skill.

## Verified Skills
| Skill | Path | Scope | When to read |
|---|---|---|---|
| github-project-phase-delivery | [SKILL.md](github-project-phase-delivery/SKILL.md) | Plan-first implementation, tests, exact-SHA CI, main-only task/phase delivery, docs and session recovery | Every task in this repository |

## Instructions
- Repository-wide rules: [AGENTS.md](../../AGENTS.md)
- Canonical operational reference: [docs/governance/OPERATING_MANUAL.md](../../docs/governance/OPERATING_MANUAL.md)
- Live task board and recovery handoff: [docs/PLAN.md](../../docs/PLAN.md)

## Discovery and maintenance
1. Inspect the actual repository tree under .github/skills/ and .github/instructions/.
2. Treat a Skill as available only when its SKILL.md exists and has been read.
3. Read the relevant Skill in full before executing its domain.
4. Add/update rows when Skills are added, renamed, removed or their scope changes.
5. Do not list GitHub connector tools, general model abilities or external agent frameworks as repository Skills.
6. Skill files are instructions; they do not prove a platform automatically loads or executes them. The agent must explicitly read and follow them.