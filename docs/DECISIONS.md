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
- TRADE-EDIT: persist the original entry/direction/SL baseline on each trade, record closed-trade before/after snapshots in an append-only Room table, and calculate open-trade floating R only from a timestamped user-entered mark.
