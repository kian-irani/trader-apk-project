# Repository synchronization report

Snapshot date: 2026-12-09 (UTC)
Repository: `kian-irani/trader-apk-project`
Default branch: `main`
Main SHA at snapshot: `d45da8339194c632151c4142b7bac553399f95f6`
Inventory source: GitHub REST API, read-only inventory. Branch tip SHAs below are preserved as recoverable identifiers.

## Executive findings
- PR #221 was merged as squash commit `d45da8339194c632151c4142b7bac553399f95f6`; the previous STATUS/PLAN SHA reference (32938b8) is now stale by one commit.
- 125 branches returned across two pages (100 + 25); no branch is deleted by this inventory.
- 11 open pull requests; 11 open issues (excluding pull requests).
- 14 GitHub Actions workflows; 4 tags; 4 releases.
- Main's post-merge CI, CodeQL, documentation link check and safe cleanup were still running at snapshot time; see run table below.
- `docs/SYNC_REPORT.md` and `docs/REPO_MAP.md` did not exist before this inventory.
- All 127 branch rows now have tip SHA, last-commit date, ahead/behind counts and aggregate file diff stats against main at the snapshot. The temporary Phase 0 working branch has since advanced; its final post-merge SHA will be recorded in a later snapshot.

## Branch inventory
| Branch | Tip SHA | PR association / decision |
|---|---|---|
| `chore/disable-dependabot-automation` | `0a62809a0d67155c60f7ba17eebd6de961c38c07` | 2026-12-08T16:38:21Z; diverged, ahead 1/behind 17; 1 files (+0/-12); preserve pending PR/unique-content review |
| `chore/phase0-repository-sync` | `d45da8339194c632151c4142b7bac553399f95f6` | Baseline tip; branch later advanced to `395613ca72262a626d9d5619fe30a369885559de` and merged via PR #223 (`8342b57e`); final SHA recorded in post-merge table; safe to delete via owner UI |
| `chore/safe-main-branch-cleanup-20261208` | `6712f0b84178979473df4436dc3c1b2bee0b091a` | 2026-12-08T11:57:22Z; diverged, ahead 3/behind 38; 2 files (+20/-30); preserve pending PR/unique-content review |
| `ci/phase26-static-security-validation` | `23e54305f2aa4b4fdce3cc1f9c3465c79ba48cca` | 2026-12-05T22:07:15Z; diverged, ahead 25/behind 186; 9 files (+235/-7); preserve pending PR/unique-content review |
| `dashboard/today-summary` | `37f2c8814af9091e60d5cafe7b999149e4fb6994` | 2026-12-05T20:22:11Z; diverged, ahead 9/behind 271; 6 files (+86/-16); preserve pending PR/unique-content review |
| `dependabot/github_actions/actions/dependency-review-action-5` | `deaa00bd46bf1b58e1aff714772e8af5a4db2d62` | 2026-12-07T13:54:18Z; diverged, ahead 1/behind 104; 1 files (+1/-1); preserve pending PR/unique-content review |
| `dependabot/github_actions/actions/github-script-9` | `cbac6a1d9eba06d78fc19fd612dfddbbafbac3ef` | 2026-12-07T13:54:10Z; diverged, ahead 1/behind 104; 1 files (+1/-1); preserve pending PR/unique-content review |
| `dependabot/github_actions/actions/setup-go-7` | `753f642526d37956a4938e98d89b2256802a66bb` | 2026-12-08T11:38:40Z; diverged, ahead 1/behind 40; 2 files (+2/-2); preserve pending PR/unique-content review |
| `dependabot/github_actions/actions/setup-java-6` | `b225716f7ffe3167bfd567fa77e0b75cb70333b0` | 2026-12-08T11:38:33Z; diverged, ahead 1/behind 40; 8 files (+8/-8); preserve pending PR/unique-content review |
| `dependabot/github_actions/actions/setup-node-7` | `9d5a1ef30ccdec68baad79d63868d9eb0a573a53` | 2026-12-08T11:38:36Z; diverged, ahead 1/behind 40; 5 files (+5/-5); preserve pending PR/unique-content review |
| `dependabot/github_actions/actions/setup-python-7` | baseline tip `12aecf2efa248284e02eea455970eae569a2904f`; final PR head `542d8200300a8d635094e32f7ac8c195eb275c50` | PR #80 merged at `02ddb492b5944fd80471fd7322352ee1fd568543`; Dependabot auto-deleted the branch after merge; final head SHA recorded |
| `dependabot/gradle/androidx.navigation-navigation-compose-2.10.2` | `0d66f457f15af29f9828cdc683444c14289d2cd2` | 2026-12-07T13:54:13Z; diverged, ahead 1/behind 104; 1 files (+1/-1); preserve pending PR/unique-content review |
| `dependabot/gradle/com.android.application-9.5.3` | `f4fb5bcde9390331b212fd19f3a2ebf7294ab05b` | 2026-12-07T13:54:51Z; diverged, ahead 1/behind 104; 1 files (+1/-1); preserve pending PR/unique-content review |
| `dependabot/gradle/gradle-wrapper-9.9.3` | `9d934bd181cd0b420ab59a40b79a7f58f1d1b5e8` | 2026-12-07T13:54:37Z; diverged, ahead 1/behind 104; 4 files (+58/-43); preserve pending PR/unique-content review |
| `dependabot/gradle/org.jetbrains.kotlin.android-2.5.0` | `a757a774555d76004afca26c4b71ce760fe262dc` | 2026-12-07T13:56:57Z; diverged, ahead 1/behind 104; 1 files (+1/-1); preserve pending PR/unique-content review |
| `dependabot/gradle/org.robolectric-robolectric-4.18.1` | `194e47a9d57222ac4c17d265249a9908d10e6c3a` | 2026-12-07T16:19:22Z; diverged, ahead 1/behind 99; 1 files (+1/-1); preserve pending PR/unique-content review |
| `docs/live-status-after-186-20261208` | `6e093a94492362cd0f72c446c848283faa629c3d` | 2026-12-08T14:23:22Z; diverged, ahead 5/behind 27; 4 files (+13/-10); preserve pending PR/unique-content review |
| `docs/live-status-reconciliation-2026-12-07` | `e17383ee8861e60e7ac63949c488a3542dfc8f13` | 2026-12-07T18:34:45Z; diverged, ahead 3/behind 90; 3 files (+89/-6); preserve pending PR/unique-content review |
| `docs/live-status-reconciliation-20261208` | `1f1d3ac88c905e3a0a64c32cca5dd66ed767abbb` | 2026-12-08T13:33:04Z; diverged, ahead 7/behind 37; 4 files (+142/-144); preserve pending PR/unique-content review |
| `docs/native14-runtime-and-qa-status` | `64e0913c91758129e78e76943465d46e2385aba2` | 2026-12-08T07:06:34Z; diverged, ahead 15/behind 60; 9 files (+78/-66); preserve pending PR/unique-content review |
| `docs/native-11-backup-navigation-status` | `2cbda3ed037666060947bb31a8d40d852b6f7f25` | 2026-12-08T06:40:55Z; diverged, ahead 16/behind 64; 5 files (+55/-20); preserve pending PR/unique-content review |
| `docs/native-11-recovery-status-main` | `bc883885cac416094cb6f078cd314edcfb4aab7d` | 2026-12-08T06:53:55Z; diverged, ahead 17/behind 63; 7 files (+39/-38); preserve pending PR/unique-content review |
| `docs/native-android-product-reset` | `8c215c4605d7bfe0b9d2bb0c1af485e51918e5c1` | 2026-12-06T14:40:03Z; diverged, ahead 25/behind 126; 14 files (+593/-253); preserve pending PR/unique-content review |
| `docs/native-plan-roadmap-reconciliation-2026-12-08` | `860796e006d293c7f57e42a76e057d15d4b53c49` | 2026-12-08T11:36:16Z; diverged, ahead 61/behind 42; 32 files (+1303/-3313); preserve pending PR/unique-content review |
| `docs/pages-deployment-evidence` | `fdd2a1d2d9d8af50ac579ddaa6bc2e62830c7a5d` | 2026-12-06T00:08:09Z; diverged, ahead 3/behind 133; 3 files (+26/-5); preserve pending PR/unique-content review |
| `docs/phase-07-release-evidence` | `ceea066b1b4e828f7909a7d921719e4ff43a09b3` | 2026-12-06T01:35:35Z; diverged, ahead 1/behind 129; 10 files (+125/-68); preserve pending PR/unique-content review |
| `docs/phase-26-finalize-handoff` | `2f2beb942bb5a4d7509a6a26fc5238d3a9ce32fb` | 2026-12-05T22:18:56Z; diverged, ahead 23/behind 185; 9 files (+186/-79); preserve pending PR/unique-content review |
| `docs/phase-26-preview-release-record` | `3ff5840e906e538400f4a7d76bdf7b82c4787cb3` | 2026-12-05T21:59:20Z; diverged, ahead 8/behind 187; 8 files (+73/-12); preserve pending PR/unique-content review |
| `docs/project-roadmap` | `89e965074e14a728ed55819b5afef73000bd1e57` | 2026-12-05T20:10:52Z; diverged, ahead 20/behind 285; 12 files (+1331/-30); preserve pending PR/unique-content review |
| `docs/reconcile-after-health-connect-idempotency` | `563c5e86a337b22575fe760edb43ed87ffe3a504` | 2026-12-08T16:28:52Z; diverged, ahead 3/behind 18; 3 files (+18/-13); preserve pending PR/unique-content review |
| `docs/reconcile-after-health-connect-merge` | `de7b37bd54c05787958d3f35da7a854934243c27` | 2026-12-08T16:27:54Z; diverged, ahead 4/behind 19; 3 files (+18/-13); preserve pending PR/unique-content review |
| `docs/reconcile-after-health-provenance-merge` | `fff238702d274e3ccaad725a381d62288715baff` | 2026-12-08T17:10:09Z; diverged, ahead 10/behind 16; 3 files (+24/-27); preserve pending PR/unique-content review |
| `docs/reconcile-after-pr209` | `779b9c00a50f527694780611033942d9db5481fe` | 2026-12-08T20:05:33Z; diverged, ahead 5/behind 9; 4 files (+27/-15); preserve pending PR/unique-content review |
| `docs/reconcile-after-pr214` | `72d775d61f700983bedd1c766432eb29f56eaf62` | 2026-12-08T21:31:41Z; diverged, ahead 8/behind 6; 4 files (+59/-28); preserve pending PR/unique-content review |
| `docs/reconcile-after-pr216` | `fe247926a01afc16a3793b4683046e9816dc2e87` | 2026-12-08T21:56:13Z; diverged, ahead 6/behind 4; 4 files (+41/-26); preserve pending PR/unique-content review |
| `docs/reconcile-main-after-pr193` | `2687b0c236e627b0be6a04dc2575819efac07521` | 2026-12-08T15:12:15Z; diverged, ahead 8/behind 21; 3 files (+36/-23); preserve pending PR/unique-content review |
| `docs/reconcile-main-after-pr204` | `4a647c4f9b3bd72d170395772c4e3ffdfb470078` | 2026-12-08T17:26:19Z; diverged, ahead 5/behind 14; 3 files (+33/-33); preserve pending PR/unique-content review |
| `docs/reconcile-main-after-pr206` | `4ac6cc791917f55db7ddab3c858a85d9a02c4b52` | 2026-12-08T17:54:44Z; diverged, ahead 8/behind 12; 3 files (+40/-29); preserve pending PR/unique-content review |
| `docs/reconcile-main-after-pr207` | `1bff3f1322c80e9fe4e7ed3a8bac51f10e1b7537` | 2026-12-08T18:45:06Z; diverged, ahead 9/behind 11; 3 files (+26/-24); preserve pending PR/unique-content review |
| `docs/reconcile-main-after-pr209` | `040016a0e2dc8a04cfcd002ad0f9536f8d0a0e4d` | 2026-12-08T19:05:55Z; diverged, ahead 3/behind 9; 3 files (+20/-18); preserve pending PR/unique-content review |
| `docs/reconcile-native-status-dec09` | `08387e1859a7549e5a7425eb9ef99ee7c4e5e3cb` | 2026-12-09T00:41:49Z; diverged, ahead 64/behind 3; 6 files (+41/-14); preserve pending PR/unique-content review |
| `docs/reconcile-pr191-pr193-ci` | `7283831c78d1c417e8d6b2dbd859e1510d384b78` | 2026-12-08T15:03:18Z; diverged, ahead 7/behind 22; 3 files (+33/-22); preserve pending PR/unique-content review |
| `docs/reconcile-pr195-main-a392d6a` | `86d0d1dd0776cd41e9a89faf04ff47c53b990fc8` | 2026-12-08T16:19:43Z; diverged, ahead 3/behind 20; 3 files (+15/-12); preserve pending PR/unique-content review |
| `docs/repository-presentation-refresh` | `f9448ecf38dbef0f04a2b9217ecd646784aebfb5` | 2026-12-07T12:31:43Z; diverged, ahead 21/behind 105; 13 files (+571/-321); preserve pending PR/unique-content review |
| `docs/resilient-session-execution-2026-12-06` | `60eb3a98485a21fd787468861fdcdb41b16ad7ac` | 2026-12-06T11:40:10Z; diverged, ahead 32/behind 127; 13 files (+596/-122); preserve pending PR/unique-content review |
| `docs/status-after-pr205` | `62b5249ed1d5b2f0a2c5b778236b67078ba92a03` | 2026-12-08T17:40:14Z; diverged, ahead 1/behind 13; 1 files (+7/-7); preserve pending PR/unique-content review |
| `docs/2026-12-06-native-ux-status-sync` | `350d1ed2d9720fbcd894619e094bb1cb6503c6bf` | 2026-12-06T08:12:12Z; diverged, ahead 11/behind 128; 9 files (+132/-1); preserve pending PR/unique-content review |
| `docs/2026-12-08-integrate-ux-pr170-171` | `7a2530217a056c81c8cf7bdb7ffe015c585392f6` | 2026-12-08T09:22:23Z; diverged, ahead 7/behind 50; 6 files (+70/-31); preserve pending PR/unique-content review |
| `docs-native14-qa-current` | `58419d07dbdc649c9622557f356451dba95bb8c4` | 2026-12-08T07:11:07Z; diverged, ahead 13/behind 59; 9 files (+74/-62); preserve pending PR/unique-content review |
| `docs-native14-qa-v2` | `2abd8459b9b23e076370d5ece538c9f9afbe4f99` | 2026-12-08T07:15:05Z; diverged, ahead 6/behind 58; 6 files (+48/-39); preserve pending PR/unique-content review |
| `feat/android-native-ux-redesign` | `c4b1f4c948af696a3953b037a52c44f358526cc4` | 2026-12-06T01:49:57Z; diverged, ahead 191/behind 128; 29 files (+3338/-97); preserve pending PR/unique-content review |
| `feat/github-agent-skill-and-phase-releases` | `39ee5933a5c66dd5c09d55d66295f878bf4b877c` | 2026-12-05T21:55:03Z; diverged, ahead 19/behind 188; 11 files (+338/-28); preserve pending PR/unique-content review |
| `feat/native-05-dashboard-planner-checklist` | `8d8bc978232e3dfd89feeefc4c05b4db5204fd8b` | 2026-12-06T18:30:48Z; diverged, ahead 13/behind 115; 7 files (+293/-21); preserve pending PR/unique-content review |
| `feat/native-10-clear-reviewed-history` | `86ffda3dd8b6d883c465788d8cf369df1991a27d` | 2026-12-08T07:19:15Z; diverged, ahead 11/behind 61; 6 files (+114/-1); preserve pending PR/unique-content review |
| `feat/native-10-mt5-inbox` | `5edeca8e4df5f39696648fe4c474c417e6232273` | 2026-12-07T14:38:02Z; diverged, ahead 20/behind 103; 17 files (+810/-6); preserve pending PR/unique-content review |
| `feat/native-10-mt5-inbox-foundation` | `f7bbd45cff91b52ecfd222120eb0c57057ca04b0` | 2026-12-07T17:38:44Z; diverged, ahead 24/behind 93; 15 files (+2813/-16); preserve pending PR/unique-content review |
| `feat/native-11-backup-crypto` | `2799e10580e1a407f709b302d75119ed6778633a` | 2026-12-07T18:12:16Z; diverged, ahead 34/behind 92; 19 files (+2956/-163); preserve pending PR/unique-content review |
| `feat/native-11-crash-recovery` | `770f143de91026d041d7a5e9da2553c3d8f753b1` | 2026-12-08T06:38:47Z; diverged, ahead 28/behind 65; 15 files (+307/-37); preserve pending PR/unique-content review |
| `feat/native-11-crash-recovery-journal` | `e107b8f819e51f70af074c2e315395dbde55ad4f` | 2026-12-08T06:45:08Z; diverged, ahead 10/behind 64; 6 files (+347/-14); preserve pending PR/unique-content review |
| `feat/native-12-3-trade-account-currency` | `dcc36284089def7216a087ad8399e40337287647` | 2026-12-08T08:31:55Z; diverged, ahead 40/behind 55; 18 files (+473/-93); preserve pending PR/unique-content review |
| `feat/native-12-trade-analytics` | `1baba6f1a4dc747b9a848527e288075e01e02304` | 2026-12-07T18:09:44Z; diverged, ahead 7/behind 92; 5 files (+182/-147); preserve pending PR/unique-content review |
| `feat/native-14-retire-webview-runtime` | `3b25a4e303f69ad6e9d93596c9e8614de9fe58f5` | 2026-12-08T06:54:08Z; diverged, ahead 12/behind 63; 11 files (+80/-409); preserve pending PR/unique-content review |
| `feat/native-health-connect-sleep-reader` | `b3ac0e8b6321dda9d5979ec6cc53bfb426ae11e2` | 2026-12-08T16:16:47Z; diverged, ahead 9/behind 21; 3 files (+284/-15); preserve pending PR/unique-content review |
| `feat/native-ux-finalization` | `dedd408e2b0729a8bf6ee27217f6294cafa9334e` | 2026-12-06T13:36:12Z; diverged, ahead 341/behind 126; 66 files (+7277/-378); preserve pending PR/unique-content review |
| `feat/phase07-backup-restore` | `4f6c6566549b330ee705eed47351bda09db33745` | 2026-12-06T00:21:51Z; diverged, ahead 24/behind 132; 15 files (+344/-146); preserve pending PR/unique-content review |
| `feat/phase07-workout-backup-restore` | `67511852c05004a6bcff5c7b61e1c104f7273384` | 2026-12-06T01:25:52Z; diverged, ahead 36/behind 130; 14 files (+486/-62); preserve pending PR/unique-content review |
| `feat/phase07-workout-storage` | `67d91524e9f1db15eadec1b231953f1cf4340c86` | 2026-12-05T22:52:59Z; diverged, ahead 6/behind 135; 5 files (+133/-13); preserve pending PR/unique-content review |
| `feat/phase07-workout-storage-integration` | `ac9f68df1e552e46078fc72e78559b2b25a0ce04` | 2026-12-06T00:27:48Z; diverged, ahead 29/behind 132; 17 files (+402/-161); preserve pending PR/unique-content review |
| `feat/phase07-workouts-ui-integration` | `a0b6cce5554c3297b5db913e4b0665f8e6bd1092` | 2026-12-05T22:20:12Z; diverged, ahead 4/behind 184; 3 files (+20/-4); preserve pending PR/unique-content review |
| `feat/product-identity-web-github-ops` | `2dbd12166e2af4529657452e5893100b2edac9ea` | 2026-12-05T23:09:28Z; diverged, ahead 18/behind 135; 31 files (+2616/-103); preserve pending PR/unique-content review |
| `feat/ux-01-semantic-amoled-consolidated` | `0b6ced646dd633534bfb485a005d71dc8d28a5e0` | 2026-12-07T17:18:57Z; diverged, ahead 18/behind 93; 15 files (+218/-48); preserve pending PR/unique-content review |
| `feat/ux-01-semantic-theme-foundation` | `35d8d81476ecda424fbc0d69c8375ec959e4a13a` | 2026-12-07T16:44:01Z; diverged, ahead 5/behind 96; 4 files (+166/-36); preserve pending PR/unique-content review |
| `feat/ux-04-dashboard-bento` | `47d0d23cdbdcb6d9590ad6e0e9936751bcd2590f` | 2026-12-07T18:09:36Z; diverged, ahead 9/behind 92; 6 files (+84/-155); preserve pending PR/unique-content review |
| `feat/ux-05-trade-entry-polish` | `9d681b2b9796c32f9e2f03acf1c1f19c66de503e` | 2026-12-07T18:09:28Z; diverged, ahead 9/behind 92; 7 files (+82/-159); preserve pending PR/unique-content review |
| `feat/ux-06-daily-timeline` | `138c42ba5d192c0884f46b2aa0000942b0fcc794` | 2026-12-07T17:45:52Z; diverged, ahead 13/behind 93; 6 files (+300/-18); preserve pending PR/unique-content review |
| `feat/ux-07-accessibility-semantics` | `0342b7114a2356bd6584adf1c89eb9d95b6a7707` | 2026-12-07T18:10:40Z; diverged, ahead 25/behind 92; 8 files (+337/-165); preserve pending PR/unique-content review |
| `fix/github-pages-deploy-bootstrap` | `a41e97926a52e76582e23463f834ca9967c8d827` | 2026-12-06T00:02:35Z; diverged, ahead 2/behind 134; 2 files (+12/-2); preserve pending PR/unique-content review |
| `fix/health-connect-import-idempotency` | `fd850a51967e155554093bef98ba233fad4870d3` | 2026-12-08T16:24:19Z; diverged, ahead 6/behind 19; 6 files (+52/-10); preserve pending PR/unique-content review |
| `fix/mt5-close-candidate-eligibility` | `a0ff38ac88bc0585f98163ca80377654e91765a9` | 2026-12-09T00:33:24Z; diverged, ahead 17/behind 3; 5 files (+145/-10); preserve pending PR/unique-content review |
| `fix/mt5-close-candidate-filter` | `8e75970ac3d72666def1b48925b573d6c2869553` | 2026-12-08T22:18:55Z; diverged, ahead 8/behind 3; 4 files (+118/-9); preserve pending PR/unique-content review |
| `fix/mt5-close-confirmation-context` | `b8f1c4ad1e091ca6cc6b96f0b0ad1bf72ee39b73` | 2026-12-08T20:24:05Z; diverged, ahead 1/behind 7; 1 files (+16/-4); preserve pending PR/unique-content review |
| `fix/mt5-order-actions-ui` | `ce2f3fbfc9dea7361b414ff653437980eeb7e8d8` | 2026-12-08T21:35:41Z; diverged, ahead 10/behind 6; 6 files (+107/-30); preserve pending PR/unique-content review |
| `fix/mt5-order-actions-ui-main` | `93d6cf6db98b7da5f0b7e6a06261146a8a5fe38a` | 2026-12-08T21:41:00Z; diverged, ahead 3/behind 5; 2 files (+48/-2); preserve pending PR/unique-content review |
| `fix/mt5-persistent-dedupe-2026-12-06` | `bc49271db8e0ee6ef1b98c7729f18c6c256116f3` | 2026-12-06T11:58:18Z; diverged, ahead 225/behind 127; 51 files (+5727/-242); preserve pending PR/unique-content review |
| `fix/mt5-reject-order-as-close` | `98308d4edfa3ff6688f19dd4f69d0ae970080904` | 2026-12-08T19:01:56Z; diverged, ahead 4/behind 10; 2 files (+58/-4); preserve pending PR/unique-content review |
| `fix/mt5-require-deal-for-open-import` | `301a62d906ecf4e9298023dd96acf299d80b5ad3` | 2026-12-08T20:06:22Z; diverged, ahead 2/behind 9; 2 files (+18/-0); preserve pending PR/unique-content review |
| `fix/native-mt5-queue-capacity-20261208` | `58f4ac7111e9bdee25feb59c58a74200cfb71c16` | 2026-12-08T14:03:10Z; diverged, ahead 25/behind 36; 15 files (+430/-65); preserve pending PR/unique-content review |
| `fix/pages-first-time-setup` | `95f5d5a809e5cba5c3fbc7fb1b6eb67f5a300eb9` | 2026-12-05T23:15:30Z; diverged, ahead 3/behind 134; 3 files (+30/-2); preserve pending PR/unique-content review |
| `fix/room-schema-snapshot-gate` | `595a28778fdc32a304fe3d0159ad7214044d9fb8` | 2026-12-07T17:29:12Z; diverged, ahead 12/behind 93; 8 files (+1215/-10); preserve pending PR/unique-content review |
| `fix/ux01-amoled-baseline` | `454d00b4cbbb4b2e874e8a718a04c024105b4d2d` | 2026-12-07T17:15:15Z; diverged, ahead 14/behind 93; 13 files (+218/-48); preserve pending PR/unique-content review |
| `fix/ux-07-locale-layout-direction` | `5b1eff86dbfe73eae00bb3a46cab60efd0e1cf87` | 2026-12-08T14:54:35Z; diverged, ahead 3/behind 23; 3 files (+44/-2); preserve pending PR/unique-content review |
| `fix/web-nav-duplicate-labels` | `031b1a1faf2471a192e0ed2ad53695e27a08fbf6` | 2026-12-06T01:15:42Z; diverged, ahead 9/behind 131; 7 files (+42/-8); preserve pending PR/unique-content review |
| `habits/habit-tracker` | `3e257a6e46920d1b85cfc8d74696585ebb1f0d3e` | 2026-12-05T20:57:17Z; diverged, ahead 26/behind 232; 8 files (+318/-17); preserve pending PR/unique-content review |
| `main` | `d45da8339194c632151c4142b7bac553399f95f6` | Baseline main tip; advanced by merged PR #223 to `8342b57e420c55077088baf0f1cccffacd81d55b`; protected canonical branch, never delete |
| `maintenance/branch-hygiene-automation` | `e0e4cbfa131b218d9de8ee07ea253e64d81c3cc6` | Diverged, ahead 11/behind 116; 4 files (+39/-46); unique cleanup behavior verified superseded by PR #184/current main; safe to delete via owner UI after SHA record |
| `native/native-08-tasks-events-finance` | `eaf906cc4452ec27ea841c01ad805d181d978775` | 2026-12-07T08:23:31Z; diverged, ahead 20/behind 108; 13 files (+623/-7); preserve pending PR/unique-content review |
| `native-10/review-edit-inbox-events` | `ddaa92bbcd47dfdf79a7e26a8d037e996a04283e` | 2026-12-07T19:59:19Z; diverged, ahead 5/behind 87; 4 files (+181/-4); preserve pending PR/unique-content review |
| `native-10/review-edit-inbox-events-main` | `68d4b2d59836c94fe30a4bf83ed7036fb66a2470` | 2026-12-07T20:05:18Z; diverged, ahead 9/behind 86; 5 files (+209/-9); preserve pending PR/unique-content review |
| `native-10/review-edit-inbox-events-main-v3` | `e4eaa6f75cc49040ae1123fca8cd509d45670b35` | 2026-12-07T20:08:44Z; diverged, ahead 11/behind 87; 6 files (+216/-13); preserve pending review |
| `native-10/review-edit-inbox-events-v2` | `f33e03ba54352f38e3fdebd2a13f41ae4db2bdec` | 2026-12-07T20:01:18Z; diverged, ahead 5/behind 88; 4 files (+174/-5); preserve pending review |
| `planner/one-day-reschedule` | `10e856bdb9ec48c2dce8ec38b47c2dd571d1e355` | 2026-12-05T20:39:40Z; diverged, ahead 30/behind 249; 8 files (+158/-26); preserve pending review |
| `planner/status-weekly-view` | `77a7d220e0be27c04394efd2f5d6a0c16f4fba29` | 2026-12-05T20:32:28Z; diverged, ahead 12/behind 250; 7 files (+56/-10); preserve pending review |
| `planner/structured-tasks` | `5f0fc03426e80ecc30d1a001d674b07b754182ac` | 2026-12-05T20:28:01Z; diverged, ahead 11/behind 253; 8 files (+200/-18); preserve pending PR/unique-content review |
| `planner/task-categories` | `744b8e3bd7ce45efa68789f20bab1b902cc1abbb` | 2026-12-05T20:30:11Z; diverged, ahead 7/behind 249; 6 files (+28/-13); preserve pending PR/unique-content review |
| `release/phase-7-v0.7.0-preview.1` | `17cca69c636b45499ab3fef734983c3ae01c829a` | 2026-12-06T01:29:20Z; diverged, ahead 1/behind 129; 1 files (+6/-0); preserve pending PR/unique-content review |
| `release/phase-26-v0.26.0-preview.1` | `baf182ae0cab72599a6eb9f51c8cd50a9446edc8` | 2026-12-05T21:57:06Z; diverged, ahead 1/behind 187; 1 files (+7/-0); preserve pending PR/unique-content review |
| `sleep/sleep-tracking` | `1b867436e9dabaa2438a6460613379298a8e9c16` | 2026-12-05T20:47:25Z; diverged, ahead 24/behind 240; 7 files (+217/-20); preserve pending PR/unique-content review |
| `test/mt5-reconnect-replay-long-interval` | `f755ef784928d9bd8f73b922142192c65d369d40` | 2026-12-08T17:17:27Z; diverged, ahead 2/behind 15; 4 files (+29/-26); preserve pending PR/unique-content review |
| `test/native-10-mt5-review-validation` | `d89a1cc19898bea0b4cbb2a994dfdc0aa799c898` | 2026-12-08T14:54:47Z; diverged, ahead 1/behind 23; 1 files (+51/-0); preserve pending PR/unique-content review |
| `test/native-10-mt5-review-validation-main-sync` | `f4f9f83eda6bf9da5a0878aee0ff33bf059ead60` | 2026-12-08T15:00:20Z; diverged, ahead 1/behind 22; 1 files (+51/-0); preserve pending PR/unique-content review |
| `test/native-accessibility-components` | `2eb4c2b7c6edb6a45b3720183a4b01af897dbac4` | 2026-12-09T00:21:40Z; diverged, ahead 1/behind 3; 1 files (+65/-0); preserve pending PR/unique-content review |
| `test/native-trade-validation-ui-20261208` | `c3942ba7261976e8f31661747bfb8d8ca4debff2` | 2026-12-08T11:39:48Z; diverged, ahead 4/behind 41; 2 files (+119/-8); preserve pending PR/unique-content review |
| `ui/design-system-refresh` | `3533302add58fde8b26303e8a89fbc004e2aee4c` | 2026-12-05T20:16:28Z; diverged, ahead 20/behind 284; 6 files (+157/-26); preserve pending PR/unique-content review |
| `ui/five-tab-navigation` | `e785625c6f9ed8da02428b2681aa8c7d0283f7bb` | 2026-12-05T20:18:11Z; diverged, ahead 9/behind 283; 4 files (+51/-7); preserve pending PR/unique-content review |
| `ux/ux-00-font-assets` | `8dfced09fc7969b2c1734df9d43004e431000c73` | 2026-12-07T15:26:25Z; diverged, ahead 3/behind 102; 3 files (+59/-44); preserve pending PR/unique-content review |
| `ux/ux-00-golden-baselines` | `ee0b4e60d64514e7e0e17fac6126118c4405ab85` | 2026-12-08T09:19:22Z; diverged, ahead 12/behind 52; 9 files (+454/-42); preserve pending PR/unique-content review |
| `ux/ux-00-screenshot-baselines` | `77af0f0c91d041b5962df2ea5d99274f0c3d0ef8` | 2026-12-07T15:51:56Z; diverged, ahead 9/behind 101; 18 files (+400/-40); preserve pending PR/unique-content review |
| `ux/ux-00-screenshot-baselines-main` | `e2ce1f99a0cd45688b0b356c7bee6816e2985843` | 2026-12-07T17:00:26Z; diverged, ahead 15/behind 94; 11 files (+65/-17); preserve pending PR/unique-content review |
| `ux/ux-01-compact-spacing-contract-20261208` | `531113895be7f384cf2e1f68ae254a73998d059e` | 2026-12-08T14:29:31Z; diverged, ahead 1/behind 24; 1 files (+2/-1); preserve pending PR/unique-content review |
| `ux/ux-01-semantic-design-system` | `4c10eb9c4f3aeb068d5d1dc6303fe5d997eeb819` | 2026-12-07T16:51:12Z; diverged, ahead 12/behind 95; 10 files (+53/-16); preserve pending PR/unique-content review |
| `ux/ux-01-semantic-design-system-current` | `b3d58ec3e66cc2175fc81156db6dec335782001b` | 2026-12-07T16:54:03Z; diverged, ahead 14/behind 94; 10 files (+62/-17); preserve pending PR/unique-content review |
| `ux/ux-01-semantic-spacing-normalization-20261208` | `378ca8b53a0da6057067a18b10a0946da5d5b53c` | 2026-12-08T14:25:06Z; diverged, ahead 9/behind 27; 8 files (+32/-31); preserve pending PR/unique-content review |
| `ux/ux-01-spacing-token-contract-20261208` | `2170f3ae49b60e35e6e75d6ea2e27e4b26f4924a` | 2026-12-08T14:20:15Z; diverged, ahead 1/behind 27; 1 files (+25/-0); preserve pending PR/unique-content review |
| `work/native15-preview-release-hardening-20261208` | `491e16db893d9c06008bdfe96a7a818ebd4d27a2` | 2026-12-08T11:11:44Z; diverged, ahead 6/behind 42; 8 files (+263/-64); preserve pending PR/unique-content review |
| `work/native-health-connect-provenance` | `afa9fd4d323cbf435c43fd2d6b96061a50077ab8` | 2026-12-08T16:45:07Z; diverged, ahead 15/behind 18; 9 files (+1301/-13); preserve pending PR/unique-content review |
| `work/native-health-connect-schema-v6` | `31d2138a7e387f9961692b102373a7184baf2159` | 2026-12-08T16:36:47Z; diverged, ahead 13/behind 18; 9 files (+1290/-8); preserve pending PR/unique-content review |
| `work/native-mt5-account-match` | `442fb555e5aae42cbd7786d7892b1b388001ea57` | 2026-12-08T21:22:46Z; diverged, ahead 12/behind 7; 11 files (+1321/-11); preserve pending PR/unique-content review |

