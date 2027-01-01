---
phase: quick-270101-fvs
plan: 01
subsystem: infra
tags: [renovate, lint, shell, ci]
requires: []
provides:
  - "The renovate step of scripts/lint.sh validates renovate.json5 as a repository config, without the global config of the machine"
affects: [renovate.json5, lint]
actuals:
  tokens: 2398
  tasks: 1
  commits: 1
commits: 1
plan_head_before: 2ae86446224331f655d8ed26d791972c50ef461a
plan_head_after: b9c224cf45fbbe8eabdc721c571ecb8723c2f023
key-files:
  created:
    - .planning/todos/completed/2026-12-23-validate-renovate-json5-as-a-repository-config-in-the-renova.md
  modified:
    - scripts/lint.sh
    - scripts/test-lint.sh
    - scripts/lint/test-renovate-notes.sh
    - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
key-decisions:
  - "The validator runs with --no-global, an empty RENOVATE_CONFIG_FILE and no RENOVATE_* variable, ENV_PREFIX or CODESPACES; the other variables stay for the mise shim of CI"
requirements-completed: []
coverage:
  - id: D1
    description: "An option that only a global config may hold, planted in renovate.json5, fails the renovate step and is named"
    verification:
      - kind: other
        ref: "Verify command 1 of the plan (platform planted in a copy of renovate.json5)"
        status: pass
      - kind: unit
        ref: "scripts/test-lint.sh#all pass: renovate-config-validator"
        status: pass
    human_judgment: false
  - id: D2
    description: "The unchanged renovate.json5 passes the renovate step"
    verification:
      - kind: other
        ref: "env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation (step renovate)"
        status: pass
    human_judgment: false
  - id: D3
    description: "A global Renovate config of the machine changes nothing in the verdict of the step"
    verification:
      - kind: unit
        ref: "scripts/test-lint.sh#renovate: the global config of the validator is empty"
        status: pass
      - kind: other
        ref: "Verify command 2 of the plan (RENOVATE_CONFIG_FILE, RENOVATE_AUTOMERGE, ENV_PREFIX, CODESPACES set)"
        status: pass
      - kind: other
        ref: "Probe with an unparsable config.js under LINT_ROOT: the validator alone exits 1, the step exits 0"
        status: pass
    human_judgment: false
  - id: D4
    description: "A failing validator still fails the step, and the pull request notes are still checked then"
    verification:
      - kind: unit
        ref: "scripts/lint/test-renovate-notes.sh#renovate: the notes are still checked when the validator fails"
        status: pass
    human_judgment: false
  - id: D5
    description: "ADR-0046 says what the step checks, and the todo is closed with its outcome"
    verification:
      - kind: other
        ref: "Verify commands 5 and 6 of the plan"
        status: pass
    human_judgment: false
duration: 5min
completed: 2027-01-01
status: complete
---

# Quick task 270101-fvs: Renovate step validates a repository config Summary

**The `renovate` step of `scripts/lint.sh` now runs the validator with `--no-global` and without any global Renovate
config of the machine, so a global-only option such as `platform` fails the lint.**

## Performance

- **Duration:** about 5 min
- **Started:** 2027-01-01T05:11:41Z
- **Completed:** 2027-01-01T05:16:39Z
- **Tasks:** 1
- **Files modified:** 5 (the todo move counts once)

## Accomplishments

- New function `renovate_validate` in `scripts/lint.sh`, run through `with_work_dir`.
- A case in `scripts/test-lint.sh` for a machine with a global config, and the new call in both lint tests.
- Confirmation of ADR-0046 says that the file is validated as a repository config, with an update note and the new date.
- The todo of 2026-12-23 is closed with its outcome.

## Task Commits

1. **Task 1: Validate renovate.json5 as a repository config, without a global config of the machine** - `b9c224cf` (ci)

**Plan metadata:** not committed, the orchestrator commits this summary.

