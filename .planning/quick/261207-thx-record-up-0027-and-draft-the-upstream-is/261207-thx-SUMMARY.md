---
phase: quick-261207-thx
plan: 01
subsystem: upstream-records
tags: [upstream, gsd, map-codebase, generate-claude-md, bug-report, draft]
requires: []
provides:
  - "UP-0027: open upstream record for GSD `/gsd-map-codebase` never regenerating the project instruction file, with one verbatim Bug Report form draft for open-gsd/gsd-core"
affects:
  - docs/upstream/
key-files:
  created:
    - docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md
  modified: []
decisions:
  - "Form choice: Bug Report (a fix corrects something that behaves contrary to what it states; the fallback text promises a population that nothing performs)"
  - "No duplicate: #6159 states the refresh as a premise only; the draft is a new issue"
metrics:
  duration: "about 1.5 hours of wall time, not measured to the minute"
  completed: 2026-12-07
status: complete
actuals:
  tokens: 24000
  tasks: 3
  commits: 3
plan_head_before: 753f0846776690bcd254360ed8459532f6b4dfee
plan_head_after: 60c84f6ac3f5469c1e83a71666e07afa7d1275e5
---

# Phase quick-261207-thx Plan 01: Record UP-0027 and draft the upstream issue Summary

One open record, UP-0027 (`docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md`, 498 lines), for the GSD
defect that `/gsd-map-codebase` never regenerates the project instruction file, so the Stack, Conventions and
Architecture sections keep the fallback text that `/gsd-new-project` wrote, although that text promises "Will populate
after codebase mapping or first phase." The record holds the reproduction along the real calls of both workflows on the
published 1.24.0 package and on upstream `next`, the root cause with lines, the prior-report search and one verbatim
draft for the open-gsd/gsd-core Bug Report form. **Nothing was published**: no issue, comment, reaction, edit, pull
request or post; only `gh search`, `gh issue view`, `gh pr view` and `gh api` GET and GraphQL queries ran, plus the
allowed `git fetch upstream next` in the upstream clone.

## Commits (measured, base 753f084)

- b487f6a: Task 1 (tracer), the record from Symptom to Prior reports on the 1.24.0 package
- b78f9a7: Task 2, the `next` evidence, the history, the #7103 probe, the permalink
- 60c84f6: Task 3, the draft section

The tracer feedback gate ran after Task 1: the plan's automated verify (Gradle gates, editorconfig-checker, typos, Vale,
reuse lint and the structural checks) passed end to end on the committed content, so Tasks 2 and 3 followed.

## Verified results

