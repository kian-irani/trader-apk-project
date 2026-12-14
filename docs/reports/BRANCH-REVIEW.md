# Branch review — 2026-12-14

## Scope and method

- **Comparison baseline:** `main` at `9367e82e37bf230fdcbeb47daf23e51b6cb04b61` (the fixed audit baseline used for all ahead/behind figures in this review).
- **Live inventory observed:** 66 non-main branches; no live `dependabot/*` branch was returned.
- **Progress:** 10 / 66 reviewed; 56 remain.
- **Batch 1 disposition:** C0 0 · C1 1 · C2 0 · C3 0 · C4 9.
- A closed draft PR is not proof of merge. A branch is C1 only when its valuable content is present on main at the same or a later implementation level. C2 work is re-derived as small main commits; no branch is merged wholesale.
- Snapshot JSON and stale Room migrations are never copied. Diverged refs remain preserved until the guarded cleanup workflow can prove deletion safe.

## Batch 1 — branches 1–10

| Branch | Tip SHA | Ahead / behind | Last commit | PR | Class | Decision | Evidence | Result |
|---|---|---:|---|---|---|---|---|---|
| `chore/archive-remaining-branches-20261211` | `70b6d979b24f0d3c111146e6cd9a5d0548cb2ecf` | +6 / -123 | `docs(changelog): include follow-up branch in archive scope` · 2026-12-11 | — | C4 | OBSOLETE | Only CHANGELOG, STATUS and old candidate-manifest edits; its archive-tag / manual archive-list process conflicts with current no-tags policy and guarded cleanup. No unique product files. | Rejected; preserve ref pending safe cleanup. |
| `chore/branch-archive-only-mode` | `72a0c8b47146d7e3f78040c32ebd66701f3c4a28` | +4 / -125 | `docs(governance): defer legacy branch deletion until project end` · 2026-12-11 | — | C4 | OBSOLETE | PLAN, STATUS, Operating Manual and `scripts/branch-cleanup-once.py` implement an old one-time archive/delete model; superseded by main's current fail-closed Safe topic branch cleanup and no manual ref/tag handling. | Rejected; no unique product work. |
| `chore/room-v12-schema-artifact` | `8bc4ddbfdb913d27bf729203900ceac6a6ae0e4d` | +23 / -64 | `chore(database): reconcile generated schema chunk boundaries` · 2026-12-13 | — | C4 | OBSOLETE | Branch RoomStorage is v12 while main is v14; it adds an old schema-12 JSON and old backup changes. `TradingPeriodGoals.kt` and `TradingGoalCalculatorTest.kt` have identical blob SHAs on main, proving that valuable domain/test content is already ported. Never copy schema JSON. | Old Room/backup delta rejected; goal logic already on main. |
| `docs/repo-01-canonical-docs` | `e8ce2b8c01c734fde75968ae320274c8bd78909f` | +1 / -140 | `docs: record canonical documentation consolidation audit` · 2026-12-10 | — | C4 | OBSOLETE | Only CHANGELOG and PLAN differ; branch PLAN and associated delivery notes predate and conflict with current direct-main operating model; no unique implementation. | Superseded by current living docs. |
| `docs/repo-01-manual-consolidation` | `c1091ea92219ad747d5862f1e6d283ced7c8e8e9` | +1 / -140 | `docs: consolidate timezone and UI acceptance rules` · 2026-12-10 | — | C4 | OBSOLETE | Only CHANGELOG, PLAN and Operating Manual differ; branch manual prescribes topic branches, PRs and squash merges, directly conflicting with D13/main-only policy. | Superseded; no unique product files. |
| `docs/repo-01-manual-consolidation-v2` | `6a7b8c333e2464b41eeabb20a320e029ab70878b` | +1 / -138 | `docs: consolidate canonical operating guidance` · 2026-12-10 | — | C4 | OBSOLETE | README pair, skills index, PLAN and Operating Manual are all older than current main; manual still teaches topic branches/PR/squash. | Superseded by current docs. |
| `docs/status-checkpoint-20261214` | `e8d72bc05a15a754ac380abc7b1676dada428b73` | +1 / -52 | `docs(status): checkpoint trade-edit and showcase delivery` · 2026-12-13 | #414 (closed draft, unmerged) | C4 | OBSOLETE | Status-only checkpoint with no source/test delta; live STATUS on main contains the later verified state and current next action. | Historical checkpoint superseded. |
| `feat/account-instrument-metadata-sizing-20261213` | `c76b3ab6c31f6a99e9e988f7ffdd8e727efabecf` | +63 / -60 | `fix(ci): keep Room schema recording workflow manual-only` · 2026-12-13 | #404 (closed draft, unmerged) | C4 | OBSOLETE | Earlier metadata/sizing implementation and Room/backup v15 lineage are superseded by the newer dedicated candidate #434; main baseline remains Room v14 / backup v11. Its hand-created/branch schema snapshots and old migration lineage are not reusable. | Do not port this older implementation; review #434 separately as C2 LAND-PARTIAL. |
| `feat/docs-sync-schema-and-wallet-regressions` | `4746fd75315068846a93f6387e7f31d7f9f9e795` | +9 / -107 | `test(ci): require docs policy tests in fast gate` · 2026-12-12 | — | C4 | OBSOLETE | Delta is docs-sync checker/policy helper, a new policy test suite, workflow and README/build edits; it contains no wallet or app-domain implementation. E2 expressly forbids expanding process validators/tests. | Rejected as process-only side work. |
| `feat/i18n-navigation-resources-20261214` | `1cc4eb163974c99e75c5ddf9a9ee0afcbf34c8de` | +32 / -49 | `docs(status): record runtime locale wiring` · 2026-12-13 | #416 (closed draft, unmerged) | C1 | ALREADY PORTED | File-by-file proof: `AppDestination.kt`, `TraderLayoutDirectionTest.kt`, `scripts/ui_localization_policy.py` and `scripts/validate_ui_localization.py` have identical blob SHAs on main. Main's `Theme.kt` is a later superset (also provides reduce-motion); navigation/resources/tests already exist with later revisions, and the branch's PLAN/STATUS are stale. | Valuable localization logic and tests are on main; no port needed. |

## Candidate PR #434 — reserved C2 decision

- **Head:** `2e3a5e84be14204bc6246bdb5343ca93812e08de`; only open PR at audit time, still draft.
- **PR CI:** run `49254504467`, exact head SHA. Unit/safety tests and Debug APK build passed; Room snapshot validator failed with `missing checked-in schema snapshots for versions: [14]`. The PR's Room v15/backup v12 chain is not merge-ready.
- **Class / decision:** C2 / LAND-PARTIAL. Keep only the PLAN M3-M4 value (confirmed user-entered local account/instrument metadata and fail-closed offline sizing); re-derive on main after the explicitly earlier Trade Edit Slice C, from Room v14 / backup v11, in separate domain, additive v14→v15 migration, backup v11→v12 and wiring slices. Never copy branch snapshot JSON or old migration numbering.
- Leave #434 open until selected value has landed on main or is proven obsolete. After landing, close with the exact comment: `re-derived on main in <SHA>`.

## Next

Review branches 11–20 against the same fixed baseline, verify the newest complete implementations file-by-file, and append the next ten decisions before any candidate manifest is changed.
