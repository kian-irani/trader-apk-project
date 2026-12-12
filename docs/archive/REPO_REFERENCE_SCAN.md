# REPO-01.1 — Reference scan and archive safety map

> Snapshot: 2026-12-10. This is a source/reference audit, not a deletion or archive operation. No file was moved or removed in this task.

## Scope and method

- Enumerated the tracked documentation tree: 53 Markdown files under docs/.
- Searched repository references for candidate duplicate, audit, inventory, status, roadmap, build and operating-instruction documents.
- Checked consumer references in README files, docs indexes, CODEOWNERS, GitHub Actions workflows, Python validators, Skills and governance documents.
- Classified documents by canonical purpose, compatibility role, live consumer and safe next action.

## Canonical documents and compatibility pointers — keep

| Path | Finding | Decision |
|---|---|---|
| docs/STATUS.md | Current verified state and blockers | Keep as the only live status source |
| docs/PROJECT_STATUS.md | Short compatibility pointer to STATUS, MASTER_ROADMAP and PLAN | Keep; not a duplicate state document |
| docs/MASTER_ROADMAP.md | Canonical product roadmap | Keep |
| docs/ROADMAP.md | Short compatibility pointer to MASTER_ROADMAP, PLAN and STATUS | Keep; not a duplicate roadmap |
| docs/PLAN.md | Ordered live task board and acceptance criteria | Keep |
| docs/BUILD_AND_TEST.md | Full CI, security, device-QA and release guide | Keep |
| docs/BUILDING.md | Concise build quickstart linked from README.md and README.fa.md | Keep; complementary, not duplicate |
| docs/FEATURES.md, ARCHITECTURE.md, PRODUCT_SCOPE.md | Product/technical sources of truth | Keep |
| docs/CONTRIBUTING.md and root CONTRIBUTING.md | Persian Native contributor workflow vs English repository entry | Keep; current inventory explicitly treats them as complementary |
| docs/REPO-SETTINGS.md | Owner-only repository settings handoff | Keep; update its stale inventory/branch references in BRANCH-01 |
| docs/README.md | Documentation index | Keep; refresh after archive moves |

## Historical reports — archive candidates after link repair

| Candidate | Existing consumer/reference | Required action before moving |
|---|---|---|
| docs/REPO_MAP.md | scripts/check-docs-sync.py excludes it from PR/SHA corpus; SYNC_REPORT inventories it | BRANCH-01.1: remove inventory coupling; then archive |
| docs/SYNC_REPORT.md | .github/workflows/delete-merged-topic-branch.yml reads it; scripts/check-docs-sync.py excludes it; .github/CODEOWNERS protects it; docs/REPO-SETTINGS.md instructs manual SHA lookup | BRANCH-01.1 must replace the cleanup workflow's SHA ledger and update CODEOWNERS/REPO-SETTINGS before archive |
| docs/BRANCH_AUDIT_2026-12-06.md | docs/governance/OPERATING_MANUAL.md and docs/REPO-SETTINGS.md refer to it for branch deletion decisions | Update both live guides to the current safe-cleanup policy; archive the dated snapshot, never treat its branch rows as current |
| docs/CI_FAILURE_ANALYSIS.md | No active runtime consumer found; appears in repository inventory only | Archive as historical root-cause report |
| docs/AUDIT_UX.md | No active runtime consumer found; appears in repository inventory only | Archive as dated source audit; preserve its no-device-QA caveat |
| docs/QUALITY_AUDIT_2026-12-06.md | No active runtime consumer found; appears in repository inventory only | Archive as dated audit; current source/tests take precedence |
| docs/PROJECT_AUDIT_2026-12-08.md | README.md links to it; inventory reports also list it | Update README link to archived path, then archive |

Do not archive these candidates in this PR. Their link/consumer repairs belong to the subsequent focused REPO-01 / BRANCH-01 tasks.

## Superseded operating instructions — convert to pointers, do not delete blindly

| Path | Live references | Decision |
|---|---|---|
| docs/governance/OPERATING_MANUAL.md | .github/skills/README.md, docs/governance/MASTER_PROJECT_INSTRUCTIONS.md and repository docs | Convert to a short pointer to docs/governance/OPERATING_MANUAL.md; update all references in the same PR |
| docs/governance/MASTER_PROJECT_INSTRUCTIONS.md | docs/governance/OPERATING_MANUAL.md explicitly supersedes its process rules | Convert to a short pointer or archive after confirming product/security rules are preserved in the canonical Manual |
| .github/skills/github-project-phase-delivery/SKILL.md | README.md, docs/CONTRIBUTING.md and Skill discovery surfaces; the Manual names it as superseded | Convert to a short pointer to the Manual; preserve any unique tool-use instructions only if still valid and non-duplicative |
| .github/skills/README.md | Links to AGENT_OPERATIONS as operational reference | Update to the Manual and keep the Skills index |

## Drafts and specialized guides — retain pending owner/product review

- docs/PROFILE-README-SNIPPET.md, docs/DISCUSSIONS.md and docs/issues-drafts.md are drafts; no evidence in this scan proves they are obsolete.
- docs/ADR-CONNECTED-FEATURES-AFTER-RELEASE.md is a Proposed governance artifact; Q–U implementation remains blocked until written owner approval.
- docs/SCREENSHOTS.md, docs/INSTALL.md, docs/USER-GUIDE.md, docs/METATRADER-LOGGING.md, docs/ROUTINE-PLANNER.md and docs/WEB_PWA.md are specialized guides; no consolidation is authorized merely because another document links to them.

## Ordered follow-up

1. REPO-01.2: create/verify docs/archive and move only dated reports after replacing all live links and consumers.
2. REPO-01.3: retain STATUS, MASTER_ROADMAP and BUILD_AND_TEST as canonical; keep compatibility pointers short and avoid duplicate full content.
3. REPO-01.5 / BRANCH-01.1: replace old operating instructions and SYNC_REPORT SHA ledger references before archiving their sources.
4. REPO-01.6: reduce the delivery Skill to a pointer to the canonical Manual.
5. REPO-01.7: prove Legacy web dependency boundaries before any retirement/removal.

## Safety conclusion

The scan found no basis for bulk deletion. Compatibility pointers and complementary quickstarts are intentional. Historical reports can be archived only after the explicit consumer repairs above; branch inventory rows and SHAs must not be copied into living documentation.
