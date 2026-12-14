---
phase: 3
phase_name: "command-walking-skeleton"
project: "Axon 5 DCB Courses"
generated: "2026-12-14"
counts:
  decisions: 4
  lessons: 18
  patterns: 14
  surprises: 6
missing_artifacts: []
---

# Phase 3 Learnings: command-walking-skeleton

This file keeps only the learnings that would change a future plan and that no owner records yet (criterion approved by
the author on 2026-12-14). Learnings already recorded by an owner (an ADR, `.claude/CLAUDE.md`, a skill,
`.planning/codebase/`, `docs/`), history and superseded items were removed; the full extraction is commit 74ee40ad. A
**Route to:** line names the owner that should take the item over. The interim retrospective is in
`.planning/RETROSPECTIVE.md`.

## Decisions

### `architectureTest` declares every file a rule reads as an input

Golden files, `docs/event-model/**`, `docs/catalogues/**` and `.planning/REQUIREMENTS.md` are declared inputs.
`serialization-jackson` gets `axon-messaging` as a `testImplementation` so `GoldenEventJsonTest` can read `@Event`.

**Rationale:** Undeclared inputs serve stale cached results (T-03-19); contracts carry Axon only as `compileOnly`, so
the annotation is absent at test runtime and reflection silently drops it. **Source:** 03-14-PLAN.md, 03-14-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md (reflection over contract annotations)

### Concurrency proofs are never weakened; races are characterisations

No sequential dispatch where contention is the subject, no timing assertions, no swallowed exception, no store purge
between tests, no retry bound raised only to hide an exhausted race. All `CommandServiceTestApplication` factories take
a `retry` parameter so tests can run at `maxRetries = 1`; the overload test asserts at least one overload and stored
events equal to `Subscribed` results; race evidence goes to JUnit `TestReporter`. Tests for behaviour that already
exists record no RED commit. The verifier's judgment-tier verdicts on these prohibitions were PASS and the author
accepted them at UAT test 118.

**Rationale:** The proofs are the core value of the project; a RED that is only a compile error would be invalid
evidence. **Source:** 03-17-PLAN.md, 03-17-SUMMARY.md, 03-18-PLAN.md, 03-18-SUMMARY.md, 03-UAT.md, 03-VERIFICATION.md

**Route to:** .planning/codebase/TESTING.md Integration test (concurrency proofs)

### Event Modeling pages: rendered SVG, tests named, decision IDs kept out

The slice template embeds a `<picture>` (dark source on `prefers-color-scheme: dark`, light `<img>` with alt text) and a
Source link to the `.mmd`; each example ends with a `Test:` line (D-35, D-36). A page covers exactly the cases of its
test classes; diagrams hold only the frames the slice has (subscribe shows `StudentRegistered` and `CourseCreated` as
the facts it reads). Boundary tables list only decision-model criteria, copied from the `@EventCriteriaBuilder`, with a
note that the idempotency criterion is added by the service; codes come from the `*Rejection` object. Pages explain
rules in words instead of citing decision IDs such as D-18. The overview board shows each frame once, and overview and
slice diagrams must agree on every frame.

**Rationale:** Docs cannot drift from code (T-03-40), and public readers cannot resolve planning IDs. **Source:**
03-09-PLAN.md, 03-09-SUMMARY.md, 03-19-PLAN.md, 03-19-SUMMARY.md, 03-23-PLAN.md, 03-23-SUMMARY.md

**Route to:** docs/templates/event-model-slice.md (Consistency boundary and Rejection codes guidance)

### Phase ADRs get fixed numbers and are written after the mechanisms exist

ADR numbers and file names were fixed in advance so sibling plans could link them in the same wave; quick task
261127-d2o (ADR-0019, Vale and typos) renumbered the Phase 3 ADRs to 0020..0024. Each ADR states what was built and
names the test or rule that confirms it in a Confirmation section. ADR-0022 records that input validation is not a
business rejection (the BFF maps construction failures to 400) and rejects ICU4J case folding.

**Rationale:** Sibling plans can link stable paths, and an ADR written after the fact records evidence, not intent.
**Source:** 03-20-PLAN.md, 03-20-SUMMARY.md, STATE.md

