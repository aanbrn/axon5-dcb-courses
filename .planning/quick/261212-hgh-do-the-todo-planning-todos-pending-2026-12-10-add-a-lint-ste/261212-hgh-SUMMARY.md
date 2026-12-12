---
phase: quick-261212-hgh
plan: 01
subsystem: tooling
tags: [lint, ripgrep, jq, unicode, allowlist, mise]
requires: []
provides:
  - "latin-script step of scripts/lint.sh: letters outside the Latin script in the content and the paths of tracked files"
  - "governance/latin-script-allowlist.txt: per file and per code point exceptions, four entries"
  - "ripgrep 16.0.0 pinned in mise.toml and locked in mise.lock"
affects: [lint, ci-lint-job, docs/tooling.md]
actuals:
  tokens: 40000
  tasks: 3
  commits: 9
plan_head_before: 48b2d65a156f3f57019e0e3c7e7777a91fe70dc9
plan_head_after: f30955f06e9ca2597d339e63d05d2cb39b6176b4
tech-stack:
  added: ["aqua:BurntSushi/ripgrep 16.0.0"]
  patterns: ["ripgrep decides, jq formats the report", "xargs wrapper that keeps ripgrep status 2 a failure"]
key-files:
  created: [governance/latin-script-allowlist.txt]
  modified:
    - mise.toml
    - mise.lock
    - scripts/lint.sh
    - scripts/test-lint.sh
    - .github/workflows/ci.yml
    - governance/governed-paths.txt
    - docs/tooling.md
    - config/vale/styles/config/vocabularies/Courses/accept.txt
key-decisions:
  - "Planning artifacts and agent files are in scope of the step, unlike typos and Vale"
  - "ripgrep with its built-in Unicode tables decides; no base-system interpreter"
  - "Allowlist entries name code points per file, and stale, malformed, unflagged and duplicate entries fail"
requirements-completed: [CICD-08]
coverage:
  - id: D1
    description: "latin-script step fails on letters outside the Latin script in content, with one path:line:column: U+XXXX line each, ASCII only"
    requirement: CICD-08
    verification:
      - kind: unit
        ref: "scripts/test-lint.sh (latin-script cases, 217 passed)"
        status: pass
    human_judgment: false
  - id: D2
    description: "Strict UTF-8, escaped file names and the governed allowlist with stale, malformed, unflagged and duplicate checks"
    requirement: CICD-08
    verification:
      - kind: unit
        ref: "scripts/test-lint.sh (allowlist, UTF-8 and path cases)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The committed tree passes all twelve lint steps with four allowlist entries"
    requirement: CICD-08
    verification:
      - kind: integration
        ref: "mise x -- scripts/lint.sh (12 steps, 12 passed, 0 failed, 0 skipped, 0 partial)"
        status: pass
    human_judgment: false
duration: 60min
completed: 2026-12-12
status: complete
---

# Phase quick-261212-hgh Plan 01: latin-script lint step Summary

**A twelfth lint step, `latin-script`, flags every letter outside the Latin script in tracked file contents and names, decided by a pinned ripgrep with a governed per-file, per-code-point allowlist.**

## Performance

- **Tasks:** 3 (Task 1 tracer, Task 2 expansion, Task 3 allowlist, documentation and todo)
- **Commits:** 9
- **Files modified:** 11 (one new)

## Accomplishments

