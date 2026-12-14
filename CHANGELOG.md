## Unreleased
### Documentation and delivery process
- Room schema v14 snapshots and the main-only KSP recorder are committed; the next non-bot SHA verifies generated schema history.
- Repository guidance documents direct-main delivery, the exact-SHA Fast Gate, and the unverified GitHub ruleset configuration.
### Unreleased — Native navigation, localization, motion, accessibility and screenshot provenance

- Add a source-backed repository truth audit and Revision 4 operating/reporting policy for direct main-only task and phase delivery.
- Clarify local-clone and connector delivery, clean `origin/main` synchronization, required local validators and optional Gradle Fast Gate execution.
- Reconcile PLAN task states with the repository audit and record the legacy archive-tag workflow conflict as a separate no-new-tags safety task.
- Disable legacy archive-tag and one-time ref-writing automation; retain read-only transport retries and the guarded automatic cleanup path.

- Align the root agent contract and Operating Manual with the direct-main delivery model, exact-SHA Fast Gate, three-attempt root-cause policy and per-task documentation close-out.

- Record the current repository rescue inventory and preserve main-push Fast Gate, Legacy archive validation and Workflow lint runs from cancellation; keep Pages on latest-deployment-wins and align the workflow policy validator.

- Reconcile architecture/build guidance, roadmap, feature inventory, bilingual summaries and showcase-validator expectations with the current Room v14 / backup codec v11 Native baseline; record the blocked Trade Edit Compose dialog-host regression without claiming the UI slice merged.

- Audit screenshot provenance, remove legacy WebView PNGs with account-identifying content from current paths, and clarify which Robolectric baselines are active versus stale.

- Split the Wellness Compose implementation into screen entry, workout, hydration/nutrition, and focus files without changing UI behavior or state ownership.
- Split the Life Compose entry, Sleep, Habits and Reminders into focused Kotlin files while preserving Health Connect lifecycle and state ownership.
- Split AppNavigation into a root-owned repository/lifecycle shell, typed navigation state, NavHost graph and four feature route registrars without changing destinations or back-stack behavior.
- Refresh the Today dashboard hierarchy with a truthful completed/total progress summary, vector-icon module cards, paired English/Persian strings, and localized timeline states and accessibility announcements.
- Separate Trading open positions from closed trades, show open/closed counts and per-account/currency realized-R and drawdown-R snapshots, and move Trading history/header/MT5 review copy to paired English/Persian resources.

- Improve shared TalkBack semantics: Settings switches expose their label and toggle state as one control, empty states group their message, and error states announce politely.

- Add a persistent local reduced-motion preference, combine it with Android's animator-duration scale, observe system changes during runtime, and keep list entrance/skeleton behavior static when motion is reduced.

- Replace bottom-navigation text glyphs with Material vector ImageVector icons while preserving route selection and destination labels.
- Move navigation labels, app header, shared back/settings text, Today entry labels and the missing-template message into paired English/Persian Android resources.
- Move 104 Wellness strings covering workout, hydration, nutrition, focus, forms, empty/error/loading states and dialogs into paired English/Persian resources; add an English UI regression test and extend the incremental scanner scope.
- Apply the persisted app locale to the Compose resource configuration as well as layout direction; add Robolectric checks for English/Persian resource resolution and font/window configuration preservation.
- Add an incremental Kotlin UI string-literal scanner, English/Persian resource-key parity checks and policy regression tests to the Native quality gate; scanner scope now covers migrated Navigation and Wellness files, with other UI features added after migration.

### Unreleased — Trade Edit Room and backup persistence

- Add Room 13→14 original-stop/manual-mark fields and append-only edit-history storage; version the full-app backup codec to v11 with v1–v10 restore compatibility.

### Unreleased — Local app-lock foundation

- Add a Keystore-peppered PIN digest, isolated local lock bookkeeping, biometric capability detection and fail-closed lockout/recovery repository tests; full Compose/biometric lifecycle wiring remains open.

### Unreleased — Repository showcase hardening

- Paired bilingual README heading structures and reported blocked/planned milestones without promoting them to implemented features.
- Added the routine-planner diagram to reproducible exports and a byte-for-byte double-render gate.
- Extended documentation link checks to local heading anchors and confirmed dead external URLs.

### Unreleased — Repository showcase refresh

- Corrected the TRADE-EDIT blocker record: the cited source error was stale; the feature was removed during recovery and needs a new vertical-slice implementation.

- Reconciled the bilingual README and source-derived artwork with the merged MT5 exact-match audit/Undo behavior; clarified that vector UI previews are mockups, not device captures.
- Added a local showcase consistency test for README image alt text, SVG inputs and reproducible artwork export mappings.

### Unreleased — MT5 exact-match auto-close and audit

- Persist parsed MT5 ticket identities per trade and preserve structured event details without storing raw notification text.
- Auto-apply only a unique full-volume DEAL close matching the exact MT5 account and source-backed ticket; unsupported, incomplete and ambiguous events remain in Review.
- Record before/after audit snapshots, expose a visible Undo, and refuse Undo when a later edit changed the trade. Add Room 12→13 migration and backup codec v10 with v9 backward restore.

### Unreleased — Smart module management

- Validate module IDs, recover stale DataStore selections, restore prerequisites, report exact dependency changes in Settings/Onboarding and cover all module routes plus saved-state restoration.

### Unreleased — Trade photo attachments

- Add Photo Picker-only trade photos, bounded JPEG normalization, 20-photo cap, app-private storage, cleanup on deletion/restore, and backup exclusion.

### Unreleased

