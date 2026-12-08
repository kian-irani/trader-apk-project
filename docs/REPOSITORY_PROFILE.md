# GitHub repository profile settings

This file is the owner handoff for repository metadata. The bilingual README, original SVG artwork and optional static informational landing page are maintained separately from the Native Android app. Repository Administration settings still require owner action.

## Repository metadata

**Description**

`Persian-first native Android life & trading assistant built with Kotlin and Jetpack Compose. Offline-first planning, wellness, personal finance and a disciplined trading journal.`

**Homepage (after verified Pages deployment)**

`https://kian-irani.github.io/trader-apk-project/`

**Topics**

`android`, `kotlin`, `jetpack-compose`, `trading-journal`, `life-planner`, `personal-productivity`, `habit-tracker`, `offline-first`, `room-database`, `datastore`, `persian`, `farsi`, `rtl`, `risk-management`, `wellness`, `open-source`.

Do not add Flutter, React Native, desktop-client or implemented MT4/MT5 integration topics.

## Social preview

Source: [assets/social-preview.svg](../assets/social-preview.svg), 1280 × 640. Export to PNG/JPG at 1280 × 640 before upload:

Repository → Settings → General → Social preview → Edit → Upload image → Save.

The vector source is in the repository; the GitHub social-preview setting itself is not updated until the owner uploads a raster image.

## GitHub Pages

The optional static bilingual project landing page is in `docs-site/`. It is only an informational repository page, not a PWA or web client for the product. The `Deploy project landing page` workflow may publish it to GitHub Pages; this does not create an app runtime or feature surface.

## Discussions and branch rules

Enable Discussions in **Settings → General → Features**. Suggested categories and pinned Roadmap & feedback copy are in [DISCUSSIONS.md](DISCUSSIONS.md).

Set a `main` ruleset requiring pull requests and the CI check. The connected integration cannot change repository Administration settings.

## CLI metadata command

If GitHub CLI is authenticated with repository-admin scope:

```bash
gh repo edit kian-irani/trader-apk-project \
  --description "Persian-first native Android life & trading assistant built with Kotlin and Jetpack Compose." \
  --add-topic android --add-topic kotlin --add-topic jetpack-compose \
  --add-topic trading-journal --add-topic life-planner --add-topic personal-productivity \
  --add-topic habit-tracker --add-topic offline-first --add-topic room-database \
  --add-topic datastore --add-topic persian --add-topic farsi --add-topic rtl \
  --add-topic risk-management --add-topic wellness --add-topic open-source
gh repo edit kian-irani/trader-apk-project --homepage https://kian-irani.github.io/trader-apk-project/
```

Run the Homepage command only after a successful Pages deployment.

## Verified public identity links

- GitHub profile: https://github.com/kian-irani
- Telegram channel: https://t.me/kian_irani_cdn_f
- Direct Telegram support: https://t.me/Kian_irani_t
- Telegram discussion group: https://t.me/kiancdn_group
- Instagram: https://www.instagram.com/kian_ghoroneh_t/

## Presentation rules

- English and Persian README must have equivalent scope, donation information and factual status.
- Keep Native app distinct from historical Hybrid/WebView previews.
- The published Native artifact is a limited Wellness-only unsigned Debug preview; do not advertise it as the full product or production-signed release.
- The current product target is Android; no desktop client is implemented.
- Keep the donation address visible in both READMEs and in DONATE.md with network and transfer-safety instructions.
- Do not advertise paid features, priority support or investment returns.
