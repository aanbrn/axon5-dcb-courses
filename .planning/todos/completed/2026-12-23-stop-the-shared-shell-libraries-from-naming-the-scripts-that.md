---
created: 2026-12-23T07:59:08.035Z
title: Stop the shared shell libraries from naming the scripts that load them
area: tooling
severity: minor
files:
  - scripts/lib/claude-files.sh:3-8
  - scripts/lib/claude-md-sections.sh:3-6
  - scripts/governance/governed-paths.sh:3-4
  - scripts/governance/hook-common.sh:3
  - scripts/lib/markdown-links.awk:2-5
  - scripts/lint/harness.sh:3
completed: 2027-01-01
status: completed
---

## Problem

The header comments of shared shell files list the scripts that load them, so each new or renamed user means an edit of
the library, and the link points from the owner back to its users (question 3 of ADR-0029):

- `scripts/lib/claude-files.sh:4-6` names four checks under `scripts/lint/`.
- `scripts/lib/claude-md-sections.sh:5-6` names three checks and one hook.

The same shape was seen in `scripts/governance/governed-paths.sh:4` (the gate and two hooks),
`scripts/governance/hook-common.sh:3` (two hooks), `scripts/lib/markdown-links.awk:2-5` (the two link steps) and
`scripts/lint/harness.sh:3` (the lint tests).

## Solution

End state: each header states what the file holds and how to load it, not who reads it. A fact that a reader needs for
safety stays, such as the bash version and why, or that a change changes both checks, said without a list of names.
Proof: no header of these files names a script that sources it, and `mise x -- scripts/lint.sh` passes. Some of these
files are governed, so the pull request may need the label. Size S.

## Outcome

Closed in quick task 270101-fvr on 2027-01-01.

- No comment of a shared shell file names a script that loads it, and every header says what the file holds and how to
  load it. The commit of this change touches comments only.
- `scripts/governance/hook-common.sh` no longer existed. Quick task 261223-ksx had split it into `hook-protocol.sh`,
  `governed-hook.sh` and `hook-paths.sh`, whose headers still named the hooks, so the three were changed instead.
- `scripts/governance/governed-paths.sh` needed no change: its header has named no user since quick task 261229-qay.
- Comments below the headers of `claude-files.sh` and `harness.sh` named readers as well, and two of them had become
  incomplete. They state the fact now.
- What a reader needs for safety stayed: the bash version with its reason, that the Markdown reading never comes from
  the linted tree and that a change of it changes every check that loads it, and that each hook keeps a byte-equal copy
  of the fixed answer.
- A second commit renames three functions that were named after one of their two users (question 4 of ADR-0029):
  `claude_tracking_safe` of `claude-files.sh` to `printable_path`, and `claude_tracking_env` and
  `claude_tracking_commit` of `harness.sh` to `make_skills_env` and `stage_and_commit`.
