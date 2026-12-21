---
created: 2026-12-20T12:00:00.000Z
title: Drop the copied spike sources from the spike-findings skill
area: tooling
severity: minor
files:
  - .claude/skills/spike-findings-axon5-dcb-courses/SKILL.md:26
  - .claude/skills/spike-findings-axon5-dcb-courses/SKILL.md:41
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/
  - .planning/spikes/
completed: 2026-12-21
status: completed
---

## Problem

All 47 files under `.claude/skills/spike-findings-axon5-dcb-courses/sources/` are byte-identical copies of the tracked
spike record in `.planning/spikes/` (for example
`.planning/spikes/002-kotlin-tags-jackson-typeid/src/main/kotlin/spike/KotlinTagResolver.kt` equals the file of the same
name under `sources/002-.../`), and the skill names both homes: `SKILL.md:26` "Spike code lives in `.planning/spikes/`"
and `:41` "Original spike source files are preserved in `sources/`". This breaks question 2 of ADR-0029. ADR-0029 audit
T-09.

## Solution

The author decided on 2026-12-20: keep `.planning/spikes/` and drop the skill's `sources/` copy. First check that no GSD
workflow regenerates `sources/` (read `.claude/gsd-core/workflows/spike-wrap-up.md`, which writes the skill); if one
does, stop and report instead of deleting. Then delete `sources/`, point `SKILL.md:41` to `.planning/spikes/`, and
adjust the `.gitignore` exception if it lists `sources/`. Related, not a duplicate: the pending todo "Check the
spike-wrap-up output path when adopting the skills plugin" handles where GSD writes the skill.

Verification: `mise x -- scripts/lint.sh` (link-cycles, REUSE); `scripts/test-doctor.sh`. Size S.

## Outcome

Done in quick task 261221-htn (2026-12-21). The check of the stop condition ran first and the condition does not fire. In
GSD 1.25.0 the gather step of `spike-wrap-up.md` filters out the spikes of the Processed Spikes list, which names
001-005, the only spike directories, and the copy step runs only for the other spikes. No other installed GSD file
writes spike sources. All 47 copies equalled their tracked originals, byte for byte.

The copy directory is gone. The Source Files section of `SKILL.md` and the pointers of the four reference files name
`.planning/spikes/`, and the Source Files section tells a later wrap-up to copy nothing into the skill. The Renovate
glob, the typos pattern, the two KDoc passages and the survey note that named the copy were removed or updated.
`.gitignore` is unchanged, because its exception names the skill directory and no copy path. A wrap-up of a new spike
would copy that spike's sources into the skill again, and the Source Files section now tells it not to. The plan and the
summary are in `.planning/quick/261221-htn-drop-the-copied-spike-sources-from-the-spike-findings-skill/`.
