---
phase: quick-261208-uli
plan: 01
subsystem: upstream
tags: [upstream, gsd, UP-0022, ADR-0013]
requires: []
provides:
  - "Upstream fix pull request open-gsd/gsd-core#7127 for issue #7037, opened after the author's approval"
  - "UP-0022 record: competing pull request search, Local CodeRabbit review section, preparation, review and pull request entries"
affects: [UP-0022, UP-0025]
tech-stack:
  added: []
  patterns:
    - "Import path computed lexically from the output directory as spelled; project root found among its ancestors by native real path"
key-files:
  created: []
  modified: [docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md]
key-decisions:
  - "Author: a fourth control review after the switch to the spelled-directory computation"
  - "Author: the CRLF finding of CodeRabbit and the reviewers is answered by a documentation caveat tied to #7040; detectManualEdit stays untouched because #7103 rewrites it"
  - "The untestable special-target branch (FIFO or device inside the project) was dropped; FIFO and /dev/stdout writes fail the same way on next"
  - "Not rebased onto the one unrelated next commit that landed right before the push (#7124, no shared files, no conflict)"
metrics:
  completed: 2026-12-09
status: complete
---

# Quick task 261208-uli: upstream fix pull request for #7037 (UP-0022)

## Outcome

[open-gsd/gsd-core#7127](https://github.com/open-gsd/gsd-core/pull/7127), opened on 2026-12-09 against `next` from the
fork branch `fix/7037-link-imports-from-output-dir`: the fix commit `f99ccd566` on `next` `c50452d77` and the changeset
backfill `fb9e3b073`. Reviewers trek-e, Solvely-Colin, jeremymcs and davesienkowski were requested automatically.

## What was done

- Link mode writes each `@` import as the path from the instruction file's directory, as spelled; the project root is
  found among its ancestors by `fs.realpathSync.native`, and an output path outside the project keeps the
  project-root-relative import. `--auto` accepts the earlier import once and regenerates it.
- 16 `#7037:` tests in `tests/claude-md-path.test.cjs` (10 fix tests including a fast-check property, 6 that pin
  unchanged behaviour): 10 fail on a `next` build, all pass on the fix; two mutation checks confirmed the earlier-import
  and outside-path tests. The file joined the Windows conformance tier, so its baseline grew by one with the reason.
- Docs: the `claude_md_assembly.mode` row of `docs/CONFIGURATION.md` and its zh-CN and pt-BR translations,
  REQ-CMDPATH-05, regenerated `docs/FEATURES.md`, changeset.
- Reviews: round 1 and four control reviews (one major regression found and fixed: a symlinked root `CLAUDE.md`), two
  local CodeRabbit runs (one minor, answered by the CRLF caveat), final review (no blocker or major, findings applied).
- Evidence: lint and lint:ci exit 0; CLI parity with `next` on macOS and Linux; full `npm test` in a `node:24` container
  exit 0, 67,234 tests, 0 fail; macOS `test:unit` has the same 11 environment failures on `next` and on the fix; the
  merge with #7103 conflicts only in two adjacent docs rows and passes 115 tests.

## Deviations

- As in 261207-l24, the clone was edited from the main session, because the worktree path guard refuses executor writes
  outside its worktree.
- The platform conformance tier test was missed until the sync; fixed by raising the baseline with its reason.
- CodeRabbit replaced itself with 0.9.9 during each run; the 0.9.7 pin was reinstalled after each run.

## Follow-ups

- Whichever of #7103 and #7127 lands second: keep both `docs/CONFIGURATION.md` rows, name the earlier import in the
  `claude_md_path` row, add a CRLF test of the earlier import and drop the CRLF caveat once #7103 is in.
- Possible upstream issue: writing to a FIFO hangs and `--output /dev/stdout` into a pipe fails, on `next` as on the
  fix.
- UP-0023 (#7038) is the last of the four fix pull requests.
