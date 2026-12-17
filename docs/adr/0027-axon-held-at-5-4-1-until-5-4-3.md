---
status: "deprecated"
date: "2026-12-17"
decision-makers: ["repository author (debug session subscribe-race-test-hang, 2026-12-05)"]
---

# ADR-0027: Axon Framework and Axoniq Framework stay on 5.4.1 until 5.4.3

## Context and Problem Statement

On 2026-12-05 `SubscribeRaceIntegrationTest`, case "one student races for four courses and exactly three are subscribed
without an error", timed out in CI on pull request #72 (run 47521071944). One of the four concurrent `SubscribeStudent`
commands never completed. From the tenth second on, Axon's unit-of-work janitor reported its unit of work every second
as still running, bound to a retry thread that sat idle.

The cause is the Axon Framework 5.4.2 defect recorded in
[UP-0021](../upstream/0021-stacked-message-stream-lost-callback.md): stacked message streams drop the wake-up for data
that arrives while the reading thread is inside a nested read. The amendment of 2026-12-05 to
[ADR-0024](0024-bounded-conflict-retry-and-typed-overload.md) took the conflict retry off Axon's streams, but this time
the stuck read was Axon's own event-store read. Every command runs it at least twice: once for the idempotency check of
[ADR-0021](0021-idempotency-keys-inside-the-decision.md) and once to source the state its decision reads. When Axon
Server's response arrives at the wrong moment, the read never ends, and the command waits until Axon's unit-of-work
timeout fails it after 60 seconds. A probe on the real wiring and a real Axon Server hung 3 times in 4 iterations of the
race once the reading thread was delayed by up to 3 ms, in first attempts and in retries alike.