**Route to:** .planning/ROADMAP.md Cross-Cutting Conventions, DOC-03 row

## Lessons

### The Axoniq starter exposes Spring and Spring Boot at runtime only

`@Component` and `@ConfigurationProperties` did not compile against the starter; compile-time catalog entries were
needed, and parallel plans editing the same lines conflict textually.

**Context:** The plans assumed Spring Boot was on the main classpath. **Source:** 03-01-SUMMARY.md, 03-05-SUMMARY.md

**Route to:** .planning/codebase/STACK.md, Frameworks

### Plans leave out files their dependencies force them to touch

Plan file lists missed `governance/dependency-licences.json`, `NOTICE`, `build.gradle.kts`, `gradle/libs.versions.toml`,
`ComposeVersionsFunctionalTest.kt`; testFixtures helpers needed their own
`testFixturesImplementation(libs.kotest.assertions.core)`; a new `@Suppress` rule forced fixes in `TypedId.kt` and
`Doctor.kt` outside the plan.

**Context:** Each was a mechanical consequence of the planned change under the repository gates. **Source:**
03-01-SUMMARY.md, 03-02-SUMMARY.md, 03-05-SUMMARY.md, 03-06-SUMMARY.md, 03-15-SUMMARY.md

### kotest pitfalls under JUnit and `-Werror`

A property with `filter` can loop forever against a stub whose `toString()` is empty, leaving a spinning worker. A test
whose body returns a non-`Unit` value (`runBlocking { checkAll ... }` as an expression body) is silently skipped.
Deprecated matchers (`longs.shouldBeBetween`) fail under `-Werror`, and `Codepoint.ascii()` did not compile as an `Arb`
receiver.

**Context:** Use block bodies, stubs that cannot starve a filter, and the `comparables` variants; the retry test KDocs
state the rule. **Source:** 03-02-SUMMARY.md, 03-03-SUMMARY.md, 03-05-SUMMARY.md, 03-27-PLAN.md

**Route to:** .planning/codebase/TESTING.md, Test Structure / Naming

### JSON edge cases need explicit tests

A top-level JSON `null` never reaches a Jackson deserializer, so the null-capacity case is tested inside a message. A
constant property beside a constructor property (`CommandOverloaded.code`) needed `@JsonIgnoreProperties` and a
round-trip test.

**Context:** Both cross the Axon Server hop as JSON and were untested by the plans. **Source:** 03-03-SUMMARY.md,
03-05-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md, Test Types (JSON round trips)

### Acceptance greps must survive formatting

`: CommandExecutionException\(` counted 0 after ktfmt moved the call; a JVM method name cannot contain a colon, so test
names use commas.

**Context:** Plan acceptance criteria written against unformatted code. **Source:** 03-05-SUMMARY.md, 03-28-SUMMARY.md

### The first full build surfaces detekt, Spotless and editorconfig findings in new code

`ThrowsCount`, `ReturnCount`, `MagicNumber` (including positional literals and probe counts), `OutdatedDocumentation`,
`TooGenericExceptionCaught` (fixed with `runCatching(...).fold(...)`), `DoubleMutabilityForCollection`,
`TooManyFunctions`, undocumented companions; ktfmt reflow of KDoc and trailing commas; editorconfig-checker on
raw-string indentation.

**Context:** Recurred in plans 03-01, 03-06, 03-07, 03-10, 03-11, 03-13, 03-15, 03-17, 03-18, 03-21, 03-22, 03-24 and
03-28; each was fixed in code, never suppressed. **Source:** 03-01-SUMMARY.md, 03-06-SUMMARY.md, 03-07-SUMMARY.md,
03-10-SUMMARY.md, 03-11-SUMMARY.md, 03-13-SUMMARY.md, 03-15-SUMMARY.md, 03-17-SUMMARY.md, 03-18-SUMMARY.md,
03-21-SUMMARY.md, 03-22-SUMMARY.md, 03-24-SUMMARY.md, 03-28-SUMMARY.md

### TDD evidence needs care

