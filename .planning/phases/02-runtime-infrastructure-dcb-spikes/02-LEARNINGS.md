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

This file keeps only the learnings that would change a future plan and that no owner records yet (criterion approved by the author on 2026-12-14). Learnings already recorded by an owner (an ADR, `.claude/CLAUDE.md`, a skill, `.planning/codebase/`, `docs/`), history and superseded items were removed; the full extraction is commit 74ee40ad. A **Route to:** line names the owner that should take the item over. The interim retrospective is in `.planning/RETROSPECTIVE.md`.

## Decisions

### The shared JSON module knows the kernel only

`:serialization-jackson` depends on `:contracts-kernel` in `main` and uses events and commands only as test dependencies. IDs are written as TypeID strings through `parse`/`toString()`.

**Rationale:** Keeps the D-02 module graph intact. The review later added that ID types are registered as values only (map keys come out as raw UUIDs and cannot be read back; the first ID-keyed map adds `addKeyDeserializer`, and the key form is left to an ADR, tracked as a pending todo).
**Source:** 02-06-PLAN.md, 02-06-SUMMARY.md, 02-REVIEW-DISPOSITION.md, STATE.md

**Route to:** .planning/codebase/CONCERNS.md (known limitation of CoursesJsonModule)

### The Axon Server digest is the Docker Hub index digest

The digest was resolved from Docker Hub, and `docker inspect` confirmed the container started from the `docker.axoniq.io` name with that digest is the pinned image (assumption A14). The Ryuk tag is 0.14.0, the tag Testcontainers 2.0.5 starts, pinned by its manifest-list digest.

**Rationale:** `docker.axoniq.io` is a pull-through alias of `axoniq/axonserver` and answered the digest probe with 429/401.
**Source:** 02-07-SUMMARY.md

**Route to:** docs/tooling.md (container images / Renovate notes)

### `GeneratedFileCheck` is generic on purpose

It takes expected text, a committed file and a fix command, failing with "<path> is stale; run <fixCommand>". A missing `compose/versions.env` is reported by Gradle's own `@InputFile` validation.

**Rationale:** Phase 6 reuses it for `.env.example` (INFRA-17).
**Source:** 02-10-PLAN.md, 02-10-SUMMARY.md

**Route to:** .planning/codebase/STRUCTURE.md (Where to add new code: generated-file freshness checks)

### Container image rule is a comment-stripped text scan

`ContainerImageArchitectureTest` scans text for `DockerImageName.parse("` and `*Container("` with a string-literal first argument (INFRA-09). Known limit: an image string assigned to a variable first is not caught.

**Rationale:** Konsist beta.1 has no call-expression model.
**Source:** 02-11-SUMMARY.md

**Route to:** .planning/codebase/CONCERNS.md (architecture-rule gaps)

### Renovate looks Axon Server up on Docker Hub via `overridePackageName`

A package rule maps the dependency to `axoniq/axonserver`, which serves the identical digest.

**Rationale:** `docker.axoniq.io` lists tags but answers every manifest request with 429; the rule is smaller than the planned fallback of switching the catalog reference, so pinned references, the Testcontainers image and `compose/versions.env` stay unchanged.
**Source:** 02-12-SUMMARY.md

**Route to:** docs/tooling.md (Renovate notes for container images)

## Lessons

### Spotless's licence-header step deletes a comment above the first statement

A file-level comment at the top of `courses.test-suites.gradle.kts` was deleted by `spotlessApply`; in 02-31 the init script's explanation was deleted the same way, because the `kotlinGradle` target replaces every comment above the first non-comment line.

**Context:** Convention-file explanations go below the `plugins` block; the init script's explanation sits below the `@Suppress` annotation.
**Source:** 02-01-SUMMARY.md, 02-31-SUMMARY.md

**Route to:** .planning/codebase/CONVENTIONS.md, Comments (convention-plugin explanation placement)

### RED is not always available; record what kind of RED a task had

