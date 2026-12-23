---
phase: quick-261223-cbc
plan: 01
subsystem: tooling
tags: [bash, gsd, governance-hooks, doctor, ci, adr-0029]

requires:
  - phase: quick-261223-cbd
    provides: "The wait scripts split out of scripts/ci, in the base of this item"
  - phase: quick-261223-cbf
    provides: "scripts/governance/check-pr.sh after the branch-name split, in the base of this item"
provides:
  - "scripts/lib/gsd.sh, the GSD installation facts for the scripts, the hooks, the governance gate and the CI fetch step"
  - "scripts/lib/main-checkout.sh, main_checkout_root"
affects: [quick-batch-261223-cbb, work plan unit D4 item 4, E13]

actuals:
  tokens: 6500
  tasks: 3
  commits: 7

tech-stack:
  added: []
  patterns:
    - "A shared library keeps its constants readonly and clears their export attribute, so no child process gets them"
    - "A script that sources a library fails closed when the library is missing"

key-files:
  created:
    - scripts/lib/gsd.sh
    - scripts/lib/main-checkout.sh
    - .planning/todos/completed/2026-12-20-share-gsd-installation-facts-and-the-main-checkout-root-in-o.md
  modified:
    - scripts/lint/claude-md.sh
    - scripts/lint/test-claude-md.sh
    - scripts/doctor.sh
    - scripts/test-doctor.sh
    - .github/workflows/ci.yml
    - scripts/test-lint.sh
    - scripts/governance/check-pr.sh
    - scripts/governance/deny-claude-md-managed-edit.sh
    - scripts/governance/test-deny-claude-md-managed-edit.sh
    - scripts/governance/ask-governed-edit.sh
    - scripts/governance/test-ask-governed-edit.sh
    - docs/tooling.md

key-decisions:
  - "Two libraries, one purpose each: gsd.sh for the GSD installation facts, main-checkout.sh for the main checkout lookup"
  - "Doctor accepts only the pins that the claude-md step and the CI fetch step accept, so a two-line pin now fails it"
  - "A comment of a shared script names no script that sources it where that only points back to a user (ADR-0029)"

requirements-completed: [AIDEV-06, AIDEV-07, AIDEV-08, TOOL-03]

coverage:
  - id: D1
    description: "The GSD facts and the main checkout lookup are read from scripts/lib by the claude-md step, doctor, both hooks, the governance gate and the CI fetch step"
    requirement: "AIDEV-07"
    verification:
      - kind: integration
        ref: "scripts/lint/test-claude-md.sh, scripts/test-doctor.sh, scripts/test-lint.sh, scripts/governance/test-check-pr.sh"
        status: pass
      - kind: other
        ref: "git grep gates of plan Task 3"
        status: pass
    human_judgment: false
  - id: D2
    description: "A missing library makes each script fail closed: the step and doctor exit 1, the hooks ask"
    requirement: "AIDEV-08"
    verification:
      - kind: integration
        ref: "the missing-library cases of test-claude-md.sh, test-doctor.sh, test-ask-governed-edit.sh and test-deny-claude-md-managed-edit.sh"
        status: pass
    human_judgment: false
  - id: D3
    description: "The new Lint job fetch step runs on a clean runner"
    requirement: "AIDEV-07"
    verification:
      - kind: other
        ref: "the Lint job of the batch pull request"
        status: unknown
    human_judgment: false
  - id: D4
    description: "docs/tooling.md sends the reader to the commands that doctor and the claude-md step print"
    requirement: "TOOL-03"
    verification: []
    human_judgment: true
    rationale: "Whether the page reads well is confirmed by the author alone; the grep gates show only that the copies are gone"

duration: 175min
completed: 2026-12-23
status: complete
---

# Quick Task 261223-cbc: Share GSD installation facts and the main checkout root Summary

**The GSD pin, package, tools path and commands now come from `scripts/lib/gsd.sh`, and the main checkout's root from
`scripts/lib/main-checkout.sh`, in the claude-md step, doctor, both governance hooks, the governance gate and the Lint
job's GSD fetch step.**

## Performance

- **Duration:** about 2 h 55 min, most of it waiting for the shell tests and the gates
- **Started:** 2026-12-23T03:31:24Z
- **Completed:** 2026-12-23T06:28:00Z
- **Tasks:** 3 of 3
- **Commits:** 7, from `cbfc78c37de541126ab23df30111e40074465de3` to `3f551c0a0b8cf0ff09c4c64750dbe7e1ec378179`

commits: 7
plan_head_before: cbfc78c37de541126ab23df30111e40074465de3
plan_head_after: 3f551c0a0b8cf0ff09c4c64750dbe7e1ec378179

## Task Commits

1. **Task 1 (tracer): the claude-md step** - `7445d553`
2. **Task 2: doctor, the CI fetch step and the governance gate** - `f0cb3281`
3. **Task 3: the hooks** - `fe8d234f`; **docs/tooling.md** - `eee2127d`; **ADR-0029 review fixes** - `c61a35b9` and
   `3f551c0a`; **the closed todo** - `ad800628`

