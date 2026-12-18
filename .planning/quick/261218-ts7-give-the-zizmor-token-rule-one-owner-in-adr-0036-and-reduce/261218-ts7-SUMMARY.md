---
phase: quick-261218-ts7
plan: 01
subsystem: ci
tags: [adr-0036, adr-0029, zizmor, github-token, lint]
requires: []
provides:
  - "ADR-0036 states the script's part of the zizmor token rule and names its tests"
  - "docs/tooling.md and the scripts/lint.sh header point to ADR-0036 for the token rule"
affects: [docs/adr/0036-one-lint-script-for-local-and-ci-runs.md, docs/tooling.md, scripts/lint.sh]
actuals:
  tasks: 2
  commits: 2
plan_head_before: d6284c299416cc684ba521c0ac7999799b051dfe
plan_head_after: f9d0e80997cbe76f79893bb95405cdd3c75d5aaf
tech-stack:
  added: []
  patterns: ["one owner per rule (ADR-0029 Rule 2): the owner states it, the copies point to it"]
key-files:
  created: []
  modified:
    - docs/adr/0036-one-lint-script-for-local-and-ci-runs.md
    - docs/tooling.md
    - scripts/lint.sh
    - .planning/todos/completed/2026-12-18-give-the-zizmor-token-rule-one-owner.md
key-decisions:
  - "ADR-0036 owns how the script keeps the token from every tool but zizmor; ADR-0001 keeps the permission principle"
  - ".github/workflows/ci.yml stays unchanged: its comment is already a pointer"
requirements-completed: []
duration: 20min
completed: 2026-12-18
status: complete
---

# Phase quick-261218-ts7 Plan 01: Give the zizmor token rule one owner Summary

**ADR-0036 now states the script's whole part of the zizmor token rule (read only for zizmor, never printed, both variables removed on every run, value handed to zizmor alone) with its tests named in the Confirmation, and the tooling page and the `scripts/lint.sh` header point to it.**

## Performance

- **Duration:** about 20 min
- **Completed:** 2026-12-18
- **Tasks:** 2
- **Files modified:** 4 (three of the rule, plus the todo move)

## Accomplishments

- ADR-0036: one new Decision Outcome bullet after the two-step bullet, the Confirmation sentence extended with the token
  cases of `scripts/test-lint.sh`, a dated update note naming 261218-ts7, and `date` moved to 2026-12-18. No base line
  outside the Confirmation was lost, none outside the Decision Outcome, the Confirmation and More Information was added,
  and the ADR gained no Markdown link (still four).
- `docs/tooling.md`: the bullet The token is one two-line pointer with the ADR-0036 link, and the shell-tests sentence
  keeps its reason (no test sees a token) with "(see **The token** above)". Five base lines changed, nine diff lines.
- `scripts/lint.sh`: the two header lines of the token paragraph became one line that names zizmor and ADR-0036.
  Every line from `set -euo pipefail` on is byte for byte the base, and `--help` prints the line.
- `.github/workflows/ci.yml`: unchanged (see the notes).
- The todo moved to `.planning/todos/completed/` with an Outcome note.

## Task Commits

1. **Task 1: ADR-0036 states the script's part, the tooling page and the header point to it** - `ea064d87` (docs)
2. **Task 2: close the todo with its Outcome** - `f9d0e809` (docs)

This SUMMARY is left uncommitted for the orchestrator, as the dispatch says.

## Fact map

What the places stated at base (`d6284c29`), and where each fact lives now.

| Fact at base | Stated in | Lives now in |
| --- | --- | --- |
| The script reads a token only when zizmor is selected | tooling bullet The token; lint.sh header | ADR-0036 Decision Outcome, new bullet; the code (`main`: `if is_selected zizmor; then resolve_token; fi`) |
| The script never prints the token | tooling bullet The token | ADR-0036 new bullet; the "never printed" cases of `scripts/test-lint.sh`, named in the Confirmation |
| `GH_TOKEN` and `GITHUB_TOKEN` are removed from the environment on every run, so no tool inherits them | tooling bullet The token; tooling shell-tests sentence; lint.sh header | ADR-0036 new bullet; the code (`unset GH_TOKEN GITHUB_TOKEN`); the in-code comment above it |
| Only zizmor receives the value | tooling bullet The token; lint.sh header | ADR-0036 new bullet, plus the pointer sentence of the tooling page and the lint.sh header (the one fact their readers need); the code (`step_zizmor`) |
| The token is read from `GH_TOKEN`, `GITHUB_TOKEN` or `gh auth token` | tooling bullet The token; lint.sh header token paragraph | the Local fallbacks bullet of the tooling page and the Local fallbacks entry of the header (both already stated it); `resolve_token` |
| No test sees a token, so neither variable is a decoy | tooling shell-tests sentence | the same sentence, reason kept; the mechanism is behind "(see **The token** above)" and in ADR-0036 |
| ADR-0036 says where CI places the token | lint.sh header | ADR-0036 Decision Outcome (the two-step bullet, unchanged); the header's pointer says ADR-0036 decides how no other tool gets one; the tooling `--ci` bullet still says ADR-0036 decides where the job token goes |
| Only the zizmor step gets the job token, as ADR-0036 decides | `ci.yml` comment | the same comment, unchanged |

