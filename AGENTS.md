# Agent guide

Project: Persian-first, RTL, local-first native Android app built with Kotlin and Compose. Core scope: trading journal, routine/planner, checklists, read-only MT5 logging, health, sport, study and backup. Legacy WebView/JS is reference-only; do not build new product features there.

## Session start
- On `continue`, read only `AGENTS.md` and `docs/STATUS.md`, then resume from **Next step**.
- Verify live `main`, active branch, open PRs and latest relevant Actions before editing.
- Read other docs/source only when required by the active task.

## Autonomy
- Do not ask routine questions. Choose the simpler established option and record consequential decisions in STATUS.
- Owner-only actions (secrets, phone QA, GitHub Admin settings, external downloads) go to Needs-User; continue independent work.
- At most one milestone per session. Never imply work continued after a disconnect.

## Workflow
- One topic branch and one PR per milestone; use coherent commits.
- No docs-only PRs. Do not put commit SHAs or Actions run IDs in operational docs.
- Update `docs/STATUS.md` once at milestone end in the same PR.
- Review imports, nullability, Android APIs, dependency versions and generated artifacts before pushing.
- On CI failure, inspect the failed job/step/log, identify the root cause, make one targeted fix and retry at most twice per error. If logs are unavailable, record Needs-User and continue independent work.
- Test real logic and validate generated files before build tools consume them. Never hand-edit generated Room schema JSON; regenerate it and review the diff.
- No demo-only screens or inert buttons in the main app.

## Hard rules
- No automated trading or broker credentials.
- No `INTERNET` permission; data stays on-device.
- No secrets in code; no force-push.
- Preserve user data; schema changes require reviewed migrations and backup/restore coverage.
- Debug builds must not depend on release-signing secrets.

## Defaults
- Room 2.8.x with KSP 2.3.x, DataStore, ViewModel/StateFlow, coroutines and kotlinx-serialization.
- Manual DI through AppContainer; no Hilt, Retrofit or Firebase.
- Dark theme, edge-to-edge, navy window background, Persian strings in `strings.xml`, vector icons.
- Bundle Vazirmatn only when a redistributable font file is available; otherwise document system-sans fallback.
- Store timestamps in UTC; default display timezone Asia/Tehran; centralize formatting in DateFormatter; isolate symbols/prices as LTR.
- Risk settings remain unset until entered by the user. Risk calculations stay disabled until then; never invent risk values.

## Session end
- Update only `docs/STATUS.md`: completed work, missing items, Needs-User and one exact next step.
- Report to the user in no more than five concise lines.