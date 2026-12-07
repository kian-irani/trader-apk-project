# Room schema snapshots

Room schema export is configured through the Room Gradle Plugin and the KSP Room compiler. Every database version from 1 through the current `TraderDatabase.SCHEMA_VERSION` must have its generated JSON snapshot checked into this directory.

Never hand-edit Room schema JSON and never use destructive migration as a substitute for a reviewed migration. Generate the current snapshot with `./gradlew --no-daemon :app:clean :app:kspDebugKotlin --stacktrace`, review the generated JSON, and commit it with the matching migration and migration tests.

The controlled workflow `.github/workflows/room-schema-record.yml` performs export, complete-history validation and snapshot commit on approved topic branches. CI validates both JSON structure and continuous version coverage; a green check with only historical snapshots is not sufficient.
