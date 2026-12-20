---
phase: quick-261220-b9r
plan: 261220-b9r
subsystem: build-logic, governance scripts, texts, codebase map
tags: [adr-0029, audit, coupling-cohesion, detekt, kover, governance, codebase-map]
requires: []
provides:
  - Fixes for the twenty defects D-01 to D-20 of the ADR-0029 audit
affects: [build-logic, scripts, docs, .planning/codebase, .claude/CLAUDE.md]
tech-stack:
  added: []
  patterns:
    - "A parser of a Kover report reads it through the hardened parseSecurely, like the Qodana report"
    - "A never-exempt governance pin prints its own reason through never_exempt_reason"
    - "The codebase map cites the owner of a version instead of repeating the number"
key-files:
  created: []
  modified:
    - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt
    - scripts/governance/check-pr.sh
    - scripts/apply-github-settings.sh
    - scripts/lint.sh
    - lefthook.yml
    - .claude/CLAUDE.md
    - .planning/codebase/STACK.md
    - .planning/codebase/INTEGRATIONS.md
key-decisions:
  - "D-01 claim was true: every type-resolved detekt task passes without the bridge flag on detekt 2.0.0-alpha.8"
  - "The never-exempt table of check-pr.sh became a function, because one shared message could not carry two different reasons"
  - "The map cites owners (catalog key, mise.toml, governance pin) for every drifted version"
requirements-completed: [TEST-13, TEST-12, TEST-10, TEST-15, DOC-03, INFRA-09, CICD-08, GH-01, AIDEV-02]
duration: about 3 h
completed: 2026-12-20
status: complete
actuals:
  tokens: 60000
  tasks: 3
  commits: 11
commits: 11
plan_head_before: c02fc15ddf6ed49117e5ce50b6d525f3631ba8f1
plan_head_after: f1292a9ba6cc0eef92bcecf7decff9fb33107df8
---

# Quick Task 261220-b9r: Fix the twenty defects found by the ADR-0029 audit Summary

All twenty defects of the audit are resolved: sixteen with code or script changes, the rest with text corrections, and
no audit claim turned out to be false. The one deviation is a follow-up of D-08 that touched three more texts (see
Deviations).

## Commits (branch `worktree-agent-ac4c70f83f0c0bac8`, base `c02fc15d`)

| Commit     | Type     | Content                                                                                   |
| ---------- | -------- | ----------------------------------------------------------------------------------------- |
| `7f88753a` | test     | RED: a Kover report that declares a DOCTYPE must be rejected (D-07)                       |
| `ba9b4480` | fix      | D-01 drop the detekt bridge flag; D-07 `CoverageTiers` reads through `parseSecurely`      |
| `8110dbe3` | refactor | D-12 move `ClockedUuidV7Generator` and `IdArbs` from kernel `testFixtures` to `test`      |
| `93d6b189` | fix      | D-05, D-10, D-13, D-14, D-17 (+ two sibling wraps), D-18 stale KDoc and comments          |
| `116b6f3d` | test     | RED: each never-exempt pin prints its own reason (D-08)                                   |
| `2acae8d7` | fix      | D-08 `never_exempt_reason()` replaces `NEVER_EXEMPT_PATHS`                                |
| `a53e9355` | test     | RED: a security key without an endpoint fails the settings applier (D-09)                 |
| `429f74e3` | fix      | D-09 `check_security` dies on a declared key it has no endpoint for                       |
| `9e461df2` | fix      | D-11 mirror init-script notes, D-15 `.prettierrc.yaml` note, D-16 lefthook format glob    |
| `be0a7dd4` | fix      | D-19 `scripts/lint.sh` creates every temporary path under `TMPDIR`                        |
| `f1292a9b` | docs     | D-02, D-03, D-04, D-06, D-20, the D-01/D-08/D-12/D-17 text consequences, CLAUDE.md regen  |

## Per-defect results

