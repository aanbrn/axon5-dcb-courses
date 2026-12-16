---
created: 2026-11-30T15:58:05.653Z
title: Check the spike-wrap-up output path when adopting the skills plugin
area: tooling
severity: minor
files:
  - .claude/gsd-core/workflows/spike-wrap-up.md:6
  - .claude/gsd-core/workflows/spike-wrap-up.md:81
  - docs/adr/0014-claude-code-skills-and-mcp-servers.md
  - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
  - .claude/skills/
---

## Problem

AIDEV-02 (phase 8) and ADR-0043 put the project's own skills into a repository-local plugin outside `.claude/`. Three
skills live in `.claude/skills/` as narrow ADR-0014 and ADR-0043 exceptions until then: the GSD-generated spike-findings
skill, the vendored dynamic-consistency-boundaries skill and, since 2026-11-30, verify-touched-modules (quick task
261130-vcj). GSD cannot write the spike-findings skill anywhere else: `/gsd-spike-wrap-up` hard-codes
`./.claude/skills/spike-findings-<project>/` (spike-wrap-up.md lines 6, 31, 81, 201 and 274), and GSD config has no key
for that path. Loading is not the problem: `agent_skills` already loads plugin-provided skills (open-gsd/gsd-core#1243).
On 2026-11-30 no upstream issue asked for a configurable output path (searched spike-findings, spike wrap-up,
`.claude/skills`, skills plugin).

## Solution

When phase 8 implements AIDEV-02, move verify-touched-modules and the vendored skill into the plugin and update
`agent_skills`, ADR-0014 and ADR-0043. For spike-findings, check whether a later GSD release lets spike-wrap-up write
into the plugin; if not and the plugin move needs it, propose a configurable output location upstream (ADR-0030
process: search first, issue with the concrete case, draft reviewed before posting), or keep the spike-findings
exception with that reason recorded.