- Integrate TRADE-EDIT B2: add transaction-safe closed-trade revisions, append-only history, no-write NoChange/Rejected paths, offline manual-mark persistence, complete Room/domain mappings and MT5 initial-stop preservation; cover rollback, concurrent revisions, delete cascade, close/Undo and backup restore without changing Room v14 or backup codec v11.
- Localize onboarding and Settings module labels in Persian/English and preserve wizard step and module selections across saved-state recreation.
- Redesign the welcome guide with the shared v2 hero and dependency-aware onboarding module choices; keep setup local, reversible and reduced-motion aware.
- Replace typed max-trades, cooldown and drawdown settings with accessible bounded steppers; preserve unset rules until explicit user selection and expose retryable save state.
- Add a native tap-only trade review bottom sheet to trade detail cards, with explicit save and a fresh setup rule/checklist snapshot only when the user changes setup.
- Add the bilingual cumulative realized-R trend labels and explicit empty-state guidance in Reports.
- Replace Trading's legacy summary with semantic v2 stat tiles, signed P/L/R values, and an honest cumulative realized-R sparkline based only on closed trades with recorded initial risk.
- Split Trading sections, report group components, and dialogs into feature-scoped Compose files while retaining MT5 review/import and local filter/export flows.
- Redesign Today with a session-aware hero, accessible session hours, reduced-motion timeline rows and an honest skeleton loading state; make the shared trade-mistake label helper visible to the review UI.
- Document the v2 component foundation and split the remaining Today, Trading/Reports, trade review, Settings and Welcome/Modules screen work into separately verifiable UI slices.
- Add the v2 offline presentation rules, WCAG AA semantic palette tests, bilingual review/stepper resources, and reusable accessible Compose hero, metric, sparkline, choice, stepper and motion components.
- Retry only transient GitHub transport failures in the legacy branch archive pass; permanent failures remain fail-closed.
- Split onboarding/settings into feature-focused Compose files; validate MT5 consent across package sources and catch missing delegated Compose imports before Gradle.
- Remove unreferenced, incomplete Trading dialog duplicates that broke the Android Kotlin compile; keep the working dialogs in the existing Trading screen until their extraction is complete.
- Add a frozen original v1 backup JSON fixture and Fast Gate coverage proving backward decoding preserves legacy trade, MT5 inbox, reminder and reminder-log records.

### Unreleased — shared Compose states and MT5 close preview

- Add a reusable Loading/Empty/NoData/Error/Disabled/PermissionDenied/Success host across Planner, Checklist, Life, Wellness, combined Reports and the Trading list; show an LTR, read-only MT5 close diff only after the user selects a compatible journal trade. No new persistence, permission, network path or automatic journal write.

### Unreleased — M1/M2 local risk and Prop Firm advisories

- Persist user-entered daily/weekly loss, max-trades, cooldown and initial-balance drawdown thresholds locally; surface advisory states in Settings, Trading and Today. Missing or mixed-currency journal results evaluate as unknown; no Room migration or order action.

### Unreleased — L4/L6 local journal filters, search and export

- Add combined symbol/account/setup/approximate-session/local-date filters, saved DataStore filters, Persian-normalized on-device journal search, and CSV/Markdown export through Android SAF.
- Show a pre-export field review; the default export omits trade IDs, account labels, broker tickets, free-text notes, checklist/psychology data and MT5 notification content. No Room migration or network path.

### Unreleased — L3 professional trading statistics

- Render the complete Saturday-first 7×24 close-time heatmap in the selected IANA time zone, including empty cells, a closed-trade-count legend, and per-cell TalkBack details; color encodes count, never profit/loss.
- Keep approximate London/New York/Tokyo local business windows explicitly labeled, disclose overlap, and show empty states when the period contains only open trades.
- Add DST-gap, overlapping-session and 30-trade sample-threshold regressions; preserve account/currency isolation and omit mixed-currency totals. No Room schema or backup change.

### Unreleased — trade playbook and psychology journal

- Add user-defined, locally stored trade setups with up to 12 editable rules, soft per-trade checklist, setup archiving and per-setup win-rate / average realized-R summaries from closed trades with a valid recorded initial stop only.
- Add optional emotion-before/after ratings, bounded mistake tags and plan-adherence metadata. Legacy and imported MT5 trades retain nullable defaults; incomplete checklist entries never block manual trade saving.
- Add Room migration 9→10 and KSP schema snapshot; upgrade encrypted full-app backup codec to v7 while retaining v6/v5 decode compatibility and preserving setup metadata through backup/restore.

### Unreleased — Jalali calendar and Persian date input

- Add pure Jalali/Gregorian conversion with Nowruz, leap-year, month-length and supported-range tests; canonical stored dates remain Gregorian.
- Add a Saturday-first Jalali Planner date picker and Persian date/time formatting; accept Persian and Arabic-Indic digits in date, time, reminder and manual-finance input while keeping financial display values ASCII/LTR.
- Keep Gregorian date selection for non-Persian locales. No runtime dependency, permission, network access, Room migration or backup-format change.

### Unreleased — backup resilience hardening

- Enforce the same 10,000,000-character limit in backup encoding and decoding so the app cannot emit an encrypted backup that its own bounded decoder rejects.
- Add end-to-end failure-preservation tests for wrong-password, truncated, tampered, malformed and future-version backups; restore a legacy v4 fixture through Room + DataStore; verify Room transaction rollback after an injected SQL failure and retain/retry the recovery journal when cross-store recovery fails.
- Preserve the existing 1,500-trade / 300-reminder encrypted large-dataset round trip and v1/v4/v5 decode fixtures.

### Unreleased — advisory risk, app-lock and Persian search domain cores

- Add pure local daily-loss, max-trades and cooldown evaluation; fail-closed app-lock backoff/PIN policy; and Arabic/Persian text, digit and joiner normalization. UI/store/biometric/search adoption remains open; no network, broker credentials or order operations are added.
### Unreleased — trading report correctness

- Add realized-R maximum drawdown, longest consecutive loss streak, an explicit count of trades with valid stop-based R and per-account/currency symbol + close-weekday breakdown; display a non-predictive small-sample warning for 1–29 scored closed trades per account/currency.
- Replace fixed 24-hour cutoffs with inclusive local-calendar windows using the configured IANA zone, including daylight-saving transitions and exact local-midnight boundaries. No starting balance, percentage drawdown, cross-currency aggregation or missing risk metadata is inferred.

### Unreleased — MT5 domain identity, ledger and review core

- Added pure, deterministic account/ticket matching (server compared only when known on both sides), idempotent partial-close accounting, append-only Initial/Current SL/TP history and a user-approved journal diff/apply boundary. This adds no Room migration and does not change inbox capture or auto-import; persistence remains blocked.

### Unreleased — documentation drift prevention

