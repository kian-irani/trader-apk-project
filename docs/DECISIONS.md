# Project decisions

Current implementation state belongs in [STATUS.md](STATUS.md), task progress in [PLAN.md](PLAN.md), and milestone scope in [MASTER_ROADMAP.md](MASTER_ROADMAP.md).

## DEC-2026-12-07-01 — Documentation authority and repository root
- **Context:** Root-level plan, roadmap, reading, APK, policy and workflow-copy files duplicated or contradicted docs under `docs/`.
- **Options:** Keep aliases at root; delete duplicates; or move durable documents into categorized docs paths and keep a minimal root.
- **Decision:** Keep only platform-required build/runtime files, GitHub configuration, bilingual primary README, standard legal/community entry points and the single root `AGENTS.md`. Move planning, policies, guides, release and community documents under `docs/`. Delete the unused `workflow-copy.txt`.
- **Consequence:** `docs/STATUS.md` is the only current status source; `docs/PLAN.md` is the execution plan; `docs/MASTER_ROADMAP.md` is the milestone roadmap.

## DEC-2026-12-07-02 — UX milestone sequencing
- **Context:** The installed Native preview was judged visually weak, and the owner supplied a detailed UX/UI master brief.
- **Decision:** Execute UX-00…UX-07 before NATIVE-10…15. Preserve NATIVE definitions and acceptance criteria. No public Native preview before safety gates, unified backup and consent/privacy requirements pass.
- **Consequence:** Existing NATIVE work remains open/deferred; sequencing does not imply completion.

## DEC-2026-12-07-03 — Android 26 navigation-bar theme compatibility
- **Context:** CI reported `android:windowLightNavigationBar` requires API 27 while minSdk is 26.
- **Decision:** Put this attribute only in API-27-qualified resource overlays; do not suppress Lint or raise minSdk.
- **Consequence:** API 26 retains the base theme and higher APIs receive the navigation-bar appearance override.

## DEC-2026-12-12-01 — Governance reset
- **Decision:** Uploaded AGENTS and Revision 3 Operating Manual are canonical; PLAN is the only ordered execution queue, STATUS is a compact checkpoint, and docs-sync enforces only section 4 rules.
- UI-V2.5 risk steppers: optional limits remain unset until an explicit increment; use 1-trade, 5-minute and 0.5-percentage-point steps, bounded by the existing positive-Int and 0.01–100% validators.

## DEC-2026-12-13-01 — Trade photo processing bounds
- **Decision:** Reject source images larger than 25 MiB before decoding, normalize stored JPEGs at quality 88, and persist only opaque private file names in Room.

## DEC-2026-12-14-01 — Closed-trade edit boundaries
- **Decision:** Closed-trade edits are append-only; symbol, direction and account identity remain immutable, P/L is never recalculated implicitly, legacy initial SL is frozen from the pre-edit SL on the first actual SL change, and floating R requires a timestamped user-entered mark.

## DEC-2026-12-14-02 — Legacy initial stop baseline
- **Decision:** Room migration 13→14 seeds initialStopLoss from the current stored stopLoss only when non-null. This is an approximate historical baseline because prior stop movement history is unavailable; never infer a missing stop.

## DEC-2026-12-14-03 — Incremental UI localization enforcement
- **Context:** The Native UI contains widespread historical Persian literals; enforcing a full-tree zero-literal rule in one commit would block unrelated safe delivery, while a narrow scanner must not be mistaken for full localization completion.
- **Decision:** Move every touched screen's visible copy to paired default-English and Persian Android resources. The Kotlin scanner understands regular/triple-quoted strings, Unicode escapes and comments; CI initially scans only migrated Navigation files and tests resource-key parity. Expand the scoped path list with each completed screen, then remove the scope restriction only after the full UI tree reaches zero Persian/Arabic literals.
- **Consequence:** Navigation is localized first; the persisted app locale must configure both Android resources and layout direction. All other UI copy remains an explicit open task in PLAN until migrated and verified.

