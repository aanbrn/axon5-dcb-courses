---
phase: quick-261229-sju
plan: 01
subsystem: ci
tags: [bash, lint, qodana, json-schema]

requires: []
provides:
  - "The settings-schema step of scripts/lint.sh, the one check of the vendored Claude Code settings schema"
  - "scripts/qodana.sh divided into functions, with a test of each refusal that a run can reach"
affects: [update-dependencies, ADR-0051]

actuals:
  tokens: 17400
  tasks: 3
  commits: 4
plan_head_before: adc9082c813e0e829eba6b44bff08b5040f0ab26
plan_head_after: 3fa92456764dbb459de592c03414d46090f70042

tech-stack:
  added: []
  patterns:
    - "A launcher runs a repository check from its own checkout on the directory it analyses"

key-files:
  created:
    - scripts/lint/settings-schema.sh
    - scripts/lint/test-settings-schema.sh
  modified:
    - scripts/lint.sh
    - scripts/lint/harness.sh
    - scripts/test-lint.sh
    - scripts/qodana.sh
    - scripts/test-qodana.sh
    - config/json-schemas/claude-code-settings.properties
    - docs/adr/0051-vendored-claude-code-settings-schema.md
    - docs/tooling.md
    - .claude/skills/update-dependencies/SKILL.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "The check of the settings schema is a step of scripts/lint.sh, and the launcher runs the same script before Docker starts"

requirements-completed: [CICD-08]

coverage:
  - id: D1
    description: "The settings-schema step passes on the tree and fails with one finding on each damage"
    requirement: CICD-08
    verification:
      - kind: unit
        ref: "scripts/lint/test-settings-schema.sh"
        status: pass
      - kind: other
        ref: "git archive of e3ac3c9a, one byte appended to the copy, bash scripts/lint/settings-schema.sh exits 1"
        status: pass
    human_judgment: false
  - id: D2
    description: "The divided launcher refuses as before, runs the check on the analysed directory and keeps every other block"
    requirement: CICD-08
    verification:
      - kind: unit
        ref: "scripts/test-qodana.sh"
        status: pass
      - kind: other
        ref: "line comparison of scripts/qodana.sh with 792417a0, only the ends of the schema block are gone"
        status: pass
      - kind: other
        ref: "scripts/qodana.sh on 3fa92456"
        status: pass
    human_judgment: false
  - id: D3
    description: "The pin, ADR-0051, the tooling page, the skill, the work plan and both todos say where the check runs"
    requirement: CICD-08
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh on 3fa92456"
        status: pass
    human_judgment: true
    rationale: "No test reads the meaning of the changed sentences"

duration: 30min
completed: 2026-12-29
status: complete
---

# Quick task 261229-sju: settings-schema lint step Summary

**The vendored Claude Code settings schema is checked by the `settings-schema` step of `scripts/lint.sh`, and
`scripts/qodana.sh` runs that check and consists of one function per job**

## Performance

- **Duration:** 30 min
- **Started:** 2026-12-29T15:07:19Z
- **Completed:** 2026-12-29T15:37:12Z
- **Tasks:** 3
- **Files modified:** 14

## Task Commits

1. **Task 1: the settings-schema step** - `e3ac3c9a` (feat)
2. **Task 2: the test of the refusals, on the undivided launcher** - `c7b57970` (test)
3. **Task 2: the divided launcher** - `691e0357` (refactor)
4. **Task 3: the texts and the two todos** - `3fa92456` (docs)
5. **After the verification: one launcher helper in the test** - `a2832731` (test)

This SUMMARY is not committed: the plan and the quick workflow leave that commit to the orchestrator.

## Red output of task 1

`PATH="/bin:$PATH" mise x -- /bin/bash scripts/lint/test-settings-schema.sh` before the check existed: exit 1,
`19 passed, 38 failed`. The first failing case:

```text
FAIL - settings-schema: the whole fixture: exit 1, expected 0
       | /bin/bash: .../scripts/lint/settings-schema.sh: No such file or directory
```

As the plan directs, the test and the check are one commit.

## Test counts before and after

"Before" was measured on an export of `adc9082c` with bash 3.2.

| Test                                   | Before   | After    |
| -------------------------------------- | -------- | -------- |
| `scripts/test-qodana.sh`               | 76       | 130      |
| `scripts/lint/test-settings-schema.sh` | no file  | 57       |
| `scripts/test-lint.sh`                 | 177      | 177      |
| `scripts/lint/test-claude-tracking.sh` | 36       | 36       |

