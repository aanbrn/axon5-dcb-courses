---
phase: quick-261226-c7m
plan: 01
subsystem: tooling
tags: [project-skill, upstream, gsd-core, adr]

requires:
  - phase: quick-261225-umz
    provides: the skill contribute-to-axoniq and the rule of ADR-0030 that a project skill comes first
provides:
  - the project skill contribute-to-gsd-core with its registration
  - ADR-0030 decisions on the precedence of the target's rules and on the refresh of a project skill
  - the refresh procedure in step 1 of the pull request steps of upstream-contribution
  - the first refresh note of contribute-to-axoniq and the updated work plan
affects: [UG2, UG6, UG7, U4]

actuals:
  tokens: 8658
  tasks: 2
  commits: 2
plan_head_before: 9b25bc5a523679421763d7d88c3d1de60dc7258c
plan_head_after: 5c8990ab85fd61ab2a47e561fb6a83191cad8652

tech-stack:
  added: []
  patterns: [a project skill names the upstream commit and the review day of its last refresh]

key-files:
  created:
    - .claude/skills/contribute-to-gsd-core/SKILL.md
  modified:
    - .claude/skills/upstream-contribution/SKILL.md
    - .claude/skills/contribute-to-axoniq/SKILL.md
    - .claude/CLAUDE.md
    - .gitignore
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - governance/unmapped-skills.txt
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "In an upstream repository the rules of that project apply, and only the approval gate stands above them (author, 2026-12-26; ADR-0030)"
  - "The skill of an upstream project is refreshed before every new pull request to it (author, 2026-12-26; ADR-0030)"

requirements-completed: [AIDEV-03, UPS-03]

coverage:
  - id: D1
    description: "contribute-to-gsd-core is tracked, admitted in ADR-0043, listed as unmapped and in the regenerated CLAUDE.md"
    requirement: AIDEV-03
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh (18 steps passed on 5c8990ab)"
        status: pass
    human_judgment: false
  - id: D2
    description: "Every quote of both project skills stands behind its link and every cited section exists in the target"
    verification:
      - kind: other
        ref: "task 1 verify block: 24 quotes, 12 sections, exit 0"
        status: pass
    human_judgment: false
  - id: D3
    description: "Every command block of the skill runs as written"
    verification:
      - kind: e2e
        ref: "blocks run in a probe worktree at f1a446b1f; npm test in node:24: 81027 tests, 80561 pass, 0 fail"
        status: pass
    human_judgment: false
  - id: D4
    description: "ADR-0030 holds both decisions, upstream-contribution holds the refresh steps, the notes and the work plan follow"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "task 2 verify block and ./gradlew checkAdrs spotlessCheck architectureTest"
        status: pass
    human_judgment: false
  - id: D5
    description: "The wording of the new skill and of the two decisions reads clearly and says what the author decided"
    verification: []
    human_judgment: true
    rationale: "The author alone confirms that a text is clear (ADR-0044) and that it states the decision"

duration: 34min
completed: 2026-12-26
status: complete
---

# Quick task 261226-c7m: the work on gsd-core has its own project skill

**The skill `contribute-to-gsd-core` names the five gates, the rules of the target, the checks and the repeated review
remarks, and ADR-0030 now says that the target's rules apply upstream and that a project skill is refreshed before every
new pull request.**

## Performance

- **Duration:** 34 min
- **Started:** 2026-12-26T03:07:19Z
- **Completed:** 2026-12-26T03:41Z
- **Tasks:** 2 of 2
- **Files modified:** 9

## Task commits

1. **Task 1: create and register contribute-to-gsd-core** - `dd8ab39d` (docs)
2. **Task 2: precedence, refresh, first notes, work plan** - `5c8990ab` (docs)

## The command blocks of the skill

Run on 2026-12-26 at `f1a446b1f`, Node.js v24.20.0, in one shell, in a worktree of a `cp -c -R` copy of the clone.

