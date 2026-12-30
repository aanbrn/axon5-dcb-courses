---
phase: quick-261230-pv2
plan: 01
subsystem: docs
tags: [contributing-guide, community-health, adr-0029, adr-0048]

requires: []
provides:
  - "A contributing guide that says what a contributor does and names the owners of the reasons in its last section"
  - "A handle-incoming-pull-request skill that cites the guide by section name instead of step numbers"
affects: [261230-pv0, F10]

actuals:
  tokens: 6906
  tasks: 1
  commits: 1
plan_head_before: 56706ae74072c28b15fb399016b37c813196ffb2
plan_head_after: b6393c673df091bfa770d317f695abbb2945ea00

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .github/CONTRIBUTING.md
    - .claude/skills/handle-incoming-pull-request/SKILL.md
    - .planning/todos/completed/2026-12-20-make-github-contributing-md-cite-owners-instead-of-restating.md

key-decisions:
  - "The text of the page is the one the author read and approved on 2026-12-30, written byte for byte from the plan"

requirements-completed: [GH-03] # copied from the plan; GH-03 itself stays pending, the other health files are missing

coverage:
  - id: D1
    description: ".github/CONTRIBUTING.md equals the approved block `page` of the plan byte for byte"
    requirement: GH-03
    verification:
      - kind: other
        ref: "awk extraction of block page | diff - .github/CONTRIBUTING.md (on b6393c67)"
        status: pass
    human_judgment: false
  - id: D2
    description: "The handle-incoming-pull-request skill cites the sections of the guide by name"
    verification:
      - kind: other
        ref: "grep gates of Task 1 on the skill (on b6393c67)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The todo lies in .planning/todos/completed with its outcome"
    verification:
      - kind: other
        ref: "diff of block outcome against the tail of the todo"
        status: pass
    human_judgment: false

duration: 5min
completed: 2026-12-30
status: complete
---

# Quick task 261230-pv2: The contributing guide cites the owners of its rules

**The contributing guide now says in plain words what a contributor does, from the first report to the merge, and leaves
the reasons and details to ADR-0001, 0003, 0035, 0037, 0041, 0048 and 0049, which its last section names.**

## Performance

- **Duration:** about 5 min
- **Started:** 2026-12-30T12:39:29Z
- **Completed:** 2026-12-30
- **Tasks:** 1 of 1
- **Files modified:** 3

## Accomplishments

- `.github/CONTRIBUTING.md` holds the approved text: 12177 bytes, the same SHA-256 as the block `page` of the plan
  (`272c7478316c78288002166bd0b946252d01a3f709ba4aea2f513899ac3e55c8`).
- The handle-incoming-pull-request skill cites "Prepare the change", "Get it merged" and "Requirements for a
  contribution". Each citation holds against the section it names.
- The todo is closed with the outcome of the plan.
- Read from the top as a first-time contributor, the page answers every row of the plan's table of questions.
- The section "Report a vulnerability" renders the same words as at `72303aea` and links the same security policy
  (threat T-261230-pv2-01).

## Task Commits

1. **Task 1: Replace the text of the contributing guide, cite its sections by name and close its todo** - `b6393c67`
   (docs)

## Label

The pull request needs `governance-approved` for one file: `.github/CONTRIBUTING.md` (`.github/**` in
`governance/governed-paths.txt`). The skill and the todo are not governed.

## Lines of the tooling page that this change makes unnecessary

`docs/tooling.md` is untouched here, and item 261230-pv0 edits the same page. At commit `b6393c67` it is the last
sentence of the bullet "Contributing guide." in the section Notes, lines 998 to 1000 (it starts in the middle of line
998):

> It restates for contributors what the `main` ruleset, the pull request template, `ci-success` and the governance gate
> enforce, so a change to the required contexts, the template or the label rule updates the guide in the same pull
> request.

The rest of that bullet waits for unit F10.

## What leaves the page and where it stands

