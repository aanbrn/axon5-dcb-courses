---
title: Documentation boundary between people and agents
date: 2026-12-19
context: /gsd-explore session on the kinds of text mixed in docs/tooling.md and other documents
---

# Documentation boundary between people and agents

## Why

`docs/tooling.md` (1159 lines) mixes reference (the tool inventory, what each check does), step-by-step procedures
(Reviews, Upstream pull request review, GSD updates, Knowledge reconciliation, the Renovate procedure in Notes) and
explanation of reasons, so it has several reasons to change (ADR-0029, rule 1). Most of its procedures are carried out
by an agent, not by a person, yet a page in `docs/` is only found by someone who knows to open it: on 2026-12-18 the
agent missed the documented Renovate rebase procedure. ADR-0004, ADR-0030 and the hand-written part of
`.claude/CLAUDE.md` show the same mix.

## Decision of the author

1. Contributors work through Claude Code. It is the only supported agent, because supporting several would make every
   procedure exist in several forms. Codex stays a reviewer that reads `AGENTS.md`.
2. Documentation for people (`README.md`, `docs/`, `.github/CONTRIBUTING.md`) holds:
   - the overview and the reasons (the README and the ADRs);
   - reference: which tools exist, where each is pinned, what each check does;
   - how-to pages only for what a person does: preparing the environment, signing in to services, approvals and
     labels, confirming that a text is clear;
   - how to start each agent process and what to expect from it.
3. Agent instructions, the step-by-step procedures, live in project skills. An ADR holds the decision, the skill holds
   the procedure that carries it out. The hand-written part of `.claude/CLAUDE.md` keeps the short rules every session
   needs; long procedures such as the Agent Git Workflow move to skills.
4. Checks stay plain scripts that do not depend on an agent (`scripts/lint.sh`, Gradle, Qodana); CI enforces the
   rules, so a hand-made pull request still cannot bypass them.
5. The order of moves keeps ADR-0029 free of cycles: first the ADR that owns this boundary, then the skills, which cite
   the ADRs and the reference pages, and last the removal of procedures from `docs/`, where each one leaves a line on
   how to start it that mentions the skill without linking it.
6. `.github/CONTRIBUTING.md` says it openly: issues and discussions are open to everyone, changes are prepared through
   Claude Code, and a hand-made pull request is taken as a proposal that the maintainer's agent completes.

## Out of scope

`.planning/STATE.md` and other GSD-managed files, generated sections, and records (`docs/upstream/`, planning
history).
