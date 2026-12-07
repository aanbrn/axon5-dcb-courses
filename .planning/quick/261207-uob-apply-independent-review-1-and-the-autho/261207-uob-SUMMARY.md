---
phase: quick-261207-uob
plan: 01
subsystem: upstream-records
tags: [upstream, gsd, map-codebase, independent-review, ADR-0013]
requires: [261207-thx]
provides:
  - "UP-0027 record with the evidence of review 1, the author decisions of 2026-12-07 and the revised verbatim Bug Report draft"
affects: [docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md]
key-files:
  modified:
    - docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md
decisions:
  - "Review 1 applied in full: no finding was wrong; three details differ from the review and are recorded"
  - "The draft ends with a PR offer and the footer; the issue is posted once the author approves, without waiting for #7103"
metrics:
  duration: "about 1 hour 10 minutes"
  completed: "2026-12-07"
status: complete
commits: 3
plan_head_before: 4a87fd4e73606e1218155f132c17920ef8d738c2
plan_head_after: ccfcddc398d3995eef4968a576796c8d5d255bfb
actuals:
  tokens: 14000
  tasks: 3
  commits: 3
---

# Phase quick-261207-uob Plan 01: Apply independent review 1 to the UP-0027 draft Summary

Review 1 applied to the UP-0027 record and its Bug Report draft: the draft now states the order that triggers the defect
(mapping after `/gsd-new-project`) with its four real paths, narrows the promise to the Stack fallback text, proposes
three additive options from the smallest with the `--auto` re-map limit proved by a probe on 1.24.0 and on the #7103
head, and is 9192 characters (11466 before). Nothing was published.

## Commits

| Task | Commit    | Subject                                                                                      |
| ---- | --------- | -------------------------------------------------------------------------------------------- |
| 1    | `1067c7b` | docs(upstream): record the author decisions for the map-codebase draft                       |
| 2    | `ff1e96c` | docs(upstream): verify review 1 against upstream and record the evidence for the map-codebase draft |
| 3    | `ccfcddc` | docs(upstream): rewrite the map-codebase draft after independent review 1                    |

Worktree `/Users/afanasyev/Development/axon5-dcb-courses/.claude/worktrees/agent-a80d6cd17218a7916`, branch
`worktree-agent-a80d6cd17218a7916`, base `4a87fd4e73606e1218155f132c17920ef8d738c2`.

## What changed per finding

| Finding                              | Disposition | Where                                                                                         |
| ------------------------------------ | ----------- | --------------------------------------------------------------------------------------------- |
| Major 1, entry point incomplete      | applied     | draft "What happened?" and step 1; record Symptom, Root cause (entry paths with file:line)    |
| Major 2, promise overstated          | applied     | draft title and "What did you expect?"; record Symptom, Root cause (registry row line 24)     |
| Major 3, option gaps                 | applied     | draft "Proposed fix" and "Related"; record step 9, step 10, Root cause, Workaround            |
| Minor 1, "found no documentation"    | applied     | draft "What did you expect?" names `gsd-core/templates/README.md`; Prior reports gains #6787, #6793 |
| Minor 2, workaround as normal step   | applied     | draft Workaround: "which no GSD command does", call verified in step 10                        |
| Minor 3, #7103 limitation            | applied     | draft "Related"; record Root cause                                                            |
| Minor 4, readability                 | applied     | scenario only in "What happened?"; analysis in `<details>`; history and #6159 in "Related"     |
| Minor 5, logs                        | applied     | JSON removed; hash pair and `grep` output kept; generator message line also left out          |
| Nits (3)                             | applied     | "which `map-codebase.md` does not do today"; "byte for byte" and Installation Method unchanged |

No finding was shown wrong. Three details differ from the review and are recorded in the record's disposition:

1. The drift gate advice is at line 58 of the 1.24.0 package (60 on `next`).
2. The review's probe message figures differ from step 9 (other fixture documents); the behaviour is the same.
3. The review's wording "tests that snapshot the generated text" is not supported: a `git grep` of `next` over `tests` finds
   no occurrence of the fallback text (it appears only in `src/profile-output.cts`), so the draft does not claim it.

Additions the review did not ask for: the precondition of the mapping offer (`needs_codebase_map` is `isBrownfield &&
!hasCodebaseMap`, so a repository without code files or a package file gets no offer at all), and this repository's own
order (initial commit holds only `LICENSE`; phases 1 to 3, then the map in `d383b1c`).

## Evidence log (all reads, 2026-12-07)