- Extract deterministic Room/backup version, bilingual milestone-state, offline-first boundary and donation-address parity rules into pure policy helpers; run regression tests in the Fast Gate. Synchronize Room v9 and full-app backup codec v6 across both READMEs, FEATURES, STATUS and BUILD_AND_TEST; keep PR/SHA existence validation in Heavy validation only.
- Complete the NATIVE-14 legacy dependency proof: old root Web/PWA and Android asset-mirror paths are absent; archived source and historical suites remain isolated under `docs/archive/legacy-web/` and are still consumed by the intended build/release/Heavy workflows.

### Unreleased — routine-aware planner and reminder reconciliation

- Apply typed wake/sleep/training/trading-window constraints to plan previews; reconcile stable one-time reminders without overwriting manual, edited, disabled or snoozed reminders; persist snooze and upgrade backup codec with v5 restore compatibility.

### Unreleased — native screen state consistency

- Standardize accessible loading, error and empty-state presentation across Planner, Life, Wellness, Personal, Trading and Reports; distinguish missing Life/Wellness report data from archived history and active focus; expose Backup busy/error states and stable action tags; add RTL/fontScale 1.8 Compose regressions for Personal, Wellness, Reports, Backup and Welcome/Onboarding; reopen the Welcome guide from Settings without resetting setup.

### Unreleased — onboarding and typed routine settings

- Add a resumable three-step setup wizard, profile and wake/sleep/training preferences in DataStore, editable Settings controls, and validation/regression coverage.

### Unreleased — planner template generation

- Add versioned built-in/user templates, deterministic future-only generation, editable conflict preview, atomic apply, protected regeneration, Room v9 migration and Backup codec v5 compatibility tests.

### Unreleased — MT5 Position Modified parser

- Parse before/after SL and TP as domain-only changes with distinct Unspecified, Set(value) and explicit zero-as-Remove states; Room v8 capture rejects Position Modified until the grouped persistence migration can retain those values.

### Unreleased — grouped delivery mode

- Delivery is organized into 500–1500-line feature-group PRs; open groups only in PLAN, disjoint parallel branches, one migration per database group, and at most two CI fix cycles.

### Unreleased — MT5 semantic parser price fields

- Added distinct domain fields for entry, trigger, execution and deal prices. LIMIT maps only to entry price, STOP only to trigger price, and DEAL to deal price; STOP_LIMIT and unknown order types remain unassigned rather than guessed. Execution price stays null until a source marker is supported. Room inbox persistence and import migration remain open; existing consumers still use the legacy raw field until that follow-up lands.

# Changelog

### Unreleased — local market session clocks

- Add London/New York/Tokyo local business-hour clocks with IANA daylight-saving rules, a separate Tehran clock, and broker server time from the persisted offset setting; label default hours as approximate; update every 30 seconds; no network or market data.
### Unreleased — MT5 domain identity, ledger and review core

- Added pure, deterministic account/ticket matching (server compared only when known on both sides), idempotent partial-close accounting, append-only Initial/Current SL/TP history and a user-approved journal diff/apply boundary. This adds no Room migration and does not change inbox capture or auto-import; persistence remains blocked.

### Unreleased — MT5 event ticket identity

- Preserve order and deal tickets as distinct String fields, extract only the explicit `based on order #ticket` relationship, retain leading zeroes and long identifiers, and reject duplicate relationship metadata. Position tickets remain unsupported until Position Modified has an explicit grammar.


### Unreleased — branch archive and project-end cleanup

- A main-push workflow creates annotated `archive/<branch>` tags for preserved branch snapshots without deleting those refs. Seven remaining refs outside the original snapshot and this follow-up branch are included in the archive list; deletion of preserved branches is deferred until project completion.

### Unreleased — MT5 Market order without an execution quote

- Parse `at market` as a MARKET order with a null price; persist it in the reviewed Pending inbox without inventing a quote. Room schema v8 migration preserves prior rows, and full-app backup v4 round-trips nullable inbox prices.


### Unreleased — Archive historical repository inventories

- Moved the obsolete SYNC_REPORT and generated REPO_MAP snapshots under docs/archive; removed stale live SHA-ledger instructions and ownership/docs-sync exclusions. The historical snapshots remain available but are not current branch or CI evidence.


### Unreleased — MT5-01.18 profit numeric and currency compatibility

- Match the Legacy profit grammar for correctly grouped space/comma thousands separators and positive, negative or zero amounts; reject malformed grouping and retain only valid ISO-4217 currency codes.

### Unreleased — strict MT5 notification tail grammar

- Reject unrecognized trailing text and duplicate completion markers while preserving supported DONE/SL/TP/PROFIT fields in either order and the known `based on order #ticket` relationship suffix; no partial-prefix acceptance.

### Unreleased — NATIVE-14 legacy archive retirement

- Relocated the frozen Web/PWA source, old Android asset mirror, three Legacy helper scripts, retired Web/PWA workflow and all 10 Node regression suites to docs/archive/legacy-web/. Rewired manual/release and Heavy workflows to the archived harness, added a path-filtered archive regression workflow, and kept the archived assets excluded from the Native APK.

### Unreleased — NATIVE-14 dependency boundary audit

- Confirmed the Native APK excludes the legacy Web/PWA asset mirror and guards against WebView/JavaScript bridge reintroduction; recorded the remaining explicit Legacy-test dependencies in CI before the archive migration.

### Unreleased — single-source governance

- Archived the superseded Agent Operations and Master Project Instructions documents without losing their original contents; converted the delivery Skill to a pointer and directed the documentation hub to the canonical Operating Manual.

### Unreleased — canonical operating manual coverage

- Consolidated the unique timezone/DST and UI acceptance requirements into the single operating manual; public contribution links now point to that canonical process guide.

### Unreleased — SCOPE-03.4 / SCOPE-03.5 screenshot fixture boundary

- Assert all eight screenshot references map one-to-one to synthetic fixtures, with four currently supported messages requiring complete structured fields and four unsupported Market/Position Modified messages remaining rejected. No raw image payload, account login or real ticket/price is copied into tests.

### Unreleased — SCOPE-03.3 MT5 sequence/replay regression

- Exercise the real consent-gated capture coordinator, inbox repository and Room path with synthetic Order/Deal events delivered sequentially, concurrently, in reverse order and replayed after reconnect; verify stable chronological presentation, Room deduplication, user-review pending state, and no automatic trade creation. Unsupported Position Modified, grouped and malformed messages remain rejected.

