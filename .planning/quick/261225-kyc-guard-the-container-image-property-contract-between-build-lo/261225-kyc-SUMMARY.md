---
phase: quick-261225-kyc
plan: 01
subsystem: tooling
tags: [gradle, testcontainers, build-logic, version-catalog, qodana]

requires: []
provides:
  - A component test of `:test-support` that ties the container-image property names of build-logic to the ones `ContainerImages` reads
  - A provider that gives every property name in every run
affects: [build-logic, test-support]

actuals:
  tokens: 1705
  tasks: 1
  commits: 1
plan_head_before: 2651acfdd1456074c8ac970d576945be68023a4e
plan_head_after: 949707cc69a2dff40fa10e0b18a26336bd866278

tech-stack:
  added: []
  patterns:
    - "A string contract between two builds that share no code is compared in a test that the real convention feeds"

key-files:
  created:
    - backend/test-support/src/componentTest/kotlin/io/github/aanbrn/courses/testsupport/ContainerImagesComponentTest.kt
  modified:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageArguments.kt
    - gradle/libs.versions.toml

key-decisions:
  - "The external Axon Server property is given in every run, empty when none is set, so an ordinary run can compare its name"
  - "The catalog comment no longer says that the Ryuk tag is the one Testcontainers 2.0.5 uses (plan decision 7): an observation about one release, not a rule, and Renovate updates the two separately"

patterns-established: []

requirements-completed: [INFRA-09, TEST-11]

coverage:
  - id: D1
    description: "A property name that changes on one side alone fails ContainerImagesComponentTest, the external Axon Server name included"
    requirement: "TEST-11"
    verification:
      - kind: integration
        ref: "backend/test-support/src/componentTest/kotlin/io/github/aanbrn/courses/testsupport/ContainerImagesComponentTest.kt#the suite is given exactly the properties that ContainerImages reads, and the Ryuk image"
        status: pass
      - kind: other
        ref: "planted rename in ContainerImageArguments and then in ContainerImages: the focused componentTest failed both times"
        status: pass
    human_judgment: false
  - id: D2
    description: "The suites start their own containers without -Pcourses.axonserver.external and use the given address with it"
    requirement: "INFRA-09"
    verification:
      - kind: integration
        ref: ":test-support:integrationTest --rerun -Pcourses.axonserver.external=localhost:9999"
        status: pass
      - kind: integration
        ref: "mise x -- ./gradlew build (integrationTest of :test-support and :command-service without the property)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The catalog comment states the entry form and names the consumers, and nothing about what a consumer does with an entry"
    requirement: "INFRA-09"
    verification:
      - kind: other
        ref: "grep -cE 'NON_COMPOSE_IMAGES|RYUK_CONTAINER_IMAGE|checkDiagrams' gradle/libs.versions.toml is 0; only comment lines of the catalog differ from 245e3001"
        status: pass
    human_judgment: true
    rationale: "The greps prove that three named rules left and that no entry changed; whether the four lines read clearly is the author's to judge"

duration: 52min
completed: 2026-12-25
status: complete
---

# Quick Task 261225-kyc: Guard the Container-Image Property Contract Summary

**A container-image or external-server property name that changes in build-logic or in `:test-support` alone now fails a
component test, and the catalog comment is four lines about the form of an entry.**

## Performance

- **Duration:** 52 min, most of it in the root build (27 min on a loaded machine), Qodana (14 min) and
  `:build-logic:check` (8 min)
- **Started:** 2026-12-25T10:55:46Z
- **Completed:** 2026-12-25T11:48:40Z
- **Tasks:** 1
- **Files modified:** 3

## Accomplishments

- `ContainerImagesComponentTest` compares the `courses.*` system properties of the test JVM with the String constants of
  `ContainerImages` plus `courses.image.ryuk`. It reads the constants by reflection, so a new one is compared too.
- `ContainerImageArguments` gives `courses.axonserver.external` in every run, with an empty value when no address is set.
  Its KDoc no longer lists today's images and no longer names its users.
- The comment of the image entries in the catalog went from eight lines to four. No image entry changed.

## Task Commits

1. **Task 1: compare the property names in a test and cut the catalog comment** - `949707cc` (test)

SUMMARY.md, PLAN.md and STATE.md are not committed, as the batch brief says.

## Evidence of the guard (steps 2 and 4)

- **RED, before the provider change:** `mise x -- ./gradlew :test-support:componentTest --tests
  '*ContainerImagesComponentTest' --console=plain` failed, 1 test of 1, an `AssertionFailedError` at
  `ContainerImagesComponentTest.kt:21`. Expected `axonserver`, `postgres`, `courses.axonserver.external` and `ryuk`;
  given `ryuk`, `postgres` and `axonserver`. The only difference was the external address. Semantic assessment: the
  target test ran and failed on the planned assertion for the planned reason.
- **GREEN, after it:** the same command, `BUILD SUCCESSFUL`, 1 test, 0 failures.
- **Planted rename in `ContainerImageArguments.EXTERNAL_PROPERTY`:** the test failed
  (`courses.axonserver.externalPlanted` given, `courses.axonserver.external` expected). Undone with Edit.
