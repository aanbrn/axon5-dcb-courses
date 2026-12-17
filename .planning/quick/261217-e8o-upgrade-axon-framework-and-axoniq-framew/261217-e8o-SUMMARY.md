---
phase: quick-261217-e8o
plan: 01
subsystem: deps
tags: [axon, axoniq, upgrade, renovate, upstream-records, adr]

requires:
  - phase: quick-261209-kz2
    provides: UP-0021 and UP-0026 updated after the upstream changes of 2026-12-08
provides:
  - Axon Framework and Axoniq Framework 5.4.3 on the whole build, with the pin of ADR-0027 lifted
  - evidence that the UP-0021 fix works on 5.4.3, each run with a hanging 5.4.2 control
  - UP-0021, UP-0026, UP-0002, ADR-0027, ADR-0024 and UP-0032 telling the state of 2026-12-17
  - a codebase map, two skill files and a regenerated .claude/CLAUDE.md without the pin
affects: [phase-4-read-side, upstream-records, renovate]

plan_head_before: ae7a937f40537ca38ebb994708d2bcc4fc0c6821
plan_head_after: 63c222312491108a16bddc10f9c686298e4db634

actuals:
  tokens: 14500 # chars/4 over the realized diff (57,950 characters); the SUMMARY itself is not counted
  tasks: 3
  commits: 3

tech-stack:
  added: []
  patterns:
    - "A probe that is meant to hang on the old release gets a control run on it; a control that does not hang means the probe is fixed, never the threshold"

key-files:
  created: []
  modified:
    - gradle/libs.versions.toml
    - renovate.json5
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
    - docs/upstream/0021-stacked-message-stream-lost-callback.md
    - docs/upstream/0026-retry-dispatcher-throw-never-completes.md
    - docs/upstream/0002-conflict-diagnosis-completion-exception.md
    - docs/upstream/0032-tag-resolver-contract.md
    - docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md
    - docs/adr/0024-bounded-conflict-retry-and-typed-overload.md
    - .planning/codebase/ (STACK, ARCHITECTURE, CONCERNS, CONVENTIONS, INTEGRATIONS, STRUCTURE, TESTING)
    - .claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md
    - .claude/skills/dynamic-consistency-boundaries/README.md
    - .claude/CLAUDE.md

key-decisions:
  - "UP-0021 stays fixed-upstream: the decorator stays for UP-0026, whose fix (#5380) is not in 5.4.3"
  - "ADR-0027 is deprecated, not superseded: no new decision replaces it"
  - "ConflictRetryingCommandBus keeps its logic; only its comments changed"

requirements-completed: [UPS-01, UPS-02, UPS-04, CICD-04]

duration: about 70 min (the start was not recorded; the first commit is at 10:59 +0700, the last gate ended at 11:25 +0700)
completed: 2026-12-17
status: complete
---

# Quick Task 261217-e8o: Upgrade Axon Framework and Axoniq Framework to 5.4.3 Summary

**The `axon` key moved from 5.4.1 to 5.4.3 and the pin of ADR-0027 is gone, after both reproductions and a rebuilt in-service
probe (6,000 iterations, 0 hangs) showed the UP-0021 fix working on 5.4.3, each with a 5.4.2 control that hung; the retry
decorator stays because 5.4.3 lacks the UP-0026 fix.**

## Performance

- **Tasks:** 3 of 3 (one tracer, two auto)
- **Commits:** 3 (measured from the ledger: `ae7a937f..63c22231`)
- **Files modified:** 20 (121 insertions, 125 deletions)

## Accomplishments

- Both programs of the UP-0021 reproduction, built as a throwaway Gradle build over `axon-messaging` from Maven Central,
  ran five times each: every 5.4.3 run printed `COMPLETED`, every 5.4.2 run printed `HANG`.