No fact lives nowhere, so no `fix(261218-ts7)` commit was needed.

## Places that state the token rule

`git grep -n -i -E 'GH_TOKEN|GITHUB_TOKEN|job token|github\.token'` on the final tree, read in context.

- **Owner and principle:** `docs/adr/0036-one-lint-script-for-local-and-ci-runs.md` (Context line 17, Decision Driver
  line 26, Considered Option lines 33 and 92, the two-step bullet line 47, the new bullet lines 51-54, the Confirmation
  line 74, More Information line 110) and `docs/adr/0001-workflow-permissions-and-required-checks.md:41` (the principle,
  in its amendment of 2026-12-10). The Context and the Drivers of ADR-0036 cite the principle as the reason for the
  decision, as base did. Todo that handles a copy: none.
- **Pointers:** `docs/tooling.md:333` (bullet The token), `docs/tooling.md:331` (the `--ci` bullet clause that ADR-0036
  decides the split and where the job token goes, unchanged), `scripts/lint.sh:37` (header), `.github/workflows/ci.yml:481`
  (comment, unchanged).
- **Facts about their own line or block, not copies:** `scripts/lint.sh` lines 157 (`GH_TOKEN=$TOKEN zizmor`), 161 (the
  `--ci` error text), 164 and 166 (the offline notice and reason), 1089 (decoy list comment), 1136 and 1138 (`resolve_token`
  and its comment), 1276-1277 (`main`); the `GH_TOKEN:` line of the zizmor step (`ci.yml:484`); the Governance bullet
  of the tooling page (`docs/tooling.md:460`, what `scripts/test-lint.sh` checks); the Local fallbacks bullet of the
  tooling page (`docs/tooling.md:325`) and the header's Local fallbacks entry (`scripts/lint.sh:33`), which list where a
  token is read from. Todo that handles a copy: none (see the finding in the review).
- **Tokens of other workflows and scripts, which follow other rules:** `governance.yml:38`, `scorecard.yml:55`,
  `settings-drift.yml:45,49`, `scripts/ci/wait-for-wrapper-validation.sh` (36, 102), `scripts/ci/test-wait-for-wrapper-validation.sh`
  (142, 151, 373), `scripts/governance/list-pr-files.sh:12`.
- **Shell tests:** `scripts/test-lint.sh`, 39 hits: the header (9-14), the fake tool and its log (55-70, 201, 736-764) and
  the token cases (345-351, 393-444, 492-566, 1212, 1598, 1610). They test the rule and own nothing.
- **Planning history:** 213 hits in 70 files under `.planning/`: 2 phase directories (7 hits in phase 01, 5 in phase 02),
  32 quick-task directories (5 hits at most), 2 quick-batch directories and the todos (3 hits in the completed ones, 1 in
  this item's own todo, now moved). They are records and are not edited.

## ADR-0029 review

The three questions, each answered on the committed text. A "no" is a finding, and none of them says whether a text is
clear.

**ADR-0036** (purpose: records how one script serves both the local run and the `lint` job, and keeps the job token in
the zizmor step).
1. One purpose and one reason to change: yes. The new bullet is the script's token handling, which changes with the
   script.
2. Every rule written only here: yes. Against the amendment of ADR-0001, the new bullet states the script's part (when it
   reads a token, that it never prints it, that it removes both variables, that it passes the value to zizmor alone, in
   the job and in a local run). It does not restate ADR-0001's principle that the job token is in the environment of the
   zizmor step only; one clause ("no other tool, not even an npm package or a shell test, gets a token") names the
   effect of the script's removal and echoes the words of ADR-0001 for that principle. The Context and the Drivers cite
   the principle as the reason, as they did at base, which Rule 4 of ADR-0029 allows.
3. Every link points to an owner: yes. ADR-0001 owns the principle, ADR-0015 the governed path, and the tooling page the
   fallback list. The new bullet and the update note add no link.

**docs/tooling.md, the two changed places** (purpose: tell the reader of the page who receives the token, and why no
shell test sees one).
1. Yes: the bullet The token has one purpose, and the shell-tests sentence keeps its own reason.
2. Yes. The bullet states the one fact its reader needs (only zizmor receives a token, locally and in the job) and links
   the owner for the mechanism. The Local fallbacks bullet keeps the token sources, which the page owns together with
   the fallback conditions (ADR-0036 sends the reader there).
