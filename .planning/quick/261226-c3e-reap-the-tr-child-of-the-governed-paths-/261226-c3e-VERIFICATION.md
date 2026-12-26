---
phase: quick-261226-c3e
verified: 2026-12-26T02:30:15Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".planning/quick/261226-c3e-reap-the-tr-child-of-the-governed-paths-/261226-c3e-PLAN.md"
  - ".planning/quick/261226-c3e-reap-the-tr-child-of-the-governed-paths-/261226-c3e-SUMMARY.md"
  - ".planning/todos/completed/2026-12-26-stop-an-interrupted-write-from-failing-the-governed-paths-re.md"
  - "scripts/adr/check-coming-from-aggregates.sh"
  - "scripts/ci/dump-java-processes.sh"
  - "scripts/doctor.sh"
  - "scripts/governance/governed-paths.sh"
  - "scripts/governance/test-governed-paths.sh"
  - "scripts/upstream/changed-dependencies.sh"
covered_digest: "v4:sha256:29478be28b02e09185789d41d6263bd94928cfa2cf02bcc226681183668b39ed"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261226-c3e Verification Report

**Task Goal:** Reading the governed paths list never fails because of a signal from the reader's own child process.

**Verified:** 2026-12-26T02:30:15Z, at HEAD 8e86dfb6

**Status:** passed

**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | `governed_globs` reaps its `tr` child before it writes, so under bash 3.2 a late child cannot interrupt the `printf` | VERIFIED | `governed-paths.sh` reads `tr` in a command substitution and loops over a here-string; no process substitution is left. The late-`tr` case passed 3 of 3 runs under `/bin/bash` 3.2.57 and 3 of 3 under bash 5.3.20. |
| 2 | A failing `tr` is an unusable file: nothing on standard output, `governance: governed paths file cannot be read: <file>` on standard error, a failing status | VERIFIED | The second case of the new test passes under both versions and fails on the old function. An unreadable file (mode 000) gave status 1, no output and the message, after bash's own `Permission denied` line. |
| 3 | Grammar, existing messages, exit statuses and the refusal of a NUL byte are unchanged | VERIFIED | Own differential run of the function of db6a7f22 against the new one: 1799 cases (every byte 0x00 to 0xFF in seven positions, plus empty, blank, CRLF, unterminated, trailing-blank, backslash and the real list), 0 differences in status, output and messages under bash 3.2 and bash 5. `test-check-pr.sh` is not in the diff and passes 165 of 165. |
| 4 | A shell test of `scripts/governance` reproduces the failure: it fails on the old code under bash 3.2 and passes on the new | VERIFIED | Run on copies in a temporary directory. Old: 0 passed, 2 failed, 3 of 3 runs, the first case with `printf: write error: Interrupted system call`. New: 2 passed, 0 failed, 3 of 3 runs. Old under bash 5: only the failing-`tr` case fails. |
| 5 | No non-test script writes to standard output while a child of a process substitution of the same shell can still end; the SUMMARY names the remaining ones and why they are safe | VERIFIED | `git grep -nE '< <\(' -- 'scripts/*.sh'` finds nothing (six at 7c9dfae1). The remaining ones are file operands at `doctor.sh:463`, `:473`, `:474` and `github-settings.sh:239-240`, each in a pipeline member. A `ps` probe under both versions showed that the child's parent is the program in the pipeline form and the shell itself without a pipeline. No process substitution in `lefthook.yml`, `.github`, `.claude/hooks` or `compose`. The SUMMARY table lists each one. |
| 6 | The todo is completed | VERIFIED | It lies in `.planning/todos/completed/` with `status: completed`, `completed: 2026-12-26` and an Outcome section; it is gone from `pending`. |

**Score:** 6/6 truths verified (0 present, behavior-unverified)

### Required Artifacts

`verify.artifacts`: 3 of 3 passed.

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `scripts/governance/governed-paths.sh` | Reader with a reaped child | VERIFIED | Substantive and sourced by the gate and the hooks |
| `scripts/governance/test-governed-paths.sh` | Reproduction and failing-`tr` case | VERIFIED | Executable, tracked, matched by the `scripts/*/test-*.sh` pattern of `scripts/lint/shell-tests-and-isolation.sh` |
| `.planning/todos/completed/2026-12-26-stop-an-interrupted-write-...md` | Closed todo | VERIFIED | Present |

### Key Link Verification

`verify.key-links`: 3 of 3 verified, each also read in the source.

| From | To | Via | Status |
| ---- | -- | --- | ------ |
| `test-governed-paths.sh` | `governed-paths.sh` | sources the library and calls `governed_globs` | WIRED |
| `governed-hook.sh:21` | `governed_globs` | a failure becomes `ask_author` with the message | WIRED |
| `check-pr.sh:64` | `governed_globs` | `load_globs` exits 1 on a failure | WIRED |