### Unreleased — canonical documentation audit

- Verified that PROJECT_STATUS and ROADMAP are short compatibility pointers, while BUILDING is a README-linked quickstart complementary to the full BUILD_AND_TEST guide; retained these non-duplicate entry points and kept the canonical sources singular.


### Unreleased — documentation screenshot organization

- Moved the three legacy UI reference images into `docs/screenshots/` and updated the live Legacy analysis paths; no APK/runtime asset or UI behavior changed.


### Unreleased — MT5-01.4a pending order type parsing

- Parse Limit, Stop and Stop Limit independently from Buy/Sell for numeric pending-order quotes. Market notifications with `at market` and no numeric quote remain unparsed until nullable price semantics are implemented; no zero/fake price is written.

### Unreleased — MT5-01.3 order operation parsing

- Parse Added, Modified, Canceled/Cancelled and Expired order operations into a dedicated enum. Missing or unknown operations remain UNKNOWN/Pending; operation-prefixed DEAL messages are rejected. No Room schema or import behavior changed.

### Unreleased — MT5-01.2 notification normalization

- Normalize Unicode digits, Arabic decimal mark, case, whitespace and continuation lines before parsing; preserve broker symbol prefixes/suffixes and reject ambiguous comma/grouped-event input. The original notification remains transient and is not added to the event model or persistence.

### Unreleased — REPO-01.2 archive pass

- Moved six dated audit/issue-draft reports into docs/archive, preserved their content/history, repaired live README/operations/settings links and added an archive index. SYNC_REPORT and REPO_MAP remain in place until BRANCH-01.1 removes their live workflow/docs-sync/CODEOWNERS consumers.

### Unreleased — WORKFLOW-02 lean CI

- Split ordinary PR validation into the stable Android Debug + Room schema Fast Gate; full UI/Robolectric, lint, Roborazzi, CodeQL, dependency review, docs/GraphQL, links, artwork, legacy and actionlint suites run on preview tags, weekly schedule or manual dispatch.
- Added default-fast Gradle test mode that keeps Room migration, backup/restore, MT5 notification-access consent and domain/parser tests in the PR gate; the complete Compose UI suite remains in Heavy validation.
- Preview and signed/manual release workflows require Heavy gate success on the exact source SHA before publishing or accessing signing secrets.

### Unreleased — Safe branch cleanup regression coverage

- Verified automatic post-merge cleanup against the live repository while preserving protected, open-PR and diverged branches.
- Extracted bounded retry and missing-ref classification into tested policy helpers; added regressions for HTTP 404, 429/5xx, retry exhaustion and non-retryable failures.

### Unreleased — Inventory-free safe branch cleanup

- Removed the cleanup workflow's dependency on `docs/SYNC_REPORT.md` and recorded branch-tip SHA rows. Squash-merge deletion now requires the live branch tip to equal the merged same-repository PR head and the merge commit to be reachable from `main`; protection, open-PR, latest-tip, complete-empty-diff, 404 and transient-failure safeguards remain fail-closed.
- Added policy regression coverage and validator assertions that prevent the inventory dependency from returning.

### Unreleased — One-time branch cleanup preparation

- Added a dry-run-first, fail-closed cleanup script and a one-time snapshot of 109 candidate topic branches. It skips main, protected branches and open-PR heads; checks main/tip stability; deletes fully-contained branches and archives diverged tips as annotated `archive/<branch>` tags before deletion. Actual ref deletion remains an owner-run action because the GitHub connector has no ref-delete operation.


### Unreleased — Legacy MT5 fixture baseline

- Added identity-free Kotlin regression fixtures for legacy Added/Modified/Canceled/Expired order, Deal linked to order, Position Modified, and pending-order grammars. The test records which formats the current Native parser still rejects; no parser behavior or Room schema changed.

### Unreleased — K-U roadmap registration

- Registered granular K–O quality/offline feature work and Q–U post-release governance phases in PLAN, MASTER_ROADMAP and FEATURES; Q–U remain blocked until Native RC, Preview, owner device QA and written approval.
- Recorded the owner-approved P0–P4 scope: safe MT5 parser/matcher, automatic template planner, full Welcome/Onboarding/Settings and UX/QA.
- Added detailed microtasks for WORKFLOW-02, REPO-01, BRANCH-01 and DOC-03 ahead of feature execution.
- Updated the Legacy analysis with the two owner-supplied MT5 notification screenshots; account identifiers are intentionally excluded. Corrected the directly executed Legacy test count to 20 passing assertions.


### Unreleased — Direct Legacy ZIP source verification

- Extracted and reviewed the uploaded archive directly: MT5 listener filtering/queue/dedupe, JavaScript event grammar/state machine, all existing parser assertions, WebView bridge, Tehran alarm scheduling and legacy manifest permissions.
- Recorded the exact gap between Legacy and Native: order operations/types, related tickets, Position Modified old/new SL/TP, explicit zero/removal semantics and deterministic out-of-order replay are not yet implemented in the Native parser/matcher.
- Confirmed that the ZIP contains three application UI screenshots but no raw MT5 notification screenshots; the Legacy test fixture itself states its strings came from real phone notifications with the account number replaced.
- No runtime code, permission, schema or dependency changed in this documentation update. WebView/JavaScript, INTERNET, USE_EXACT_ALARM and external price/news fetch remain excluded from Native.

### Unreleased — Direct legacy ZIP audit and approved Native completion scope

- Extracted and reviewed all relevant ZIP sources: MT5 notification listener/parser/tests, WebView bridge, weekly Tehran alarm scheduler, Manifest, HTML planner and build workflow; archive inventory was reviewed without adding SHA/file bookkeeping to living docs.
- Executed the extracted Legacy Node parser suite; all 19 printed assertions passed. Recorded uncovered risks: profit-based DEAL classification, heuristic close matching without authoritative order-ticket matching, null/zero SL/TP ambiguity, per-batch-only ordering, raw notification persistence and incomplete event history.
- Added granular MT5 parser/matcher/privacy and Planner DST/reminder lifecycle microtasks. Legacy WebView, raw notification storage, INTERNET-dependent quote retrieval and PWA behavior remain excluded from Native.

