---
phase: quick-261223-cbg
verified: 2026-12-23T03:55:00Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - ".planning/quick/261223-cbg-write-the-formatting-tools-package-list-of-renovate-json5-on/261223-cbg-PLAN.md"
  - ".planning/quick/261223-cbg-write-the-formatting-tools-package-list-of-renovate-json5-on/261223-cbg-SUMMARY.md"
  - "renovate.json5"
covered_digest: "v4:sha256:4c9daed2fbbaf079c4c3284609453136684fe9a285a6aad4a1211e3c7bc62b1d"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261223-cbg: Write the formatting-tools package list once, Verification Report

**Item goal:** The formatting-tools package list of `renovate.json5` is written once: the automerge rule matches the
formatting-tools group (`matchJsonata`) instead of repeating its package list; the automerge set is unchanged; the
renovate lint step passes; the todo is closed.

**Verified:** 2026-12-23, on `gsd/phase-4-script-cohesion` at `b616d9bf` (merge of the item)
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | The package patterns stand only in the group rule; the patch automerge rule matches the group with `matchJsonata` on `groupName`, keeps `matchUpdateTypes: ["patch"]` and `automerge: true`; a tool added to the group gets its patch updates automerged | VERIFIED | Merge diff of `renovate.json5`: eight patterns removed from the automerge rule, `matchJsonata: ["groupName = 'formatting and analysis'"]` added. A scratch copy with `com.example:newtool` added to the group list only: patch `automerge=true`, minor `false`; without it patch `false` |
| 2 | Same automerge value and group over the 85-case matrix, 13 automerged on each side; a wrong group name gives 9 differences | VERIFIED | Re-run on base `b616d9bf^1` (cksum `1903499670 27413`) against merged (`560520071 27617`): `cases=85 diffs=0 automerge-true old=13 new=13`, exit 0. Mutant: `cases=85 diffs=9 automerge-true old=13 new=4`, exit 1 |
| 3 | Local lookup dry runs on two fixtures propose the same upgrades | VERIFIED | Fixtures rebuilt and run by the verifier, no token: the same five sorted lines on both sides, three `automerge=true` (dokka twice, prettier), the spotless minor and kotest patch `false`, no line of level 50 or above |
| 4 | The `renovate` lint step, `spotlessCheck`, `checkUpstreamRecords` and the full lint pass | VERIFIED | `lint.sh renovate`: 1 passed, 0 failed. Gradle: BUILD SUCCESSFUL. Full `lint.sh`: 17 passed, 0 failed, 1 skipped (`eol`, because the tracked `BATCH.json` of the batch differed from HEAD); the item's two tracked files are `i/lf w/lf` |
| 5 | The todo is completed with an Outcome through the todo verb; `STATE.md` is not edited | VERIFIED | The todo is in `completed/` with `completed: 2026-12-23`, `status: completed` and `## Outcome`; the pending file is gone; the merge changes three paths, none of them `.planning/STATE.md` |

**Score:** 5/5 truths verified (0 present, behavior-unverified)

### Wider check of "the automerge set is unchanged"

The plan's probe imitates Renovate's passes and covers five update types. The verifier also compared both files through
Renovate 45.38.0's own `flattenUpdates`, with ten update types.

| Input | Updates compared | Differences | Automerged old / new |
|-------|------------------|-------------|----------------------|
| The 193 dependencies Renovate extracts from a HEAD copy of the repository | 433 | 0 | 10 / 10 |
| The same, with the wrong-name mutant | 433 | 8 | 10 / 2 |
| A synthetic matrix of 24 names over 11 manager and datasource pairs | 2617 | 8 | 150 / 142 |
| The synthetic matrix with a vulnerability alert rule | 2617 | 8 | 89 / 81 |

No dependency of the repository changes. The eight synthetic differences are all of one kind, described under
Observations.

### Required Artifacts

| Artifact | Status | Details |
|----------|--------|---------|
| `renovate.json5` | VERIFIED | `verify.artifacts` passed; equals the plan's target text by cksum; validates with `--strict` as global config (lint step) and as repo config (`--no-global`) |
| `.planning/todos/completed/2026-12-20-write-the-formatting-tools-package-list-of-renovate-json5-on.md` | VERIFIED | `verify.artifacts` passed; holds `## Outcome` |

### Key Link Verification

| From | To | Via | Status | Details |
|------|----|-----|--------|---------|
| Automerge rule | Group rule | `matchJsonata` on the `groupName` set earlier in the list | WIRED | `verify.key-links` passed; behaviour shown by the probes; the mutant breaks it |
| `scripts/lint.sh` | `renovate.json5` | `step_renovate` | WIRED | `verify.key-links` passed; the step ran and passed |

No other tracked file outside `.planning/` reads the removed list: `git grep` for `matchPackageNames` and the group
name finds nothing outside `renovate.json5`.

### Data-Flow Trace (Level 4)

Not applicable: the item renders no data.

### Behavioral Spot-Checks

The probes and lookup dry runs above are the behavioral checks; all passed.

### Probe Execution

The item declares no `scripts/*/tests/probe-*.sh` probe. Its scratch Node probe is reported under truth 2.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| CICD-04 | SATISFIED | Grouping and automerge behave as before for every dependency of the repository; the cooldown rules are not touched |

### Anti-Patterns Found

None. `renovate.json5` has no `TBD`, `FIXME`, `XXX`, `TODO` or `HACK` marker.

### Observations (not gaps)

| Severity | Observation |
|----------|-------------|
| Info | A `github-actions` dependency whose package name matches a tool pattern (for example exactly `prettier`) had its patch automerged by the old rule and is not automerged now, because the later `github-actions` group rule renames its group. The repository has no such dependency, and the change goes toward a manual merge. The plan's decision 2 considered the mise case only. A `github-actions` tool added to the formatting group would likewise not automerge through this rule |
| Info | Already noted in the SUMMARY and not caused by this item: the `renovate` lint step validates `renovate.json5` as a global config |

### Human Verification Required

None.

### Gaps Summary

No gaps. The package list is written once, the automerge rule selects the group by name, the automerge behaviour of the
repository's dependencies is the same as before, the lint step passes and the todo is closed.

---

_Verified: 2026-12-23_
_Verifier: Claude (gsd-verifier)_
