---
created: 2026-12-14T16:03:19.000Z
title: Make the codebase map follow ADR-0029
area: planning
severity: minor
files:
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONVENTIONS.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
---

## Problem

The full-read audit of quick task 261214-ssv found that `.planning/codebase/ARCHITECTURE.md:81` and `:170` restate the
type-restriction rule of ADR-0026 and `.planning/codebase/CONVENTIONS.md:379-381` restates the test-fixtures rule of
ADR-0010. These files are sources of the generated sections of `.claude/CLAUDE.md` and `/gsd-map-codebase` rewrites
them, so a hand edit does not last.

## Solution

Decide with the author how the codebase map cites an ADR instead of restating its rule, so that a regenerated map keeps
the citation (for example a mapper instruction, or accepting the map as a generated summary that names its owner).
Review the change with the review question of ADR-0029.

## A further copy (2026-12-16)

Quick task 261216-nei found the test-fixtures rule of ADR-0010 restated in `.planning/codebase/ARCHITECTURE.md` too, in
the bullet that starts "Test fixtures hold only test helpers (ADR-0010)." (line 261 on 2026-12-16). The copy in
`.planning/codebase/CONVENTIONS.md` named above is at lines 396-398 now. The Build Rules of `.claude/CLAUDE.md` cite
ADR-0010 and `checkTestFixtures` in one sentence, so this todo decides the side of the codebase map only.

## Outcome

2026-12-18, quick task 261217-key, from the author's decision of 2026-12-17: the codebase map is remapped at the start
of every phase with the option B mapper skill, and this pass converted the current map once by hand. The skill is the
project skill `codebase-map-citations`. It tells a `gsd-codebase-mapper` to start from the committed document, to keep
the lines that other artifacts point to and to cite the owner of a rule instead of restating it. It reaches the four
mapper prompts through `agent_skills.gsd-codebase-mapper` in `.planning/config.json` and
`governance/gsd-config-policy.json`, and it is admitted with the steps of `docs/tooling.md` (the `.gitignore`
exception, the `claude-tracking` allow-list in `scripts/doctor.sh` with its case in `scripts/test-doctor.sh`, ADR-0043,
AIDEV-02). ADR-0004 and ADR-0043 record the decision, and the `orchestrate-gsd` skill gains the paragraph that runs the
remap after a phase merges, on the next phase's branch, before `/gsd-discuss-phase`.

The rules that ADR-0026, ADR-0010, ADR-0024, ADR-0035, ADR-0038, ADR-0040, ADR-0042, ADR-0034, ADR-0011, ADR-0005,
ADR-0013, ADR-0041 and ADR-0043 own are now citations in `ARCHITECTURE.md`, `CONVENTIONS.md`, `STACK.md`,
`TESTING.md`, `STRUCTURE.md`, `INTEGRATIONS.md` and `CONCERNS.md`, and `.claude/CLAUDE.md` is regenerated from them.
The analysis stamps of the documents are unchanged, because the remap of the next phase sets them.

Kept on purpose: the composite-key rule (a plain `data class`, never a value class) and the command-contract shape,
because no ADR states them and the map is their owner; the ban on `!!` and the `proxyBeanMethods = false` rule, which
other artifacts point to; and the slice-file rule for a command and its rejection table, which ADR-0035 points to.
