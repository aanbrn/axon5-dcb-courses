---
created: 2026-12-20T12:00:00.000Z
title: Reduce scripts/lint.sh to a launcher of separate check scripts
area: ci
severity: minor
files:
  - scripts/lint.sh:3
  - scripts/lint.sh:18-19
  - scripts/lint.sh:32-33
  - scripts/lint.sh:49
  - scripts/lint.sh:52
  - scripts/lint.sh:222-360
  - scripts/lint.sh:362-626
  - scripts/lint.sh:453-589
  - scripts/lint.sh:627-1035
  - scripts/lint.sh:223-227
  - scripts/lint.sh:592-597
  - scripts/lint.sh:1025-1029
  - scripts/lint.sh:1088-1092
  - .github/workflows/ci.yml:457-458
---

## Problem

`scripts/lint.sh` says it launches the lint tools (`:3`), but about 800 of its 1288 lines implement three repository
checks of their own: latin-script (`:222-360`), claude-md (`:362-626`) and link-cycles (`:627-1035`). The claude-md
check is one 135-line function with five jobs (`:453-589`). The step list is written twice (`:18-19` and `:49`);
`MISE_TOOLS` (`:52`) copies the `install_args` of the Lint job (`.github/workflows/ci.yml:457-458`); the header points
to a page that restates its fallbacks (`:32-33`); the temp-dir setup is copied four times (`:223-227`, `:592-597`,
`:1025-1029`, `:1088-1092`). Quick task 261220-ovo added a fourth repository check to `scripts/lint.sh`, the pull
request note check of the renovate step (functions `renovate_notes_awk_program` and `renovate_notes_check`). This breaks
questions 1, 2 and 3 of ADR-0029. ADR-0029 audit T-39.

## Solution

Move the three checks into `scripts/lint/latin-script.sh`, `scripts/lint/claude-md.sh` and
`scripts/lint/link-cycles.sh`, and the note check into `scripts/lint/renovate-notes.sh`, each with its test; `lint.sh`
stays the launcher. Drop the header step list; the Lint job reads the tool list from `lint.sh --print-tools`; drop the
back pointer; split `claude_md_check` into named functions; one `with_work_dir` helper for the temp-dir setup.

Depends on "Write the CLAUDE.md section map and marker grammar in one sourced file". Verification:
`scripts/test-lint.sh` and the new tests, run with `env -i` as the Build Rule requires; `mise x -- scripts/lint.sh`; the
CI Lint job green. Size L.
