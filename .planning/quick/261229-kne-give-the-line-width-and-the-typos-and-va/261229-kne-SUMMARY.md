---
phase: quick-261229-kne
plan: 01
subsystem: infra
tags: [spotless, prettier, taplo, editorconfig, lefthook, typos, vale]

requires: []
provides:
  - maxLineWidth of courses.formatting as the one owner of the line width, with a guarded copy in .editorconfig
  - scripts/lint.sh --staged for the typos and Vale steps, which the pre-commit hook runs
affects: [pre-commit hook, formatting convention plugin, lint script]

actuals:
  tokens: 7300
  tasks: 3
  commits: 4
commits: 4
plan_head_before: 13012a162507cac268dd703f476058c2e46bd8c6
plan_head_after: 7ad73d6fa869b5543ac07774d5f06b1502eea3c7

tech-stack:
  added: []
  patterns:
    - "A copy that another tool needs is written by a Spotless format of its own, so spotlessCheck guards it"

key-files:
  created: []
  modified:
    - build-logic/src/main/kotlin/courses.formatting.gradle.kts
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/LineWidthFunctionalTest.kt
    - .editorconfig
    - .prettierrc.yaml
    - .taplo.toml
    - config/detekt/detekt.yml
    - scripts/lint.sh
    - scripts/test-lint.sh
    - lefthook.yml
    - _typos.toml
    - .vale.ini
    - docs/tooling.md
    - docs/adr/0019-prose-linting-and-spell-checking.md

key-decisions:
  - "The removeLineWidths pattern of text S1 is a raw string, because detekt rejects the escaped form"

requirements-completed: [TEST-09, CICD-08]

coverage:
  - id: D1
    description: "maxLineWidth sets the width of ktfmt, Prettier and taplo, and a line of 121 columns is wrapped while one of 120 is kept"
    requirement: "TEST-09"
    verification:
      - kind: integration
        ref: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/LineWidthFunctionalTest.kt"
        status: pass
    human_judgment: false
  - id: D2
    description: "A missing, wrong or second width in .editorconfig fails the check, and apply restores the one under [*]"
    requirement: "TEST-09"
    verification:
      - kind: integration
        ref: "LineWidthFunctionalTest#an editorconfig without exactly the project's line width fails the check and apply restores it"
        status: pass
    human_judgment: false
  - id: D3
    description: "The typos and Vale steps take --staged, and the hook runs them instead of its own copy of the commands"
    requirement: "CICD-08"
    verification:
      - kind: unit
        ref: "mise x -- bash scripts/test-lint.sh"
        status: pass
    human_judgment: false
  - id: D4
    description: "The hook formats every staged Spotless target, stops a staged typo and Vale error, ignores unstaged findings and takes as long as before"
    requirement: "TEST-09"
    verification:
      - kind: e2e
        ref: "hook proof script P1 of the plan, run on 7ad73d6f"
        status: pass
    human_judgment: false
  - id: D5
    description: "docs/tooling.md and ADR-0019 describe the staged mode, both todos are closed and unit E11 is marked as done"
    verification: []
    human_judgment: true
    rationale: "Whether the prose describes the hook well is a reading judgement that no test asserts"

duration: 85min
completed: 2026-12-29
status: complete
---

# Quick task 261229-kne: Owners of the line width and of the prose-check commands

**`maxLineWidth` now sets the width of ktfmt, Prettier and taplo and guards the one copy in `.editorconfig`, and the
pre-commit hook runs the typos and Vale steps of `scripts/lint.sh` over the staged files instead of copies of them.**

## Performance

- **Started:** 2026-12-29T08:57:23Z
- **Completed:** 2026-12-29T10:22:16Z
- **Tasks:** 3 of 3
- **Files modified:** 16 besides this summary (13 files, one work-plan note and two moved todos)

## Accomplishments

- One constant sets the width of every formatter. `.prettierrc.yaml` and `.taplo.toml` hold none, and a new
  `editorConfig` format of Spotless restores and checks the copy in `.editorconfig`.
- The typos and Vale commands stand once, in `scripts/lint.sh`. The hook has no glob for the format job any more.
- Both todos of 2026-12-20 are closed.

## Task Commits

