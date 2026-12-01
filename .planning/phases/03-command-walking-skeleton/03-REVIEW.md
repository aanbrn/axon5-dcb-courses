---
phase: 03-command-walking-skeleton
reviewed: 2026-12-01T00:00:00Z
depth: standard
files_reviewed: 11
files_reviewed_list:
  - docs/adr/0020-decision-records-as-diagnostic-events.md
  - docs/adr/0021-idempotency-keys-inside-the-decision.md
  - docs/adr/0022-valid-by-construction-command-values.md
  - docs/adr/0023-event-catalogue-and-versioning.md
  - docs/adr/0024-bounded-conflict-retry-and-typed-overload.md
  - docs/adr/0026-one-narrow-decision-model-per-slice.md
  - docs/templates/adr.md
  - scripts/adr/reader-test.sh
  - scripts/adr/shape-check.sh
  - scripts/adr/test-reader-test.sh
  - scripts/adr/test-shape-check.sh
findings:
  critical: 0
  warning: 1
  info: 4
  total: 5
  necessity: 0
status: issues_found
---

# Phase 3: Code Review Report

**Reviewed:** 2026-12-01
**Depth:** standard
**Files Reviewed:** 11
**Status:** issues_found

## Summary

This is an incremental review of the diff since `70c1638`, which fixes WR-20 to WR-23 and IN-37. I read both scripts and
both self-test scripts in full, plus the template and the ADR-0020 diff, and I ran the checks. Both self-tests pass
under bash 3.2.57 (`/bin/bash`) and bash 5.3 (68 and 61 cases), and shellcheck is clean on `scripts/adr/*.sh`. No Mise
`jq` or `claude` was needed for the self-tests, which stub the agent.

The WR-20, WR-21 and WR-22 fixes hold up when traced:

- **WR-20:** the prefix-at-a-line-boundary test in `shape-check.sh` catches text appended to the last base line.
- **WR-21:** `decision_tail` starts at the first `##` heading after Context, so an ADR without Decision Drivers passes.
- **WR-22:** the `conforms` jq filter checks the schema's required fields and their types, and a malformed answer is
  retried once and then exits 2.
- **WR-23:** the date exemption works as intended, and all six bumped ADRs carry an update note dated 2026-12-01.

One real defect remains, in the base comparison that WR-20 to WR-23 touched. It is a false FAIL on any ADR that is
already in the new shape, which is the situation of the IN-37 edit in this very diff. The other findings are
maintainability and wording points.

## Warnings

### WR-24: Base comparison false-FAILs `rest-of-context-unchanged` when the base is already in the new shape

**File:** `scripts/adr/shape-check.sh:63-66`
**Issue:** `context_rest_then` strips the `### Coming from aggregates` subsection, which ends at the next `#` line. In
a base that is already in the new shape, that next line is `### In this project`. The `s && /^#/ { s = 0 }` rule clears
the flag and the line then falls through to `c && !s && NF`, so the heading is printed. `context_rest_now` skips the
heading (`i = 1; next`), so the two sides always differ by that one line.

Reproduced on this branch. ADR-0020 was rewritten in `2a53831`, then updated by IN-37 in `eadc38f`, which is the
update the script is meant to verify:

```
$ scripts/adr/shape-check.sh docs/adr/0020-decision-records-as-diagnostic-events.md eadc38f^
FAIL rest-of-context-unchanged: got [changed], want [same]
shape: FAIL (1)
```

The same call against `2a53831^`, the old shape, passes. So the base comparison works once per ADR. Every later
subsection-only update, such as IN-37 or any future wording fix, makes the gate fail for a reason that has nothing to do
with the ADR. The fix then is to skip the gate or hand-edit the script, which defeats the guard. The self-test cannot
see this because its base fixture is always in the old shape.

**Fix:** Skip the `### In this project` line when reading the base, as `context_rest_now` does, and add a self-test case
whose base is already in the new shape:

