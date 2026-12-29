---
name: spike-findings-axon5-dcb-courses
description: Implementation blueprint from spike experiments. Requirements, proven patterns, and verified knowledge for building axon5-dcb-courses. Auto-loaded during implementation work.
---

<context>
## Project: axon5-dcb-courses

**phase2-runtime-dcb-foundations** — Phase 2 resolves the high-risk unknowns before domain code (02-CONTEXT.md D-12):
decision-record capture around Axon's conditional append (D-13), Kotlin event tags with Jackson 3 and TypeID
value-class IDs including sealed command results (D-03..D-10), Axon Server in compose with a DCB context reachable from
compose and the host plus the licence and token behaviour (D-14, D-25, D-26), and Paketo images for the static
frontend and a Boot service (D-35).

Spike sessions wrapped: 2026-11-22
</context>

<requirements>
## Requirements

### phase2-runtime-dcb-foundations

- Spikes run in the order 003 → 001 → 002 → 004 → 005 (author's choice); numbering reflects risk.
- Decision-record capture follows ADR-0006, and conflict retries follow ADR-0024.
- The local Docker prerequisites follow ADR-0008 (section Local prerequisites).
- Spike code lives in `.planning/spikes/`, built by a standalone Gradle build whose versions come from the main catalog.
</requirements>

<findings_index>
## Feature Areas

| Area | Reference | Key Finding |
|------|-----------|-------------|
| Axon Server runtime | references/axon-server-runtime.md | Compose service, client wiring and Axon Server facts that the spikes proved; ADR-0011 owns the runtime decisions and ADR-0005 the licence and the token |
| Decision capture and retries | references/decision-capture-and-retries.md | How the `@Internal` `EventStorageEngine` decorator records each attempt; ADR-0006 owns the capture, ADR-0024 the retry and ADR-0026 the creation slices |
| Kotlin ids, tags, serialization | references/kotlin-ids-tags-serialization.md | TypeID codec, tag resolver, entity-ID and Jackson patterns that the spike proved; ADR-0007 owns the ID and Jackson decisions and ADR-0056 the tag resolver and the entity registration |
| Container images | references/container-images.md | Boot and nginx image recipes and Paketo facts that the spike proved; ADR-0008 owns the image settings and the local prerequisites |

## Source Files

The source files of every processed spike stay in `.planning/spikes/`, one directory per spike (`settings.gradle.kts`
and `build.gradle.kts` there are the standalone spike build). A wrap-up copies none of them into this skill, so each
file keeps one home (ADR-0029, question 2).
</findings_index>

<metadata>
## Processed Spikes

- 001-decision-record-capture
- 002-kotlin-tags-jackson-typeid
- 003-axon-server-compose-dcb-hostname
- 004-axon-server-licence-restart-token
- 005-paketo-web-and-boot-images
</metadata>