- The in-service spin probe was rebuilt on the production wiring and a real Axon Server and completed 6,000 of 6,000
  iterations on 5.4.3 (582 s, log names `axon-messaging-5.4.3.jar`, 339,455 spins). With the key forced to 5.4.2 it hung in
  the first iteration, twice.
- The catalog comment of the pin and the Renovate package rule with its note are deleted, and the change carries
  everything Renovate pull request #186 proposed (it changed only the `axon` key).
- The comments of the retry decorator and of its registration are true on 5.4.3. No logic changed, and both
  `UPSTREAM: UP-0021` markers stay.
- UP-0021, UP-0026, UP-0002, ADR-0027 (deprecated) and ADR-0024 hold dated evidence of the 5.4.3 check.
- The codebase map, two skill files and a regenerated `.claude/CLAUDE.md` no longer state the pin.

## Task Commits

1. **Task 1: Prove the UP-0021 fix on 5.4.3, lift the pin and run the whole build on 5.4.3** - `061297b8` (fix)
2. **Task 2: Record the lift in UP-0021, UP-0026, UP-0002, ADR-0027 and ADR-0024** - `64b4895d` (docs)
3. **Task 3: Bring the codebase map, the two skill files and the generated CLAUDE.md to 5.4.3** - `63c22231` (docs)

The tracer feedback gate: the verify of Task 1 ran on the tree before the commit, `⚡ Tracer verified end-to-end -
expanding`.

## Facts (read-only checks of 2026-12-17)