## Open pull requests
| PR | Title | Head | Head SHA | Base | CI / decision |
|---:|---|---|---|---|---|
| [#88](https://github.com/kian-irani/trader-apk-project/pull/88) | chore(deps): bump org.jetbrains.kotlin.android from 2.3.0 to 2.5.0 | `dependabot/gradle/org.jetbrains.kotlin.android-2.5.0` | `a757a774555d76004afca26c4b71ce760fe262dc` | `main` | Open; inspect exact-head checks and diff before merge |
| [#87](https://github.com/kian-irani/trader-apk-project/pull/87) | chore(deps): bump com.android.application from 8.13.0 to 9.5.3 | `dependabot/gradle/com.android.application-9.5.3` | `f4fb5bcde9390331b212fd19f3a2ebf7294ab05b` | `main` | Open; inspect exact-head checks and diff before merge |
| [#86](https://github.com/kian-irani/trader-apk-project/pull/86) | chore(deps): bump org.robolectric:robolectric from 4.16.1 to 4.18.1 | `dependabot/gradle/org.robolectric-robolectric-4.18.1` | `194e47a9d57222ac4c17d265249a9908d10e6c3a` | `main` | Open; inspect exact-head checks and diff before merge |
| [#85](https://github.com/kian-irani/trader-apk-project/pull/85) | chore(deps): bump gradle-wrapper from 8.14.8 to 9.9.3 | `dependabot/gradle/gradle-wrapper-9.9.3` | `9d934bd181cd0b420ab59a40b79a7f58f1d1b5e8` | `main` | Open; inspect exact-head checks and diff before merge |
| [#84](https://github.com/kian-irani/trader-apk-project/pull/84) | chore(deps): bump actions/setup-node from 4 to 7 | `dependabot/github_actions/actions/setup-node-7` | `9d5a1ef30ccdec68baad79d63868d9eb0a573a53` | `main` | Open; inspect exact-head checks and diff before merge |
| [#83](https://github.com/kian-irani/trader-apk-project/pull/83) | chore(deps): bump actions/setup-go from 6 to 7 | `dependabot/github_actions/actions/setup-go-7` | `753f642526d37956a4938e98d89b2256802a66bb` | `main` | Open; inspect exact-head checks and diff before merge |
| [#82](https://github.com/kian-irani/trader-apk-project/pull/82) | chore(deps): bump actions/dependency-review-action from 4 to 5 | `dependabot/github_actions/actions/dependency-review-action-5` | `deaa00bd46bf1b58e1aff714772e8af5a4db2d62` | `main` | Open; inspect exact-head checks and diff before merge |
| [#81](https://github.com/kian-irani/trader-apk-project/pull/81) | chore(deps): bump actions/setup-java from 5 to 6 | `dependabot/github_actions/actions/setup-java-6` | `b225716f7ffe3167bfd567fa77e0b75cb70333b0` | `main` | Open; inspect exact-head checks and diff before merge |
| [#80](https://github.com/kian-irani/trader-apk-project/pull/80) | chore(deps): bump actions/setup-python from 5 to 7 | `dependabot/github_actions/actions/setup-python-7` | `542d8200300a8d635094e32f7ac8c195eb275c50` | `main` | Merged at `02ddb492b5944fd80471fd7322352ee1fd568543`; exact-head CI/CodeQL/docs/Web/dependency/artwork checks PASS; branch auto-deleted |
| [#79](https://github.com/kian-irani/trader-apk-project/pull/79) | chore(deps): bump androidx.navigation:navigation-compose from 2.9.8 to 2.10.2 | `dependabot/gradle/androidx.navigation-navigation-compose-2.10.2` | `0d66f457f15af29f9828cdc683444c14289d2cd2` | `main` | Open; inspect exact-head checks and diff before merge |
| [#78](https://github.com/kian-irani/trader-apk-project/pull/78) | chore(deps): bump actions/github-script from 7 to 9 | `dependabot/github_actions/actions/github-script-9` | `cbac6a1d9eba06d78fc19fd612dfddbbafbac3ef` | `main` | Closed; stale head superseded by fresh PR #227; original SHA preserved |

## Open issues
| Issue | Title | Labels | Milestone |
|---:|---|---|---|
| [#52](https://github.com/kian-irani/trader-apk-project/issues/52) | P1 — Complete Native design-system, RTL and accessibility acceptance | accessibility, enhancement | none |
| [#50](https://github.com/kian-irani/trader-apk-project/issues/50) | P1 — Verify Native Health Connect pagination, timezone and import integrity | bug, enhancement | none |
| [#49](https://github.com/kian-irani/trader-apk-project/issues/49) | P1 — Validate Native MT5 capture, deduplication and review-queue reliability | bug, enhancement | none |
| [#48](https://github.com/kian-irani/trader-apk-project/issues/48) | P1 — Verify Native MT5 explicit opt-in and pending-event preservation | bug, enhancement | none |
| [#47](https://github.com/kian-irani/trader-apk-project/issues/47) | NATIVE SETTINGS — Complete UX and physical-device permission QA | enhancement | none |
| [#46](https://github.com/kian-irani/trader-apk-project/issues/46) | HEALTH CONNECT — Native read-only sleep import and device validation | enhancement | none |
| [#45](https://github.com/kian-irani/trader-apk-project/issues/45) | MT5 JOURNAL — Native consent controls and listener lifecycle QA | enhancement | none |
| [#44](https://github.com/kian-irani/trader-apk-project/issues/44) | ONBOARDING & SETTINGS — Native setup, module preferences and permission acceptance | enhancement | none |
| [#32](https://github.com/kian-irani/trader-apk-project/issues/32) | NATIVE ANDROID — Device QA and final runtime parity | enhancement | none |
| [#31](https://github.com/kian-irani/trader-apk-project/issues/31) | NATIVE UX — Complete product design and accessibility acceptance | enhancement | none |
| [#4](https://github.com/kian-irani/trader-apk-project/issues/4) | PHASE C — Native Today dashboard and daily status acceptance | none | none |

## Recent pull-request inventory
The most recent 100 PR records were returned by `state=all` (newest updated first). Older records are not included in this page and must be paginated for a complete historical ledger.
| PR | State | Merged | Title | Head branch |
|---:|---|---|---|---|
| [#221](https://github.com/kian-irani/trader-apk-project/pull/221) | closed | yes | docs: reconcile native roadmap and active workstreams | `docs/reconcile-native-status-dec09` |
| [#220](https://github.com/kian-irani/trader-apk-project/pull/220) | closed | yes | test(a11y): cover shared Compose component semantics | `test/native-accessibility-components` |
| [#219](https://github.com/kian-irani/trader-apk-project/pull/219) | closed | yes | fix(mt5): filter close candidates by full import eligibility | `fix/mt5-close-candidate-eligibility` |
| [#218](https://github.com/kian-irani/trader-apk-project/pull/218) | closed | no | fix(mt5): filter close candidates by full import eligibility | `fix/mt5-close-candidate-filter` |
| [#217](https://github.com/kian-irani/trader-apk-project/pull/217) | closed | yes | docs: reconcile project status after MT5 ORDER UI safeguards | `docs/reconcile-after-pr216` |
| [#216](https://github.com/kian-irani/trader-apk-project/pull/216) | closed | yes | fix(mt5): hide journal import actions for ORDER notifications | `fix/mt5-order-actions-ui-main` |
| [#215](https://github.com/kian-irani/trader-apk-project/pull/215) | closed | yes | docs: reconcile project status after MT5 account matching | `docs/reconcile-after-pr214` |
| [#214](https://github.com/kian-irani/trader-apk-project/pull/214) | closed | yes | fix(mt5): bind imported journal trades to source account | `work/native-mt5-account-match` |
| [#213](https://github.com/kian-irani/trader-apk-project/pull/213) | closed | no | fix(mt5): show account and ticket before close import | `fix/mt5-close-confirmation-context` |
| [#212](https://github.com/kian-irani/trader-apk-project/pull/212) | closed | yes | fix(mt5): require DEAL before importing open trade | `fix/mt5-require-deal-for-open-import` |
| [#211](https://github.com/kian-irani/trader-apk-project/pull/211) | closed | yes | docs: reconcile project status after MT5 close safeguards | `docs/reconcile-after-pr209` |
| [#210](https://github.com/kian-irani/trader-apk-project/pull/210) | closed | no | docs: reconcile Native status after PR #209 | `docs/reconcile-main-after-pr209` |
| [#209](https://github.com/kian-irani/trader-apk-project/pull/209) | closed | yes | fix(mt5): validate close event type and volume | `fix/mt5-reject-order-as-close` |
| [#208](https://github.com/kian-irani/trader-apk-project/pull/208) | closed | yes | docs: reconcile Native status and branch audit after PR #207 | `docs/reconcile-main-after-pr207` |
| [#207](https://github.com/kian-irani/trader-apk-project/pull/207) | closed | yes | docs: reconcile live plan and roadmap after PR #206 | `docs/reconcile-main-after-pr206` |
| [#206](https://github.com/kian-irani/trader-apk-project/pull/206) | closed | yes | docs: reconcile live status after PR #205 | `docs/status-after-pr205` |
| [#205](https://github.com/kian-irani/trader-apk-project/pull/205) | closed | yes | docs: reconcile roadmap and status after PR #204 | `docs/reconcile-main-after-pr204` |
| [#204](https://github.com/kian-irani/trader-apk-project/pull/204) | closed | yes | test(mt5): verify reconnect replay deduplication after long delay | `test/mt5-reconnect-replay-long-interval` |
| [#203](https://github.com/kian-irani/trader-apk-project/pull/203) | closed | yes | docs: reconcile status after Health Connect provenance merge | `docs/reconcile-after-health-provenance-merge` |
| [#202](https://github.com/kian-irani/trader-apk-project/pull/202) | closed | no | chore: disable scheduled Dependabot updates | `chore/disable-dependabot-automation` |
| [#201](https://github.com/kian-irani/trader-apk-project/pull/201) | closed | yes | feat(health): persist Health Connect sleep provenance | `work/native-health-connect-provenance` |
| [#200](https://github.com/kian-irani/trader-apk-project/pull/200) | closed | yes | docs: reconcile plan and status after Health Connect fixes | `docs/reconcile-after-health-connect-idempotency` |
| [#199](https://github.com/kian-irani/trader-apk-project/pull/199) | closed | yes | fix(health): prevent duplicate Health Connect imports overwriting edits | `fix/health-connect-import-idempotency` |
| [#198](https://github.com/kian-irani/trader-apk-project/pull/198) | closed | no | docs: reconcile status after Health Connect pagination merge | `docs/reconcile-after-health-connect-merge` |
| [#197](https://github.com/kian-irani/trader-apk-project/pull/197) | closed | no | docs: reconcile live status after PR #195 | `docs/reconcile-pr195-main-a392d6a` |
| [#196](https://github.com/kian-irani/trader-apk-project/pull/196) | closed | yes | feat(health): add paginated native sleep reader | `feat/native-health-connect-sleep-reader` |
| [#195](https://github.com/kian-irani/trader-apk-project/pull/195) | closed | yes | docs: reconcile project status after locale and MT5 validation merges | `docs/reconcile-main-after-pr193` |
| [#194](https://github.com/kian-irani/trader-apk-project/pull/194) | closed | no | docs: reconcile plan and status after locale fix | `docs/reconcile-pr191-pr193-ci` |
| [#193](https://github.com/kian-irani/trader-apk-project/pull/193) | closed | yes | test(mt5): strengthen pending inbox validation coverage (main sync) | `test/native-10-mt5-review-validation-main-sync` |
| [#192](https://github.com/kian-irani/trader-apk-project/pull/192) | closed | no | test(mt5): strengthen pending inbox validation coverage | `test/native-10-mt5-review-validation` |
| [#191](https://github.com/kian-irani/trader-apk-project/pull/191) | closed | yes | fix(ux): respect selected locale for RTL and LTR layout | `fix/ux-07-locale-layout-direction` |
| [#190](https://github.com/kian-irani/trader-apk-project/pull/190) | closed | yes | test: include compact Native spacing token in scale contract | `ux/ux-01-compact-spacing-contract-20261208` |
| [#189](https://github.com/kian-irani/trader-apk-project/pull/189) | closed | yes | docs: reconcile latest main and CI evidence after PR #186 | `docs/live-status-after-186-20261208` |
| [#188](https://github.com/kian-irani/trader-apk-project/pull/188) | closed | yes | test: enforce Native design spacing token scale | `ux/ux-01-spacing-token-contract-20261208` |
| [#187](https://github.com/kian-irani/trader-apk-project/pull/187) | closed | yes | ux: normalize Native screen spacing to shared design tokens | `ux/ux-01-semantic-spacing-normalization-20261208` |
| [#186](https://github.com/kian-irani/trader-apk-project/pull/186) | closed | yes | fix(mt5): prevent pending inbox eviction and surface capture failures | `fix/native-mt5-queue-capacity-20261208` |
| [#185](https://github.com/kian-irani/trader-apk-project/pull/185) | closed | yes | docs: reconcile Native roadmap and live repository status | `docs/live-status-reconciliation-20261208` |
| [#184](https://github.com/kian-irani/trader-apk-project/pull/184) | closed | yes | ci: safely prune only fully merged topic branches | `chore/safe-main-branch-cleanup-20261208` |
| [#183](https://github.com/kian-irani/trader-apk-project/pull/183) | closed | yes | test(trading): verify Native trade validation feedback | `test/native-trade-validation-ui-mainline-20261208` |
| [#182](https://github.com/kian-irani/trader-apk-project/pull/182) | closed | yes | docs: complete Native product and repository documentation audit | `docs/native-project-reconciliation-mainline-20261208` |
| [#181](https://github.com/kian-irani/trader-apk-project/pull/181) | closed | yes | ci: harden Native Debug preview publishing | `ci/native-preview-release-mainline-20261208` |
| [#180](https://github.com/kian-irani/trader-apk-project/pull/180) | closed | no | docs: reconcile Native roadmap, status and repository guidance | `docs/native-plan-roadmap-reconciliation-2026-12-08` |
| [#179](https://github.com/kian-irani/trader-apk-project/pull/179) | closed | no | ci(release): harden Native preview publishing gates | `work/native15-preview-release-hardening-20261208` |
| [#178](https://github.com/kian-irani/trader-apk-project/pull/178) | closed | yes | test(a11y): verify Trading RTL and large-font reachability | `work/ux07-trading-rtl-fontscale-20261208` |
| [#177](https://github.com/kian-irani/trader-apk-project/pull/177) | closed | yes | refactor(ui): align Trading screen with shared spacing tokens | `work/ux01-trading-spacing-tokens-20261208` |
| [#176](https://github.com/kian-irani/trader-apk-project/pull/176) | closed | yes | feat(settings): drive module picker and navigation from registry | `work/ux02-module-picker-registry-20261208` |
| [#175](https://github.com/kian-irani/trader-apk-project/pull/175) | closed | yes | feat(settings): enforce module registry invariants at persistence boundary | `work/ux02-settings-registry-persistence-20261208` |
| [#174](https://github.com/kian-irani/trader-apk-project/pull/174) | closed | yes | refactor(ui): adopt shared spacing tokens across Native screens | `work/ux01-spacing-token-adoption-20261208` |
| [#173](https://github.com/kian-irani/trader-apk-project/pull/173) | closed | yes | test(mt5): extract and verify capture lifecycle gating | `work/native10-mt5-capture-lifecycle-20261208` |
| [#172](https://github.com/kian-irani/trader-apk-project/pull/172) | closed | yes | docs: reconcile current Native and UX integration status | `docs/current-status-after-native12-3-20261208` |
| [#171](https://github.com/kian-irani/trader-apk-project/pull/171) | closed | yes | test(a11y): verify Planner RTL and large-font reachability | `work/native-13-planner-font-scale-accessibility-20261208` |
| [#170](https://github.com/kian-irani/trader-apk-project/pull/170) | closed | yes | feat(settings): add bilingual searchable native Settings | `work/ux-02-searchable-native-settings-20261208` |
| [#169](https://github.com/kian-irani/trader-apk-project/pull/169) | closed | yes | feat(ui): strengthen semantic design system and component gallery | `work/ux-01-design-system-gallery-20261208` |
| [#168](https://github.com/kian-irani/trader-apk-project/pull/168) | closed | yes | test(a11y): cover Settings RTL and large-font layout | `work/native-13-rtl-large-font-acceptance-20261208` |
| [#167](https://github.com/kian-irani/trader-apk-project/pull/167) | closed | yes | feat(a11y): announce daily timeline rows as complete items | `work/ux-07-accessibility-audit-20261208` |
| [#166](https://github.com/kian-irani/trader-apk-project/pull/166) | closed | yes | fix(mt5): enforce independent listener and in-app consent gates | `work/native-10-mt5-import-hardening-20261208` |
| [#165](https://github.com/kian-irani/trader-apk-project/pull/165) | closed | yes | feat(trading): normalize trade accounts and P/L currency | `work/native-12-3-account-currency-20261208` |
| [#164](https://github.com/kian-irani/trader-apk-project/pull/164) | closed | yes | docs: sync native MT5 retention and reporting status | `docs/native-10-12-status-sync` |
| [#163](https://github.com/kian-irani/trader-apk-project/pull/163) | closed | yes | fix(mt5): stabilize reviewed notification history confirmation | `fix/native-10-reviewed-history-confirmation` |
| [#162](https://github.com/kian-irani/trader-apk-project/pull/162) | closed | yes | docs: record NATIVE-13 quality gate integration | `docs/native-13-quality-merged` |
| [#161](https://github.com/kian-irani/trader-apk-project/pull/161) | closed | no | docs: synchronize Native-only runtime and QA acceptance | `docs-native14-qa-current` |
| [#160](https://github.com/kian-irani/trader-apk-project/pull/160) | closed | yes | test(native-13): add security and runtime quality gates | `feat/native-13-quality-gates` |
| [#159](https://github.com/kian-irani/trader-apk-project/pull/159) | closed | no | docs: synchronize Native runtime and QA status | `docs/native14-runtime-and-qa-status` |
| [#158](https://github.com/kian-irani/trader-apk-project/pull/158) | closed | yes | docs: record native WebView retirement integration | `docs/native-14-runtime-merged` |
| [#157](https://github.com/kian-irani/trader-apk-project/pull/157) | closed | no | feat(native-10): add reviewed MT5 history cleanup | `feat/native-10-clear-reviewed-history` |
| [#156](https://github.com/kian-irani/trader-apk-project/pull/156) | closed | yes | refactor(native-14): retire legacy Android WebView runtime | `feat/native-14-retire-webview-mainline` |
| [#155](https://github.com/kian-irani/trader-apk-project/pull/155) | closed | no | refactor(native-14): retire legacy Android WebView runtime | `feat/native-14-retire-webview-runtime` |
| [#154](https://github.com/kian-irani/trader-apk-project/pull/154) | closed | yes | test(native-11): verify large backup restore datasets | `test/native-11-large-backup-dataset` |
| [#153](https://github.com/kian-irani/trader-apk-project/pull/153) | closed | no | docs: synchronize status after Native restore recovery | `docs/native-11-recovery-status-main` |
| [#152](https://github.com/kian-irani/trader-apk-project/pull/152) | closed | yes | docs: record completed NATIVE-11 crash recovery | `docs/native-11-recovery-merged` |
| [#151](https://github.com/kian-irani/trader-apk-project/pull/151) | closed | no | feat(native-11): add encrypted crash-recovery journal | `feat/native-11-crash-recovery-journal` |
| [#150](https://github.com/kian-irani/trader-apk-project/pull/150) | closed | yes | feat(native-11): recover interrupted full-app restores | `feat/native-11-crash-recovery-mainline` |
| [#149](https://github.com/kian-irani/trader-apk-project/pull/149) | closed | no | feat(native-11): recover interrupted full-app restores | `feat/native-11-crash-recovery` |
| [#148](https://github.com/kian-irani/trader-apk-project/pull/148) | closed | no | docs: synchronize Native backup integration status | `docs/native-11-backup-navigation-status` |
| [#147](https://github.com/kian-irani/trader-apk-project/pull/147) | closed | yes | feat(native-11): integrate encrypted backup into Settings | `feat/native-11-backup-navigation` |
| [#146](https://github.com/kian-irani/trader-apk-project/pull/146) | closed | yes | feat(native-11): add encrypted SAF backup and restore UI | `feat/native-11-saf-backup-ui` |
| [#145](https://github.com/kian-irani/trader-apk-project/pull/145) | closed | yes | security(native-13): harden MT5 notification consent boundary | `security/native-13-consent-gate-hardening` |
| [#144](https://github.com/kian-irani/trader-apk-project/pull/144) | closed | yes | feat(native-12): add life, wellness and finance reports | `feat/native-12-life-wellness-finance-reports` |
| [#143](https://github.com/kian-irani/trader-apk-project/pull/143) | closed | yes | docs: reconcile Native trading reports merge | `docs/native-12-reports-merged` |
| [#142](https://github.com/kian-irani/trader-apk-project/pull/142) | closed | yes | docs: reconcile Native 10-12 status and execution roadmap | `docs/native-status-2026-12-08` |
| [#141](https://github.com/kian-irani/trader-apk-project/pull/141) | closed | yes | feat(native-12): implement native trading performance reports | `native-12/trading-reports-screen` |
| [#140](https://github.com/kian-irani/trader-apk-project/pull/140) | closed | yes | test(mt5): fix DataStore consent lifecycle test isolation | `fix/native-10-datastore-test-singleton` |
| [#139](https://github.com/kian-irani/trader-apk-project/pull/139) | closed | yes | test(mt5): cover notification access and consent lifecycle | `test/native-10-permission-lifecycle` |
| [#138](https://github.com/kian-irani/trader-apk-project/pull/138) | closed | yes | docs: reconcile Native 10 and 11 delivery status | `docs/reconcile-native-status-2026-12-08` |
| [#137](https://github.com/kian-irani/trader-apk-project/pull/137) | closed | yes | feat(backup): orchestrate full encrypted Room and DataStore restore | `native-11/full-backup-orchestration` |
| [#136](https://github.com/kian-irani/trader-apk-project/pull/136) | closed | yes | feat(mt5): import reviewed notifications into user-confirmed trades | `native-10/confirmed-event-to-trade-import` |
| [#135](https://github.com/kian-irani/trader-apk-project/pull/135) | closed | yes | docs: record Native 10 listener merge and next acceptance gates | `docs/native10-merge-checkpoint-2026-12-08` |
| [#134](https://github.com/kian-irani/trader-apk-project/pull/134) | closed | yes | docs: checkpoint full Native 11 backup and Native 10 pipeline | `docs/native11-backup-checkpoint-2026-12-08` |
| [#133](https://github.com/kian-irani/trader-apk-project/pull/133) | closed | yes | feat(backup): add versioned full-app JSON and encrypted codec | `native-11/versioned-full-app-backup-codec` |
| [#132](https://github.com/kian-irani/trader-apk-project/pull/132) | closed | yes | feat(backup): snapshot and atomically restore all Room tables | `native-11/full-room-snapshot-restore` |
| [#131](https://github.com/kian-irani/trader-apk-project/pull/131) | closed | yes | feat(backup): snapshot reminder definitions and history from DataStore | `native-11/reminder-datastore-backup` |
| [#130](https://github.com/kian-irani/trader-apk-project/pull/130) | closed | yes | feat(mt5): connect native notification listener to Room inbox | `native-10/native-notification-listener-pipeline` |
| [#129](https://github.com/kian-irani/trader-apk-project/pull/129) | closed | yes | docs: refresh execution plan, UX gates and MT5 handoff | `docs/plan-refresh-2026-12-08-session3` |
| [#128](https://github.com/kian-irani/trader-apk-project/pull/128) | closed | no | fix(native-10): validate pending-only MT5 inbox review and edit | `native-10/review-edit-inbox-events-main-v3` |
| [#127](https://github.com/kian-irani/trader-apk-project/pull/127) | closed | yes | fix(native-10): validate pending MT5 inbox review and edits | `native-10/review-edit-inbox-clean` |
| [#126](https://github.com/kian-irani/trader-apk-project/pull/126) | closed | yes | docs: reconcile live Native milestones and CI evidence | `docs/live-status-reconciliation-2026-12-07-session2` |
| [#125](https://github.com/kian-irani/trader-apk-project/pull/125) | closed | no | fix(native-10): validate and review pending MT5 inbox events | `native-10/review-edit-inbox-events-v2` |
| [#124](https://github.com/kian-irani/trader-apk-project/pull/124) | closed | no | fix(native-10): validate and review pending MT5 inbox events | `native-10/review-edit-inbox-events` |
| [#123](https://github.com/kian-irani/trader-apk-project/pull/123) | closed | no | fix(native-10): make inbox review and edit transitions pending-only | `native-10/review-edit-inbox-events-main` |
| [#122](https://github.com/kian-irani/trader-apk-project/pull/122) | closed | no | fix(native-10): make inbox review and edit transitions pending-only | `native-10/review-edit-inbox-events` |

## Tags
| Tag | Target SHA |
|---|---|
| `v0.26.0-preview.1` | `ac709595a175d955ac0b2a97c547c1a7768d84fa` |
| `v0.26.0-preview.2` | `30bd9264f7c5c1eeba5156024761a0eae3844da3` |
| `v0.7.0-preview.1` | `d11871ef8f12ff9371f183b0a95b5f8a0d41be68` |
| `v0.7.0-preview.2` | `ab14049c2a4ee6d3876e4695b99a947a8aeb5fe9` |

## Releases
| Tag | Name | Prerelease | Draft | Assets |
|---|---|---:|---:|---|
| `v0.7.0-preview.2` | Trader Journal 0.7.0-preview.2 (Preview) | true | false | app-debug.apk, SHA256SUMS.txt |
| `v0.7.0-preview.1` | Trader Journal 0.7.0-preview.1 (Preview) | true | false | app-debug.apk, SHA256SUMS.txt |
| `v0.26.0-preview.2` | Trader Journal 0.26.0-preview.2 (Preview) | true | false | app-debug.apk, SHA256SUMS.txt |
| `v0.26.0-preview.1` | Trader Journal 0.26.0-preview.1 (Preview) | true | false | app-debug.apk, SHA256SUMS.txt |



## Release classification and version alignment
| Release | Classification | Evidence/decision |
|---|---|---|
| `v0.7.0-preview.2` | Native Android Debug preview | Wellness-only, unsigned; source `ab14049c2a4ee6d3876e4695b99a947a8aeb5fe9`; run `47782662244`; APK SHA-256 `52e33ab771509de463b76cadb2e3ed4695cd0aa33d9c0410a29cdd23ea042185` |
| `v0.7.0-preview.1` | Legacy Hybrid/WebView preview | Release notes mention WebView asset mirroring and restore confirmation; owner should label as Legacy |
| `v0.26.0-preview.1`, `v0.26.0-preview.2` | Legacy Hybrid/WebView/PWA previews | Owner should label as Legacy; `v0.26.0-preview.2` body incorrectly says version `0.26.0-preview.1` |
Current `VERSION=1.0-dev` and default Gradle `versionName=1.0-dev`; the four tags are immutable historical previews, not the current development version. All four releases are prereleases with Debug APK and SHA256SUMS assets. Production signing and Play Store publication are not claimed.

## Workflows and latest visible runs
| Workflow | Path | Enabled/state | Latest visible run(s) |
|---|---|---|---|
| artwork-export.yml | `.github/workflows/artwork-export.yml` | file present; enabled state not exposed | PR #223 exact head `395613ca`: run 48204920878 PASS; PR #80 exact head: run 48205767265 PASS |
| build.yml | `.github/workflows/build.yml` | file present; enabled state not exposed | Per-workflow history not exposed; owner UI verification required |
| ci.yml | `.github/workflows/ci.yml` | file present; enabled state not exposed | PR #223 run 48204920915 PASS; PR #80 run 48205767292 PASS; main `02ddb492`: run 48206784958 PASS (Android tests/lint/Debug assembly/Room/Roborazzi) |
| codeql.yml | `.github/workflows/codeql.yml` | file present; enabled state not exposed | PR #223 run 48204920940 PASS; PR #80 run 48205767187 PASS; main `02ddb492`: run 48206785099 PASS |
| delete-merged-topic-branch.yml | `.github/workflows/delete-merged-topic-branch.yml` | file present; enabled state not exposed | Main `8342b57e`: run 48205475168 PASS (0 deleted/125 preserved); main `02ddb492`: run 48206784999 FAILURE on 404 for branch removed during inventory; 0 deletions. 404 skip fix is pending in PR #226 |
| dependency-review.yml | `.github/workflows/dependency-review.yml` | file present; enabled state not exposed | PR #223 run 48204920941 PASS; PR #80 run 48205767384 PASS |
| link-check.yml | `.github/workflows/link-check.yml` | file present; enabled state not exposed | PR #223 run 48204920930 PASS; PR #80 run 48205767220 PASS; latest main link run 48205475114 PASS |
| pages.yml | `.github/workflows/pages.yml` | file present; enabled state not exposed | Main `02ddb492`: run 48206784899 PASS; deployed environment URL `https://kian-irani.github.io/trader-apk-project/`; browser-level reachability not independently verified |
| phase-preview-release.yml | `.github/workflows/phase-preview-release.yml` | file present; enabled state not exposed | Native Wellness preview `v0.7.0-preview.2`: run 47782662244 PASS |
| release.yml | `.github/workflows/release.yml` | file present; enabled state not exposed | Manual production-release workflow; per-workflow history not exposed |
| room-schema-record.yml | `.github/workflows/room-schema-record.yml` | file present; enabled state not exposed | Per-workflow history not exposed; owner UI verification required |
| screenshot-baseline-commit.yml | `.github/workflows/screenshot-baseline-commit.yml` | file present; enabled state not exposed | Per-workflow history not exposed; owner UI verification required |
| screenshot-record.yml | `.github/workflows/screenshot-record.yml` | file present; enabled state not exposed | Per-workflow history not exposed; owner UI verification required |
| web-validation.yml | `.github/workflows/web-validation.yml` | file present; enabled state not exposed | PR #223 run 48204920964 PASS; PR #80 run 48205767212 PASS; main `02ddb492`: run 48206784954 PASS |

## Root and top-level file map
- `.github` (dir)
- `.gitignore` (file)
- `AGENTS.md` (file)
- `CHANGELOG.md` (file)
- `CODE_OF_CONDUCT.md` (file)
- `CONTRIBUTING.md` (file)
- `LICENSE` (file)
- `PRIVACY.md` (file)
- `README.fa.md` (file)
- `README.md` (file)
- `SECURITY.md` (file)
- `VERSION` (file)
- `app` (dir)
- `assets` (dir)
- `build.gradle` (file)
- `docs-site` (dir)
- `docs` (dir)
- `gradle.properties` (file)
- `gradle` (dir)
- `gradlew` (file)
- `gradlew.bat` (file)
- `scripts` (dir)
- `settings.gradle` (file)
- `store` (dir)
- `tests` (dir)
- `web` (dir)

## Documentation directory inventory
- `docs/governance/OPERATING_MANUAL.md` (file)
- `docs/ARCHITECTURE.md` (file)
- `docs/AUDIT_UX.md` (file)
- `docs/BRANCH_AUDIT_2026-12-06.md` (file)
- `docs/BRAND.md` (file)
- `docs/BUILDING.md` (file)
- `docs/BUILD_AND_TEST.md` (file)
- `docs/CI_FAILURE_ANALYSIS.md` (file)
- `docs/CONTRIBUTING.md` (file)
- `docs/DECISIONS.md` (file)
- `docs/DESIGN_SYSTEM.md` (file)
- `docs/DISCUSSIONS.md` (file)
- `docs/FAQ.md` (file)
- `docs/FEATURES.md` (file)
- `docs/FONTS.md` (file)
- `docs/GETTING_STARTED.md` (file)
- `docs/INSTALL.md` (file)
- `docs/MASTER_ROADMAP.md` (file)
- `docs/METATRADER-LOGGING.md` (file)
- `docs/PLAN.md` (file)
- `docs/PRODUCT_SCOPE.md` (file)
- `docs/PROFILE-README-SNIPPET.md` (file)
- `docs/PROJECT_AUDIT_2026-12-08.md` (file)
- `docs/PROJECT_STATUS.md` (file)
- `docs/QUALITY_AUDIT_2026-12-06.md` (file)
- `docs/README.md` (file)
- `docs/REPO-SETTINGS.md` (file)
- `docs/REPOSITORY_PROFILE.md` (file)
- `docs/ROADMAP.md` (file)
- `docs/ROUTINE-PLANNER.md` (file)
- `docs/SCREENSHOTS.md` (file)
- `docs/STATUS.md` (file)
- `docs/STORE-LISTING.md` (file)
- `docs/STRUCTURE.md` (file)
- `docs/TRANSLATIONS.md` (file)
- `docs/TROUBLESHOOTING.md` (file)
- `docs/USER-GUIDE.md` (file)
- `docs/WEB_PWA.md` (file)
- `docs/adr` (dir)
- `docs/brand` (dir)
- `docs/community` (dir)
- `docs/governance` (dir)
- `docs/issues-drafts.md` (file)
- `docs/journal.png` (file)
- `docs/licenses` (dir)
- `docs/mt5.png` (file)
- `docs/releases` (dir)
- `docs/screenshots` (dir)
- `docs/today.png` (file)

## Branch and PR decisions
- `main`: keep; never delete.
- Open PR branches: preserve until diff and exact-head checks are reviewed.
- All other branches: preserve until their SHA, date, ahead/behind counts, unique diff and any linked PR are verified. No title-only merge or delete decisions.
- The existing safe cleanup workflow deletes branches when GitHub reports zero commits ahead and no file diff. It currently does not check whether the exact branch tip SHA is recorded in this report. This is a policy gap; harden the workflow before allowing future automated deletion.
- PR #221: merged after all exact-head checks passed; merge SHA recorded above.
- Closed/merged PRs: retain history; branch deletion only after this report contains the exact branch tip SHA and the branch is confirmed fully merged or superseded.

## Known inventory limitations / next actions
- Branch comparison/date inventory is complete for all 127 branches at the baseline snapshot. The temporary Phase 0 working branch is intentionally retained and its final head SHA will be added after merge.
- PR records above cover the latest 100; paginate older history if "recently closed" review requires a longer time window.
- Workflow run table is limited to the latest 100 repository runs; workflows with no run in that window need direct per-workflow run history.
- Repository administration settings, Dependabot alerts, CodeQL alert details and Pages deployment state require separate verification.


## Open Dependabot PR comparison against main SHA `d45da8339194c632151c4142b7bac553399f95f6`
All 11 open PRs were compared against current main. Each is one commit ahead and materially behind; none is eligible for merge without rebase/regeneration and exact-head checks.
| PR | Head SHA | Ahead | Behind | Changed files | Change count | Decision |
|---:|---|---:|---:|---:|---:|---|
| #88 | `a757a774555d76004afca26c4b71ce760fe262dc` | 1 | 104 | 1 | 2 | Keep open; Kotlin 2.5 toolchain compatibility review required |
| #87 | `f4fb5bcde9390331b212fd19f3a2ebf7294ab05b` | 1 | 104 | 1 | 2 | Keep open; AGP 9.5 compatibility review required |
| #86 | `194e47a9d57222ac4c17d265249a9908d10e6c3a` | 1 | 99 | 1 | 2 | Keep open; evaluate Robolectric update on current main |
| #85 | `9d934bd181cd0b420ab59a40b79a7f58f1d1b5e8` | 1 | 104 | 4 | 101 | Keep open; Gradle 9.9 wrapper/toolchain change is high impact |
| #84 | `9d5a1ef30ccdec68baad79d63868d9eb0a573a53` | 1 | 40 | 5 | 10 | Keep open; refresh workflow update and validate action compatibility |
| #83 | `753f642526d37956a4938e98d89b2256802a66bb` | 1 | 40 | 2 | 4 | Keep open; refresh workflow update and validate action compatibility |
| #82 | `deaa00bd46bf1b58e1aff714772e8af5a4db2d62` | 1 | 104 | 1 | 2 | Keep open; refresh workflow update and validate action compatibility |
| #81 | `b225716f7ffe3167bfd567fa77e0b75cb70333b0` | 1 | 40 | 8 | 16 | Keep open; inspect all setup-java references before update |
| #80 | `12aecf2efa248284e02eea455970eae569a2904f` | 1 | 104 | 4 | 8 | Keep open; refresh workflow update and validate action compatibility |
| #79 | `0d66f457f15af29f9828cdc683444c14289d2cd2` | 1 | 104 | 1 | 2 | Keep open; Navigation Compose 2.10.2 compatibility review required |
| #78 | `cbac6a1d9eba06d78fc19fd612dfddbbafbac3ef` | 1 | 104 | 1 | 2 | Closed as superseded by PR #227; original SHA preserved; branch auto-cleaned after closure |

## Post-snapshot changes
- Issue #222, `PHASE 0 — Complete repository synchronization and governance audit`, created after the inventory snapshot and labelled `documentation`, `github_actions`.
- PR #221 was merged immediately before this inventory at `d45da8339194c632151c4142b7bac553399f95f6`.
- No branch was deleted by the post-merge cleanup run observed after PR #221; branch count remained 127 including the temporary Phase 0 branch.
- The 11 Dependabot PRs remain open and are intentionally not merged or closed based on stale historical checks.


## Explicit legacy branch/PR checks from the handoff
| Branch | PR | Verified state | Tip SHA | Decision |
|---|---:|---|---|---|
| `docs/polish-overhaul` | [#77](https://github.com/kian-irani/trader-apk-project/pull/77) | PR merged; branch is absent from the live branch list | `8021bcc1d05f0104905ecc4f7030c69b0285d94e` | Already merged; retain the tip and merge SHA below as history; no branch deletion needed |
| `maintenance/branch-hygiene-automation` | [#65](https://github.com/kian-irani/trader-apk-project/pull/65) | PR closed unmerged; branch remains, ahead 11/behind 116, 4 files (+39/-46) | `e0e4cbfa131b218d9de8ee07ea253e64d81c3cc6` | Unique cleanup behavior is superseded by merged PR #184/current main: push-triggered safe cleanup and validator guard already exist. Preserve this SHA; delete only after this report is merged and final main confirms the same guards |

PR #77 merge commit: `ad8ce16dfea497ead5c669e050fe822a58413d76`.
PR #65 patch review: its cleanup trigger/unique-diff checks and validator guards are already present in current main; its old PLAN/STATUS handoff content is superseded by the current governance docs. No unique product implementation is being discarded.


## Post-snapshot reconciliation (2026-12-09)
- Issue #224 was created for dependency PR triage. At creation time, seven open Dependabot PRs (#78, #80, #81, #82, #83, #84, #86) were labelled `dependencies` and link to #224.
- PR #223 was opened from `chore/phase0-repository-sync`, links to Issue #222, and carries the Phase 0 inventory, repo map, docs-sync guard and governance changes.
- PR #79 was closed after exact-head Android CI proved Navigation Compose 2.10.2 and Lifecycle 2.11.0 require AGP 9.1.0+ and compileSdk 37+, while main remains AGP 8.13.0 / compileSdk 36. Preserved head: `0d66f457f15af29f9828cdc683444c14289d2cd2`.
- PR #85 was closed because Gradle Wrapper 9.9.3 cannot be merged independently with AGP 8.13.0. Preserved head: `9d934bd181cd0b420ab59a40b79a7f58f1d1b5e8`.
- PR #87 (AGP 9.5.3) and #88 (Kotlin 2.5.0) were closed as standalone toolchain updates with failing exact-head checks; they require one coordinated Gradle/AGP/Kotlin/SDK matrix. Preserved heads: `f4fb5bcde9390331b212fd19f3a2ebf7294ab05b`, `a757a774555d76004afca26c4b71ce760fe262dc`.
- Historical open state immediately after issue creation: 8 PRs (#223 plus #78, #80–#84 and #86) and 13 Issues (#222, #224 plus 11 pre-existing). PR #223 and PR #80 subsequently merged; current open state is 7 PRs / 13 issues. No branch was deleted.


## Post-snapshot issue inventory
| Issue | Labels | Milestone | Decision |
|---:|---|---|---|
| [#222](https://github.com/kian-irani/trader-apk-project/issues/222) | documentation, github_actions | none | Closed automatically by merged PR #223 on 2026-12-09 |
| [#224](https://github.com/kian-irani/trader-apk-project/issues/224) | dependencies | none | Keep open; tracks six remaining Dependabot PR refreshes |
| [#225](https://github.com/kian-irani/trader-apk-project/issues/225) | documentation, github_actions | none | Keep open until PR #226 merges and the next main cleanup run passes; then close |
Issue #4 received the existing `enhancement` label after the baseline snapshot. Current open state: 7 PRs and 13 issues; all 13 open issues have at least one label. Six dependency PRs link to #224; PR #226 tracks Issue #225. No milestone is assigned because milestone creation is owner-only in this integration.


## Additional legacy Dependabot policy branch
| Branch | PR | Verified state | Tip SHA | Decision |
|---|---:|---|---|---|
| `chore/disable-dependabot-automation` | [#202](https://github.com/kian-irani/trader-apk-project/pull/202) | PR closed unmerged; branch 1 ahead/17 behind; one-file diff deletes `.github/dependabot.yml` | `0a62809a0d67155c60f7ba17eebd6de961c38c07` | Preserve. This is a unique repository-policy change, not a routine dependency bump. Keep the current weekly config until the owner decides whether scheduled updates should stop; do not delete or merge this branch by assumption.


## PR #223 exact-head verification
- Head: `f3f0f50bf1bc097e550d018bfd5cb0ef73ae309c` — all six required workflow runs passed: CI `48204206737`, CodeQL `48204206705`, Documentation link check `48204206715`, Dependency Review `48204206702`, Web PWA Validation `48204206682`, Export artwork `48204206697`.
- CI job `147964012227` passed Room schema preflight, Native privacy/runtime/quality guards and `./gradlew --no-daemon -Proborazzi.test.verify=true testDebugUnitTest lintDebug assembleDebug`; Gradle reported BUILD SUCCESSFUL in 3m 15s. Roborazzi finalization completed successfully.
- CI subjobs Documentation sync guard `147964011809` and Legacy JS regression/workflow lint `147964012140` passed. This is exact-head validation; it does not claim physical-device QA.


## Post-merge reconciliation — 2026-12-09
| Item | Verified state | Decision |
|---|---|---|
| PR #223 | Merged squash as `8342b57e420c55077088baf0f1cccffacd81d55b`; exact source branch head `395613ca72262a626d9d5619fe30a369885559de`; Issue #222 closed | Record final branch SHA; branch deletion is owner-only because no delete-ref action is available |
| Issue #222 | Closed automatically by PR #223 | Complete |
| Issue #224 | Open, label `dependencies`; six open Dependabot PRs linked | Keep open until all six updates are refreshed and validated |
| Current open state | 7 PRs (#226, #227, #81–#84, #86), 13 issues, 125 branches | All open issues labelled; no milestones assigned (owner-only) |
| Main tree | 431 entries, 333 blobs, 98 directories; largest file 879,708 bytes; no file over 1 MiB | `docs/REPO_MAP.md` refreshed |
| Branch cleanup | Run `48205475168`: `Deleted 0; preserved 125` | Safe; no branch was deleted |
| Pages | Run `48205475148` succeeded and created deployment for main SHA `8342b57e`; environment URL reported | Owner should confirm public browser access and set repository homepage |
| Workflow configuration | All 14 workflow files have explicit permissions and concurrency groups | Keep; per-workflow last-10 history and security alert state require owner UI verification |

### Final branch tips and owner-side deletion
| Branch | Final tip SHA | Decision |
|---|---|---|
| `chore/phase0-repository-sync` | `395613ca72262a626d9d5619fe30a369885559de` | Fully merged through PR #223; safe to delete after this SHA is recorded (connector has no delete-ref action) |
| `maintenance/branch-hygiene-automation` | `e0e4cbfa131b218d9de8ee07ea253e64d81c3cc6` | Unique cleanup behavior is superseded by PR #184/current main; safe to delete after SHA record, but requires owner UI |
| `chore/disable-dependabot-automation` | `0a62809a0d67155c60f7ba17eebd6de961c38c07` | Preserve: unique policy change deleting Dependabot config; PR #202 closed unmerged pending owner decision |
| `maintenance/branch-hygiene-automation` and `chore/phase0-repository-sync` are the only branches identified as safe-to-delete in this snapshot; do not delete the policy or incompatible toolchain branches. |

PR #223 exact-head checks on `395613ca72262a626d9d5619fe30a369885559de`: CI `48204920915`, CodeQL `48204920940`, link check `48204920930`, dependency review `48204920941`, Web validation `48204920964`, artwork `48204920878` all PASS. CI subjobs docs-sync `147966396106` and legacy/workflow lint `147966395809` PASS. Main post-merge CI `48205475176`, CodeQL `48205475199`, docs links `48205475114`, Web validation `48205475281`, Pages `48205475148` and cleanup `48205475168` all PASS.


## PR #80 post-merge
- PR #80 merged at `02ddb492b5944fd80471fd7322352ee1fd568543`; source head `542d8200300a8d635094e32f7ac8c195eb275c50`.
- Exact-head runs: Web PWA `48205767212`, Documentation links `48205767220`, CodeQL `48205767187`, CI `48205767292`, Dependency Review `48205767384`, artwork `48205767265` — all PASS.
- Dependabot automatically removed the merged branch. Its final tip SHA is preserved above.
- Remaining open dependency PRs: #78, #81, #82, #83, #84 and #86 (six total), all linked to Issue #224.
- Main cleanup run `48206784999` failed with HTTP 404 because the already-merged Dependabot branch disappeared between inventory and comparison; log confirms no branch deletion occurred. PR #226 adds a guarded 404 skip and a validator assertion.


## Post-PR #80 cleanup race
- Main push run `48206784999` failed because the Dependabot `setup-python` branch was automatically removed after PR #80 merged, between branch inventory and compare. The log shows no branch was deleted by the workflow.
- PR #226 adds a `404` catch that logs and skips an already-removed branch, plus a validator regression guard. Do not treat the failed run as a branch deletion or data loss.
- PR #80 final head SHA `542d8200300a8d635094e32f7ac8c195eb275c50` is recorded; its branch was auto-deleted after merge. Remaining open dependency PRs are #78, #81, #82, #83, #84 and #86.


## Follow-up PR #226
- PR #226 links to Issue #225 and adds a guarded skip for HTTP 404 when a branch disappears after inventory, plus a validator regression assertion.
- Issue #225 remains open until the next main-push cleanup workflow succeeds. The failed run `48206784999` deleted zero branches.


## Follow-up audit branch preservation (2026-12-09)
- The inventory branch `chore/phase0-repository-sync` was subsequently advanced after its Phase 0 work had already been merged by PR #223. Its latest observed tip is `7f89259f78b58b1c87a8b524503d2f99d4bfd1ad` (created 2026-12-09T07:33:01Z). This SHA is recorded here before any cleanup action.
- The post-PR #223 follow-up branch `docs/post-phase0-merge-sync` (PR #226) contains the authoritative, newer reconciliation: it updates the same governance, STATUS, SYNC_REPORT and REPO_MAP surfaces with current main SHA `02ddb492b5944fd80471fd7322352ee1fd568543`, the newer 125-branch inventory, six remaining dependency PRs, and the stronger 404-safe branch cleanup validator. CODEOWNERS and PR-template changes are identical across the two branches. The older Phase 0 branch's remaining docs/workflow deltas are therefore superseded by PR #226; do not merge its stale inventory separately.
- Decision: preserve the latest tip SHA above in this audit, keep the branch until PR #226 is merged and current main confirms the newer inventory/guard, then delete only after verifying all unique content is superseded. No force-push or history rewrite.


## PR #227 — refreshed GitHub Script action update
| Item | Verified state | Decision |
|---|---|---|
| PR #227 | Open; branch `chore/deps-github-script-v9-refresh`; head `a29ab5f98aa17bb6b3f1e54234a792c3dbdfeada`; one-line update on current main | Keep pending exact-head CI and CodeQL |
| PR #78 | Closed; old head `cbac6a1d9eba06d78fc19fd612dfddbbafbac3ef` | Superseded by PR #227; old branch auto-cleaned after closure |
| Issue #224 | Updated scope: #81–#84, #86 and #227; PR #80 merged, #78 superseded | Keep open until dependency updates are reconciled |
| PR #227 current checks | CI `48254477568` pending; CodeQL `48254477526` pending; Docs `48254477461`, Dependency Review `48254477519`, Artwork `48254477511` passed | No merge before all required checks pass |
| Open inventory | 7 PRs (#226, #227, #81–#84, #86); 13 issues; 125 branches | Counts fetched live on 2026-12-09 |


## Exact branch/merge evidence after PR #242 — 2026-12-09

- Main after squash merge: `57822fcafa7e8f222178ace32770bdfbcd0c8efd`.
- PR #242: `test/mt5-zero-profit-out-of-order-main-sync-20261209`; exact head `9470907249f827f77f0fd8b43e952948792eec6f`; merge SHA `57822fcafa7e8f222178ace32770bdfbcd0c8efd`.
- Exact-head checks: Android CI `48280230799` PASS (unit tests, Android lint, Debug APK and Room schema artifacts); CodeQL `48280230340` PASS (Java/Kotlin and JavaScript/TypeScript); Documentation Link Check `48280230548` PASS; Dependency Review `48280230443` PASS; Artwork export `48280230426` PASS.
- Post-merge safe cleanup run `48280811167` PASS with 0 deleted / 85 preserved. The PR #242 source branch was preserved because this exact tip was not yet present in the committed inventory at execution time; it is recorded here for a future guarded cleanup run. No divergent or unreviewed branch is authorized for deletion.
- Post-merge CI run `48280811226` and CodeQL run `48280810963` were still running at the time this record was authored; do not mark them PASS until completed.


## Current branch-tip inventory — pre-cleanup snapshot (2026-12-09)

- Snapshot base main SHA: `8c2c37b6dde65da0119295b6c4f2fef4e254db84`.
- Live refs at capture: 88 (main + 87 topic refs). The temporary documentation audit branch `docs/phase-a-j-audit-and-branch-inventory-20261209` is intentionally excluded because this snapshot describes refs present before its own PR is merged.
- Each row records the exact current branch tip SHA returned by GitHub at capture time. This is the required exact-tip evidence for the safe cleanup guard, not authorization to delete every listed branch.
- Deletion remains restricted to the workflow policy: exact same-repository merged PR head to main with reachable merge commit, or a complete empty diff against main; branch must have no open PR, not be protected, and its tip must remain unchanged during the final recheck. Unique/diverged and policy branches are preserved.
- `chore/disable-dependabot-automation` is intentionally preserved pending the repository owner policy decision. Old dependency branches with unique or unreviewed content are also preserved unless the guard proves exact safe deletion.

| Branch | Exact tip SHA |
|---|---|
| chore/deps-github-script-v9-current-main | `8294d5c6d31fc13f23a707629ad22fe9f64fce8f` |
| chore/deps-github-script-v9-final | `c20c61c0dfb340108b8ab5db982b86214c415be9` |
| chore/deps-github-script-v9-refresh | `a29ab5f98aa17bb6b3f1e54234a792c3dbdfeada` |
| chore/deps-review-action-v5-refresh | `185055807dacf652503e5529da95f25a07b41076` |
| chore/deps-robolectric-4.18.1-refresh | `02dc3f18f6cbfd4a1abb655694ce35140c6fcbde` |
| chore/deps-setup-go-v7-refresh | `dae5dfc63510e1f5a9112afa88938798fb2296c6` |
| chore/deps-setup-java-v6-current-main | `4b3ce475ff27eaa1fe2d1b3a6682a64e40c144f3` |
| chore/deps-setup-java-v6-refresh | `9239c9ff28111ed0a1737d474166134e92a88d1a` |
| chore/disable-dependabot-automation | `0a62809a0d67155c60f7ba17eebd6de961c38c07` |
| chore/phase0-repository-sync | `7f89259f78b58b1c87a8b524503d2f99d4bfd1ad` |
| dependabot/github_actions/actions/setup-go-7 | `753f642526d37956a4938e98d89b2256802a66bb` |
| dependabot/github_actions/actions/setup-node-7 | `c84616201e89eae683c1df34ee3e1ff879ddbf93` |
| dependabot/gradle/gradle-wrapper-9.9.3 | `9d934bd181cd0b420ab59a40b79a7f58f1d1b5e8` |
| dependabot/gradle/org.jetbrains.kotlin.android-2.5.0 | `a757a774555d76004afca26c4b71ce760fe262dc` |
| docs/live-status-reconciliation-2026-12-07 | `e17383ee8861e60e7ac63949c488a3542dfc8f13` |
| docs/native14-runtime-and-qa-status | `64e0913c91758129e78e76943465d46e2385aba2` |
| docs/native-11-backup-navigation-status | `2cbda3ed037666060947bb31a8d40d852b6f7f25` |
| docs/native-11-recovery-status-main | `bc883885cac416094cb6f078cd314edcfb4aab7d` |
| docs/native-plan-roadmap-reconciliation-2026-12-08 | `860796e006d293c7f57e42a76e057d15d4b53c49` |
| docs/phase-26-finalize-handoff | `2f2beb942bb5a4d7509a6a26fc5238d3a9ce32fb` |
| docs/post-phase0-merge-sync | `a8741127ecff157f1c536daac2db34882b1e1f96` |
| docs/post-pr242-main-sync-20261209 | `7078c91a548aa1902eb52949ad01bb04af9f4457` |
| docs/post-pr244-status-and-font-attribution-20261209 | `a0ad2a384036ed9b3482b27691e27404f128e625` |
| docs/reconcile-after-health-connect-merge | `de7b37bd54c05787958d3f35da7a854934243c27` |
| docs/reconcile-main-after-pr209 | `040016a0e2dc8a04cfcd002ad0f9536f8d0a0e4d` |
| docs/reconcile-main-and-orphan-audit-20261209 | `2be5e39de2698fb7c3f496f9219c378f6f6d461a` |
| docs/reconcile-pr191-pr193-ci | `7283831c78d1c417e8d6b2dbd859e1510d384b78` |
| docs/reconcile-pr195-main-a392d6a | `86d0d1dd0776cd41e9a89faf04ff47c53b990fc8` |
| docs/repository-presentation-refresh | `f9448ecf38dbef0f04a2b9217ecd646784aebfb5` |
| docs/2026-12-08-integrate-ux-pr170-171 | `7a2530217a056c81c8cf7bdb7ffe015c585392f6` |
| docs-native14-qa-current | `58419d07dbdc649c9622557f356451dba95bb8c4` |
| docs-native14-qa-v2 | `2abd8459b9b23e076370d5ece538c9f9afbe4f99` |
| feat/android-native-ux-redesign | `c4b1f4c948af696a3953b037a52c44f358526cc4` |
| feat/native-05-dashboard-planner-checklist | `8d8bc978232e3dfd89feeefc4c05b4db5204fd8b` |
| feat/native-10-clear-reviewed-history | `86ffda3dd8b6d883c465788d8cf369df1991a27d` |
| feat/native-10-mt5-inbox | `5edeca8e4df5f39696648fe4c474c417e6232273` |
| feat/native-10-mt5-inbox-foundation | `f7bbd45cff91b52ecfd222120eb0c57057ca04b0` |
| feat/native-11-backup-crypto | `2799e10580e1a407f709b302d75119ed6778633a` |
| feat/native-11-crash-recovery | `770f143de91026d041d7a5e9da2553c3d8f753b1` |
| feat/native-11-crash-recovery-journal | `e107b8f819e51f70af074c2e315395dbde55ad4f` |
| feat/native-12-3-trade-account-currency | `dcc36284089def7216a087ad8399e40337287647` |
| feat/native-12-trade-analytics | `1baba6f1a4dc747b9a848527e288075e01e02304` |
| feat/native-14-retire-webview-runtime | `3b25a4e303f69ad6e9d93596c9e8614de9fe58f5` |
| feat/native-ux-finalization | `dedd408e2b0729a8bf6ee27217f6294cafa9334e` |
| feat/phase07-backup-restore | `4f6c6566549b330ee705eed47351bda09db33745` |
| feat/phase07-workout-storage | `67d91524e9f1db15eadec1b231953f1cf4340c86` |
| feat/phase07-workouts-ui-integration | `a0b6cce5554c3297b5db913e4b0665f8e6bd1092` |
| feat/ux-01-semantic-amoled-consolidated | `0b6ced646dd633534bfb485a005d71dc8d28a5e0` |
| feat/ux-01-semantic-theme-foundation | `35d8d81476ecda424fbc0d69c8375ec959e4a13a` |
| feat/ux-04-dashboard-bento | `47d0d23cdbdcb6d9590ad6e0e9936751bcd2590f` |
| feat/ux-05-trade-entry-polish | `9d681b2b9796c32f9e2f03acf1c1f19c66de503e` |
| feat/ux-06-daily-timeline | `138c42ba5d192c0884f46b2aa0000942b0fcc794` |
| feat/ux-07-accessibility-semantics | `0342b7114a2356bd6584adf1c89eb9d95b6a7707` |
| fix/cleanup-merged-pr-sha-guard-20261209 | `6d9f048cba618dea304e7ecb4756a14fdf89a5b3` |
| fix/docs-sync-api-batching-20261209 | `a5b931ebfbeef327c55745ca1b7f4a52bd1964f4` |
| fix/mt5-close-candidate-filter | `8e75970ac3d72666def1b48925b573d6c2869553` |
| fix/mt5-close-confirmation-context | `b8f1c4ad1e091ca6cc6b96f0b0ad1bf72ee39b73` |
| fix/mt5-order-actions-ui | `ce2f3fbfc9dea7361b414ff653437980eeb7e8d8` |
| fix/mt5-persistent-dedupe-2026-12-06 | `bc49271db8e0ee6ef1b98c7729f18c6c256116f3` |
| fix/pages-first-time-setup | `95f5d5a809e5cba5c3fbc7fb1b6eb67f5a300eb9` |
| fix/room-schema-snapshot-gate | `595a28778fdc32a304fe3d0159ad7214044d9fb8` |
| fix/squash-merged-branch-cleanup-guard-20261209 | `05ba7ad3279cf3903e1c06025744fbcfa46f38a7` |
| fix/today-loading-empty-state-20261209 | `ae1cc7bd6c20d9c8c05e43840344505dad78ea6e` |
| fix/ux01-amoled-baseline | `454d00b4cbbb4b2e874e8a718a04c024105b4d2d` |
| main | `8c2c37b6dde65da0119295b6c4f2fef4e254db84` |
| maintenance/branch-hygiene-automation | `e0e4cbfa131b218d9de8ee07ea253e64d81c3cc6` |
| native/native-08-tasks-events-finance | `eaf906cc4452ec27ea841c01ad805d181d978775` |
| native-10/review-edit-inbox-events | `ddaa92bbcd47dfdf79a7e26a8d037e996a04283e` |
| native-10/review-edit-inbox-events-main | `68d4b2d59836c94fe30a4bf83ed7036fb66a2470` |
| native-10/review-edit-inbox-events-main-v3 | `e4eaa6f75cc49040ae1123fca8cd509d45670b35` |
| native-10/review-edit-inbox-events-v2 | `f33e03ba54352f38e3fdebd2a13f41ae4db2bdec` |
| release/phase-7-v0.7.0-preview.1 | `17cca69c636b45499ab3fef734983c3ae01c829a` |
| release/phase-26-v0.26.0-preview.1 | `baf182ae0cab72599a6eb9f51c8cd50a9446edc8` |
| test/mt5-hedged-explicit-close-20261209 | `cb7aa51879561578b914f8b88c03719e707f4696` |
| test/mt5-parser-ambiguity-guards-20261209 | `2247a0665c5db163b7040ff5a2c71bec9ba9c13f` |
| test/mt5-zero-profit-out-of-order-20261209 | `419e0bb062642ce40a905ff9ab520cd46b70288d` |
| test/native-10-mt5-review-validation | `d89a1cc19898bea0b4cbb2a994dfdc0aa799c898` |
| test/native-trade-validation-ui-20261208 | `c3942ba7261976e8f31661747bfb8d8ca4debff2` |
| test/settings-font-attribution-regression-20261209 | `3a2d51013b3080459d63b9f28ca67df9f96a284b` |
| test/today-enabled-module-entrypoints-20261209 | `d58c81325b9aea6d7e3cf578e67a5044fba1e86c` |
| ux/ux-00-font-assets | `8dfced09fc7969b2c1734df9d43004e431000c73` |
| ux/ux-00-golden-baselines | `ee0b4e60d64514e7e0e17fac6126118c4405ab85` |
| ux/ux-00-screenshot-baselines | `77af0f0c91d041b5962df2ea5d99274f0c3d0ef8` |
| ux/ux-00-screenshot-baselines-main | `e2ce1f99a0cd45688b0b356c7bee6816e2985843` |
| ux/ux-01-semantic-design-system | `4c10eb9c4f3aeb068d5d1dc6303fe5d997eeb819` |
| ux/ux-01-semantic-design-system-current | `b3d58ec3e66cc2175fc81156db6dec335782001b` |
| work/native15-preview-release-hardening-20261208 | `491e16db893d9c06008bdfe96a7a818ebd4d27a2` |
| work/native-health-connect-schema-v6 | `31d2138a7e387f9961692b102373a7184baf2159` |

### Post-merge cleanup follow-up
- Safe cleanup run `48297258384` on main `8c2c37b6dde65da0119295b6c4f2fef4e254db84` completed successfully with `Deleted 0; preserved 88`, because the previous committed inventory did not contain these exact current tips.
- After this snapshot merges, verify the next push-triggered cleanup run. Record exact deleted and preserved counts from its job log; do not infer deletion from a successful workflow conclusion alone.


## Current exact branch-tip inventory — post PR #248 (2026-12-09)

- Main SHA at snapshot: `0059ce155225de7efba2990a7e398fd876798cc4`.
- The snapshot lists 74 refs (main + 73 topic refs) captured from GitHub after PR #248 merged. The documentation PR branch `docs/post-pr248-phase-bc-and-branch-cleanup-20261209` is excluded because its tip changes as this inventory is written.
- Every row records the exact tip SHA returned by GitHub at capture time. This is eligibility evidence only, not blanket authorization for deletion.
- Safe deletion still requires the workflow's exact recorded tip SHA, no open PR, not protected, same unchanged tip at final recheck, and either a same-repository merged PR whose merge commit is reachable from main or a fully empty diff. Diverged/unique branches are preserved.
- Intentionally preserved for owner policy: `chore/disable-dependabot-automation` (unique change removes `.github/dependabot.yml`); also preserve dependency candidates with ahead commits until reviewed for compatibility.

| Branch | Exact tip SHA |
|---|---|
| chore/deps-github-script-v9-final | `c20c61c0dfb340108b8ab5db982b86214c415be9` |
| chore/deps-github-script-v9-refresh | `a29ab5f98aa17bb6b3f1e54234a792c3dbdfeada` |
| chore/deps-setup-java-v6-refresh | `9239c9ff28111ed0a1737d474166134e92a88d1a` |
| chore/disable-dependabot-automation | `0a62809a0d67155c60f7ba17eebd6de961c38c07` |
| chore/phase0-repository-sync | `7f89259f78b58b1c87a8b524503d2f99d4bfd1ad` |
| dependabot/github_actions/actions/setup-go-7 | `753f642526d37956a4938e98d89b2256802a66bb` |
| dependabot/gradle/gradle-wrapper-9.9.3 | `9d934bd181cd0b420ab59a40b79a7f58f1d1b5e8` |
| dependabot/gradle/org.jetbrains.kotlin.android-2.5.0 | `a757a774555d76004afca26c4b71ce760fe262dc` |
| docs/live-status-reconciliation-2026-12-07 | `e17383ee8861e60e7ac63949c488a3542dfc8f13` |
| docs/native14-runtime-and-qa-status | `64e0913c91758129e78e76943465d46e2385aba2` |
| docs/native-11-backup-navigation-status | `2cbda3ed037666060947bb31a8d40d852b6f7f25` |
| docs/native-11-recovery-status-main | `bc883885cac416094cb6f078cd314edcfb4aab7d` |
| docs/native-plan-roadmap-reconciliation-2026-12-08 | `860796e006d293c7f57e42a76e057d15d4b53c49` |
| docs/phase-26-finalize-handoff | `2f2beb942bb5a4d7509a6a26fc5238d3a9ce32fb` |
| docs/phase-a-j-audit-and-branch-inventory-20261209 | `4f874f139eba43939fb1dbd036eb5fa7b6094314` |
| docs/reconcile-after-health-connect-merge | `de7b37bd54c05787958d3f35da7a854934243c27` |
| docs/reconcile-main-after-pr209 | `040016a0e2dc8a04cfcd002ad0f9536f8d0a0e4d` |
| docs/reconcile-main-and-orphan-audit-20261209 | `2be5e39de2698fb7c3f496f9219c378f6f6d461a` |
| docs/reconcile-pr191-pr193-ci | `7283831c78d1c417e8d6b2dbd859e1510d384b78` |
| docs/reconcile-pr195-main-a392d6a | `86d0d1dd0776cd41e9a89faf04ff47c53b990fc8` |
| docs/repository-presentation-refresh | `f9448ecf38dbef0f04a2b9217ecd646784aebfb5` |
| docs/2026-12-08-integrate-ux-pr170-171 | `7a2530217a056c81c8cf7bdb7ffe015c585392f6` |
| docs-native14-qa-current | `58419d07dbdc649c9622557f356451dba95bb8c4` |
| docs-native14-qa-v2 | `2abd8459b9b23e076370d5ece538c9f9afbe4f99` |
| feat/android-native-ux-redesign | `c4b1f4c948af696a3953b037a52c44f358526cc4` |
| feat/native-05-dashboard-planner-checklist | `8d8bc978232e3dfd89feeefc4c05b4db5204fd8b` |
| feat/native-10-clear-reviewed-history | `86ffda3dd8b6d883c465788d8cf369df1991a27d` |
| feat/native-10-mt5-inbox | `5edeca8e4df5f39696648fe4c474c417e6232273` |
| feat/native-10-mt5-inbox-foundation | `f7bbd45cff91b52ecfd222120eb0c57057ca04b0` |
| feat/native-11-backup-crypto | `2799e10580e1a407f709b302d75119ed6778633a` |
| feat/native-11-crash-recovery | `770f143de91026d041d7a5e9da2553c3d8f753b1` |
| feat/native-11-crash-recovery-journal | `e107b8f819e51f70af074c2e315395dbde55ad4f` |
| feat/native-12-3-trade-account-currency | `dcc36284089def7216a087ad8399e40337287647` |
| feat/native-12-trade-analytics | `1baba6f1a4dc747b9a848527e288075e01e02304` |
| feat/native-14-retire-webview-runtime | `3b25a4e303f69ad6e9d93596c9e8614de9fe58f5` |
| feat/native-ux-finalization | `dedd408e2b0729a8bf6ee27217f6294cafa9334e` |
| feat/phase07-backup-restore | `4f6c6566549b330ee705eed47351bda09db33745` |
| feat/phase07-workout-storage | `67d91524e9f1db15eadec1b231953f1cf4340c86` |
| feat/phase07-workouts-ui-integration | `a0b6cce5554c3297b5db913e4b0665f8e6bd1092` |
| feat/ux-01-semantic-amoled-consolidated | `0b6ced646dd633534bfb485a005d71dc8d28a5e0` |
| feat/ux-01-semantic-theme-foundation | `35d8d81476ecda424fbc0d69c8375ec959e4a13a` |
| feat/ux-04-dashboard-bento | `47d0d23cdbdcb6d9590ad6e0e9936751bcd2590f` |
| feat/ux-05-trade-entry-polish | `9d681b2b9796c32f9e2f03acf1c1f19c66de503e` |
| feat/ux-06-daily-timeline | `138c42ba5d192c0884f46b2aa0000942b0fcc794` |
| feat/ux-07-accessibility-semantics | `0342b7114a2356bd6584adf1c89eb9d95b6a7707` |
| fix/cleanup-merged-pr-sha-guard-20261209 | `6d9f048cba618dea304e7ecb4756a14fdf89a5b3` |
| fix/independent-life-wellness-modules-20261209 | `2d33b47e01c7d4262eee62fe52adce4dec739681` |
| fix/mt5-close-candidate-filter | `8e75970ac3d72666def1b48925b573d6c2869553` |
| fix/mt5-close-confirmation-context | `b8f1c4ad1e091ca6cc6b96f0b0ad1bf72ee39b73` |
| fix/mt5-order-actions-ui | `ce2f3fbfc9dea7361b414ff653437980eeb7e8d8` |
| fix/mt5-persistent-dedupe-2026-12-06 | `bc49271db8e0ee6ef1b98c7729f18c6c256116f3` |
| fix/pages-first-time-setup | `95f5d5a809e5cba5c3fbc7fb1b6eb67f5a300eb9` |
| fix/room-schema-snapshot-gate | `595a28778fdc32a304fe3d0159ad7214044d9fb8` |
| fix/ux01-amoled-baseline | `454d00b4cbbb4b2e874e8a718a04c024105b4d2d` |
| main | `0059ce155225de7efba2990a7e398fd876798cc4` |
| maintenance/branch-hygiene-automation | `e0e4cbfa131b218d9de8ee07ea253e64d81c3cc6` |
| native/native-08-tasks-events-finance | `eaf906cc4452ec27ea841c01ad805d181d978775` |
| native-10/review-edit-inbox-events | `ddaa92bbcd47dfdf79a7e26a8d037e996a04283e` |
| native-10/review-edit-inbox-events-main | `68d4b2d59836c94fe30a4bf83ed7036fb66a2470` |
| native-10/review-edit-inbox-events-main-v3 | `e4eaa6f75cc49040ae1123fca8cd509d45670b35` |
| native-10/review-edit-inbox-events-v2 | `f33e03ba54352f38e3fdebd2a13f41ae4db2bdec` |
| release/phase-7-v0.7.0-preview.1 | `17cca69c636b45499ab3fef734983c3ae01c829a` |
| release/phase-26-v0.26.0-preview.1 | `baf182ae0cab72599a6eb9f51c8cd50a9446edc8` |
| test/mt5-zero-profit-out-of-order-20261209 | `419e0bb062642ce40a905ff9ab520cd46b70288d` |
| test/native-10-mt5-review-validation | `d89a1cc19898bea0b4cbb2a994dfdc0aa799c898` |
| test/native-trade-validation-ui-20261208 | `c3942ba7261976e8f31661747bfb8d8ca4debff2` |
| ux/ux-00-font-assets | `8dfced09fc7969b2c1734df9d43004e431000c73` |
| ux/ux-00-golden-baselines | `ee0b4e60d64514e7e0e17fac6126118c4405ab85` |
| ux/ux-00-screenshot-baselines | `77af0f0c91d041b5962df2ea5d99274f0c3d0ef8` |
| ux/ux-00-screenshot-baselines-main | `e2ce1f99a0cd45688b0b356c7bee6816e2985843` |
| ux/ux-01-semantic-design-system | `4c10eb9c4f3aeb068d5d1dc6303fe5d997eeb819` |
| ux/ux-01-semantic-design-system-current | `b3d58ec3e66cc2175fc81156db6dec335782001b` |
| work/native15-preview-release-hardening-20261208 | `491e16db893d9c06008bdfe96a7a818ebd4d27a2` |
| work/native-health-connect-schema-v6 | `31d2138a7e387f9961692b102373a7184baf2159` |

### Post-PR #248 cleanup result
- Safe cleanup run `48300532638` completed with `Deleted 0; preserved 74`; its source snapshot preceded the current inventory, so the exact tips of PR #247 documentation branch and PR #248 feature branch were intentionally not present in the SHA guard.
- After this current snapshot merges, verify the next push-triggered cleanup job. It should delete only branches now proven fully merged (including PR #247/#248 topic branches) and preserve all diverged/unique/open-PR/policy branches.
- Previous cleanup run `48299182537`: `Deleted 16; preserved 73`; see exact per-branch log recorded in the PR #247 audit.


## Current exact branch-tip inventory — post PR #249 (2026-12-09)

- Main SHA at snapshot: `9e37465022c5d9fb6cec40833c9892247cf714d3`.
- This snapshot records 73 refs (main + 72 topic refs) after cleanup run `48301797768`. The current documentation branch `docs/post-pr249-ci-cleanup-reconciliation-20261209` is excluded to avoid a self-referential moving tip.
- Each row is the exact current branch tip SHA returned by GitHub at capture time. The snapshot is eligibility evidence only, not blanket deletion authorization.
- Safe deletion still requires exact recorded tip SHA, no open PR, not protected, unchanged final tip, and a same-repository merged PR whose merge commit is reachable from main or a fully empty diff. Diverged/unique branches are preserved.
- Intentionally retained for owner policy: `chore/disable-dependabot-automation` (unique change removes `.github/dependabot.yml`). Dependency branches with unique changes ahead of main remain preserved for compatibility review.

| Branch | Exact tip SHA |
|---|---|
| chore/deps-github-script-v9-final | `c20c61c0dfb340108b8ab5db982b86214c415be9` |
| chore/deps-github-script-v9-refresh | `a29ab5f98aa17bb6b3f1e54234a792c3dbdfeada` |
| chore/deps-setup-java-v6-refresh | `9239c9ff28111ed0a1737d474166134e92a88d1a` |
| chore/disable-dependabot-automation | `0a62809a0d67155c60f7ba17eebd6de961c38c07` |
| chore/phase0-repository-sync | `7f89259f78b58b1c87a8b524503d2f99d4bfd1ad` |
| dependabot/github_actions/actions/setup-go-7 | `753f642526d37956a4938e98d89b2256802a66bb` |
| dependabot/gradle/gradle-wrapper-9.9.3 | `9d934bd181cd0b420ab59a40b79a7f58f1d1b5e8` |
| dependabot/gradle/org.jetbrains.kotlin.android-2.5.0 | `a757a774555d76004afca26c4b71ce760fe262dc` |
| docs/live-status-reconciliation-2026-12-07 | `e17383ee8861e60e7ac63949c488a3542dfc8f13` |
| docs/native14-runtime-and-qa-status | `64e0913c91758129e78e76943465d46e2385aba2` |
| docs/native-11-backup-navigation-status | `2cbda3ed037666060947bb31a8d40d852b6f7f25` |
| docs/native-11-recovery-status-main | `bc883885cac416094cb6f078cd314edcfb4aab7d` |
| docs/native-plan-roadmap-reconciliation-2026-12-08 | `860796e006d293c7f57e42a76e057d15d4b53c49` |
| docs/phase-26-finalize-handoff | `2f2beb942bb5a4d7509a6a26fc5238d3a9ce32fb` |
| docs/post-pr248-phase-bc-and-branch-cleanup-20261209 | `a46dd948c384d1100562fd7a60f85f8d9c7033a3` |
| docs/reconcile-after-health-connect-merge | `de7b37bd54c05787958d3f35da7a854934243c27` |
| docs/reconcile-main-after-pr209 | `040016a0e2dc8a04cfcd002ad0f9536f8d0a0e4d` |
| docs/reconcile-main-and-orphan-audit-20261209 | `2be5e39de2698fb7c3f496f9219c378f6f6d461a` |
| docs/reconcile-pr191-pr193-ci | `7283831c78d1c417e8d6b2dbd859e1510d384b78` |
| docs/reconcile-pr195-main-a392d6a | `86d0d1dd0776cd41e9a89faf04ff47c53b990fc8` |
| docs/repository-presentation-refresh | `f9448ecf38dbef0f04a2b9217ecd646784aebfb5` |
| docs/2026-12-08-integrate-ux-pr170-171 | `7a2530217a056c81c8cf7bdb7ffe015c585392f6` |
| docs-native14-qa-current | `58419d07dbdc649c9622557f356451dba95bb8c4` |
| docs-native14-qa-v2 | `2abd8459b9b23e076370d5ece538c9f9afbe4f99` |
| feat/android-native-ux-redesign | `c4b1f4c948af696a3953b037a52c44f358526cc4` |
| feat/native-05-dashboard-planner-checklist | `8d8bc978232e3dfd89feeefc4c05b4db5204fd8b` |
| feat/native-10-clear-reviewed-history | `86ffda3dd8b6d883c465788d8cf369df1991a27d` |
| feat/native-10-mt5-inbox | `5edeca8e4df5f39696648fe4c474c417e6232273` |
| feat/native-10-mt5-inbox-foundation | `f7bbd45cff91b52ecfd222120eb0c57057ca04b0` |
| feat/native-11-backup-crypto | `2799e10580e1a407f709b302d75119ed6778633a` |
| feat/native-11-crash-recovery | `770f143de91026d041d7a5e9da2553c3d8f753b1` |
| feat/native-11-crash-recovery-journal | `e107b8f819e51f70af074c2e315395dbde55ad4f` |
| feat/native-12-3-trade-account-currency | `dcc36284089def7216a087ad8399e40337287647` |
| feat/native-12-trade-analytics | `1baba6f1a4dc747b9a848527e288075e01e02304` |
| feat/native-14-retire-webview-runtime | `3b25a4e303f69ad6e9d93596c9e8614de9fe58f5` |
| feat/native-ux-finalization | `dedd408e2b0729a8bf6ee27217f6294cafa9334e` |
| feat/phase07-backup-restore | `4f6c6566549b330ee705eed47351bda09db33745` |
| feat/phase07-workout-storage | `67d91524e9f1db15eadec1b231953f1cf4340c86` |
| feat/phase07-workouts-ui-integration | `a0b6cce5554c3297b5db913e4b0665f8e6bd1092` |
| feat/ux-01-semantic-amoled-consolidated | `0b6ced646dd633534bfb485a005d71dc8d28a5e0` |
| feat/ux-01-semantic-theme-foundation | `35d8d81476ecda424fbc0d69c8375ec959e4a13a` |
| feat/ux-04-dashboard-bento | `47d0d23cdbdcb6d9590ad6e0e9936751bcd2590f` |
| feat/ux-05-trade-entry-polish | `9d681b2b9796c32f9e2f03acf1c1f19c66de503e` |
| feat/ux-06-daily-timeline | `138c42ba5d192c0884f46b2aa0000942b0fcc794` |
| feat/ux-07-accessibility-semantics | `0342b7114a2356bd6584adf1c89eb9d95b6a7707` |
| fix/cleanup-merged-pr-sha-guard-20261209 | `6d9f048cba618dea304e7ecb4756a14fdf89a5b3` |
| fix/mt5-close-candidate-filter | `8e75970ac3d72666def1b48925b573d6c2869553` |
| fix/mt5-close-confirmation-context | `b8f1c4ad1e091ca6cc6b96f0b0ad1bf72ee39b73` |
| fix/mt5-order-actions-ui | `ce2f3fbfc9dea7361b414ff653437980eeb7e8d8` |
| fix/mt5-persistent-dedupe-2026-12-06 | `bc49271db8e0ee6ef1b98c7729f18c6c256116f3` |
| fix/pages-first-time-setup | `95f5d5a809e5cba5c3fbc7fb1b6eb67f5a300eb9` |
| fix/room-schema-snapshot-gate | `595a28778fdc32a304fe3d0159ad7214044d9fb8` |
| fix/ux01-amoled-baseline | `454d00b4cbbb4b2e874e8a718a04c024105b4d2d` |
| main | `9e37465022c5d9fb6cec40833c9892247cf714d3` |
| maintenance/branch-hygiene-automation | `e0e4cbfa131b218d9de8ee07ea253e64d81c3cc6` |
| native/native-08-tasks-events-finance | `eaf906cc4452ec27ea841c01ad805d181d978775` |
| native-10/review-edit-inbox-events | `ddaa92bbcd47dfdf79a7e26a8d037e996a04283e` |
| native-10/review-edit-inbox-events-main | `68d4b2d59836c94fe30a4bf83ed7036fb66a2470` |
| native-10/review-edit-inbox-events-main-v3 | `e4eaa6f75cc49040ae1123fca8cd509d45670b35` |
| native-10/review-edit-inbox-events-v2 | `f33e03ba54352f38e3fdebd2a13f41ae4db2bdec` |
| release/phase-7-v0.7.0-preview.1 | `17cca69c636b45499ab3fef734983c3ae01c829a` |
| release/phase-26-v0.26.0-preview.1 | `baf182ae0cab72599a6eb9f51c8cd50a9446edc8` |
| test/mt5-zero-profit-out-of-order-20261209 | `419e0bb062642ce40a905ff9ab520cd46b70288d` |
| test/native-10-mt5-review-validation | `d89a1cc19898bea0b4cbb2a994dfdc0aa799c898` |
| test/native-trade-validation-ui-20261208 | `c3942ba7261976e8f31661747bfb8d8ca4debff2` |
| ux/ux-00-font-assets | `8dfced09fc7969b2c1734df9d43004e431000c73` |
| ux/ux-00-golden-baselines | `ee0b4e60d64514e7e0e17fac6126118c4405ab85` |
| ux/ux-00-screenshot-baselines | `77af0f0c91d041b5962df2ea5d99274f0c3d0ef8` |
| ux/ux-00-screenshot-baselines-main | `e2ce1f99a0cd45688b0b356c7bee6816e2985843` |
| ux/ux-01-semantic-design-system | `4c10eb9c4f3aeb068d5d1dc6303fe5d997eeb819` |
| ux/ux-01-semantic-design-system-current | `b3d58ec3e66cc2175fc81156db6dec335782001b` |
| work/native15-preview-release-hardening-20261208 | `491e16db893d9c06008bdfe96a7a818ebd4d27a2` |
| work/native-health-connect-schema-v6 | `31d2138a7e387f9961692b102373a7184baf2159` |

### Post-PR #249 cleanup evidence
- Run `48301797768` completed successfully: `Deleted 2; preserved 73`.
- Exact deleted branches: `docs/phase-a-j-audit-and-branch-inventory-20261209` (PR #247; tip `4f874f139eba43939fb1dbd036eb5fa7b6094314`; merge `d84c27e7074c4d7198d9fa082c546a18619e0cc6`) and `fix/independent-life-wellness-modules-20261209` (PR #248; tip `2d33b47e01c7d4262eee62fe52adce4dec739681`; merge `0059ce155225de7efba2990a7e398fd876798cc4`).
- The merged PR #249 branch is recorded in this snapshot for deletion in the next safe cleanup after this documentation PR merges; all divergent/unique work stays preserved.


## Current exact-tip inventory after PR #251 — 2026-12-09

- Main SHA: `ccca8a0dcfc711b043f7dab3b975bad7939cb6fd`.
- Branches returned by GitHub REST API at inventory time: 75; open PRs at final review: 1 (#252); open issues (excluding PRs): 11. The inventory below lists 74 other refs; this documentation branch is deliberately excluded to avoid a self-referential tip SHA.
- This snapshot records the exact tip SHA for every branch except the current documentation branch itself. Its tip changes with each documentation commit, so it is intentionally excluded. Recording a tip is not authorization for deletion; unique/diverged branches remain protected by the workflow's merge/empty-diff and unchanged-tip checks.
- PR #251 topic branch: `test/life-wellness-screens-without-planner-20261209` at `9a169219de474f6aefd71b01bd3d21daf0616b0c`; merged via squash commit `ccca8a0dcfc711b043f7dab3b975bad7939cb6fd`.

| Branch | Tip SHA | PR association / decision |
|---|---|---|
| `chore/deps-github-script-v9-final` | `c20c61c0dfb340108b8ab5db982b86214c415be9` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `chore/deps-github-script-v9-refresh` | `a29ab5f98aa17bb6b3f1e54234a792c3dbdfeada` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `chore/deps-setup-java-v6-refresh` | `9239c9ff28111ed0a1737d474166134e92a88d1a` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `chore/disable-dependabot-automation` | `0a62809a0d67155c60f7ba17eebd6de961c38c07` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `chore/phase0-repository-sync` | `7f89259f78b58b1c87a8b524503d2f99d4bfd1ad` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `dependabot/github_actions/actions/setup-go-7` | `753f642526d37956a4938e98d89b2256802a66bb` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `dependabot/gradle/gradle-wrapper-9.9.3` | `9d934bd181cd0b420ab59a40b79a7f58f1d1b5e8` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `dependabot/gradle/org.jetbrains.kotlin.android-2.5.0` | `a757a774555d76004afca26c4b71ce760fe262dc` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/live-status-reconciliation-2026-12-07` | `e17383ee8861e60e7ac63949c488a3542dfc8f13` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/native14-runtime-and-qa-status` | `64e0913c91758129e78e76943465d46e2385aba2` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/native-11-backup-navigation-status` | `2cbda3ed037666060947bb31a8d40d852b6f7f25` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/native-11-recovery-status-main` | `bc883885cac416094cb6f078cd314edcfb4aab7d` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/native-plan-roadmap-reconciliation-2026-12-08` | `860796e006d293c7f57e42a76e057d15d4b53c49` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/phase-26-finalize-handoff` | `2f2beb942bb5a4d7509a6a26fc5238d3a9ce32fb` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/post-pr249-ci-cleanup-reconciliation-20261209` | `10704349ce334d00abe34719d1620519b66d8881` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/reconcile-after-health-connect-merge` | `de7b37bd54c05787958d3f35da7a854934243c27` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/reconcile-main-after-pr209` | `040016a0e2dc8a04cfcd002ad0f9536f8d0a0e4d` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/reconcile-main-and-orphan-audit-20261209` | `2be5e39de2698fb7c3f496f9219c378f6f6d461a` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/reconcile-pr191-pr193-ci` | `7283831c78d1c417e8d6b2dbd859e1510d384b78` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/reconcile-pr195-main-a392d6a` | `86d0d1dd0776cd41e9a89faf04ff47c53b990fc8` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/repository-presentation-refresh` | `f9448ecf38dbef0f04a2b9217ecd646784aebfb5` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs/2026-12-08-integrate-ux-pr170-171` | `7a2530217a056c81c8cf7bdb7ffe015c585392f6` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs-native14-qa-current` | `58419d07dbdc649c9622557f356451dba95bb8c4` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `docs-native14-qa-v2` | `2abd8459b9b23e076370d5ece538c9f9afbe4f99` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/android-native-ux-redesign` | `c4b1f4c948af696a3953b037a52c44f358526cc4` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/native-05-dashboard-planner-checklist` | `8d8bc978232e3dfd89feeefc4c05b4db5204fd8b` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/native-10-clear-reviewed-history` | `86ffda3dd8b6d883c465788d8cf369df1991a27d` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/native-10-mt5-inbox` | `5edeca8e4df5f39696648fe4c474c417e6232273` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/native-10-mt5-inbox-foundation` | `f7bbd45cff91b52ecfd222120eb0c57057ca04b0` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/native-11-backup-crypto` | `2799e10580e1a407f709b302d75119ed6778633a` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/native-11-crash-recovery` | `770f143de91026d041d7a5e9da2553c3d8f753b1` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/native-11-crash-recovery-journal` | `e107b8f819e51f70af074c2e315395dbde55ad4f` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/native-12-3-trade-account-currency` | `dcc36284089def7216a087ad8399e40337287647` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/native-12-trade-analytics` | `1baba6f1a4dc747b9a848527e288075e01e02304` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/native-14-retire-webview-runtime` | `3b25a4e303f69ad6e9d93596c9e8614de9fe58f5` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/native-ux-finalization` | `dedd408e2b0729a8bf6ee27217f6294cafa9334e` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/phase07-backup-restore` | `4f6c6566549b330ee705eed47351bda09db33745` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/phase07-workout-storage` | `67d91524e9f1db15eadec1b231953f1cf4340c86` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/phase07-workouts-ui-integration` | `a0b6cce5554c3297b5db913e4b0665f8e6bd1092` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/ux-01-semantic-amoled-consolidated` | `0b6ced646dd633534bfb485a005d71dc8d28a5e0` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/ux-01-semantic-theme-foundation` | `35d8d81476ecda424fbc0d69c8375ec959e4a13a` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/ux-04-dashboard-bento` | `47d0d23cdbdcb6d9590ad6e0e9936751bcd2590f` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/ux-05-trade-entry-polish` | `9d681b2b9796c32f9e2f03acf1c1f19c66de503e` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/ux-06-daily-timeline` | `138c42ba5d192c0884f46b2aa0000942b0fcc794` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `feat/ux-07-accessibility-semantics` | `0342b7114a2356bd6584adf1c89eb9d95b6a7707` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `fix/cleanup-merged-pr-sha-guard-20261209` | `6d9f048cba618dea304e7ecb4756a14fdf89a5b3` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `fix/mt5-close-candidate-filter` | `8e75970ac3d72666def1b48925b573d6c2869553` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `fix/mt5-close-confirmation-context` | `b8f1c4ad1e091ca6cc6b96f0b0ad1bf72ee39b73` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `fix/mt5-order-actions-ui` | `ce2f3fbfc9dea7361b414ff653437980eeb7e8d8` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `fix/mt5-persistent-dedupe-2026-12-06` | `bc49271db8e0ee6ef1b98c7729f18c6c256116f3` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `fix/pages-first-time-setup` | `95f5d5a809e5cba5c3fbc7fb1b6eb67f5a300eb9` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `fix/room-schema-snapshot-gate` | `595a28778fdc32a304fe3d0159ad7214044d9fb8` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `fix/ux01-amoled-baseline` | `454d00b4cbbb4b2e874e8a718a04c024105b4d2d` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `main` | `ccca8a0dcfc711b043f7dab3b975bad7939cb6fd` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `maintenance/branch-hygiene-automation` | `e0e4cbfa131b218d9de8ee07ea253e64d81c3cc6` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `native/native-08-tasks-events-finance` | `eaf906cc4452ec27ea841c01ad805d181d978775` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `native-10/review-edit-inbox-events` | `ddaa92bbcd47dfdf79a7e26a8d037e996a04283e` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `native-10/review-edit-inbox-events-main` | `68d4b2d59836c94fe30a4bf83ed7036fb66a2470` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `native-10/review-edit-inbox-events-main-v3` | `e4eaa6f75cc49040ae1123fca8cd509d45670b35` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `native-10/review-edit-inbox-events-v2` | `f33e03ba54352f38e3fdebd2a13f41ae4db2bdec` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `release/phase-7-v0.7.0-preview.1` | `17cca69c636b45499ab3fef734983c3ae01c829a` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `release/phase-26-v0.26.0-preview.1` | `baf182ae0cab72599a6eb9f51c8cd50a9446edc8` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `test/life-wellness-screens-without-planner-20261209` | `9a169219de474f6aefd71b01bd3d21daf0616b0c` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `test/mt5-zero-profit-out-of-order-20261209` | `419e0bb062642ce40a905ff9ab520cd46b70288d` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `test/native-10-mt5-review-validation` | `d89a1cc19898bea0b4cbb2a994dfdc0aa799c898` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `test/native-trade-validation-ui-20261208` | `c3942ba7261976e8f31661747bfb8d8ca4debff2` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `ux/ux-00-font-assets` | `8dfced09fc7969b2c1734df9d43004e431000c73` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `ux/ux-00-golden-baselines` | `ee0b4e60d64514e7e0e17fac6126118c4405ab85` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `ux/ux-00-screenshot-baselines` | `77af0f0c91d041b5962df2ea5d99274f0c3d0ef8` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `ux/ux-00-screenshot-baselines-main` | `e2ce1f99a0cd45688b0b356c7bee6816e2985843` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `ux/ux-01-semantic-design-system` | `4c10eb9c4f3aeb068d5d1dc6303fe5d997eeb819` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `ux/ux-01-semantic-design-system-current` | `b3d58ec3e66cc2175fc81156db6dec335782001b` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `work/native15-preview-release-hardening-20261208` | `491e16db893d9c06008bdfe96a7a818ebd4d27a2` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |
| `work/native-health-connect-schema-v6` | `31d2138a7e387f9961692b102373a7184baf2159` | Current tip captured 2026-12-09; deletion remains subject to safe-cleanup policy |


## Exact branch inventory after PR #252 merge and safe cleanup — 2026-12-09

- Main SHA: `af48b4f9b01836dfed975332181516c2d27653b2`.
- Branches returned by GitHub REST API: 74; open PRs: 0; open non-PR issues: 11.
- This snapshot records 73 branch tips other than the current documentation branch `docs/post-pr252-main-sync-20261209`; that branch is excluded to avoid a self-referential tip SHA and will be included in the next post-merge snapshot.
- Safe cleanup run `48308431941` completed successfully: deleted exactly 2 squash-merged branches (PR #250 and PR #251) and preserved 73 refs. It preserved all diverged/unique branches after exact-tip and merge-containment checks.
- PR #252 head `52394294e02cb25e102010b2700fc7affcadcb2b` merged to main as `af48b4f9b01836dfed975332181516c2d27653b2`.

| Branch | Exact tip SHA | Decision |
|---|---|---|
| `chore/deps-github-script-v9-final` | `c20c61c0dfb340108b8ab5db982b86214c415be9` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `chore/deps-github-script-v9-refresh` | `a29ab5f98aa17bb6b3f1e54234a792c3dbdfeada` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `chore/deps-setup-java-v6-refresh` | `9239c9ff28111ed0a1737d474166134e92a88d1a` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `chore/disable-dependabot-automation` | `0a62809a0d67155c60f7ba17eebd6de961c38c07` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `chore/phase0-repository-sync` | `7f89259f78b58b1c87a8b524503d2f99d4bfd1ad` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `dependabot/github_actions/actions/setup-go-7` | `753f642526d37956a4938e98d89b2256802a66bb` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `dependabot/gradle/gradle-wrapper-9.9.3` | `9d934bd181cd0b420ab59a40b79a7f58f1d1b5e8` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `dependabot/gradle/org.jetbrains.kotlin.android-2.5.0` | `a757a774555d76004afca26c4b71ce760fe262dc` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/live-status-reconciliation-2026-12-07` | `e17383ee8861e60e7ac63949c488a3542dfc8f13` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/native14-runtime-and-qa-status` | `64e0913c91758129e78e76943465d46e2385aba2` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/native-11-backup-navigation-status` | `2cbda3ed037666060947bb31a8d40d852b6f7f25` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/native-11-recovery-status-main` | `bc883885cac416094cb6f078cd314edcfb4aab7d` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/native-plan-roadmap-reconciliation-2026-12-08` | `860796e006d293c7f57e42a76e057d15d4b53c49` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/phase-26-finalize-handoff` | `2f2beb942bb5a4d7509a6a26fc5238d3a9ce32fb` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/post-pr251-main-sync-20261209` | `52394294e02cb25e102010b2700fc7affcadcb2b` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/reconcile-after-health-connect-merge` | `de7b37bd54c05787958d3f35da7a854934243c27` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/reconcile-main-after-pr209` | `040016a0e2dc8a04cfcd002ad0f9536f8d0a0e4d` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/reconcile-main-and-orphan-audit-20261209` | `2be5e39de2698fb7c3f496f9219c378f6f6d461a` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/reconcile-pr191-pr193-ci` | `7283831c78d1c417e8d6b2dbd859e1510d384b78` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/reconcile-pr195-main-a392d6a` | `86d0d1dd0776cd41e9a89faf04ff47c53b990fc8` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/repository-presentation-refresh` | `f9448ecf38dbef0f04a2b9217ecd646784aebfb5` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs/2026-12-08-integrate-ux-pr170-171` | `7a2530217a056c81c8cf7bdb7ffe015c585392f6` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs-native14-qa-current` | `58419d07dbdc649c9622557f356451dba95bb8c4` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `docs-native14-qa-v2` | `2abd8459b9b23e076370d5ece538c9f9afbe4f99` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/android-native-ux-redesign` | `c4b1f4c948af696a3953b037a52c44f358526cc4` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/native-05-dashboard-planner-checklist` | `8d8bc978232e3dfd89feeefc4c05b4db5204fd8b` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/native-10-clear-reviewed-history` | `86ffda3dd8b6d883c465788d8cf369df1991a27d` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/native-10-mt5-inbox` | `5edeca8e4df5f39696648fe4c474c417e6232273` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/native-10-mt5-inbox-foundation` | `f7bbd45cff91b52ecfd222120eb0c57057ca04b0` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/native-11-backup-crypto` | `2799e10580e1a407f709b302d75119ed6778633a` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/native-11-crash-recovery` | `770f143de91026d041d7a5e9da2553c3d8f753b1` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/native-11-crash-recovery-journal` | `e107b8f819e51f70af074c2e315395dbde55ad4f` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/native-12-3-trade-account-currency` | `dcc36284089def7216a087ad8399e40337287647` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/native-12-trade-analytics` | `1baba6f1a4dc747b9a848527e288075e01e02304` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/native-14-retire-webview-runtime` | `3b25a4e303f69ad6e9d93596c9e8614de9fe58f5` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/native-ux-finalization` | `dedd408e2b0729a8bf6ee27217f6294cafa9334e` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/phase07-backup-restore` | `4f6c6566549b330ee705eed47351bda09db33745` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/phase07-workout-storage` | `67d91524e9f1db15eadec1b231953f1cf4340c86` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/phase07-workouts-ui-integration` | `a0b6cce5554c3297b5db913e4b0665f8e6bd1092` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/ux-01-semantic-amoled-consolidated` | `0b6ced646dd633534bfb485a005d71dc8d28a5e0` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/ux-01-semantic-theme-foundation` | `35d8d81476ecda424fbc0d69c8375ec959e4a13a` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/ux-04-dashboard-bento` | `47d0d23cdbdcb6d9590ad6e0e9936751bcd2590f` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/ux-05-trade-entry-polish` | `9d681b2b9796c32f9e2f03acf1c1f19c66de503e` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/ux-06-daily-timeline` | `138c42ba5d192c0884f46b2aa0000942b0fcc794` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `feat/ux-07-accessibility-semantics` | `0342b7114a2356bd6584adf1c89eb9d95b6a7707` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `fix/cleanup-merged-pr-sha-guard-20261209` | `6d9f048cba618dea304e7ecb4756a14fdf89a5b3` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `fix/mt5-close-candidate-filter` | `8e75970ac3d72666def1b48925b573d6c2869553` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `fix/mt5-close-confirmation-context` | `b8f1c4ad1e091ca6cc6b96f0b0ad1bf72ee39b73` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `fix/mt5-order-actions-ui` | `ce2f3fbfc9dea7361b414ff653437980eeb7e8d8` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `fix/mt5-persistent-dedupe-2026-12-06` | `bc49271db8e0ee6ef1b98c7729f18c6c256116f3` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `fix/pages-first-time-setup` | `95f5d5a809e5cba5c3fbc7fb1b6eb67f5a300eb9` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `fix/room-schema-snapshot-gate` | `595a28778fdc32a304fe3d0159ad7214044d9fb8` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `fix/ux01-amoled-baseline` | `454d00b4cbbb4b2e874e8a718a04c024105b4d2d` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `main` | `af48b4f9b01836dfed975332181516c2d27653b2` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `maintenance/branch-hygiene-automation` | `e0e4cbfa131b218d9de8ee07ea253e64d81c3cc6` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `native/native-08-tasks-events-finance` | `eaf906cc4452ec27ea841c01ad805d181d978775` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `native-10/review-edit-inbox-events` | `ddaa92bbcd47dfdf79a7e26a8d037e996a04283e` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `native-10/review-edit-inbox-events-main` | `68d4b2d59836c94fe30a4bf83ed7036fb66a2470` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `native-10/review-edit-inbox-events-main-v3` | `e4eaa6f75cc49040ae1123fca8cd509d45670b35` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `native-10/review-edit-inbox-events-v2` | `f33e03ba54352f38e3fdebd2a13f41ae4db2bdec` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `release/phase-7-v0.7.0-preview.1` | `17cca69c636b45499ab3fef734983c3ae01c829a` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `release/phase-26-v0.26.0-preview.1` | `baf182ae0cab72599a6eb9f51c8cd50a9446edc8` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `test/mt5-zero-profit-out-of-order-20261209` | `419e0bb062642ce40a905ff9ab520cd46b70288d` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `test/native-10-mt5-review-validation` | `d89a1cc19898bea0b4cbb2a994dfdc0aa799c898` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `test/native-trade-validation-ui-20261208` | `c3942ba7261976e8f31661747bfb8d8ca4debff2` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `ux/ux-00-font-assets` | `8dfced09fc7969b2c1734df9d43004e431000c73` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `ux/ux-00-golden-baselines` | `ee0b4e60d64514e7e0e17fac6126118c4405ab85` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `ux/ux-00-screenshot-baselines` | `77af0f0c91d041b5962df2ea5d99274f0c3d0ef8` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `ux/ux-00-screenshot-baselines-main` | `e2ce1f99a0cd45688b0b356c7bee6816e2985843` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `ux/ux-01-semantic-design-system` | `4c10eb9c4f3aeb068d5d1dc6303fe5d997eeb819` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `ux/ux-01-semantic-design-system-current` | `b3d58ec3e66cc2175fc81156db6dec335782001b` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `work/native15-preview-release-hardening-20261208` | `491e16db893d9c06008bdfe96a7a818ebd4d27a2` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |
| `work/native-health-connect-schema-v6` | `31d2138a7e387f9961692b102373a7184baf2159` | Preserved; exact tip captured 2026-12-09; deletion requires safe policy proof |


## Live exact-tip inventory — 2026-12-09 (UTC)

Main SHA at inventory: `df1db0c9bb595ac0e68ef9ec4db25e67d273ea3c`.
Current refs returned by GitHub API: 80 total (including main and this documentation branch); this table records all other 79 refs. Open-PR branches remain protected by the cleanup policy. A recorded SHA is necessary but not sufficient for deletion: the policy also requires a merged same-repository PR or a complete empty diff against main.

| Branch | Exact current tip SHA | Decision |
|---|---|---|
| `chore/deps-github-script-v9-final` | `c20c61c0dfb340108b8ab5db982b86214c415be9` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `chore/deps-github-script-v9-refresh` | `a29ab5f98aa17bb6b3f1e54234a792c3dbdfeada` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `chore/deps-setup-java-v6-refresh` | `9239c9ff28111ed0a1737d474166134e92a88d1a` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `chore/disable-dependabot-automation` | `0a62809a0d67155c60f7ba17eebd6de961c38c07` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `chore/phase0-repository-sync` | `7f89259f78b58b1c87a8b524503d2f99d4bfd1ad` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `dependabot/github_actions/actions/setup-go-7` | `753f642526d37956a4938e98d89b2256802a66bb` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `dependabot/gradle/gradle-wrapper-9.9.3` | `9d934bd181cd0b420ab59a40b79a7f58f1d1b5e8` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `dependabot/gradle/org.jetbrains.kotlin.android-2.5.0` | `a757a774555d76004afca26c4b71ce760fe262dc` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/live-status-reconciliation-2026-12-07` | `e17383ee8861e60e7ac63949c488a3542dfc8f13` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/native14-runtime-and-qa-status` | `64e0913c91758129e78e76943465d46e2385aba2` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/native-11-backup-navigation-status` | `2cbda3ed037666060947bb31a8d40d852b6f7f25` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/native-11-recovery-status-main` | `bc883885cac416094cb6f078cd314edcfb4aab7d` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/native-plan-roadmap-reconciliation-2026-12-08` | `860796e006d293c7f57e42a76e057d15d4b53c49` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/phase-26-finalize-handoff` | `2f2beb942bb5a4d7509a6a26fc5238d3a9ce32fb` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/post-pr252-main-sync-20261209` | `6ccbf050de0054809a825cbb127d9e65e5a3d466` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/reconcile-after-health-connect-merge` | `de7b37bd54c05787958d3f35da7a854934243c27` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/reconcile-main-after-pr209` | `040016a0e2dc8a04cfcd002ad0f9536f8d0a0e4d` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/reconcile-main-and-orphan-audit-20261209` | `2be5e39de2698fb7c3f496f9219c378f6f6d461a` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/reconcile-pr191-pr193-ci` | `7283831c78d1c417e8d6b2dbd859e1510d384b78` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/reconcile-pr195-main-a392d6a` | `86d0d1dd0776cd41e9a89faf04ff47c53b990fc8` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/repository-presentation-refresh` | `f9448ecf38dbef0f04a2b9217ecd646784aebfb5` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs/2026-12-08-integrate-ux-pr170-171` | `7a2530217a056c81c8cf7bdb7ffe015c585392f6` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs-native14-qa-current` | `58419d07dbdc649c9622557f356451dba95bb8c4` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `docs-native14-qa-v2` | `2abd8459b9b23e076370d5ece538c9f9afbe4f99` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/android-native-ux-redesign` | `c4b1f4c948af696a3953b037a52c44f358526cc4` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/native-05-dashboard-planner-checklist` | `8d8bc978232e3dfd89feeefc4c05b4db5204fd8b` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/native-10-clear-reviewed-history` | `86ffda3dd8b6d883c465788d8cf369df1991a27d` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/native-10-mt5-inbox` | `5edeca8e4df5f39696648fe4c474c417e6232273` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/native-10-mt5-inbox-foundation` | `f7bbd45cff91b52ecfd222120eb0c57057ca04b0` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/native-11-backup-crypto` | `2799e10580e1a407f709b302d75119ed6778633a` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/native-11-crash-recovery` | `770f143de91026d041d7a5e9da2553c3d8f753b1` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/native-11-crash-recovery-journal` | `e107b8f819e51f70af074c2e315395dbde55ad4f` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/native-12-3-trade-account-currency` | `dcc36284089def7216a087ad8399e40337287647` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/native-12-trade-analytics` | `1baba6f1a4dc747b9a848527e288075e01e02304` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/native-14-retire-webview-runtime` | `3b25a4e303f69ad6e9d93596c9e8614de9fe58f5` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/native-ux-finalization` | `dedd408e2b0729a8bf6ee27217f6294cafa9334e` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/phase07-backup-restore` | `4f6c6566549b330ee705eed47351bda09db33745` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/phase07-workout-storage` | `67d91524e9f1db15eadec1b231953f1cf4340c86` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/phase07-workouts-ui-integration` | `a0b6cce5554c3297b5db913e4b0665f8e6bd1092` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/ux-01-semantic-amoled-consolidated` | `0b6ced646dd633534bfb485a005d71dc8d28a5e0` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/ux-01-semantic-theme-foundation` | `35d8d81476ecda424fbc0d69c8375ec959e4a13a` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/ux-04-dashboard-bento` | `47d0d23cdbdcb6d9590ad6e0e9936751bcd2590f` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/ux-05-trade-entry-polish` | `9d681b2b9796c32f9e2f03acf1c1f19c66de503e` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/ux-06-daily-timeline` | `138c42ba5d192c0884f46b2aa0000942b0fcc794` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `feat/ux-07-accessibility-semantics` | `0342b7114a2356bd6584adf1c89eb9d95b6a7707` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `fix/cleanup-merged-pr-sha-guard-20261209` | `6d9f048cba618dea304e7ecb4756a14fdf89a5b3` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `fix/mt5-close-candidate-filter` | `8e75970ac3d72666def1b48925b573d6c2869553` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `fix/mt5-close-confirmation-account-context-20261209` | `e21bba93efeef92587223e256ecfac6b2840757f` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `fix/mt5-close-confirmation-account-context-v2-20261209` | `7bf43bfdd6b7df2d346848924209983dec60c9f3` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `fix/mt5-close-confirmation-context` | `b8f1c4ad1e091ca6cc6b96f0b0ad1bf72ee39b73` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `fix/mt5-order-actions-ui` | `ce2f3fbfc9dea7361b414ff653437980eeb7e8d8` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `fix/mt5-persistent-dedupe-2026-12-06` | `bc49271db8e0ee6ef1b98c7729f18c6c256116f3` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `fix/pages-first-time-setup` | `95f5d5a809e5cba5c3fbc7fb1b6eb67f5a300eb9` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `fix/room-schema-snapshot-gate` | `595a28778fdc32a304fe3d0159ad7214044d9fb8` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `fix/ux01-amoled-baseline` | `454d00b4cbbb4b2e874e8a718a04c024105b4d2d` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `main` | `df1db0c9bb595ac0e68ef9ec4db25e67d273ea3c` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `maintenance/branch-hygiene-automation` | `e0e4cbfa131b218d9de8ee07ea253e64d81c3cc6` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `native/native-08-tasks-events-finance` | `eaf906cc4452ec27ea841c01ad805d181d978775` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `native-10/review-edit-inbox-events` | `ddaa92bbcd47dfdf79a7e26a8d037e996a04283e` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `native-10/review-edit-inbox-events-main` | `68d4b2d59836c94fe30a4bf83ed7036fb66a2470` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `native-10/review-edit-inbox-events-main-v3` | `e4eaa6f75cc49040ae1123fca8cd509d45670b35` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `native-10/review-edit-inbox-events-v2` | `f33e03ba54352f38e3fdebd2a13f41ae4db2bdec` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `refactor/ui-semantic-spacing-tokens-20261209` | `e7188e56a9f3850e1df209f9f245b4995741e556` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `release/phase-7-v0.7.0-preview.1` | `17cca69c636b45499ab3fef734983c3ae01c829a` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `release/phase-26-v0.26.0-preview.1` | `baf182ae0cab72599a6eb9f51c8cd50a9446edc8` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `test/mt5-zero-profit-out-of-order-20261209` | `419e0bb062642ce40a905ff9ab520cd46b70288d` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `test/native-10-mt5-review-validation` | `d89a1cc19898bea0b4cbb2a994dfdc0aa799c898` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `test/native-trade-validation-ui-20261208` | `c3942ba7261976e8f31661747bfb8d8ca4debff2` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `test/settings-mt5-consent-gate-20261209` | `3251f6276346cdedda6571aa0d4d3e8eeb466b71` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `test/ux-13x-rtl-regression-20261209` | `7a1db6f8446cdd8d192dff99f3e0aa2a009412da` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `test/ux-font-scale-13-regression-20261209` | `691f3d181b009bce5c1781ff65591a0fe6bbc0e1` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `ux/ux-00-font-assets` | `8dfced09fc7969b2c1734df9d43004e431000c73` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `ux/ux-00-golden-baselines` | `ee0b4e60d64514e7e0e17fac6126118c4405ab85` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `ux/ux-00-screenshot-baselines` | `77af0f0c91d041b5962df2ea5d99274f0c3d0ef8` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `ux/ux-00-screenshot-baselines-main` | `e2ce1f99a0cd45688b0b356c7bee6816e2985843` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `ux/ux-01-semantic-design-system` | `4c10eb9c4f3aeb068d5d1dc6303fe5d997eeb819` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `ux/ux-01-semantic-design-system-current` | `b3d58ec3e66cc2175fc81156db6dec335782001b` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `work/native15-preview-release-hardening-20261208` | `491e16db893d9c06008bdfe96a7a818ebd4d27a2` | preserve pending exact PR/ancestry/diff validation; main is canonical |
| `work/native-health-connect-schema-v6` | `31d2138a7e387f9961692b102373a7184baf2159` | preserve pending exact PR/ancestry/diff validation; main is canonical |

Cleanup run `48323053841` against main SHA `df1db0c9bb595ac0e68ef9ec4db25e67d273ea3c` completed successfully but deleted 0 and preserved 79 because the previous inventory did not contain several exact current tip SHAs. This refreshed table is intended to allow the next cleanup run to re-evaluate candidates; it does not pre-authorize deletion.
