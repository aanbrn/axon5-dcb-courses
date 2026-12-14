---
phase: 261214-ssv-write-adr-0029-on-low-coupling-and-high-cohesion
reviewed: 2026-12-14T00:00:00Z
depth: quick
files_reviewed: 12
files_reviewed_list:
  - .claude/CLAUDE.md
  - .claude/skills/dynamic-consistency-boundaries/README.md
  - .claude/skills/reconcile-knowledge/SKILL.md
  - .claude/skills/verify-touched-modules/SKILL.md
  - config/vale/README.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
  - docs/templates/adr.md
  - docs/templates/doc-page.md
  - docs/templates/upstream-record.md
  - docs/tooling.md
  - scripts/lint.sh
  - scripts/test-lint.sh
findings:
  critical: 0
  warning: 2
  info: 4
  total: 6
status: issues_found
---

# Quick task 261214-ssv: Code Review Report

**Reviewed:** 2026-12-14
**Depth:** quick (pattern scan plus targeted execution of the new step on fixture repositories)
**Files Reviewed:** 12
**Status:** issues_found

## Summary

`scripts/test-lint.sh` passes (380 passed, 0 failed) and `scripts/lint.sh link-cycles` passes on the real tree (111 links,
67 artifacts, no cycle). The Tarjan implementation, the record class and the `.claude/CLAUDE.md` marker guard behave as the
header comment and ADR-0029 describe. I found no security problem: the step reads tracked files only, runs no tracked
content, prints paths and line numbers only, and cleans its temp directory on every exit path. The findings below are
places where the lexical reader misreads Markdown, so it can report a cycle that no reader sees or miss one that exists.
No markdown link in the changed docs is broken (the two placeholders found by a scan are examples inside the ADR and the
doc-page template).

## Warnings

### WR-01: Links inside fenced code blocks are counted, so an example can fail the build