```awk
/^### Coming from aggregates$/ { s = 1; next } s && /^#/ { s = 0 } /^### In this project$/ { next } c && !s && NF
```

I applied this to a scratch copy and `shape-check.sh <ADR-0020> eadc38f^` then prints `shape: PASS`. For the test, commit
`rewritten` output as a second base and run `run_check "$ADR" "$NEW_SHAPE_BASE"` after changing only a subsection line.
Expect `shape: PASS`, and expect `FAIL rest-of-context-unchanged` when a line under `### In this project` changes.

## Info

### IN-38: `date:` exemption is unconditional, and nothing ties the new date to the update note

**File:** `scripts/adr/shape-check.sh:71-76`, `docs/templates/adr.md:18-19`
**Issue:** `head_of` drops every top-level `date:` line from both sides, so the check passes when the date moves
backwards, takes a non-date value, or is deleted. The template now says "An update note under More Information and a
new date go together", but nothing checks it. The `decision-sections-unchanged` check accepts any appended line, so an
update note without a date bump passes as well. The template's gate paragraph (lines 42-46) also does not mention the
optional `<base commit>` argument, so a plan author reading only the template does not learn that the comparison exists.
**Fix:** Either compare the dates (`date_now >= date_then` as strings in `YYYY-MM-DD` form, and a `^date: "[0-9-]{10}"$`
match), or state in the template that the date is left to `checkAdrs`. Add the base argument to the template's gate
paragraph.

### IN-39: IN-37 wording "turned away with nothing stored" still reads as a rejection

**File:** `docs/adr/0020-decision-records-as-diagnostic-events.md:32`, `:210-212`
**Issue:** The update note says the wording changed because "an attempt can end without an appended event for a reason
other than a rejection". `DecisionOutcomes.NOTHING_APPENDED` (`DecisionRecorded.kt:75-77`) is documented the same way:
"completed without appending an event, for example because it rejected the command". But "turned away" is a synonym
for rejection, and the opening paragraph uses it for the rejected 31st student. Also, "lost to another command" and
"failed" store nothing either, so "with nothing stored" does not set the outcome apart from them. A reader who has not
met the outcome names cannot tell the three apart.
**Fix:** Name the case by what happened, for example "finished without storing a business event (for instance because a
rule said no)". The ADR text changed, so rerun `reader-test.sh` for ADR-0020 locally, as the template requires, before
the finding is closed. I cannot run it because it needs a Claude Code session.

### IN-40: The two self-test scripts are not run by CI or by the Gradle build

**File:** `scripts/adr/test-shape-check.sh`, `scripts/adr/test-reader-test.sh`
**Issue:** `.github/workflows/ci.yml` shell-lints every `*.sh` but never executes either self-test. A grep across the
repository finds no caller other than the template's prose. `test-shape-check.sh` needs only git and bash, and
`test-reader-test.sh` stubs the agent, so neither needs a Claude Code session. The WR-24 gap shows what a gate with
unrun tests lets through.
**Fix:** Add a step to the lint job (or a Gradle `Exec` task under `checkAdrs`) that runs `scripts/adr/test-shape-check.sh`
and `scripts/adr/test-reader-test.sh`, on both ubuntu bash 5 and the local macOS bash 3.2 where possible.

### IN-41: Comment lines overrun the column limit that surrounding lines keep

**File:** `scripts/adr/test-shape-check.sh:7`, `scripts/adr/test-reader-test.sh:9-12`
**Issue:** The WR-23 edit inserted "(its date aside)" into a header comment that was wrapped at 120 columns, and left
the line at 132 columns with a short line after it. The WR-22 edit in `test-reader-test.sh` rewrapped lines 9 to 12 to
uneven widths. The scripts are not subject to a hard limit (shfmt does not wrap comments), but the files otherwise keep
their prose at about 118-120 columns.
**Fix:** Rewrap both comments at 120 columns.

---

_Reviewed: 2026-12-01_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
