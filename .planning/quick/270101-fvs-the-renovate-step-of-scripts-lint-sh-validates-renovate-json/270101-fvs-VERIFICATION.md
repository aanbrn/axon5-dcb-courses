---
phase: quick-270101-fvs
verified: 2027-01-01T05:51:00Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".planning/quick/270101-fvs-the-renovate-step-of-scripts-lint-sh-validates-renovate-json/270101-fvs-PLAN.md"
  - ".planning/quick/270101-fvs-the-renovate-step-of-scripts-lint-sh-validates-renovate-json/270101-fvs-SUMMARY.md"
  - "docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md"
  - "scripts/lint.sh"
  - "scripts/lint/test-renovate-notes.sh"
  - "scripts/test-lint.sh"
covered_digest: "v4:sha256:2bac93d33a5039d98ffc704cd5284b6c0db7c25c1bb52867b5b242b69ddc4441"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 5/6
  gaps_closed:
    - "No Renovate config or variable of the machine changes the verdict of the renovate step"
  gaps_remaining: []
  regressions: []
---

# Quick task 270101-fvs: Renovate step validates a repository config, Verification Report

**Goal:** the `renovate` step of `scripts/lint.sh` validates `renovate.json5` as a repository config, so an option that
only a global config may hold fails it, and no Renovate config or variable of the machine changes the verdict. ADR-0046
says so.

**Status:** passed. **Re-verification:** Yes, after the gap was closed. **Commits:** `b9c224cf` and `9899e5b0`. The
second one also changes UP-0024 and the PLAN of another item of the batch, which this report does not judge.

## Observable Truths

The probes ran the real validator 45.51.1 through `scripts/lint.sh renovate`, with `LINT_ROOT` on a scratch directory,
once on an unchanged `renovate.json5` and once on one with `platform: "github"` planted.

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | A global-only option fails the step, which names it | VERIFIED | Exit 1 and "is a global option", also under every variable of truths 3 and 6 that was tried on the planted file, `LOG_LEVEL=fatal` included |
| 2 | The unchanged `renovate.json5` passes | VERIFIED | Exit 0, "validated successfully". With bash 5.3.20 too |
| 3 | `config.js`, `RENOVATE_*`, `ENV_PREFIX` and `CODESPACES` change nothing | VERIFIED | `RENOVATE_CONFIG_FILE=missing.json`, `RENOVATE_AUTOMERGE=maybe`, `RENOVATE_CONFIG=nojson`, a missing additional config file, `ENV_PREFIX`, `CODESPACES`, a `config.js` with a syntax error: exit 0 |
| 4 | A failing validator fails the step, and the notes are still checked | VERIFIED | `test-renovate-notes.sh`, 34 passed. Its case `rn-validator` caught a dropped validator status in the first round |
| 5 | ADR-0046 says what the step checks | VERIFIED | Confirmation, update note and date, unchanged since the first round |
| 6 | No Renovate config or variable of the machine changes the verdict | VERIFIED | See below |

**Score:** 6/6 (0 present, behaviour unverified).

## The closed gap

The logger of the installed release reads six keys without the prefix too. Each was tried:

| Variable | Unchanged file | Planted option |
| -------- | -------------- | -------------- |
| `LOG_LEVEL=verbose`, `warning` or `fatal` | exit 0 | exit 1, named |
| `LOG_FILE=/dev/null/x.log` | exit 0 | exit 1, named |
| `LOG_FILE` with `LOG_FILE_LEVEL=verbose` | exit 0, no log file written | exit 1, named |
| `LOG_FORMAT=json` or `nonsense` (kept by the step) | exit 0 | exit 1, named |
| `LOG_FILE_FORMAT=pretty`, `LOG_CONTEXT=abc` (kept by the step) | exit 0 | exit 1, named |
| `RENOVATE_LOG_LEVEL=verbose` | exit 0 | exit 1, named |

So `scripts/lint.sh:265` unsets the three that can change the verdict or the message, and the three that stay change
neither.

## Findings

No blocker and no warning.

