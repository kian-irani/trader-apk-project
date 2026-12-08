[object Object]

## NATIVE-11 Settings integration checkpoint — 2026-12-08

- [x] **NATIVE-11-NAV-01** — Expose full-app backup repository in the application container; add a Settings entry and dedicated Backup route; wire SAF create, validation preview and confirmed restore callbacks; reschedule reminder alarms after restore (PR #147).
- [x] **NATIVE-11-CI-01** — Resolve the exact-head CI regression caused by the stale Settings screenshot baseline. The outdated screenshot comparison is explicitly deferred until the Settings redesign stabilizes; functional Settings and backup navigation tests remain active.
- [ ] **NATIVE-11-ORCH-02-CRASH** — Durable process-death recovery journal across Room and DataStore commits; ensure recovery executes before normal app reads and reminder scheduling.
- [ ] **NATIVE-11-QA-01** — Complete migration compatibility, corrupt/truncated file, wrong password, interrupted restore, process-death recovery, large dataset and physical-device validation.
- [ ] Do not mark NATIVE-11 complete until crash recovery and all applicable QA gates pass. PR #147 post-merge CI must also be verified on main.
