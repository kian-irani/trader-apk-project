# Phase RESCUE-4.1 — Evidence-backed branch review

Date: 2026-12-14
Status: Complete

## Scope and baseline

Reviewed all 66 non-main branches against the fixed comparison baseline `9367e82e37bf230fdcbeb47daf23e51b6cb04b61`. Each branch received a C0–C4 classification, a decision, and evidence in `docs/reports/BRANCH-REVIEW.md`.

Final disposition: C0=0, C1=32, C2=6, C3=0, C4=28.

## Shipped commits

| Batch | Branches | Commit | Result |
|---|---:|---|---|
| 1/7 | 1–10 | `0bc76bf8caa87c80c239cfe8668a050fc9b15358` | Android Debug + Room schema: success; Safe topic branch cleanup: success |
| 2/7 | 11–20 | `adcb171854eac95cad6c4868fbc64b2ffa3602a9` | Android Debug + Room schema: success; Safe topic branch cleanup: success |
| 3/7 | 21–30 | `45f789953664194b2bea99424ad49ab398374aa7` | Android Debug + Room schema: success; Safe topic branch cleanup: success |
| 4/7 | 31–40 | `dcaa918a0be53312b39a8967f223ebafd8e2a423` | Android Debug + Room schema: success; Safe topic branch cleanup: success |
| 5/7 | 41–50 | `ed19b63337622f44bd875587d2ddcc6676a5a543` | Android Debug + Room schema: success; Safe topic branch cleanup: success |
| 6/7 | 51–60 | `a2d9cb6660ab3868cc873bbb3c56737efb7ff612` | Android Debug + Room schema: success; Safe topic branch cleanup: success |
| 7/7 | 61–66 | `858d9eeb5b562396322c6459be96f373c3017d82` | Android Debug + Room schema: success (run 49364590296); Safe topic branch cleanup: success (run 49364590811) |

The batch 5 documentation reconciliation is recorded in `1577d44f112009c4cb5b27e6cb697e3fcb22ea9f`. Final task-by-task verification is in `docs/reports/PROGRESS.md`.

## Tests and CI proof

For each shipped batch, the exact commit SHA passed the required `Android Debug + Room schema` Fast Gate and the `Safe topic branch cleanup` workflow. Fast Gate covered native safety/runtime/quality validators, docs-sync validation, Android unit/safety tests, Debug APK assembly, generated Room snapshot validation and artifact upload. No Room snapshot was edited by hand.

## Acceptance

- Met: all 66 branches compared against the same fixed baseline; each received a documented disposition and evidence.
- Met: no wholesale branch merge, no manual ref deletion, no new archive tag, and no stale Room schema/migration copied.
- Met: six unique C2 candidates were retained as PLAN work for main-only re-derivation.
- Not in this phase: implementing or closing the six C2 items, refreshing the cleanup candidate manifest, and physical-device acceptance. These remain separate PLAN work.

## Blocked

None for RESCUE-4.1.

## Needs-User

- GitHub Settings/ruleset remains owner-only: the observed `Allow` ruleset has enforcement disabled and no rules; branch-protection read returned HTTP 403 `Resource not accessible by integration`.
- Physical Galaxy A53 QA remains owner-only; no device QA or release is claimed.

## Assumed

- C1 means the valuable behavior or test is already represented by current main code/tests at an equal or later level.
- C4 means the branch is obsolete, superseded or incompatible with the current main-only/no-tags process and has no accepted unique PLAN value.
- C2 branches are preserved as evidence; their code is not merged wholesale and is not copied without re-derivation.

## Next

1. RESCUE-3: inspect draft PR #434 and re-derive only accepted account/instrument metadata and fail-closed sizing work from Room v14 / backup codec v11.
2. RESCUE-4.2: refresh the cleanup candidate manifest after the six C2 candidates are landed or explicitly marked obsolete; retain current Dependabot refs only, and use guarded cleanup exclusively.
