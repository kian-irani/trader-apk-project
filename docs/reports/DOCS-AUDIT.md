# Documentation and repository truth audit
Date: 2026-12-14
Comparison baseline: main at 9367e82e37bf230fdcbeb47daf23e51b6cb04b61 (fixed for all branch ahead/behind figures). Latest verified main follow-up: 858d9eeb5b562396322c6459be96f373c3017d82.
Scope: governance, delivery guidance, Room snapshot automation and current branch-review state.

## Verified baseline

| Area | Evidence | Result |
|---|---|---|
| Delivery model | AGENTS, Operating Manual Revision 4, contribution guides, bilingual README, PLAN and repository settings describe direct-main commits and exact-SHA Fast Gate. | Aligned |
| Room artifacts | Room schema v14; generated snapshots 1.json through 14.json are committed. Snapshot 14 bot commit: b797d6719e9c9d225b79adf1e60a8146e8528de6. | Verified |
| Room automation | room-schema-autorecord.yml runs for main Room/schema pushes and manual dispatch; former recorder is retired/manual-only; JSON is never hand-edited. | Verified |
| Fast Gate | Run 49364590296: Android Debug + Room schema success on exact SHA 858d9eeb5b562396322c6459be96f373c3017d82; all Native validators, docs consistency, Android tests/build and Room validation passed. | Green |
| Cleanup | Run 49364590811: Safe topic branch cleanup success after final branch-review commit. | Green |
| Documentation | README pair, build/test, roadmap, feature inventory, architecture, settings/profile, design system, MT5 guide and phase-report template align with main-only delivery. | Updated |
| Changelog | Exactly one ## Unreleased heading; historical descriptions remain and retired process is labeled superseded. | Updated |
| GitHub administration | Ruleset Allow ID 28878097 has enforcement=disabled and rules=[]; branch protection read returned HTTP 403 Resource not accessible by integration. | Needs-User |

## Remaining agent-owned work

- Branch review is 66/66 complete (C1=32, C2=6, C4=28; C0/C3=0); all seven batches and evidence are committed in docs/reports/BRANCH-REVIEW.md. No refs or tags were manually created/deleted.
- Inspect draft PR #434 (head 2e3a5e84be14204bc6246bdb5343ca93812e08de); re-derive only accepted PLAN work from Room v14 / backup v11. Do not copy branch schema JSON.
- Six C2 candidates remain for main-only re-derivation: App Lock UI/lifecycle; N1–N3 insights; Today timeline empty state; encrypted v1 backup restore integration; Trade Edit Slice C; and #434 M3–M4. Keep these refs preserved until each is landed or explicitly obsolete; the remaining C1/C4 decisions are evidenced in BRANCH-REVIEW. RESCUE-4.2 will refresh the cleanup manifest after those C2 dispositions; dependabot refs remain untouched and no tags/manual ref edits are allowed.
- Product/test candidates selected for later PLAN slices: O1 App Lock UI/lifecycle, N1-N3 insights, Today timeline empty state, v1 backup restore integration tests, Trade Edit Slice C, and #434 M3-M4. Routine reminder reconciliation and K3/report metrics are already present in later main code/tests. Trade Edit Slice C remains first product task after rescue.

## Assumptions and owner-only boundaries

- Historical records under docs/archive/, docs/releases/ and excluded docs/adr/* are not active delivery instructions.
- GitHub Settings/ruleset enforcement and physical Galaxy A53 acceptance are owner-only; no device QA or release is inferred from CI.
