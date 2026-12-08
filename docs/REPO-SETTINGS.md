# Repository settings handoff

The connected GitHub actions can update source files and pull requests but do not expose repository Administration settings. These settings are optional repository-presentation actions; GitHub Pages is an informational landing page only, not a PWA or app client.

## Suggested metadata

**Description (English)**

`Persian-first native Android life & trading assistant built with Kotlin and Jetpack Compose. Offline-first planning, wellness, personal finance and a disciplined trading journal.`

**توضیح فارسی**

`دستیار بومی اندروید برای برنامه‌ریزی روزانه، پیگیری عادت‌ها و سلامت و ژورنال معاملاتی؛ ساخته‌شده با Kotlin و Jetpack Compose و با ذخیره‌سازی محلی.`

**Homepage**

`https://kian-irani.github.io/trader-apk-project/` — set only after Pages is enabled and deployment succeeds.

**Topics**

`android`, `kotlin`, `jetpack-compose`, `trading-journal`, `life-planner`, `personal-productivity`, `habit-tracker`, `offline-first`, `room-database`, `datastore`, `persian`, `farsi`, `rtl`, `risk-management`, `wellness`, `open-source`.

Do not add Flutter, React Native, MT4/MT5 integration or desktop-client topics as implemented features.

## GitHub Pages
1. Open repository **Settings → Pages**.
2. Under Build and deployment, choose **GitHub Actions**.
3. If desired, enable **Deploy project landing page** for the static informational page only. This is separate from the Native Android application.
4. After a successful deployment, verify `https://kian-irani.github.io/trader-apk-project/`.
5. Set the Homepage field to that verified URL.

## Issues and dependency review

Keep **Issues** enabled under **Settings → General → Features**. The question form links to Discussions and Telegram. The dependency review workflow also expects GitHub dependency graph access for the public repository.

## Discussions
1. Open **Settings → General → Features**.
2. Enable **Discussions**.
3. Create categories: Announcements, Ideas, Q&A, Show and tell, Development.
4. Pin the Roadmap & feedback post described in [DISCUSSIONS.md](DISCUSSIONS.md).

## Funding and donation settings

No `.github/FUNDING.yml` is added because the existing support method is a TRON/TRC20 wallet address, not a configured GitHub Sponsors/Open Collective provider. The address and safe-transfer instructions are shown directly in both READMEs and in `DONATE.md`.

## Social preview
The source vector is [`assets/social-preview.svg`](../assets/social-preview.svg). Run the **Export artwork PNGs** workflow from Actions and download the `Life-Trading-Assistant-Artwork-PNG` artifact; it contains `social-preview.png` at exactly 1280×640. Then upload it through **Settings → General → Social preview → Edit → Upload image → Save**. The same artifact contains banner, app icon, store graphic and preview PNGs.

## Branch protection
Create a ruleset for `main` requiring pull requests and the CI check. The connected integration cannot change Admin settings.

## CLI
If GitHub CLI has repository-admin scope:

```bash
gh repo edit kian-irani/trader-apk-project \
  --description "Persian-first native Android life & trading assistant built with Kotlin and Jetpack Compose." \
  --add-topic android --add-topic kotlin --add-topic jetpack-compose \
  --add-topic trading-journal --add-topic life-planner --add-topic personal-productivity \
  --add-topic habit-tracker --add-topic offline-first --add-topic room-database \
  --add-topic datastore --add-topic persian --add-topic farsi --add-topic rtl \
  --add-topic risk-management --add-topic wellness --add-topic open-source
```

Set homepage only after Pages is live:

```bash
gh repo edit kian-irani/trader-apk-project --homepage https://kian-irani.github.io/trader-apk-project/
```
