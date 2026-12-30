---
phase: quick-261230-cte
verified: 2026-12-30T11:39:21Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".planning/codebase/ARCHITECTURE.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261230-cte-keep-axoniq-testcontainer-off-the-runtim/261230-cte-PLAN.md"
  - ".planning/quick/261230-cte-keep-axoniq-testcontainer-off-the-runtim/261230-cte-SUMMARY.md"
  - ".planning/todos/completed/2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md"
  - "backend/architecture-rules/build.gradle.kts"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuntimeClasspathArchitectureTest.kt"
  - "backend/command-service/build.gradle.kts"
  - "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
  - "docs/tooling.md"
  - "docs/upstream/0037-axoniq-testcontainer-compile-scope.md"
covered_digest: "v4:sha256:b12cb9ed56d9ac2594582d909b3244faefcdbc406b6dd68f617d140caa38ca30"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 8/8
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261230-cte: Verification Report

**Goal:** the runtime classpath of `:command-service` holds no test library that `axoniq-testcontainer` brings. The
service context still starts and the integration tests keep Testcontainers. `RuntimeClasspathArchitectureTest` fails the
build when a test library returns and cannot pass on an empty or incomplete classpath. The records and pages say what is
true, and the todo is completed.
**Verified at:** 0be18c35, the merge of `origin/main` into the branch, against 82eff7eb
**Status:** passed
**Re-verification:** Yes, after that merge. Since e7c0ecc7 no file of the task changed except the work plan note, which
gained one row on AxonFramework #5446 for another task. The other changes come from pull requests #388 and #389

## Observable truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | No jar on the runtime classpath of `:command-service` holds a test library of `axoniq-testcontainer` | VERIFIED | `dependencies --configuration runtimeClasspath` lists none; only the `junit-bom` and `testcontainers-bom` nodes. Against 82eff7eb exactly 20 components left and none was added. The service is unchanged since |
| 2 | The service context starts without the module | VERIFIED | `componentTest --rerun`: 13 tests, 0 failures. `componentTestRuntimeClasspath` holds neither `axoniq-testcontainer` nor `testcontainers` |
| 3 | The integration tests still get Testcontainers through `:test-support` and pass | VERIFIED | `integrationTestRuntimeClasspath` resolves the same 198 components and versions as at 82eff7eb. The passing run is the one reported for 9886e702, not repeated here; only the SUMMARY differs since |
| 4 | The build fails when such a library reaches a shipped backend module, and the message names the jars | VERIFIED | In a temporary clone at e7c0ecc7: without the exclusion red with the same 15 jars. At the first report also red with `runtimeOnly` Awaitility in `:contracts-events`, 2 jars. `:architecture-rules:check` runs the suite |
| 5 | The check cannot pass on a classpath without the libraries behind the modules | VERIFIED | In the clone at the first report, `isTransitive = false` and no exclusion: red, "lacks the auto-configuration of Spring Boot". The commit since changes the name only |
| 6 | The marker stands, and UP-0037 has `workaround: true` and the way back | VERIFIED | `build.gradle.kts` line 20; `checkUpstreamRecords` passes. Read with `gh`: issue 889 open with milestone Release 5.6.0, newest release 5.4.3, the POM at 1918b744 still compile scope |
| 7 | ADR-0045 says that test libraries stay out and what checks it | VERIFIED | Bullet "Test libraries stay out", Confirmation and the dated note; "ship today" stands only in dated notes; `checkAdrs` passes |
| 8 | The tooling page, the map and `.claude/CLAUDE.md` name the check | VERIFIED | `docs/tooling.md` line 127, map line 262, CLAUDE.md line 389. `generate-claude-md` in the clone left no diff |

**Score:** 8/8

The five artifacts and three key links of the plan pass `verify.artifacts` and `verify.key-links`. The todo lies in
completed with `status: completed` and its outcome, and unit G7 is marked done.

UP-0037 on the auto-configuration was checked against the jars: two of its 64 classes name the module, their
superclasses are in `spring-boot-testcontainers`, and none of the 122 jars on the runtime classpath refers to
`ConnectionDetailsFactories`. The start with the bare runtime classpath against Axon Server was not repeated.

## Closed since the first report

The configuration was named `shippedRuntimeClasspath`, which `courses.licences` takes into the SBOM of the module.
e7c0ecc7 names it `shippedLibraries` and says why in a comment. The property
`courses.shippedRuntimeClasspath` keeps its name.

- The SBOM of `:architecture-rules` holds 70 components again, with no Axoniq starter, WebFlux, Netty or
  auto-configuration of Spring Boot among them. The sentence of ADR-0012 on runtime classpaths is true again.
- The renamed configuration resolves the same 122 modules and projects in the same versions as the old one.
- `RuntimeClasspathArchitectureTest` passes with `--rerun` (2 of 2).

The PLAN and the SUMMARY are history and use the earlier name. No other tracked file names it.

## Still open

Nothing. The record of the orchestrator in `.planning/STATE.md`, not yet committed, no longer lists the todo as pending
and holds the row of this quick task.

On the merged content `spotlessCheck`, `checkAdrs`, `checkUpstreamRecords` and `:architecture-rules:architectureTest`
pass and `generate-claude-md` leaves no diff, as the orchestrator reports. They were not repeated here.

## Remarks

- `RuntimeClasspathArchitectureTest.kt` line 42 sends the reader to the build script of the service for an exclusion.
  That example goes with the workaround, and "How to verify removal" of UP-0037 does not name the message.
- The list of what does not ship has a second copy: `build.gradle.kts` of `:architecture-rules` line 63 filters
  `test-support`, while ADR-0045 and `dependency-submission.yml` line 61 hold the list. A new module that does not ship
  would be checked and fail, not be missed.
- The map (line 262) and CLAUDE.md (line 389) list the new test among "Konsist suites". It uses no Konsist, like
  `IdentifierArchitectureTest` before it.

## Review questions of ADR-0029

| Artifact | Outcome |
|----------|---------|
| `RuntimeClasspathArchitectureTest.kt` | One rule with its controls, name states it, placed beside its neighbour. See the first remark |
| `backend/architecture-rules/build.gradle.kts` | Question 2: second remark. The comment owns the reason for the name |
| `backend/command-service/build.gradle.kts`, UP-0037, ADR-0045, `docs/tooling.md` | No finding |
| Map, `.claude/CLAUDE.md` | Third remark |
| Work plan note, completed todo | No finding |

## Advisory (new scope, unevidenced)

None.

## What is left for after the merge

The SBOM of the repository on GitHub, as the Confirmation of ADR-0045 says, once the submission workflow ran on the
merge commit.

## Human verification required

None for the must-haves. Whether the texts read well is the author's judgment (coverage item D6 of the SUMMARY).

---

_Verifier: Claude (gsd-verifier)_