Data-flow trace (level 4): not applicable, no artifact renders dynamic data. No probes are declared.

### Behavioral Spot-Checks

The worktree has no tracked difference to HEAD, and `git diff 2dc6f44d HEAD` is empty, so the lint and Gradle gates that
ran at 2dc6f44d cover the present content. They were not repeated. The shell tests were run again, six at once:

| Test | Result |
| ---- | ------ |
| `scripts/test-doctor.sh` | 443 passed, 0 failed |
| `scripts/governance/test-governed-paths.sh` | 2 passed |
| `scripts/governance/test-check-pr.sh` | 165 passed |
| `scripts/governance/test-ask-governed-merge.sh` | 170 passed |
| `scripts/governance/test-ask-governed-edit.sh` | 64 passed |
| `scripts/governance/test-deny-claude-md-managed-edit.sh` | 67 passed |
| `scripts/governance/test-hook-protocol.sh` | 45 passed |
| `scripts/governance/test-shell-lexer.sh` | 39 passed |
| `scripts/governance/test-check-pr-title.sh` | 29 passed |
| `scripts/governance/test-list-pr-files.sh` | 25 passed |
| `scripts/governance/test-check-branch-name.sh` | 12 passed |
| `scripts/adr/test-check-coming-from-aggregates.sh` | 72 passed |
| `scripts/upstream/test-changed-dependencies.sh` | 70 passed |
| `scripts/ci/test-dump-java-processes.sh` | 37 passed |

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| AIDEV-06 (CI governance check) | SATISFIED | The gate reads the list through the fixed function; `test-check-pr.sh` passes unchanged |
| AIDEV-08 (ask rules for governance files) | SATISFIED | The hooks read the list through the same function; their tests pass |
| CICD-08 (scripts linted locally and in CI) | SATISFIED | Lint passed at 2dc6f44d per the SUMMARY, on content identical to HEAD |

### Review Questions of ADR-0029 (whole artifacts)

| Artifact | 1 purpose | 2 one owner | 3 links one way | 4 name | Notes |
| -------- | --------- | ----------- | --------------- | ------ | ----- |
| `governed-paths.sh` | yes | yes (the grammar shared with `GovernedPaths` is the recorded WR-04 pair) | no, older | yes | The header names its users; pending todo 2026-12-23 covers it |
| `test-governed-paths.sh` | yes | yes | no, minor | yes | See the first row of the next table |
| `doctor.sh` | no, older | yes for the changed lines | yes for the changed lines | older | Pending todo 2026-12-20 covers the several concerns |
| `dump-java-processes.sh` | yes | yes | no, older | yes | The header names the `ci.yml` job that runs it; no pending todo names it |
| `changed-dependencies.sh` | yes | no, older | yes | yes | It is a second front-matter reader of the upstream records; pending todo 2026-12-20 on `checkUpstreamRecords` covers it |
| `check-coming-from-aggregates.sh` | yes | yes | yes | yes | `same_or_changed` states its one job |
| completed todo | yes | record | record | yes | The Outcome matches the code |

`doctor.sh` was read in its changed regions only; its older findings are left to its pending todos. The other
artifacts were read in full.

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO` or new shellcheck directive in the added lines. No blocker and no warning.

| File | Line | Finding | Severity | Impact |
| ---- | ---- | ------- | -------- | ------ |
| `scripts/governance/test-governed-paths.sh` | 3-4 | "The cases of the grammar are in test-check-pr.sh" only mentions another artifact, which question 3 of ADR-0029 counts as a finding. The plan asked for this sentence. | Info | None on behavior; drop the sentence, or keep it by decision |
| `scripts/governance/test-governed-paths.sh` | 53-54 | The regression case guards only under bash 3.2. The CI jobs run on `ubuntu-latest` with bash 5, where it cannot fail; the comment says so. | Info | A return of the race is caught by a local macOS run only; the failing-`tr` case still guards in CI |
| `scripts/ci/dump-java-processes.sh` | 5-7 | The header points back to the `ci.yml` job that runs the script, a "no" to question 3 of ADR-0029. Not from this task. | Info | None on behavior; no pending todo names it yet |
| `scripts/upstream/changed-dependencies.sh` | 359 | `\|\| true` covers a failing `git ls-tree` as well as an empty `grep`, so a failed read looks like "no upstream records". Older behavior, kept on purpose by the plan. | Info | Advisory report only |

### Human Verification Required

None.

### Gaps Summary

No gaps. All four parts of the task goal hold in the code. The `governance-approved` label of the pull request and the
pending-todo line in `.planning/STATE.md` are steps of the orchestrator, not gaps of this task.

---

_Verified: 2026-12-26T02:30:15Z_

_Verifier: Claude (gsd-verifier)_