| Defect | Result  | Note                                                                                              |
| ------ | ------- | ------------------------------------------------------------------------------------------------- |
| D-01   | fixed   | Claim true. `build` ran every type-resolved detekt task uncached, no bridge flag, green.          |
| D-02   | fixed   | ADR-0035 and UP-0035 name the catalog key, not alpha.7; line numbers 103-116 re-pointed.          |
| D-03   | fixed   | 25 drifted versions in the map replaced by owner citations; `owners.sh` prints nothing.           |
| D-04   | fixed   | ADR-0035 and `docs/tooling.md` describe the flag as left on 2026-12-20.                           |
| D-05   | fixed   | `build-logic/build.gradle.kts` comment corrected.                                                 |
| D-06   | fixed   | CONTRIBUTING no longer allows a suppression; skill description is one line, CLAUDE.md row clean.  |
| D-07   | fixed   | Test first (RED `7f88753a`), then `parseSecurely`.                                                |
| D-08   | fixed   | Test first (RED `116b6f3d`), then `never_exempt_reason`.                                          |
| D-09   | fixed   | Test first (RED `a53e9355`), then a loud `die`.                                                   |
| D-10   | fixed   | `GeneratedFileCheck.kt` comment.                                                                  |
| D-11   | fixed   | Both mirror notes shortened to the reason.                                                        |
| D-12   | fixed   | Two helpers moved to the kernel test source set; kernel fixture dependencies dropped.             |
| D-13   | fixed   | `RuleTagArchitectureTest` KDoc names the root `command.slice` helpers.                            |
| D-14   | fixed   | Three stale phrases dropped (`DecisionRecorder`, `DecisionRecordCoreTest`, `RegisterStudentSlice`). |
| D-15   | fixed   | `.prettierrc.yaml` note.                                                                          |
| D-16   | fixed   | `lefthook.yml` format glob lists `.env.example`, `NOTICE`, `governance/gsd-version`.              |
| D-17   | fixed   | Three comment wraps re-flowed; the CONCERNS entry now lists only the remaining formatter artefacts. |
| D-18   | fixed   | `ContainerImageArguments` KDoc says what it reads (`axonserver`, `postgres`, `ryuk` as cache input). |
| D-19   | fixed   | Three bare `mktemp` calls moved under `${TMPDIR:-/tmp}`.                                          |
| D-20   | fixed   | ADR-0045 names `io.axoniq.framework:axoniq-testcontainer` without a version.                      |

No claim was found false.

## Deviations from Plan

**1. [Rule 2 - follow-up of D-08] Three texts outside the plan's file list changed.**
Removing `NEVER_EXEMPT_PATHS` made statements about it false in
`docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md` (also got an update note dated
2026-12-20), `.claude/skills/update-dependencies/SKILL.md` (two lines) and `docs/tooling.md` (one line). Commit
`f1292a9b`. Older records under `.planning/quick/**` and `.planning/phases/**` still name `NEVER_EXEMPT_PATHS`; they
are history and were left alone.

**2. [Plan scope] D-12 `git mv`.** The first D-01/D-07 commit accidentally carried the staged renames. I undid my own
unpushed commit with a mixed reset (`git reset -q HEAD~1`, working tree kept) and committed D-01/D-07 and the move
separately. No pushed history was touched.

**3. [Commit hygiene] D-09 shifts amended.** The D-09 commit body first carried wrong shift numbers. I corrected it
with `git commit --amend` on my own unpushed commit (264-286 became 264-295; lines from 287 move by +9).

## TDD Gate Compliance

| Defect | RED commit | GREEN commit | RED evidence                                                                 |
| ------ | ---------- | ------------ | ---------------------------------------------------------------------------- |
| D-07   | `7f88753a` | `ba9b4480`   | `CoverageTiersFunctionalTest`: 10 tests, 1 failed (UnexpectedBuildSuccess)    |
| D-08   | `116b6f3d` | `2acae8d7`   | `test-check-pr.sh`: 175 passed, 1 failed (Axon plugin reason)                 |
| D-09   | `a53e9355` | `429f74e3`   | `test-apply-github-settings.sh`: 131 passed, 2 failed (key unnamed, PATCH sent) |

## Verification

