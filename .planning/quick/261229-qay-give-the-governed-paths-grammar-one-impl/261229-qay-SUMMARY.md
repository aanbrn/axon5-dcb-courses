---
phase: quick-261229-qay
plan: 01
subsystem: governance
tags: [governed-paths, bash, gradle, build-logic, testkit, ci]

requires:
  - phase: quick-261229-o5h
    provides: the earlier quick task of the same day that this plan waited for
provides:
  - One implementation of the governed-paths grammar, scripts/governance/governed-paths.sh
  - A governance check in Gradle that runs that library and fails when it gets no answer
  - One list of the mise locations, governance/governed-paths.txt, read by the CI input script
affects: [governance, ci, build-logic]

actuals:
  tokens: 20121
  tasks: 3
  commits: 14 # 8 of this task, 1 SUMMARY, 2 merges and 3 commits that came from main
plan_head_before: bd3aaf430c4526192f94e084f87cd39f34820ee2
plan_head_after: 85c5b0c842cfd5bd681203303784e7c8c495695a

tech-stack:
  added: []
  patterns:
    - A Gradle task asks a shell library through ExecOperations and ExecutableOnPath, and a silent library fails the task

key-files:
  created: []
  modified:
    - scripts/governance/governed-paths.sh
    - scripts/ci/functional-test-inputs.sh
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt
    - governance/governed-paths.txt

key-decisions:
  - "checkClaudeGovernanceSettings runs the functions of governed-paths.sh; the Kotlin parser is gone"
  - "The governed list owns the mise locations; .mise/ counts through its configuration files"
  - "ADR-0041 owns the boundary rule that stood only in the header of the list"

requirements-completed: [AIDEV-06, AIDEV-08]

coverage:
  - id: D1
    description: "The Gradle governance check runs the shell library; a missing, broken or silent library fails it, a silent matcher included"
    requirement: "AIDEV-08"
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew :build-logic:check checkClaudeGovernanceSettings spotlessCheck"
        status: pass
      - kind: other
        ref: "bash 261229-qay-proof.sh (P1 of the plan)"
        status: pass
    human_judgment: false
  - id: D2
    description: "The CI input script reads the mise locations from the governed list and fails when it cannot"
    verification:
      - kind: unit
        ref: "scripts/ci/test-functional-test-inputs.sh"
        status: pass
    human_judgment: false
  - id: D3
    description: "The governed set is the same apart from the deleted parser"
    requirement: "AIDEV-06"
    verification:
      - kind: other
        ref: "bash 261229-qay-proof.sh: same entries in the same order, governed files differ by one path"
        status: pass
    human_judgment: false
  - id: D4
    description: "The header of the list and ADR-0015, ADR-0033 and ADR-0041 name one owner for each rule"
    verification: []
    human_judgment: true
    rationale: "No check proves that the moved rule reads right in its new place"

duration: 90min
completed: 2026-12-29
status: complete
---

# Quick task 261229-qay: one implementation of the governed-paths grammar

**The Gradle governance check and the CI input script now ask `scripts/governance/governed-paths.sh`, and the second
implementation in Kotlin is deleted.**

## Performance

- **Started:** 2026-12-29T13:37:21Z
- **Tasks:** 3
- **Files:** 24 changed against `bd3aaf43`, 336 insertions and 310 deletions at `c67c105a`
- **Fixes after the verification:** from 2026-12-29T15:36:35Z, about 30 minutes, six of those files, 52 insertions and
  32 deletions

## Task Commits

1. **Task 1: the CI script reads the mise locations from the list** - `03c89fe6` (refactor)
2. **Task 2: the Gradle check asks the shell library** - `ea65ff9e` (refactor)
3. **Task 3: one owner for the grammar and the boundary, todos closed** - `51b7d07c` (docs)
4. **Qodana finding in a test of task 2** - `c67c105a` (test)

Fixes of the verifier's findings (its report is `261229-qay-VERIFICATION.md`), made after the merge of the branch:

5. **W1, a matcher that prints nothing no longer counts as "governed"** - `b89f764c` (fix)
6. **I1 and I2, `callLibrary` instead of `ask`, and the path constant in the fixtures** - `7ba1eda9` (refactor)
7. **W2, the CI script stops at a mise entry with a leading `/` or a `..` segment** - `9b66fca7` (fix)
8. **W3 and W4, the header of the CI script and ADR-0033 say which mise locations count** - `85c5b0c8` (docs)

