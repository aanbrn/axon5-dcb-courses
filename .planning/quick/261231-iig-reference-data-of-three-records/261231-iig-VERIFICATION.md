---
phase: quick-261231-iig
verified: 2026-12-31T09:56:48Z
status: passed
score: 11/11 must-haves verified
covered_files:
  - ".claude/skills/update-dependencies/SKILL.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261231-iig-reference-data-of-three-records/261231-iig-PLAN.md"
  - ".planning/quick/261231-iig-reference-data-of-three-records/261231-iig-SUMMARY.md"
  - ".planning/todos/completed/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md"
  - ".planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md"
  - "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
  - "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
  - "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
covered_digest: "v4:sha256:7ba27c0f1e5e591a0eb79e0a713997ff0c001750176be112a859b717d31782a4"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 10/11
  gaps_closed:
    - "Each new or dated statement is true (truth 8): the two false sentences in the updates of ADR-0018 and ADR-0033"
  gaps_remaining: []
  regressions: []
---

# Quick task 261231-iig: Verification Report

**Goal:** ADR-0035, ADR-0033 and ADR-0018 hold the decision and the evidence it was made on; data that changes on its own
stands once at its owner and the record cites it; ADR-0035 no longer asks to run the probe corpus again for each update,
while the trigger of the compiler-duplicate rules stays; a reader still finds why each decision was made.

**Verified:** 2026-12-31T09:56:48Z at `93ad6966`. **Status:** passed. **Re-verification:** yes, fourth round.

## Rounds

| Round | Commit     | Found                                                                              |
| ----- | ---------- | ---------------------------------------------------------------------------------- |
| 1     | `cebc150d` | A copied tool count in ADR-0033; the jar checksum of ADR-0018 gone without a word  |
| 2     | `1ba3798f` | "Only" in the new checksum sentence, a wording that round 1 had proposed unchecked |
| 3     | `2847dc28` | Two false sentences in the updates, which rounds 1 and 2 had passed                |
| 4     | `93ad6966` | No gap                                                                             |

`93ad6966` changes the three update notes and two sentences of the SUMMARY, and nothing else.

## The update notes, read as claims

Every sentence that this task added to the update of each record was checked against the files.

- **ADR-0018.** No decision of the record changed. The zip checksum, the pinned version as a pin and the length of the
  cooldown were copies and are gone; the version still stands in three dated observations. No file outside `.planning`
  holds the jar checksum, and the summary of 261126-pf1 does.
- **ADR-0033.** The three dates match `801ceb5b`, `8396ff1f` and `22ac58de`, none of which decided anything about the
  inputs or the included-mode tests. The code holds both, and the record cites the script and `includeBuildLogic`.
- **ADR-0035, the changes.** The one changed decision is the end of the regular runs, with its new trigger. The counts of
  the overlap and the gate durations name their days. UP-0016 and UP-0017 name the releases of the two limits. The corpus
  and the probe logs are not on this machine. The title names the Kotlin version.
- **ADR-0035, the revisit and the amendment.** The date, the Gradle version, the arrival of alpha.8, the scope of the
  revisit of 2026-12-20, the one probed file and the last run of the corpus match their sources. The default config of
  the alpha.8 jar has no rule for an unused suppression.

## Observable truths

1. **VERIFIED.** A plugin update edits `.qodana/axon-plugin.properties` and makes no sentence of ADR-0018 wrong.
2. **VERIFIED.** ADR-0033 copies no list and no count of inputs, job tools or included-mode tests.
3. **VERIFIED.** Every measured number of ADR-0035 names its day or its release, and the duty to run the corpus is gone.
4. **VERIFIED.** ADR-0035 says which revisit ran when and how far the second one went.
5. **VERIFIED.** No table row of the three records changed.
6. **VERIFIED.** No section heading changed, so the links to sections still find them.
7. **VERIFIED.** What left a record stands at its owner, or the record says where it went or that it is gone.
8. **VERIFIED.** The new and dated statements match their sources.
9. **VERIFIED.** ADR-0035 does not contradict itself and claims no more on the probe than the evidence shows.
10. **VERIFIED.** No live file states the dropped duty as current.
11. **VERIFIED.** The todo is closed, and the work plan and the retelling todo agree with what was done.

**Score:** 11/11.

Truth 7 rests on the reasons being present in the text. Whether a record reads clearly is the author's to judge.

## Checks

- `./gradlew checkAdrs --no-watch-fs`: exit 0 at `93ad6966`.
- The lint was not run by this verifier. The orchestrator runs it.
- The alpha.8 compiler probe was not repeated. Its only evidence is the account of the planner in the plan.

## Requirements

- **DOC-03:** satisfied. The one changed decision is recorded as a dated amendment with its author agreement.

## ADR-0029, Confirmation

Asked about each whole artifact. The questions are purpose, one owner, direction of links, name and place.

| Artifact            | 1   | 2   | 3   | 4   | 5   |
| ------------------- | --- | --- | --- | --- | --- |
| ADR-0018            | yes | no  | yes | yes | yes |
| ADR-0033            | yes | no  | yes | yes | yes |
| ADR-0035            | yes | no  | yes | yes | yes |
| update-dependencies | yes | no  | yes | yes | yes |
| Work plan           | yes | no  | yes | yes | yes |
| Completed todo      | yes | yes | yes | yes | yes |
| Retelling todo      | yes | yes | yes | yes | yes |

- **The three records and the skill, question 2:** comments and notes repeat the records, and the skill repeats the days
  of ADR-0046. The retelling todo owns these places.
- **Work plan, question 2:** its rows restate states that the records own, as before this task.
- **Place, question 5:** the result of the probe stands beside the trigger and the entry of 2026-12-20; the probe
  commands stand in the planning record, for whoever repeats them.

## Left for the orchestrator

`.planning/STATE.md`, line 156, lists the closed todo as pending and links its old path. The orchestrator owns that line.

---

_Verified: 2026-12-31T09:56:48Z_
_Verifier: Claude (gsd-verifier)_
