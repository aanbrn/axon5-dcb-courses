---
created: 2026-12-26T12:00:00.000Z
title: Stop an interrupted write from failing the governed paths reader
area: ci
severity: minor
files:
  - scripts/governance/governed-paths.sh:55
  - scripts/governance/governed-hook.sh:21
  - scripts/governance/check-pr.sh:64
  - scripts/governance/test-ask-governed-merge.sh
completed: 2026-12-26
status: completed
---

## Problem

On 2026-12-26 `scripts/governance/test-ask-governed-merge.sh` failed once, in the case `doas in front of git asks`, with
`governed-paths.sh: line 55: printf: write error: Interrupted system call`. The same content passed in every later run.
`governed_globs` prints the list into the pipe of a command substitution, and a signal that arrives during the write
makes the `printf` of bash 3.2 fail. The function then reports that the list cannot be used. The hooks fail closed, so
nothing passes unasked, but the lint step can go red at random and the author can get a prompt that no governed path
causes.

## Solution

Find out which signal interrupts the write and reproduce the failure first, for example with a loop that signals the
shell while it reads the list. Then fix the cause in `governed-paths.sh`, for every caller at once, for example by
handing the list over in a variable instead of a pipe. A rerun of the test is no fix. Search the other governance
scripts for the same pattern.

Verification: the reproduction fails before the fix and passes after it; the shell tests of `scripts/governance`;
`mise x -- scripts/lint.sh`. Governed path: the pull request needs the label. Size S.

## Outcome

Closed in quick task 261226-c3e on 2026-12-26.

- The signal is the SIGCHLD of the subshell that bash starts for the process substitution of `tr`. Bash never waits for
  such a child, so it can end while `governed_globs` writes its result.
- `governed_globs` now reads `tr` through a command substitution, which bash waits for, and feeds its loop from a
  here-string. A `tr` that fails is an unusable file with a message of its own.
- `scripts/governance/test-governed-paths.sh` reproduces the failure with a `tr` function that ends late: the old
  function failed with `write error: Interrupted system call` under bash 3.2.
- The same race is gone from `scripts/doctor.sh` (three loops), `scripts/ci/dump-java-processes.sh`,
  `scripts/upstream/changed-dependencies.sh` and `scripts/adr/check-coming-from-aggregates.sh`.
- The other process substitutions of `scripts/doctor.sh` and `scripts/github-settings.sh` are safe: each is a file
  operand of a program inside a pipeline, so the child belongs to that program and not to the shell that writes.
