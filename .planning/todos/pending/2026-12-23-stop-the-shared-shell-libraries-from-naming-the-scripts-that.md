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
