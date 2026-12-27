---
phase: quick-261226-ump
plan: 01
subsystem: tooling
tags: [gsd, upstream, claude-md, fingerprint]

requires: []
provides:
  - "Three local commits for open-gsd/gsd-core#7206: a fingerprint in the start marker of each managed CLAUDE.md section"
  - "UP-0034 with the contract, the gate of the publication and the draft of the pull request"
  - "contribute-to-gsd-core refreshed against next of 2026-12-27"
affects: [work-plan unit UG2]

actuals:
  tokens: 41660 # chars/4 over the realized diffs of both repositories (166639 characters)
  tasks: 3
  commits: 9 # six in this repository, three in the clone of gsd-core
plan_head_before: 7a458506
plan_head_after: de0c31b5

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .claude/skills/contribute-to-gsd-core/SKILL.md
    - docs/upstream/0034-gsd-claude-md-section-fingerprint.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "A section that differs from its fingerprint but holds exactly the text GSD would write now is not listed as edited; the author accepted this exception on 2026-12-26, and the comment on open-gsd/gsd-core#7206 asks the maintainer for it"

patterns-established: []

requirements-completed: [UPS-01, UPS-03]

coverage:
  - id: D1
    description: "--auto regenerates the sections whose text matches their fingerprint and keeps the edited ones byte for byte"
    requirement: UPS-03
    verification:
      - kind: integration
        ref: "gsd-core tests/claude-md.test.cjs: 27 of 98 fail without the change, none with it"
        status: pass
      - kind: other
        ref: "probe.cjs on the last commit against a build of its base: 240 combinations, 3 merges, 0 violations"
        status: pass
    human_judgment: false
  - id: D2
    description: "Lint, changeset, documentation and the full suite pass on the last commit"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "npm run lint:ci; changeset lint and documentation lint with a temporary number; full suite in node:24 with 84,587 passed and 0 failed"
        status: pass
    human_judgment: false
  - id: D3
    description: "UP-0034 holds the contract, the gate and the draft, and the work plan says what comes next"
    requirement: UPS-01
    verification:
      - kind: other
        ref: "./gradlew spotlessCheck checkUpstreamRecords"
        status: pass
    human_judgment: false
  - id: D4
    description: "The skill of the target is read again against the newest next and the latest reviews"
    requirement: UPS-01
    verification:
      - kind: other
        ref: "the verify commands of task 1; scripts/lint.sh --skip shell-tests-and-isolation"
        status: pass
    human_judgment: false

duration: one day
completed: 2026-12-27
status: complete
---

# Quick task 261226-ump: a fingerprint for each section that GSD writes into CLAUDE.md

**The change for open-gsd/gsd-core#7206 is reviewed: `--auto` can now tell a section that GSD wrote from one that a
person edited.** Nothing of it is on GitHub yet.

## What was done

- **The change in gsd-core.** Three local commits on `next` at `c8727bc0c710ec4b194f6dbf1151afdfded70921`: `5f289af785`
  the tests, `8027f8f883` the code, `b38f76dc7e` the documentation with the changeset. The branch
  `enhance/7206-section-fingerprint` is not in the fork.
- **The checks on the last commit.** `npm run lint:ci` passes, and the changeset and documentation lints pass with a
  temporary number. The probe found no violation in 240 combinations and three merges. The full suite in two halves ran
  84,942 tests: 84,587 passed, none failed, 354 were skipped and one is marked as todo.
- **The reviews.** A fresh agent, Codex, CodeRabbit and two reader passes. They found two ways to lose text between two
  sections, both fixed. UP-0034 lists the findings and their dispositions.
- **The records.** UP-0034 holds the contract with its exception, the published comment, the gate and the draft of the
  pull request. Unit UG2 of the work plan says what comes next.
- **The skill of the target.** `contribute-to-gsd-core` was read again against `next` at `c8727bc0c7` and the reviews up
  to 2026-12-27. The three reviews since the last reading added no rule.

## Deviations from the plan

- **The base is newer.** `next` had moved past fa024238b, so the branch was rebased as step 5 of task 2 says. The
  reviews then changed the commits, and the counts above belong to the last ones.
- **Task 1 came last.** It waited for pull request #344, as its precondition allows.
- **One more sentence of the skill changed.** The last part of `npm run lint:ci` reads the compiled library, so the
  command now starts with `npm run build:lib`, and the text says why.

## What is left

- The maintainer's answer on open-gsd/gsd-core#7206 about the exception. UP-0034 says what changes when it is declined.
- The author's approval, then the push, the pull request and its number in the changeset.
