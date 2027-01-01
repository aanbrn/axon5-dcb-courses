---
phase: quick-270101-le3
plan: 01
subsystem: docs
tags: [upstream, gsd-core, verify-gates]
requires: []
provides:
  - UP-0043 holds the draft of a bug report for open-gsd/gsd-core and the second search of 2027-01-01
affects: [.planning/todos/pending/2027-01-01-report-the-verify-gates-of-up-0043-to-gsd.md]
actuals:
  tokens: 2014
  tasks: 1
  commits: 3
plan_head_before: a63020a19da8dc5c7904fc4faa818faaeaf931bd
plan_head_after: 3523980d8b69922600e4561d0c5f59c3ca1a937e
tech-stack:
  added: []
  patterns: []
key-files:
  created: []
  modified:
    - docs/upstream/0043-gsd-recommended-verify-gates-pass-on-failure.md
key-decisions:
  - "The author approved the text after its reviews and decided that the issue offers no pull request"
requirements-completed: [UPS-03]
coverage:
  - id: D1
    description: "UP-0043 holds the title and the body of the report in the fields of the Bug Report form"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "open-gsd/gsd-core#8168 has the title and the text of the record, whose blob is 27ee651392b226e8f116ddae1ca2dbb9a90bebfa"
        status: pass
    human_judgment: true
    rationale: "Only the author confirms that the text is clear (ADR-0044); the author did so before the publication"
  - id: D2
    description: "The two gates of the draft give the output that it shows, in zsh 5.9, bash 3.2.57 and bash 5.3.20"
    verification:
      - kind: other
        ref: "the check script of 270101-le3-PLAN.md, section The check of the draft"
        status: pass
    human_judgment: false
  - id: D3
    description: "v1.25.0, v1.26.0 and next of gsd-core recommend both gates"
    verification:
      - kind: other
        ref: "the check script of 270101-le3-PLAN.md, section The check of the draft"
        status: pass
    human_judgment: false
  - id: D4
    description: "The record passes the record check, the formatting check and the lint, and no other file changed"
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain --no-watch-fs"
        status: pass
      - kind: other
        ref: "env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation"
        status: pass
      - kind: other
        ref: "git diff --exit-code --stat --merge-base origin/main with .planning and the record excluded"
        status: pass
    human_judgment: false
duration: 7min
completed: 2027-01-01
status: complete
---

# Quick Task 270101-le3: The Report of the Verify Gates Summary

**The two verify gates that follow the guidance of GSD and pass when their files are missing are reported as
open-gsd/gsd-core#8168, and UP-0043 holds the published text.**

## Performance

- **Duration:** about 7 min
- **Started:** 2027-01-01T08:48:59Z
- **Completed:** 2027-01-01T08:56:00Z
- **Tasks:** 1 of 1
- **Files modified:** 1

## Accomplishments

- The draft stands in the section `Upstream issue draft` of UP-0043, with its title and the fields of the form.
- Prior reports holds the second search of the day and the reason for an issue of its own.
- The steps of the record name bash 5.3.20, and Root cause names 1.26.0 and the newer commit of `next`.

## Task Commits

1. **Task 1: Put the draft of the report and the search of the day into UP-0043** - `5dd8cc48` (docs)
2. **Orchestrator: the reviewed text and its publication** - `683ac5b1` (docs)
3. **Orchestrator: the last search by its queries** - `3523980d` (docs)

This summary is not committed. The quick workflow leaves the planning documents to the orchestrator.

## Verification

Each of the first four commands ran twice: on the staged content on top of `a63020a1`, and again on `5dd8cc48`. The
results were the same.

