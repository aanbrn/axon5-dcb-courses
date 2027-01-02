---
phase: quick-270102-cdi
verified: 2027-01-02T03:32:09Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - ".claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md"
  - ".github/workflows/ci.yml"
  - ".planning/PROJECT.md"
  - ".planning/ROADMAP.md"
  - ".planning/codebase/CONCERNS.md"
  - ".planning/quick/270102-cdi-every-place-that-the-problem-section-of-/270102-cdi-PLAN.md"
  - ".planning/quick/270102-cdi-every-place-that-the-problem-section-of-/270102-cdi-SUMMARY.md"
  - ".planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixtureDaemonJvmFunctionalTest.kt"
  - "compose.yaml"
  - "docs/adr/0007-kotlin-ids-tags-and-serialization.md"
  - "docs/adr/0008-container-images-with-buildpacks.md"
  - "docs/adr/0010-test-levels-as-jvm-test-suites.md"
  - "docs/adr/0014-claude-code-skills-and-mcp-servers.md"
  - "docs/adr/0016-ci-dependency-downloads.md"
  - "docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md"
  - "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
  - "docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md"
  - "docs/build-performance.md"
  - "governance/governed-paths.txt"
  - "qodana.yaml"
  - "renovate.json5"
  - "scripts/ci/maven-central-mirror.init.gradle.kts"
  - "scripts/ci/retry-on-rate-limit.sh"
covered_digest: "v4:sha256:4cb8a50e7479354091777b54a729e025c321c0b1ff31a8cae610dc64d9367788"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 5/5
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 270102-cdi Verification Report

**Task goal:** every place that the Problem section of the retelling todo listed as not checked is compared with its
owner and cites it instead of retelling it; nothing is lost, only comments and texts change, and the todo then holds
only the sweep.
**Verified:** 2027-01-02T03:32:09Z, at commit `e1efee7c` with the uncommitted SUMMARY
**Status:** passed
**Re-verification:** Yes, after commit `e1efee7c` corrected the texts that the first check named

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | Each listed place cites its owner and keeps only its own text, or the SUMMARY says why | VERIFIED | The diff `1474c9ce..54c02bac` covers every item of the old list. The places that stay have a reason; "no ADR says" was checked for the INFRA-11 row and for file-system watching |
| 2   | Each fact that left a place stands at its owner (ADR-0007, 0010, 0016, 0041 gained facts) | VERIFIED | Read against the owners. `places.py`: 221 cut lines, 47 facts, 0 failed. Small exceptions that a reader would not miss are listed below |
| 3   | Wrong statements are corrected (sidecar label, Kotlin daemon, image tag) | VERIFIED | `check-governed-files.sh` (`is_sidecar_version_move`) confirms the new ADR-0041 sentences; the blueprint names `AXONSERVER_IMAGE`; `build-performance.md` states nothing false. The Kotlin daemon sentence of the plan was not wrong, and the SUMMARY now says so |
| 4   | Every configuration file, workflow, script and Kotlin file means what it meant; Renovate finds and proposes the same | VERIFIED | `unchanged.py`: 9 of 9 "means the same", both Kotlin files included. In `renovate.json5` only three descriptions and one pull request note differ |
| 5   | The todo holds only the sweep through the ADRs and six places not compared | VERIFIED | The todo is in `pending/`, contains "270102-cdi, the second" and six suspects, and all six exist in the tree |

**Score:** 5/5 truths verified (0 present, behavior-unverified)

### Corrections of `e1efee7c`

| Finding of the first check | Now | Checked against |
| -------------------------- | --- | --------------- |
| SUMMARY called the parallel collector of the Kotlin daemon wrong | The correction is gone and explained | All Kotlin daemon logs of this machine carry `-XX:+UseParallelGC` |
| ADR-0008, "they stand in UP-0012 only now" | "this record cites UP-0012 for them now" | ADR-0008 holds no Docker Engine release and no error text any more |
| ADR-0008, "accepted since then" | "accepted, because a fixed engine exports the image with either" | UP-0012: the defect never affected the classic store, and the containerd store passed on 29.10.0 |
| `GradleFixture.kt` comment and the KDoc of `GradleFixtureDaemonJvmFunctionalTest` sent the reader to `GradleFixture` | Both cite ADR-0033 | ADR-0033 gives the ceiling, the exit flag, the missing heap dump and why the heap stays; why `-Xmx` and `-Xms` are repeated stands at the constant in `GradleFixture.kt` |
| CONCERNS quoted "task-not-found" as the words of `ci.yml` | "promises that a build without one of them fails" | The comment of the `Build` step |

### Required Artifacts

