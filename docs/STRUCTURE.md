# Repository structure

The repository root is an integration surface, not a document archive. New long-form material belongs in `docs/`.

## Root allowlist

| Entry | Reason |
|---|---|
| `.github/` | GitHub workflows, templates, skills and automation |
| `app/` | Android application source and Room schema snapshots |
| `gradle/`, `gradlew`, `gradlew.bat` | Reproducible Gradle Wrapper |
| `build.gradle`, `settings.gradle`, `gradle.properties` | Root Gradle configuration |
| `.gitignore` | Git ignore rules |
| `README.md`, `README.fa.md` | Primary English and Persian landing pages |
| `AGENTS.md` | Single agent entry point |
| `LICENSE`, `SECURITY.md`, `PRIVACY.md`, `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md` | Standard legal/community entry points |
| `CHANGELOG.md`, `VERSION` | Release history and version marker |
| `assets/` | Artwork referenced by the README |
| `docs/` | Product and engineering documentation |
| `docs-site/` | Static GitHub Pages landing site |
| `web/`, `tests/` | Legacy Web/PWA reference and regression fixtures retained until NATIVE-14 |

## Canonical docs
Top-level canonical documents are `STATUS.md`, `PLAN.md`, `MASTER_ROADMAP.md`, `FEATURES.md`, `ARCHITECTURE.md`, `BUILD_AND_TEST.md`, `DESIGN_SYSTEM.md`, `AUDIT_UX.md`, `DECISIONS.md` and this index.

- `governance/`: long-form agent policy and project governance.
- `community/`: optional support and public community details.
- `releases/`: release notes and legacy release notices.
- `archive/`: dated snapshots and superseded documents. Historical only.
- `screenshots/`: rendered evidence, clearly distinguished from concepts.

Existing specialist guides remain in `docs/` until a link-safe taxonomy migration is performed.

## Rules
1. Do not add plans, roadmaps, session logs, handoffs, workflow copies or agent policy files to root.
2. Do not create a second status source; update `docs/STATUS.md`.
3. Keep active workflows only in `.github/workflows/`.
4. Do not remove runtime folders or generated Room schema history during docs cleanup.
5. Every move must update Markdown links and pass link-check CI.