| Command (verbatim)                                                                                                    | Result                                  | Commit                  |
| --------------------------------------------------------------------------------------------------------------------- | --------------------------------------- | ----------------------- |
| `mise x -- ./gradlew :build-logic:functionalTest --tests '*CoverageTiersFunctionalTest*' --console=plain`            | RED: 1 failed; after fix BUILD SUCCESSFUL | `7f88753a`, `ba9b4480`  |
| `mise x -- ./gradlew :build-logic:check --console=plain`                                                              | BUILD SUCCESSFUL (3m24s)                | Task 1 content (before the split into commits 2-4) |
| `bash scripts/governance/test-check-pr.sh`                                                                            | 176 passed, 0 failed                    | `2acae8d7`              |
| `bash scripts/test-apply-github-settings.sh`                                                                          | 133 passed, 0 failed                    | `429f74e3`              |
| `mise x -- scripts/lint.sh`                                                                                           | 14 steps, 14 passed, 0 failed, exit 0   | `be0a7dd4`              |
| `mise x -- ./gradlew checkAdrs checkUpstreamRecords :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL                        | texts, before `f1292a9b` (working tree equal to the commit) |
| `mise x -- scripts/lint.sh`                                                                                           | 14 steps, 14 passed, 0 failed, exit 0 (includes `claude-md`, link cycles, 70 shell tests) | `f1292a9b` |
| `scripts/qodana.sh`                                                                                                   | exit 0, "0 problem detected", no baseline | `f1292a9b` (HEAD printed `f1292a9ba6cc0eef92bcecf7decff9fb33107df8`) |
| `mise x -- ./gradlew build :build-logic:check :koverVerify :checkCoverageTiers --console=plain` (first run)          | FAILED: `TestSuitesFunctionalTest > a failing integration test fails check()` in `functionalTestLane2`, `StreamCorruptedException` on a TestKit daemon connection, heap dump `build-logic/java_pid67798.hprof` | `f1292a9b` |
| same command (second run, after deleting my heap dump)                                                                | BUILD SUCCESSFUL (1m43s, 301 tasks)     | `f1292a9b`              |

The first final-build failure is the one-off lane-2 out-of-memory error that `.planning/codebase/CONCERNS.md` already
records (default `-Xmx512m` of the TestKit fixture daemons). The failing test is not touched by this task. I removed
the untracked heap dump I had produced and re-ran the identical command, which passed. It is a second occurrence of an
existing concern, not fixed here (out of scope: the plan covers the audit's twenty defects).

The earlier full `build` (before the commits were split) also passed with every type-resolved detekt task executed and
the bridge flag already removed (2m9s, 301 tasks), which is the evidence for D-01.

## Version lines of the map that remain, with their owners

Checked against HEAD (`owners.sh` prints nothing):

| Doc and line      | Statement                                   | Owner                      | Owner value at HEAD        |
| ----------------- | ------------------------------------------- | -------------------------- | -------------------------- |
| STACK.md:63       | Spring Boot 4.1.3                           | catalog `spring-boot`      | 4.1.3                      |
| STACK.md:71, :74  | Axon / Axoniq Framework 5.4.3               | catalog `axon`             | 5.4.3                      |
| STACK.md:80       | Jackson 3.3.0                               | catalog `jackson`          | 3.3.0                      |
| STACK.md:85, :86  | JUnit 6.1.3, Kotest 6.2.7                   | catalog `junit`, `kotest`  | 6.1.3, 6.2.7               |
| STACK.md:89       | Testcontainers 2.0.5                        | catalog `testcontainers`   | 2.0.5                      |
| STACK.md:93       | Konsist 1.0.0-beta.1                        | catalog `konsist`          | 1.0.0-beta.1               |
| STACK.md:113-118  | Kover 0.9.11, CycloneDX 3.6.1, Foojay 1.0.0 | catalog `kover`, `cyclonedx`, `foojay` | same             |
| STACK.md:119      | Qodana JVM Community 2026.3                 | `qodana.yaml` `linter`     | 2026.3                     |
| STACK.md:123      | Mermaid CLI 12.0.1                          | catalog `image-mermaid-cli`| 12.0.1                     |
| STACK.md:125      | gradle-profiler 0.26.0                      | `mise.toml`                | 0.26.0                     |
| STACK.md:15       | `kotlin-dsl` language/API level 2.2         | ADR-0035 (plugin behaviour)| unchanged                  |
| CONVENTIONS.md:105| ktfmt 0.65                                  | catalog `ktfmt`            | 0.65                       |
| INTEGRATIONS.md:59| PostgreSQL 18.7                             | catalog `image-postgres`   | 18.7                       |

Drifted values that were replaced by an owner citation: Kotlin 2.4.21 (catalog 2.5.0), Gradle 9.9.3 (wrapper 9.9.4),
mise `min_version` 2026.11.14 (2026.12.7), uv 0.13.10 and Python 3.15.2 (0.13.15, 3.15.3), Prettier 3.10.1 (3.10.2),
detekt alpha.6 (alpha.8), Dokka 2.3.0 (2.3.1), lefthook 2.2.4 (2.3.2), the CLI tool list, Axon Server 2026.1.8
(2026.1.9), four action pins, the two MCP server versions and the GSD pin 1.23.0 (1.24.0).

## Findings no audit todo covers

- `backend/test-support` `ContainerImageArguments.kt` is a borderline name: besides the images it also carries the
  external Axon Server address, so its name is narrower than its content (ADR-0029 cohesion question 1).
- `.planning/codebase/CONCERNS.md:116` still names an old Kotlin version (T-35). Listed only; it is a risk note about
  history and was not part of the plan's edits.
- Citations that were already wrong at the base commit were not touched by this task and stay as they were; this task
  re-pointed only citations that its own edits moved.
- The lane-2 out-of-memory flake of the final build (above) is a second sighting of an existing concern.

## Known Stubs

None.

## Threat Flags

None. `CoverageTiers` moved from a plain `DocumentBuilderFactory` to the hardened `parseSecurely`, which reduces
surface, and `check_security` now fails loudly instead of silently skipping a key.

## Notes

I did not read `checkpoints.md` and `executor-examples.md` from the execution context list: the plan has no
checkpoints and no deviation needed their examples. The SUMMARY is not committed, as the task prompt requires. `STATE.md` and
`ROADMAP.md` were not touched.

## Self-Check: PASSED

- All eleven commits are ancestors of HEAD (`git rev-list --count c02fc15d..HEAD` is 11).
- Created and changed files exist at their paths; `git status --short` shows only the untracked SUMMARY.