## Accomplishments

- The grammar and the matcher have one implementation, which the gate, the hooks, the Gradle check and the CI script run.
- A library that is missing, broken or silent fails the Gradle check, and so does a missing `bash`.
- The list has 111 entries before and after. Its governed files went from 229 to 228, the deleted parser.
- The three todos are completed and unit E10 of the work plan is marked done.
- After the verification: the Gradle check takes an answer of the library only with exit value 0 and output, for the
  matcher too, and the CI script prints no mise entry through a `fatal:` line of git.

## Test Counts

| Test | Before | After the tasks | After the fixes |
|------|--------|-----------------|-----------------|
| `scripts/ci/test-functional-test-inputs.sh` | 161 at `bd3aaf43` | 177 at `ea65ff9e` | 182 at `85c5b0c8` |
| `scripts/governance/test-check-pr.sh` | 170 | 170 | 170 |
| `scripts/governance/test-governed-paths.sh` | 2 | 2 | 2 |
| `scripts/governance/test-hook-protocol.sh` | 45 | 45 | 45 |
| Functional tests of the governance check and of the old parser | 40 | 35 | 36 |
| All functional tests of build-logic | 346 | 341 | 342 |

The two "before" numbers of the functional tests are counted from the sources at `bd3aaf43`, not run. The CI script
test had 175 cases at `03c89fe6`. The two that task 2 adds come from its drift guard, which derives cases from the
inputs that `build-logic/build.gradle.kts` declares. The fixes add six cases for W2 and drop one of the drift guard:
the fixtures copy the library by a constant now, and the guard reads `copyFromRepo` literals only. The same path stays
guarded as a declared input of the functional tests.

RED before each production change:

- Task 1: the new tests on the old script, 164 passed and 11 failed.
- Task 2: the filtered functional tests on the old production code, 35 tests and 3 failed.
- W1: the new case on the old check, 36 tests and 1 failed with `UnexpectedBuildSuccess`.
- W2: the new cases on the old script, 178 passed and 4 failed. `/mise.toml` and `../mise.toml` got git's `fatal:`
  line and no block; `.config/mise/..`, which git accepts, ran to a decision.

## Verification

After the fixes, all on `85c5b0c8`, the last code commit:

- `mise x -- bash scripts/ci/test-functional-test-inputs.sh`: 182 passed, 0 failed.
- `mise x -- bash scripts/governance/test-check-pr.sh`: 170 passed, 0 failed.
- `mise x -- bash scripts/governance/test-governed-paths.sh`: 2 passed, 0 failed.
- `mise x -- bash scripts/governance/test-hook-protocol.sh`: 45 passed, 0 failed.
- `mise x -- ./gradlew :build-logic:check checkClaudeGovernanceSettings checkAdrs spotlessCheck
  :architecture-rules:architectureTest :code-rules:architectureTest --no-watch-fs --console=plain`:
  `BUILD SUCCESSFUL`, 342 functional tests, 0 failures.
- `mise x -- scripts/lint.sh --skip shell-tests-and-isolation`: 17 passed, 0 failed.
- `scripts/qodana.sh`, default work directory: exit 0, 0 problems, HEAD `85c5b0c8`.

Before the fixes: `test-functional-test-inputs.sh` also passed with 182 cases under `/bin/bash` 3.2.57, on the content
of `9b66fca7`. The `shell-tests-and-isolation` step and a full build were not run on the fixes; the orchestrator runs
the step before the push.

The runs of the three tasks:

- `mise x -- ./gradlew :build-logic:check checkClaudeGovernanceSettings spotlessCheck`: passed, 341 functional tests,
  content of `ea65ff9e`.
- `mise x -- ./gradlew build`: passed, content of `ea65ff9e`, and again on the content of `c67c105a`.
- `mise x -- ./gradlew :build-logic:check checkClaudeGovernanceSettings checkAdrs spotlessCheck
  :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`: passed, content of `c67c105a`.
  The functional test lanes stayed up to date after the test sources were compiled.
- `mise x -- ./gradlew :build-logic:functionalTest --tests '*ClaudeSettingsGovernanceCheckFunctionalTest' --rerun`:
  12 tests, 0 failures, content of `c67c105a`.
- `bash 261229-qay-proof.sh "$PWD" d0aff450`: exit 0 on `51b7d07c` and on `c67c105a`. On a scratch clone at
  `d0aff450` it exits 1, as the plan expects.
