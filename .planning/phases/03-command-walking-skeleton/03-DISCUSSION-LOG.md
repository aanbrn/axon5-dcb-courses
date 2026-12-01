# Phase 3: Command Walking Skeleton - Discussion Log

> **Audit trail only.** Do not use as input to planning, research, or execution agents.
> Decisions are captured in CONTEXT.md — this log preserves the alternatives considered.

**Date:** 2026-11-26
**Phase:** 03-command-walking-skeleton
**Areas discussed:** Decision records, Idempotency semantics, Domain rules, Slice style and test specification, Event
catalogue

---

## Decision records

| Option | Description | Selected |
|--------|-------------|----------|
| Metadata + command-service table | Compact record in event metadata, full records in a PostgreSQL table of the command service | |
| Metadata + logs only | No storage; rejections and conflicts only in logs and metrics | |
| `DecisionRecorded` in the domain journal | Technical event projected by the query service | ✓ (as B, with isolation rules) |
| Separate Axon Server context `decisions` | Records in their own journal, projected by the query service | |
| OpenTelemetry traces in Tempo | Each attempt is a span; explorer queries TraceQL | |
| Record in command-result metadata | Live only, no history | |
| Stream broker (Redpanda/Kafka) | Records on a topic | |
| `RecordDecision` command to the query service | Query service stores records | Fallback (A) |

**User's choice:** First option set rejected ("none of them, let's think further, the stack may grow"). After an
expanded problem statement the author proposed a separate diagnostic context or delivery through the command gateway to
the query service, and added `DecisionRecorded` via EventBus as a further fallback. A live probe with the author's
Individual token showed `maxContexts: 1` and `403 AXONIQ-1700` on a second context. The author noted that a mandatory
token, even though free, would change the whole project. Final order: B (technical event in `default`, own tag only)
primary, A (command to the query service) fallback.
**Notes:** The author asked for an expanded problem statement before any options ("options are proposed in a hurry and
the decision has to be made in a hurry too"). Record core only; boundaries are reconstructible from criteria and
positions.

---

## Idempotency semantics

| Option | Description | Selected |
|--------|-------------|----------|
| R1 re-decide rejections | Key protects against repeated state change only | ✓ |
| R2 rejection events tagged with the key | Exact Stripe/IETF semantics | |
| N1 key only, mandatory, forever | Business invariants stay business rules | ✓ |
| N2 natural idempotency only | No keys | |
| N3 optional key | Key-based when present | |
| K1 key as command and event field | Explicit, per slice | Fallback |
| K2 key in metadata, central interceptor | Slices unaware, same unit of work | ✓ |

**User's choice:** All recommendations (R1, N1, fingerprint check, K2, UUID key, global scope, keys from tests in Phase
3).
**Notes:** The author asked for possible solutions after reading the problem statement. SC3 wording is to be clarified.

---

## Domain rules

| Option | Description | Selected |
|--------|-------------|----------|
| NFKC + trim + collapse + lowercase(ROOT), readable tag | No dependencies | ✓ |
| ICU4J NFKC_Casefold | Full Unicode folding | |
| Hash as tag value | Fixed length | Fallback |
| Valid-by-construction value types | Invalid input is a client error | ✓ |
| Rejection codes for invalid input | Uniform rejections | |
| Per-command rejection code constants + generated catalogue | | ✓ |
| One `RejectionCodes` object | | |

**User's choice:** All recommendations D1–D6 accepted (bounds, check precedence, unsubscribe rule).

---

## Slice style and test specification

| Option | Description | Selected |
|--------|-------------|----------|
| (a) Idiomatic AF5 `@EventSourced` + `@EventCriteriaBuilder` | | ✓ |
| (b) Functional decide/evolve with own adapter | | |
| (a+b) Hybrid | | |
| Q1 Project inspection profile with entry points | | Fallback |
| Q2 Axon IntelliJ plugin in IDE and Qodana | | ✓ |
| Q3 Explicit registration | | |
| Requirement IDs as `@Tag` | | ✓ |
| Own rule catalogue | | Fallback |
| Rejection codes as IDs | | |
| Kover 95/90 high tier, 80/70 overall | | ✓ |
| Kover 100% high tier | | |
| Retry exhaustion as typed overload error | | ✓ |
| Retry exhaustion as business rejection | | |
| E1 Render diagrams to SVG via `mermaid-cli` image | | ✓ |
| E2 Plain flowchart with swimlanes | | |
| E3 Keep `eventmodeling`, docs site only | | |
| E4 Other tool | | |

**User's choice:** As selected above.
**Notes:**
- The author objected when several undiscussed items were offered for bulk acceptance ("you started rushing again");
  items were then discussed one at a time.
- C1 was decided after the author asked to see given-when-then tests in both styles.
- For C2 the author has the Axon Framework plugin installed. The plugin states support for 4.x and 5.x. The author
  checked the spike's `Domain.kt`: handlers were not flagged, while a control function was.
- The author reported that the Event Modeling template diagram renders neither in IDEA nor on GitHub. Cause: Mermaid
  11.15+ is required. The author favoured SVG also because GitHub's toolbar overlaps Mermaid diagrams.

---

## Event catalogue

| Option | Description | Selected |
|--------|-------------|----------|
| Short names (`StudentSubscribed`) | | ✓ |
| Permissive types in events, validated types in commands | | ✓ |
| `CourseCreated` with display and normalised name | | ✓ |
| Display name only, computed tag | | |
| Minimal facts, no convenience denormalisation | | ✓ |
| Golden JSON per event version, versioning policy ADR | | ✓ |
| Actor in metadata, never payload | | ✓ |

**User's choice:** All recommendations E1–E7.

## Claude's Discretion

Package and class names, diagnostics namespace spelling, retry numbers, actuator web server, fingerprint hash and
canonical form, catalogue page layout, ADR grouping.

## Deferred Ideas

SC3 wording update; Phase 5 BFF handling of a missing key, 422 and 503; Platform workspace offline nodes; Phase 7 actor
metadata; Phase 8 `CourseRenamed` and schedule denormalisation; Phase 11 explorer filtering.