| Severity | File and line | Finding |
| -------- | ------------- | ------- |
| Info | `scripts/lint/test-renovate-notes.sh:3` | The header says "Tests of the renovate step", while the case of a machine's settings, part of that step, stands in `scripts/test-lint.sh`. Kept by the orchestrator |
| Info | `scripts/lint.sh:260` | The comment says "in LOG_*", while line 265 unsets three `LOG_` names. The other three change no verdict, so only the wording is wider than the code |
| Info | `270101-fvs-SUMMARY.md:26` | The `key-decisions` line of the frontmatter still names only `RENOVATE_*`, `ENV_PREFIX` and `CODESPACES`. Its section "After the verification" is right |

The earlier info on the closed todo is resolved: it now speaks of a `config.js` with a syntax error, and its new words on
an unknown `LOG_LEVEL` match what was measured.

## Artifacts and wiring

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `scripts/lint.sh` | VERIFIED | `renovate_validate` (263-267) is called by `step_renovate` (273) through `with_work_dir` |
| `scripts/test-lint.sh` | VERIFIED | The case from line 461 passes the three log settings and asserts that the validator gets none |
| `scripts/lint/test-renovate-notes.sh` | VERIFIED | The new call in three assertions |
| `docs/adr/0046-...md` | VERIFIED | Sentence and update note |
| closed todo | VERIFIED | Moved, with `completed`, `status` and an Outcome |

Key links: `lint.sh` to `renovate.json5` (the call with `--strict --no-global`) and `test-lint.sh` to `lint.sh` (the
fake prints the variables and the config it gets) are both wired.

## Tests shown to fail

`scripts/test-lint.sh`: 181 passed, 0 failed. `scripts/lint/test-renovate-notes.sh`: 34 passed, 0 failed. In a scratch
copy, `test-lint.sh` fails when the `unset` leaves out all three log names, or any one of them. The first round showed
the same for `--no-global`, the prefix unset, `ENV_PREFIX`, `CODESPACES` and the empty `RENOVATE_CONFIG_FILE`.

## Places that might say the old thing

ADR-0014, ADR-0027, ADR-0050, `docs/tooling.md`, the codebase map, the `verify-before-commit` skill and the header of
`scripts/lint.sh` stay true. The line of the todo in `.planning/STATE.md` is the orchestrator's.

## ADR-0029, Confirmation

| Artifact | 1 one purpose | 2 one owner | 3 links | 4 name | 5 place |
| -------- | ------------- | ----------- | ------- | ------ | ------- |
| `scripts/lint.sh` | yes | yes | yes | yes | yes |
| `scripts/test-lint.sh` | yes | yes | yes | yes | yes |
| `scripts/lint/test-renovate-notes.sh` | yes | yes | yes | yes, header see Info | yes |
| ADR-0046 | yes | yes | yes | yes | yes |
| closed todo | yes | yes | yes | yes | yes |

Place of each new part:

- `renovate_validate` (no state): `eol_renormalise` in `lint.sh` is the same shape, a step's command with a work
  directory and an environment of its own. `claude_md_node` (`scripts/lint/claude-md.sh:46`) also isolates a tool, with
  `env -i`, for its own check only. The new function calls a tool of the launcher, so it belongs there.
- The case in `test-lint.sh`: next to the `compose` and `eol` cases, whose code is also in the launcher. The same
  `shell-tests-and-isolation` step runs both test files.
- The inline fake validator: `write_fake_tool` of the harness serves every test, and only this case needs the fake that
  prints what it gets.
- `log_settings`: a string of one case, so that its line stays within the width. `global.json`: a file of the step's
  work directory, removed with it.

## Anti-patterns, advisory, probes, human verification

No `TBD`, `FIXME`, `XXX` or `TODO` marker added. Advisory (new scope): none. No probe scripts are declared. No human
check is needed.

## Not run

- The orchestrator's: `scripts/lint.sh` whole, and `./gradlew checkAdrs checkUpstreamRecords checkToolingInventory
  architectureTest spotlessCheck`.
- The mise shim of CI with the new `unset` can only be seen in the Lint job of the pull request.
- Run here: the steps `shellcheck`, `editorconfig`, `reuse`, `typos`, `vale`, `latin-script`, `claude-md-citations`,
  `link-cycles`, `link-anchors` and `eol`: 10 passed.

---

_Verifier: Claude (gsd-verifier)_