RED commits need compile scaffolding (for a component test: dependencies, logback file and application class), because a
compile failure is not RED evidence. Tests pinning behaviour that already shipped pass at once, and RED tests can pass
against a skeleton (happy paths, annotation-tagged events with Axon's default resolver); some properties pass on
identity stubs by construction. Substitute evidence is a mutation check. When a test source set cannot compile under the
green gate, the red run can be observed without being committed.

**Context:** Many plans were `type: execute` with TDD mode off, so `tdd-red-evidence` was advisory or not run (and in
03-10 the JUnit XML was overwritten by GREEN). **Source:** 03-02-SUMMARY.md, 03-03-SUMMARY.md, 03-04-SUMMARY.md,
03-06-SUMMARY.md, 03-07-SUMMARY.md, 03-08-SUMMARY.md, 03-10-SUMMARY.md, 03-12-SUMMARY.md, 03-27-SUMMARY.md

### Requirements and bookkeeping drift across plans

`IDEM-01` stayed open after 03-02 (mechanism in 03-13) and `DOC-05` stayed open while sibling plans declared it. At plan
03-24 more domain requirements were complete than the plan text said. At verification REQUIREMENTS.md still showed 14 of
20 phase IDs unchecked although the code satisfied all.

**Context:** `requirements.ready-ids` and the completeness check read files at run time. **Source:** 03-02-SUMMARY.md,
03-06-SUMMARY.md, 03-24-SUMMARY.md, 03-VERIFICATION.md

### A grep gate does not prove a no-names guarantee

An eighth test publishes records whose sourced events, conflicting event and failure message contain a typed name, and
asserts the published events name only outcome, failure type and code.

**Context:** The plan's mitigation of T-03-04 was a grep for payload fields. **Source:** 03-07-SUMMARY.md

### Do not assert behaviour a later plan delivers

A first draft asserted a rejection code on a real duplicate registration before any hook set it; the mapping was proven
by publishing a record that carries a code.

**Context:** Plan 03-07 preceded the hook of plan 03-16. **Source:** 03-07-SUMMARY.md

### Parallel plans collide on shared registrations and comments

Registering the real `SubscribeStudentHandler` made every test still registering the Phase 2 `CapacityHarness` fail with
`DuplicateCommandHandlerSubscriptionException`; plan 03-11 retired the harness, but neither plan depended on the other.
A stale comment naming the deleted harness survived in a file owned by a parallel plan, and
`AxonServerSerializationIntegrationTest` had to read other events until `SubscribeStudent` existed.

**Context:** Run a full build after merging both and treat a duplicate subscription as a merge-order problem.
**Source:** 03-11-SUMMARY.md, 03-12-SUMMARY.md

### Konsist resolution details

A parent name carries its type arguments (`StateChangingCommand<R>`); `KoTypeDeclaration.packagee` is the package of the
mentioning file, so resolve through `asClassDeclaration()?.packagee`; `Konsist.scopeFromFile` takes a
repository-relative path and doubles an absolute one.

**Context:** Plans 03-15 and 03-23. **Source:** 03-15-SUMMARY.md, 03-23-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md, Architecture test (Konsist)

### Axon provides correlation data once, at the start of handling

The provider is asked before the capture advances the counter, so an event and the record of its attempt agree; a
default constructor value would have reintroduced a second counter.

**Context:** Plan 03-16. **Source:** 03-16-SUMMARY.md

**Route to:** docs/adr/0020-decision-records-as-diagnostic-events.md, decision reference bullet

### Full-build duration dominates plan time

Full builds took 12 to 22 minutes under parallel executors (machine load above 30), mostly
`:build-logic:functionalTest`; a Qodana run with a fresh work directory was stopped after 19 minutes and left to the
post-merge gate; local `check` took 21 min cold. Even documentation-only gap plans spent most of their time in
`./gradlew build`.

**Context:** Each plan ends with a green full build as a wave-boundary gate. **Source:** 03-01-SUMMARY.md,
03-07-SUMMARY.md, 03-09-SUMMARY.md, 03-13-SUMMARY.md, 03-14-SUMMARY.md, 03-19-SUMMARY.md, 03-21-SUMMARY.md,
03-26-SUMMARY.md, 03-27-SUMMARY.md, 03-28-SUMMARY.md, 03-29-SUMMARY.md

### Known flaky and pre-existing issues

`GeneratedFileCheckFunctionalTest` and `AskRulesCheckHooksFunctionalTest` failed once each and passed on rerun;
`ForbiddenVoid` at `DecisionRecordPublisherTest.kt:273` fails only when run alone; a detekt "452 compiler errors found
during analysis" message did not fail the build (later made fatal by `DetektCompilerErrorGate`, quick task 261213-wqa).

**Context:** Left untouched by the plans, worth a look when the area is next touched. **Source:** 03-01-SUMMARY.md,
03-13-SUMMARY.md, 03-14-SUMMARY.md, 03-15-SUMMARY.md, 03-21-SUMMARY.md, 03-22-SUMMARY.md, STATE.md

**Route to:** .planning/codebase/CONCERNS.md, Known Bugs

**Author decision (2026-12-14):** Each needs a tracked fix (a todo), not only a CONCERNS line.

### Documented facts need checks against sources

All 41 `Test:` names of plan 03-19 were checked by script, which plan 03-23 made a permanent rule; a draft stated
capacity 1 to 10 while `Capacity` allows 1 to 1000. Whether prose matches the tests' cases still needs reading.

**Context:** Event Modeling pages. **Source:** 03-19-SUMMARY.md, 03-23-SUMMARY.md

**Route to:** docs/templates/event-model-slice.md

### Vale, typos and Prettier shape prose

Vale rejected "unsubscriptions", "tokened", "denormalisation", "deserialise", "injectable", "will", capital "I",
possessives like "JUG's", "unguessability", plurals of ULID and KSUID, "e.g." and "i.e."; typos flagged "mis-cased".
Prettier with `proseWrap: preserve` does not enforce 120-column ADR lines; reflow once with `--prose-wrap always`, which
stays stable under Spotless.

**Context:** Reword rather than extend the vocabulary. **Source:** 03-19-SUMMARY.md, 03-20-SUMMARY.md, 03-24-SUMMARY.md,
03-26-PLAN.md, 03-29-PLAN.md, 03-29-SUMMARY.md

**Route to:** docs/tooling.md, Lint (Vale/typos)

### Regex-based architecture rules keep leaking

Five review rounds on `IdentifierArchitectureTest` each found new bypasses (`Uuid.Companion` spellings, anonymous
subclasses in argument lists, nested parentheses, headers with `=`); the durable fix was a type-resolved check over
compiled classes.

**Context:** Review findings WR-01, WR-02, WR-04, WR-06, WR-08, WR-12, WR-13, IN-20. **Source:**
03-REVIEW-DISPOSITION.md, 03-VERIFICATION.md, STATE.md

**Route to:** .planning/codebase/TESTING.md, Architecture test (Konsist)

## Patterns

### Property tests pin value types and one-way functions

Draw from the whole Unicode range mixed with tricky code points; pin idempotence, whitespace invariance, locale
independence (`tr-TR` default) and exact bounds. Through the fixture: for capacity c in 1..10 and n in 0..c,
`Subscribed` iff n < c.

**When to use:** Any valid-by-construction value, persisted normalisation or counting rule. **Source:**
03-02-SUMMARY.md, 03-03-SUMMARY.md, 03-12-PLAN.md, 03-12-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md, Test Types (unit)

### Pin new fields in a separate test file

`DecisionRecordCoreTest` instead of editing a test file another plan migrates; resource behaviour tested by putting it
on the context inside a unit of work.

**When to use:** Extending code whose existing tests another plan owns. **Source:** 03-04-PLAN.md, 03-04-SUMMARY.md

### Test double through `java.lang.reflect.Proxy`

The double fails on any call the code under test must not make.

**When to use:** Narrow use of a wide Axon interface. **Source:** 03-07-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md, Mocking

### Read the store the way a projection does

Source in a unit of work through `EventStore.transaction(context).source(SourcingCondition)` and convert payloads with
the application's converter; the store returns no tags, so a tag is proven by sourcing with a criterion that holds it.

**When to use:** Component and integration tests of stored facts. **Source:** 03-07-PLAN.md, 03-10-SUMMARY.md,
03-18-PLAN.md, 03-18-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md, Integration test

### Deterministic contention proof on Axon Server

Fixed pool sized to the contenders, `ArrivalBarrier` and `AppendBarrier` holding the first append round, fresh IDs per
test with the store never purged, results classified by cause chain into a sealed `Answer` with `Unexpected` asserted
empty, assertions on records and stored events (exact number of conflicts, one winner, every retry preceded by a
conflict). Seed with the barrier off, clear the recorder, then arm a new barrier; default wiring registers no barrier,
so test wiring equals production.

**When to use:** Any race on Axon Server, including the 12-way name race, the 40-way capacity race and the same-key
races. **Source:** 03-11-PLAN.md, 03-11-SUMMARY.md, 03-17-PLAN.md, 03-17-SUMMARY.md, 03-18-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md, Integration test

### No-false-conflict proof on records

Assert `attempt == 1` and no `Conflict` record for disjoint decisions held at the barrier.

**When to use:** Proving narrow boundaries (TEST-01). **Source:** 03-17-PLAN.md, 03-17-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md, Integration test

### Measured margin next to the derivation in an ADR

Record measurements (maximum attempts 7, 7, 8, 7, 8 against 26) beside the derivation of a bound.

**When to use:** Any mechanism with a measured safety margin. **Source:** 03-20-SUMMARY.md

**Route to:** docs/templates/adr.md

### Two enforcers sharing constants; a temporary raise proves the gate bites

When a tool cannot express a rule, enforce it with a build-logic task over the tool's report reading the same constants;
raise a bound to 99 % once to see both fail, then revert. An inert skeleton in the RED commit makes TestKit fail on
behaviour.

**When to use:** Quality gates the tool cannot express directly. **Source:** 03-21-SUMMARY.md

**Route to:** .planning/codebase/CONVENTIONS.md, Module Design (Gradle code)

### Three-level proof of an infrastructure wiring

Prove it on the real store, inside the running Spring context and in a unit specification; infrastructure tests carry no
requirement tag, the unit specification carries the requirement.

**When to use:** Process-wide wiring such as the identifier factory. **Source:** 03-28-PLAN.md, 03-28-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md, Test Types

### Tracer task then repeat

Task 1 proves the format end to end on one artifact and runs every gate once; later tasks repeat the shape. A cap-halted
task resumes with a fresh cap after a revision, keeping the earlier record.

**When to use:** Gap-closure and multi-artifact plans. **Source:** 03-01-PLAN.md, 03-26-PLAN.md, 03-27-PLAN.md,
03-28-PLAN.md, 03-29-PLAN.md, 03-30-PLAN.md, 03-32-PLAN.md, 03-32-SUMMARY.md

### Keep tool output out of the executor's context

Send long output to a temp directory and print only the directory and the last line; read the verdict file only after a
failure.

**When to use:** Long gate runs inside an agent's context budget. **Source:** 03-30-PLAN.md, 03-32-PLAN.md

**Route to:** .claude/skills/verify-touched-modules/SKILL.md, section 4

### TDD record in the summary

Each summary lists the RED commit with failing counts and why it failed, the GREEN commit and REFACTOR status, with the
`tdd-red-evidence` verdict where run.

**When to use:** Every TDD task. **Source:** 03-08-SUMMARY.md, 03-12-SUMMARY.md

### Plan pattern analogs and judgment-verified prohibitions

Plans name a pattern analog file per new test class, carry judgment-verified prohibitions as must-haves and tag each
acceptance criterion with an expected value against HEAD; the verifier surfaces prohibition verdicts as human items,
never as silent passes.

**When to use:** Plans whose quality cannot be fully machine-checked. **Source:** 03-17-PLAN.md, 03-18-PLAN.md,
03-VERIFICATION.md

### Re-verification by byte identity

The re-verification proved with `git diff --stat <previous> HEAD -- . ':!.planning' ':!docs' ':!scripts/adr'` that
backend and tooling were unchanged, so earlier fresh runs of every suite still describe HEAD, and ran only the new
tooling itself.

**When to use:** Re-verifying a phase after documentation-only gap plans. **Source:** 03-VERIFICATION.md

**Route to:** .claude/skills/orchestrate-gsd/SKILL.md, Verification before the merge

## Surprises

### Actual token use was far below every estimate

Estimated versus actual tokens: 03-01 95000/30000, 03-02 85000/9500, 03-03 60000/7400, 03-04 55000/5500, 03-05
90000/10600, 03-06 75000/11464, 03-07 took 62 min for 11 890 tokens, 03-13 100000/13500, 03-14 85000/21000, 03-15
75000/7300, 03-16 70000/6500, 03-17 75000/8600, 03-18 85000/14000, 03-19 90000/16000, 03-20 80000/13400, 03-21
100000/19000, 03-22 75000/13300, 03-23 70000/8600, 03-24 90000/30900, 03-25 40000/900, 03-26 65000/3500, 03-27
80000/11000, 03-28 90000/14000, 03-29 65000/9000, 03-30 59000/14000, 03-31 67000/3500, 03-32 66000/9000. Plan 03-09 took
about 25 min, mostly the build.

**Impact:** Estimates ran several times too high, because plans were prescriptive and held the content; duration was
dominated by the full build. **Source:** 03-01-SUMMARY.md, 03-02-SUMMARY.md, 03-03-SUMMARY.md, 03-04-SUMMARY.md,
03-05-SUMMARY.md, 03-06-SUMMARY.md, 03-07-SUMMARY.md, 03-09-SUMMARY.md, 03-13-SUMMARY.md, 03-14-SUMMARY.md,
03-15-SUMMARY.md, 03-16-SUMMARY.md, 03-17-SUMMARY.md, 03-18-SUMMARY.md, 03-19-PLAN.md, 03-19-SUMMARY.md,
03-20-SUMMARY.md, 03-21-SUMMARY.md, 03-22-SUMMARY.md, 03-23-SUMMARY.md, 03-24-SUMMARY.md, 03-25-SUMMARY.md,
03-26-PLAN.md, 03-26-SUMMARY.md, 03-27-PLAN.md, 03-27-SUMMARY.md, 03-28-PLAN.md, 03-28-SUMMARY.md, 03-29-PLAN.md,
03-29-SUMMARY.md, 03-30-SUMMARY.md, 03-31-SUMMARY.md, 03-32-SUMMARY.md

### Parallel executors share more than expected

A shared scratch log name collided with another executor's output, the commit ledger lives in the shared `.git`, and
three sibling builds against the same Docker and Gradle daemons took 22 minutes.

**Impact:** Executors need unique log names, and ledger metadata may need measuring by hand. **Source:**
03-10-SUMMARY.md, 03-11-SUMMARY.md, 03-19-SUMMARY.md

**Route to:** .claude/skills/orchestrate-gsd/SKILL.md, Executor dispatch context

### Docker unreachable from the executor shell

Runs used the orchestrator's tunnelled `DOCKER_HOST` with Testcontainers overrides; the first two attempts failed to
start Ryuk, cause unknown.

**Impact:** Integration runs from executors are fragile. **Source:** 03-21-SUMMARY.md

### Generator and drift test race in one invocation

Running `generateCatalogues` with `architectureTest` failed the drift test once.

**Impact:** Run them separately. **Source:** 03-24-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md, Run Commands

### Many UAT items could not be auto-passed

Several SUMMARY coverage blocks used verification kinds `command`, `component` or `integration`, outside the allowed
set, so UAT tests 4 to 16 needed a human pass despite claimed evidence.

**Impact:** The author passed them by hand; coverage blocks must use the allowed kinds. **Source:** 03-UAT.md

**Route to:** .claude/skills/orchestrate-gsd/SKILL.md, UAT in /gsd-verify-work

### The NFKC name-length edge is still untested

The normalised course name is unbounded as a tag value (U+FDFA expands to 18 code points), and no test runs it on Axon
Server.

**Impact:** It may touch SC1 ("never as technical errors"); it needs a test or a bound under a tracked id. **Source:**
03-VERIFICATION.md

**Author decision (2026-12-14):** Needs a tracked fix (a todo).
