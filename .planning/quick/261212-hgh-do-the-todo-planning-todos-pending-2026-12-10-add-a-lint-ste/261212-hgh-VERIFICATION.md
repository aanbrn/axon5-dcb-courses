---
phase: quick-261212-hgh
verified: 2026-12-12T00:00:00Z
status: passed
score: 9/9 must-haves verified
covered_files:
  - ".github/workflows/ci.yml"
  - ".planning/quick/261212-hgh-do-the-todo-planning-todos-pending-2026-12-10-add-a-lint-ste/261212-hgh-PLAN.md"
  - ".planning/quick/261212-hgh-do-the-todo-planning-todos-pending-2026-12-10-add-a-lint-ste/261212-hgh-SUMMARY.md"
  - "docs/tooling.md"
  - "governance/latin-script-allowlist.txt"
  - "mise.lock"
  - "mise.toml"
  - "scripts/lint.sh"
  - "scripts/test-lint.sh"
covered_digest: "v4:sha256:0b1407ca2b8a2015d6e67c778c74055bf9362515c9d57014c25b23ad6f6b0c7a"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261212-hgh: latin-script lint step Verification Report

**Goal:** a lint step in scripts/lint.sh that flags letters outside the Latin script in tracked text files, with an allowlist, covered in scripts/test-lint.sh; decide whether planning artifacts are in scope; close the todo with an outcome.
**Status:** passed. **Re-verification:** No.

## Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | Step `latin-script` exists, eighth in `--list` between `vale` and `eol`, decided by pinned ripgrep with the class-intersection pattern, ASCII-only `path:line:col: U+XXXX` output plus hint naming the allowlist | VERIFIED | `mise x -- scripts/lint.sh --list` prints actionlint, zizmor, shellcheck, editorconfig, reuse, typos, vale, latin-script, eol, renovate, compose, shell-tests. `LATIN_LETTER` in scripts/lint.sh is `[\p{L}&&[^\p{sc=Latin}\p{sc=Common}\p{sc=Inherited}]]`. My own fixture run printed `cyr.txt:1:5: U+0416`, `p<U+0416>.txt: the path holds U+0416` and the hint line, with no raw letter in the output. |
| 2 | Latin diacritics, U+00B5, U+2139, U+2014, untracked and binary (NUL) files pass; non-UTF-8 text file fails with its first ill-formed line; missing tools fail up front; `--ci` and personal rg config do not change the step | VERIFIED | Fixture repo: `ok.txt` (caf with acute e, U+00B5, U+2139, em dash), an untracked Cyrillic file and `bin.dat` (NUL plus Cyrillic) produced no findings. `inv.txt` (byte 0xFF) failed as `inv.txt:1: not valid UTF-8 ...`. The step code uses `--no-config`, `-E none`, `--` before paths. Missing-tool, `--ci` and RIPGREP_CONFIG_PATH cases are in test-lint.sh, which passes. |
| 3 | No perl; MISE_TOOLS and the CI `install_args` both end with `aqua:BurntSushi/ripgrep jq` and match; mise.lock holds the ripgrep block with four checksums | VERIFIED | No non-comment `perl` word in either script. `scripts/lint.sh --print-tools` ends with `aqua:BurntSushi/ripgrep jq`; ci.yml lines 453-455 carry the same list. mise.lock has `[[tools."aqua:BurntSushi/ripgrep"]]` 16.0.0 with sha256 for linux-arm64, linux-x64, macos-arm64, macos-x64. `rg --version` under mise prints `ripgrep 16.0.0`. |
| 4 | The pin commit holds mise.toml, mise.lock and the docs/tooling.md ripgrep row together | VERIFIED | `git show --stat e7cfe3ad`: exactly docs/tooling.md (+1), mise.lock, mise.toml (+4). |
| 5 | Governed allowlist lists code points per path with reasons; stale, unflagged, malformed, duplicate and non-tracked entries fail naming the allowlist line | VERIFIED | My fixture allowlist produced `allowlist:3: cyr.txt is listed twice (first on line 2)`, `:4: stale entry: han.txt no longer holds U+0416`, `:5: U+00E9 is not a letter the step flags`, `:6: stale entry: ghost.txt is not a tracked text file`, `:7: malformed line`. A valid two-entry allowlist made the fixture's Cyrillic and Han files pass. |
| 6 | Planning artifacts (`.planning/`) and `.claude/` are in scope, with the reason stated in docs/tooling.md and in the todo outcome | VERIFIED | The step scans `git ls-files` with no exclusion. docs/tooling.md "Scope" sub-bullet and the todo's `## Outcome (2026-12-12)` both state the decision and reason. The real allowlist holds a `.planning/debug/resolved/` entry, proving planning files are scanned. |
| 7 | On the committed tree the step passes with exactly four allowlist entries; the full lint passes with twelve steps | VERIFIED (partial re-run) | `mise x -- scripts/lint.sh latin-script` exits 0. The allowlist holds exactly four entries (course-name-not-idempotent.md, MarkdownTableTest.kt, CourseNameTest.kt, ADR-0022). `typos` and `vale` pass. I did not re-run the full 12-step lint (about 5.5 min, shell-tests dominates); `shell-tests` runs test-lint.sh, which I ran separately and which passed. |
| 8 | test-lint.sh covers the step on fixtures with real rg and jq, fixtures written as octal escapes, all older cases updated to twelve steps | VERIFIED | `mise x -- bash scripts/test-lint.sh`: `217 passed, 0 failed` (27 s). 78 lines mention `latin-script`. The script holds no raw non-Latin letter, since the step passes on the real tree without an entry for it. |
| 9 | docs/tooling.md documents the step; governed-paths.txt names the allowlist; the todo is under `completed/` with an outcome and gone from `pending/` | VERIFIED | docs/tooling.md has the Steps bullet with twelve ids, the **Latin script.** bullet (Scope, Binaries and encoding, The allowlist, The tools), a ripgrep table row and a pointer in the prose section. governance/governed-paths.txt line 228 names the allowlist. The todo sits in `.planning/todos/completed/` with `status: completed` and `## Outcome (2026-12-12)`; nothing matches in `.planning/todos/pending/`. |