| # | Fact | Source |
| --- | --- | --- |
| F1 | "Axon Framework v5.4.3", tag `axon-5.4.3`, published 2026-12-08T13:55:54Z, is the latest release. Its notes list #5330, #5321, #5329, #5320, #5331 and others | `gh api repos/AxonIQ/AxonFramework/releases/latest` and `releases/tags/axon-5.4.3` |
| F2 | The merge commit `1ae0e4dc9d` of #5330 is contained in the tag (compare to the tag: ahead 25, behind 0) | `gh api repos/AxonIQ/AxonFramework/compare/1ae0e4dc9d...axon-5.4.3` |
| F3 | `latest` and `release` of `axon-framework-bom`, `axoniq-framework-bom`, `axon-messaging` and `axon-kotlin` are 5.4.3 on Maven Central; nothing newer exists (lastUpdated 20261208134824, 20261208151330, 20261208134830) | `maven-metadata.xml` on repo.maven.apache.org |
| F4 | #5380 (UP-0026) is merged into `main` as `723ad2c2fb`, milestone "Release 5.5.0", and absent from the tag (compare: diverged, behind 386). #5359 (UP-0018): `38ec72fd61`, milestone 5.5.0, absent from the tag (diverged, behind 320). #5327 (UP-0002): open, milestone 5.5.0 | `gh api repos/AxonIQ/AxonFramework/pulls/{5380,5359}` and `issues/5327`, compare to the tag |
| F5 | The last commit touching `AsyncRetryScheduler.java` at the tag is still `fe22bc9995` | `gh api .../commits?sha=axon-5.4.3&path=...AsyncRetryScheduler.java` |
| F6 | Milestone "Release 5.5.0": open, due 2027-01-14, 131 closed and 61 open on 2026-12-17. "Release 5.4.3" is closed (25 of 25, no due date). A milestone "Release 5.4.4" exists with 2 closed items | `gh api .../milestones` |
| F7 | `axoniq-spring-boot-autoconfigure` 5.4.3 still declares `axoniq-testcontainer` in compile scope (the planner's check; the build resolves `axoniq-testcontainer` through the same BOM and `checkDependencyLicences` passed) | Plan fact F4 |
| F8 | Renovate pull request #186 changed only `gradle/libs.versions.toml` | Plan fact F5 |

## Advisory table: every record with product `axon` against 5.4.3 (P6, UPS-04)

| Record | Upstream item | State on 2026-12-17 | In 5.4.3? | Record changed |
| --- | --- | --- | --- | --- |
| UP-0001 | #5326 | open, milestone 5.5.0 | no | no |
| UP-0002 | #5327 | open, milestone 5.5.0 | no | yes (names 5.4.3 as planned fix release) |
| UP-0003 | axoniq-framework#811 | open, milestone 5.8.0 (Axoniq repository) | no | no |
| UP-0004 | #5328, #5374, #5387 | #5328 open (5.5.0), #5374 closed without milestone and not in the notes, #5387 open (5.5.0) | no | no |
| UP-0005 | #3761 | open, milestone 5.7.0 | no | no |
| UP-0007 | axoniq-framework#812 | open, milestone 5.5.0 (Axoniq repository) | no | no |
| UP-0014 | PR #5124 | open, milestone 5.6.0 | no | no |
| UP-0018 | #5350, PR #5359 | merged into `main`, milestone 5.5.0 | no | no |
| UP-0020 | #5372, PR #5392 | open, milestone 5.5.0 | no | no |
| UP-0021 | PR #5322, #5330 | #5330 merged into `axon-5.4.x` | **yes** | yes (state and evidence) |
| UP-0026 | #5379, PR #5380 | merged into `main`, milestone 5.5.0 | no | yes (state of 2026-12-17) |
| UP-0032 | forum topic 6865 | no fix; the record describes `main` | n/a | one statement dated (see Deviations) |

## Run results

### Reproductions (removal step 1 of UP-0021)

Standalone Gradle build in a new directory under `$HOME`, run through the repository wrapper (`./gradlew -p <dir>`),
`axon-messaging` plus `slf4j-api`, `jspecify` and `reactor-core`, JDK 25. Output in the scratchpad `repro-runs.log`.

| Program | 5.4.3 (5 runs) | 5.4.2 control (5 runs) |
| --- | --- | --- |
| single-entry stream | `COMPLETED with payload` x5 | `HANG: TruncateFirst[NOT_READY]{...}` x5 |
| sourcing chain | `COMPLETED with 2 entries` x5 | `HANG: CompletionCallback[NOT_READY]{...}` x5 |

### In-service event-store probe (step 6 of UP-0021)

`SourcingHangProbeIntegrationTest`, a scratch test in the `integrationTest` source set for the runs only (deleted
afterwards, never committed). Production enhancer, a real Axon Server, `AppendBarrier`, one student and four concurrent
`SubscribeStudent` commands per iteration (four fresh courses), every stream the storage engine returns wrapped at
decoration order -1 in a pass-through whose reading thread spins 0 to 3 ms in the first three `isCompleted()` calls
that find it open, an 8 s timeout per command. Parameters in a file outside the repository.

| Run | Result |
| --- | --- |
| 5.4.3, 6,000 iterations (`probe-543-6000.txt`) | 0 hangs, 582 s, `axon-messaging-5.4.3.jar`, 204,710 sourced streams, 339,455 spins |
| 5.4.2 control through a throwaway init script, 300 iterations at most, stop at first hang (`probe-control-542-final.txt`) | hang in iteration 1, `axon-messaging-5.4.2.jar` |
| 5.4.2 control of the first working version (`probe-control-542-first.txt`) | hang in iteration 1 |
| 5.4.3, 30-iteration smoke | 0 hangs |

The first version of the probe was broken, and the control caught it: it overrode only the one-argument `source` of the
storage engine, Axon's entity sourcing calls the two-argument one, and so it wrapped no stream (`sourced=0`). On 5.4.2
it completed 300 of 300 iterations. The probe was fixed by overriding both overloads, and the control then hung at once.
No threshold was changed.

### Regression gate and final gates (on commit `63c22231`)

Counts of the last `:command-service` runs: `test` 187, `componentTest` 13, `integrationTest` 30 (0 failures, 0
skipped).

## Verification

Commands ran from the repository root through `mise x --`, `--console=plain`.

| Command | Result | Commit |
| --- | --- | --- |
| `mise x -- ./gradlew build --console=plain` | BUILD SUCCESSFUL (4m 56s) | tree of `061297b8`, before the commit |
| `mise x -- ./gradlew :command-service:integrationTest --rerun --console=plain` | BUILD SUCCESSFUL, 30 tests | tree of `061297b8` |
| `dependencyInsight` on `axon-messaging`, `axon-server-connector`, `axon-kotlin` (runtimeClasspath) | all resolve 5.4.3 | tree of `061297b8` |
| `mise x -- renovate-config-validator --strict renovate.json5` | exit 0, "Config validated successfully" (the tool also prints its known RE2 fallback warning) | tree of `061297b8` |
| The grep gates of the Task 1 verify block | all pass | `061297b8` |
| `./gradlew checkAdrs checkUpstreamRecords spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest` | BUILD SUCCESSFUL | tree of `64b4895d` |
| `scripts/adr/shape-check.sh docs/adr/0024-...md` | PASS | tree of `64b4895d` |
| `mise x -- scripts/lint.sh vale typos link-cycles latin-script` | 4 steps passed (a Vale warning on a date range was fixed first) | tree of `64b4895d` |
| `mise x -- scripts/lint.sh claude-md` | "7 sections equal what generate-claude-md writes (GSD 1.24.0)" | tree of `63c22231` |
| `mise x -- ./gradlew build --console=plain` | BUILD SUCCESSFUL | `63c22231` |
| `mise x -- ./gradlew :command-service:integrationTest --rerun --console=plain` | BUILD SUCCESSFUL | `63c22231` |
| `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain` | BUILD SUCCESSFUL | `63c22231` |
| `mise x -- scripts/lint.sh` | 14 steps, 14 passed, 0 failed, 0 skipped | `63c22231` |
| `scripts/qodana.sh` | exit 0, 0 problems, "analysing the committed HEAD 63c22231" | `63c22231` |

The grep gates of Tasks 2 and 3 passed too (status, dates, `State on 2026-12-17`, no pin statement left in the map and
in `.claude/CLAUDE.md`, `Axon Framework 5.4.3` present).

## Remaining hits of the final sweep (P5)

`git grep -n -e 'axon = ' -e '5\.4\.1' -e ADR-0027 -e UP-0021` outside the history directories. Every hit stays, for
one of these reasons:

- **Current and correct**: `gradle/libs.versions.toml` (`axon = "5.4.3"`), the two `UPSTREAM: UP-0021` markers in
  `ConflictRetry.kt` and `CommandServiceConfigurationEnhancer.kt`, the UP-0021 and UP-0026 cites in `.claude/CLAUDE.md`,
  the codebase map and the spike skill, `CONCERNS.md` line 24 (the decorator still stands for UP-0018 and UP-0021).
- **Dated history of the pin**: `docs/upstream/0021-...md` and `docs/adr/0027-...md` (the records of the pin), the
  earlier dated update notes of `docs/adr/0024-...md` (2026-12-05) and its amendment text, `docs/upstream/0026-...md`
  (observations made on 2026-12-06 and 2026-12-09), `docs/upstream/0003-...md` (a dated observation), `.planning/STATE.md`
  and `.planning/RETROSPECTIVE.md`.
- **Texts that name the version where a defect was seen** (`product-version` of the records, `docs/upstream/0026`
  lines on 5.4.1 and 5.4.2).
- **The measurement of 2026-12-17 in `docs/adr/0045-...md`** (`axoniq-testcontainer:5.4.1`, `axoniq-spring-boot-autoconfigure`
  5.4.1): a dated measurement whose point holds on 5.4.3 (fact F7).
- **`docs/tooling.md` line 924**: cites ADR-0027 as an example of an upgrade ADR.
- **`scripts/upstream/test-changed-dependencies.sh`**: `axon = "5.4.2"` is a fixture string of the test, unrelated to the
  catalog.
- **`CONVENTIONS.md` line 188**: names ADR-0027 as the past case of a held version, as the plan asks.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] The first version of the event-store probe wrapped no stream**
- **Found during:** Task 1, step 4 (the 5.4.2 control did not hang in 300 iterations)
- **Issue:** The probe overrode `EventStorageEngine.source(SourcingCondition)`, but Axon's entity sourcing and the
  decision capture call `source(SourcingCondition, ProcessingContext?)`. The counters showed `sourced=0`.