### Unreleased — Post-PR #252 repository sync

- Merged PR #252 as `af48b4f9b01836dfed975332181516c2d27653b2` on 2026-12-09. Synced STATUS, PLAN, MASTER_ROADMAP, ROADMAP, CHANGELOG and exact branch inventory.
- Exact-head CI, CodeQL (Java/Kotlin and JavaScript/TypeScript), Dependency Review, Documentation Link Check and Artwork export passed for PR #252. Post-merge CI and CodeQL were still running when this entry was prepared.
- Safe cleanup run `48308431941` deleted only the exact squash-merged branches for PR #250 and #251; 73 refs were preserved, including all divergent/unique work.

# Changelog

### Unreleased — Post-PR #251 verification

- Merged PR #251 as `ccca8a0dcfc711b043f7dab3b975bad7939cb6fd` on 2026-12-09. Added Compose/Robolectric regressions for Life Sleep/Habits and Wellness Study/Fitness independence from Planner, plus the no-enabled-module empty state.
- Exact-head Android CI, CodeQL, Dependency Review, Documentation Link Check and Artwork checks passed. Post-merge Android CI `48305625324` and CodeQL `48305625258` both passed on main SHA `ccca8a0dcfc711b043f7dab3b975bad7939cb6fd`.
- Safe cleanup run `48305625353` passed with 0 deleted / 74 preserved because PR #251's exact branch tip was not yet present in the inventory. No unique/diverged branch was deleted.

### Unreleased — Post-PR #249 main verification and branch cleanup

- Merged PR #249 as `9e37465022c5d9fb6cec40833c9892247cf714d3` on 2026-12-09. Post-merge Android CI `48301797829`, CodeQL `48301797881`, Documentation Link Check `48301798080` and Safe topic branch cleanup `48301797768` all passed.
- Cleanup run `48301797768` deleted exactly two topic branches whose recorded tip SHAs matched merged PR #247 and #248; it preserved 73 refs including main and unique/diverged/policy branches. No branch was deleted outside the SHA-gated workflow.

### Unreleased — Phase B/C module dependency correction

- Merged PR #248 as `0059ce155225de7efba2990a7e398fd876798cc4` on 2026-12-09. Removed the unnecessary Planner prerequisite from Sleep, Habits, Fitness, Study and Personal modules while preserving Journal→Trading and Reports→Planner+Trading dependencies. Added regressions for module resolution/disable behavior, Settings/DataStore persistence, Onboarding, and Navigation destinations. Exact-head Android CI, both CodeQL analyses, Dependency Review, documentation links and Artwork all passed. No Room schema, dependency or permission changes.

### Unreleased — Phase A-J audit, branch inventory and cleanup

- Merged PR #247 as `d84c27e7074c4d7198d9fa082c546a18619e0cc6` on 2026-12-09. Added the current phase-by-phase acceptance audit and exact-tip inventory snapshot. Safe cleanup run `48299182537` deleted 16 exactly merged topic branches and preserved 73 unique, diverged, protected or policy branches. The following run `48300532638` safely deleted 0 / preserved 74 because the inventory needed refreshing after PR #248; a new exact-tip snapshot is added in this documentation update.

### Unreleased — Today dashboard module entry-point regression

- Merged PR #246 as 8c2c37b6dde65da0119295b6c4f2fef4e254db84 on 2026-12-09 after all exact-head checks passed. Added a Compose regression proving that enabled Life, Wellness and Personal entry points remain visible and invoke their callbacks when Planner is disabled. Test-only change; no runtime behavior, schema, dependency or permission changes.

### Unreleased — Today dashboard module entry-point regression

- Merged PR #246 as 8c2c37b6dde65da0119295b6c4f2fef4e254db84 on 2026-12-09 after all exact-head checks passed. Added a Compose regression proving that enabled Life, Wellness and Personal entry points remain visible and invoke their callbacks when Planner is disabled. Test-only change; no runtime behavior, schema, dependency or permission changes.

### Unreleased — MT5 close-import regression coverage

- Merged PR #244 as `b8b6656c07a8b77368e2861fe35473abfa1f787f` on 2026-12-09 after all nine exact-head checks passed. Added a Room/Robolectric regression proving that, when two XAUUSD positions are open on the same account, only the explicitly selected position closes and the other remains unchanged; the inbox event becomes REVIEWED only after successful close. No production code, schema, dependency or permission changes.
- Merged PR #242 as `57822fcafa7e8f222178ace32770bdfbcd0c8efd` on 2026-12-09 after all exact-head checks passed. Added regressions proving zero-profit closes are recorded as breakeven/reviewed and out-of-order close events remain pending without closing a trade. No production code, schema, dependency or permission changes.

### Unreleased — Shared accessibility regressions

- Merged PR #242 as `57822fcafa7e8f222178ace32770bdfbcd0c8efd` on 2026-12-09 after all exact-head checks passed: Android unit tests, lint, Debug APK assembly, CodeQL (Java/Kotlin and JavaScript/TypeScript), Documentation Link Check, Dependency Review and Artwork export. Added Room/Robolectric regressions proving zero-profit closes are recorded as breakeven/reviewed and out-of-order close events remain pending without closing a trade. No production code, schema, dependency or permission changes.

- Merged PR #221 (`d45da8339194c632151c4142b7bac553399f95f6`): reconciled README, roadmap, execution plan and status after PRs #219/#220; Phase 0 inventory and current Native acceptance gates remain active.
- Added Phase 0 repository inventory (`docs/SYNC_REPORT.md`), full tracked-file map, SHA-gated branch cleanup, bilingual milestone/status synchronization, wallet-integrity guard and docs-sync CI validation; repaired static-site assets and legacy web icon references.
- Merged PR #223 as `8342b57e420c55077088baf0f1cccffacd81d55b`: completed the 125-branch baseline inventory, refreshed the 333-file repository map, added explicit permissions/concurrency to all 14 workflows, and verified main CI/CodeQL/docs/Web/Pages/cleanup.
- Merged PR #80 as `02ddb492b5944fd80471fd7322352ee1fd568543`, updating `actions/setup-python` from v5 to v7 after all six exact-head checks passed; the follow-up cleanup race is tracked by Issue #225 / PR #226.
- Merged PR #80 as `02ddb492b5944fd80471fd7322352ee1fd568543`: upgraded `actions/setup-python` to v7 across the four affected workflows; exact-head CI, CodeQL, documentation, Web, dependency and artwork checks passed.

