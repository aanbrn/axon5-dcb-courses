---
phase: 2
phase_name: "Runtime Infrastructure & DCB Spikes"
project: "Axon 5 DCB Courses"
generated: "2026-12-14"
counts:
  decisions: 5
  lessons: 25
  patterns: 27
  surprises: 3
missing_artifacts: []
---

# Phase 2 Learnings: Runtime Infrastructure & DCB Spikes

This file keeps only the learnings that would change a future plan and that no owner records yet (criterion approved by
the author on 2026-12-14). Learnings already recorded by an owner (an ADR, `.claude/CLAUDE.md`, a skill,
`.planning/codebase/`, `docs/`), history and superseded items were removed; the full extraction is commit 74ee40ad. A
**Route to:** line names the owner that should take the item over. The interim retrospective is in
`.planning/RETROSPECTIVE.md`.

## Lessons

### Grep for a retired name beyond the files the plan lists

`docs/performance.md` described `abi_change` as "An API change to `Greeting.kt`" in a second place the plan did not
list.

**Context:** A repository-wide grep for remaining references found it. **Source:** 02-03-SUMMARY.md

### Renovate custom-regex `matchStrings` anchored with `^` found no dependencies

The log said "No dependencies found in file for custom regex manager" for both files.

**Context:** Replacing `^` with `\b` extracted all five images. **Source:** 02-12-SUMMARY.md

**Route to:** renovate.json5, comment above the image regex manager

### Renovate's built-in docker-compose manager also picks up spike compose files

The local extraction lists compose files under `.planning/spikes` and `.claude/skills/spike-findings-*/sources`
(`eclipse-temurin:25-jre`, `spike005-*:latest`).

**Context:** This can create noisy PRs; excluding them was deferred as out of scope. **Source:** 02-12-SUMMARY.md

**Route to:** renovate.json5

### The MVP mode guard does not fit a non-story phase goal

ROADMAP marks Phase 2 `Mode: mvp`, but the goal is not a "As a ..., I want ..., so that ..." story, so the MVP guard
would refuse.

**Context:** The verifier did not refuse because the goal and five success criteria state observable outcomes; rewriting
the goal is a planning fix. **Source:** 02-VERIFICATION.md

**Route to:** .planning/ROADMAP.md, phase Mode lines

**Author decision (2026-12-14):** Fix the Mode lines of non-story phases through a GSD command (`/gsd-phase`); when the
guard does not fit, stop and ask.

## Patterns

### Tracer first, then expansion, with the tracer gate re-run

Task 1 builds the thinnest end-to-end path (settings to a green vector test; catalog image to test input to singleton to
test; catalog to compose to host test; the compose-smoke job for the wrapper and mirror; the doctor check on the
author's machine), the `<verify>` is re-run after the last change, and later tasks add behaviour test-first with RED
committed before GREEN. Each plan lists its edge cases as `must_haves` truths; tracer-shaped tests that pass on arrival
are recorded as such.

**When to use:** GSD plan execution. **Source:** 02-01-PLAN.md, 02-04-PLAN.md, 02-06-PLAN.md, 02-07-PLAN.md,
02-09-SUMMARY.md, 02-10-SUMMARY.md, 02-11-SUMMARY.md, 02-12-SUMMARY.md, 02-13-SUMMARY.md, 02-14-SUMMARY.md,
02-24-SUMMARY.md, 02-25-SUMMARY.md, 02-31-SUMMARY.md

### Parse the coverage XML in the test instead of grepping

A TestKit test parses Kover's `report.xml` and requires covered `LINE` counters per suite and `covered="0"` for code
reached by no test; a negative grep for `disabledForTestTasks` guards against excluding a suite.

**When to use:** Proving a coverage tool instruments what it should. **Source:** 02-04-PLAN.md, 02-04-SUMMARY.md

### Guard-mutation acceptance criteria

Criteria such as "no exclude covers `testFixtures`", "no version number in `docs/tooling.md`", "ask rule count stays
55", relaxing `cache-read-only`, wrapping Qodana or leaving a throwaway VM behind are checked by grep, jq, `git diff` or
`git log` against the plan base and annotated `GUARD MUTATION` with the change they catch.

**When to use:** Any acceptance criterion that protects a deliberate restriction. **Source:** 02-02-PLAN.md,
02-04-PLAN.md, 02-05-PLAN.md, 02-24-PLAN.md, 02-25-PLAN.md, 02-26-PLAN.md, 02-31-PLAN.md

### Repoint, never delete, a governance boundary case

When a module is retired, the governance `boundary_case` lines keep their intent against new paths (T-02-52), and
`test-check-pr.sh` is re-run (132 passed, 0 failed).

**When to use:** Removing or moving a path referenced by governance tests. **Source:** 02-03-PLAN.md, 02-03-SUMMARY.md

**Route to:** docs/tooling.md (governance tests)

### Line-scanning checks instead of a parser

Compose files are scanned line by line for `image:` entries, like `ToolingTableCheck` scans `docs/tooling.md` and
`mise.toml`, with sorted problems in one exception.

**When to use:** Simple structural checks over config files where a full parser adds a dependency. **Source:**
02-10-SUMMARY.md

### Policy and mirror checks match whole names

`checkNotice` matches artifacts as whole names, so `io.axoniq:connector-extra` does not mention `io.axoniq:connector`.

**When to use:** Any human-readable document that must stay consistent with a machine-readable list. **Source:**
02-13-SUMMARY.md

### Override a convention-plugin default in the fixture, not in the check

**When to use:** TestKit fixtures for governance checks that need a different default. **Source:** 02-15-SUMMARY.md

### Normalise a record by moving text, not rewording

A script moves text verbatim, a word-diff shows only structure changes, and the SUMMARY shows `git diff --stat` plus
status/date/deciders before and after (T-02-44).

**When to use:** Retrofitting an existing ADR or record to a new template. **Source:** 02-19-PLAN.md, 02-19-SUMMARY.md