- **Fix:** Override both overloads. The control then hung in iteration 1, and the 5.4.3 run completed 6,000 iterations.
- **Files modified:** the scratch probe only (deleted before the commit)
- **Commit:** none (never committed)

**2. [Rule 2 - Missing critical] UP-0032 stated a pin that no longer exists**
- **Found during:** Task 3, final sweep
- **Issue:** `docs/upstream/0032-tag-resolver-contract.md` said "This repository pins `axon` 5.4.1 (held by UP-0021)",
  which the bump makes false. The plan did not list the file.
- **Fix:** The sentence now starts "On 2026-12-11 this repository pinned ...", and `updated` is 2026-12-17.
- **Files modified:** `docs/upstream/0032-tag-resolver-contract.md`
- **Commit:** `63c22231`

**3. [Plan conflict - attribution] The commit trailer names Claude Sonnet 5.5**
- **Issue:** The task constraint asked for `Co-Authored-By: Claude Opus 5.5`, and the attribution instruction of the
  harness named `Claude Sonnet 5.5`, the model that ran. The trailer states the model that wrote the commits.
- **Fix:** All three commits end with `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`.

**4. [Plan wording] Two task statements differ from the files**
- The plan lists `STRUCTURE.md` and `TESTING.md` among the files whose retry line cites UP-0026. Neither file has a
  retry line that cites UP-0021, so only `INTEGRATIONS.md` and the `ARCHITECTURE.md` table row cite UP-0026 next to
  UP-0021.
