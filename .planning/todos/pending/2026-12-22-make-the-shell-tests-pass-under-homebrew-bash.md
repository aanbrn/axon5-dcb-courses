---
created: 2026-12-22T12:50:24.288Z
title: Make the shell tests pass under Homebrew bash
area: tooling
severity: minor
files:
  - scripts/test-lint.sh
  - scripts/lint.sh
---

## Problem

On 2026-12-22 two executors (quick tasks 261222-njy and 261222-n01) ran their verify files with a plain `zsh <file>`.
That zsh read the startup files and put `/opt/homebrew/bin/bash` 5.3.20 first on `PATH`, and the test harness takes
`command -v bash`. The unchanged base `scripts/test-lint.sh` then gave 532 passed and 2 failed, both with
`Segmentation fault: 11`, and the `shell-tests-and-isolation` step of `scripts/lint.sh` failed with it. With `zsh -f`,
where `PATH` resolves `/bin/bash` 3.2, the same runs passed 534/0. Anyone whose `PATH` puts Homebrew bash first meets this, and the
plans of 261222-nt3 and 261222-n01 carry the workaround note "run verify files with `zsh -f`".

## Solution

Done when the cause is found (which case or which bash 5.3 feature crashes, and whether it is a bash defect or a script
that relies on undefined behaviour), and the scripts and their tests pass under both macOS `/bin/bash` 3.2 and Homebrew
bash 5.x, or the scripts pin the interpreter they need, with a test that runs the shell tests under the other bash. A
bash defect gets an upstream record under ADR-0013.
