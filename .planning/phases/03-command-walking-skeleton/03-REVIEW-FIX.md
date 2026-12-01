---
phase: 03-command-walking-skeleton
fixed_at: 2026-12-01T12:30:00Z
review_path: /Users/afanasyev/Development/axon5-dcb-courses/.planning/phases/03-command-walking-skeleton/03-REVIEW.md
iteration: 1
findings_in_scope: 5
fixed: 5
skipped: 0
status: all_fixed
---

# Phase 03: Code Review Fix Report

**Fixed at:** 2026-12-01T12:30:00Z
**Source review:** /Users/afanasyev/Development/axon5-dcb-courses/.planning/phases/03-command-walking-skeleton/03-REVIEW.md
**Iteration:** 1

**Summary:**

- Findings in scope: 5 (WR-20 to WR-23 from `critical_warning`, plus IN-37 added to the scope by the author)
- Fixed: 5
- Skipped: 0

The Info findings IN-34, IN-35 and IN-36 are outside the `critical_warning` scope and remain open in REVIEW.md.

## Fixed Issues

### WR-20: `decision-sections-unchanged` passes when the last line of the ADR is altered by appended text

**Files modified:** `scripts/adr/shape-check.sh`, `scripts/adr/test-shape-check.sh`
**Commit:** b17877b
**Applied fix:** The remainder after the base tail must now be empty or start with a newline, so text added to the last
line of the base counts as a change. Two cases in `test-shape-check.sh` (nothing appended passes; the last line of the
base extended fails with only that check failing). The new cases fail on the old script (59 passed, 2 failed).
Status: fixed.

### WR-21: A valid ADR without a `## Decision Drivers` section always fails the base comparison

**Files modified:** `scripts/adr/shape-check.sh`, `scripts/adr/test-shape-check.sh`
**Commit:** 7da3f32
**Applied fix:** Both tails now start at the first level-2 heading after Context and Problem Statement
(`decision_tail`), as the review suggested. The header comment says so. Three cases with a Decision-Drivers-free fixture:
unchanged passes, the check itself passes, a changed decision still fails. The new cases fail on the old script.
Status: fixed.

### WR-22: A structured answer with the wrong shape exits 5 and leaves an empty verdict file

**Files modified:** `scripts/adr/reader-test.sh`, `scripts/adr/test-reader-test.sh`
**Commit:** fe3c2ac
**Applied fix:** `ask` now validates every answer through a new `conforms` function before any field is read. Instead of
passing the required keys per role, `conforms` reads the required fields and their types from the schema file the call
already uses (an array property must hold strings), so the check cannot drift from the schema. An answer that fails gets
the same one retry and then exit 2, with no verdict file and no jq error. Four cases in `test-reader-test.sh`: one
malformed reader answer is retried and passes, two exit 2, wrong field types exit 2, malformed judge answers exit 2.
They fail on the old script (exit 5). The error text now reads `no structured answer that fits the schema`; the
existing test substring `no structured answer` still matches. Status: fixed.

### WR-23: The front matter `date` is defined as the day of the last update, and the gate pins it to the old value

**Files modified:** `docs/templates/adr.md`, `scripts/adr/shape-check.sh`, `scripts/adr/test-shape-check.sh`,
`docs/adr/0020-decision-records-as-diagnostic-events.md`, `docs/adr/0021-idempotency-keys-inside-the-decision.md`,
`docs/adr/0022-valid-by-construction-command-values.md`, `docs/adr/0023-event-catalogue-and-versioning.md`,
`docs/adr/0024-bounded-conflict-retry-and-typed-overload.md`, `docs/adr/0026-one-narrow-decision-model-per-slice.md`
**Commit:** 9167cff
**Choice made:** the template's documented meaning stays, `date` is the day of the last update. This is the second
direction the review named, and nothing breaks it: `checkAdrs` only validates the format, and the architecture suite
passes. The six ADRs now carry `date: "2026-12-01"`, the day of their latest update note. `shape-check.sh` compares the
front matter with the base without the `date:` line (only inside the front matter), so every other key, such as `status`
or `decision-makers`, and the title stay pinned. The check name `front-matter-and-title-unchanged` and the header text
now say "apart from its date line". The template says that an update note and a new date go together and that the gate
leaves the line out. Cases: a changed date passes, a changed status fails, a changed date plus a changed
`decision-makers` fails; the fixture ADR now has a front matter. ADR-0006 and ADR-0007 also have update notes newer than
their `date`, but they carry no subsection and are outside this gate, so they are not touched.
Status: fixed: requires human verification (a convention choice, and the date bump touches six ADRs).

