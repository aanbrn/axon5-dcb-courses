---
phase: quick-261226-ise
plan: 01
subsystem: tooling
tags: [gsd, upstream, quick-task, validation]

requires: []
provides:
  - "The pull request open-gsd/gsd-core#7675 with the key workflow.quick_validate and the flag --skip-validate"
  - "UP-0036 with the confirmed contract, the reviews and the published text"
  - "contribute-to-gsd-core refreshed against next of 2026-12-26, with jq in the container run"
affects: [work-plan unit UG7]

actuals:
  tokens: 30671 # chars/4 over the realized diffs of both repositories (122687 characters)
  tasks: 3
  commits: 6
plan_head_before: d74c9232a2d0bdfa88d83a604d185e5beba228d4
plan_head_after: 35274e1e450c5d595280a5ba0e1304733a10d3bb

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .claude/skills/contribute-to-gsd-core/SKILL.md
    - docs/upstream/0036-gsd-quick-validate-default.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "--skip-validate inside a task text counts as the flag, like every other flag of the two commands (author, 2026-12-26)"
  - "The author approved the diff, the contract, the title and the body on 2026-12-26, before the push"

patterns-established: []

requirements-completed: [UPS-01, UPS-03]

coverage:
  - id: D1
    description: "With the key, both init commands answer as with --validate; --skip-validate removes only what the key adds; a resume ignores the key"
    requirement: UPS-03
    verification:
      - kind: integration
        ref: "gsd-core tests/section-manifest-init-facts.test.cjs, tests/quick-validate-init-lines.process.test.cjs"
        status: pass
      - kind: other
        ref: "three real runs of /gsd-quick and /gsd-quick-batch in Claude Code"
        status: pass
    human_judgment: false
  - id: D2
    description: "config-set takes only true and false for the key, whose default is false"
    requirement: UPS-03
    verification:
      - kind: integration
        ref: "gsd-core tests/config.test.cjs"
        status: pass
    human_judgment: false
  - id: D3
    description: "Lint, changeset, documentation and the full suite pass on the reviewed commits"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "npm run lint:ci; changeset lint and documentation lint; full suite in node:24 with 84,601 passed and 0 failed"
        status: pass
    human_judgment: false
  - id: D4
    description: "The pull request is published with the approved text, and UP-0036 and the work plan record it"
    requirement: UPS-01
    verification:
      - kind: other
        ref: "gh pr view 7675, compared with the approved body; ./gradlew checkUpstreamRecords"
        status: pass
    human_judgment: false

duration: one day
completed: 2026-12-26
status: complete
---

# Quick task 261226-ise: validate quick tasks by default in GSD

**GSD has a pull request, open-gsd/gsd-core#7675, that lets a project turn the validation of its quick tasks on with one
key.**

## What was done

- **The change in gsd-core.** Five commits on `next` at `c8727bc0c7`: `99cf9c0816` the tests, `c232139e43` the key, the
  flag and the workflows, `1dfd266dee` the documentation, `e43f6c99b4` the number of the pull request in the
  changeset, and `eef17fa968` the test that both workflows take their modes from init. `quickRunModes` in `src/init.cts`
  alone decides the modes of a run.
- **The skill of the target.** `contribute-to-gsd-core` was read again against the newest `next` and the latest reviews.
  Its container run now installs `jq`.
- **The records.** UP-0036 holds the contract, every review finding with its answer and the published text. The work plan
  marks unit UG7 as done and waits for the maintainer.

## Deviations from the plan

- **It goes further than the plan.** The plan ended before the reviews, the approval and the push. They were done in the
  same task: four review rounds, the author's approval and the publication. So the truth "Nothing was pushed, commented
  or edited on GitHub" held until the approval and no longer holds.
- **The numbers moved.** The branch was rebased onto four new commits of `next`, and the reviews added tests. 47 cases in
  seven files fail without the change, where the plan counted 32 in four.
- **One test came after the publication.** Codex had asked for it in the first two rounds, and the finding was left
  unanswered. The author approved the commit and the new body before the push.
- **The branch was rebased after the publication.** `next` had changed a generated table that the branch changes too. The
  author approved the push and the new numbers in the body. The same happened again on 2026-12-27, after #7727 had changed
  the guard test and the generated manifest of the commands.
- **One part of the suite ran twice.** `tests/stall-leftovers.test.cjs` is unstable under load, on the base as well.
  UP-0036 has the measurement.

## What is left

The review of the maintainer. The check `Reviewed or maintainer` of the pull request fails until then.
