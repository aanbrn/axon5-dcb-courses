---
phase: quick-261215-i6i
plan: 01
subsystem: testing
tags: [testing, codebase-map, learnings-routing, adr-0029]
requires: []
provides:
  - "The 35 testing learnings of phases 1 to 3 as rules in .planning/codebase/TESTING.md"
affects: [quick-261215-i6h batch, learnings-routing todo]
actuals:
  tokens: 3000
  tasks: 3
  commits: 3
plan_head_before: 0ecbab22c565afc77f4900b0b19869d244add677
plan_head_after: 0f195086bea294d6f308ec4bc58a2b89c8976df0
tech-stack:
  added: []
  patterns: ["one owner per rule (ADR-0029): learnings routed into the codebase map, merged where they say the same thing"]
key-files:
  created: []
  modified: [".planning/codebase/TESTING.md"]
key-decisions:
  - "The boundary-case learnings go to TESTING.md (Shell self-test), not to the header of governance/governed-paths.txt, because that file is a governed path and the rule is about the test"
  - "The Codepoint.ascii() note of the kotest learning is left out"
requirements-completed: []
duration: 40min
completed: 2026-12-15
status: complete
---

# Phase quick-261215-i6i Plan 01: Route the testing learnings of phases 1 to 3 into TESTING.md Summary

**The 35 learnings of phases 1 to 3 that name `.planning/codebase/TESTING.md` as their owner are now rules in that file, each once, merged where learnings say the same thing and sharpened in place where TESTING.md already stated the rule.**

## Performance

- **Duration:** about 40 min
- **Tasks:** 3
- **Files modified:** 1 (`.planning/codebase/TESTING.md`, 50 insertions, 2 deletions)

## Accomplishments

- Integration test: the barrier and `TestReporter` bullets are sharpened, and three bullets are new (what a race test
  asserts, never weaken a concurrency proof, read the store the way a projection does).
- Architecture test (Konsist): one Konsist resolution bullet, one ArchUnit bullet, the declared-input bullet sharpened
  with T-03-19, and one bullet for the runtime classpath of reflection over contract annotations.
- Functional test (TestKit): the `--no-build-cache` exception, the three-way proof of a gate, the configuration-cache
  reuse text rule and the environment-dependence and daemon-isolation rule.
- Shell self-test: shared logic, grammar parity, `boundary_case`, the cleanup test and the token-literal rule.
- Common Patterns: two new blocks, `**Non-Vacuous Tests:**` and `**Fake Tools on PATH:**`. Test Types: two Unit Tests
  bullets and a `**Process-Wide Wiring:**` label. One bullet each in Mocking, Fixtures and Factories (Location),
  Assertion Library, Location (`src/architectureTest`) and Run Commands.

## Task Commits

1. **Task 1: concurrency proofs in Integration test** - `9a0fa53d` (docs)
2. **Task 2: Architecture test, Functional test and Shell self-test** - `d395ad40` (docs)
3. **Task 3: remaining sections and the full lint** - `0f195086` (docs)

## Verification

- `mise x -- scripts/lint.sh link-cycles latin-script` on the content of Task 1 and Task 2: both steps passed.
- `mise x -- scripts/lint.sh` on the final content (uncommitted at the time): 13 steps passed, 0 failed, 1 skipped
  (`eol`: tracked files differed from HEAD), reported as a PARTIAL run because the run had no token and the machine
  context of the CI Lint job. `mise x -- scripts/lint.sh eol` after the commit: passed.
- Task gates: Task 1 count 5 of 5, Task 2 count 15 of 15 and 0 token-shaped strings, Task 3 count 15 of 15,
  `generateCatalogues` 3 mentions, 0 history matches.
- No LEARNINGS.md file changed (`git diff --stat 0ecbab22 HEAD -- .planning/phases` is empty). The frontmatter, the
  `**Analysis Date:**` line and the footer of TESTING.md are unchanged.
- No formatter ran on TESTING.md. No Kotlin or Gradle file changed, so no Gradle check and no Qodana run.

## Files Created/Modified

