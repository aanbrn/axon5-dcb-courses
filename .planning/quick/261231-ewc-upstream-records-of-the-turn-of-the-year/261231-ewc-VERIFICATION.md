---
phase: quick-261231-ewc
verified: 2026-12-31T06:04:06Z
status: passed
score: 10/10 must-haves verified
covered_files:
  - ".claude/skills/contribute-to-gsd-core/SKILL.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261231-ewc-upstream-records-of-the-turn-of-the-year/261231-ewc-PLAN.md"
  - ".planning/quick/261231-ewc-upstream-records-of-the-turn-of-the-year/261231-ewc-SUMMARY.md"
  - "docs/upstream/0001-decision-capture-extension-point.md"
  - "docs/upstream/0004-tag-resolver-value-classes.md"
  - "docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md"
  - "docs/upstream/0034-gsd-claude-md-section-fingerprint.md"
  - "docs/upstream/0036-gsd-quick-validate-default.md"
  - "docs/upstream/0039-conflict-diagnosis-lost-rejection.md"
covered_digest: "v4:sha256:39560119e75b6f2c0a7972f359722cc117d2f4407b54eebe45e79a772fcb8228"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 9/10
  gaps_closed:
    - "The skill says where a new input of a verb is declared (truth 10)"
  gaps_remaining: []
  regressions: []
---

# Quick task 261231-ewc: Verification Report

**Goal:** the records UP-0001, UP-0004, UP-0022, UP-0034, UP-0036, UP-0039 and the rows of the work plan state what was
published, reviewed and merged up to 2026-12-31, and `contribute-to-gsd-core` holds the language lint, its base and the
two launchers.

**Verified:** 2026-12-31T06:04:06Z at `6cc705eb`. **Status:** passed. **Re-verification:** yes, after `d3cd0696`.

