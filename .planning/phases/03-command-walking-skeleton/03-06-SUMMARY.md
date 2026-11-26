---
phase: 03-command-walking-skeleton
plan: 06
subsystem: build-logic
tags: [gradle, mermaid-cli, docker, svg, drift-check, testkit]

requires:
  - phase: 03-command-walking-skeleton
    provides: plan 03-01 build-logic conventions (courses.root, GradleFixture, governance image checks)
provides:
  - "`renderDiagrams`: cacheable root task that renders every docs/**/*.mmd to light and dark SVG with the catalog mermaid-cli image"
  - "`checkDiagrams`: Docker-free drift check wired into `check`, based on a stamp in each SVG"
  - "`DiagramStamp` format: first-line XML comment with source hash, image reference and SVG content hash"
  - "catalog version `image-mermaid-cli` (tag and multi-architecture index digest), kept out of compose/versions.env"
affects: [03-09 (event-model template, first diagram page, ADR-0017), 03-23 (DOC-05 adjacency and empty edges)]

actuals:
  tokens: 11464
  tasks: 1
  commits: 4

plan_head_before: 597f3ccb4ac6d4d2fb9bdc71de833cf6816f260c
plan_head_after: da05e5a975a67738ae8b6bd12a44469436e7633e

tech-stack:
  added: []
  patterns:
    - "Generator task plus Docker-free stamp check: compare facts (source hash, image, content hash), never re-rendered bytes"
    - "Fake executable script injected through a task property so TestKit tests drive a Docker task without Docker"

key-files:
  created:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramStamp.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/DiagramsFunctionalTest.kt
  modified:
    - gradle/libs.versions.toml
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ComposeVersions.kt
    - build-logic/src/main/kotlin/courses.root.gradle.kts
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ComposeVersionsFunctionalTest.kt
    - .editorconfig-checker.json

key-decisions:
  - "The stamp covers three facts and the check compares them, so drift is visible without Docker and without byte-identical rendering across arm64 and amd64 (RESEARCH Open Question 4, Pitfall 9)"
  - "ComposeVersions.TEST_ONLY_IMAGES became NON_COMPOSE_IMAGES (ryuk, mermaid_cli): the set no longer holds only test images"
  - "docker is resolved through ExecutableOnPath (absolute path, JDK-6413313) and is an injectable task property, not a bare name"
  - "The container gets -e HOME=/tmp, because mermaid-cli 12.0.1 fails under -u <host uid>:<gid> without a writable home"

patterns-established:
  - "Generated, committed SVGs carry a stamp line; checkDiagrams reports every problem as `path: reason; run ./gradlew renderDiagrams`"

requirements-completed: [DOC-05]

coverage:
  - id: D1
    description: "renderDiagrams renders each docs/**/*.mmd to a light and a dark SVG in one run with the pinned mermaid-cli image and stamps both from the same source bytes"
    requirement: "DOC-05"
    verification:
      - kind: integration
        ref: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/DiagramsFunctionalTest.kt#a stamp is the first line of every rendered SVG and carries the source hash, the image and the SVG hash"
        status: pass
      - kind: integration
        ref: "DiagramsFunctionalTest#rendering runs the pinned image once per variant with the documented arguments"
        status: pass
      - kind: manual_procedural
        ref: "./gradlew renderDiagrams checkDiagrams against the real image on arm64 with a sample .mmd (removed afterwards)"
        status: pass
    human_judgment: false
  - id: D2
    description: "checkDiagrams runs in check without Docker and fails on a changed source, a hand-edited SVG, a missing variant, a changed image, an SVG without source and an unstamped SVG, naming file and reason"
    requirement: "DOC-05"
    verification:
      - kind: integration
        ref: "DiagramsFunctionalTest (17 tests, 0 failures, 0 skipped)"
        status: pass
      - kind: integration
        ref: "mise x -- ./gradlew build (BUILD SUCCESSFUL, includes checkDiagrams)"
        status: pass
    human_judgment: false
  - id: D3
    description: "image-mermaid-cli is pinned by tag and digest in the catalog, is not a compose image and is read by the existing Renovate image-* manager"
    requirement: "DOC-05"
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew checkComposeVersions checkImageReferences"
        status: pass
      - kind: integration
        ref: "ComposeVersionsFunctionalTest#a versions file that also names the diagram renderer is stale"
        status: pass
    human_judgment: false

