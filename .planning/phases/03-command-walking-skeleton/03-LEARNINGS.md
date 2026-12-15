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

### Phase ADRs get fixed numbers and are written after the mechanisms exist

ADR numbers and file names were fixed in advance so sibling plans could link them in the same wave; quick task
261127-d2o (ADR-0019, Vale and typos) renumbered the Phase 3 ADRs to 0020..0024. Each ADR states what was built and
names the test or rule that confirms it in a Confirmation section. ADR-0022 records that input validation is not a
business rejection (the BFF maps construction failures to 400) and rejects ICU4J case folding.

**Rationale:** Sibling plans can link stable paths, and an ADR written after the fact records evidence, not intent.
**Source:** 03-20-PLAN.md, 03-20-SUMMARY.md, STATE.md

**Route to:** .planning/ROADMAP.md Cross-Cutting Conventions, DOC-03 row

## Lessons

### Plans leave out files their dependencies force them to touch

Plan file lists missed `governance/dependency-licences.json`, `NOTICE`, `build.gradle.kts`, `gradle/libs.versions.toml`,
`ComposeVersionsFunctionalTest.kt`; testFixtures helpers needed their own
`testFixturesImplementation(libs.kotest.assertions.core)`; a new `@Suppress` rule forced fixes in `TypedId.kt` and
`Doctor.kt` outside the plan.

**Context:** Each was a mechanical consequence of the planned change under the repository gates. **Source:**
03-01-SUMMARY.md, 03-02-SUMMARY.md, 03-05-SUMMARY.md, 03-06-SUMMARY.md, 03-15-SUMMARY.md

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

### Full-build duration dominates plan time

Full builds took 12 to 22 minutes under parallel executors (machine load above 30), mostly
`:build-logic:functionalTest`; a Qodana run with a fresh work directory was stopped after 19 minutes and left to the
post-merge gate; local `check` took 21 min cold. Even documentation-only gap plans spent most of their time in
`./gradlew build`.

**Context:** Each plan ends with a green full build as a wave-boundary gate. **Source:** 03-01-SUMMARY.md,
03-07-SUMMARY.md, 03-09-SUMMARY.md, 03-13-SUMMARY.md, 03-14-SUMMARY.md, 03-19-SUMMARY.md, 03-21-SUMMARY.md,
03-26-SUMMARY.md, 03-27-SUMMARY.md, 03-28-SUMMARY.md, 03-29-SUMMARY.md

## Patterns

### Pin new fields in a separate test file

`DecisionRecordCoreTest` instead of editing a test file another plan migrates; resource behaviour tested by putting it
on the context inside a unit of work.

**When to use:** Extending code whose existing tests another plan owns. **Source:** 03-04-PLAN.md, 03-04-SUMMARY.md

### Tracer task then repeat

Task 1 proves the format end to end on one artifact and runs every gate once; later tasks repeat the shape. A cap-halted
task resumes with a fresh cap after a revision, keeping the earlier record.

**When to use:** Gap-closure and multi-artifact plans. **Source:** 03-01-PLAN.md, 03-26-PLAN.md, 03-27-PLAN.md,
03-28-PLAN.md, 03-29-PLAN.md, 03-30-PLAN.md, 03-32-PLAN.md, 03-32-SUMMARY.md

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

### Docker unreachable from the executor shell

Runs used the orchestrator's tunnelled `DOCKER_HOST` with Testcontainers overrides; the first two attempts failed to
start Ryuk, cause unknown.

**Impact:** Integration runs from executors are fragile. **Source:** 03-21-SUMMARY.md
