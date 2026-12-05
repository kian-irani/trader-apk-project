# AI Development Instructions

This repository is the Life & Trading Assistant project (current app name: Trader Journal), not only a trading journal.

## Source of truth
1. docs/MASTER_ROADMAP.md: full product scope and all phases.
2. docs/PLAN.md: executable checklist and current task status.
3. docs/PROJECT_STATUS.md, docs/FEATURES.md, docs/ARCHITECTURE.md: verified implementation state.
4. Source code and automated tests are authoritative for current behavior.

## Required workflow
- Inspect relevant code and tests before changing anything.
- Work phase-by-phase and task-by-task in a dedicated branch.
- Update checkboxes in docs/PLAN.md only after a task is actually completed and verified.
- Run relevant tests, then broader tests/builds when appropriate; report exact outcomes.
- Preserve existing user data, WebView behavior, JavaScript bridge, alarms, notification listener, MT5 parser, and journal workflows unless a planned migration and tests justify a change.
- Never claim an incomplete or untested feature is complete.
- At the end of each phase, update README, ROADMAP, PROJECT_STATUS, FEATURES and relevant architecture/design docs.
- Use repository screenshots and source inspection for UI audit; do not block implementation waiting for user screenshots or routine confirmations.
- Keep commits focused and pull requests descriptive. Do not push directly to main.

## Safety and privacy
- Do not place, close, or modify MT5 orders.
- Do not request or store broker credentials.
- Do not log secrets or personal trading/health/finance data.
- Reminders do not prove an activity was completed; require user confirmation or reliable evidence.
- Validate imported files and Native bridge inputs.
- Keep local-first/offline behavior unless a separately approved product decision changes it.

## UI quality
- Persian-first, RTL, mobile-first, accessible contrast and touch targets.
- Follow shared design tokens and components.
- Preserve all current functional paths during redesign.
- Verify empty, loading, success, error, disabled and permission-denied states.
