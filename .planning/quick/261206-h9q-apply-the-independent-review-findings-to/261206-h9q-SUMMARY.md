---
phase: quick-261206-h9q
plan: 01
subsystem: upstream-records
tags: [upstream, gsd, generate-claude-md, issue-drafts, review-findings]
requires:
  - phase: quick-261206-g15
    provides: the four GSD issue drafts UP-0022 to UP-0025 and the independent review of them
provides:
  - "UP-0022 to UP-0025 revised after the independent review and the two author decisions of 2026-12-06, ready for a second review and the author's approval"
affects: [docs/upstream, upstream publication of UP-0022 to UP-0025]
tech-stack:
  added: []
  patterns:
    - "reproduction through `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md` in an empty directory"
    - "cross-reference to the first issue as the placeholder `#<UP-0022 issue>`, publication order UP-0022 first"
key-files:
  created: []
  modified:
    - docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md
    - docs/upstream/0023-gsd-claude-md-embed-mode-drops-content.md
    - docs/upstream/0024-gsd-skill-description-folded-scalar.md
    - docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md
key-decisions:
  - "UP-0025 covers case 1 only (the unnormalised comparison); case 2 is a Related question (AD-1)"
  - "Every draft ends with the fix pull request offer before the footer (AD-2)"
  - "UP-0025 permalink starts at 1546, not 1545 as the review says (PD-5)"
  - "UP-0025 proposal uses `currentContent` and `expectedContent` and passes the output path in (PD-6)"
  - "UP-0025 title says `text from before normalisation` because Vale rejects `unnormalised`"
metrics:
  duration: "about 15 minutes"
  completed: "2026-12-06"
status: complete
commits: 3
plan_head_before: 6730fd510939e58f55f2ba5279d5918577c769d1
plan_head_after: 0bd33e36ad50259fe0c7b7235e2cd0c5d9dd7984
actuals:
  tokens: 11450
  tasks: 3
  commits: 3
---

# Phase quick-261206-h9q Plan 01: Apply the independent review findings to the GSD issue drafts Summary

The four drafts UP-0022 to UP-0025 now carry every finding of the independent review and both author decisions of
2026-12-06, each changed technical claim was re-run or re-read on 2026-12-06, and nothing was published.

## What changed

- UP-0022: `bug(generate-claude-md)` title, `npx` steps without an installer step, the `ls` step with its captured
  output, the root-file `--force` limit on the workaround, the edge cases and the old-import note in the proposed fix,
  the `next` wording, the pull request offer.
- UP-0023: title, `npx` steps, "headings that are not level-one headings", the whole-document fallback question, the
  link-mode caveat with `#<UP-0022 issue>`, the observed level-one heading placement, the `next` wording, the offer.
- UP-0024: title, `npx` steps, the padding sentence removed, line ranges 556 to 585 and `next` 563 to 592, the offer.
- UP-0025: narrowed to case 1, with case 2 as one `**Related question**` paragraph, a verified `.trim()` proposal with
  the real identifiers, corrected line ranges, the `#<UP-0022 issue>` placeholder in the `#6159` bullet, the offer.
- Every record: the status paragraph of PD-4 (reviewed and revised, not published, waiting for the author's approval,
  publication order with UP-0022 first), and the record's own Symptom, Minimal reproduction, Root cause, Workaround and
  How to verify removal changed wherever the draft changed.

## Commits

| Task | Commit    | Files                                                                            |
| ---- | --------- | -------------------------------------------------------------------------------- |
| 1    | `9bc6ec6` | `docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md`                 |
| 2    | `6d4929e` | `docs/upstream/0023-gsd-claude-md-embed-mode-drops-content.md`, `0024-...md`      |
| 3    | `0bd33e3` | `docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md`                     |

## Evidence log

All dates 2026-12-06. `<package>` is the unpacked 1.24.0 package, `<srcdir>` the source copies, both from the scratchpad.
Fixtures were fresh `mktemp -d` directories; only `node <package>/gsd-core/bin/gsd-tools.cjs generate-claude-md` and the
two reviewer scripts ran with `node`; `npx` and the installer never ran; nothing ran in the repository checkout.