duration: 75min
completed: 2026-11-26
status: complete
---

# Phase 3 Plan 06: Diagram render and drift check Summary

**`renderDiagrams` renders docs/\*\*/\*.mmd to stamped light and dark SVG with the digest-pinned mermaid-cli image, and `checkDiagrams` fails `check` on any source, SVG or image drift without Docker.**

## Performance

- **Duration:** about 75 min
- **Completed:** 2026-11-26
- **Tasks:** 1 (TDD, three commits plus one pre-step and one style fix)
- **Files modified:** 9 (4 created, 5 modified)

## Accomplishments

- `image-mermaid-cli` pinned as `ghcr.io/mermaid-js/mermaid-cli/mermaid-cli:12.0.1@sha256:18938e53...`. The digest was re-resolved from the registry at execution time and is the OCI index digest (amd64 and arm64 manifests), so the same reference resolves on both architectures.
- `DiagramStamp`: the first line of every rendered SVG is `<!-- diagram source-sha256=... image=... svg-sha256=... -->`; the SVG hash covers the bytes after that line.
- `renderDiagrams` (group `documentation`): `@CacheableTask`, inputs are the `.mmd` files and the image, outputs are the two SVGs per source; both variants come from one read of the source in one run.
- `checkDiagrams` (group `verification`, in `check`): reports every problem of every diagram before failing, one line each, as `path: reason; run ./gradlew renderDiagrams`.
- `DiagramsFunctionalTest`: 17 TestKit tests, none needs Docker (a fake `docker` script stands in for the renderer in the render tests).
- Verified end to end against the real image on arm64: render, check passes, source edit makes check fail naming both SVGs, both SVGs are well-formed XML with the stamp comment first.

## Task Commits

1. **Pre-step (catalog and compose exclusion)** - `bd1078a` (chore)
2. **Task 1 RED: failing tests** - `3e91b1e` (test)
3. **Task 1 GREEN: render and check tasks** - `f569bc0` (feat)
4. **Lint fix found by editorconfig-checker** - `da05e5a` (style)

## TDD Gate Compliance

- **RED:** `3e91b1e` adds `DiagramsFunctionalTest` (17 tests). Run: `mise x -- ./gradlew :build-logic:functionalTest --tests '*DiagramsFunctionalTest*'`, exit 1, 17 of 17 failed. Evidence record passed `gsd-tools check tdd-red-evidence` with `RED_EVIDENCE_OK` / `target_test_failed` for `DiagramsFunctionalTest#a missing dark variant fails naming the file()`.
- **Semantic assessment of RED:** the target test executed and failed on its assertion (`AssertionFailedError`): the build output lacked the expected `slice-dark.svg: missing` line because task `checkDiagrams` did not exist. The two render tests that use the fake `docker` fixture failed earlier, when the fixture build script could not resolve `RenderDiagrams` (a missing-feature failure, not a test fault); the remaining check tests failed with `Task 'checkDiagrams' not found` or the equivalent missing-message assertion.
- **GREEN:** `f569bc0`, 17 of 17 pass, zero skipped; the full `./gradlew build` was green afterwards.
- **REFACTOR:** none as a separate commit (the `ThrowsCount` detekt finding was fixed before the GREEN commit).
- The pre-step `bd1078a` precedes RED on purpose: the catalog entry and the compose exclusion are configuration, and the test fixture rewrites the catalog entry, so the entry had to exist for RED to fail on behaviour instead of in the fixture.

## Files Created/Modified

- `build-logic/.../diagrams/DiagramStamp.kt` - stamp data class, parse/stamp/split, `StampedSvg`, `DiagramVariant`.
- `build-logic/.../diagrams/RenderDiagrams.kt` - cacheable `docker run` task with the hint when Docker is missing.
- `build-logic/.../diagrams/CheckDiagrams.kt` - cacheable Docker-free drift check.
- `build-logic/src/main/kotlin/courses.root.gradle.kts` (governed) - registers `renderDiagrams`, `checkDiagrams`, `check` dependency, `mustRunAfter`.
- `build-logic/.../ComposeVersions.kt` - `NON_COMPOSE_IMAGES`.
- `gradle/libs.versions.toml` - `image-mermaid-cli` and the corrected comment.
- `.editorconfig-checker.json` (governed) - excludes `^docs/.*-(light|dark)\.svg$`.
- `DiagramsFunctionalTest.kt`, `ComposeVersionsFunctionalTest.kt` - tests.

