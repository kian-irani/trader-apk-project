# Documentation and repository truth audit
Date: 2026-12-14
Comparison baseline: main at 9367e82e37bf230fdcbeb47daf23e51b6cb04b61 (fixed for all branch ahead/behind figures). Latest verified main follow-up: 89c8687a0ee2fdacaeef4942a139ec7fc9cafa58; Room v15 snapshot recorder head: fe32726630a429dd5d372ed89b2cec42f7e2f982.
Scope: governance, delivery guidance, Room snapshot automation and current branch-review state.

## Verified baseline

| Area | Evidence | Result |
|---|---|---|
| Delivery model | AGENTS, Operating Manual Revision 4, contribution guides, bilingual README, PLAN and repository settings describe direct-main commits and exact-SHA Fast Gate. | Aligned |
| Room artifacts (historical) | Room schema v14; generated snapshots 1.json through 14.json were committed. Snapshot 14 bot commit: b797d6719e9c9d225b79adf1e60a8146e8528de6. | Historical |
| Room artifacts (current) | Room schema v15; generated snapshots 1.json through 15.json are committed by recorder run 49369072604 at `fe32726630a429dd5d372ed89b2cec42f7e2f982`. Snapshot 15 was generated from the v15 source; no schema JSON was hand-edited. | Recorded; non-bot Fast Gate pending docs correction |
| Room automation | room-schema-autorecord.yml runs for main Room/schema pushes and manual dispatch; former recorder is retired/manual-only; JSON is never hand-edited. | Verified |
| Fast Gate (previous verified baseline) | Run 49364590296: Android Debug + Room schema success on exact SHA 858d9eeb5b562396322c6459be96f373c3017d82; all Native validators, docs consistency, Android tests/build and Room validation passed. | Green |
| M3-M4 domain | Run 49367471731: Android Debug + Room schema success on exact SHA 89c8687a0ee2fdacaeef4942a139ec7fc9cafa58; all tests, Debug APK and unchanged Room schema validation passed. | Green |
| M3-M4 Room migration first attempt | Run 49369072592 on `dcfab34e6a9723f3471f2688eff8f228c7e36afe`: Native validators passed; docs consistency stopped before Gradle because four docs still named Room v14 while source was v15. Recorder run 49369072604 generated and committed snapshot v15 successfully. | Blocked by docs version mismatch; migration tests not run on this SHA |
| M3-M4 docs follow-up attempt | Run 49370365583 on `b4810f52eb1d34e5146eb109c2f61a38d700ea74`: docs validator found STATUS mentioned a future backup v12 while v11 is current, and showcase tests still required Room v14. Gradle did not run. | Blocked by stale docs/test expectation; fixes included in next commit |
| Cleanup | Run 49364590811: Safe topic branch cleanup success after final branch-review commit. | Green |
| Documentation | README pair, build/test, roadmap, feature inventory, architecture, settings/profile, design system, MT5 guide and phase-report template align with main-only delivery. | Updated |
| Changelog | Exactly one ## Unreleased heading; historical descriptions remain and retired process is labeled superseded. | Updated |
| GitHub administration | Ruleset Allow ID 28878097 has enforcement=disabled and rules=[]; branch protection read returned HTTP 403 Resource not accessible by integration. | Needs-User |

## Remaining agent-owned work

- Branch review is 66/66 complete (C1=32, C2=6, C4=28; C0/C3=0); all seven batches and evidence are committed in docs/reports/BRANCH-REVIEW.md. No refs or tags were manually created/deleted.
- Draft PR #434 (head 2e3a5e84be14204bc6246bdb5343ca93812e08de) was inspected; accepted domain/profile and sizing behavior is being re-derived on main from Room v15 / backup v11. Do not copy branch schema JSON.
- Six C2 candidates remain for main-only re-derivation: App Lock UI/lifecycle; N1–N3 insights; Today timeline empty state; encrypted v1 backup restore integration; Trade Edit Slice C; and #434 M3–M4. Keep these refs preserved until each is landed or explicitly obsolete; the remaining C1/C4 decisions are evidenced in BRANCH-REVIEW. RESCUE-4.2 will refresh the cleanup manifest after those C2 dispositions; dependabot refs remain untouched and no tags/manual ref edits are allowed.
- Product/test candidates selected for later PLAN slices: O1 App Lock UI/lifecycle, N1-N3 insights, Today timeline empty state, v1 backup restore integration tests, Trade Edit Slice C, and #434 M3-M4. Routine reminder reconciliation and K3/report metrics are already present in later main code/tests. Trade Edit Slice C remains first product task after rescue.

## Assumptions and owner-only boundaries

- Historical records under docs/archive/, docs/releases/ and excluded docs/adr/* are not active delivery instructions.
- GitHub Settings/ruleset enforcement and physical Galaxy A53 acceptance are owner-only; no device QA or release is inferred from CI.
