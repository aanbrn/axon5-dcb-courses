---
phase: quick-261229-qay
verified: 2026-12-29T16:14:00Z
status: passed
score: 9/9 must-haves verified
covered_files:
  - ".planning/codebase/TESTING.md"
  - ".planning/quick/261229-qay-give-the-governed-paths-grammar-one-impl/261229-qay-PLAN.md"
  - ".planning/quick/261229-qay-give-the-governed-paths-grammar-one-impl/261229-qay-SUMMARY.md"
  - "build-logic/build.gradle.kts"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsFixtures.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckHooksFunctionalTest.kt"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckInputShapeFunctionalTest.kt"
  - "build-logic/src/main/kotlin/courses.governance.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernanceHooks.kt"
  - "docs/adr/0015-governance-hooks-for-worktrees-and-merges.md"
  - "docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md"
  - "docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md"
  - "governance/governed-paths.txt"
  - "scripts/ci/functional-test-inputs.sh"
  - "scripts/ci/test-functional-test-inputs.sh"
  - "scripts/governance/governed-paths.sh"
  - "scripts/governance/test-check-pr.sh"
covered_digest: "v4:sha256:31e4c5448e0355f3a9ac6874d1881d5fc3cefe48b29b3743b5a3d33d1dc7e451"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 9/9
  gaps_closed:
    - "W1: a matcher that succeeds and prints nothing governs no path"
    - "W2: a mise entry that git rejects no longer reaches git, so git cannot quote it"
    - "W3: the header of the CI script and ADR-0033 say which mise locations count"
    - "W4: the script header matches the governed list"
  gaps_remaining: []
  regressions: []
advisory:
  - finding: "The governed list matches no symbolic link named .mise, mise or .config/mise"
    category: security
    reason: "Not part of this task, whose entries are unchanged. The author decides whether it gets a todo"
    evidence_status: "matcher read from governed-paths.sh; mise reading through a .mise link is from the previous run"
---

# Quick task 261229-qay: Re-verification Report

**Task goal:** the grammar of `governance/governed-paths.txt` and the matching of a path have one implementation,
`scripts/governance/governed-paths.sh`; the Gradle check asks that library; the CI input script takes the mise locations
from the governed list; the header of the list cites ADR-0041; no protection got weaker.

**Verified:** 2026-12-29T16:14:00Z, HEAD `940de65c`
**Status:** passed, no gap
**Re-verification:** Yes, after the fixes of the warnings W1 to W4 (`65515e66..0336270d`)

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | `governed-paths.sh` is the only implementation of grammar and matching, and the Gradle check asks its functions | VERIFIED | `ClaudeSettingsGovernanceCheck.kt:82` and `:117` call `governed_globs` and `first_governed_glob` through `callLibrary`. `git grep` finds no `GovernedPaths` in code, docs, skills or the codebase map. The other readers source the library. |
| 2 | Every malformed list, unmatched entry and wrong hook setting that failed still fails, with line number and reason | VERIFIED | 36 functional tests of the check pass; `test-check-pr.sh` 170 passed. |
| 3 | Without bash, library or list, or with a library that fails or prints nothing, the check fails | VERIFIED | Tests "a library that gives no answer", "a matcher that answers nothing" and "without bash, the library or the list" pass. |
| 4 | Library and list are task inputs, configuration cache on | VERIFIED | Regression check: `courses.governance.gradle.kts:44-45` unchanged; `verify.key-links` 4/4. |
| 5 | The mise locations stand once, in the list, and an added one counts without another edit | VERIFIED | `functional-test-inputs.sh:177-196`; section 12 of the shell test passes. |
| 6 | The script fails and writes no decision on an unreadable list or a mise entry that is no pathspec, and names the entry | VERIFIED | The `governed list` and `governed-paths.sh` cases of section 12 pass; more shapes under W2 below. |
| 7 | The header of the list cites the library and ADR-0041, names no consumer, every entry keeps its reason | VERIFIED | `governed-paths.txt:1-6`, not touched by the fixes. |
| 8 | Entries unchanged; governed files differ by `GovernedPaths.kt` only | VERIFIED | 111 entries, same as `origin/main`. The diff against `origin/main` deletes the parser and its functional test (never governed) and adds planning files only. The file counts 229 and 228 are from the previous run. |
| 9 | Three todos completed with outcome; unit E10 marked done | VERIFIED | Three files under `.planning/todos/completed/`; the E10 mark survived the merge of `origin/main`. |