| Command (abridged)                                                                                  | Result                                                                                           |
| --------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------ |
| `git -C <clone> rev-parse upstream/next`                                                            | `b9c2760a30b378f0d91598ff5b1766e57d2e7d79`                                                       |
| `git grep` on `upstream/next`, `new-project.md`                                                     | 96 `INSTRUCTION_FILE`, 111 Brownfield Offer, 113 auto skip, 115 `codebase-map-offer`, 1156 call |
| `git grep` on `upstream/next`, `steps/codebase-map-offer.md`                                        | 9 "Map codebase first", 10 "Skip mapping", 15 "then return to `/gsd:new-project`"                 |
| `git grep` on `upstream/next`, `src/init.cts`                                                       | 1650 `isBrownfield = hasCode \|\| hasPackageFile`, 1685 `needs_codebase_map`; 1.24.0: 1640, 1675  |
| `src/onboard-projection.cts` 117 to 140 on `next`                                                   | `hasCodeFilesInternal` scans code files to depth 3; `hasPackageFileInternal` at 136              |
| `git grep` on `upstream/next`, `map-codebase.md`                                                    | 33 to 35 `--paths`, 104 and 105 Refresh and Update, 480 `/gsd:new-project`, 485 Re-run mapping   |
| `git grep` on `upstream/next`, `codebase-drift-gate.md`; same on package                            | 60 (package 58) advice, 65 (63) `auto-remap`, 113 (111) `stamp-codebase-map`, 130 (128) `drift_action` |
| `git grep` on `upstream/next`, `plan-phase.md`, `onboard.md`                                        | `plan-phase.md` 601, `onboard.md` 171 (`complete-map-before-new-project`); package identical      |
| `src/gate-codebase-drift.cts` on `next`                                                             | 98 STRUCTURE.md path, 105 `skipped('no-structure-md')`                                           |
| `git grep detectManualEdit` on `next` and on `9b8d3817b0`                                           | `next`: function 364, call 1277; #7103 head: comment 364 to 377, function 378 to 410, call 1325, references 1321 to 1324 |
| `git log -S '/gsd:profile-user' upstream/next -- gsd-core/templates/README.md`                      | `cda42b259` 2026-11-27, `fix(#6787)`, pull request #6793                                         |
| `git grep CLAUDE.md upstream/next -- gsd-core/templates/README.md`; same on package                 | line 24 lists `/gsd:new-project`, `/gsd:profile-user` (identical in 1.24.0)                      |
| `gh issue view 6787 --json ...`                                                                     | closed; labels `bug`, `confirmed-bug`, `needs-triage`; no comments; no map-codebase mention       |
| `gh pr view 6793 --json ...`                                                                        | merged 2026-11-27; no map-codebase mention                                                       |
| `gh pr view 7103 --json headRefOid,state,isDraft,baseRefName`                                       | head `9b8d3817b0cc2005932a45700ba69f9b65304771`, OPEN, not draft, base `next`                    |
| `git grep -l 'Will populate after codebase mapping' upstream/next`; `git grep` over `tests`         | only `src/profile-output.cts`; no test mentions the text                                         |
| scenario + remap probe, 1.24.0 package, default mode                                                | first and second `--auto`: `Generated 2/6 ... Skipped (manually edited): stack, conventions, architecture.`; sha256 unchanged (`eeaf2627...`) |
| scenario + remap probe, #7103 head build, default mode                                              | first `--auto`: `Generated 5/6 sections. Fallback: skills.`; after the later mapping run: `Generated 4/6 ... Skipped (manually edited): conventions.`; sha256 unchanged between the two runs; bullet absent; plain run in a copy adds it |
| link mode, #7103 head build                                                                         | after steps 1 to 3 `3662dadf...` (fallback text); plain run writes three imports (`016fd7c7...`); after the later mapping run `--auto` leaves the sha256 unchanged |
| link mode, 1.24.0 package, `--auto` after step 3                                                    | `Skipped (manually edited): stack, conventions, architecture.`, sha256 unchanged (`3662dadf...`) |
| `node <package>/gsd-core/bin/gsd-tools.cjs generate-claude-md`, and the local install copy          | works without `query`; `Generated 5/6 sections. Fallback: skills.`; a hand-added line was removed |
| `git show --stat 1c02e96`; `git log --diff-filter=A` on `PROJECT.md`, `CLAUDE.md`, `CONVENTIONS.md`; `git log --grep` | initial commit holds only `LICENSE`; `2717e34` 2026-11-22; phases 2 and 3 in `9ae2d94` (2026-11-25) and `d1cfa67` (2026-12-01); map in `d383b1c` (2026-12-06) |