1. **Task 1: maxLineWidth reaches every formatter and guards the copy** - `8023620d` (refactor)
2. **Task 2: The hook runs the typos and Vale steps of the lint script** - `82cd4106` (refactor)
3. **Task 3: Documents and todos** - `69315d6b` (docs)
4. **Qodana finding of the final check** - `7ad73d6f` (test)

## RED and GREEN

- **Task 1.** Before the plugin changed, `LineWidthFunctionalTest` ran 4 tests and 1 failed: the new test on
  `.editorconfig`, at its assertion that the entry stands under `[*]`. `gsd-tools check tdd-red-evidence` returned
  `RED_EVIDENCE_OK`. After the change the 4 tests pass.
- **Task 2.** Before `scripts/lint.sh` changed, `scripts/test-lint.sh` gave 170 passed and 7 failed, all 7 being cases
  of `--staged`. After the change it gave 177 passed and 0 failed.
- Each task has one commit, as the plan asks, so there is no separate test commit.

## Verification

| Command | Result | Commit |
| ------- | ------ | ------ |
| `mise x -- ./gradlew :build-logic:functionalTest --tests '*LineWidthFunctionalTest' --tests '*.FormattingFunctionalTest' spotlessCheck --no-watch-fs --console=plain` | `BUILD SUCCESSFUL` (4 and 15 tests) | content of `8023620d` |
| `mise x -- ./gradlew spotlessApply --no-watch-fs --console=plain` | `BUILD SUCCESSFUL`, no file changed | content of `8023620d` |
| `mise x -- ./gradlew :build-logic:check --no-watch-fs --console=plain` | first run failed in `detektPrecompiledScripts` (see Deviations), second run `BUILD SUCCESSFUL` | content of `8023620d` |
| `mise x -- ./gradlew build --no-watch-fs --console=plain` | `BUILD SUCCESSFUL` | content of `8023620d` |
| `mise x -- scripts/lint.sh editorconfig reuse typos` | 3 passed | content of `8023620d` |
| `mise x -- bash scripts/test-lint.sh` | 177 passed, 0 failed | content of `82cd4106` |
| `mise x -- scripts/lint.sh shellcheck editorconfig reuse typos vale` | 5 passed | content of `82cd4106` |
| `mise x -- ./gradlew spotlessCheck --no-watch-fs --console=plain` | `BUILD SUCCESSFUL` | content of `82cd4106` |
| `mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --no-watch-fs --console=plain` | `BUILD SUCCESSFUL` | content of `69315d6b` |
| `mise x -- bash <session scratchpad>/261229-kne-hook-proof.sh "$PWD"` | exit 0, 43 lines `ok` | `69315d6b` |
| `mise x -- scripts/lint.sh` | exit 0, 18 passed, 0 failed, 0 skipped, 0 partial | `69315d6b` |
| `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261229-kne" scripts/qodana.sh` | exit 255, 1 problem (`ConvertToStringTemplate`), HEAD `69315d6b` | `69315d6b` |
| `mise x -- ./gradlew :build-logic:check spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --no-watch-fs --console=plain` | `BUILD SUCCESSFUL` | content of `7ad73d6f` |
| `mise x -- ./gradlew :build-logic:functionalTest --tests '*LineWidthFunctionalTest' --rerun --no-watch-fs --console=plain` | `BUILD SUCCESSFUL` (4 tests) | content of `7ad73d6f` |
| `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261229-kne" scripts/qodana.sh` | exit 0, 0 problems, HEAD `7ad73d6f` | `7ad73d6f` |
| `mise x -- bash <session scratchpad>/261229-kne-hook-proof.sh "$PWD"` | exit 0, 43 lines `ok` | `7ad73d6f` |
| `mise x -- scripts/lint.sh` | exit 0, 18 passed, 0 failed, 0 skipped, 0 partial | `7ad73d6f` |

The acceptance counts of the plan hold: one `max_line_length` in `.editorconfig`, no width in `.prettierrc.yaml` or
`.taplo.toml`, no `120-column` in the detekt rules, no command and no governed-list note in `lefthook.yml`,
`_typos.toml` and `.vale.ini`, no `prose to 120` in the tooling page, both todos under `completed/` and unit E11 marked.

## Hook times

- **P1, one staged Markdown file:** medians before and after of 3.18 s and 3.18 s on `69315d6b`, and 3.22 s and 3.51 s
  on `7ad73d6f`, 5 alternating runs each, on a loaded machine. Both pass the limit of half a second.