Compile-level RED (`Unresolved reference`) was the only RED for brand-new types in plans 01 and 03, recorded honestly as `build_failure` under the strict `tdd.md` classifier. Characterization tests written after tracer plans had delivered the behaviour (02-06, 02-08, 02-09) and TestKit tests ordered after the tracer slice (02-19, 24 tests) were green on the first run; mutation checks showed they were not vacuous.

**Context:** The plans were `type: execute` with `workflow.tdd_mode` off; the alternative is throwaway stubs. Plan ordering, not a skipped step, caused the green-at-RED cases.
**Source:** 02-01-SUMMARY.md, 02-03-SUMMARY.md, 02-06-SUMMARY.md, 02-08-SUMMARY.md, 02-09-SUMMARY.md, 02-19-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md

### With `locked = true`, `mise lock` must run before `mise install`

`mise install` refused both new tools ("is not in the lockfile"), so the plan's order was reversed.

**Context:** No `trust_policy_excludes` exception was needed.
**Source:** 02-02-SUMMARY.md

**Route to:** docs/tooling.md, Getting started / Notes

### Grep for a retired name beyond the files the plan lists

`docs/performance.md` described `abi_change` as "An API change to `Greeting.kt`" in a second place the plan did not list.

**Context:** A repository-wide grep for remaining references found it.
**Source:** 02-03-SUMMARY.md

### TestKit tests that must really execute a task need `--no-build-cache`

Otherwise the test JVM's Gradle home build cache answers `FROM_CACHE`.

**Context:** A fixture test that must prove a source set is analysed also adds that source set to detekt in the fixture build file.
**Source:** 02-04-SUMMARY.md, 02-08-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md, Functional test (TestKit)

### A name forbidden by a grep must not appear even in KDoc

The zero-count grep for `SharedAxonServerContainer` holds only because the KDoc says "the shared holder that `axoniq-testcontainer` ships".

**Context:** Acceptance greps match comments too.
**Source:** 02-07-SUMMARY.md

**Route to:** .claude/CLAUDE.md, Working Rules (acceptance criteria)

### Kotlin strict jspecify nullability breaks `MessageStream.reduce` and `executeWithResult` inference

Under `-Xjspecify-annotations=strict`, `reduce` passes the accumulator as nullable and `executeWithResult` cannot infer its result type.

**Context:** Explicit type arguments and `orEmpty()` on accumulators were needed.
**Source:** 02-07-SUMMARY.md

**Route to:** .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md

**Author decision (2026-12-14):** Correct line 90 of the spike-findings reference, which recommends `!!`, instead of adding beside it.

### Local port clashes and parallel worktrees need compose overrides

Host port 5432 was held by a developer PostgreSQL, so compose verification ran with `POSTGRES_PORT=55432` and a worktree-unique `COMPOSE_PROJECT_NAME`, ending with `down -v`.

**Context:** The compose file's variables allow it; other worktrees' integration suites shared the same Docker engine without start failures.
**Source:** 02-08-SUMMARY.md, 02-10-SUMMARY.md, 02-12-SUMMARY.md

**Route to:** .claude/skills/verify-touched-modules/SKILL.md

### Konsist argument value is the unquoted literal; parameter annotations are not in `KoScope.annotations`

A first message rule comparing `value` with a quoted string rejected every message. `@EventTag` on constructor parameters must be collected from class properties and primary constructor parameters, and violations are then reported twice (harmless).

**Context:** Use the argument `text` (`name = "X"`) to tell a string literal from a constant reference.
**Source:** 02-11-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md, Architecture test (Konsist)

### Suites registered after `courses.test-suites` need explicit `check` wiring

`testing.suites.named(...)` did not type-check in the script.

**Context:** The plan used `tasks.named("check") { dependsOn(tasks.named("architectureTest")) }`.
**Source:** 02-11-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md

### Renovate custom-regex `matchStrings` anchored with `^` found no dependencies

The log said "No dependencies found in file for custom regex manager" for both files.

