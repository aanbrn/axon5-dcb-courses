---
phase: quick-261225-kyd
verified: 2026-12-25T12:05:00Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - ".planning/quick/261225-kyd-write-the-test-source-globs-of-config-detekt-detekt-yml-once/261225-kyd-PLAN.md"
  - ".planning/quick/261225-kyd-write-the-test-source-globs-of-config-detekt-detekt-yml-once/261225-kyd-SUMMARY.md"
  - "config/detekt/detekt.yml"
covered_digest: "v4:sha256:449c80d21a9836dc42c36287b2c0c80dde847f1fbc6131951dde6092365d13e5"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261225-kyd Verification Report

**Goal:** Write the test source globs of `config/detekt/detekt.yml` once, by a YAML anchor when detekt accepts it, and
prove with a planted finding that every rule still excludes the same test sources and still fails in main code.

**Verified:** 2026-12-25 on HEAD `468d58bd` (item commit `d7eece5d`)
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | The list stands once as the anchor `testSources`, and four rules take it by alias | VERIFIED | `config/detekt/detekt.yml:16` holds the anchor, lines 32, 43, 47 and 54 hold the aliases. `"**/test/**"` occurs once. All five rules parse to the same 12 entries. |
| 2 | The file parses to the same tree as on origin/main | VERIFIED | The Ruby comparison exits 0 against `origin/main` (`4ab0d3a3`) and against `d7eece5d^`. |
| 3 | A planted class is reported by all five rules in main code, by none in the five test locations, and by a rule without excludes in all of them | VERIFIED | Reproduced in a scratch clone through the real Gradle tasks, see the spot-checks. The committed and the old file printed identical tables. |
| 4 | Every module's detekt tasks and `:build-logic:check` pass, with no suppression, baseline or new exclude | VERIFIED | The orchestrator build on this HEAD: `BUILD SUCCESSFUL in 13m 43s`, `build rc 0`, `:build-logic:check` with four TestKit lanes and `spotlessCheck` included. The diff of `d7eece5d` changes one file and adds no exclude, suppression or baseline. |
| 5 | The comments say why the list stands inside a rule and name the plugins that own the suite names | VERIFIED | `config/detekt/detekt.yml:3-8` and `:50-52`. They no longer describe several lists. |

**Score:** 5/5 truths verified (0 present, behavior-unverified)

### Required Artifacts

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `config/detekt/detekt.yml` | One list of test source globs | VERIFIED | Contains `&testSources [`; loaded by detekt in the planted runs |

### Key Link Verification

| From | To | Via | Status | Details |
| ---- | -- | --- | ------ | ------- |
| `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:60` | `config/detekt/detekt.yml` | `config.setFrom` | WIRED | The stale-suppression variants reuse it at line 173 |
| `build-logic/build.gradle.kts:54` | `config/detekt/detekt.yml` | `config.setFrom` | WIRED | Also reused at line 85 |

### Behavioral Spot-Checks

The planted class went into the six source sets of the plan, plus `testFixtures` of `:command-service` and a shared
fixture file in `build-logic/src/functionalTest`, which the plan did not plant. All runs used a throwaway clone of this
HEAD.

| Run | Result | Status |
| --- | ------ | ------ |
| Committed file | Five rules report in `PlantedMain.kt`, `PlantedFixtures.kt` and `PlantedSharedFixture.kt` only; `EndOfSentenceFormat` reports in all eight files | PASS |
| File of `d7eece5d^` | Table identical to the one above | PASS |
| Fault: `**/*FunctionalTest.kt` removed from the anchor, `SpreadOperator` set to `excludes: []` | All five rules appear in `PlantedFunctionalTest.kt`, and `SpreadOperator` appears in the test, component, integration and architecture files | PASS (the proof detects a lost exclude) |
| Fault: alias misspelled `*testSource` | Gradle exit 1, `found undefined alias testSource` | PASS (cannot pass silently) |

The two standing guards named by the plan ran green in the orchestrator build
(`TestSuitesFunctionalTest`, 15 tests, 0 failures).

### Requirements Coverage

| Requirement | Source Plan | Description | Status | Evidence |
| ----------- | ----------- | ----------- | ------ | -------- |
| TEST-13 | 261225-kyd-PLAN.md | Static analysis fails the build on violations | SATISFIED (for this item's scope) | The five rules still fail on main code; the build passes on the real sources |

### Second Copies of the Rule

None found. No other tracked file outside `.planning/` spells the test source globs, and the Qodana profile and
`qodana.yaml` name none. The suite names are spelled in the one list, which the todo accepts, and the comment cites their
owners.

### ADR-0029 Review Questions, whole file

1. One purpose (the overrides of detekt's defaults): yes.
2. Every rule written only here: yes.
3. Links point to owners only: yes.
4. The name states the purpose: yes.

### Anti-Patterns Found

None. No debt marker, suppression or baseline in the changed file.

### Notes, not gaps

- The plan's parsed-tree gate ran on the system Ruby 2.6, whose `YAML.load` accepts aliases. On a Ruby with Psych 4 the
  same one-off command would refuse them. No permanent check depends on it.
- The pending todo still cites `config/detekt/detekt.yml:24-27` and four more ranges that no longer hold a list. Moving
  the todo is part of the planned follow-up.
- Not run by this verification: Qodana and `scripts/lint.sh`, which belong to the orchestrator.

### Gaps Summary

None.

---

_Verified: 2026-12-25T12:05:00Z_
_Verifier: Claude (gsd-verifier)_
