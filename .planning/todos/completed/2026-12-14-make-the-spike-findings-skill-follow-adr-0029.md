---
created: 2026-12-14T15:40:54.706Z
title: Make the spike-findings skill follow ADR-0029
area: tooling
severity: minor
files:
  - .claude/skills/spike-findings-axon5-dcb-courses/SKILL.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
  - .claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md
  - .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md
  - .claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md
  - .claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md
---

## Problem

The audit of quick task 261214-ssv found that the `references/` of
`.claude/skills/spike-findings-axon5-dcb-courses/SKILL.md` state, as rules for the builder, decisions that ADRs own,
which breaks rule 2 of ADR-0029 (one owner, no copy). The reading covered the heading list and rules of the four
references, not every line:

- `references/decision-capture-and-retries.md` lines 40-47 and 62-66 restate the retry placement, the 5.4.2 warning and
  the own `ConflictRetryingCommandBus`, which ADR-0024 (amendment of 2026-12-05) and ADR-0027 own. Lines 8-10 restate
  the decorator choice of ADR-0006.
- `references/kotlin-ids-tags-serialization.md` lines 73-84 restate the tag resolver, entity-ID and sealed-result
  decisions of ADR-0007, and line 84 the `proxyBeanMethods` rule of `.planning/codebase/CONVENTIONS.md` lines 258-259.
- `references/container-images.md` lines 52-60 restate the buildpack settings of ADR-0008.
- `references/axon-server-runtime.md` lines 45-59 restate what ADR-0005 and ADR-0011 own.

Rule 1 holds: every reference is the proven pattern of one spike area. Links in the reference files point to the owners
(for example line 43 to the upstream record), so rule 3 holds.

GSD's spike wrap-up generated this skill and may regenerate it, so an edit by hand can be overwritten. The fix has to
survive a regeneration or be made at its source.

## Solution

After ADR-0029 merges, in its own change: decide with the author whether the skill stays a snapshot of the spike (a
record, with a date, that is not read as current rules) or points to the ADRs for every rule that has an owner. Check
first how a GSD wrap-up regenerates the files, and place the change where it survives. Review the change with the review
question of ADR-0029.

## Full-read audit findings (2026-12-14)

The full read of ADR-0006 found that the creation-slice rule (a creation slice that needs a 'does not exist yet'
guarantee sources its own criteria) is written as binding both in `references/decision-capture-and-retries.md:67-69` and
in ADR-0006:66-68. Give it one owner (see the ADR-0006 todo).

## Owner of the creation-slice rule (2026-12-16)

The ADR-0006 todo is closed: quick task 261216-k8v moved the creation-slice rule into ADR-0026, bullet Creation slices,
and ADR-0006 now cites it. ADR-0026 is the owner that the finding above asks for (recorded by quick task 261216-l5e).

## Outcome

2026-12-17, quick task 261217-kez: the open question is answered with pointers. The requirements, the reference index
and the four references cite ADR-0005, ADR-0006, ADR-0007, ADR-0008, ADR-0011, ADR-0024, ADR-0025, ADR-0026 and
ADR-0042, the Removal criteria of UP-0026 and the rule on `!!` in `.planning/codebase/CONVENTIONS.md`, and keep the
observed facts, error messages, measurements and spike snippets word for word. Four stale copies became citations of
their current owners: the classic image store, the retry in Axon's own chain, the Jackson mix-ins and the `env_file`
token. The edits survive the spike-wrap-up workflow, which skips the processed spikes and rewrites a reference only when
a new spike joins its area. ADR-0029 review: one purpose, yes; no rule written only here, yes; links one way to the
owners, yes, with no cycle. The SUMMARY lists every citation.
