# Room schema snapshots

Room schema export is configured through the Room Gradle Plugin. The generated version 1 JSON snapshot is checked into this directory and must be updated with every database schema-version change.

Never use destructive migration as a substitute for a reviewed migration. Version 1 is the initial Native schema; there is no legacy WebView database migration.