- Merged PR #219 (`32938b8938373530016a21cea237380b87365cca`): align the Native MT5 Close candidate list with repository eligibility guards for DEAL events, valid account/price/volume, exact account and symbol, full-volume matching, open-trade state and event chronology.
- Extracted close-candidate eligibility into a deterministic domain policy used by the UI; added policy matrix tests and a Room regression preventing a second close when an exit price exists without a close timestamp.
- Merged PR #220 (`8a32dd9a06e04ba82c5d6ee034f0e5f2d8a89b02`): added TalkBack semantic-announcement and 2.0 system-font-scale regression coverage for shared metric/status components.
- Exact-head and post-merge Android CI/CodeQL passed for both PRs. Physical-device TalkBack/font-scale/MT5 QA remains open; partial-close accounting remains unsupported and such events stay pending. No Room schema change was introduced.


### Unreleased — UX-02.1 Registry-backed module persistence

- Switched `AppSettings` and DataStore defaults to `AppModuleRegistry.defaults`, removing duplicated module-default lists.
- Resolve transitive prerequisites before updating the DataStore module set; reject unknown IDs before any preference mutation so invalid updates cannot partially persist.
- Added repository regression tests for default parity, prerequisite resolution and atomic rejection. Full module-picker UI, dependent visibility and physical-device acceptance remain separate.

### Unreleased — UX-02 registry-driven module picker

- Replaced the three fixed Settings module switches with a searchable category-grouped picker generated from `AppModuleRegistry` metadata.
- Enabling a dependent module activates its prerequisites; disabling a parent removes dependent Navigation routes and sub-tabs while explicitly retaining their saved data.
- Gated Today entry points, bottom navigation, Life tabs and Wellness tabs from the same enabled-module set; a route redirects to Today if its module is disabled while open. Today and Settings remain available so modules can be re-enabled.
- Added Compose/unit regression coverage for dependency activation, dependent route/tab hiding, data-preservation messaging and module-specific search. Exact-head Android CI, Roborazzi and CodeQL remain the acceptance gates.

### Unreleased — UX-01 shared Native spacing tokens

- Replaced repeated 4/8/12/16/20/24/32dp layout gaps and content insets with the existing `TraderSpacing` tokens across Planner, Life, Personal, Wellness, Trading, Dashboard timeline, Onboarding/Settings and Reports Compose screens.
- Preserved the exact dp values and left component geometry, divider/icon sizing and bespoke dimensions unchanged; no feature behavior or stored data was modified.
- Roborazzi pixel-diff and exact-head Android CI are pending PR validation; physical-device visual QA remains separate.

All notable changes are recorded here. Native preview builds are test builds unless a release explicitly documents production signing.

### Unreleased — repository launch presence

- Reworked both README languages with matching product scope, directly visible TRON TRC20 donation information, social links and transfer-safety notes.
- Added original SVG brand assets, architecture/workflow diagrams, feature artwork and source-derived vector UI previews clearly marked as mockups.
- Added a bilingual static landing page, privacy/terms pages and GitHub Pages deployment workflow.
- Added user, install, build, MetaTrader, localization, screenshot and repository-owner guides; plus contribution, privacy, Code of Conduct, store and profile drafts.
- Added tag-triggered Debug preview release automation, SHA256SUMS, canonical documentation link checking and artwork PNG export tooling.
- No Native APK, physical-device screenshot, production signing, Lighthouse score or device QA is claimed by this documentation/site work.

### Unreleased — Native dashboard, planner and checklist (NATIVE-05)
- Replaced Today, Planner and Checklist placeholders with Native Compose screens backed by PlannerRepository and Room v1.
- Added domain scheduling rules for one-off/weekly tasks, start-date boundaries, daily progress and next-action selection.
- Added Planner task create/edit/delete, weekly/date-picker navigation, optional time/duration/priority and recurring schedules.
- Added per-day Checklist states and Compose/Domain tests. Code-head CI run 47685873245 passed Android tests, lint, Debug APK, Room/Native safety, legacy JS regression, workflow consistency and actionlint.
- No schema migration, new runtime dependency, broker operation, physical-device QA or signed release is claimed.

### Unreleased — Native onboarding, settings and permissions (NATIVE-03 merged)
- Added first-run onboarding and persistent Settings backed by DataStore for timezone, locale preference, units, theme, primary symbol, broker UTC offset and enabled modules.
- Added a Permission Center that requests Android notification permission only after explicit user action and refreshes permission state on resume.
- Added Compose UI, domain and DataStore tests. Exact-head PR CI and post-merge main CI/CodeQL passed.
- MT5 journal consent remains a stored preference only; the NotificationListener stays disabled fail-closed until queue safety, retention and service-side consent enforcement are complete.
- No physical-device QA or signed production release is claimed.

### Unreleased — Native data layer foundation (NATIVE-04 complete; merged to main)
- Added initial Kotlin domain models and repository contracts for planner/status, sleep, habits/logs, app settings and trade journal records.
- Added Room v1 entities/DAOs/database factory with cascading foreign keys, plus DataStore Preferences for app configuration.
- Added Robolectric Room persistence, foreign-key/cascade, transaction and repository round-trip tests, plus a Preferences DataStore persistence test. PR #61 and post-merge main CI passed; the generated Room schema v1 snapshot is checked in. Debug APK artifact is available from main CI; device QA and signed release remain pending.

