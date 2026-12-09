---
created: 2026-12-09T02:04:08.696Z
title: Adopt the Feature-Sliced Design skill and the frontend agent skills
area: tooling
severity: minor
files:
  - .claude/skills/
  - docs/tooling.md
  - .planning/config.json
---

## Problem

The frontend is organised by Feature-Sliced Design and enforced by Steiger (project constraint), and agents working on
it would benefit from the official FSD skill: `feature-sliced-design` in
[feature-sliced/skills](https://github.com/feature-sliced/skills) (FSD v2.1, pages-first bias, layer and import rules,
placement of code and assets, cross-imports and the `@x` pattern, Vite and React Router integration, auth and
TanStack Query or Redux placement, references and evals). The frontend batch of the JetBrains/skills catalog belongs
with it: `react-best-practices`, `vite`, `vitest`, `pnpm` and `playwright`, each taken from its licensed upstream
repository rather than from the unlicensed catalog snapshot.

Blocker: feature-sliced/skills has no license file at all (repository root and skill directory, checked 2026-12-09),
so its files cannot be vendored into this MIT/REUSE repository.

Related: the open frontend state-management choice (todo of 2026-11-27); the skill's TanStack Query and Redux guidance
must not decide it by default.

## Solution

- Ask the maintainers of feature-sliced/skills about a license early, through the ADR-0013 upstream steps (search for
  an existing question first, a short question issue, the author's approval before posting), so the answer is there
  when the frontend phase starts. Until then, at most a local, uncommitted `npx skills add feature-sliced/skills`.
- Before adoption, read each skill in full and check it against the project decisions: the Steiger configuration, the
  FSD layout, the frontend stack choices and the still-open state-management decision; record a caveat or reject the
  skill where it conflicts.
- Pin the source commit, add REUSE headers with the upstream license and path, add a docs/tooling.md note, and wire
  the skills into GSD `agent_skills` for the frontend agents only.
