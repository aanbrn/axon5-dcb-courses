---
phase: 03-command-walking-skeleton
reviewed: 2026-12-01T10:45:00Z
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
  warning: 4
  info: 4
  total: 8
  necessity: 0
status: issues_found
---

# Phase 03: Code Review Report

**Reviewed:** 2026-12-01T10:45:00Z
**Depth:** standard
**Files Reviewed:** 11
**Status:** issues_found

## Summary

This is the incremental review of the gap closure of G-03-116 (plans 03-30 to 03-32): the six rewritten ADR Contexts, the
template rule and the DOC-03 gate scripts with their shell tests.

What was checked:

- Both shell tests pass on macOS (bash 3.2.57, BSD awk and grep): 58 and 51 cases. `shellcheck` is clean on all four
  scripts. The scripts use no bash 4 feature, and the `awk` programs use nothing that `mawk` lacks, so Ubuntu CI should
  behave the same. I could not run them on bash 5.
- `shape-check.sh` against `e9597c5` passes for all six ADRs.
- The flags `reader-test.sh` passes to `claude` (`--safe-mode`, `--tools ""`, `--no-session-persistence`,
  `--json-schema`) exist in the installed CLI and mean what the header says.
- The numbers and mechanisms the ADR subsections state agree with the code and with each ADR's own decision: the queue of
  10 000 records, batches of 100, the four outcomes, the 25 retries, the criteria table of ADR-0026 and the two tags of a
  subscription.

No security issue and no necessity finding. Four warnings concern the gate scripts and the front matter convention. Each
of the first three was reproduced in a scratch repository.

## Warnings

### WR-20: `decision-sections-unchanged` passes when the last line of the ADR is altered by appended text

**File:** `scripts/adr/shape-check.sh:72-75`
**Issue:** `tail_then` and `tail_now` come from command substitution, which strips the trailing newline. The test
`"${tail_now#"$tail_then"}" != "$tail_now"` is a plain string-prefix test, so it also holds when the base's last line
continues with more characters on the same line. Reproduced: an ADR whose last line `Chosen A.` becomes
`Chosen A. Actually B instead.` reports `PASS decision-sections-unchanged`. That is a changed decision, the one thing the
check exists to catch. In practice the last line of an ADR is a bullet of More Information, and an edit that extends it
passes. The header promises only "lines appended at the end". `test-shape-check.sh` case 8 covers a change in the middle
and an inserted line, but not this one.
**Fix:** Require the remainder to be empty or to start with a newline, and add a test case:
```bash
rest=${tail_now#"$tail_then"}
if [ -n "$tail_then" ] && [ "$rest" != "$tail_now" ] && { [ -z "$rest" ] || [ "${rest#"$NL"}" != "$rest" ]; }; then
  tail_state=same
else
  tail_state=changed
fi
```
with `NL=$'\n'` defined earlier. Test: replace `Chosen option: Option one.` with `Chosen option: Option one, changed.`
and expect `FAIL decision-sections-unchanged`.

### WR-21: A valid ADR without a `## Decision Drivers` section always fails the base comparison

**File:** `scripts/adr/shape-check.sh:72-75`
**Issue:** `docs/templates/adr.md` says Decision Drivers is optional ("a small decision can stay small"). `tail_then` and
`tail_now` start at `## Decision Drivers`, so for an ADR without that section both are empty. `[ -n "$tail_then" ]` is then
false and the check reports `FAIL decision-sections-unchanged`, although nothing changed. Reproduced with an ADR that has
only Context, Considered Options and Decision Outcome. All six ADRs reviewed here have the section, so the gate is green
today, but the first small ADR rewritten with a base commit fails for no reason.
**Fix:** Start both tails at the first level-2 heading after Context and Problem Statement:
```bash
tail_of() { awk '/^## Context and Problem Statement$/ { c = 1; next } c && /^## / { d = 1 } d'; }
tail_then="$(git show "$base:$f" | tail_of)"
tail_now="$(tail_of <"$f")"
```
and add a test with a Decision-Drivers-free fixture.

### WR-22: A structured answer with the wrong shape exits 5 and leaves an empty verdict file

**File:** `scripts/adr/reader-test.sh:169, 193-196`
**Issue:** The header says the answer is "checked with jq before any field is read" and that the script exits 0, 1 or 2.
The check is only `jq -e '.structured_output'`, which is true for any non-null, non-false value, for example
`{"scenario":"s"}`. The later `jq` calls then read fields that are not there. Reproduced with a stand-in `claude` that
returns `{"structured_output":{"scenario":"s"}}`: `jq: error ... Cannot iterate over null`, exit status 5, and an empty
`verdict-0099.json` in the output directory. The exit status is outside the documented contract, and a caller that treats
anything other than 1 as an infrastructure problem and anything other than 0 as a failed test cannot tell the cases
apart. The CLI enforces `--json-schema` only in the normal case, so a rare malformed answer is exactly the case the
script claims to guard.
**Fix:** Validate the required keys and types in the `ask` loop so a malformed answer gets the same one retry and then exit
2. Pass the required fields per role, for example
`jq -e '.structured_output | (type == "object") and all($keys[]; . as $k | has($k))' --argjson keys '["scenario", ...]'`.
Add the case to `test-reader-test.sh` (case 9).