`verify.artifacts`: 5 of 5 passed in the first check; `e1efee7c` touches none of the five.

### Key Link Verification

`verify.key-links`: 4 of 4 verified in the first check; `e1efee7c` touches none of the four source files
(`renovate.json5`, `governed-paths.txt`, `ci.yml`, `build-performance.md`).

### Data-Flow Trace (Level 4)

Not applicable: comments and documents only.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Only comments and texts changed | `unchanged.py origin/main` with the nine files | all mean the same | PASS |
| Cut text is gone, facts are at their owners | `places.py origin/main facts.txt all` with the five patches | 221 cut lines, 47 facts, 0 failed | PASS |

Not run here: `./gradlew build`, `:build-logic:check`, Qodana, `scripts/lint.sh`, the shell tests, the Renovate dry runs
and the compose stack. The executor ran them on the tree of `54c02bac`. The orchestrator runs `:build-logic:check`, the
lint and Qodana on `e1efee7c`, and their results are not part of this report.

### Probe Execution

The plan declares no probe script.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| DOC-03 | SATISFIED | The decisions and their reasons stay in the ADRs; four ADRs gained facts |
| INFRA-09 | SATISFIED | The blueprint no longer holds a second image tag |
| CICD-04 | SATISFIED | `renovate.json5` means the same |

## ADR-0029 Review Questions

Whole files were read for the comment-bearing files (`ci.yml` comments, `compose.yaml`, `qodana.yaml`,
`governed-paths.txt`, `renovate.json5` comments, the mirror script, the retry header, the `GradleFixture` KDoc,
`build-performance.md`). For the ADRs, `PROJECT.md`, `ROADMAP.md`, `CONCERNS.md` and the skill reference the questions
were asked about the changed passages, the title and the purpose. This is not a sweep of those whole files for other
copies; the todo holds that sweep.

| Question | Answer |
| -------- | ------ |
| 1. One purpose | Yes. No artifact gained a second one |
| 2. One owner per rule | Yes for the listed places. The copies known to remain are the six suspects of the todo |
| 3. Links point to owners | Yes. The new links go from a user to its ADR |
| 4. Names state the purpose | Yes. No name changed |
| 5. The right place | Yes. The TypeID reason stands in the Context of ADR-0007 (readers asking why TypeID; before it was a Key Decision row). The suffix reasons and other runners stand in the "Naming and style" bullet of ADR-0010, beside the suffix rule and `TestNamingArchitectureTest`. The Gradle retry facts stand in the Context and the retry-property option of ADR-0016, where the rate limit is explained. The sidecar move stands under the exemption rule of ADR-0041, beside the other version-only rules. No code, state field or helper is new |

## Advisory (New Scope, Unevidenced)

None.

## Nothing Lost

| Removed statement | Where it stands | Would a reader miss it |
| ----------------- | --------------- | ---------------------- |
| "a 1 GiB heap and the parallel collector", for the Kotlin daemon | The heap is in `gradle.properties`; the collector is a Kotlin default and stands nowhere | Hardly |
| "A delayed rerun of the step is the smallest mechanism that turns that failure into a wait." | Nowhere in these words; ADR-0016 says why Gradle's own retry is not enough and why a rerun is the second line | No |
| The example class names `SubscribeDecisionTest` and `SubscribeDecisionIntegrationTest` | Nowhere | No |
| "it runs once, because `check` already depends on it" | Nowhere; general Gradle behavior | No |

No reason or instruction that a reader needs was found to be missing.

## Anti-Patterns Found

| File | Line | Pattern | Severity | Impact |
| ---- | ---- | ------- | -------- | ------ |
| `270102-cdi-SUMMARY.md` | 105 | Counted three corrections while its Corrections section lists two | Resolved | Says "two wrong statements are corrected" |
| `270102-cdi-SUMMARY.md` | 192 | Said that no text differs from the plan | Resolved | Now speaks of the executor and its commits only |
| `docs/build-performance.md` | speed-ups | "A setting stands in `gradle.properties` unless its bullet names another place." | Info | The "No `kapt`" bullet names no setting; kept as it is on purpose |
| `.planning/ROADMAP.md` | 248-424 | "TBD" | Info | GSD placeholders for unplanned phases, not touched by this task, not debt markers |
| `.planning/codebase/CONCERNS.md` | 11 | "`TODO`, `FIXME`, `HACK` or `XXX` markers" | Info | Prose about markers, not a marker |

## Human Verification Required

None.

## Gaps Summary

No gap. The goal holds, and both findings on the SUMMARY are resolved.

---

_Verified: 2027-01-02T03:32:09Z_
_Verifier: Claude (gsd-verifier)_