**Score:** 9/9 truths verified (0 present, behavior-unverified)

### The fixes

**W1, closed.** `ClaudeSettingsGovernanceCheck.kt:117` asks `.given`, which is exit value 0 and output (`:125`). In a
scratch clone with the production file of `65515e66`, the new test fails with `UnexpectedBuildSuccess` at
`ClaudeSettingsGovernanceCheckFunctionalTest.kt:149`. On HEAD it passes.

**W2, closed.** In a scratch clone with the script of `65515e66`, the shell test gives 178 passed and 4 failed. On HEAD
it gives 182 and 0. Further entries, each added to a copy of the list:

| Entry | Reaches git | Result |
| ----- | ----------- | ------ |
| `/mise.toml`, `//mise`, `../mise`, `./../mise`, `mise/..`, `mise/../..`, `a/../mise`, `/abs/mise/**` | no | guard stops, no decision, no `fatal:` line |
| `mise/**/**`, `mise/**/`, `**/mise.toml` | no | guard stops |
| `mise..toml`, `mise\x`, `:(top)mise`, `:/mise`, `:!mise`, `mise[*?`, 5004 characters, `mise/.`, `.//mise`, `mise//x`, `mise-link/x.md` (beyond a symlink) | yes | taken literally, no `fatal:` line |
| `sub/mise-dir/**`, `sub/mise-dir`, `sub/mise-dir/` (mise in a directory name) | yes | counts the content; wider than needed, safe |
| `x/mise-a.toml/` (trailing slash on a file) | yes | matches nothing, the change skips the suite. The entry governs nothing in the gate either, and needs the label |
| `./mise.toml` | yes | counts every change of `mise.toml`, past the content comparison, and reports "2 of the 1 changed files". Safe direction |
| `..`, `/.tool-versions`, `./.tool-versions` | no | not a mise entry by the `case`; governs nothing in the gate either |

**W3 and W4, closed.** Every changed sentence holds against the list and the script:

| Sentence | Result |
| -------- | ------ |
| `functional-test-inputs.sh:28-33`, "the mise locations that governance/governed-paths.txt names" | holds; `.mise/locks/**` is excepted in the same item |
| `functional-test-inputs.sh:173-176`, what stops the script | holds (table above); see R3 |
| `functional-test-inputs.sh:187-188`, the error message | holds |
| ADR-0033, "the mise locations that `governance/governed-paths.txt` names" | holds |
| ADR-0033, the update of 2026-12-29: `.mise/` counts through its configuration files; lock files, environment files, tasks and a link are no inputs | holds. With mise 2026.12.21, of the files probed under `.mise/` it read `config.toml` and `conf.d/*.toml` only, which the list names (`config.local.toml` is named too) |
| Header, "print a file name or an entry of the governed list outside a `::stop-commands::` block" (not changed, W2 was about it) | holds now |

### The derived case that the shell test lost

`ClaudeSettingsFixtures.kt:77` copies `GOVERNED_PATHS_LIBRARY`, so the guard over `copyFromRepo("...")` literals no
longer derives a case for the library. It stays guarded twice: the literal input of `build-logic/build.gradle.kts:332`
(derived case "declared input") and `SPEC_PATHS` at `test-functional-test-inputs.sh:260`. With the line
`scripts/governance/governed-paths.sh` removed from the script's `INPUTS` in a scratch clone, exactly those two cases
fail (180 passed, 2 failed).

