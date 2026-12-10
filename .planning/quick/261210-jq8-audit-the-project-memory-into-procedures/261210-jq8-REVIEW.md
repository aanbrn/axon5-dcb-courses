---
phase: quick-261210-jq8-audit-the-project-memory-into-procedures
reviewed: 2026-12-10T17:30:00Z
depth: standard
files_reviewed: 35
files_reviewed_list:
  - scripts/lint.sh
  - scripts/test-lint.sh
  - scripts/doctor.sh
  - scripts/test-doctor.sh
  - .github/workflows/ci.yml
  - lefthook.yml
  - .gitignore
  - .claude/settings.json
  - governance/governed-paths.txt
  - governance/gsd-capabilities/reconcile-knowledge/capability.json
  - .claude/skills/reconcile-knowledge/SKILL.md
  - .claude/skills/upstream-contribution/SKILL.md
  - .claude/skills/orchestrate-gsd/SKILL.md
  - .claude/skills/verify-touched-modules/SKILL.md
  - .claude/CLAUDE.md
  - docs/tooling.md
  - docs/adr/0001-workflow-permissions-and-required-checks.md
  - docs/adr/0004-gsd-configuration.md
  - docs/adr/0013-upstream-records-and-workaround-markers.md
  - docs/adr/0014-claude-code-skills-and-mcp-servers.md
  - docs/adr/0019-prose-linting-and-spell-checking.md
  - docs/templates/upstream-record.md
  - .github/CONTRIBUTING.md
  - .planning/REQUIREMENTS.md
  - .planning/knowledge-reconciliation.md
  - .planning/seeds/SEED-261128-fjg-mise-tasks-as-developer-entry-points.md
  - .planning/todos/pending/2026-12-10-add-a-lint-step-that-flags-non-english-text-in-tracked-files.md
  - .planning/todos/pending/2026-12-10-check-whether-gsd-query-commit-skips-file-deletions.md
  - .planning/todos/pending/2026-12-10-extract-the-learnings-of-phases-1-2-and-3-before-planning-ph.md
  - .planning/todos/pending/2026-12-10-plan-phase-4-and-review-its-plans-with-codex.md
  - .planning/todos/pending/2026-12-10-survey-agent-skills-with-an-architecture-track-and-a-b-trial.md
  - .planning/quick/261210-jq8-audit-the-project-memory-into-procedures/261210-jq8-RESEARCH.md
  - .planning/quick/261210-jq8-audit-the-project-memory-into-procedures/261210-jq8-PLAN.md
  - .planning/quick/261210-jq8-audit-the-project-memory-into-procedures/261210-jq8-SUMMARY.md
  - .planning/quick/261210-jq8-audit-the-project-memory-into-procedures/261210-jq8-CONTEXT.md
findings:
  critical: 1
  warning: 5
  info: 6
  total: 12
  necessity: 1
status: issues_found
---

# Quick task 261210-jq8: Code Review Report

**Reviewed:** 2026-12-10T17:30:00Z
**Depth:** standard
**Files Reviewed:** 35
**Status:** issues_found

## Summary

Diff `bcbb56f5..HEAD` of `gsd/phase-4-knowledge-reconciliation`. The executable changes were the main focus. The
reconciliation log in scope cites the planning artifacts of the task (RESEARCH, PLAN, SUMMARY), so they were scanned for
personal facts too.

Verified mechanically:

- `shellcheck` passes on all four scripts.
- `scripts/test-lint.sh` passes (104/104) and `scripts/test-doctor.sh` passes (445/445) under macOS bash 3.2.57.
- `actionlint` and `zizmor --offline` find nothing in `ci.yml`.
- `editorconfig-checker` applies the `Exclude` list of `.editorconfig-checker.json` to explicit file arguments, so the new
  lefthook job behaves as its comment says.

Parity of `scripts/lint.sh` with the eleven removed CI steps holds:

- The same commands run in the same order.
- `pipefail` is stricter than the old default `bash -e` shell, never weaker.
- `--ci` never reaches a skip branch.
- The token never reaches a log.

