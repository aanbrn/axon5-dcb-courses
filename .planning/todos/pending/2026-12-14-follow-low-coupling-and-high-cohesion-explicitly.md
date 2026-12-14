---
created: 2026-12-14T17:48:59+0700
title: Follow low coupling and high cohesion explicitly in every repository artifact
area: tooling
severity: major
files:
  - docs/adr/
  - .claude/CLAUDE.md
  - .claude/skills/
  - docs/tooling.md
---

## Problem

The project follows low coupling and high cohesion in its code (one narrow decision model per slice, ADR-0026; slices
import no cross-cutting package, `SliceArchitectureTest`), but no rule states the principle for the other artifacts:
skills, documentation, ADRs, templates, scripts and planning procedures. On 2026-12-14 the author found that the skill
`writing-for-readers` violates it:

- low cohesion: the skill held the writing discipline, the upstream process rules and the order of the review runs,
  three reasons to change;
- high coupling: it linked to `upstream-contribution`, `docs/tooling.md`, ADR-0013 and two templates, which link back to
  it, and it held copies of their rules that drift from the owners.

Quick batch 261214-nzq removed its navigation links, and the pending todo "Keep only the skill's own rules in
writing-for-readers" removes the copied rules. The author decided on 2026-12-14 that the project follows the principle
explicitly from now on, so the same problem is caught when an artifact is created, not by a clean-up afterwards.

## Solution

- An ADR owns the principle for every repository artifact. Candidate rules:
  - one purpose and one reason to change per artifact, stated in one sentence (a skill's description, an ADR's title, a
    document's purpose);
  - one owner per rule: a rule is written once, in its owner, and never copied; another artifact that needs it depends
    on the owner;
  - dependencies point one way, from the artifact that uses a rule to its owner, never back, and form no cycle;
  - reason citations (records, decisions, dates) justify a rule and are not dependencies.
- A short line in the Working Rules of `.claude/CLAUDE.md` (outside the generated markers) points to the ADR.
- Decide which part a check can enforce (for example, links between skills or a cycle between documents) and which
  stays a review question; add the question to the reviews of new skills and documents.
- Audit the existing skills, ADRs, templates and `docs/tooling.md` against the rule and file a todo per violation; the
  writing-for-readers clean-up is the first case.
- Related: the architecture track of the pending todo "Survey agent skills with an architecture track and A/B trials"
  looks for skills that raise the agent's design thinking, low coupling and high cohesion included.