| Command                                                                                                | Result                                                   | Commit     |
| ------------------------------------------------------------------------------------------------------ | -------------------------------------------------------- | ---------- |
| `test "$(git hash-object <record>)" = 71ae0ac7d151e99e4b4971151d406844a4283633`                        | exit 0                                                   | `5dd8cc48` |
| The check script of the plan, run with `bash -euo pipefail -c`                                         | exit 0; zsh 5.9, bash 3.2.57, bash 5.3.20; 3 versions ok | `5dd8cc48` |
| `git diff --exit-code --stat --merge-base origin/main -- . ':(exclude).planning' ':(exclude)<record>'` | exit 0, no output                                        | `5dd8cc48` |
| `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain --no-watch-fs`                 | `BUILD SUCCESSFUL`                                       | `5dd8cc48` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation`                           | 19 steps passed, 0 failed, 0 skipped, 0 partial          | `5dd8cc48` |
| Extra: count of the heading `Good — explicit guard` in `planner-antipatterns.md`, read with `gh api`   | 1 in `v1.25.0`, `v1.26.0` and `next`                     | not a file |

The lint left out the step `shell-tests-and-isolation`, because no script changes. No Qodana run and no architecture
suite: no Kotlin source, Gradle script, ADR, shell script or catalogue page changes.

A reading of the draft against the table of claims of the plan found no analysis, no design of a fix and no offer of a
pull request. The table has no row for the values of the fields `Runtime`, `Operating System`, `Shell` and
`Installation Method`.

## Deviations from Plan

- The plan runs `scripts/lint.sh` without an option. It ran with `--skip shell-tests-and-isolation`, as the orchestrator
  directed.

No auto-fixed issue. The patch applied as it stands.

## Issues Encountered

None. Two messages come from files that this task does not touch: the record check reports that the workaround of UP-0026
can be removed, and the Renovate validator warns that RE2 is not usable.

## Reviews of the draft

The orchestrator ran the fact pass (Opus), Codex and two reader passes (both) on the draft of `5dd8cc48`, changed the draft
once, showed it whole to the author, who had no remarks, and ran all four again on the changed text. In the second round
both fact passes found no false or misleading statement, Codex in the changed passages only, and the text was published as
it was.

Accepted in the first round:

- **Title and opening.** They called both gates recommended, while the guidance recommends only the comparison of the
  second one (Codex, the Opus reader). The title now says "gates that follow the guidance".
- **How much it matters.** The sentence that no real plan is known to be hit moved into the first paragraph (Opus reader).
- **Where the zero comes from.** The text says that `grep` fails and `wc` still counts 0 lines (both readers).
- **Both files.** The first gate passes only when both files are missing (Codex).
- **Workaround.** It names `exit 1`, because a test of the file alone changes nothing (Codex), and says that each gate needs
  a line for its own files (Opus).
- **#1479.** The text says what the fallback did (Opus).
- **#7868.** It says what may belong there, and the sentence about our search is gone (all four).
- **Impact.** The explaining sentence is cut (Opus reader).
- **Heading of the record.** It follows the new title (Codex).

Declined:

- **Name #7276** (Opus, optional): it is about a gate that can never pass, the opposite defect.
- **Rename the file of the record** (Opus): "on failure" is wider than "on a missing file" and still true, and plans link the
  name.
- **Ask for default shell options in the steps** (Codex): a new shell has them, and Root cause names `set -e`.
- **Cut "What did you expect?" and the frequency** (readers, second round): the form requires both fields.
- **Explain "the same", #1479 and the use of `plan-structure` earlier** (readers, second round): the text answers each a few
  lines further on. The same holds for how two empty values reach the comparison, which the commands show, and for the step
  from "only the comparison" to the line of our own.
- **Cut the sentences on #1479 and on the result of the guard** (Opus reader, second round): the first says why the example
  that fixed #1479 is not enough, and the second that the guard helps in both gates.
- **Say what "there" is in Additional context** (Codex reader, second round): it is #7868, the subject of the sentence
  before.

## Decisions of the author

1. The text has no remarks left and is published.
2. The issue offers no pull request.

## Next Phase Readiness

- The record waits for the triage of the maintainer, as the Waits table of the work plan says.

## Self-Check: PASSED

- The record had the blob `71ae0ac7d151e99e4b4971151d406844a4283633` at `5dd8cc48`. The reviews and the publication changed
  it afterwards, and it is `27ee651392b226e8f116ddae1ca2dbb9a90bebfa` at `3523980d`.
- Commit `5dd8cc48` is an ancestor of `HEAD`.