The defect sits in Axon's `AbstractMessageStream` and in the read chain that Axon itself builds, which no decorator of
this project reaches. Upstream fixed it for Axon Framework 5.4.3 (pull request #5330), which was not released on
2026-12-05 and has no date. Axon Framework 5.4.1 predates the change that introduced the defect (#5236).

## Decision Drivers

- No command waits for good, or until a timeout fails it, on a lost wake-up of Axon's message streams, in production or
  in a test.
- Released artifacts from Maven Central only: no patched framework classes, no snapshot builds.
- The workaround has one observable exit, the release that contains the fix.
- No longer timeout that would hide the failure.

## Considered Options

- Hold the `axon` version key, which sets the Axon Framework BOM and the Axoniq Framework BOM, at 5.4.1 until 5.4.3,
  and keep `ConflictRetryingCommandBus` (chosen).
- Hold 5.4.1 and restore Axon's `RetryingCommandBus` now.
- Stay on 5.4.2 and wait for 5.4.3.
- A patched copy of `AbstractMessageStream` that shadows the class of the 5.4.2 jar.
- A decorator of the event storage engine whose stream blocks the reading thread until Axon Server's response is
  complete.
- A 5.4.3 snapshot build.

## Decision Outcome

Chosen option: "hold 5.4.1 until 5.4.3 and keep `ConflictRetryingCommandBus`", because it removes the defect from every
chain that Axon builds, the event-store reads, the conflict diagnosis and the retry, with released artifacts and without
project code, and because it leaves the retry decorator to the removal steps that UP-0021 already describes.

- **The pin.** `gradle/libs.versions.toml` holds `axon = "5.4.1"`, next to a marker `UPSTREAM: UP-0021`. The Axon
  Framework BOM and the Axoniq Framework BOM share the key, so the connector, the Spring Boot starter, the
  Testcontainers module and the Kotlin extension move with it.
- **Renovate.** A package rule in `renovate.json5`, with the same marker, sets `allowedVersions` to `!/^5\.4\.2$/` for
  `org.axonframework:*` and `io.axoniq.framework:*`. Renovate does not propose 5.4.2 again, and it proposes 5.4.3 and
  every later release with the usual seven-day cooldown and a manual merge. The note it adds to that pull request points
  at the removal steps.
- **The retry decorator stays.** `ConflictRetryingCommandBus` does not change. It also gives a guarantee that
  `ConflictRetryTest` pins and that Axon's chain did not give on 5.4.2: a conflict that the bus throws is retried like a
  returned one. Its removal stays with the removal steps of UP-0021 at 5.4.3.
- **One test line.** `QualifiedName.namespace()` is nullable in 5.4.1 and non-null since 5.4.2 (#5244), so
  `EventNamesTest` no longer rebuilds the name from its own namespace. It compares the name with the namespace and the
  name of the annotation. No main source changes.
- **What 5.4.1 lacks.** The changes of 5.4.2 were checked against the code on 2026-12-05, and the command service relies
  on none of them. It runs on JDK 25 without virtual threads, which #5236 and #5279 target. It has no JPA event store
  (#5238, #5256, #5259), no event processor or token store (#5233, #5270, #5272), no subscription query (#5229) and no
  polymorphic entity (#5260). The fixes of Axoniq Framework 5.4.2 concern workflows, the PostgreSQL event store,
  multitenancy, binary metadata and snapshots, none of which the project uses.

### Consequences

- Good, because the lost wake-up of UP-0021 is gone from every message stream chain of Axon. The probe that hung 3 times
  in 4 iterations on 5.4.2 completed 6,000 of 6,000 iterations on the committed 5.4.1 build, and with only the version
  set back to 5.4.2 it hung in each of its first 3 iterations.
- Good, because the remedy uses released artifacts only and changes one line of a test.
- Bad, because Phase 4 adds the read side with event processors, a token store and subscription queries, and 5.4.1 lacks
  the 5.4.2 fixes for them: #5233 (the coordinator of the pooled streaming processor can lose a wake-up), #5272 (token
  claims of idle and busy segments are extended in time), #5270 (token store operations require a processing context)
  and #5229 (subscription queries keep their update counts and the trace context of an update). If 5.4.3 is still
  unreleased when a phase plans those components, that plan revisits this decision.
- Bad, because until 5.4.3 two workarounds stand for one defect, the pin and the retry decorator.
- Bad, because the upstream records observed on 5.4.2 were not observed again on 5.4.1 one by one. The module suites,
  which exercise their workarounds, pass on 5.4.1.

### Confirmation

- `gradle/libs.versions.toml` holds `axon = "5.4.1"`, and `dependencyInsight` resolves `axon-messaging` and
  `axon-server-connector` 5.4.1 on the runtime classpath of the command service.
- `renovate-config-validator --strict renovate.json5` accepts the rule.
- `:command-service:check` passes on 5.4.1, with `SubscribeRaceIntegrationTest` and `OverloadIntegrationTest`.
- The dependency-update advisory of [ADR-0031](0031-dependency-update-advisory-for-upstream-workarounds.md) lists
  UP-0021 with its removal criteria on every change of the `axon` key, so the pull request that lifts the pin shows
  them.

## Pros and Cons of the Options

### Hold 5.4.1 and keep the retry decorator (chosen)

- Good, because it removes the defect from every chain without project code.
- Bad, because it gives up the 5.4.2 fixes, which the read side of Phase 4 may need.

### Hold 5.4.1 and restore `RetryingCommandBus` now

- Good, because one workaround fewer stands until 5.4.3.
- Bad, because it reverts the decorator before the release that UP-0021 names as its removal criterion, and the
  guarantee for thrown conflicts that `ConflictRetryTest` pins, which Axon's chain lacked on 5.4.2, would have to be
  proven again on 5.4.1.

### Stay on 5.4.2 and wait for 5.4.3

- Good, because nothing changes in the repository.
- Bad, because the release has no date, and until then CI fails at random and a production command can wait 60 seconds
  and then fail.

### A patched copy of `AbstractMessageStream`

- Good, because the project could stay on 5.4.2.
- Bad, because a shadowed framework class depends on the order of the classpath, is invisible to dependency tools, and
  has to follow internal code of every Axon release.

### A blocking decorator of the event storage engine

- Good, because the project could stay on 5.4.2 with code of its own.
- Bad, because it blocks a thread for every read, which 5.4.2's change set out to avoid, and it has to know when the
  connector has delivered a whole response.

### A 5.4.3 snapshot build

- Good, because it contains the fix.
- Bad, because a snapshot is not reproducible: it changes under the same version, is not on Maven Central, and the build
  would need a snapshot repository.

## More Information

- UP-0021 holds the evidence: the symptom in the event-store read, a standalone reproduction of the read chain and the
  results of the probe on 5.4.2 and 5.4.1.
- Revisit when Axon Framework 5.4.3, or a later release that contains pull request #5330 or #5322, is on Maven Central:
  move the `axon` key to it, delete the Renovate rule and both markers of this pin, follow the removal steps of UP-0021,
  and set this ADR to `deprecated` with an update note. Revisit earlier when a phase plans event processors, a token
  store or subscription queries while 5.4.3 is unreleased.
- ADR-0024 keeps the decision about the retry and refers to this ADR.
- The update of 2026-12-17 (quick task 261217-e8o) deprecates this ADR, because its revisit condition is met and no new
  decision replaces it: the project follows Axon releases again. Axon Framework 5.4.3 contains pull request #5330, and
  the check of the fix ran here. Both standalone reproductions of UP-0021 completed on 5.4.3 and hung on 5.4.2, and the
  probe on the production wiring and a real Axon Server completed 6,000 of 6,000 iterations on 5.4.3, while the same
  probe with the key forced to 5.4.2 hung in its first iteration. What went: the `axon` key moved to 5.4.3, and the
  catalog comment, the Renovate package rule and their markers were deleted. This replaced Renovate pull request #186,
  which would only have moved the key. The retry decorator stays under
  [ADR-0024](0024-bounded-conflict-retry-and-typed-overload.md), because 5.4.3 does not contain the fix of
  [UP-0026](../upstream/0026-retry-dispatcher-throw-never-completes.md), which is on `main` for 5.5.0. The title, the
  file name and the text above stay as the history of the pin.