**Score:** 9/9 truths verified, 0 behavior-unverified.

## Required Artifacts

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `mise.toml` | VERIFIED | `"aqua:BurntSushi/ripgrep" = "16.0.0"` under a reason comment |
| `mise.lock` | VERIFIED | ripgrep block with four platform checksums |
| `scripts/lint.sh` | VERIFIED | `step_latin_script`, `latin_rg`, `LATIN_ALLOWLIST`, `STEP_IDS`, `MISE_TOOLS` |
| `.github/workflows/ci.yml` | VERIFIED | `install_args` carries ripgrep and jq; the Lint job still runs `scripts/lint.sh --ci --skip zizmor`, so CI runs the step |
| `scripts/test-lint.sh` | VERIFIED | 217 cases pass |
| `governance/latin-script-allowlist.txt` | VERIFIED | four reasoned entries |
| `docs/tooling.md` | VERIFIED | step, scope decision, allowlist and tool row |
| completed todo | VERIFIED | outcome present, pending path deleted |

## Key Links

| From | To | Status |
| ---- | -- | ------ |
| scripts/lint.sh | governance/latin-script-allowlist.txt | WIRED (`--rawfile allowtext`, `/dev/null` when absent) |
| ci.yml | scripts/lint.sh | WIRED (`install_args` equals `MISE_TOOLS`; unchanged `--ci --skip zizmor` call) |
| mise.toml | ci.yml / mise.lock | WIRED |
| scripts/test-lint.sh | scripts/lint.sh | WIRED (`run_lint <dir> latin-script`) |

## Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Real tree passes | `mise x -- scripts/lint.sh latin-script` | exit 0 | PASS |
| Step order | `mise x -- scripts/lint.sh --list` | latin-script is eighth | PASS |
| Fixture detection, path, binary, UTF-8, untracked | throwaway repo in the scratchpad with `LINT_ROOT` | as expected | PASS |
| Allowlist hygiene | same fixture | five distinct error messages, then pass with a valid list | PASS |
| Shell test suite | `mise x -- bash scripts/test-lint.sh` | 217 passed, 0 failed | PASS |
| Tool lists equal | `scripts/lint.sh --print-tools` against ci.yml | equal | PASS |
| Vocabulary and spelling | `scripts/lint.sh typos vale` | pass | PASS |

## Anti-Patterns

No TODO, FIXME or XXX debt markers or stubs were seen in the step code. The step is a full implementation, not a placeholder.

## Not Verified Here

- Gradle checks (`spotlessCheck`, `checkToolingInventory`, `checkClaudeAskRules`) were not run, as instructed. SUMMARY claims BUILD SUCCESSFUL; treat that as the executor's claim only.
- The full 12-step `scripts/lint.sh` run was not repeated; the latin-script step, typos, vale and the shell test suite were each run directly.
- The `governance-approved` PR label is a ship-time concern, not a code property.

## Verdict

The goal is achieved. A working, pinned, tested and documented `latin-script` step exists. It catches letters in file contents and names. It handles binary and non-UTF-8 files and enforces a self-pruning allowlist. The planning-artifacts scope decision is made and recorded, and the todo is closed with an outcome. No gaps were found. The working tree has no changes to tracked files; the only untracked or modified paths are the other items' SUMMARY files and BATCH.json.

---

_Verified: 2026-12-12_
_Verifier: Claude (gsd-verifier)_