| Command or check                                                                                                  | Result                                                                                                                                        |
| ----------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------- |
| `grep -n -A3 '"bin"' <package>/package.json`                                                                      | `"gsd-tools": "gsd-core/bin/gsd-tools.cjs"`, version `1.24.0`                                                                                 |
| `awk` over `<srcdir>/tag_shell-command-projection.cts`, lines 1533 to 1568                                        | `normalizeContent` 1533 to 1544, line 1545 blank, comment opens at 1546, `contentChangedAfterNormalize` closes at 1567                        |
| `awk` over `<srcdir>/tag_profile-output.cts` 554 to 587 and `<srcdir>/6936743_profile-output.cts` 561 to 594      | `extractSkillFrontmatter` 556 to 585 at v1.24.0, 563 to 592 on `next`                                                                         |
| `gh api 'repos/open-gsd/gsd-core/contents/src/shell-command-projection.cts?ref=9302bb79...' --jq .content` (GET)    | comment starts at 1546, function closes at 1567, 1545 blank                                                                                   |
| `gh api 'repos/open-gsd/gsd-core/contents/src/profile-output.cts?ref=9302bb79...' --jq .content` (GET)             | `extractSkillFrontmatter` at 556, closing brace at 585                                                                                        |
| `awk` over `<package>/gsd-core/bin/lib/profile-output.cjs`                                                        | write at 1106, marker guard at 1108, `--auto` body at 1139 to 1141, call at 1142, write at 1164, `detectManualEdit` 275 to 281, loops 355 to 370, 383 to 391, 404 to 412 |
| `awk` over `<package>/gsd-core/bin/lib/shell-command-projection.cjs` 1387 to 1405                                 | the comment above `contentChangedAfterNormalize` spans 1389 to 1402                                                                           |
| `diff` of `tag_*`, `a2d97ec_*` and `6936743_*` sources; `grep 'ctx: ProjectContext'` on `next`                    | `main` identical to v1.24.0; `next` differs only in `cwd` to `ctx` (generators take `ctx: ProjectContext`, `const cwd = ctx.projectRoot`); `shell-command-projection.cts` identical on `next`; later lines of `profile-output.cts` shift by 1 (363 to 364) to 15 (1262 to 1277, 1283 to 1298) |
| UP-0022 fixture (link mode, default path), `node ... generate-claude-md`, `grep -n '^@' .claude/CLAUDE.md`        | JSON as in the record; `5:@.planning/PROJECT.md`, `12:@.planning/codebase/STACK.md`                                                          |
| `ls .claude/.planning/codebase/STACK.md .planning/codebase/STACK.md 2>&1`                                         | `ls: .claude/.planning/codebase/STACK.md: No such file or directory`, then `.planning/codebase/STACK.md`                                      |
| UP-0022 second fixture: root `CLAUDE.md` with `My own notes.`, `claude_md_path` `./CLAUDE.md`, no `--force`       | `"action": "skipped"`, reason "existing instruction file has no GSD markers (hand-crafted); not overwriting. Pass --force to overwrite."; file unchanged |
| same fixture with `--force`                                                                                       | `"action": "updated"`, managed sections written below the hand-written line                                                                  |
| `node -e` `path.relative(path.dirname(out), path.join(cwd, link))` for four output paths                          | `.claude/CLAUDE.md` gives `../.planning/codebase/STACK.md`, `CLAUDE.md` gives `.planning/codebase/STACK.md`, `/dev/stdout` and `/etc/x/CLAUDE.md` give paths that climb out of the project (`..<project>/...`) |
| UP-0023 second fixture (`# Conventions` and two paragraphs), then the same file with one bullet                    | section holds `## Conventions`, then `# Conventions`, both paragraphs; with the bullet the section holds only `## Conventions` and the bullet |
| UP-0025 fixture: plain run, then `--auto`                                                                         | `Skipped (manually edited): stack.`                                                                                                           |
| `node fix25.cjs .claude/CLAUDE.md`                                                                                | raw section `"\n\n## Technology Stack\n\n## Languages\n\n- Kotlin 2.4\n\n## Build\n\n- Gradle 9.9\n\n"`, `diff idx 34`, `changed(cur,exp)= true`  |
| `node fix25b.cjs .claude/CLAUDE.md`                                                                               | `trimmed false`, `edited trimmed true`; the trimmed section equals `n(cur)`, the quoted on-disk string                                       |
| UP-0025 fixture: add `.planning/codebase/CONVENTIONS.md`, `--auto`                                                 | `Skipped (manually edited): stack, conventions.`                                                                                              |
| UP-0025 link-mode fixture: plain run, then `--auto`                                                                | `sections_skipped` empty, no false positive                                                                                                   |
| `gh api repos/open-gsd/gsd-core/issues/3685` and `/3691` (GET)                                                    | #3685 closed, about a no-op write reported as success (related); #3691 closed, about a review prompt cap (unrelated)                          |

## Departures from the review

1. UP-0025 permalink (review item 5): `#L1546-L1567`, not `#L1545-L1567`. Line 1545 is blank and the comment opens at
   1546, checked in the source copy and on GitHub (PD-5). `normalizeContent` is 1533 to 1544, not 1533 to 1545.