The tracer gate after Task 1 ran its verify block again and passed.

## Verification

Run with `/bin/bash` (3.2) for the shell tests.

| Test | Base | Final |
| ---- | ---- | ----- |
| `scripts/lint/test-claude-md.sh` | 119 | 124 |
| `scripts/test-doctor.sh` | 435 | 443 |
| `scripts/test-lint.sh` | 165 | 166 |
| `scripts/governance/test-check-pr.sh` | 165 | 165 |
| `scripts/governance/test-deny-claude-md-managed-edit.sh` | 64 | 66 |
| `scripts/governance/test-ask-governed-edit.sh` | 65 | 66 |

- Task 1, 2 and 3 verify blocks of the plan passed. The Task 3 block ran on `ad800628`: full `scripts/lint.sh` 18 of 18
  steps, `./gradlew spotlessCheck checkUpstreamRecords` successful, no uncommitted change under the item's paths.
- The mutated `GSD_PIN_FILE` fails three `test-check-pr.sh` cases, as intended.
- After the last commit, a one-line comment change in `scripts/doctor.sh`: `test-doctor.sh` 443 passed, shfmt clean,
  the `shellcheck` lint step passed. The full lint run was not repeated.
- A local probe with npm 11.19.0 showed that `npm pack` prints only the tarball name on standard output and runs no
  lifecycle script with `--ignore-scripts`.
- Qodana was not run: no Kotlin or Gradle file changed.

## ADR-0029 review

The four questions, over every touched artifact as a whole.

| Artifact | One purpose | Rules written once | Links point to owners | Name states the purpose |
| -------- | ----------- | ------------------ | --------------------- | ----------------------- |
| `scripts/lib/gsd.sh`, `scripts/lib/main-checkout.sh` | yes | yes | yes | yes |
| `scripts/lint/claude-md.sh`, `scripts/doctor.sh` | yes | yes, see the note | yes | yes |
| `scripts/governance/ask-governed-edit.sh`, `deny-claude-md-managed-edit.sh`, `check-pr.sh` | yes | yes | yes | yes |
| The fetch step of `.github/workflows/ci.yml` | yes | yes | yes | yes |
| The six shell tests | yes | yes (literal expected values are the test) | yes | yes |
| `docs/tooling.md` | yes | yes, the reference mentions stay (todo Outcome) | yes | yes |

Note: `claude-md.sh`, `doctor.sh` and the CLAUDE.md hook each have their own short guarded `source` loop, and the first
two say in a comment why the file is tested first. The guard is what loads the shared code, so it cannot itself be
shared.

The answers cover the parts this item touched and what was read for them; `doctor.sh` and `docs/tooling.md` are large,
and this was not a new audit of them.

## Deviations from Plan

**1. [CLAUDE.md, ADR-0029 question 3] Comments point back to fewer users than the plan's wording**

- **Found during:** Task 3, the review of the touched artifacts
- **Issue:** the plan had `main-checkout.sh` say that `GIT_MIN_VERSION` of `doctor.sh` covers its git version, while
  doctor sources that library, and had doctor's comment list the claude-md step among the sourcing scripts, which doctor
  does not use.
- **Fix:** both mentions removed. Also removed: the sentence that `docs/tooling.md` points to doctor's version, the
  "(shared with the CLAUDE.md hook)" remark in `claude-md.sh`, and doctor's copy of the loop remark that did not apply to
  its libraries. The CLAUDE.md hook's `LIBRARY` constant is now `SECTIONS_LIBRARY`, as the hook loads two libraries.
- **Commits:** `c61a35b9`, `3f551c0a`

**Total deviations:** 1. No scope change.

No path or precondition of the plan needed adapting to the base. `test-check-pr.sh` has 165 assertions, as 261223-cbf
left it. The commit count was measured from the base commit given to this item, without the per-plan ledger file.

## Issues Encountered

- The first form of a new `test-lint.sh` assertion raised shellcheck SC2016. It was rewritten with `[$]` before the
  Task 2 commit.
- Six edits of the two hooks were first held for a review by the auto mode classifier and ran when issued again
  unchanged. No hook declined an edit.

## Deferred Issues

Found outside the files of this item, not changed, and no pending todo covers it: `scripts/lib/claude-files.sh` and
`scripts/lib/claude-md-sections.sh` list the scripts that read them, which ADR-0029 question 3 counts as links back to
users.

## Next Phase Readiness

- For work plan unit D4 item 4 (planning decision 13): the comment above `scripts/lib/**` in
  `governance/governed-paths.txt` needs one line each for `gsd.sh` (the GSD installation facts) and `main-checkout.sh`
  (the main checkout lookup), and its list of loaders needs doctor, the governance gate and the Lint job's GSD fetch
  step.
- The Lint job of the batch pull request is the first run of the new fetch step on a clean runner.

## Self-Check: PASSED

The two libraries and the completed todo exist, and the seven commits above are on the branch.