## Decisions Made

- Compare stamps, not rendered bytes (plan decision, resolved Open Question 4): no `--platform` pin needed.
- `docker` is an absolute path from `ExecutableOnPath` (the JDK caches the daemon's `PATH`, JDK-6413313) and an `@Internal` property, so tests substitute a fake script and a missing Docker fails only `renderDiagrams`.
- `checkDiagrams` is ordered with `mustRunAfter(renderDiagrams)`, so requesting both in one build passes Gradle's implicit-dependency validation and checks the fresh files.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Container needs `-e HOME=/tmp`**
- **Found during:** Task 1, manual run against the real image
- **Issue:** the documented command (`-u <uid>:<gid>`) fails on this machine: `chrome_crashpad_handler: --database is required`, because the browser has no writable home under a user without a passwd entry. The same command without `-u` or with `-e HOME=/tmp` works.
- **Fix:** `dockerArguments` passes `-e HOME=/tmp`; KDoc records the reason.
- **Files modified:** `RenderDiagrams.kt`
- **Verification:** real render and check on arm64; fake-docker test asserts the argument order.
- **Committed in:** `f569bc0`

**2. [Rule 3 - Blocking] detekt `ThrowsCount` in `renderVariant`**
- **Found during:** full `./gradlew build`
- **Fix:** exec extracted to `runDocker`, failure checks use `check`.
- **Committed in:** `f569bc0`

**3. [Rule 3 - Blocking] editorconfig-checker rejected the indentation of the fake script in the test**
- **Found during:** local run of the CI lint step
- **Fix:** four-space steps inside the raw string.
- **Committed in:** `da05e5a`

### Plan-permitted or additive changes

- `ComposeVersions.TEST_ONLY_IMAGES` renamed to `NON_COMPOSE_IMAGES` (the plan allowed renaming the KDoc; the name no longer fit). The only other reference, a comment in `libs.versions.toml`, was updated; the comment also stated that every `image-*` entry reaches the test tasks, which was never true for entries outside `ContainerImageArguments`, and now says which ones do.
- `ComposeVersionsFunctionalTest` gained a test and a fixture entry for the renderer (guards the acceptance criterion "mermaid not in compose/versions.env").
- `DiagramsFunctionalTest` has 17 tests instead of the required 6; the render path is covered through a fake `docker` script.
- The user and group of the container come from `com.sun.security.auth.module.UnixSystem` instead of running `id`, so the task does not depend on `PATH` for a second executable. The task therefore supports Unix-like hosts only, which its KDoc states.

---

**Total deviations:** 3 auto-fixed (1 bug, 2 blocking). **Impact on plan:** the `HOME` fix is required for the renderer to work at all; no scope creep.

## Issues Encountered

- The render tests would otherwise be flaky with the build cache enabled in the user's Gradle home: a cache hit from an earlier run would restore SVGs without calling the fake `docker`. Each test source therefore carries a random `%%` comment.
- `docs/tooling.md` still lists container images without the renderer; the page, the template and ADR-0017 belong to plan 03-09.

## User Setup Required

None. Docker (colima) is needed only to run `./gradlew renderDiagrams`.

## Next Phase Readiness

- Plan 03-09 can add the fixed template, the first `.mmd` page and ADR-0017; `./gradlew renderDiagrams` then produces the committed SVGs.
- No committed diagram exists yet, so `checkDiagrams` passes on an empty `docs/` diagram set.
- `DOC-05` stays open: sibling plans of the phase still declare it (`requirements.ready-ids` reports it blocked), so it is not marked complete here.

## Self-Check: PASSED

- Files found: DiagramStamp.kt, RenderDiagrams.kt, CheckDiagrams.kt, DiagramsFunctionalTest.kt (all present on disk).
- Commits found on this branch: bd1078a, 3e91b1e, f569bc0, da05e5a.
- Acceptance criteria re-run: catalog entry count 1, `checkDiagrams` mentions 4, `mermaid` in compose/versions.env 0, `svg` in .editorconfig-checker.json 1, `DiagramsFunctionalTest` 17 tests with 0 skipped and 0 failures, `./gradlew build` exit 0, `checkComposeVersions checkImageReferences checkDiagrams` green.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-26*
