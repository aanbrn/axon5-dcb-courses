---
created: 2026-12-20T12:00:00.000Z
title: Name catalog keys and pin files instead of versions in map documents
area: planning
severity: minor
files:
  - .planning/codebase/STACK.md:63
  - .planning/codebase/STACK.md:71
  - .planning/codebase/STACK.md:80
  - .planning/codebase/STACK.md:85-93
  - .planning/codebase/STACK.md:113-125
  - .planning/codebase/STACK.md:143
  - .planning/codebase/STACK.md:166
  - .planning/codebase/INTEGRATIONS.md:15
  - .planning/codebase/INTEGRATIONS.md:80
  - .planning/codebase/TESTING.md:12
  - .planning/codebase/TESTING.md:18
  - .planning/codebase/TESTING.md:22
  - .claude/skills/codebase-map-citations/SKILL.md
---

## Problem

Versions are copied into the codebase map, which agents read as current and two of whose documents feed the generated
`.claude/CLAUDE.md`. The owners are `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`,
`governance/gsd-version` and the action pins of the workflows. The drifted copies were fixed by quick task 261220-b9r,
which also replaced the versions of `INTEGRATIONS.md` lines 12, 122-125 and 186-191; the rest drift with the next
update. This breaks question 2 of ADR-0029. ADR-0029 audit T-35. Remaining copies:

- `.planning/codebase/STACK.md` throughout, for example `:63` Spring Boot, `:71` and `:74` Axon, `:80` Jackson, `:85`
  JUnit, `:86` Kotest, `:89` Testcontainers, `:93` Konsist, `:113` Kover, `:116` CycloneDX, `:118` Foojay, `:121` the
  Axon plugin, `:123` Mermaid CLI, `:125` gradle-profiler, `:143` java-uuid-generator; `:166` copies the planned-tools
  list of `docs/tooling.md`;
- `.planning/codebase/INTEGRATIONS.md:15` (connector), `:80` (Ryuk tag);
- `.planning/codebase/TESTING.md:12`, `:18`, `:22`.

## Solution

Name the catalog key or pin file instead of each number, and cite the tooling page instead of copying its list. Record
"no version numbers in map documents" in the codebase-map skill (`codebase-map-citations`, renamed `write-codebase-map`
by its todo) so a regeneration keeps it. Then run `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`.

Verification: a grep for `[0-9]+\.[0-9]+\.[0-9]+` over `.planning/codebase/*.md` finds only ports, line numbers and
dated records; `mise x -- scripts/lint.sh` (claude-md step). Size M.
