---
phase: quick-261226-c3e
plan: 01
subsystem: infra
tags: [bash, sigchld, process-substitution, governance, doctor]
requires: []
provides:
  - "governed_globs reads governance/governed-paths.txt with no child of its shell left when it writes"
  - "scripts/governance/test-governed-paths.sh, which forces a tr that ends late and a tr that fails"
  - "No loop of a non-test script reads from a process substitution"
affects: [governance hooks, pull request gate, doctor]
actuals:
  tokens: 3480
  tasks: 3
  commits: 3
plan_head_before: 7c9dfae18e1dfcd7ef88526197a9418ec8bb0962
plan_head_after: 2dc6f44dab4c465168d8a8618327d39fbdbc9e4b
tech-stack:
  added: []
  patterns:
    - "A shell that writes with a builtin reads a child through a command substitution or a pipeline, not a process substitution"
key-files:
  created:
    - scripts/governance/test-governed-paths.sh
    - .planning/todos/completed/2026-12-26-stop-an-interrupted-write-from-failing-the-governed-paths-re.md
  modified:
    - scripts/governance/governed-paths.sh
    - scripts/doctor.sh
    - scripts/ci/dump-java-processes.sh
    - scripts/upstream/changed-dependencies.sh
    - scripts/adr/check-coming-from-aggregates.sh
key-decisions:
  - "scripts/doctor.sh inlines the installed capability directory, so the file keeps its 1089 lines"
requirements-completed: [AIDEV-06, AIDEV-08, CICD-08]
coverage:
  - id: D1
    description: "governed_globs survives a tr that ends late and treats a failing tr as an unusable file"
    requirement: "CICD-08"
    verification:
      - kind: other
        ref: "scripts/governance/test-governed-paths.sh under bash 3.2.57 and 5.3.20"
        status: pass
      - kind: other
        ref: "scripts/governance/test-check-pr.sh, unchanged"
        status: pass
    human_judgment: false
  - id: D2
    description: "The same race is gone from four other scripts, with their behavior unchanged"
    requirement: "AIDEV-06"
    verification:
      - kind: other
        ref: "git grep -nE '< <\\(' -- 'scripts/*.sh' exits 1"
        status: pass
      - kind: other
        ref: "test-doctor.sh, test-dump-java-processes.sh, test-changed-dependencies.sh, test-check-coming-from-aggregates.sh"
        status: pass
    human_judgment: false
  - id: D3
    description: "The todo of the interrupted write is closed with its outcome"
    verification:
      - kind: other
        ref: "the todo check of Task 3 (absent in pending, status: completed in completed)"
        status: pass
    human_judgment: false
duration: 19min
completed: 2026-12-26
status: complete
---

# Quick task 261226-c3e: reap the tr child of the governed paths reader

**`governed_globs` now reads `tr` through a command substitution, so no child of its shell can interrupt the write of
the list, and four other scripts no longer read through a process substitution in the same way.**

## Performance

- **Duration:** 19 min
- **Started:** 2026-12-26T02:03:08Z
- **Completed:** 2026-12-26T02:21:17Z
- **Tasks:** 3 of 3
- **Files modified:** 7

## Accomplishments

- `governed_globs` waits for `tr` before it writes, and a failing `tr` is reported as
  `governance: governed paths file cannot be read: <file>` with nothing on standard output.
- The new test reproduces the failure of the todo on the old function and passes on the new one.
- `doctor.sh`, `dump-java-processes.sh`, `changed-dependencies.sh` and `check-coming-from-aggregates.sh` have the same
  race removed, with no test edited.

## Task Commits

1. **Task 1: reap the child of governed_globs** - `d456232c` (fix)
2. **Task 2: the four other scripts** - `344f683e` (fix)
3. **Task 3: close the todo** - `2dc6f44d` (docs)

Task 1 is the tracer. Its feedback gate ran in interactive `end-of-phase` mode with an automated verify only: the verify
ran again, passed, and no checkpoint was raised.

## The new test on the old function

Old `governed-paths.sh` of `7c9dfae1`, new test. The absolute repository path in the first line is shortened.

`bash scripts/governance/test-governed-paths.sh` (bash 3.2.57), exit 1:

```text
FAIL - a tr that ends late does not cut the list short (exit 1, output differs, standard error: <repo>/scripts/governance/governed-paths.sh: line 55: printf: write error: Interrupted system call)
FAIL - a tr that fails after a part of the list makes the file unusable (exit 0, output differs, standard error: )
0 passed, 2 failed
```

`PATH="/opt/homebrew/bin:$PATH" bash scripts/governance/test-governed-paths.sh` (bash 5.3.20), exit 1:

```text
ok   - a tr that ends late does not cut the list short
FAIL - a tr that fails after a part of the list makes the file unusable (exit 0, output differs, standard error: )
1 passed, 1 failed
```

## Process substitutions of the non-test scripts

Line numbers are those of `7c9dfae1`.