**Context:** Replacing `^` with `\b` extracted all five images.
**Source:** 02-12-SUMMARY.md

**Route to:** renovate.json5, comment above the image regex manager

### Renovate's built-in docker-compose manager also picks up spike compose files

The local extraction lists compose files under `.planning/spikes` and `.claude/skills/spike-findings-*/sources` (`eclipse-temurin:25-jre`, `spike005-*:latest`).

**Context:** This can create noisy PRs; excluding them was deferred as out of scope.
**Source:** 02-12-SUMMARY.md

**Route to:** renovate.json5

### Do not assert configuration-cache reuse text in TestKit

Gradle reported "configuration cache cannot be reused because system property 'platform.random.idempotence.check.rate' has changed", a Gradle-internal property.

**Context:** The assertion was removed in favour of `UP_TO_DATE`/`FROM_CACHE` plus the isolated-projects flags; `ConventionsFunctionalTest` carries the real reuse assertion and might flake for the same reason.
**Source:** 02-13-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md, Functional test (TestKit)

### The GSD check fails in an isolated executor worktree

`.claude/gsd-*` is git-ignored, so a worktree has no manifest and `doctor.sh` reports `fail  gsd:` correctly.

**Context:** It was proven via `DOCTOR_ROOT` pointing at the main checkout's `.claude`: 858 of 858 files match.
**Source:** 02-14-SUMMARY.md

**Route to:** docs/tooling.md, Environment check (doctor)

### Shell tests need `bash` and `env` on the restricted PATH; check order can hide failures

Fake commands start with `#!/usr/bin/env bash`, so the restricted PATH needs symlinks to both, or every fake exits 127. The `gradle` skip message hid the Java failure under `DOCTOR_SKIP_GRADLE=1` until the Java check was tested first. shellcheck SC2034, SC2016 and SC2088 findings were fixed (`CI_MODE` hints, a justified disable for jq programs, `$HOME` text instead of a tilde).

**Context:** `scripts/test-doctor.sh` in plan 02-14.
**Source:** 02-14-SUMMARY.md

**Route to:** docs/tooling.md, Lint (Shell tests)

**Author decision (2026-12-14):** Route only the fix without a suppression; no `shellcheck disable`.

### Kotlin nested comments break KDoc

A KDoc line containing `docs/upstream/*.md` opened a nested comment and broke compilation.

**Context:** The line was reworded.
**Source:** 02-15-SUMMARY.md

**Route to:** .planning/codebase/CONVENTIONS.md, Comments

### GitHub code search allows 30 requests per minute

**Context:** The limit was exhausted once, so the remaining searches ran paced with no result lost.
**Source:** 02-16-SUMMARY.md

**Route to:** .claude/skills/upstream-contribution/SKILL.md, Before drafting

### macOS bash 3.2 keeps quotes in quoted replacements inside parameter expansion

`${content//"$old"/"$new"}` left stray quotes in edited fixtures, so two test cases failed and others passed by accident.

**Context:** The replacement stays unquoted with a comment, and the script avoids bash 4 features.
**Source:** 02-18-SUMMARY.md

**Route to:** .planning/codebase/CONVENTIONS.md, Shell scripts

### ADRs must list only options actually weighed

First drafts of ADR-0009 and ADR-0011 listed alternatives no source had weighed (ports on all interfaces, framework as `implementation`, one PostgreSQL server per service as the sole alternative).

**Context:** They were rewritten from the discussion log, RESEARCH and CONTEXT; a missing option (compose profile for the token) was added to ADR-0005.
**Source:** 02-23-SUMMARY.md

**Route to:** docs/templates/adr.md, Considered Options guidance

### Raw GitHub step logs show a step's command, not its name

The "Use the Maven Central mirror (CI only)" step could not be found by name in the raw log.

**Context:** Its conclusion was read from the jobs API step list and its command from the log; reading logs needs `gh api --allow-escape-sequences`.
**Source:** 02-30-SUMMARY.md