### Unreleased
- Completed a 40-branch inventory: 7 behind-only refs are safe cleanup candidates; 33 ancestry-diverged refs require selective review, not bulk merge/delete. Main branch protection is currently disabled and tracked as GIT-05.
- Merged repository governance and branch audit PR #57 as `5f3acf386899b70026a7c97382febf2996d2d2aa`; PR CI passed (Android `47666751535`, JavaScript `47666751546`, CodeQL `47666751575`), main CI passed (Android `47667015833`, JavaScript `47667015818`, CodeQL `47667015815`), and cleanup run `47667016061` deleted its topic branch. PR #58 merged the handoff as `733e778164645f028b05ae72cda1c05223e707ed`; main CI passed (Android `47667608889`, JavaScript `47667608930`, CodeQL `47667608926`) and cleanup run `47667609021` deleted its topic branch. PR #59 merged post-snapshot cleanup outcomes as `999e66e5153d2c03eff5280814b73293725fa243`; main CI passed (Android `47668856239`, JavaScript `47668856170`, CodeQL `47668856127`) and cleanup run `47668855802` deleted its topic branch. Seven old behind-only branches remain pending manual cleanup; 33 diverged branches are preserved for review.
- Established `main` as the sole canonical integration/release branch; task branches are short-lived, PR-only and Squash Merged. Merged topic branches are auto-deleted; a manual cleanup path will only delete old branches with ahead_by=0 and no open PR. Diverged branches are retained for review.
- Completed NATIVE-02 on main (`629ce6d88a88f34de746b7aad4b7e522da706492`): Gradle Wrapper 8.14.8 with pinned SHA-256, Kotlin/Compose 2.3.0, Compose BOM 2026.06.01, Activity Compose 1.13.0, Navigation 2.9.8, SDK 36, Persian RTL theme, NativeMainActivity, six routes and route unit tests; Android/JS/CodeQL checks passed on the exact SHA.
- Completed NATIVE-01 architecture audit and ADR-0001: Kotlin/Compose target, JDK 17, Gradle 8.14.8, AGP 8.13.0, Kotlin/Compose 2.3.0, Compose 1.11.4 stable line, SDK 36, reuse/rewrite/defer decisions and PR #42/#23 disposition; clarified legacy-vs-Native status in project docs.
- Replaced obsolete APK setup instructions with a verified legacy-preview warning, release checksum and explicit MT5 Notification Listener safety guidance; no Native Preview is published yet.
- Reset product direction to a comprehensive Native Android application; WebView/HTML/JavaScript and Web/PWA are no longer the target architecture and Web/PWA work is deferred.
- Added PHASE 29 and prioritized NATIVE-01..15 tasks for architecture, native foundation, onboarding/settings/permissions, data, life and trading modules, MT5 read-only, backup, analytics, QA and WebView retirement.
- Confirmed there are no active users or operational data; migration/backward compatibility for experimental WebView storage is not required. Existing business logic may be reused only after audit and tests.
- Paused direct integration of Hybrid PRs #42 and #23 pending NATIVE-01 audit.

### Unreleased — Project governance and risk-based testing
- Added the comprehensive project-level instruction charter `MASTER_PROJECT_INSTRUCTIONS.md`.
- Formalized risk-based test selection and anti-over-testing rules in Agent Operations and Build/Test documentation.
- Clarified that targeted validation reduces redundant local work but does not bypass required PR CI or branch protection.
- Verified PR #54 head `62b8ecea2586ae9867c7`: JavaScript Tests `47642887443`, Android Debug `47642887396`, CodeQL `47642887415` — PASS.

## 2026-12-08 — Native Preview workflow and Trading accessibility

- Merged PR #181: immutable unsigned Native Debug preview publisher, exact-main/tag validation, Native safety/quality checks, artifact SHA-256/provenance and release-notes template.
- Merged PR #178: Trading RTL/large-font regression now scrolls the outer container before asserting a lazy item; all exact-head checks and post-merge main CI/CodeQL passed.
- No production-signed release or full-product Preview was published.

## 2026-12-08 — Native documentation and roadmap reconciliation

- Replaced the oversized execution plan and accumulated session handoffs with a compact live task board; historical commits remain available in Git history.
- Reconciled the Master Roadmap around the comprehensive Native Android product. WebView, JavaScript bridge, HTML/PWA feature development are explicitly out of scope.
- Updated the current status with exact main CI evidence, open PR states and the verified Trading accessibility test failure.
- Refreshed architecture, feature inventory, MT5 listener, privacy, install and build/test guidance against current Native source and manifest.
- Added explicit work items for UX acceptance, physical-device MT5/backup QA, release provenance, dependency upgrade review and repository protection.
- No application code or Room schema was changed by this documentation update.

## 2026-12-08 — MT5 reviewed-history retention and Trading reachability

- Added a user-confirmed action to clear reviewed MT5 notification history while preserving pending notifications.
- Fixed the underlying Trading screen reachability defect: the screen now scrolls and the trade list remains lazy within a bounded region.
- Added Compose regression coverage for scrolling to the action, confirming the dialog and verifying the clear callback.
- PR #163 merged as `7361a5e9c14f24d54315ea0191bf44c58f111a1e`; exact-head Android CI, lint, Debug APK, Room schema, CodeQL, dependency review, documentation links, render and JS/workflow regression passed.
- MT5 lifecycle and physical-device validation remain open; no device QA or full-product release is claimed.


## 2026-12-07 — Native trading foundation (NATIVE-09)

### Added
- Integrated NATIVE-09 through PR #75: Native manual trade journal CRUD, persistent trading checklist and R-multiple metrics.

### Validation evidence
- Main CI run 47815404603: success.
- Main CodeQL run 47815404631: success.
## 2026-12-07 — Native fitness, hydration, nutrition and focus (NATIVE-07)
- Completed Native Compose wellness flows for workout plans, workout sessions and exercise sets, hydration entries, optional nutrition entries, and study/focus sessions.
- Added safe confirmation for deleting workout plans, workout sessions/sets, focus sessions, hydration and nutrition records.
- Added hydration and nutrition editing while preserving stable record IDs and original timestamps.
- Kept nutrition energy/macronutrient values nullable and user-entered; no automatic estimates or prescribed targets.
- Room schema v2, v1→v2 migration tests and Wellness Backup codec coverage preserve workout, hydration, nutrition and focus data.
- PR #71 merged; PR #73 exact-head Android/Compose tests, Android lint, Debug APK, Room preflight, privacy guardrails and legacy/workflow checks passed.
- Physical-device QA, workout-specific reminders, expanded study library/Pomodoro and unified app-wide Backup/Restore remain open. No signed production release is claimed.

## Historical repository governance and release notes

