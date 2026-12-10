# Web / PWA

The browser experience is part of the main product repository. `web/` is canonical; Android assets are synchronized from it.

- Site: https://kian-irani.github.io/trader-apk-project/
- Install from a supported browser using Add to Home Screen.
- Offline shell caching starts after the first successful load.
- Browser and Android local data are separate; use backup/export to move data.
- MT5 notification ingestion is Android-only; browser users can enter notification text manually.
- The app does not place, modify or close broker orders.

Run `python scripts/sync_web_to_android.py` after web changes; CI checks parity.
