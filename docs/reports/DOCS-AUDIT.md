# Documentation and repository truth audit

Date: 2026-12-15
Current baseline: `main` at `a7cb685a8ffe715d22f9a8906ea06834941bce6b`; Android Debug + Room schema passed (run 49415323990, job 152101236499) and safe cleanup passed (run 49415324026, job 152101237569).
Scope: verify the post-deletion repository state, synchronize living docs with current sources, and isolate owner-only settings/device checks.

## Verified state

| Area | Current evidence | Result |
|---|---|---|
| Branches | GitHub lists only `main`; safe cleanup preserved 1 and deleted 0. | Verified |
| PRs | 419 records, 0 open; #434 closed/draft/unmerged, head SHA retrievable. | Verified |
| Recovery | All six C2 tips and the #434 head are retrievable by exact SHA; no ref was recreated. | Verified |
| Tags | 116 `archive/*` refs; no tag was created or deleted. | Verified |
| Dependabot | D15 is recorded; `.github/dependabot.yml` returns 404. Live alert/security toggles are not exposed. | File state verified; settings unverified |
| Room / backup | Source Room v15, snapshots 1..15; backup codec v12 retains decode v1..v11. | Verified |
| Automation | `room-schema-autorecord.yml` is active and green; `room-schema-record.yml` is retired/manual-only. | Verified |
| CI | Android Debug + Room schema is green on the exact baseline SHA; docs consistency, fast tests/build and Room snapshot validation passed. | Green on exact SHA |
| Legacy / Pages | Latest observed Legacy archive regression and Pages deployment runs succeeded on their recorded SHAs. | Latest observed success |

## Documentation consistency

- D14/D15 are in DECISIONS and Operating Manual; section 7 contains the task/phase documentation matrix.
- PLAN contains no commit SHAs; M3–M4 backup codec v12/restore compatibility is closed, while repository/UI mapping remains open.
- STATUS has 39 lines, one milestone table and one Next action; it contains no SHAs, run IDs or PR numbers.
- README.md, README.fa.md, FEATURES, STATUS, ARCHITECTURE, BUILD_AND_TEST, MASTER_ROADMAP and METATRADER-LOGGING use Room v15 / backup codec v12 as the source baseline.
- CHANGELOG contains one Unreleased heading and one main-only/D15 line.
- The repository-state and docs-audit links are present in docs/README.md. Old branch/PR wording is limited to explicit main-only prohibitions or historical evidence in reports.

## Next agent-owned work

1. Complete M3–M4 repository/domain mapping and bilingual UI wiring; require valid, active, explicitly confirmed account and instrument profiles, exact symbol/currency matching, and fail-closed sizing until both profiles are complete.
2. Trade Edit Slice C, then O4 and the remaining groups in the order recorded by PLAN.

## Needs-User

- GitHub Settings: ruleset `Allow` (ID `28878097`) is disabled with no rules; branch protection read returned HTTP 403 `Resource not accessible by integration`. Active protection cannot be verified.
- Live Dependabot alerts/security-update settings are not readable from the connected integration.
- Galaxy A53 physical-device QA remains unperformed.