The full round ran at `db796214`, the merge of `origin/main` (#399) after the correction `92feff37`. Two commits changed
sentences of the records since then. Each sentence was read in its paragraph.

- `f86aa23c`: the section Contract of UP-0022 dates the author's confirmation of the widening to 2026-12-31. It agrees
  with the lead of the section and the list of its changes.
- `6cc705eb`: UP-0001, UP-0022 and UP-0036 say that the agent recommended to leave out the CodeRabbit run and the author
  agreed, and UP-0022 says the same of the fix for F1. The four sentences differ from the plan's text on purpose. No
  sentence of these records on the events of 2026-12-31 still says that the author alone decided or chose.

## Closed gap

**The declaration rule of the skill now matches its test.** The skill says that a new word or value flag of a `gsd_run`
verb is declared or listed, and that a flag without a value needs neither. `pathInputsNotDeclared` in
`tests/launcher-registry.test.cjs`, read on `origin/next` at `d85092499`, takes `valueFlags`, `listFlags`,
`multiwordFlags`, `optionalValueFlags` and the words, of `gsd_run` verbs alone. The test was read and not run.

## Observable truths

1. **VERIFIED.** UP-0022 has both reviews of #7127, what `02cf1b03a7` and `db8a0f4eed` changed, and the review request
   of 05:20:56Z. That sentence differs from the plan on purpose.
2. **VERIFIED.** The section Contract of UP-0022 counts an output that a link leads into the project, and names the
   widening with 2026-12-31.
3. **VERIFIED.** UP-0036 says why the review covered the conflict alone, what `3694d053e2` changed, what Codex found and
   that the full review is awaited. Its design summary now says that no workflow decides the rule a second time, which
   agrees with the entry that both workflows still state it.
4. **VERIFIED.** The body of #7675 and the reply on #5338 in the records equal the live texts of the first snapshot. The
   body was compared again after `92feff37`.
5. **VERIFIED.** UP-0001 puts #5326 and #5338 in Release 5.6.0 and quotes the reason of `smcvb`.
6. **VERIFIED.** UP-0004 names the approval and the requested reviewers.
7. **VERIFIED.** UP-0039 names #5450 and the release it waits for and stays `reported`. Its sentence on the unhandled
   failure is now bound to `04b3deade8`.
8. **VERIFIED.** UP-0001, UP-0022 and UP-0036 say that no run was made, on the agent's recommendation with the author's
   agreement, which is the author's decision that the plan names. `fdb42e7e22` changes only six `@since` tags, as
   UP-0001 says.
9. **VERIFIED.** No row of the work plan gives #5338 the milestone 5.5.0 or waits for an answer on #5446. The merge kept
   the rows of this task and the F10 entry of #399.
10. **VERIFIED.** The skill holds the lint with its base, the launchers and the corrected declaration rule.

**Score:** 10/10.

## Citations of `docs/tooling.md` after #399

No file of this task points a reader to a section that the page no longer has.

- The six records, the skill, the PLAN and the SUMMARY do not cite the page.
- The work plan cites it in the hot-files line, without a section, and in entries marked done (B1, C3, C6, D3, D4, F7,
  F10). Some of these name a part that has moved, such as "review criteria" in B1. They record what a task touched, so
  they stay.

## Checks

- At `db796214`, `verify.artifacts`: 6 of 6 pass, and `verify.key-links`: 1 of 1 passes.
- At `db796214`, lint steps `vale`, `typos`, `editorconfig`, `latin-script`, `link-cycles`, `link-anchors` and
  `claude-md-citations`: 7 passed, 0 failed.
- At `f86aa23c` and `6cc705eb`, the changed sentences were read, the commit of `fdb42e7e22` was compared in the local
  Axon Framework clone and the digest was renewed. No lint step was run again.
- No whole lint, Gradle build or Qodana. No GitHub call after the first round.

**Not verified.** These come from the orchestrator or the plan and stand in no snapshot:

- the author's approvals and decisions and the confirmations of changed sections;
- who recommended to leave out the CodeRabbit runs or to fix F1, and that the author agreed;
- what the review agents concluded beyond the files of Codex;
- which tests fail on which commit, the probe with a link from outside, and the 1804 violations with a plain `next`.

## Requirements

- **UPS-01:** satisfied. Each record keeps its status and links, and its new facts match their sources.
- **UPS-03:** satisfied for this task. The task published nothing.

## ADR-0029, Confirmation

Asked about each whole artifact. The questions are purpose, one owner, direction of links, name and place.

| Artifact       | 1   | 2   | 3   | 4   | 5   |
| -------------- | --- | --- | --- | --- | --- |
| UP-0001        | yes | yes | yes | yes | yes |
| UP-0004        | yes | yes | yes | yes | yes |
| UP-0022        | yes | yes | yes | yes | yes |
| UP-0034        | yes | yes | yes | yes | yes |
| UP-0036        | yes | yes | yes | yes | yes |
| UP-0039        | yes | yes | yes | yes | yes |
| Work plan      | yes | no  | yes | yes | yes |
| gsd-core skill | yes | no  | yes | yes | yes |

- **Work plan, question 2:** its rows restate milestones and merge states that the records own. The pattern is older
  than this task.
- **Skill, question 2:** the launcher section restates rules of gsd-core. The orchestrator keeps it on purpose: the
  skill says what an agent does and links the owner in gsd-core for the reason.
- **Place, question 5:** the dated entries stand after the earlier ones of their record, UP-0039 keeps the merged fix
  under Removal criteria, and the two skill sections stand among the checks.

## Advisory (new scope, unevidenced)

None.

## Minor remarks

None of these changes the score.

1. **SUMMARY, lines 120 to 122:** "both left as they are" and "The record says that the author is to request" no longer
   hold for point 1, which the same paragraph says was corrected. Fix: "The record said". The rationale of D1 (line 43)
   still calls the sentence of UP-0022 overtaken.
2. **UP-0036**, the section Contract still names `next` at `37980e4569` as core, while the published head holds `next`
   at `9a68b8cefa`. The orchestrator leaves the confirmed text as it is.
3. **UP-0022**, the section Local CodeRabbit review says that the author confirmed it "on the same day", 2026-12-25, and
   the paragraph on the runs left out on 2026-12-31 follows that sentence. The sentence is true of the older text.

## Author's confirmation before the merge

The plan asks the author to confirm the changed sections Contract of UP-0001 and UP-0022, the second with its widening,
and Local CodeRabbit review of UP-0001, UP-0022 and UP-0036.

Note of the orchestrator, 2026-12-31: the author confirmed all five from an explanation of their content. `6cc705eb`
then reworded the sentences on the runs that were left out, because the author asked to name the agent's recommendation.