### IN-37: ADR-0020 says "rejected" for the outcome that is really "nothing appended"

**Files modified:** `docs/adr/0020-decision-records-as-diagnostic-events.md`
**Commit:** eadc38f
**Applied fix:** In the subsection, "stored, rejected, lost to another command or failed for a technical reason" became
"stored, turned away with nothing stored, lost to another command or failed for a technical reason", which fits
`DecisionOutcomes.NOTHING_APPENDED` (documented in `DecisionRecorded.kt` as completing without appending an event, for
example because the command was rejected) and `DecisionRecordPublisher`, which maps `NothingAppended` to it. The scenario
is unchanged. A dated bullet in More Information records the wording update, as the ADR does for every text update.
DOC-03 gate for ADR-0020 after the change: `shape-check.sh docs/adr/0020-decision-records-as-diagnostic-events.md 2fa353d`
printed `shape: PASS`; `reader-test.sh` with the `points-0020` block of plan 03-32 passed in round 1 of at most 3
(3 of 3 readers clear, 3 of 3 judges found every heading conveyed, no unexplained term, no outside reference).
Status: fixed.

## Verification

All commands ran in the isolated review-fix worktree
`/Users/afanasyev/Development/axon5-dcb-courses/.claude/worktrees/rf-03-36035-1796096596`, on the committed content of
each commit named above (the last run on `eadc38f`). The worktree is removed after the fast-forward of the phase branch,
so a rerun from the main checkout after the fast-forward reproduces the numbers. No Kotlin or Gradle file changed, so
Qodana (`scripts/qodana.sh`) was not required.

- `bash scripts/adr/test-shape-check.sh`: 68 passed, 0 failed (on `eadc38f`).
- `bash scripts/adr/test-reader-test.sh`: 61 passed, 0 failed (on `eadc38f`).
- `mise x -- shellcheck scripts/adr/*.sh` and `mise x -- shfmt -d scripts/adr/*.sh`: no output (clean).
- `scripts/adr/shape-check.sh <ADR> 2fa353d` for ADR-0020 to ADR-0024 and ADR-0026: `shape: PASS` for all six (and
  against `e9597c5` before the IN-37 edit).
- `mise x -- ./gradlew checkAdrs spotlessCheck --console=plain`: BUILD SUCCESSFUL.
- `mise x -- ./gradlew :tooling:architecture:architectureTest --rerun --console=plain`: BUILD SUCCESSFUL.
- `mise x -- editorconfig-checker`, `mise x -- typos --isolated --config _typos.toml --force-exclude <changed files>` and
  `mise x -- vale --no-global --config .vale.ini <changed ADR and template>`: clean.
- `mise x -- scripts/adr/reader-test.sh docs/adr/0020-decision-records-as-diagnostic-events.md
  .planning/phases/03-command-walking-skeleton/03-32-PLAN.md /tmp/rt0020-1`: `ADR-0020 reader test: PASS (majority of 3
  runs)`, run once. The reader test was not run on the other five ADRs, as instructed.

Both tests ran on macOS (bash 3.2, BSD tools) only.

---

_Fixed: 2026-12-01T12:30:00Z_
_Fixer: Claude (gsd-code-fixer)_
_Iteration: 1_