- `.planning/codebase/TESTING.md` - the routed testing rules.

## Decisions Made

- The two boundary-case learnings route offered TESTING.md or the header of `governance/governed-paths.txt`. TESTING.md
  is the owner, because the list is a governed path and the rule is about the test.
- The identifier-factory entry names `CommandServiceIntegrationTest` (real store), `CommandServiceComponentTest` (Spring
  context) and `UuidGeneratorIdentifierFactoryTest` (unit, tagged `IDEM-04`), confirmed with `git grep`.
- The no-false-conflict entry cites `NarrowBoundariesIntegrationTest`, where the `attempt` assertion on disjoint
  decisions lives.

## Deviations from Plan

None - plan executed exactly as written. One line of Task 1 exceeded 120 columns and was rewrapped before the commit.

## Issues Encountered

None. The full lint took about 5.5 minutes, almost all in `shell-tests`.

## Routing table

| Source | Heading | Owner and section |
|--------|---------|-------------------|
| 01-LEARNINGS.md | Cache-invalidation wiring tested only by construction hid a real defect | TESTING.md, Functional test (TestKit), merged into the environment-dependence and daemon-isolation bullet |
| 01-LEARNINGS.md | Negative TestKit tests per gate | TESTING.md, Functional test (TestKit), gate-proof bullet |
| 01-LEARNINGS.md | Single normalise function shared by CI and tests | TESTING.md, Shell self-test, shared-logic bullet |
| 01-LEARNINGS.md | Fake `gh` with log, stdout and exit variables, chained into the real gate | TESTING.md, Common Patterns, Fake Tools on PATH, first bullet |
| 01-LEARNINGS.md | Shared-grammar parity | TESTING.md, Shell self-test, grammar-parity bullet |
| 01-LEARNINGS.md | `boundary_case <path> <governed\|ungoverned>` runs against the real commented list | TESTING.md, Shell self-test, boundary_case bullet (merged with the next learning) |
| 01-LEARNINGS.md | Pin every recorded exclusion with an ungoverned boundary case | TESTING.md, Shell self-test, boundary_case bullet (merged with the previous learning) |
| 01-LEARNINGS.md | A fake tool wrapper first on PATH, selected by a mode variable, isolates one guard per test | TESTING.md, Common Patterns, Fake Tools on PATH, second bullet |
| 01-LEARNINGS.md | Leftover-file test that cannot pass vacuously | TESTING.md, Shell self-test, cleanup bullet |
| 01-LEARNINGS.md | Isolate a TestKit daemon with a per-test `java.io.tmpdir` and assert its PID | TESTING.md, Functional test (TestKit), merged into the environment-dependence and daemon-isolation bullet |
| 01-LEARNINGS.md | Logging pass-through shim to prove which binary ran | TESTING.md, Common Patterns, Fake Tools on PATH, second and third bullets |
| 01-LEARNINGS.md | Mutation check proves a test assertion is not vacuous | TESTING.md, Common Patterns, Non-Vacuous Tests, first bullet |
| 01-LEARNINGS.md | Token-shaped literals are never allowed in artifacts | TESTING.md, Shell self-test, token-literal bullet |
| 02-LEARNINGS.md | RED is not always available; record what kind of RED a task had | TESTING.md, Common Patterns, Non-Vacuous Tests, third bullet |
| 02-LEARNINGS.md | TestKit tests that must really execute a task need `--no-build-cache` | TESTING.md, Functional test (TestKit), no-build-cache bullet (merged with the task-input learning) |
| 02-LEARNINGS.md | Konsist argument value is the unquoted literal; parameter annotations are not in `KoScope.annotations` | TESTING.md, Architecture test (Konsist), Konsist resolution bullet |
| 02-LEARNINGS.md | Suites registered after `courses.test-suites` need explicit `check` wiring | TESTING.md, Test File Organization, Location, `src/architectureTest` bullet extended |
| 02-LEARNINGS.md | Do not assert configuration-cache reuse text in TestKit | TESTING.md, Functional test (TestKit), configuration-cache bullet |
| 02-LEARNINGS.md | Prove tests ran by asserting counts | TESTING.md, Common Patterns, Non-Vacuous Tests, second bullet |
| 02-LEARNINGS.md | Test fixtures that expose framework types declare them `testFixturesApi` | TESTING.md, Fixtures and Factories, Location, `testFixturesApi` bullet |
| 02-LEARNINGS.md | Prove each test or rule with a recorded mutation run | TESTING.md, Common Patterns, Non-Vacuous Tests, first bullet |
| 02-LEARNINGS.md | TestKit proofs of task-input tracking assert SUCCESS versus UP_TO_DATE under `--no-build-cache` | TESTING.md, Functional test (TestKit), no-build-cache bullet (merged with the previous task-execution learning) |
| 03-LEARNINGS.md | `architectureTest` declares every file a rule reads as an input | TESTING.md, Architecture test (Konsist), merged into existing rule (declared inputs), plus the reflection-classpath bullet |
| 03-LEARNINGS.md | Concurrency proofs are never weakened; races are characterisations | TESTING.md, Integration test, merged into existing rules (barrier, TestReporter) plus the never-weaken bullet; the RED part is in Non-Vacuous Tests |
| 03-LEARNINGS.md | kotest pitfalls under JUnit and `-Werror` | TESTING.md, Test Framework, Assertion Library, Kotest bullet (block bodies and `runBlocking<Unit>` merged into existing rules) |
| 03-LEARNINGS.md | JSON edge cases need explicit tests | TESTING.md, Test Types, Unit Tests, JSON-edge bullet |
| 03-LEARNINGS.md | Konsist resolution details | TESTING.md, Architecture test (Konsist), Konsist resolution bullet |
| 03-LEARNINGS.md | Regex-based architecture rules keep leaking | TESTING.md, Architecture test (Konsist), ArchUnit bullet |
| 03-LEARNINGS.md | Property tests pin value types and one-way functions | TESTING.md, Test Types, Unit Tests, property-test bullet (counting rule merged into existing rule) |
| 03-LEARNINGS.md | Test double through `java.lang.reflect.Proxy` | TESTING.md, Mocking, Patterns, `Proxy` bullet |
| 03-LEARNINGS.md | Read the store the way a projection does | TESTING.md, Integration test, read-the-store bullet |
| 03-LEARNINGS.md | Deterministic contention proof on Axon Server | TESTING.md, Integration test, merged into existing barrier bullet and race-assertion bullet |
| 03-LEARNINGS.md | No-false-conflict proof on records | TESTING.md, Integration test, race-assertion bullet |
| 03-LEARNINGS.md | Three-level proof of an infrastructure wiring | TESTING.md, Test Types, Process-Wide Wiring |
| 03-LEARNINGS.md | Generator and drift test race in one invocation | TESTING.md, Test File Organization, Run Commands, paragraph after the command block |

## Left out

- The `Codepoint.ascii()` note of the learning "kotest pitfalls under JUnit and `-Werror`" (it did not compile as an
  `Arb` receiver): the compiler reports it at once, so it guards no failure a reader would meet.

## Author decisions

None of the 35 items carries one.

## Cross-item notes

For the orchestrator:

- The CONVENTIONS learning "Two enforcers sharing constants; a temporary raise proves the gate bites" (quick
  261215-i6j) is close to the mutation rule now in `**Non-Vacuous Tests:**`.
- The docs/tooling.md learning "Repoint, never delete, a governance boundary case" (quick 261215-i6k) concerns the
  boundary cases whose rule is now in Shell self-test.
- The reuse assertion of `ConventionsFunctionalTest` (`a second run reuses the configuration cache`) can flake for the
  same Gradle-internal property (`platform.random.idempotence.check.rate`). That is relevant to the flaky-test todo of
  quick 261215-i6j. TESTING.md states only the rule, not the flake.

## Known Stubs

None.

## Threat Flags

None.

## Self-Check: PASSED

- `.planning/codebase/TESTING.md` modified: FOUND, three commits `9a0fa53d`, `d395ad40`, `0f195086` are ancestors of
  HEAD.
