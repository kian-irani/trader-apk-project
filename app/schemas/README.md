# Room schema snapshots

Room schema export is configured through the Room Gradle Plugin and the KSP Room compiler. Every database version from 1 through the current `TraderDatabase.SCHEMA_VERSION` must have its generated JSON snapshot checked into this directory.

Never hand-edit Room schema JSON and never use destructive migration as a substitute for a reviewed migration. Generate the current snapshot with `./gradlew --no-daemon :app:clean :app:kspDebugKotlin --stacktrace`, review the generated JSON, and commit it with the matching migration and migration tests.

The controlled workflow `.github/workflows/room-schema-record.yml` is manual-only. Generate the snapshot locally when the Android toolchain is available, review the generated JSON, then commit it directly to `main` in the same task as its migration and preservation/restore tests. Do not create a branch or PR for schema delivery. The Fast Gate on the exact main commit validates JSON structure and continuous version coverage; a green check with only historical snapshots is not sufficient. If local generation is unavailable, state that clearly and use the CI-generated artifact only as evidence—the artifact does not mean the snapshot was committed.
