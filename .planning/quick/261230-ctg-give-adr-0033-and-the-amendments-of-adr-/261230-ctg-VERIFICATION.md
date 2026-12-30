---
phase: quick-261230-ctg
verified: 2026-12-30T09:23:02Z
status: passed
score: 9/9 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".github/workflows/ci.yml"
  - ".planning/PROJECT.md"
  - ".planning/codebase/ARCHITECTURE.md"
  - ".planning/codebase/CONCERNS.md"
  - ".planning/codebase/CONVENTIONS.md"
  - ".planning/codebase/STRUCTURE.md"
  - ".planning/codebase/TESTING.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261230-ctg-give-adr-0033-and-the-amendments-of-adr-/261230-ctg-PLAN.md"
  - ".planning/quick/261230-ctg-give-adr-0033-and-the-amendments-of-adr-/261230-ctg-SUMMARY.md"
  - ".planning/todos/completed/2026-12-20-move-the-two-amendments-of-adr-0010-to-their-owners.md"
  - ".planning/todos/completed/2026-12-20-retitle-or-split-adr-0033-to-the-scope-it-decides.md"
  - "build-logic/build.gradle.kts"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/resources/junit-platform.properties"
  - "build-logic/src/main/kotlin/courses.test-suites.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt"
  - "docs/adr/0009-repository-layout-and-project-naming.md"
  - "docs/adr/0010-test-levels-as-jvm-test-suites.md"
  - "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
  - "docs/adr/0054-gsd-execute-phase-gates-run-gradle-and-qodana.md"
  - "docs/adr/0058-test-fixtures-hold-only-test-helpers.md"
  - "docs/adr/0059-ci-re-runs-the-command-service-integration-suite.md"
  - "docs/tooling.md"
  - "scripts/ci/dump-java-processes.sh"
  - "scripts/ci/functional-test-inputs.sh"
covered_digest: "v4:sha256:99add815ca3ff12a8fd55f7f4431d537c7f7b362a4660fb1f20900ebfde980ba"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 8/9
  gaps_closed:
    - "No live text still holds the old wording of the fixture rule or contradicts the new one"
  gaps_remaining: []
  regressions: []
---

# Quick task 261230-ctg: Verification Report

**Goal:** ADR-0033 decides the execution of the TestKit suite, locally and on CI. ADR-0010 decides the test levels only.
ADR-0058 holds the rule on test fixtures, ADR-0059 the CI re-run. Nothing is lost or changed beyond what the author
approved, and every citation leads to the right record.
**Verified at:** HEAD dedcaccc (with the merged quick task 261230-l38 and the uncommitted record in STATE.md), against a22f1b52
**Status:** passed
**Re-verification:** Yes, of 78f373fe..eaf8d0e0, without the files that the merge of `origin/main` brought

## Observable truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | ADR-0033 is found by title and file name, and its first section separates every run from CI only | VERIFIED | Unchanged since 78f373fe |
| 2 | ADR-0010 holds the test levels, nothing on fixture content or the CI re-run | VERIFIED | Unchanged |
| 3 | A module that breaks the fixture rule fails with a message that names ADR-0058, and a test proves it | VERIFIED | Only the first sentence of the message changed, which no test asserts; `ADR_PATH` and its assertion stand. `:build-logic:check` with all lanes passed, as the coordinator reports |
| 4 | Old sentences stand word for word in one record, except the listed ones | VERIFIED | Since the first report the rule sentence changed, with the author's approval; ADR-0058, More Information, says so |
| 5 | No ADR holds a Gradle command of `ci.yml` or the watchdog argument | VERIFIED | Unchanged |
| 6 | Every live citation names the right record, and every ADR path exists | VERIFIED | No citation moved; what they say fits the record again |
| 7 | Workflow, scripts and build script differ in comments only | VERIFIED | Untouched since 78f373fe |
| 8 | Both todos completed with an outcome, unit F6 done | VERIFIED | Unchanged |
| 9 | No live text holds the old wording or contradicts the new one | VERIFIED | `STRUCTURE.md` lines 207 and 230 and ADR-0009 carry the new wording; a search of the live files finds the old one only in ADR-0058, More Information, as history |

**Score:** 9/9

## The new wording against the code

True. Every declaration in the fixtures of `:contracts-kernel` and `:command-service` serves at least two test suites,
directly or through another fixture (`registerCommandSlices` reaches `test` and `integrationTest` through
`CommandServiceFixture` and `CommandServiceTestApplication`). The new wording stands in ADR-0058 with its title, in Build
Rules of `.claude/CLAUDE.md`, in the failure message and in the comment of `courses.test-suites.gradle.kts`.
ADR-0010, ARCHITECTURE.md, TESTING.md, CONVENTIONS.md, PROJECT.md and TEST-12 agree with it. ADR-0059 keeps the width of
120 characters.

## Checks run on b71d7ec9

`checkAdrs`: BUILD SUCCESSFUL. Lint steps typos, vale, editorconfig, link-cycles and link-anchors: 5 passed.

## Warnings (none blocks the goal)

1. **Revisit criterion in two records:** ADR-0054 and ADR-0059 both say what to do for another Axon Server suite. The
   coordinator keeps it, because each names a different action.

The other earlier warnings are settled: ADR-0009 has its update note (eaf8d0e0), the two closed todos are
gone from Pending Todos in STATE.md, and ADR-0058, Consequences, now says what the check enforces and what it cannot see.

## Remarks for a newcomer (the author judges clarity)

- ADR-0059: "That is how CI could replay this suite" comes before the explanation it announces; "the job command" is
  defined late; "Phase 2", "GSD" and "host scenario" are thin.
- ADR-0058: "the licence and stale-suppression checks" are never introduced; "Konsist", "Dokka", "quick task" and
  "empty-`main` flag" are jargon; "Why not the scripts" is one long paragraph.
- ADR-0033, first section: D-19 and D-20 are codes; "Every run" leaves out the shared TestKit home.

## Human verification required

None. The coordinator reports that the author read the five records on 2026-12-30 and finds them clear, which answers
coverage item D5 of the SUMMARY. The remarks above stay as remarks.

---

_Verifier: Claude (gsd-verifier)_