2. UP-0025 proposal (review item 1): the review's expression names `currentSection` and `expectedBody`; inside
   `detectManualEdit` the variables are `currentContent` and `expectedContent`, and the function has no output path, so
   the draft writes `contentChangedAfterNormalize(outputPath, currentContent.trim(), expectedContent)` with the output
   path passed in from the `--auto` branch (PD-6). The review's result sentence stands: `fix25b.cjs` printed `trimmed
   false` and `edited trimmed true`, and `fix25.cjs` printed `changed(cur,exp)= true` without the `.trim()`.
3. UP-0025 comment paragraph (review item 2): the review says `detectManualEdit` asks the question "with a raw
   comparison". It applies its own normalisation, the trim and the collapse of three newlines, so the draft says it
   compares with that normalisation instead of the seam; "an equivalent re-read of the written bytes" follows the
   comment's own wording.
4. UP-0025 title (review item 3): `compares against text from before normalisation` instead of `compares against
   unnormalised text`, because Vale.Spelling reports `unnormalised` as an error in the record heading and title line.
   The fix is by wording, with no vocabulary change (PD-8).
5. UP-0025 heading of the record changes with its scope (PD-1); the other three headings keep their wording.
6. The UP-0022 `ls` check: the macOS message is `ls: ...: No such file or directory`; the draft shows that line, as
   `ls` prints it on the author's platform.
7. Commit trailer: every commit ends with `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`, the attribution
   the session system reminder prescribes for this model; the dispatch constraint named `Claude Opus 5.5`. The first
   commit was amended once, before anything else was built on it, to carry the same trailer as the other two.

## Decisions applied

AD-1 to AD-7 and PD-1 to PD-8 as the plan states them. In short: UP-0025 narrowed (AD-1), the offer line before every
footer (AD-2), every should-fix and nit applied (AD-3), every changed claim re-verified (AD-4), the placeholder only in
the UP-0023 Workaround and the `#6159` bullet of UP-0025 (AD-5, PD-3), drafts self-contained with one line per paragraph
(AD-6), gates as listed below (AD-7); `updated`, `status`, `upstream` and `reported` unchanged, and the todo untouched
(PD-8).

## Verification

Commit `0bd33e3` is the final HEAD of the unit; the Task 3 gates ran on the same content before the commit and the
Gradle and lint runs below ran again on the committed HEAD.

| Command                                                                                                                                  | Result                                   | Commit    |
| ---------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------- | --------- |
| `mise x -- ./gradlew checkUpstreamRecords checkAdrs spotlessCheck --console=plain`                                                         | BUILD SUCCESSFUL                         | `9bc6ec6` |
| the same command                                                                                                                         | BUILD SUCCESSFUL                         | `6d4929e` (content) |
| the same command                                                                                                                         | BUILD SUCCESSFUL (twice, last up to date) | `0bd33e3` |
| `mise x -- editorconfig-checker && mise x -- typos --isolated --config _typos.toml --force-exclude <records> && mise x -- vale --no-global --config .vale.ini <records> && mise x -- reuse lint` | exit 0, Vale 0 errors, 0 warnings in 4 files | `0bd33e3` content |
| structural, cross-draft, item, shape and placeholder gates of Tasks 1 to 3, extracted from the plan                                          | every count `0`, exit 0                  | each task's content |
| `git status --porcelain` equality gate of each task                                                                                      | `0` differing lines before each commit   | each task |
| CI Lint steps over all tracked files (`actionlint`, `zizmor --offline`, `shellcheck`, `editorconfig-checker`, `reuse lint`, `typos`, `vale` over all Markdown, index renormalisation) | all PASS                                 | `0bd33e3` |

No Kotlin, Gradle or build-logic file changed, so no module `check`, architecture suite or Qodana run applies (verify-touched-modules
sections 2 and 3). `zizmor` ran with `--offline` as the plan states; its online audits need the CI job token.

## Review hand-off

Draft block line ranges are the lines between the `` ````markdown `` fence and its closing fence in each record at
`0bd33e3`, ready for a second independent review before the author approves.

| Record                                                              | Draft block lines | Title                                                                                                                           |
| ------------------------------------------------------------------- | ----------------- | ------------------------------------------------------------------------------------------------------------------------------- |
| `docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md`    | 194 to 277        | `bug(generate-claude-md): link mode writes root-relative `@` imports that do not resolve from the default `.claude/CLAUDE.md``  |
| `docs/upstream/0023-gsd-claude-md-embed-mode-drops-content.md`      | 253 to 422        | `bug(generate-claude-md): embed mode drops prose, list continuation lines and the contents of fenced blocks from codebase documents` |
| `docs/upstream/0024-gsd-skill-description-folded-scalar.md`         | 181 to 296        | `bug(generate-claude-md): the Project Skills table keeps the block scalar indicator of a skill description`                     |
| `docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md`        | 210 to 318        | `bug(generate-claude-md): `--auto` treats unedited embedded sections as manually edited because it compares against text from before normalisation` |

Points for the reviewer: the departures above, the new `**Related question**` paragraph of UP-0025, the placeholder
`#<UP-0022 issue>` in exactly two drafts (UP-0023 Workaround, UP-0025 `#6159` bullet), the new edge cases in the UP-0022
Proposed fix, and the whole-document fallback question of UP-0023.

## Deviations from Plan

None beyond the departures listed above. No auto-fix rule applied.

## Known Stubs

None. The `#<UP-0022 issue>` placeholders are intentional and are replaced by the publisher; each record's status
paragraph states the order.

## Threat Flags

None.

## Publication

Nothing was published: no issue, comment, reaction, edit or pull request was created upstream, `gh` ran only GET
requests, `npx` and the GSD installer never ran, and every record keeps `status: "open"`, `upstream: []` and
`reported: null`.

## Self-Check: PASSED

The four records exist, commits `9bc6ec6`, `6d4929e` and `0bd33e3` are ancestors of HEAD, and `git status` was clean
after the last commit apart from this SUMMARY.