- `--rerun` of `./gradlew :a :b --rerun` applies to the last task only, so the integration suite was rerun in a call of
  its own.

**Total deviations:** 2 auto-fixed (1 bug in a scratch probe, 1 missing correction), 2 notes on the plan.
**Impact on plan:** none on the result.

## Issues Encountered

- The Renovate validator prints a known warning ("RE2 not usable, falling back to RegExp") and exits 0. It is an
  environment property of the installed tool, not a finding of the file.
- Qodana ran with a work directory of its own under `$HOME` (removed afterwards), so its first run downloaded the Gradle
  distribution and the sources again (about 14 minutes).

## Known Stubs

None.

## Threat Flags

None. The change adds no endpoint, no auth path and no schema.

## Authentication Gates

None.

## Notes for the pull request (orchestrator)

- `renovate.json5` is a governed path: the pull request needs the `governance-approved` label and the orchestrator's
  reading of the governed diff (`git diff HEAD...<branch> -- renovate.json5`: it deletes one package rule with its
  comment and `prBodyNotes`, nothing else). `gradle/libs.versions.toml` changes only the `axon` key and deletes its two
  comment lines.
- The change replaces Renovate pull request #186. After the merge and with the author's approval, close #186 with a
  short comment, unless Renovate closed it already, and check that the Dependency Dashboard no longer lists the update.
- The `Upstream records advisory` job should list the records of the advisory table above (UP-0021 is the one whose fix
  is in the release).
- After the merge the `main` CI run of the merge commit has to be green.

## Self-Check: PASSED

- Commits `061297b8`, `64b4895d` and `63c22231` are ancestors of HEAD (`git merge-base --is-ancestor`).
- No probe file is left in the tree, and `git status --porcelain` is clean apart from this SUMMARY (not committed, as the
  task says).
- The scratch directories (`$HOME/up0021-repro.*`, `$HOME/qodana-e8o`) were removed.