The other tests that source `scripts/lint/harness.sh` kept their counts: `claude-md-citations` 20, `claude-md` 124,
`latin-script` 54, `link-anchors` 34, `link-cycles` 68, `locale-assignments` 6, `renovate-notes` 34,
`shell-tests-and-isolation` 26 and `skill-mapping` 38. No run had a failed case.

The new `scripts/test-qodana.sh` passes 130 cases on the old launcher and on the new one.

## Deviations from Plan

**1. Qodana ran without `QODANA_WORK_DIR`.** The orchestrator's instruction replaced the plan's own work directory,
because the default directory holds the shared cache. The directory was not deleted. No other Qodana container ran
when the run started.

**2. Every Gradle call had `--no-watch-fs`,** also by the orchestrator's instruction, because of the load on the machine.

**3. The third command of task 2 ran as flat steps.** A `PreToolUse` hook (Secret read guard) refused the command as
written, because it nests more than three levels deep, and asked to flatten or split it. The same `sed`, `sort`,
`comm` and `grep` ran one after the other through files in the scratchpad. The lost lines are `done`, `exit 1` and `fi`.

**Total deviations:** 3, none changes a text or a check of the plan.

## After the verification

The verifier found that `run_launcher` and `run_image_stage` of `scripts/test-qodana.sh` ran the same command, and that
the first had one caller left. Commit `a2832731` keeps one helper under the name `run_launcher`. On that commit
`scripts/test-qodana.sh` gives 130 passed and 0 failed under bash 3.2 and bash 5, and the lint steps `shellcheck`,
`editorconfig` and `typos` pass.

## Issues Encountered

- One command of mine aimed `git log` at the main checkout while looking for the owner of the SUMMARY commit. The
  worktree isolation refused it, and I did not run it in another form.
- The phrase that T3 replaces in the table also stands in the row of the Axon plugin, where it stays true. Only the
  schema row changed.
- The `renovate` step prints the warning that `re2` cannot be loaded and passes. It does so without any change of this
  task, and `renovate.json5` did not change.

## Verification

| Command                                                                             | Result                                                        | Ran on                             |
| ----------------------------------------------------------------------------------- | ------------------------------------------------------------- | ---------------------------------- |
| `scripts/lint/test-settings-schema.sh`, `scripts/test-lint.sh`, `scripts/lint/test-claude-tracking.sh`, under `/bin/bash` and Homebrew bash | 57, 177 and 36 passed, 0 failed                               | `e3ac3c9a`                         |
| `mise x -- scripts/lint.sh settings-schema shellcheck editorconfig reuse typos`     | 5 passed, 0 failed                                            | `e3ac3c9a`                         |
| `mise x -- ./gradlew spotlessCheck --console=plain`                                 | `BUILD SUCCESSFUL`                                            | `e3ac3c9a`, `c7b57970`, `691e0357` |
| The planted byte on an export of the commit                                         | intact exit 0, planted exit 1 with one finding                | `e3ac3c9a`                         |
| `scripts/test-qodana.sh` under `/bin/bash` and Homebrew bash, undivided launcher    | `summary: 130 passed, 0 failed`                               | content of `c7b57970`              |
| `scripts/test-qodana.sh` under `/bin/bash` and Homebrew bash, divided launcher      | `summary: 130 passed, 0 failed`                               | content of `691e0357`              |
| The new test on the launcher of `792417a0`, in an export of the commit              | `summary: 130 passed, 0 failed`                               | `691e0357`                         |
| `mise x -- scripts/lint.sh shellcheck editorconfig typos`                           | 3 passed, 0 failed                                            | content of `c7b57970`, `691e0357`  |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation`                        | 17 passed, 0 failed, `eol` skipped on the uncommitted tree    | content of `3fa92456`              |
| `mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | `BUILD SUCCESSFUL`, both architecture suites `FROM-CACHE` | content of `3fa92456` |
| `scripts/qodana.sh`                                                                 | exit 0, 0 problems, printed HEAD `3fa92456`                   | `3fa92456`                         |
| `mise x -- scripts/lint.sh`                                                         | 19 passed, 0 failed, 0 skipped; 32 test files, 2757 passed    | `3fa92456`                         |

## Next Phase Readiness

- The pull request needs the label `governance-approved`: `scripts/lint.sh`, `scripts/lint/**`, `scripts/qodana.sh`
  and `config/json-schemas/**` are governed paths.
- The bytes of `config/json-schemas/claude-code-settings.json` did not change.

## Self-Check: PASSED

The two new scripts exist with mode 100755, and `e3ac3c9a`, `c7b57970`, `691e0357` and `3fa92456` are on the branch.