**File:** `scripts/lint.sh:713-740` (`linelinks`) and `scripts/lint.sh:739-762` (`scan`)
**Issue:** `scan` feeds every line of a file to `linelinks`, with no notion of a fenced code block. A Markdown link or a
path code span inside a fence is counted as a dependency. Reproduced in a fixture repository: `docs/a.md` holds a
```` ```markdown ```` fence with `See [b](b.md)` inside, `docs/b.md` links back to `docs/a.md`, and `link-cycles` fails
with `docs/a.md -> docs/b.md: docs/a.md:4`, although no reader of the rendered page sees a link. The repository
already has template pages with fenced examples (`docs/templates/*.md`) and ADR-0029 itself shows `](target)` in prose, so
the next fenced example that happens to name a tracked file turns a pure documentation change into a red Lint job. The ADR
does not list fences as a link form, and the step restates "what a link is" as a rendered-or-cited reference.
**Fix:** Track fence state in `scan` and skip the lines between fences, as the marker guard already does for CLAUDE.md,
for example:

```awk
if (line ~ /^[ \t]*(```|~~~)/) { fenced = !fenced; continue }
if (fenced) continue
```

Add a fixture case (`lc-fence`) that expects exit 0, and amend the "what the check reads" section of ADR-0029 together
with the step, as the step comment says a change of the rules must.

### WR-02: Percent-encoded, space-containing and parenthesised link targets are not resolved

**File:** `scripts/lint.sh:686-702` (`mdlink`) and `scripts/lint.sh:713-719` (`linelinks`)
**Issue:** `mdlink` never decodes `%20`, cuts the target at the first space or `>`, and `linelinks` extracts the target
with `\]\([^)]+\)`, which stops at the first `)`. Reproduced: `docs/c.md` linking to `d%20e.md` while `docs/d e.md` links back
to `docs/c.md` is a real cycle that the step does not report (only the unrelated cycle in the fixture was printed). A target
like `f(1).md` is cut to `f(1.md` by the same regex (by inspection). A tracked Markdown file whose name has a space or a
parenthesis is rare, but the step already takes care to read such paths safely (`read -d ''`, newline check), and the
failure mode here is silent: a cycle passes the gate. `<path with spaces.md>` targets are cut at the first space after the
`<` is stripped, so they resolve to a wrong path.
**Fix:** Either decode `%XX` and handle the `<...>` form before the space cut, and accept balanced parentheses in the
target, or make the step fail loudly on a link target it cannot resolve (an unresolved target with a `.md` suffix that
matches no tracked file is not an artifact link anyway, so printing it as a notice costs nothing). If the limits are
accepted, name them in the "The check is lexical" paragraph of ADR-0029 so the review question covers them.

## Info

### IN-01: The summary line counts distinct artifact pairs and calls them links

**File:** `scripts/lint.sh:818-820` (`pair`, `E`) and `scripts/lint.sh:895`, `scripts/test-lint.sh:1322`, `1340`, `1376`
**Issue:** `E` is incremented once per distinct (from, to) pair, so `link-cycles: 111 links between 67 artifacts` reports
edges of the artifact graph, not links. Two links from one artifact to another count once, and the singular case prints
`1 links`. A reader who counts links in a file will not get the number the line states, and the tests pin the misleading
wording (`1 links between 2 artifacts`).
**Fix:** Say "dependencies" (or "edges") and pluralise: `1 dependency between 2 artifacts`, `111 dependencies between 67
artifacts`. Update the five assertions that match the line.

### IN-02: An unclosed GSD marker silently hides the rest of `.claude/CLAUDE.md`, and several branches have no case

**File:** `scripts/lint.sh:739-762` (`scan`), `scripts/test-lint.sh:1236-1395`
**Issue:** After a `<!-- GSD:x-start ... -->` line without its `-end` line, `hidden` stays 1 to the end of the file, so
every hand-written link after it is dropped without a message. The `claude-md` step is what catches a broken marker pair,
but `link-cycles` is selectable alone (`lint.sh link-cycles`), and then the gap is invisible. The fixture cases also leave
untested: a symlinked Markdown file (skipped by `-L`), a tracked but deleted file (skipped by `! -f`), a `<target>` link, a
reference definition with a title, and a skill name followed by a trailing dot (`.claude/skills/alpha.`).
**Fix:** At the end of `scan`, if `hidden` is still set, print a line to standard error naming the file and the opening
marker line, or fail the step. Add one case per untested branch above; each is a three-line fixture.

### IN-03: Guidance dropped from `verify-touched-modules` and the vendored-skill README, and one line left unwrapped

**File:** `.claude/skills/verify-touched-modules/SKILL.md:72`, `.claude/skills/dynamic-consistency-boundaries/README.md:19,59`, `docs/tooling.md` (the `link-cycles` test paragraph and the "project skills" bullet)
**Issue:** To remove links, the diff also removes content a reader used: the skill no longer names `checkToolingInventory`
as the check of `docs/tooling.md` (the task still exists in `courses.governance.gradle.kts` and is wired into `check`),
and the DCB README no longer says that a marketplace plugin will replace the directory or why no Renovate manager tracks
the skill. The rewrapped sentences were not re-wrapped: `SKILL.md:72` is 167 columns, one `docs/tooling.md` line is 166
columns and another is 121, and `scripts/test-lint.sh` has about fifteen comment and assertion lines above 120 columns, in
a repository whose convention is a 120-column text width (Prettier uses `proseWrap: preserve`, and editorconfig-checker
has `MaxLineLength` disabled, so no gate catches it).
**Fix:** Re-wrap the touched paragraphs at 120 columns. Restore the `checkToolingInventory` example without a path code
span (`checkToolingInventory` for the tool table of the tooling page) so the example survives and no link is created.

### IN-04: Link-cycle header comment promises "base-system tools only" while the step also needs `git` and `mktemp`

**File:** `scripts/lint.sh:27-28`
**Issue:** The header says the step reads tracked files "with base-system tools only", but it calls `git ls-files`, `mktemp`,
`sed`, `sort` and `awk`; ADR-0029 and `docs/tooling.md` repeat the phrase. `git` is certain to exist in a lint job, so the
claim is true in spirit, but a reader checking the `needs` table (`STEP_IDS` and its tool map) will not find the step
listed with any tool and may wonder whether `awk` is POSIX-only on the runner.
**Fix:** Name the tools once ("git, awk, sed, sort and mktemp") in the header, or say "no tool from mise".

---

_Reviewed: 2026-12-14_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: quick_
