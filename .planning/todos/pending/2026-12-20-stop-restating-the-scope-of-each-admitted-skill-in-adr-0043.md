---
created: 2026-12-20T12:00:00.000Z
title: Stop restating the scope of each admitted skill in ADR-0043
area: docs
severity: minor
files:
  - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md:171-178
---

## Problem

The admitted-skills section of ADR-0043 restates the scope of each skill (`:171-172`, `:174-175`, `:177-178`), which the
`description` of each `SKILL.md` owns; three scope updates were needed on 2026-12-19 alone. This breaks question 2 of
ADR-0029. ADR-0029 audit T-14.

## Solution

Keep per skill only its name, the admission date and why no existing skill fits.

Verification: `./gradlew checkAdrs`; `mise x -- scripts/lint.sh`. Size S.
