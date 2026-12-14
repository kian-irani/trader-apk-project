# GitHub repository profile settings

**Status:** This is a metadata handoff, not evidence that GitHub Administration settings have been applied. The connected agent can update repository files on `main`, but GitHub Settings and ruleset enforcement are outside the available permission boundary.

## Repository metadata

**Default branch:** `main`, the only branch of the repository (all other branches were deleted by the owner on 2026-12-15).

**Description**

`Persian-first native Android life & trading assistant built with Kotlin and Jetpack Compose. Offline-first planning, wellness, personal finance and a disciplined trading journal.`

**Homepage (only after browser verification)**

`https://kian-irani.github.io/trader-apk-project/`

**Topics**

`android`, `kotlin`, `jetpack-compose`, `trading-journal`, `life-planner`, `personal-productivity`, `habit-tracker`, `offline-first`, `room-database`, `datastore`, `persian`, `farsi`, `rtl`, `risk-management`, `wellness`, `open-source`.

Do not advertise an unimplemented desktop client, web app, PWA, MT4/MT5 order execution or connected service as an implemented product capability.

## Required main ruleset

The live ruleset observation is documented in [REPO-SETTINGS.md](REPO-SETTINGS.md): ruleset `Allow` is disabled and has no rules. A branch-protection read for `main` returned HTTP 403, so active protection is not verified.

The intended ruleset must target only `main` and be Active:

- Block force pushes and restrict branch deletion.
- Require only `Android Debug + Room schema` as the standard Fast Gate.
- Do not require a pull request, approving review, merge queue or a specific merge method.
- Allow `github-actions[bot]` to write the KSP-generated Room snapshots, using the narrowest available bypass.
- Do not make Heavy, scheduled, release, manual or path-filtered checks mandatory for every push.

Direct commits to `main` are the project's only delivery model. Do not configure a ruleset that requires a Pull Request.

**Administration state:** Not changed or verified by the agent. Apply and verify through GitHub **Settings → Rules → Rulesets**.

## GitHub Pages

The optional `docs-site/` landing page is informational only. It is not a web client, PWA or part of the Android runtime. Set the repository homepage only after the current Pages deployment and public URL have been checked in a normal browser.

## Social preview

Source: [assets/social-preview.svg](../assets/social-preview.svg), 1280 × 640. Uploading the vector source to the repository does not change the GitHub social-preview setting. The setting remains unverified until a raster preview has been uploaded through GitHub **Settings → General → Social preview**.

## Community and public links

- GitHub profile: https://github.com/kian-irani
- Telegram channel: https://t.me/kian_irani_cdn_f
- Direct Telegram support: https://t.me/Kian_irani_t
- Telegram discussion group: https://t.me/kiancdn_group
- Instagram: https://www.instagram.com/kian_ghoroneh_t/

## Presentation and product boundaries

- English and Persian README files must remain equivalent in scope, donation information and factual delivery status.
- Keep the Native Android app distinct from historical Hybrid/WebView previews.
- A limited unsigned Debug preview is not a full-product release, production-signed package or proof of device QA.
- The current product target is Android; no desktop client is implemented.
- Keep donation network and transfer-safety instructions visible in both READMEs and `DONATE.md`.
- Never advertise paid features, priority support, investment returns or broker execution as shipped capabilities.

For the authoritative workflow and live-setting observations, see [REPO-SETTINGS.md](REPO-SETTINGS.md).