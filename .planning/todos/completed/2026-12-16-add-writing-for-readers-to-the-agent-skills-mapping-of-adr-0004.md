---
created: 2026-12-16T09:30:00.000Z
title: Add writing-for-readers to the agent_skills mapping of ADR-0004
area: docs
severity: minor
files:
  - docs/adr/0004-gsd-configuration.md
  - .planning/config.json
  - .planning/quick/261216-k8y-make-adr-0014-follow-adr-0029-todo-planning-todos-pending-20/261216-k8y-SUMMARY.md
---

## Problem

Quick task 261216-k8y found that `.planning/config.json` maps the `writing-for-readers` skill to `gsd-executor` and
`gsd-doc-writer` since quick batch 261212-hgf (commit aaa1287b), while the `agent_skills` mapping list in ADR-0004 lacks
that addition. ADR-0014 called the skill unmapped; that statement left with the move to ADR-0043.

## Solution

Bring the mapping list of ADR-0004 in line with `.planning/config.json` with a dated update note, or, if the mapping is
better owned by the config file alone, replace the list with a citation of it. Apply the review question of ADR-0029.

## Outcome

2026-12-17, quick task 261217-kf6: the `agent_skills` decision of ADR-0004 now names `writing-for-readers` for
`gsd-executor` and `gsd-doc-writer`, with a reason per agent, the author's addition of 2026-12-12 in the dated prose and
a dated update note in More Information. The list stays in the record and is not replaced by a citation of
`.planning/config.json`: each row gives the reason an agent gets its skills, which the JSON file cannot hold, and
ADR-0004 puts a key's decision and reason in its own record. `.planning/config.json` and
`governance/gsd-config-policy.json` did not change. The ADR-0029 review question found no "no" for the changed decision.
