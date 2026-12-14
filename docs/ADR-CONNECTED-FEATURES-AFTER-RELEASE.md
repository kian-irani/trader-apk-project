# ADR — Connected features after Native release

- **Status:** Proposed — not accepted
- **Decision owner:** Repository/product owner
- **Scope:** Post-release phases Q–U only
- **Implementation status:** Forbidden until the governance gate below is satisfied.

## Context

The current product is a Persian-first, local-first Native Android application. Its offline build must remain usable without INTERNET permission, accounts, analytics, cloud SDKs, broker credentials or network-dependent data. Future requests for AI, sync, market/news data and additional platforms would introduce materially different privacy, security, permission and operational risks.

## Proposed decision

If — and only if — the owner accepts this ADR in writing after the Native Release Candidate gate, introduce two isolated build flavors:

1. **offline** — the current product contract; no INTERNET permission, no network library, no network-dependent behavior.
2. **connected** — optional network features, each separately disabled by default and enabled only through explicit user consent.

The flavors must not share a manifest or dependency configuration in a way that can accidentally add connected permissions or libraries to offline.

## Mandatory constraints

- No analytics, advertising identifiers or background telemetry in either flavor.
- Connected network access is opt-in per feature; expose a visible network-activity log and a global kill switch.
- Minimize every payload; preview the exact data before transmission and obtain approval at the documented consent boundary.
- User API keys are BYO secrets stored with Android Keystore-backed protection; never bundle a project key or operate a project-owned proxy.
- Secrets and private data are excluded from backups, logs, crash reports and diagnostics unless a separately reviewed decision explicitly says otherwise.
- MT5 remains read-only. No broker credentials, order placement, modification or closure, and no financial signals/advice.
- AI-generated content is labelled and proposal/draft-only; the user confirms every write to journal or planner.
- Offline flavor remains functional when connected flavor is disabled, unavailable or removed.
- Provide revocation, deletion, rollback and a documented failure mode for every connected feature.

## Proposed implementation order

Q — connected build foundation and secret vault  
R — OpenRouter AI assistant, with redaction and draft-only behavior  
S — optional sync, backup, calendar and read-only market/news data  
T — other platforms, beginning with an architecture ADR  
U — deferred ideas, each requiring its own owner decision and ADR

The heavy release suite is mandatory for every release in these phases. CI must prove the offline manifest has no INTERNET permission and the offline dependency graph has no network library.

## Alternatives considered

- Keep the application offline-only indefinitely: safest and simplest; remains a valid outcome if the owner declines this proposal.
- Add network features directly to the existing flavor: rejected because it risks silently changing the offline privacy contract.
- Add a project-owned API proxy or bundled provider key: rejected because it creates shared-secret, cost and data-controller risks.

## Governance gate

This proposal may be accepted only after all Native A–J release gates pass, a Native Preview is published, the owner completes physical-device QA, and the owner explicitly approves this ADR in writing. Until then:

- Q–U remain Planned and are not implementation tasks.
- No INTERNET permission, connected dependency, network client, AI request, sync or market-data fetch may be added.
- Any new permission other than the already excepted USE_BIOMETRIC still requires separate owner approval and rationale.

## Acceptance criteria if later approved

- Owner approval is recorded and ADR status changes from Proposed to Accepted in a dedicated commit.
- Offline manifest/dependency CI guard passes independently of connected flavor.
- Consent, payload preview, redaction, secret storage, revocation, kill switch and rollback tests pass.
- PRIVACY.md and data-safety disclosures match the actual connected data flows.
- Release artifacts are built and validated on their exact tagged SHA.