**Route to:** .claude/skills/orchestrate-gsd/SKILL.md

### `status` is read-only in zsh

`status=$?` in a verify command fails.

**Context:** Use another variable name in verify commands.
**Source:** 02-23-SUMMARY.md, 02-31-SUMMARY.md

**Route to:** .claude/CLAUDE.md, Working Rules (Captured output)

### shellcheck SC2016 on intentional single-quoted dollar strings

**Context:** Fixed in the wrapper tests by writing `"\$HOME"` instead of suppressing; in doctor tests it needed targeted `# shellcheck disable=SC2016` comments with a reason.
**Source:** 02-24-SUMMARY.md, 02-25-SUMMARY.md

**Route to:** .planning/codebase/CONVENTIONS.md, Shell scripts

**Author decision (2026-12-14):** Route only the fix without a suppression (`"\$HOME"`); remove the existing `shellcheck disable` comments in a separate task.

### A verifier can rely on CI evidence when the local engine is down

colima was stopped during re-verification, so the conflict test was not re-run locally; `./gradlew integrationTest` green in the CI integration job at an identical code state (empty diff of the tested paths) served as evidence. doctor's `fail` lines for `docker` and `testcontainers` with their fix hints showed it failing and explaining as designed.

**Context:** Phase 2 re-verification after the gap closure.
**Source:** 02-VERIFICATION.md

**Route to:** .claude/skills/orchestrate-gsd/SKILL.md, UAT in /gsd-verify-work

### The MVP mode guard does not fit a non-story phase goal

ROADMAP marks Phase 2 `Mode: mvp`, but the goal is not a "As a ..., I want ..., so that ..." story, so the MVP guard would refuse.

**Context:** The verifier did not refuse because the goal and five success criteria state observable outcomes; rewriting the goal is a planning fix.
**Source:** 02-VERIFICATION.md

**Route to:** .planning/ROADMAP.md, phase Mode lines

**Author decision (2026-12-14):** Fix the Mode lines of non-story phases through a GSD command (`/gsd-phase`); when the guard does not fit, stop and ask.

### Review finding IDs are reused across review rounds

The 2026-11-25 review reused WR-01 and IN-01..IN-04 for new findings, so the disposition file keeps a second table; a reused id drops the earlier row.

**Context:** The earlier review's IN-01 also noted that finding IDs are cited from durable code and docs and are already ambiguous (left open).
**Source:** 02-REVIEW-DISPOSITION.md

**Route to:** .claude/skills/orchestrate-gsd/SKILL.md

## Patterns

### Prove tests ran by asserting counts

Asserting 9 valid and 21 invalid vectors, and checking `tests="N"` in the result XML in verify commands.

**When to use:** Any data-driven test or verify step where an empty resource or skipped test would give a false green.
**Source:** 02-01-PLAN.md, 02-04-PLAN.md

**Route to:** .planning/codebase/TESTING.md

### Tracer first, then expansion, with the tracer gate re-run

