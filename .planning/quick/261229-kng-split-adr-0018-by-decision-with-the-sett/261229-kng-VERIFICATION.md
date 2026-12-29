---
phase: quick-261229-kng
verified: 2026-12-29T10:00:00Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".claude/skills/update-dependencies/SKILL.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261229-kng-split-adr-0018-by-decision-with-the-sett/261229-kng-PLAN.md"
  - ".planning/quick/261229-kng-split-adr-0018-by-decision-with-the-sett/261229-kng-SUMMARY.md"
  - ".planning/todos/completed/2026-12-20-split-adr-0018-by-decision-the-settings-schema-into-its-own.md"
  - ".planning/todos/pending/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md"
  - "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Rejection.kt"
  - "config/json-schemas/claude-code-settings.properties"
  - "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
  - "docs/adr/0051-vendored-claude-code-settings-schema.md"
  - "docs/adr/0052-rejection-code-as-a-regular-class.md"
  - "docs/adr/0053-bounded-pull-of-the-qodana-image.md"
  - "docs/tooling.md"
  - "scripts/qodana.sh"
covered_digest: "v4:sha256:b6639c4e95cd2b6d31788c282bebc701dd5b9fdb8ed3f0c9a72beba2c30ec4f4"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 8/8
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick Task 261229-kng: Split ADR-0018 by decision, Verification Report

**Task goal:** ADR-0018 decides only what its title says, and every other decision it held stands in a record that is
named for it.
**Verified:** 2026-12-29, HEAD `abb5cf56` with the uncommitted edits of the SUMMARY and the completed todo, base `6b1d05f8`
**Status:** passed
**Re-verification:** Yes, after the wording changes of `9e48f058`. The first run was on `47df0efb` and had no gaps.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | The pinned Claude Code settings schema has an ADR of its own | VERIFIED | ADR-0051, title names the decision, holds problem, options, outcome, consequences, confirmation, revisit triggers and the note of 2026-12-19 |
| 2 | The `RejectionCode` decision stands next to its subject | VERIFIED | ADR-0052, cited by the KDoc of `RejectionCode` |
| 3 | Gradle version freshness and the image pull stay only when they change for the same reason as the profile | VERIFIED | Freshness stays: its outcome is the `LatestMinorVersion` deviation of the profile. The pull moved to ADR-0053 |
| 4 | No decision, reason, revisit trigger or confirmation is lost or changed in meaning, shown by a table | VERIFIED | Sentence comparison with `git show 6b1d05f8:...`, repeated on `9e48f058`; the table of sections and the sixteen reworded passages stand in the SUMMARY |
| 5 | Living citations of a moved decision point at the new owner, others are unchanged, records stay | VERIFIED | `git grep` over all tracked files, each hit judged by what it cites; `9e48f058` changes no citation |
| 6 | The todo of 2026-12-20 is completed | VERIFIED | In `todos/completed` with `status: completed` and an outcome, gone from `pending`; unit F1 marked done |
| 7 | The launcher and the schema pin behave as before | VERIFIED | Only comment lines differ; `scripts/test-qodana.sh` 76 passed, 0 failed on `47df0efb`, and neither file changed since |
| 8 | ADR-0018 says where each moved decision went and why freshness stayed | VERIFIED | Note of 2026-12-29 in More Information |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### The sentences of `9e48f058`

| Sentence | True | Meaning of the old text | Check |
|---|---|---|---|
| ADR-0051: "... the Qodana run on the final commit of the change that introduced the copy (0 problems) ..." | Yes | Kept | SUMMARY of 261206-nzv: 0 problems on the final HEAD `89c7f0c` |
| ADR-0052: "No `highestModifier` value can tell a constructor that takes a value class from a private method ..." | Yes | Kept | Names what the old "it" meant |
| ADR-0053: "This record covers the image only: how the CI jobs retry their Gradle downloads is decided in ADR-0016." | Yes | Kept | ADR-0016 decides the one-retry wrapper of the CI Gradle steps; it also decides the mirror, which the sentence does not name, and leaves the Gradle of the `qodana` container alone |
| ADR-0053: "The bound needed no change of `qodana.yaml` or of the workflow." | Yes | Kept | The squash `baa72f0d` of pull request 210 changes `scripts/qodana.sh` and its test, not `qodana.yaml` or a workflow |
| KDoc: "... the Qodana gate reported public `Rejected(code)` constructors of command results ..." | Yes | Kept | Two were reported; the code of the class is unchanged |
| Todo of 2026-12-19: ADR-0053 added, "The measurements of the image pull moved ..." | Yes | Not part of the old text | ADR-0053 holds them |

### Facts that the new records add

Confirmed on `47df0efb` against the history: the two constructors reported on 2026-11-26 and their equal codes at
`6a9b2e6`, the value class before that date, the rename in `4939409a`, the tries of every `highestModifier` value, the
tests that ADR-0052 names, and the task ids and dates.

### Citations

- The pin, the tooling page and the update-dependencies skill name ADR-0051 or ADR-0053; `scripts/qodana.sh` names
  ADR-0053 and the KDoc ADR-0052.
- The skill step on year.minor names exactly the files that `git grep -n 'year.minor' -- docs/adr` lists.
- The other `ADR-0018` citations cite decisions that stay. No old heading or anchor of a moved section remains outside
  `.planning`.

### ADR-0029 review questions

Yes for the new records, ADR-0018 and the changed files as far as this change touches them. ADR-0018 and ADR-0052 link
each other, which rule 4 allows for records.

### Behavioral Spot-Checks

| Check | Result | Status |
|---|---|---|
| Gradle checks on the tree of `9e48f058` | Run by the orchestrator, not repeated here | Not re-run |
| Gradle checks, `checkAdrs --rerun` and `scripts/test-qodana.sh` on `47df0efb` | Passed, 76 shell cases | PASS |

Qodana and the lint run on the orchestrator's side.

### Requirements Coverage

| Requirement | Status | Evidence |
|---|---|---|
| DOC-03 (as the plan declares it) | SATISFIED for this task | Records and citations above |

## Findings

### Open

None.

### Closed

The first run's remarks on the orphaned ADR-0016 sentence, the antecedent in ADR-0052, the relative "this change" and
"unchanged", the KDoc wording and the todo on the reference appendices are addressed by `9e48f058`.

The record of the reworded passages is up to date: the SUMMARY lists sixteen, which matches the sentence comparison
(thirteen sentences and three headings), and the row on `highestModifier` quotes ADR-0052 as it reads now. The outcome
of the completed todo says 16 and names the SUMMARY.

### Accepted or outside this task

- ADR-0018 keeps the IDE parity rule and the pin of the exclude list: both concern the gate that the title names.
- `build-logic/build.gradle.kts:47` still cites ADR-0018 for a decision of ADR-0035; the rename lane corrects it.

Whether the texts read clearly remains the author's call (SUMMARY coverage item D5); it is no part of the task goal.

---

_Verifier: Claude (gsd-verifier)_