**Prior-report search (2026-12-07, GET only).** Issues, 15 queries from the plan: 0 hits for 13 of them, 1 hit for
`not yet documented` (#2101, unrelated) and 1 for `CLAUDE.md sections` (#6339, unrelated). Pull requests, 6 queries: 0
hits; `--state open map-codebase`: 22 hits, none about the instruction file (only #7103 concerns `generate-claude-md`).
Discussions, same queries through GraphQL: 0 except `not yet documented` (2, unrelated). The multi-term queries were
unreliable (`map-codebase CLAUDE.md` returned 0 although #6159 holds both terms), so supplementary scans listed every
issue for `map-codebase` (141), `CLAUDE.md` (104) and `instruction file` (48) and regex-searched bodies for the other
topic: only #6159 puts the two together. The exact phrase `"generate-claude-md"` found 13 issues and 9 pull requests;
bodies and comments of 12 issues and 6 pull requests contain `map-codebase` only in #6159. Verdict: no duplicate.
#6159 (open, `enhancement`, `approved-enhancement`) says: "`gsd-tools generate-claude-md` (`cmdGenerateClaudeMd` in
`src/profile-output.cts`), run by `/gsd-new-project` and `/gsd-map-codebase`, and the instruction file it writes
(`.claude/CLAUDE.md` by default)." Its scope is the default assembly mode, not a refresh after mapping.

**Entry points.** The package and `next` agree. The only workflow call of `generate-claude-md` is line 1156 of
`gsd-core/workflows/new-project.md` (no `--auto`; `INSTRUCTION_FILE` at line 96; `/gsd-new-project --auto` reaches it).
`map-codebase.md` ends with `verify_output` 354, `stamp_codebase_map` 371, `scan_for_secrets` 405,
`commit_codebase_map` 440 and `offer_next` 450 and never names the instruction file. `profile-user.md` writes only the
profile section; `spike-wrap-up.md` and `sketch-wrap-up.md` append one routing line; no other workflow, command, agent
or hook writes the three sections. `git log -S 'generate-claude-md'` on `next` over `*map-codebase*` paths is empty;
`new-project.md` first mentions it in `f5167a5ca` (2026-03-17); the fallback text first appears in `4cf6c04a3`
(2026-03-16).

**Scenario results.** Package 1.24.0 and `next` at `b9c2760a30b378f0d91598ff5b1766e57d2e7d79` give identical results:
the instruction file keeps sha256 `eeaf2627...d018a2` through all map-codebase steps and `grep` still finds the three
fallback lines (14, 21, 28); a plain `generate-claude-md` fills the three sections (`Generated 5/6 sections. Fallback:
skills.`); `--auto` skips them (`Skipped (manually edited): stack, conventions, architecture.`); link mode writes the
fallback text, not an `@` import, and only a later plain run writes the three imports; with a research `STACK.md` the
Stack section holds the research text and `--auto` skips it once `codebase/STACK.md` exists. A plain run also removes a
hand-written line from a managed section (verified in a fixture).

**#7103 probe.** `headRefOid` `9b8d3817b0cc2005932a45700ba69f9b65304771` was present locally (`cat-file -e`), so the probe
ran in a detached worktree: after the scenario `--auto` regenerates all three sections (`"sections_skipped": []`); after
one bullet was added by hand to Conventions a second `--auto` run skips exactly `conventions` (`Generated 4/6 sections.
Fallback: skills. Skipped (manually edited): conventions.`).

**This repository (record only).** `.planning/codebase/` first committed in `d383b1c` (2026-12-06); `.claude/CLAUDE.md`
still holds the Conventions and Architecture fallback lines (266, 273) since `2717e34` (2026-11-22), unchanged by any later
commit; its Stack section is `source:research/STACK.md` from the same commit.

## Form choice and why

Bug Report (`bug_report.yml`). `CONTRIBUTING.md` defines a fix as correcting something that is "broken, crashes,
produces wrong output, or behaves contrary to documented behavior"; the generated text itself promises the population
that nothing performs. The Enhancement form is for improving something that "already exists" and "works today" and
requires waiting for `approved-enhancement`; the Feature form is for something new. No documentation says that mapping
refreshes the file (only #6159's sentence), so a maintainer could read the proposals (one added step) as an enhancement
and relabel the issue; the record says so.

## Review hand-off (for the independent fresh-agent review the orchestrator runs)

- Record: `docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md`, commit `60c84f6`.
- Draft: section `## Upstream issue draft` at line 321; title line 344; the verbatim block is lines 361 to 498 (the
  four-backtick `markdown` block under `<!-- prettier-ignore -->`).
- Form: Bug Report; values outside the block: GSD `1.24.0`, Claude Code, macOS, `v24.20.0`, `/bin/zsh`, `npx
  @opengsd/gsd-core@latest (fresh run)`, Every time, Moderate, checklists ticked, three optional fields empty.
- Open questions for the author (also in the record): (1) the form choice (Bug Report, relabel risk); (2) whether to
  offer a fix pull request (the draft offers none, unlike the four earlier reports); (3) whether to wait until #7103 is
  merged so the proposed `--auto` refresh can name a released `--auto`.
- Facts to re-check first: the `git log -S` outputs, lines 354/371/405/440/450 of `map-codebase.md`, the #7103 probe
  messages, and that the draft contains no repository, `UP-` or ADR reference and no local path.

## Deviations from Plan

**1. [Rule 3 - Blocking] The plan commit ledger could not be written under the shared git directory.** The sandbox
refuses a write to the worktree's git directory (Write refused the shared-checkout path, and a Bash redirect there was
refused as a complex git command). The base is the known plan commit, so the ledger lives in the scratchpad
(`thx-work/plan-head-before`), and `plan_head_before` and the commit count above are measured with
`git rev-list --count 753f0846776690bcd254360ed8459532f6b4dfee..HEAD` (3).

**2. [Rule 1 - Bug in plan assumption] Line numbers.** PD-4 named line 1150 for the `generate-claude-md` call in
`new-project.md`; in the 1.24.0 package (and on `next`) it is line 1156, with the heading at 1153. The record uses the
re-verified lines. The probe file `profile-output-probe.cjs` (an unreferenced copy of the generator in the package) is
classified as a non-caller.

**3. [Rule 3 - Blocking] Vale rejected the word "ZCode"** in the Prior reports text (`Vale.Spelling`); the wording became
"a runtime migration". No vocabulary entry was added.

**4. [Rule 2 - Search robustness] Supplementary searches.** Because the plan's multi-term queries returned 0 even for
a thread that holds both terms, the record also lists the single-term scans and body searches described above. They
add evidence to the plan's queries and do not replace any.

**5. Other departures.** The scenario ran from a script file in the scratchpad (`scenario.sh`) instead of one command per
step, because each of its calls is `node <gsd-tools.cjs> ...` or a `git` call aimed at the throwaway project; git calls
against the clone were run one at a time. `npm ci --ignore-scripts` and `npm run build:lib` succeeded in both detached
worktrees, so no plain `npm ci` was needed (PD-8). The draft says its commands run through `npx`, which was not run
(the same `gsd-tools` bin target ran with `node`), as the record states.

## Auth gates

None.

## Known Stubs

None. The record and the draft contain no placeholder, `TODO` or empty data source.

## Threat Flags

None. The record adds no endpoint, auth path or schema change.

## Verification

Final HEAD `60c84f6` (the content of each earlier commit was also checked before it was made). No Kotlin, Gradle,
build-logic or architecture-rule file changed, so no module `check`, architecture suite, coverage rule or Qodana run
applies (verify-touched-modules sections 2 and 3); the root tasks that read `docs/upstream/` ran.

- `mise x -- ./gradlew checkUpstreamRecords checkAdrs spotlessCheck --console=plain`: BUILD SUCCESSFUL (ran before each
  of the three commits; on HEAD again with `--rerun` on `checkUpstreamRecords` and `checkAdrs`, and `spotlessPrettierCheck
  --rerun spotlessCheck`, UP-TO-DATE on identical inputs after the earlier `spotlessApply`).
- `mise x -- editorconfig-checker`: exit 0. `mise x -- reuse lint`: compliant with version 3.3 of the REUSE
  Specification. `mise x -- typos --isolated --config _typos.toml --force-exclude <record>` and over every tracked file:
  exit 0. `mise x -- vale --no-global --config .vale.ini <record>`: 0 errors, 0 warnings, 0 suggestions; over every tracked
  Markdown file: exit 0.
- `mise x -- actionlint`: exit 0. `mise x -- zizmor --no-progress --offline .github/workflows .github/actions`: no
  findings (offline, as in quick task 261206-g15). `mise x -- shellcheck` over the tracked `*.sh` files: exit 0.
- `mise x -- renovate-config-validator --strict renovate.json5`: exit 0. `docker compose config --quiet`: exit 0.
- The 13 shell tests of `git ls-files -- 'scripts/test-*.sh' 'scripts/*/test-*.sh'`, each with `bash <script>`: all 13 ok.
- Renormalisation check (copy of the index, `git add --renormalize .`, `git diff --cached --exit-code --stat`): no
  difference on `60c84f6`. The first run, before the Task 3 commit, showed the 179 uncommitted draft lines, which is
  expected for that check and not a defect.
- The structural checks of the three plan verify blocks (front matter, eight ordered sections, one draft block under
  `<!-- prettier-ignore -->` ending with the footer, form labels, scenario opening, self-containment, no wrapped prose,
  no local path, Prior reports strings, commit messages without numbers or URLs) ran through scripts and passed.
- The lefthook pre-commit hook (format, gitleaks, reuse, typos, vale) passed on each of the three commits.
- Upstream clone, after cleanup: `git worktree list` shows only the main checkout and `~/.cache/gsd-7040/base`,
  `branch --show-current` prints `fix/7040-auto-unedited-sections`, `status --short` is empty, head still `9b8d3817b`.

## Decisions OD-1 to OD-9 and PD-1 to PD-8

All applied as written, with the notes in Deviations. PD-1: front matter as listed. PD-2: prose hand-wrapped at 120
columns, `text` fences for fixtures, the marker word never used. PD-3: only `node gsd-tools.cjs` ran, always in
throwaway projects with the identity `Demo`, `demo@example.invalid`. PD-4: observations re-verified (see Deviation 2).
PD-5: forms of `next` identical to the planner copies. PD-6: probe ran (commit present). PD-7: values as listed. PD-8: see
Deviation 5.

## Self-Check: PASSED

The record and this summary exist, and the commits b487f6a, b78f9a7 and 60c84f6 are ancestors of HEAD.