3. Yes: the one new link goes to ADR-0036, the owner, with the anchor that the section intro already uses.

**scripts/lint.sh header** (purpose: the `--help` text of the script).
1. Yes.
2. The token paragraph: yes, it names zizmor as the receiver and ADR-0036 as the owner, with no variable and no
   mechanism. **No for the Local fallbacks entry**, which lists the three fallbacks and the token sources that the
   Local fallbacks bullet of the tooling page owns. Finding, outside this todo: reduce that entry to the notice each
   fallback prints and a pointer to the tooling page, or keep it as the `--help` reader's text on purpose and record
   that. No pending todo covers it.
3. Yes: the header cites ADR-0036 as a plain-text ID and links nothing.

**.github/workflows/ci.yml comment, unchanged** (purpose: say why the `lint` job has two steps).
1. Yes.
2. Yes. Its sentences describe the two steps below it (what each runs, that `--ci` never skips, that a test keeps the
   union equal to the step list), which is a fact about the block it sits on (ADR-0029, Scope and owner). The one
   sentence of the rule says that only the zizmor step gets the job token and names ADR-0036 as the decider, which is a
   pointer.
3. Yes: plain-text citation only, no link.

## Decisions Made

- `ci.yml` stays as it is (D-03): the comment is already the pointer the todo asks for, in the fewest words that warn a
  maintainer away from giving the other step the token. An edit would change a governed path for no reader.
- The new ADR-0036 bullet lists no token source and adds no link: the tooling page owns the fallback and its
  condition, and ADR-0001 owns the principle.

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

None.

## Notes for the orchestrator

- **STATE.md:** close the todo line "Give the zizmor token rule one owner" and add the quick-task row for 261218-ts7.
  This item did not touch STATE.md, ROADMAP.md or BATCH.json.
- **Governance:** `scripts/lint.sh` is a governed path, so the pull request needs the `governance-approved` label. Its
  change is one header comment line (two deleted, one added) and no code line. The governed diff to read is
  `git diff d6284c29...HEAD -- scripts/lint.sh`.
- **ci.yml:** not edited, for the reason above. The test of Task 1 confirms the comment still reads "Only the zizmor step
  gets the job token, as ADR-0036 decides." and that the file has no diff against the base.
- **Siblings:** the worktree was based on `d6284c29`, so no sibling (261218-ts1, -ts2, -ts9) had merged into what this
  item read. 261218-ts9 edits the Reviews section of `docs/tooling.md`, and this item touched only the bullet The token
  and the shell-tests sentence of the section Lint, so a textual conflict is unlikely.
- **checkAdrs:** the report `build/reports/governance/adrs.txt` has 0 lines, so no problem.
- **zizmor:** the full lint ran zizmor online (`14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`), with a token from
  the local `gh auth token`. No token or zizmor output is pasted here.
- **Finding outside this item:** the Local fallbacks entry of the `scripts/lint.sh` header restates the fallback list of
  the tooling page (ADR-0029 question 2, see the review). It is a header comment of a governed script, so a change needs
  its own todo.

## Verification

All on commit `ea064d87` for the three files and on `f9d0e809` (final HEAD) for the rest, from the worktree root.

- Task 1 verify lines (25 region and diff checks on ADR-0036, the token bullet and the header; saved as a script in the
  scratchpad): every line printed its expected value on the working tree that became `ea064d87` (5 Decision Outcome
  bullets, 4 Markdown links, 0 lost and 0 added base lines, 5 deleted and 4 added lines on the tooling page, 2 deleted and
  1 added on `scripts/lint.sh`, the code from `set -euo pipefail` on unchanged, `--help` prints `The token:`, `ci.yml`
  has no diff).
- `mise x -- ./gradlew checkAdrs --console=plain`: BUILD SUCCESSFUL, report with 0 lines (on `f9d0e809`).
- `mise x -- ./gradlew spotlessCheck checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  BUILD SUCCESSFUL (on `ea064d87` content, and again on `f9d0e809`, where the tasks were up to date).
- `mise x -- bash scripts/test-lint.sh`: exit 0, `410 passed, 0 failed` (on the `ea064d87` content).
- `mise x -- scripts/lint.sh actionlint shellcheck editorconfig typos vale latin-script link-cycles`: exit 0,
  `7 steps, 7 passed, 0 failed, 0 skipped, 0 partial`.
- `mise x -- scripts/lint.sh`, in full, on `f9d0e809`: exit 0, `14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`
  (zizmor online).
- Qodana did not run: no Kotlin or Gradle file changed.
- Scope: the commits changed only the three planned files and the todo move.

## Self-Check: PASSED

- ADR-0036, `docs/tooling.md`, `scripts/lint.sh` and the completed todo exist and carry the changes above.
- Commits `ea064d87` and `f9d0e809` are on the branch; `git rev-list --count d6284c29..HEAD` is 2.
