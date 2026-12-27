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

Blocker: the README of feature-sliced/skills has said MIT since 2026-03-07, but the repository has no `LICENSE` file
(repository root and skill directory, never present; pull request #1 promised one, checked 2026-12-21), so no
copyright holder exists to record in `REUSE.toml` and `NOTICE`, and MIT requires the copyright notice with every copy.
The files cannot be vendored into this MIT/REUSE repository until the maintainers add the file. Asked on 2026-12-21 in
https://github.com/feature-sliced/skills/issues/22 (root `LICENSE`, and a copy inside `feature-sliced-design/`,
because installing the skill copies only that directory). The maintainers answered with pull request #23 of that
repository, which adds the MIT text as `LICENSE.md` in both places. It is open (checked 2026-12-27). Comes back when it
merges.

Related: the open frontend state-management choice (todo of 2026-11-27); the skill's TanStack Query and Redux guidance
must not decide it by default.

## Solution

- Done 2026-12-21: the licence question is feature-sliced/skills#22. Once pull request #23 has merged, take the
  copyright line of its `LICENSE.md` into `REUSE.toml` and `NOTICE`. Until then, at most a local, uncommitted
  `npx skills add feature-sliced/skills`.
- Before adoption, read each skill in full and check it against the project decisions: the Steiger configuration, the
  FSD layout, the frontend stack choices and the still-open state-management decision; record a caveat or reject the
  skill where it conflicts.
- Pin the source commit, add REUSE headers with the upstream license and path, add a docs/tooling.md note, and wire
  the skills into GSD `agent_skills` for the frontend agents only.