- **The four code commits:** 8.40 s, 6.51 s, 6.41 s and 4.90 s. The format job took 5.33 s, 3.65 s, 3.93 s and 2.19 s,
  and the job `typos and vale` 118 ms, 334 ms and 150 ms in the last three.

## Decisions Made

None beyond the plan, apart from the fixes listed below.

## Deviations from Plan

### Amendments from the last plan check, approved by the orchestrator

1. The map of drifts in `LineWidthFunctionalTest` also has an entry written with a colon (`max_line_length: 100`). As a
   result the outcome of the first todo says five planted drifts, where text T1 says four.
2. The opening sentence of `scripts/lint.sh` cites ADR-0036 after "over every tracked file", and only then names
   `--staged`.

### Auto-fixed Issues

**1. [Rule 3 - Blocking] detekt rejected a line of text S1**

- **Found during:** Task 1, `:build-logic:check`
- **Issue:** `StringShouldBeRawString` on the pattern of the `removeLineWidths` step.
- **Fix:** The same regular expression as a raw string. No suppression.
- **Files modified:** `build-logic/src/main/kotlin/courses.formatting.gradle.kts`
- **Verification:** `:build-logic:check` and the full build passed afterwards.
- **Committed in:** `8023620d`

**2. [Rule 1 - Bug] Qodana reported a concatenation in the new test**

- **Found during:** Task 3, the Qodana run
- **Issue:** `ConvertToStringTemplate` at one of the planted drifts, a line of text S1.
- **Fix:** The three appended entries are string templates, so they keep one form. No suppression.
- **Files modified:** `LineWidthFunctionalTest.kt`
- **Verification:** `:build-logic:check`, the test class, Qodana, the hook proof and the lint script passed afterwards.
  The full build was not repeated, because the change touches test code only and this task had one full build.
- **Committed in:** `7ad73d6f`

### Differences in how a step ran

- `spotlessCheck` passed before `spotlessApply` ran, so the apply had nothing to write to a governed file.
- The hook proof P1 was saved in the session scratchpad instead of `${TMPDIR:-/tmp}`, with the text of the plan.
- After task 1 the tracer gate used the runs made on the committed content. The full build was not run a second time,
  because this task had one full build.

**Total deviations:** 2 approved amendments, 2 auto-fixed issues.

## Issues Encountered

- `git commit` runs the installed hook, and lefthook then syncs the shared hook by itself when `lefthook.yml` differs
  from the checksum it recorded. The output of the second, third and fourth code commit says `sync hooks: pre-commit`.
  The hook file is lefthook's standard wrapper, which reads the `lefthook.yml` of the checkout that commits, and nobody ran
  `lefthook install`.

## Found on the way

- The `misc` format lists `.gitattributes` and `.gitignore`, but Spotless never sees them, because Gradle's default
  excludes drop both names from a file tree. A blank at the end of a line in them fails only editorconfig-checker. That
  was so before this task and stays so. To put to the author.
- The new `--staged` check in `scripts/lint.sh`, word for word from text S2, is on a line of 122 columns. Other lines of
  that script and of its test are longer than 120 as well, and no gate holds shell lines to the width.

## Follow-up after the rename lane merges

Not applied here. The orchestrator changes these on this branch before the pull request.

1. `.planning/codebase/CONVENTIONS.md`, the bullet that begins "Spotless also formats JSON", becomes:

   ```text
   - Spotless also formats JSON, JSON5, YAML and Markdown with Prettier (`.prettierrc.yaml`: `tabWidth: 2`,
     `proseWrap: preserve`), TOML with taplo (`.taplo.toml`) and shell with shfmt (2-space indent). Plain text files get
     whitespace and final-newline checks only.
   ```

2. `.claude/CLAUDE.md` is generated from it. Run `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` and check
   that this is the only new text:

   ```text
   - Spotless also formats JSON, JSON5, YAML and Markdown with Prettier (`.prettierrc.yaml`: `tabWidth: 2`,
   ```

## User Setup Required

None. The pull request needs the label `governance-approved`, because it changes governed paths.

## Self-Check: PASSED

The four code commits are ancestors of HEAD, both todos lie under `completed/` and nowhere else, and the changed files
exist.