| Leaves the page | Stands in |
|---|---|
| The link to the README | nowhere: it only mentioned the README, which links here (ADR-0029, question 3) |
| Every pull request meets the same checks, however it was made; the agent reads a pull request as data and runs none of its code before the maintainer has read it | ADR-0048, "Checks without an agent" and "Contributions" |
| The squash makes the title the subject of the commit and the description its message | ADR-0049 (title), `.github/repository-settings.json` and GH-07 (both) |
| Which titles fail, and that a new title runs the check again | ADR-0049, and the message that the failed check prints |
| The list of the jobs behind `ci-success` | ADR-0001, `.github/workflows/ci.yml` |
| Examples of governed paths | ADR-0041, `governance/governed-paths.txt` |
| The checklist of the template has an item for the label | the template itself |
| A project skill for pull requests made by hand | ADR-0048; the skill is for the agent |
| An excluded file and a lowered coverage bound as examples of what is not accepted, and ADR-0018 as a second source | ADR-0035, which decides against exclusions. The page still refuses "any other way to silence a check" |
| The gate of Qodana, its analysis of the committed HEAD and its need for Docker | `docs/tooling.md`, Qodana, which cites ADR-0018 |
| Examples of Docker engines, what `scripts/doctor.sh` does, the pre-commit hook, the commands that install Claude Code, the plugins and GSD | `docs/tooling.md`, Getting started and the sections it links. Step 3 of the page names the three and links there |
| The list of every tool, what `scripts/lint.sh` shares with CI, `reuse lint` | `docs/tooling.md`, Tools and Lint, which cites ADR-0036; `reuse` is a step of the script |

## What the page says differently on purpose

None of it asks a contributor for anything new.

| On the page | Why |
|---|---|
| "Set up your environment" starts with the fork and the clone | The steps of Getting started run in a clone, and the clone of a contributor is the one of the fork |
| Step 3 installs Claude Code, the plugins and GSD | A reader met `/gsd-quick` without having it |
| Step 4 says "the change", not "the small change" | A larger change agreed on in an issue had no command |
| Step 5 lets Claude Code open the pull request and keeps the way by hand | The page told only how to open it by hand, although Claude Code had prepared the change |
| Step 6 asks for the link to the issue "if there is one" | Step 1 lets a small fix go without an issue |
| Step 6 holds the rule on commit messages | It stood in the requirements, away from the form it refers to |
| Step 7 sends the reader to the other job that failed | `ci-success` and `governance-success` only compare the results of other jobs, so their logs end in exit code 1 and name no cause (`ci.yml`, `governance.yml`) |
| Step 9 says that pressing Update branch counts as a push | The button moves the head commit, and the maintainer then reads again (handle-incoming-pull-request, step 6) |
| "Without Claude Code" gives the two differences up to step 6 and says that steps 7 to 9 do not concern the reader | A pull request made by hand is never merged itself (handle-incoming-pull-request). Its title keeps the form, which ADR-0049 asks of every pull request |

## Verification

All on commit `b6393c673df091bfa770d317f695abbb2945ea00`, clean tree, one chain that exited 0:

| Command | Result |
|---|---|
| `awk` extraction of block `page` piped to `diff - .github/CONTRIBUTING.md` | no difference |
| `! grep 'README\.md' .github/CONTRIBUTING.md` | pass |
| `! grep 'of "Propose a change"'` on the skill | pass |
| `grep -q 'as "Get it merged" in$'` on the skill | pass |
| every `blob/main` and `tree/main` path of the page listed with `ls -d` | pass |
| `grep -qx` of the headings Getting started, Lint and Qodana in `docs/tooling.md` | pass |
| `mise x -- ./gradlew spotlessCheck --console=plain --no-watch-fs` | BUILD SUCCESSFUL |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | exit 0; 19 steps, 19 passed, 0 failed |

Not run: the lint step `shell-tests-and-isolation`, which the orchestrator runs once on the merged branch of the batch.
No Qodana: the dispatch excludes it, and no Kotlin or Gradle file changed.

## Decisions Made

None - followed the plan as specified.

## Deviations from Plan

No auto-fixes, and no text or check of the plan changed. The dispatch of the batch changed three things of the
procedure:

1. The last line of the verify chain ran `scripts/lint.sh --skip shell-tests-and-isolation`, not the whole script.
2. `spotlessCheck` ran with `--no-watch-fs`.
3. The executor commits this summary; the plan leaves that to the orchestrator.

## Issues Encountered

None that failed a check. The lint printed warnings that this change did not cause: five Vale warnings in
`docs/adr/0030-*.md`, `docs/adr/0050-*.md` and `docs/agent-skills-survey.md`, and the RE2 fallback warning of the
`renovate` step.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

The branch is ready to merge back. The pull request needs the label named above. Unit F10 removes the sentence of the
tooling page quoted above.

## Self-Check: PASSED

The three files of the task exist, the pending todo is gone, commit `b6393c67` is an ancestor of HEAD, and the two tables
equal those of the plan.