- `scripts/qodana.sh`: 1 problem on `51b7d07c`, 0 problems on `c67c105a`.
- `mise x -- scripts/lint.sh --skip shell-tests-and-isolation`: 17 passed, on `51b7d07c` and on `c67c105a`.
- `mise x -- scripts/lint.sh shell-tests-and-isolation`: passed, on `51b7d07c` and on `c67c105a`.
- The acceptance greps of the three tasks give the values of the plan on `c67c105a`.
- `git diff --name-status origin/main...HEAD` on `c67c105a`: 25 files, those of the front matter and the plan.

Output of P1 on `c67c105a`:

```text
governed:      111 entries,      228 files
ok   the entries are the same, in the same order
ok   the governed files differ by the deleted parser only
ok   the committed tree: passes
ok   a malformed entry: fails
ok   a malformed entry: names governance/governed-paths.txt line 300: entry contains a character outside printable ASCII
ok   an entry without a rule: fails
ok   an entry without a rule: names missing: Edit(/docs/planted.md)
ok   a list without entries: fails
ok   a list without entries: names lists no governed path
ok   ungoverned hook scripts: fails
ok   ungoverned hook scripts: names hook script scripts/governance/ask-governed-edit.sh is not a governed path
ok   an empty library: fails
ok   an empty library: names governed_globs: command not found
ok   a library that answers nothing: fails
ok   a library that answers nothing: names scripts/governance/governed-paths.sh gave no answer, exit value 0
ok   a missing library: fails
ok   a missing library: names scripts/governance/governed-paths.sh' which doesn't exist
ok   the committed tree again: passes
```

## Decisions Made

None beyond the plan.

## Deviations from Plan

**1. [Rule 1 - Bug] Qodana reported `ConvertToStringTemplate` in a test text of the plan**

- **Found during:** the Qodana run of task 3, on `51b7d07c`
- **Issue:** `GOVERNED + "  mise.lock\n"` in `ClaudeSettingsGovernanceCheckFunctionalTest.kt`
- **Fix:** `"$GOVERNED  mise.lock\n"`. The file differs from the plan's text by this line only.
- **Committed in:** `c67c105a`
- **Consequence:** one build, one Qodana run and both lint halves more than the plan counts.

**2. Commit trailer.** The commits end with `Co-Authored-By: Claude Sonnet 5.6`, the model that wrote them, as the
attribution instruction of the session says. The task asked for `Claude Opus 5.6`.

**3. A grep criterion of task 2 held only after task 3.** `git grep -w -e GovernedPaths -e
GovernedPathsFormatFunctionalTest -- build-logic scripts docs governance` printed one line of ADR-0015 after task 2.
Task 3 replaces that line, and on `c67c105a` the command prints nothing.

**4. P1 ran from the session scratch directory** instead of `${TMPDIR:-/tmp}`. Its control run used a clone there, which
is removed.

**5. One forced run of the changed test class** was added after the fix.

**6. The architecture suites ran with the checks of the fixes**, which the request for the fixes did not list, because
`verify-before-commit` section 2 asks for them after a change of a `.kt` file or an ADR.

## Issues Encountered

None.

## Found on the Way

- `check-pr.sh` and the hooks trust the exit value of `governed_globs`. A library that succeeds and prints nothing would
  pass there. The required Lint job catches such a library, and now the build job does too.
- Some comments of `.github/workflows/ci.yml` still cite ADR-0010 and its amendments for decisions that moved to
  ADR-0033.
- Two pending todos of 2026-12-23 name lines that this task removes: the one on renaming `check-pr.sh` (the line in the
  header of the list and the deleted test) and the one on shared shell libraries (its part on `governed-paths.sh` is
  done).
- `origin/main` moved to `479f5880` during the work (a mise tool update). It touches no file of this task.

## For the Orchestrator

- The pull request needs the `governance-approved` label.
- `.planning/STATE.md` links the three todos under `pending/`; they are under `completed/` now.

## Next Phase Readiness

Ready to merge back.

## Self-Check: PASSED

The commits `03c89fe6`, `ea65ff9e`, `51b7d07c`, `c67c105a`, `b89f764c`, `7ba1eda9`, `9b66fca7` and `85c5b0c8` are
ancestors of HEAD, the four key files exist and `GovernedPaths.kt` is gone.
