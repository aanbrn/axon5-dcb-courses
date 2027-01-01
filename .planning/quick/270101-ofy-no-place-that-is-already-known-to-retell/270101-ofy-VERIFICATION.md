---
phase: quick-270101-ofy
verified: 2027-01-01T12:47:55Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - ".claude/skills/select-agent-skills/SKILL.md"
  - ".claude/skills/update-dependencies/SKILL.md"
  - ".github/workflows/ci.yml"
  - ".github/workflows/codeql.yml"
  - ".planning/PROJECT.md"
  - ".planning/codebase/INTEGRATIONS.md"
  - ".planning/quick/270101-ofy-no-place-that-is-already-known-to-retell/270101-ofy-PLAN.md"
  - ".planning/quick/270101-ofy-no-place-that-is-already-known-to-retell/270101-ofy-SUMMARY.md"
  - ".planning/spikes/CONVENTIONS.md"
  - ".planning/spikes/MANIFEST.md"
  - ".planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md"
  - ".qodana/profiles/courses.xml"
  - "build-logic/build.gradle.kts"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt"
  - "compose/infra.yaml"
  - "compose/postgres/init/01-service-databases.sh"
  - "docs/adr/0009-repository-layout-and-project-naming.md"
  - "docs/adr/0011-local-runtime-is-one-compose-project.md"
  - "docs/adr/0016-ci-dependency-downloads.md"
  - "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
  - "docs/adr/0034-doctor-diagnoses-the-environment.md"
  - "docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md"
  - "docs/build-performance.md"
  - "docs/upstream/0009-libzip-missing-provenance.md"
  - "docs/upstream/0030-renovate-digest-stability-check-pending.md"
  - "mise.toml"
  - "renovate.json5"
  - "scripts/ci/functional-test-inputs.sh"
covered_digest: "v4:sha256:6aa7b3e35860b940d20a4c1d79b1131cdafb472a0eed23082709afbefe8b05ca"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 4/5
  gaps_closed:
    - "Each fact that left a place stands at its owner (UP-0009 names the publisher of libzip 3.2.2)"
  gaps_remaining: []
  regressions: []
---

# Quick task 270101-ofy Verification Report

**Goal:** the places already known to retell a decision cite its owner, no fact disappears, and the todo holds what is
left.
**Verified:** 2027-01-01T12:47:55Z, HEAD 52e16298, base 57f935ed
**Status:** passed
**Re-verification:** Yes, after the gap was closed

## Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | Each known place cites its owner and keeps only its own setting, instruction, short reason or record | VERIFIED | The whole diff of the first pass; every new citation leads to a document that says it |
| 2 | Each fact that left a place stands at its owner | VERIFIED | Closed by 402d24a3: UP-0009:40 names Yarn's lead maintainer, `arcanis` on npm. The public npm registry gives `_npmUser.name` `arcanis` and no attestation for 3.2.2, and `yarnbot` for 3.2.1 |
| 3 | The statements wrong today are corrected at their owners | VERIFIED | ADR-0009:100,176; ADR-0011:59,110; ADR-0034:12,33-49; UP-0030:132-133. The update note of ADR-0034:97-98 is accurate now |
| 4 | Configuration, workflow, script and Kotlin files mean what they meant; program-read comments unchanged | VERIFIED | Comparison of the ten files in the first pass; 402d24a3 touches none of them |
| 5 | The todo holds only the sweep and the places nobody has compared | VERIFIED | Unchanged since the first pass |

**Score:** 5/5

## Artifacts and Key Links

`verify.artifacts`: 5 of 5 passed. `verify.key-links`: 3 of 3 wired. Data-flow trace: not applicable (no code changed).

## Behavioral Spot-Checks

| Check | Result | HEAD |
| ----- | ------ | ---- |
| `git diff a92865ed HEAD` names only ADR-0034 and UP-0009 | as expected | 402d24a3 |
| `scripts/lint.sh typos vale editorconfig latin-script link-anchors link-cycles` | 6 of 6 passed | 402d24a3 |
| Comment-only comparison of the ten configuration, script and Kotlin files, with a planted code change and a planted comment for each | 10 of 10 equal | a92865ed |
| `scripts/ci/test-functional-test-inputs.sh` | 186 passed, 0 failed | a92865ed |
| `./gradlew checkAdrs checkUpstreamRecords checkQodanaConfiguration` | exit 0 | a92865ed |
| `scripts/lint.sh`, 15 selected steps | 15 of 15 passed | a92865ed |

Reported by the orchestrator and not run by the verifier: `checkAdrs`, `checkUpstreamRecords` and `spotlessCheck` exit 0
and the lint without the shell tests passes 19 of 19 on 402d24a3; the same lint passes on c21a65a3. The full build,
Qodana, the Renovate dry runs and the compose start ran on a71fd273 (tree equal to a92865ed) and were not repeated.
Probes: none declared.

## Renewal on 52e16298

The digest was renewed because the lane merged origin/main (34a7df07, pull request #427), which changed the covered file
`mise.toml`: `min_version` went from 2026.12.17 to 2026.12.18. `git diff 94cde245 52e16298` holds nothing else, and
`mise.toml` still differs from origin/main in comments only (the parsed TOML is equal). No other check ran again. The
earlier renewal on c21a65a3 followed a change of the SUMMARY, and `scripts/lint.sh editorconfig latin-script
link-anchors link-cycles claude-md` passed 5 of 5 there.

## Requirements Coverage

CICD-04, DOC-03 and UPS-01: the change edits comments and prose only, and the settings and records that fulfil them are
unchanged.

## ADR-0029 review questions, changed artifacts as wholes

1. One purpose: yes.
2. One owner per rule: yes for the places of this task. The artifacts as wholes still hold retellings that the todo
   lists (other comments of `ci.yml`, the days in `renovate.json5`, the "Why" lines of `update-dependencies`, rows of
   `PROJECT.md`, the speed-ups of `build-performance.md`).
3. Links point to owners: yes; `link-cycles` passes. The new link of ADR-0034 leaves a record, so it is no dependency
   (rule 4).
4. Names state the purpose: yes.
5. Place: yes. The moved sentences stand in the section of their ADR that decides the same thing (ADR-0016 Consequences
   beside the `qodana` residual, ADR-0033 beside the TestKit home and the binary results, ADR-0046 beside the npm rule
   and the mise rule). The publisher of libzip stands in the Root cause of the record of that defect. No new class,
   state field or helper.

## Advisory (New Scope, Unevidenced)

None.

## Infos (do not change the status)

- `docs/adr/0033-execution-of-the-build-logic-testkit-suite.md:122-124`: speaks of the file listing only; the governed
  entry inside `::stop-commands::` is held by the code and its test.
- `docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md:58-63`: that npm releases carry timestamps is implied
  and not said outright.
- `.github/workflows/ci.yml:264`: the aside on the job logs of debug session `testkit-ci-speedup-gap` is gone; the reason
  it illustrated stays.

---

_Verifier: Claude (gsd-verifier)_
