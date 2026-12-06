# Room schema snapshots

Room schema export is configured through the Room Gradle Plugin and writes versioned JSON snapshots to this directory during Android compilation.

Commit each generated ir.trader.journal.data.local.TraderDatabase/<version>.json snapshot with every schema-version change. Never use destructive migration as a substitute for a reviewed migration. Version 1 is the initial Native schema; there is no legacy WebView database migration.