The throwaway worktree of the #7103 head was built with `npm ci --ignore-scripts` and `npm run build:lib` and removed with
`worktree remove --force`. After it, `worktree list` shows the main checkout (on `fix/7040-auto-unedited-sections` at
`9b8d3817b`) and the pre-existing `.cache/gsd-7040/base`; `branch --show-current` prints
`fix/7040-auto-unedited-sections`; `status --short` is empty.

## Gates

- `mise x -- ./gradlew checkUpstreamRecords checkAdrs spotlessCheck --console=plain`: BUILD SUCCESSFUL before each of the
  three commits and on the final HEAD.
- `mise x -- editorconfig-checker`, `typos --isolated --config _typos.toml --force-exclude <record>`,
  `vale --no-global --config .vale.ini <record>` (0 errors, 0 warnings, 0 suggestions) and `reuse lint`: pass before each
  commit. The lefthook pre-commit hook (format, gitleaks, reuse, typos, vale) passed on each commit.
- Plan verify scripts (front matter lines, no open-questions list, decisions paragraph, block shape, self-containment,
  Root cause keys, section checks, no local path, draft content checks, status checks): all at their expected values
  before the commit they belong to.
- Every CI Lint step through the mirror script `ci-lint.sh`, first run on the uncommitted working tree: every step passed
  except `renormalise`, which reports the uncommitted change of the record itself (the step diffs the working tree against
  HEAD; the mirror cannot pass it before the commit), plus an environment warning of `renovate-config-validator` that its
  native `re2` module is missing (it still ended "Config validated successfully"). The final run on the committed HEAD (ccfcddc) ended `rc=0` with every step green, `renormalise` included.
  The renovate `re2` warning was the only output of that step.

## Deviations from Plan

### Commit trailer

The plan (OD-3) names the trailer `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`. The harness attribution rule of
this session names `Claude Sonnet 5.5`, the model that actually ran, so the three commits carry
`Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`. The author may want to reword the trailer when the orchestrator
merges.

### Auto-fixed issues

None beyond the plan. Task 1 was the tracer; its end-to-end gates passed before Task 2 began.

## Known Stubs

None.

## Threat Flags

None. The only external actions were GET reads of GitHub, local runs of the 1.24.0 package and of the built #7103 head in
fresh scratch projects, and a throwaway detached worktree of the clone, removed afterwards.

## Control review hand-off

- Record: `docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md` at `ccfcddc`.
- Draft block: lines 514 to 629 (the `markdown` fence at 514, closing fence at 629); title line 497; status line 444;
  decisions paragraph 447; disposition of review 1 from line 463.
- Finding-to-location map: Major 1 draft "What happened?" and "Steps to reproduce" step 1, record Root cause "Why mapping
  comes after `/gsd-new-project`"; Major 2 title (line 497) and "What did you expect?"; Major 3 "Proposed fix" and the
  `#7040`/`#7103` bullet of "Related", record steps 9 and 10 and the `--auto` limit paragraph of Root cause; Minor 1
  "What did you expect?" and Prior reports; Minor 2 "Workaround (if any)"; Minor 3 "Related"; Minor 4 whole block
  structure; Minor 5 "Error output / logs".
- Facts to re-check first: (1) the four paths and their lines on `next` at `b9c2760a30` (Root cause), especially that a
  repository without code files and without a package file gets no mapping offer (`src/init.cts` 1650 and 1685,
  `src/onboard-projection.cts` 117 to 140); (2) step 9 of the reproduction, the later-mapping probe messages on 1.24.0
  and on the #7103 head; (3) the draft's claim that link mode follows the documents once a plain run wrote the imports
  (step 9, link mode); (4) the workaround call `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` and that a
  hand-added line is lost; (5) #6159 quote and the softened remark; (6) the draft is below 9500 characters (9192).

## Note for the author

The later-mapping limitation is a property of the design of #7103 (a section generated from an older document matches
neither reference of `detectManualEdit`, so `--auto` skips it). The draft states it neutrally in "Related" and in option
2. No change was made to the upstream clone or to #7103.

## Publication

Nothing was published: no issue, comment, reaction, edit, pull request or post. The record keeps `status: "open"`,
`upstream: []` and `reported: null`.

## Self-Check: PASSED

- Record: FOUND `docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md`.
- Commits: FOUND `1067c7b`, `ff1e96c`, `ccfcddc` (ancestors of HEAD).