The defects are elsewhere:

- One blocker: committed planning artifacts carry personal facts about the author, and the new reconciliation log points
  to that table as its record.
- The claim "the job token reaches zizmor only, no other tool sees it" is false in two ways. It is repeated in five
  places.
- The new doctor check can abort the whole doctor run, gives a fix that cannot work for one status, and can report "ok"
  while the hook does not render.

## Critical Issues

### CR-01: Committed planning artifacts carry personal facts about the author, and the reconciliation log cites them as the approved table

**File:** `.planning/knowledge-reconciliation.md:10-11`, `.planning/quick/261210-jq8-audit-the-project-memory-into-procedures/261210-jq8-RESEARCH.md:77,83,95,107`, `261210-jq8-PLAN.md:724`, `261210-jq8-SUMMARY.md:297` (untracked, about to be committed by the quick workflow's docs commit)
**Issue:** The new log section says "The approved table is Q1 of `...261210-jq8-RESEARCH.md`". That table is tracked on
this branch and would reach `main` with the squash merge. Four of its rows (2, 8, 20 and 32) state personal facts about
the author, which the repository rules keep out of tracked files (CLAUDE.md constraints, the task's own CONTEXT.md and
the rules of the `reconcile-knowledge` skill). `PLAN.md:724` and `SUMMARY.md:297` repeat one of them, which the
follow-up commit `aa5db37c` removed from the skill on purpose, so these copies defeat that fix.

The pointer also contradicts the procedure this task introduces:

- `reconcile-knowledge/SKILL.md:90` says "Show one table in the chat and never commit it".
- `SKILL.md:132` and the log's own preamble say the log "names only the memories that are routed out of memory, never one
  that stays". The cited table names and summarises all ten memories that stayed: rows 2, 5, 7, 8, 17, 20, 24, 32, 35
  and 1.

**Fix:** Before the push, in one new commit (the squash merge drops the history from `main`):

- Remove the Q1 pointer from the log. Replace it with "The first reconciliation: a one-off audit of all memories; the
  approved table stayed in the chat."
- In `261210-jq8-RESEARCH.md`, delete the rows of route (d) and row 1. Alternatively, replace the whole Q1 table with the
  counts and the 30 routed-out names already in the log.
- Delete the personal clause in `PLAN.md:724`.
- Reword `SUMMARY.md:297` so that it records only the CLA requirement.
- Re-grep the task directory for personal facts.

## Warnings

### WR-01: "The job token reaches zizmor only, no other tool sees it" is false on the runner, and the change widens the token's exposure

**File:** `.github/workflows/ci.yml:456-461`, `scripts/lint.sh:17-18,189-195`, `docs/tooling.md:297-298`, `docs/adr/0001-workflow-permissions-and-required-checks.md:49`
**Issue:** Before this change, `GH_TOKEN` was in the environment of the zizmor step only. No process of the other ten
checks had it in its ancestry. Now the step env puts it into the runner's step shell and into the initial environment of
`lint.sh`.

`unset GH_TOKEN GITHUB_TOKEN` (lint.sh:194) removes the token from what bash exports to children. It does not remove it
from `/proc/<pid>/environ` of the step shell or of `lint.sh` itself. Every later tool runs as the same uid and can read
those files: `npm:renovate` with its dependency tree, `pipx:reuse`, and every tracked `scripts/**/test-*.sh` through
`shell-tests`. The job has `contents: read` only, so the impact is low, but the documentation claims an isolation that
does not exist. The claim appears in ci.yml:458, lint.sh:17, tooling.md:297, ADR-0001:49 and test-lint.sh:6.
**Fix:** Either restore the isolation, or make the documentation true.

- **Restore the isolation (preferred).** Run two workflow steps: `scripts/lint.sh --ci zizmor` with
  `env: GH_TOKEN: ${{ github.token }}`, then `scripts/lint.sh --ci $(scripts/lint.sh --list | grep -vx zizmor)` without
  the token. Extend `test-lint.sh` so that the two steps together cover exactly `--list`.
- **Keep one step.** Reword every occurrence to "the script hands the token only to zizmor's environment; other processes
  of the step can still read it from the step's process environment".

### WR-02: The token is not unset when zizmor is not selected, so a local run passes it to every tool

**File:** `scripts/lint.sh:189-195,308`
**Issue:** `resolve_token` runs only under `if is_selected zizmor`. A local `GH_TOKEN=... mise x -- scripts/lint.sh
shell-tests` or `... typos vale` keeps `GH_TOKEN` and `GITHUB_TOKEN` exported to every tool and test script. That
contradicts the header promise "reaches zizmor only" (lint.sh:17-18) and docs/tooling.md:297. The tests miss it, because
`test-lint.sh:306-309` checks "every other tool sees none" only in a run that selects zizmor, and the fixture shell tests
never log the token.
**Fix:** Split the reading from the scrubbing:
```bash
# in main, before any step runs, unconditionally:
if is_selected zizmor; then resolve_token; fi
unset GH_TOKEN GITHUB_TOKEN
```
Then add a test case: `EXTRA_ENV='GH_TOKEN=x' run_lint "$D" actionlint shell-tests`, asserting `[token=]` on actionlint.
Have the fixture `test-ok.sh` log `${GH_TOKEN:+yes}`.

### WR-03: The gsd-capabilities check aborts the whole doctor run on a list element that is not an object

**File:** `scripts/doctor.sh:542-553`
**Issue:** The guard only checks `type == "array"`. The row lookup then runs `.[] | select(.id == $id ...)`, which exits
5 on any non-object element. A test reproduced it: `["x",{...}]` gives "Cannot index string with string \"id\"" and rc=5.
`row=$(...)` is a plain assignment under `set -euo pipefail` (doctor.sh:30), and `check_gsd_capabilities` is not called
in a condition. So errexit terminates `doctor.sh` before the remaining checks and the summary. The header comment says
the check "warns and never fails". The input comes from another program, which is a trust boundary.
**Fix:** Make the guard and the lookup total:
```bash
! "$jq" -e 'type == "array" and all(.[]; type == "object")' >/dev/null 2>&1 <<<"$list"
...
row=$("$jq" -c --arg id "$id" '[.[] | objects | select(.id == $id and .scope == "project")] | first // empty' <<<"$list") || row=''
```
Add a test-doctor case with `'["x"]'` that asserts exit 0 and a `warn  gsd-capabilities:` line.

### WR-04: For status `incompatible` the check prints an install command that cannot succeed

**File:** `scripts/doctor.sh:558-564`, `docs/tooling.md:441-444`
**Issue:** `capability list` sets `status: "incompatible"` with `reason: null` when the host GSD version leaves
`engines.gsd` (capability-command-router.cjs:600-601). The manifest pins `">=1.24.0 <1.25.0"` on purpose. The next GSD
minor update therefore yields "reconcile-knowledge is incompatible for this checkout (no reason given)". The suggested
fix `capability install ... --yes` then fails, because the lifecycle enforces the same engines gate at install
(capability-lifecycle.cjs:847). This is the exact moment that tooling.md step 4 of the GSD update ("Run
`scripts/doctor.sh` until `gsd` and `gsd-capabilities` report ok") relies on the doctor.
**Fix:** Branch on the status:
```bash
case $status in
incompatible)
  report warn gsd-capabilities "$id does not accept the installed GSD version (engines.gsd), so its ship:pre hook does not fire" \
    "raise engines.gsd in governance/gsd-capabilities/$id/capability.json after checking loop render-hooks ship:pre --raw, then: $update_fix" ;;
*) report warn ... "$install_fix" ... ;;
esac
```
Add a test-doctor case for `incompatible`.

### WR-05: "installed, consented and active" is decided from `capability list`, which ignores the runtime activation that `render-hooks` uses

**File:** `scripts/doctor.sh:541-577`
**Issue:** `loop render-hooks` renders a hook only when the runtime state has `active === true` (loop-resolver.cjs:149-162).
That state becomes false when the capability is config-disabled, for example by `capability disable reconcile-knowledge`
or `capability set --off`. `capability list` derives `status` from the ledger, the consent and the engines only, so it
still reports `active` in that case. The doctor then prints "ok ... active for this checkout" while the ship:pre
contribution is silently absent, which is the failure the check exists to catch. docs/tooling.md and ADR-0004 present
`render-hooks` as the ground truth.
**Fix:** After the list row passes, confirm the runtime state. Either read `capability state` and require `.active == true`
for the id, or check that `loop render-hooks ship:pre --raw` lists a hook with `capId == $id`. Warn with
`capability enable $id --scope project` when the capability is disabled.

## Info

### IN-01: Stale wording, "the command of the Lint job's step of the same name, byte for byte"

**File:** `scripts/lint.sh:98`, `docs/tooling.md:287-288`
**Issue:** The job no longer has per-check steps. `step_eol` is not byte-for-byte either: it has no `trap` and uses
explicit cleanup and a status variable. `step_zizmor` adds the token and offline branches.
**Fix:** Change the wording to "each step holds the command that the Lint job used to run as a separate step (before
2026-12-10)", or drop the "byte for byte" claim.

### IN-02: The eol temp index leaks on an interrupt

**File:** `scripts/lint.sh:150-159`
**Issue:** The old CI step removed the temp file with `trap ... EXIT`. Now a Ctrl-C during `git add --renormalize`
leaves a copy of the index in `$TMPDIR`.
**Fix:** Set `trap 'rm -f "$temp_index"' EXIT INT TERM` inside the subshell, or put the `mktemp` result in a global that a
top-level EXIT trap removes.

### IN-03: Explanatory CI comments were dropped instead of moved

**File:** `.github/workflows/ci.yml:456-461` (removed lines of `git show bcbb56f5:.github/workflows/ci.yml`), `scripts/lint.sh:126-132,169`
**Issue:** Two removed comments did not move into `lint.sh`:

- The typos and Vale comment: "reads only `_typos.toml` / `.vale.ini` ... nothing is downloaded at lint time (ADR-0019)".
- The second half of the compose comment: "every other variable has a default. Fails on an unresolvable include, a
  missing variable or a schema error".

**Fix:** Carry both comments into `step_typos`, `step_vale` and `step_compose`.

### IN-04: The new-skill checklist in reconcile-knowledge is a partial copy of the tooling.md checklist

**File:** `.claude/skills/reconcile-knowledge/SKILL.md:97-102`, `docs/tooling.md` ("Adding a project skill")
**Issue:** The skill says it follows the checklist of `docs/tooling.md`, then lists only five items. It omits the
AIDEV-02 and AIDEV-03 lines of `REQUIREMENTS.md`, the single-line description rule (UP-0024) and the marker-only
regeneration of the Project Skills table (UP-0022, UP-0023). An agent that follows the skill misses them.
**Fix:** Replace the list with a pointer to the tooling.md paragraph, or copy it completely.

### IN-05: The doctor says "older than its source" for any difference

**File:** `scripts/doctor.sh:572-574`
**Issue:** `cmp` detects any difference, including a locally edited installed copy. The ADR-0004 spike shows such an
edit also makes the row inactive. The message asserts an age it never checked.
**Fix:** Change it to "the installed copy of $id under .gsd/capabilities differs from its source".

### IN-06: Generality without instantiation: `binary_of` returns a "space-separated" list that never holds more than one binary

**File:** `scripts/lint.sh:66-80,201`
**Category:** necessity
**Issue:** Every `binary_of` arm echoes exactly one name or nothing (lines 70-78). The comment "space-separated" and the
unquoted word-splitting loop `for bin in $(binary_of "$id")` exist for a multi-binary step that does not exist.
**Fix:** Return a single name and test `[[ -n $bin ]] && ! command -v "$bin"`. Or keep it and note which planned step
needs several binaries.

---

_Reviewed: 2026-12-10T17:30:00Z_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