Tests came first: against the old `scripts/lint.sh`, `scripts/test-lint.sh` gave 178 passed and 3 failed, and
`scripts/lint/test-renovate-notes.sh` 31 passed and 3 failed. The six failures were the four assertions on the call and
the two on the global config of the machine.

## Question 5 of ADR-0029

- `renovate_validate` (new function, no state field): `eol_renormalise` is its pattern in the launcher, a command of a
  step that needs a work directory and an environment of its own. `claude_md_node` also isolates a tool, but in a script
  under `scripts/lint/` and with `env -i`, which fails with the mise shim of CI. It stands in the launcher because it
  calls a tool (ADR-0036).
- Case "renovate: a machine with a global config" in `scripts/test-lint.sh`: it stands next to the cases of `compose`
  and `eol`, because its code is in the launcher. `scripts/lint/test-renovate-notes.sh` tests the note check only.
- The fake validator of that case (written inline): the shared fake of `write_fake_tool` in `scripts/lint/harness.sh`
  logs the call of every tool. Only this case needs the variables and the config file that the validator gets, so the
  fake is not in the harness.

## Decisions Made

None - followed plan as specified.

## Deviations from Plan

None - plan executed exactly as written. One probe was added beyond the plan (the `config.js` row of D3), because the
new test case uses a fake validator.

## Issues Encountered

- The validator prints `WARN: RE2 not usable, falling back to RegExp` on this machine. The old call prints it too, so
  the change did not cause it. The `re2` native module of the installed `npm:renovate` 45.51.1 is missing here, so the
  regular expressions of `renovate.json5` are checked by the JavaScript engine (see `verify-before-commit`, section 2).
- A first control of the `config.js` probe used `throw new Error`, which the validator skips without a message. Only a
  `config.js` with a syntax, type or reference error is fatal for it. The probe of D3 uses a syntax error.

## Verification

Every command ran on commit `b9c224cf`.

- `LINT_ROOT="$work" mise x -- scripts/lint.sh renovate` with `platform: "github"` planted (verify 1): exit 1, the
  option is named as global.
- `RENOVATE_CONFIG_FILE=missing.json RENOVATE_AUTOMERGE=maybe ENV_PREFIX=MY_ CODESPACES=true mise x -- scripts/lint.sh renovate`
  (verify 2): exit 0, "Config validated successfully against 1 file(s)".
- `mise x -- bash scripts/test-lint.sh` (verify 3): exit 0, 181 passed, 0 failed.
- `mise x -- bash scripts/lint/test-renovate-notes.sh` (verify 4): exit 0, 34 passed, 0 failed.
- The two `grep` commands on ADR-0046 (verify 5): exit 0.
- The `test` and `grep` commands on the todo (verify 6): exit 0.
- `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation`: exit 0, 19 steps passed.

Not run, left to the orchestrator, which runs them once on the merged branch of all items, because the machine is shared
by several executors:

- `mise x -- ./gradlew checkAdrs architectureTest spotlessCheck --console=plain --no-watch-fs` (verify 7): not run.
- `mise x -- scripts/lint.sh`, whole, with the step `shell-tests-and-isolation` (verify 8): not run.

Qodana is not needed, because no Kotlin or Gradle file changed.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

The pull request changes the governed paths `scripts/lint.sh` and `scripts/lint/test-renovate-notes.sh`, so it needs
the `governance-approved` label.

## Self-Check: PASSED

The five changed files exist, and `b9c224cf` is on HEAD.

---

_Quick task: 270101-fvs_
_Completed: 2027-01-01_

## After the verification

The verifier found that `LOG_LEVEL`, `LOG_FILE` and `LOG_FILE_LEVEL` of the machine could still fail the unchanged file or
hide the name of a rejected option. A further commit on the batch branch unsets them too, and the case of
`scripts/test-lint.sh` covers them: it fails when the `unset` leaves them out. The closed todo no longer says that every
broken `config.js` failed the file, because one that only throws an `Error` is skipped.