### Review questions of ADR-0029 (whole artifacts that the fixes change)

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name | 5 place |
| -------- | --------- | ----------- | ------- | ------ | ------- |
| `ClaudeSettingsGovernanceCheck.kt` | yes | yes | yes | yes (`callLibrary` ends the clash with the ask rules) | yes |
| `ClaudeSettingsFixtures.kt` | yes | yes, see R5 | yes | yes | yes |
| `ClaudeSettingsGovernanceCheckFunctionalTest.kt` | yes, see R2 | yes, see R5 | yes | yes | yes: it stands with the other broken-library cases, see R1 |
| `functional-test-inputs.sh` and its test | yes | yes | yes | yes | yes |
| ADR-0033 | yes | yes (the script header cites it, as before the fixes) | yes | yes | yes |

The two "no" answers of the previous run (I1 the path literal, I2 the name `ask`) are fixed.

### Required Artifacts and Key Links

`verify.artifacts`: 5/5 passed. `verify.key-links`: 4/4 verified.

### Behavioral Spot-Checks

| Run | Result |
| --- | ------ |
| `test-functional-test-inputs.sh` | 182 passed, 0 failed |
| `test-check-pr.sh` | 170 passed, 0 failed |
| `test-governed-paths.sh` | 2 passed, 0 failed |
| `test-hook-protocol.sh` | 45 passed, 0 failed |
| `:build-logic:functionalTest --tests '*governance*' checkClaudeGovernanceSettings checkAdrs --no-watch-fs` | BUILD SUCCESSFUL; 44 tests, 0 failures (36 of the check, 8 of `ConfigPolicyCheck`) |
| `checkClaudeGovernanceSettings --rerun` (the run above took it from the cache) | BUILD SUCCESSFUL, executed |

Taken from the SUMMARY, not run here: Qodana with 0 problems on `85c5b0c8`, `:build-logic:check` with 342 functional
tests, the architecture suites, and `lint.sh` without the shell tests. Not run by instruction: Qodana and the lint. The
merge of `origin/main` after `0336270d` touched no file of `build-logic`, `scripts`, `governance`, ADR-0015, 0033, 0041
or `TESTING.md`.

### Probe Execution

Not applicable: the plan declares no `probe-*.sh`.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| AIDEV-06 | SATISFIED | governed set unchanged apart from the deleted parser; gate tests pass |
| AIDEV-08 | SATISFIED | the check of the ask rules and hooks passes on the tree and fails on the planted drifts |

### Anti-Patterns Found

No `TBD`, `FIXME` or `XXX` marker and no stub in the changed files.

### Advisory (New Scope, Unevidenced)

| # | Finding | Category | Why Advisory |
| - | ------- | -------- | ------------ |
| 1 | No entry matches a symbolic link named `.mise`, `mise` or `.config/mise` (`mise/**` needs the slash), so adding one needs no label; the previous run saw mise read through a `.mise` link | security | The entries are the same as before this task. The author decides whether it gets a todo |

### Remarks that need no action for the goal

- **R1.** `ClaudeSettingsGovernanceCheckFunctionalTest.kt:139-150`: by reading, one more entry of the map at `:124-131`
  would tell the old code from the new as well (not run). The separate test shows the real consequence, an ungoverned
  script.
- **R2.** The same file, KDoc `:16-20`: names the ask rules only, not the cases of a broken library or a missing `bash`.
- **R3.** `functional-test-inputs.sh:173-174` says a directory with `/**` becomes a pathspec and does not repeat that
  `.mise/locks/**` is excepted (line 184; the header says so at line 32).
- **R4.** `functional-test-inputs.sh:61-62`: an empty or missing library also ends the script with a status that is
  neither a failed git command nor an unusable list. It predates the fixes.
- **R5.** `"governance/governed-paths.txt"` stands twice in the test package (`ClaudeSettingsFixtures.kt:76`,
  `ClaudeSettingsGovernanceCheckFunctionalTest.kt:158`), as `.claude/settings.json` does.
- **R6.** `test-functional-test-inputs.sh:11` says the drift guard covers what a functional test copies; it reads string
  literals only, so a copy through a constant or variable is not seen.

### Human Verification Required

None.

### Gaps Summary

No gap. The four warnings of the first run are closed, and no passed truth regressed.

---

_Verified: 2026-12-29T16:14:00Z_
_Verifier: Claude (gsd-verifier)_
