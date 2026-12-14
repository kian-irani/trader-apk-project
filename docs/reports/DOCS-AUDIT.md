# Documentation and repository truth audit
Date: 2026-12-15
Current baseline: `main` at `0abd204e9fd38154b93db3ef13a11f761fa229cc`; Android Debug + Room schema and Safe topic branch cleanup both succeeded on this exact SHA (CI run 49410729720; cleanup run 49410729659).
Scope: post-deletion repository state, current docs baseline and remaining owner-only verification.

## Verified state
| Area | Evidence | Result |
|---|---|---|
| Branches | GitHub branch list contains only `main`; cleanup run reports 0 deleted / 1 preserved. | Verified |
| PRs | 419 PR records across all pages; 0 open. #434 is closed, draft, unmerged; its head SHA is retrievable. | Verified |
| C2 recovery | Six C2 tips in BRANCH-REVIEW were fetched directly by SHA; no refs were recreated. | Verified |
| Tags | 116 `archive/*` refs remain; this audit did not create or delete tags. | Verified |
| Dependabot | D15 is recorded in DECISIONS; `.github/dependabot.yml` is absent; REPO-SETTINGS prohibits agent-created bot work and distinguishes the owner decision from live toggle visibility. | File state verified; live GitHub Settings owner-only |
| Room / backup | Source and committed snapshots are Room v15 (snapshots 1..15); full-app backup codec v11 decodes v1..v11. | Verified |
| Room automation | `room-schema-autorecord.yml` is the active main recorder; `room-schema-record.yml` is retired/manual-only. | Verified |
| CI | Android Debug + Room schema and safe cleanup succeeded on the current main SHA. | Green on exact SHA |
| Legacy / Pages | Latest observed Legacy archive regression and Pages deployment runs succeeded on their respective main commits. | Latest observed success |

## Documentation consistency
- D14 single-branch and D15 disabled-Dependabot decisions are present in `docs/DECISIONS.md`; `docs/REPO-SETTINGS.md` records the absent config, no remaining bot refs/open PRs and the integration's live-setting visibility limit.
- Native safety/runtime/quality, documentation policy, local link validation and README showcase consistency passed on the current baseline. The repository-state report link is present in docs/README.md.
- Living technical docs name Room v15 and full-app backup codec v11; legacy decode coverage is v1–v11. Profile-aware codec v12 remains the next implementation slice.

## Canonical evidence
- Full repository evidence, workflow references and exact SHAs: [REPO-STATE-2026-12-15.md](REPO-STATE-2026-12-15.md).
- C2 tip-by-tip recovery methods and PLAN mappings: [BRANCH-REVIEW.md](BRANCH-REVIEW.md).
- Task SHA and exact-CI history: [PROGRESS.md](PROGRESS.md).

## Remaining agent-owned work
- RESCUE-4.2 is verified and closed in PLAN. Next product slice is M3–M4 backup codec v12 and restore compatibility, followed by repository/UI wiring; Trade Edit Slice C follows.
- Other open PLAN groups remain unchanged and must be completed in PLAN order after the explicitly prioritized slices.

## Needs-User
- GitHub branch-protection endpoint returned HTTP 403: `Resource not accessible by integration`; active ruleset/protection state is not verifiable through this integration.
- Live Dependabot alerts/security-update settings are not verifiable from repository file state alone.
- Galaxy A53 physical-device QA remains unperformed.