Task 1 builds the thinnest end-to-end path (settings to a green vector test; catalog image to test input to singleton to test; catalog to compose to host test; the compose-smoke job for the wrapper and mirror; the doctor check on the author's machine), the `<verify>` is re-run after the last change, and later tasks add behaviour test-first with RED committed before GREEN. Each plan lists its edge cases as `must_haves` truths; tracer-shaped tests that pass on arrival are recorded as such.

**When to use:** GSD plan execution.
**Source:** 02-01-PLAN.md, 02-04-PLAN.md, 02-06-PLAN.md, 02-07-PLAN.md, 02-09-SUMMARY.md, 02-10-SUMMARY.md, 02-11-SUMMARY.md, 02-12-SUMMARY.md, 02-13-SUMMARY.md, 02-14-SUMMARY.md, 02-24-SUMMARY.md, 02-25-SUMMARY.md, 02-31-SUMMARY.md

### Parse the coverage XML in the test instead of grepping

A TestKit test parses Kover's `report.xml` and requires covered `LINE` counters per suite and `covered="0"` for code reached by no test; a negative grep for `disabledForTestTasks` guards against excluding a suite.

**When to use:** Proving a coverage tool instruments what it should.
**Source:** 02-04-PLAN.md, 02-04-SUMMARY.md

### Guard-mutation acceptance criteria

Criteria such as "no exclude covers `testFixtures`", "no version number in `docs/tooling.md`", "ask rule count stays 55", relaxing `cache-read-only`, wrapping Qodana or leaving a throwaway VM behind are checked by grep, jq, `git diff` or `git log` against the plan base and annotated `GUARD MUTATION` with the change they catch.

**When to use:** Any acceptance criterion that protects a deliberate restriction.
**Source:** 02-02-PLAN.md, 02-04-PLAN.md, 02-05-PLAN.md, 02-24-PLAN.md, 02-25-PLAN.md, 02-26-PLAN.md, 02-31-PLAN.md

### Repoint, never delete, a governance boundary case

When a module is retired, the governance `boundary_case` lines keep their intent against new paths (T-02-52), and `test-check-pr.sh` is re-run (132 passed, 0 failed).

**When to use:** Removing or moving a path referenced by governance tests.
**Source:** 02-03-PLAN.md, 02-03-SUMMARY.md

**Route to:** docs/tooling.md (governance tests)

### Test fixtures that expose framework types declare them `testFixturesApi`

The fixtures also expose the events and commands contracts through `testFixturesApi`.

**When to use:** Any fixture whose public signatures use another module's types; otherwise consuming suites do not compile.
**Source:** 02-07-SUMMARY.md, 02-09-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md

### Prove each test or rule with a recorded mutation run

Break the code under test (swallow the conflict, drop the conflicting event, introduce one rule violation, remove the `%` escape), confirm the failure names the offending declaration, and revert; also record a cache-invalidation proof (UP-TO-DATE, then a violating edit makes the task execute and fail).

**When to use:** Characterization tests written after the code, and every new architecture or governance rule.
**Source:** 02-09-SUMMARY.md, 02-11-PLAN.md, 02-11-SUMMARY.md, 02-18-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md

### Generated file, committed, with a cacheable freshness check in `check`

`generateComposeVersions` writes a committed file from the catalog, and `GeneratedFileCheck` (`@CacheableTask`, expected, actual, fix command) fails with the fix command; `ComposeVersions.render` is shared so check and generator compare the same text.

**When to use:** Any file derived from a single source that must also work without the build tool.
**Source:** 02-10-PLAN.md, 02-10-SUMMARY.md

**Route to:** .planning/codebase/CONVENTIONS.md, Gradle code

### Line-scanning checks instead of a parser

Compose files are scanned line by line for `image:` entries, like `ToolingTableCheck` scans `docs/tooling.md` and `mise.toml`, with sorted problems in one exception.

**When to use:** Simple structural checks over config files where a full parser adds a dependency.
**Source:** 02-10-SUMMARY.md

### TestKit proofs of task-input tracking assert SUCCESS versus UP_TO_DATE under `--no-build-cache`

A fixture that needs another catalog edits a copy of the real one through `changeCatalog`, which fails when the edit changes nothing.

**When to use:** Proving that a task input invalidates results.
**Source:** 02-08-SUMMARY.md

**Route to:** .planning/codebase/TESTING.md, Functional test (TestKit)

### Policy and mirror checks match whole names

`checkNotice` matches artifacts as whole names, so `io.axoniq:connector-extra` does not mention `io.axoniq:connector`.

**When to use:** Any human-readable document that must stay consistent with a machine-readable list.
**Source:** 02-13-SUMMARY.md

### Docker Compose verification with a unique project name and teardown

Run compose with `POSTGRES_PORT` and a worktree-unique `COMPOSE_PROJECT_NAME`, then `docker compose down -v`.

**When to use:** Parallel worktrees or machines with a local PostgreSQL.
**Source:** 02-12-SUMMARY.md

**Route to:** .claude/skills/verify-touched-modules/SKILL.md

### Temporary bridge that empties itself

A task input tolerating specific known gaps fails as soon as an entry has a record or no marker, and logs tolerated items as a warning.

**When to use:** Staged rollouts where a strict check lands before its data does.
**Source:** 02-15-SUMMARY.md

**Route to:** .planning/codebase/CONVENTIONS.md, Gradle code

### Override a convention-plugin default in the fixture, not in the check

**When to use:** TestKit fixtures for governance checks that need a different default.
**Source:** 02-15-SUMMARY.md

### Record link targets at the released tag

Source lines are linked at tags (`axon-5.4.2`, `axoniq-5.4.2`).

**When to use:** Every upstream record that cites framework source, so links stay true after upstream moves on.
**Source:** 02-16-SUMMARY.md

**Route to:** docs/templates/upstream-record.md

### Prove the mechanism in a plain reproduction

UP-0002 carries a plain-JDK 25 reproduction showing that a stage after a composed failure sees `CompletionException caused by IllegalStateException` while a direct failed future shows the bare exception.

**When to use:** When a record claims a root cause that can be isolated from the framework.
**Source:** 02-16-SUMMARY.md

**Route to:** .claude/skills/upstream-contribution/SKILL.md, Verification

### Untrusted text reaches the workflow command channel only behind a prefix or after escaping

Tests feed `%0A::error::injected` and lines starting with `::error::` and `::set-output`; retry announcements use fixed text, never command output.

**When to use:** Any script that echoes repository text into a GitHub Actions workflow command.
**Source:** 02-18-PLAN.md, 02-18-SUMMARY.md, 02-24-SUMMARY.md

**Route to:** docs/adr/0001-workflow-permissions-and-required-checks.md

### Advisory CI job shape

`contents: read`, `persist-credentials: false`, `fetch-depth: 0`, no secret or comment, the untrusted event value (`BASE_SHA`) only through `env`, and no `github.event` in `run:` (T-02-43).

**When to use:** Read-only reporting jobs that run pull-request code.
**Source:** 02-18-PLAN.md, 02-18-SUMMARY.md

**Route to:** docs/adr/0001-workflow-permissions-and-required-checks.md

### Normalise a record by moving text, not rewording

A script moves text verbatim, a word-diff shows only structure changes, and the SUMMARY shows `git diff --stat` plus status/date/deciders before and after (T-02-44).

**When to use:** Retrofitting an existing ADR or record to a new template.
**Source:** 02-19-PLAN.md, 02-19-SUMMARY.md

### Governing a module convention plugin that registers a check

Govern the plugin file individually, leave the applying line outside the boundary, and name the task in an existing CI step so removal fails loudly.

**When to use:** A governance check registered per module rather than on the root.
**Source:** 02-20-PLAN.md, 02-20-SUMMARY.md

**Route to:** docs/adr/0015-governance-hooks-for-worktrees-and-merges.md

### Read-only doctor check over a tool's own state file, with validated output

Read the state file with jq, compare paths physically (`cd ... && pwd -P`), print only validated ids and fixed messages, never record contents, and treat unreadable state as one warning with a manual fix.

**When to use:** Any local-only environment check that must change nothing.
**Source:** 02-25-PLAN.md, 02-25-SUMMARY.md

**Route to:** docs/tooling.md, Environment check (doctor)

### Throwaway-resource measurement with a cleanup trap and a profile-name guard

Register `colima delete --force dns-check` in a trap first, pass the throwaway profile name to every command, start with `--template=false`, and confirm with `colima list` that only the author's profile remains.

**When to use:** Any experiment on the author's shared tooling.
**Source:** 02-26-PLAN.md, 02-26-SUMMARY.md

**Route to:** .claude/skills/upstream-contribution/SKILL.md, Verification

### Verify a published forum post against its draft

Fetch `https://discuss.axoniq.io/raw/<topic id>/1`, compare whitespace-insensitively with the fenced draft, replace the draft with the published text if the substance differs, and check the topic URL returns anonymous HTTP 200; editor normalisations are not substantive.

**When to use:** Recording any forum publication.
**Source:** 02-28-PLAN.md, 02-28-SUMMARY.md, 02-29-SUMMARY.md, 02-VERIFICATION.md

**Route to:** .claude/skills/upstream-contribution/SKILL.md, After publication

### Same-SHA re-run as flake evidence

Success confirms a flake, a failure with the 429 string is another rate limit, and a failure without it refutes the diagnosis and stops the plan.

**When to use:** Classifying a suspected infrastructure flake in CI.
**Source:** 02-30-PLAN.md, 02-30-SUMMARY.md

**Route to:** .claude/skills/orchestrate-gsd/SKILL.md

### State a spike-only confirmation honestly in an ADR

A decision whose evidence is a spike and not yet a test says so in Confirmation (ADR-0008).

**When to use:** Any ADR whose Confirmation is not yet automated.
**Source:** 02-23-SUMMARY.md

**Route to:** docs/templates/adr.md, Confirmation guidance

### Treat every UAT gap as a failed item and verify its closure from the code

The re-verification checked G-02-1, G-02-2 and G-02-5 against the codebase, GitHub and the public forum, not the SUMMARY files, regression-checked the five roadmap criteria on HEAD, and recorded accepted gaps as explicit overrides with who accepted them and when.

**When to use:** Re-verifying a phase after gap-closure plans.
**Source:** 02-VERIFICATION.md

**Route to:** .claude/skills/orchestrate-gsd/SKILL.md, UAT in /gsd-verify-work

### Diagnose each UAT issue to a root cause with artifacts and missing steps

Each gap records the truth, the user's words, severity, root cause, the files involved and the concrete missing steps, with a debug session link; an external wait is recorded as a deferred follow-up instead of holding the phase.

**When to use:** Any UAT issue.
**Source:** 02-UAT.md

---

**Route to:** .claude/skills/orchestrate-gsd/SKILL.md, UAT in /gsd-verify-work

**Author decision (2026-12-14):** An external wait (forum moderation, a maintainer) is the one stated exception to "No half measures", allowed only as a todo with the condition that brings it back; unfinished own work never is.

## Surprises

### Plan 02-02 contained ordering and signal mistakes

Besides `mise lock` before `mise install`, `renovate-config-validator --strict` prints a re2 stack trace before "Config validated successfully" and still exits 0.

**Impact:** Treat the exit code, not the stack trace, as the signal.
**Source:** 02-02-SUMMARY.md

**Route to:** docs/tooling.md, Tools (Renovate row) or Notes

### Some acceptance greps were satisfiable only through naming choices

The zero-count `SharedAxonServerContainer` grep and the `Executors.newFixedThreadPool(12)` literal grep, which forced a suppressed `MagicNumber`.

**Impact:** Greps shape code and comments; acceptance criteria should test behaviour where they can.
**Source:** 02-07-SUMMARY.md, 02-09-SUMMARY.md

**Route to:** .claude/CLAUDE.md, Working Rules (acceptance criteria)

### Plans 02-28 and 02-29 were halted, then resumed

02-28 halted because the forum held the post for moderation and put the new account on hold; the post became public the same day and the resumed run replaced the halted SUMMARY. 02-29 resumed from Task 2 after the author posted before the orchestrator's pre-submit look, which the ADR-0013 rule allows.

**Impact:** External waits need halt-and-resume plans and a deferred follow-up rather than blocking the phase.
**Source:** 02-28-SUMMARY.md, 02-29-SUMMARY.md, 02-UAT.md

**Route to:** .claude/skills/orchestrate-gsd/SKILL.md

**Author decision (2026-12-14):** An external wait is allowed only as a todo with the condition that brings it back (exception to "No half measures").