- The step runs a binary pass (NUL byte, ripgrep's own test), a letter pass, an inverted strict UTF-8 pass, and two path passes with `--null-data`; jq turns the JSON into `<path>:<line>:<column>: U+XXXX` lines, escapes every printed path to ASCII and applies the allowlist.
- ripgrep 16.0.0 is pinned with the four checksums of the planning evidence; ripgrep and jq joined `MISE_TOOLS` and the `install_args` of the Lint job, which `--print-tools` keeps equal.
- `scripts/test-lint.sh` covers the step with the real rg and jq on fixture repositories (217 cases pass; fixture letters are printf octal escapes).
- On the real tree the step passes with exactly four allowlist entries (ADR-0022, the resolved debug record, CourseNameTest, MarkdownTableTest). Before the allowlist it found exactly 66 occurrences in those four files, ASCII only, about one second.
- docs/tooling.md documents the step, the scope decision and the allowlist; the todo is closed with its outcome.

## Task Commits

1. **Vale vocabulary (prerequisite, see deviations)** - `e1ebc9b3` (chore)
2. **Task 1: pin ripgrep with its tool table row** - `e7cfe3ad` (build)
3. **Task 1 RED: cases of the step** - `85691bce` (test)
4. **Task 1 GREEN: the step, tool lists, ci.yml** - `f9929993` (feat)
5. **Task 2 RED: UTF-8, names, allowlist cases** - `b23c9eed` (test)
6. **Task 2 GREEN: the expanded step** - `74d06a37` (feat)
7. **Task 3: the allowlist** - `9e79f12b` (feat)
8. **Task 3: documentation** - `938aa1e4` (docs)
9. **Task 3: close the todo (records the deletion of the pending path)** - `f30955f0` (docs)

## Decisions Made

- Followed the plan decisions D1 to D11. The jq program keeps one definition set for probe and report runs; a path finding is one line per distinct code point of the path.
- A code point that is both unflagged and absent from the file is reported once, as unflagged.
- An allowlist line may start with blanks before `#` and still be a comment.

## Deviations from Plan

**1. [Rule 3 - Blocking] ripgrep is not in the Vale vocabulary**
- **Found during:** Task 1 (pin commit, pre-commit hook)
- **Issue:** Vale.Spelling flagged "ripgrep" in the new tool table row, contrary to the probe of the plan; the commit was blocked.
- **Fix:** Added `ripgrep` to `config/vale/styles/config/vocabularies/Courses/accept.txt` (not governed, no approval needed) in a commit of its own placed before the pin commit, so the pin commit still holds exactly mise.toml, mise.lock and docs/tooling.md.
- **Files modified:** config/vale/styles/config/vocabularies/Courses/accept.txt
- **Commit:** e1ebc9b3

**2. [Rule 1 - Bug] Fixture and code style findings of the hooks**
- typos flagged a fixture word of test-lint.sh (changed to code point escapes only) and editorconfig-checker flagged odd indentation in the jq program; both fixed before the commits.

**3. Governed-file edits**
- A first attempt to edit scripts/lint.sh with a shell script was denied by the permission classifier; every governed file was then edited with the Edit and Write tools only (mise.lock came from `mise lock`).

**Total deviations:** 1 blocking fix with an extra commit, 2 minor. **Impact:** none on scope; the commit count is 9 instead of 8.

## Issues Encountered

None open. The full lint took about 5.5 minutes (shell-tests 323 s) and ran in the foreground session of the Bash tool, which moved it to the background after 180 s; the exit status came from the log.

## Verification

| Command | Result | Commit |
| --- | --- | --- |
| `mise x -- bash scripts/test-lint.sh` | `217 passed, 0 failed` | f30955f0 |
| `mise x -- shellcheck scripts/lint.sh scripts/test-lint.sh` | no findings | 74d06a37 |
| `mise x -- ./gradlew spotlessCheck checkToolingInventory checkClaudeAskRules --console=plain` | BUILD SUCCESSFUL | f30955f0 |
| `mise x -- scripts/lint.sh latin-script typos vale` | all three passed | 9e79f12b and 938aa1e4 |
| `mise x -- scripts/lint.sh` (log `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/hgh-lint-full.log`) | `lint summary: 12 steps, 12 passed, 0 failed, 0 skipped, 0 partial`, `lint: all selected steps passed`, `exit 0` | f30955f0 |
| `mise x -- scripts/lint.sh latin-script` before the allowlist (tracer end) | exit 1, 66 finding lines in exactly the four files, no UTF-8 or path line, ASCII only | 74d06a37 |
| `mise x -- scripts/lint.sh --list` position of latin-script | 8 | f9929993 |
| mise.lock diff | only insertions, the ripgrep block with the four checksums of the plan; `mise x -- rg --version` prints `ripgrep 16.0.0` | e7cfe3ad |
| no non-comment `perl` word in lint.sh or test-lint.sh | none | 74d06a37 |

Not run, by the verification rules: no Kotlin, Gradle script or build-logic file changed, so no module check, architecture suite, coverage rule or Qodana run. CI (`--skip zizmor` invocation) is proven by test-lint.sh replaying it.

## TDD Gate Compliance

Task 1 and Task 2: RED commits `85691bce` and `b23c9eed` (28 and 17 failing cases against the previous step, all on assertions of the planned behaviour, the first because lint.sh rejected the unknown step id) precede the GREEN commits `f9929993` and `74d06a37`. These are shell tests, so the RED evidence is the test script output, not a classifier record.

## Known Stubs

None.

## Threat Flags

None beyond the plan's threat model.

## Next Phase Readiness

The pull request touches governed paths (mise.toml, mise.lock, scripts/lint.sh, .github/workflows/ci.yml, governance/*) and needs the `governance-approved` label. After the SUMMARY commit, `mise x -- scripts/lint.sh latin-script` must pass again (the SUMMARY is ASCII).

## Self-Check: PASSED

All nine commits are ancestors of HEAD, governance/latin-script-allowlist.txt exists, and the SUMMARY holds no letter that the step flags.