- **Planted rename in `ContainerImages.AXON_SERVER_EXTERNAL_PROPERTY`:** the test failed
  (`courses.axonserver.externalPlanted` expected, `courses.axonserver.external` given). Undone with Edit;
  `ContainerImages.kt` is not part of the commit.

## Verification

The first five commands ran on the staged content that became `949707cc` (the pre-commit format step reported
`IS CLEAN`); Qodana ran on the commit.

| Command | Result |
| --- | --- |
| `test "$(grep -cE 'NON_COMPOSE_IMAGES\|RYUK_CONTAINER_IMAGE\|checkDiagrams' gradle/libs.versions.toml)" = 0 && echo ...` | passed, exit 0 |
| `changes=$(git diff 245e3001 -- gradle/libs.versions.toml) && test -n "$changes" && ...` | passed, exit 0 |
| `mise x -- ./gradlew spotlessCheck checkImageReferences checkComposeVersions :test-support:componentTest --rerun --tests '*ContainerImagesComponentTest' :test-support:integrationTest --rerun -Pcourses.axonserver.external=localhost:9999 --console=plain` | `BUILD SUCCESSFUL`, both suites executed, 1 test each |
| `mise x -- ./gradlew :build-logic:check --console=plain` | `BUILD SUCCESSFUL` in 7m 40s; `ContainerImageInputsFunctionalTest` 3, `ComposeVersionsFunctionalTest` 4, `ImageReferenceCheckFunctionalTest` 19, no failures |
| `mise x -- ./gradlew build --console=plain` | `BUILD SUCCESSFUL` in 26m 59s, 311 tasks |
| `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261225-kyc" scripts/qodana.sh` | exit 0, 0 problems, HEAD `949707cc` |

What the root build covers of the `verify-before-commit` list: `:test-support:check`, both `architectureTest` suites
(87 and 46 tests), `:koverVerify`, `:checkCoverageTiers`, and `:command-service` (187 unit, 13 component, 30
integration tests), all without failures. The Qodana work directory of this item is removed.

Not run: `scripts/lint.sh`, which the orchestrator runs before the push of the batch branch, and the
`check tdd-red-evidence` classifier, because `.claude/gsd-core` is not in the worktree.

## Decisions Made

- Plan decision 7: the sentence "the tag is the one Testcontainers 2.0.5 uses" left the catalog comment without a new
  home. It was an observation about one release and would go stale with either of the two separate Renovate updates.
  Every other statement that left already stands with its owner.
- ADR-0029 questions on the whole artifacts: yes to all four for the test and the provider. For the catalog, question 3
  is "no" for the image comment, which names its consumers because the item asks for it.

## Deviations from Plan

1. **Commit trailer.** The commit ends with `Co-Authored-By: Claude Sonnet 5.6`, not the `Claude Opus 5.6` line of the
   batch brief: Sonnet 5.6 did the work, and the session's attribution instruction names it.
2. **`--rerun` in the third check.** The first run of that command failed `spotlessKotlinCheck` (ktfmt wraps the new
   KDoc paragraph differently) and took `:test-support:integrationTest` from the build cache. The paragraph was
   rewrapped with Edit, and the command ran again with `--rerun` on both test tasks so that both executed.
3. **No separate RED commit.** The task is `tdd="true"`, and plan decision 8 asks for one commit. The RED evidence is
   recorded above.

No auto-fix under deviation rules 1-3 was needed.

## Issues Encountered

None beyond the ktfmt rewrap above.

## Places outside the item's files (none changed, none needs a change)

All of these stay true. Nothing is needed in `governance/governed-paths.txt` or `.claude/settings.json`, and no governed
path changed.

The four places of the plan:

- `.planning/codebase/STACK.md`, the item "Container images are catalog entries"
- `.planning/codebase/INTEGRATIONS.md`, the part "Test containers"
- `docs/adr/0017-diagrams-rendered-to-svg.md`, More Information
- `docs/tooling.md`, the item about Ryuk

Further places that cite the same rules:

- `.planning/codebase/TESTING.md`, the item "Container images come from the catalog as system properties"
- `.planning/codebase/STRUCTURE.md`, the item of `gradle/libs.versions.toml`
- `build-logic/src/main/kotlin/courses.test-suites.gradle.kts`, the comment "Container images", the owner of the Ryuk
  environment variable and of the external address property
- `tooling/doctor/build.gradle.kts`, which sets the Ryuk environment variable for its probe
- `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/ContainerImages.kt`, whose KDoc names
  `ContainerImageArguments` as the other side of the contract

## Next Phase Readiness

The branch is ready to merge into the batch branch. The todo
`2026-12-20-guard-the-container-image-property-contract-between-build-lo.md` is still in `pending/`, for the
orchestrator to complete.

---
*Quick task: 261225-kyc*
*Completed: 2026-12-25*

## Self-Check: PASSED

The created test file, the summary and commit `949707cc` were found.