### WR-23: The front matter `date` is defined as the day of the last update, and the gate pins it to the old value

**File:** `docs/templates/adr.md:18`, `scripts/adr/shape-check.sh:70-71, 77`
**Issue:** The template defines `date` as "the day the decision was last updated". `shape-check.sh` requires the front matter
to equal the base (`front-matter-and-title-unchanged`), and the six rewrites leave it untouched. As a result the six
ADRs carry dates older than their own update notes: ADR-0020 to ADR-0024 say `date: "2026-11-27"` and ADR-0026 says
`"2026-11-30"`, while each note records an update on 2026-12-01 (ADR-0021, -0022, -0023 and -0024 also on 2026-11-30 or
2026-11-28 and -29). Either the template definition or the gate is wrong, and the gate makes it impossible to follow the
template for exactly the kind of edit it was written for. The "changed no decision" notes already state when a text
changed, so the field is least useful as "last updated".
**Fix:** Decide one meaning. Either redefine the field in the template as the day the decision was made (the
decision-making date, which is what the six files hold) and say that an update note carries later dates, or keep the
definition, bump `date` in the six ADRs and let `shape-check.sh` compare front matter without the `date:` line.

## Info

### IN-34: A failed run leaves the verdict of an earlier run in the output directory

**File:** `scripts/adr/reader-test.sh:145-203`
**Issue:** The script writes `verdict-$n.json` only at the end. A rerun into the same output directory that stops earlier
(exit 2 after a missing answer, or WR-22) leaves the previous `verdict-$n.json` next to the new retellings, and a reader
of the directory sees a stale verdict. The shell tests avoid it by using a fresh directory per case, so they do not
notice.
**Fix:** `rm -f "$out/verdict-$n.json" "$out/answers-$n.json"` right after `mkdir -p "$out"`. The `--model sonnet` alias
is unpinned, so the same ADR text may get different verdicts across time. Naming that in the header ("the alias moves
with Claude Code releases") would be honest.

### IN-35: The pointer patterns have no word boundary and cover only some identifier families

**File:** `scripts/adr/shape-check.sh:46`
**Issue:** `D-[0-9]+` and `ADR-[0-9]{4}` have no leading `\b`, so a word such as `UUID-7` or `MD-5` matches as a decision
identifier. Requirement and register identifiers that appear in the same ADRs (`DOC-07`, `IDEM-01`, `SUBS-07`, `T-03-10`,
`WR-01`, plan numbers such as `03-26`) are not caught. The template names only decision, upstream, gap and ADR
identifiers, so this is within the stated rule, but the false positive is real and the gap invites a later subsection to
cite `COURSE-02`.
**Fix:** Anchor the patterns: `\b(ADR-[0-9]{4}|D-[0-9]+|UP-[0-9]{4}|G-[0-9]{2}-[0-9]+)\b`. Decide whether `[A-Z]+-[0-9]{2}`
requirement identifiers are meant to be barred too and extend the template sentence if so.

### IN-36: `shape-check.sh` is not run on the committed ADRs by any standing check

**File:** `scripts/adr/shape-check.sh:1-16`, `docs/templates/adr.md:41-45`
**Issue:** CI runs only the tests of the scripts (`scripts/*/test-*.sh`), never `shape-check.sh` on the six ADRs. Unlike
the reader test, the shape check needs no Claude session and runs in a fraction of a second, so the "standing gate" for
placement and pointers can drift unnoticed when an ADR is edited later. Running it on every ADR also fails for an ADR
without the subsection (four FAIL lines, exit 1), while `reader-test.sh` exits 2 for the same input, so a sweep needs a
guard first.
**Fix:** Add a lint step that runs `shape-check.sh` (without a base) for each ADR that contains
`### Coming from aggregates`, or give the script a clean "no subsection, nothing to check" exit for ADRs that omit it.

### IN-37: ADR-0020 says "rejected" for the outcome that is really "nothing appended"

**File:** `docs/adr/0020-decision-records-as-diagnostic-events.md:31`
**Issue:** The subsection lists the endings as "stored, rejected, lost to another command or failed for a technical reason".
The outcome constants are `committed`, `nothing-appended`, `conflict` and `failed`, and `DecisionOutcomes.NOTHING_APPENDED`
is documented as any attempt that "completed without appending an event, for example because it rejected the command".
An attempt can also end without appending when it is not a rejection, so a reader who learns the four words from the
subsection and then meets `nothing-appended` in the explorer has to relearn one of them. The subsection is otherwise
accurate against the code (queue size, batch size, one record per attempt).
**Fix:** Say "stored, turned away with nothing stored, lost to another command or failed for a technical reason", or name
the rejection as the example. This changes wording only and needs a new reader-test run to stay inside the DOC-03 gate.

---

_Reviewed: 2026-12-01T10:45:00Z_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
