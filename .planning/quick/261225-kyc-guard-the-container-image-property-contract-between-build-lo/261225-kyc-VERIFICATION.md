---
phase: quick-261225-kyc
verified: 2026-12-25T12:07:00Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - ".planning/quick/261225-kyc-guard-the-container-image-property-contract-between-build-lo/261225-kyc-PLAN.md"
  - ".planning/quick/261225-kyc-guard-the-container-image-property-contract-between-build-lo/261225-kyc-SUMMARY.md"
  - "backend/test-support/src/componentTest/kotlin/io/github/aanbrn/courses/testsupport/ContainerImagesComponentTest.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageArguments.kt"
  - "gradle/libs.versions.toml"
covered_digest: "v4:sha256:98600fa4ae0d87837f8680d29c28a966e589d8be62d448a4406fee0b5a481353"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261225-kyc: Verification Report

**Goal:** A test fails when the system property names that `ContainerImageArguments` of build-logic writes and those
that `ContainerImages` of `:test-support` reads differ, and the comment of the image entries in
`gradle/libs.versions.toml` states only the entry format and cites its consumers as owners of the rest.

**Verified:** 2026-12-25 on HEAD `468d58bd` (item commit `949707cc`; no item file changed since)
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| #   | Truth                                                                                                           | Status   | Evidence |
| --- | --------------------------------------------------------------------------------------------------------------- | -------- | -------- |
| 1   | A name that changes only on the writing side or only in `ContainerImages` fails `ContainerImagesComponentTest`  | VERIFIED | Six plants in a scratch clone, each failed the test with the differing name in the message (table below) |
| 2   | The test compares what the real convention gives the real suite, so `build` and the CI Build job run it         | VERIFIED | `:test-support` applies `courses.test-suites`; `ci.yml` runs `build ... -x integrationTest`, which keeps `componentTest`; the orchestrator's `build` executed `:test-support:componentTest` (not from cache), `build rc 0`; every plant made Gradle run the suite again |
| 3   | Without `-Pcourses.axonserver.external` the suites start their own containers, with it they use the address     | VERIFIED | `ContainerImages.axonServerExternal` is `takeIf { it.isNotBlank() }`, so an empty value is `null`; `AxonServerEnvironment` starts a container on `null`. `integrationTest` passed with `localhost:9999` (nothing listens there) and, without the property, passed its container branch (health 200 from the container's HTTP port) |
| 4   | The catalog comment states the entry form and names the consumers, not what a consumer does with an entry       | VERIFIED | `gradle/libs.versions.toml:32-35`; four lines of 119 characters at most; `NON_COMPOSE_IMAGES`, the Ryuk variable and `checkDiagrams` are gone, and each of those rules stands with its owner (`ComposeVersions.kt`, `courses.test-suites.gradle.kts`, `CheckDiagrams.kt`) |
| 5   | No image entry and no other line of the catalog changes                                                         | VERIFIED | `git diff 245e3001 HEAD -- gradle/libs.versions.toml` holds comment lines only (0 other changed lines) |

**Score:** 5/5 truths verified (0 present, behavior-unverified)

### Planted faults

| Plant                                                                      | Result |
| -------------------------------------------------------------------------- | ------ |
| `EXTERNAL_PROPERTY` renamed in `ContainerImageArguments`                   | test failed |
| `IMAGE_PREFIX` renamed in `ContainerImageArguments`                        | test failed |
| `images.put("postgres", ...)` removed from `courses.test-suites`           | test failed |
| `AXON_SERVER_EXTERNAL_PROPERTY` renamed in `ContainerImages`               | test failed |
| `POSTGRES_PROPERTY` value renamed in `ContainerImages`                     | test failed |
| new constant added to `ContainerImages` that nothing gives                 | test failed |
| Gradle property name misspelled in `courses.test-suites` (`gradleProperty`) | `ContainerImageInputsFunctionalTest` failed (`UP_TO_DATE` instead of `SUCCESS`) |

The last row is outside the component test: it compares system property names, not the `-P` name. The existing
functional test covers that third spelling, and it passed 3 of 3 without the plant.

### Required Artifacts and Key Links

`verify.artifacts`: 3 of 3 passed. `verify.key-links`: 2 of 2 verified.

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `backend/test-support/src/componentTest/kotlin/io/github/aanbrn/courses/testsupport/ContainerImagesComponentTest.kt` | VERIFIED | substantive, run by `check`; expected names come from the reader, actual names from the writer, so it is not circular; no skipped test |
| `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageArguments.kt` | VERIFIED | gives the external address in every run, `getOrElse("")`; wired by `courses.test-suites.gradle.kts:54-61` |
| `gradle/libs.versions.toml` | VERIFIED | entries unchanged; `checkImageReferences` ran in the orchestrator's build |

### Commands

| Command | Result |
| ------- | ------ |
| `:test-support:componentTest --tests '*ContainerImagesComponentTest' :test-support:integrationTest --rerun -Pcourses.axonserver.external=localhost:9999` | BUILD SUCCESSFUL, 1 test each, 0 failures |
| `:test-support:integrationTest --rerun` | BUILD SUCCESSFUL, 1 test, 0 failures |
| `:build-logic:functionalTest --tests '*ContainerImageInputsFunctionalTest'` | BUILD SUCCESSFUL, 3 tests, 0 failures |
| orchestrator's `./gradlew build` (log `e4-build.log`) | `build rc 0`, 311 tasks |

All focused runs used a scratch clone of the lane HEAD with `mise x --` and `--no-daemon`; the clone is removed.

### Requirements Coverage

| Requirement | Status    | Evidence |
| ----------- | --------- | -------- |
| INFRA-09    | SATISFIED | images still come from the catalog as system properties that are task inputs; no image literal added |
| TEST-11     | SATISFIED | the guard is in the `componentTest` suite, part of `check` |

### Anti-Patterns

No `TBD`, `FIXME`, `XXX`, `TODO` or suppression in the three files. No blocker and no warning.

### ADR-0029 review of the whole artifacts

| Artifact | Q1 | Q2 | Q3 | Q4 |
| -------- | -- | -- | -- | -- |
| `ContainerImagesComponentTest.kt` | yes | yes | yes | yes |
| `ContainerImageArguments.kt` | yes | yes | yes | yes |
| `gradle/libs.versions.toml` | yes | yes for the image comment, with note 1 | no for the image comment, which names its consumers; the item goal asks for that | yes |

### Notes (information only, no action required by the goal)

1. `gradle/libs.versions.toml:33-34` states, besides the entry form, the multi-architecture digest rule. PLAN
   decision 6 keeps it on purpose. No check enforces it, and `docs/adr/0017-diagrams-rendered-to-svg.md:44` states
   the same for the mermaid-cli entry.
2. `gradle/libs.versions.toml:35` names `RenderDiagrams` as the consumer for the diagrams. `checkDiagrams` reads the
   same entry (`courses.root.gradle.kts:278`), and Renovate reads every entry (`renovate.json5:135`).
3. `ContainerImagesComponentTest.kt:19` reads the public constants of `ContainerImages`. A property name read through a
   literal or a private constant would not be compared. All names are public constants today.
4. Whether the four comment lines read clearly is for the author to judge. It is no must-have of this item.

### Human Verification Required

None. This is build tooling with no user-facing element, and every must-have is checked by a command.

### Gaps Summary

No gaps. No second copy of the property names exists outside the two sides and the one deliberate `ryuk` constant of
the test. The places that the SUMMARY lists stay true, and no other stale text was found.

---

_Verifier: Claude (gsd-verifier)_