## DEC-2026-12-14-04 — O4 adaptive navigation dependency boundary
- **Context:** Material3 Navigation Suite is absent from the pinned classpath; adaptive 1.3.0 requires AGP 9.1 and compileSdk 37 while the app uses AGP 8.13/compileSdk 36.
- **Decision:** Do not upgrade the Android toolchain solely for the adaptive shell. Keep O4 Blocked until a stable NavigationBar/Rail implementation is proven compatible with the current baseline.
- **Consequence:** No incompatible adaptive dependency or failed shell implementation is merged.

## DEC-2026-12-14-05 — Reduced-motion precedence
- **Context:** A persistent local preference must not override Android accessibility settings.
- **Decision:** Local reduceMotion defaults off; Android animator-duration scale zero always forces reduced motion, regardless of the local toggle. Store the preference only in DataStore.
- **Consequence:** Reusable motion components share one policy; system changes are observed while the app is active.


## DEC-2026-12-14-06 — AppNavigation route extraction boundary
- **Decision:** Keep repository Flow collection, lifecycle effects, module gating, and selected-date ownership in `AppNavigation`; pass route screens an immutable typed `AppNavigationState` snapshot and a date-change callback. Register routes in four cohesive groups (onboarding, daily, personal/trading, reports/planner) while preserving every existing destination and navigation option.
- **Consequence:** Route modules own registration and screen wiring only; they do not collect repositories or create parallel navigation state.

## DEC-2026-12-14-07 — Main-only direct delivery
- **Context:** The single-maintainer delivery process must be deterministic, auditable and free from parallel topic histories.
- **Decision (D13):** The agent commits and pushes directly to `main`. No topic branches, backup branches, tags, pull requests or draft pull requests are created. Git history is the backup; every push is verified by the exact-SHA Fast Gate before another commit is pushed.
- **Consequence:** PLAN defines the next task, each logical task is committed on main, and task/phase evidence is recorded under `docs/reports/`.

## DEC-2026-12-15-01 — Post-deletion repository decisions
- **D14 Single branch:** on 2026-12-15 the owner deleted every branch except `main`. No other ref is ever created; old work is recovered only by reading commits by SHA and porting them onto `main` as small commits.
- **D15 Dependency updates:** Dependabot is disabled (no `.github/dependabot.yml`, alerts and security updates off in GitHub settings). Dependency and toolchain changes are explicit PLAN tasks; the agent never touches the dependency-update bot.
## DEC-2026-12-15-02 — Focused Trade Edit Compose coverage in Fast Gate
- **Context:** The extracted Trade Edit dialog content is stateless and independently testable. Waiting for the full Compose/Robolectric suite would delay feedback on this isolated content slice, while moving all UI tests into every main-push build would expand Fast Gate unnecessarily.
- **Decision:** Run only `TradeEditDialogContentTest` as an explicit Compose UI exception in Fast Gate. Keep every other Compose UI test class in Heavy validation. Do not remove, weaken or skip any assertion.
- **Consequence:** Six direct `setContent` tests cover the closed-edit/history content and manual-price/clear content on each main push; host/state tests, remaining UI coverage and screen wiring stay open in PLAN.
## DEC-2026-12-15-03 — Trade Edit dialog host-state routing
- **Context:** The closed-trade editor and open-position manual-mark dialog share a screen host but have mutually exclusive eligibility and must not be visible together.
- **Decision:** Represent the active dialog as one immutable host target. Closed-edit selection accepts only a trade with a close timestamp or exit price; manual-mark selection accepts only an open trade with neither value. Dismissal clears the active target and is idempotent.
- **Consequence:** Eligibility, replacement and dismissal transitions are testable without TradingScreen; the screen wiring remains a separate RESCUE-5.4 task. Manual prices remain user-entered estimates and never invoke broker-side actions.