| Script and place                                      | State | Why                                                                |
| ----------------------------------------------------- | ----- | ------------------------------------------------------------------ |
| `governance/governed-paths.sh:49`, `tr`               | fixed | Command substitution and here-string; bash waits for `tr`          |
| `doctor.sh:598`, `find` of the capability copy        | fixed | Pipeline into the loop; bash waits for every member                |
| `doctor.sh:615`, `jq` of the hook points              | fixed | Read into `points`, loop fed from a here-string                    |
| `doctor.sh:855`, `jq` of the plugin install records   | fixed | Read into `installs`, loop fed from a here-string                  |
| `ci/dump-java-processes.sh:116`, `find`               | fixed | Pipeline into the loop                                             |
| `upstream/changed-dependencies.sh:394`, `git ls-tree` | fixed | Read into `record_paths`, loop fed from a here-string              |
| `adr/check-coming-from-aggregates.sh:95`, two `diff`  | fixed | The two parts are compared as strings by `same_or_changed`         |
| `adr/check-coming-from-aggregates.sh:96`, two `diff`  | fixed | The same                                                           |
| `doctor.sh:463`, two operands of `awk`                | safe  | `awk` is a pipeline member, so the children belong to it           |
| `doctor.sh:473`, two operands of `comm`               | safe  | The same, with `comm`                                              |
| `doctor.sh:474`, operand of `grep -f`                 | safe  | The same, with `grep`                                              |
| `github-settings.sh:239-240`, two operands of `diff`  | safe  | The same, with `diff`                                              |

For the safe rows: a probe during execution printed the ancestors of a substitution given to a program inside a
pipeline, under bash 3.2.57 and 5.3.20. Both times the chain ended at the program and not at the shell that writes
afterwards. A program that bash starts ignores SIGCHLD by default.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] One more local removed from `doctor.sh`**

- **Found during:** Task 2
- **Issue:** the three changes of `doctor.sh` as described add one line to the file, and the plan keeps it at 1089 lines
  because pending todos cite later lines.
- **Fix:** besides `differs` and `relative`, the `installed_dir` local is gone too. Its path stands in the `cmp` call,
  which was its only use.
- **Verification:** `wc -l` gives 1089, `test-doctor.sh` passes 443 of 443.
- **Committed in:** `344f683e`

### Other

**2. Commit trailer.** The dispatch notes asked for `Co-Authored-By: Claude Opus 5.6`. The three commits carry
`Co-Authored-By: Claude Sonnet 5.6`, the model that did the work and that the attribution guidance of the session names.

**Total deviations:** 1 auto-fixed (blocking), 1 trailer difference. **Impact:** none on behavior.

## Known limits

- No case forces a failing `find` in the capability comparison of `doctor.sh` (T-c3e-05). The mitigation rests on
  `pipefail`. The existing cases cover a differing copy and a missing file.
- The four scripts of Task 2 have no case that forces the race, as the plan decided.

## Verification

Task 1, on the content committed as `d456232c`, run before the commit and again after it:

- `bash scripts/governance/test-governed-paths.sh`: 2 passed, 0 failed.
- `PATH="/opt/homebrew/bin:$PATH" bash scripts/governance/test-governed-paths.sh`: 2 passed, 0 failed.
- `printf '%s\n' scripts/governance/test-*.sh | xargs -P 6 -n 1 mise x -- bash`: exit 0, all 10 scripts, 0 failed.
- `mise x -- shellcheck` and `mise x -- shfmt -d` on both files: exit 0.

Task 2, on the content committed as `344f683e`:

- The four test scripts with `xargs -P 4`: exit 0; `test-doctor.sh` 443, `test-check-coming-from-aggregates.sh` 72,
  `test-changed-dependencies.sh` 70, `test-dump-java-processes.sh` 37 passed, 0 failed.
- `git grep -nE '< <\(' -- 'scripts/*.sh'`: exit 1.
- `mise x -- shellcheck` and `mise x -- shfmt -d` on the four scripts: exit 0; `wc -l scripts/doctor.sh`: 1089.

Task 3, on the committed tree `2dc6f44d`:

- `mise x -- scripts/lint.sh --skip shell-tests-and-isolation`: exit 0, 17 steps passed.
- `mise x -- scripts/lint.sh shell-tests-and-isolation`: exit 0, 1 step passed.
- `mise x -- ./gradlew spotlessCheck checkClaudeGovernanceSettings --console=plain`: `BUILD SUCCESSFUL`.
- The todo check of the plan: exit 0.
- Qodana: not run, because no Kotlin or Gradle file changed.

## Left to the orchestrator

- `.planning/STATE.md` still lists the todo as pending; `.planning/ROADMAP.md` and `.planning/REQUIREMENTS.md` were not
  touched.
- This SUMMARY is not committed.
- The governed paths that changed need the `governance-approved` label on the pull request.

## User Setup Required

None - no external service configuration required.

## Self-Check: PASSED

The created files exist, and `d456232c`, `344f683e` and `2dc6f44d` are ancestors of HEAD.