| Block | Verdict |
|---|---|
| Setup | `npm ci` exit 0, fetch exit 0, `HEAD` = `origin/next` = `BASE` = f1a446b1f |
| One test file | 35 pass, 0 fail. With `MAX_RELEASE_MAP_FIELD_LENGTH` set to 3: 35 pass without the build, 28 pass and 7 fail with it |
| Lint | `npm run lint:ci` exit 0 after 107 s, on the branch with the first `chore(#9999): probe` commit |
| Changeset and documentation, no changeset | `fail_missing_fragment`, exit 1; docs lint `ok_no_triggering_fragments` |
| Changeset present | `ok_fragment_present`, exit 0 |
| `pr: 0` | `fail_invalid_fragment`, exit 1 |
| Type `Added` without documentation | `fail_docs_missing`, exit 1 |
| Type `Added` with documentation | `ok_docs_updated`, exit 0 |
| `npm run regen:derived` | before: `lint:generated-sync` exit 1, "docs/FEATURES.md is stale"; regen exit 0 after 26 s, rewrote the file; after: exit 0 |
| Open pull request (7127) | `{"closes":[7037],"mergeable":"MERGEABLE"}` |
| Full test suite | exit 0, 03:07:32Z to 03:39:55Z (32 min 23 s): 81027 tests, 80561 pass, 0 fail, 465 skipped, 1 todo, no `not ok` line |

The sentence about the lagging `next` of a fork (the changeset lint passed on a branch without a changeset) was not
reproduced: the copy's `origin` is the upstream itself. It rests on the planning evidence.

## Quote and section checks

24 quotes of both project skills matched the body and the URL of their review or comment; 12 cited sections exist at
f1a446b1f; the two quoted lines of `CONTRIBUTING.md` and the `APPROVAL_LABELS` of the auto-close workflow match. Both
noted commits are on their branches (`behind_by` 0).

## The clone at the end

`/Users/afanasyev/.cache/gsd-7297/repo`: `HEAD` f1a446b1f, status clean, one worktree. No file in it is newer than the
start of the suite, and its `node_modules` predates this task. The probe copy and its worktree are removed, no `node:24`
container is left, and the suite run stays in `/Users/afanasyev/.cache/gsd-261226-c7m-suite`.

## Review questions of ADR-0029

Checked against the written files; the table of the plan holds.

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name |
|---|---|---|---|---|
| `contribute-to-gsd-core` | yes | yes: names the rules, copies none; precedence and publication cited | yes: only ADR-0043 and the unmapped list name it | yes |
| `contribute-to-axoniq` | yes | yes | yes | yes |
| `upstream-contribution` | yes | yes, see the note below | yes | yes |
| ADR-0030 | yes | yes | yes | yes |
| ADR-0043 | yes | yes | yes | yes |
| `governance/unmapped-skills.txt` | yes | yes | yes | yes |

Note for a reviewer: the new bullet in "Start here" of `upstream-contribution` repeats half a sentence of the ADR ("the
rules of that project win") next to its citation, while the bullet above it says the skill restates no decision. The text
is the plan's and was not changed.

## Verification

| Command | Result | Commit |
|---|---|---|
| Task 1 verify block | exit 0, 10 lint steps passed; run before the task 1 commit and again on the last commit | dd8ab39d content, 5c8990ab |
| `mise x -- scripts/lint.sh` | 18 steps, 18 passed, 0 failed, 0 skipped; 461 s | 5c8990ab |
| `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL (tasks up to date; the run before the commit took them from the build cache) | 5c8990ab |
| Task 2 verify block without its two `mise` commands | exit 0 | 5c8990ab |

No Qodana run: no Kotlin or Gradle file changed.

## Decisions Made

None beyond the author decisions A1 to A3 of the plan.

## Deviations from Plan

**Texts:** none. All 17 fenced texts of the plan stand in their files, and the skill body is byte-identical to its block.

**Process:**

1. The verify chain of task 2 ran in two parts on the same commit: its two `mise` commands while the suite still ran,
   the rest after the suite ended.
2. Besides the probes of the plan, the changeset block was run with `pr: 0` and with type `Added`. A first attempt at
   "without documentation" was void, because `git commit -am` had carried the docs change of the regen probe into the
   branch; the pair was run again after taking it out.
3. The "Open pull request" block, as the plan orders, is a `gh pr view`, which reads through GraphQL (an HTTP POST),
   while the task notes allow GET requests only. It is a read-only query on a public repository.

**Total deviations:** 0 auto-fixed.

## Issues Encountered

None. The sentence of ADR-0030 on "eleven commits" holds for 2026-11-26 to 2026-12-25 (UTC); counting 2026-11-25 as well
gives 14.

## Known Stubs

None.

## Next Phase Readiness

UG7 can start. The pull request of this branch touches `governance/unmapped-skills.txt`, so it needs the
`governance-approved` label.

## Self-Check: PASSED

The skill and this file exist, and `dd8ab39d` and `5c8990ab` are ancestors of `HEAD`.