- Consolidated agent operating rules into a single operational reference; streamlined the delivery Skill, added a verified Skill index, and documented task-sized commits, evidence-based CI gates and interruption recovery.
- Added RTEP guidance for checkpointed, recoverable long-running repository work; concise chat reporting; and session recovery from committed GitHub state without reducing task scope.


All notable project changes are recorded here. Preview builds are not production-signed releases.

## [0.26.0-preview.1] — 2026-12-05

### Added
- Reusable GitHub Project Phase Delivery skill at `.github/skills/github-project-phase-delivery/SKILL.md`.
- Mandatory Plan-first workflow, per-task commits, next-session handoff and phase release policy.
- Versioned GitHub prerelease workflow for unsigned Android Debug APK previews.
- Gradle support for explicit `APP_VERSION_NAME` and globally unique CI `versionCode` derived from `GITHUB_RUN_ID`.

### Fixed
- Normal pushes no longer run the signed Release workflow or fail due to missing signing secrets.
- Android Debug Build and JavaScript syntax/unit tests run independently of production signing secrets on pull requests.
- Signed Production Release validates secrets and keystore before Gradle.

### Validation
- JavaScript syntax and six Node.js test suites passed.
- Android Debug APK build passed.
- Phase Preview workflow run [47574052781](https://github.com/kian-irani/trader-apk-project/actions/runs/47574052781) passed.
- APK SHA-256: `efccad3c3a1f09213b950e7f4961ab47b8b4d75a27aa7e84633bdc6f8cd627d6`.

### Notes
- This is an unsigned Debug preview for testing only, not a production-signed APK.
- PHASE 26 was subsequently completed; see the `0.26.0-preview.2` entry and `docs/PLAN.md` for final evidence.


## [0.26.0-preview.2] — 2026-12-05

### Added
- Structural HTML/CSS checks for the WebView entry document.
- actionlint validation for all GitHub Actions workflow files.
- CodeQL analysis for Java/Kotlin and JavaScript/TypeScript.
- Explicit manual Gradle build in the CodeQL Java job.

### Validation
- Main JavaScript Tests: run `47575197990` — PASS.
- Main Android Debug Build: run `47575198015` — PASS.
- Main CodeQL Security Analysis: run `47575197979` — PASS.
- Preview release workflow: run `47575354843` — PASS.
- APK SHA-256: `725187d74981ae197fb3a9f5250660ad6d7e169c9a742a2d3477c4ce1d19a169`.

### Notes
- This is an unsigned Debug preview for testing only, not a production-signed APK.
- Dependency Review is unavailable because repository Dependency Graph is not enabled/supported; no third-party runtime dependencies are currently declared in the app module. Reassess dependency scanning before introducing dependencies.
- PHASE 26 is complete; see `docs/PLAN.md` and `docs/releases/phase-26.md` for the final phase record.


## [0.7.0-preview.1] — 2026-12-06

### Added
- Workout catalog, weekly plans, strength/cardio session logging and history.
- Versioned workout storage with validated snapshots, legacy migration and crash recovery.
- Versioned Backup/Restore allowlist for workout exercises, plans, sessions and schema version.
- Legacy backup compatibility that preserves existing workout records.
- Atomic restore journal with rollback and recovery; internal journals are excluded from exports.
- WebView-safe in-app restore confirmation.
- Preview release workflow now runs all ten JavaScript/static suites before APK creation.

### Validation
- PR #39 merged as `d11871ef8f12ff9371f183b0a95b5f8a0d41be68`.
- PR CI: JS `47593048997`, Android Debug `47593048960`, Web PWA `47593048959`, CodeQL `47593048953` — PASS.
- Main CI: JS `47593215591`, Android Debug `47593215567`, Web PWA `47593215623`, CodeQL `47593215581`, Pages Deploy `47593215606` — PASS.
- Preview workflow [47593235668](https://github.com/kian-irani/trader-apk-project/actions/runs/47593235668) — PASS.
- APK SHA-256: `5029627a96de3f4b61719c602486b07c76fa6419c5b1675cad82557be5ae5d1a`.

### Notes
- [GitHub prerelease](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1), artifact ID `15963113462`.
- Unsigned Debug APK for preview/testing only; not a production-signed release.
- Workout reminders and physical-device QA remain open.


## [0.7.0-preview.2] — 2026-12-07 — Native Fitness and Wellness Preview

- Published an unsigned Native Android Debug APK for preview/testing only; not production-signed.
- Included native workout plans/sessions/set history, hydration logs, nutrition meal logs and study/focus sessions, backed by Room v2 and reviewed v1→v2 migration.
- Backup codec coverage includes Wellness records; this release does not include Native MT5 ingestion, trading/risk reports, unified app-wide backup/restore or WebView retirement.
- Exact source commit: `ab14049c2a4ee6d3876e4695b99a947a8aeb5fe9`; release workflow run: [47782662244](https://github.com/kian-irani/trader-apk-project/actions/runs/47782662244).
- Asset: `app-debug.apk` (15,492,233 bytes); SHA-256: `52e33ab771509de463b76cadb2e3ed4695cd0aa33d9c0410a29cdd23ea042185`.
- CI is not physical-device QA. RTL/font scaling, permission lifecycle, notifications, Doze, reboot and install/upgrade still require device verification.

## Historical — Native Android UX prototype (PR #42; closed unmerged)

### Added
- Native Android toolbar and five-destination bottom navigation.
- Native overview screens for Home, Planner, Checklist, Trading and Reports, backed by bounded snapshots.
- Native Planner/Checklist completion controls using the existing WebView persistence path, with rollback on failed writes.
- Native manual journal-entry dialog; no MT5 order or position commands.
- Persian/Arabic digit normalization for numeric input and JUnit parser coverage.

### Validation
- PR #42 HEAD 65f7c59c80316f13ac53263f83bf7a3916e55863.
- JavaScript Tests run 47597263032 — PASS.
- Android Debug run 47597263009 — PASS.
- Web PWA Validation run 47597263035 — PASS.
- CodeQL run 47597263067 — PASS.

### Notes
- PR #42 was closed without merge; its branch is retained only as historical reference and is not a release candidate.
- Detailed CRUD, trade editing/images and some secondary screens remain in WebView.
- Physical-device installation, upgrade and interaction QA are pending; no preview release is claimed.

