---
created: 2026-12-23T07:59:08.035Z
title: Drop the fixed UP-0024 defect as a reason in add-project-skill
area: tooling
severity: minor
files:
  - .claude/skills/add-project-skill/SKILL.md:15
  - docs/upstream/0024-gsd-skill-description-folded-scalar.md:609-624
completed: 2027-01-01
status: completed
---

## Problem

Step 3 of `.claude/skills/add-project-skill/SKILL.md:15` says to write the description as one plain line "because the
GSD generator mangles a folded one (UP-0024)". UP-0024 is `fixed-upstream`: the fix is in GSD 1.25.0, which
`governance/gsd-version` pins, and the record says at `:621-624` that this step's reason no longer holds.

## Solution

End state: the step gives no fixed defect as a live reason. Either drop the one-line requirement, or keep it with a
reason that holds today, or say that the defect is fixed; it matches `docs/upstream/0024-*.md`. Proof:
`mise x -- scripts/lint.sh` passes. Change no `description`, so `.claude/CLAUDE.md` needs no regeneration. Size S.

## Outcome

Closed in quick task 270101-fvu on 2027-01-01.

- The one-line step is dropped from `add-project-skill`, and the later steps moved up.
- With GSD 1.25.0 `generate-claude-md` wrote the same `.claude/CLAUDE.md`, byte for byte, for a folded, literal, wrapped
  and quoted description, and no other reader needs one line.
- UP-0024 made the claim in two places, not one, and both sentences are gone.
- No description changed.
