# Room schema snapshots

Room schema export is configured through the Room Gradle Plugin and the KSP Room compiler. Every database version from 1 through the current `TraderDatabase.SCHEMA_VERSION` must have its generated JSON snapshot committed under this directory.

Never hand-edit Room schema JSON and never use destructive migration as a substitute for a reviewed migration. Generated snapshots are the output of the Room compiler; they are not manually authored source files.

## Required delivery slices

A Room feature is delivered in this order, with each slice compiling and testing independently:

1. Pure domain logic and its unit tests.
2. An additive Room migration with a data-preservation test from the current committed schema.
3. A full-app backup codec version bump with restore/compatibility tests, including earlier supported backup versions.
4. UI and repository wiring after the persistence and backup slices are verified.

Do not skip the migration, preservation test, backup bump or restore test. Do not combine unrelated Room changes.

## Main snapshot automation

After a Room source or schema path is pushed to `main`, `.github/workflows/room-schema-autorecord.yml` runs the pinned Java/Android/Gradle toolchain, exports the current schema with KSP, validates continuous snapshots from version 1 through the current version, and commits only generated files back to `main` as `github-actions[bot]`.

The former `.github/workflows/room-schema-record.yml` is retired and manual-only; it does not generate or write snapshots.

A bot push made with `GITHUB_TOKEN` does not trigger another workflow run. Therefore, the next non-bot commit must run `Android Debug + Room schema` on that exact pushed SHA and verify the committed snapshot history. A generated CI artifact without a committed JSON file is not a recorded schema.

When developing locally, the equivalent export command is:

```bash
./gradlew --no-daemon :app:clean :app:kspDebugKotlin
python3 scripts/validate-room-schemas.py
```
