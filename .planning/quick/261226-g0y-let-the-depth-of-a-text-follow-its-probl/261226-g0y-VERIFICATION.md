---
phase: quick-261226-g0y
verified: 2026-12-26T05:24:29Z
status: passed
score: 10/10 must-haves verified
covered_files:
  - ".claude/skills/contribute-to-axoniq/SKILL.md"
  - ".claude/skills/upstream-contribution/SKILL.md"
  - ".claude/skills/writing-for-readers/SKILL.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261226-g0y-let-the-depth-of-a-text-follow-its-probl/261226-g0y-PLAN.md"
  - ".planning/quick/261226-g0y-let-the-depth-of-a-text-follow-its-probl/261226-g0y-SUMMARY.md"
  - "docs/upstream/0020-record-component-tag-resolved-twice.md"
covered_digest: "v4:sha256:d9ec150aa9f4acc274a9e0c6ae07609461c566ac84de5d6a600b9d3d5ae8ca03"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 10/10
  gaps_closed:
    - "WR-01: the Axon issue rule rests on the practice of the maintainers"
    - "WR-02: the pull request body bullet no longer repeats the depth rule"
    - "WR-03: the two example texts are praised for their order only"
    - "WR-04: the compared example is named as that of issue-from-notes"
    - "IN-01: point 6 goes one level down where the problem needs it"
    - "IN-06: the practice reads mostly, and the pointer to the detail tree is gone from the Axon paragraph"
  gaps_remaining: []
  regressions: []
---

# Quick Task 261226-g0y Verification Report

**Task goal:** a simple text gets one level and a complex one unfolds step by step (owned by `writing-for-readers`), an
upstream pull request body follows the form of the target and the depth rule, Axon issues start from Axon's own form,
the precedence sentence rests on ADR-0030, leaving the release notes alone is stated as practice, and unit U4 is closed.

**Verified:** 2026-12-26T05:24:29Z
**Status:** passed. No blocker and no open warning.
**Re-verification:** Yes, the third run, of commit `b293ba4f` after `baad51a6`.

## Goal Achievement

### Observable Truths

| #   | Truth (from the plan)                                                        | Status   | Evidence |
| --- | ---------------------------------------------------------------------------- | -------- | -------- |
| 1   | `writing-for-readers` owns how deep the detail tree goes                     | VERIFIED | Point 6. The body bullet of `upstream-contribution` only cites it. |
| 2   | Nothing else in `writing-for-readers` contradicts the rule                   | VERIFIED | Sketch, headings sentence, check question 7, point 6 opening and the two examples read. |
| 3   | No fixed pull request body; form of the target, user gain first, depth cited | VERIFIED | The bullet cites the detail tree for depth and sections and names the typical ones. |
| 4   | A lone Axon issue reaches the rules                                          | VERIFIED | `upstream-contribution`, section "Before drafting". |
| 5   | Issues start from `issue-from-notes`; statements linked or marked            | VERIFIED | Section "Write an issue": the target's example by name, the practice with #5311. See below. |
| 6   | Precedence sentence leaves the terms to ADR-0030                             | VERIFIED | Unchanged since the first run. |
| 7   | Release notes item rests on practice and leaves room for a request           | VERIFIED | Unchanged since the first run. |
| 8   | UP-0020 names only what the author approved                                  | VERIFIED | Unchanged since the first run. |
| 9   | U4 done, with what was dropped, why, and where the method is                 | VERIFIED | Unchanged since the first run. |
| 10  | No description, ADR or `.claude/CLAUDE.md` change                            | VERIFIED | `b293ba4f` changes the skill paragraph and text A2 of the PLAN only. |

**Score:** 10/10 truths verified.

### The Axon issue paragraph against GitHub (GET only, second run)

| Claim | Evidence | Status |
| ----- | -------- | ------ |
| The enhancement example of `issue-from-notes` explains in the description and takes one sentence each | `references/examples.md` at `8f1497e83b`, AxonIQ/AxonFramework#3929 | VERIFIED |
| #5311 puts today's behaviour under Current Behaviour and the options under Wanted Behaviour | #5311 by smcvb | VERIFIED |
| For a complex problem the maintainers mostly give every section its own material | Count below | VERIFIED |

Count: enhancement and feature issues of the maintainers with all template sections, from the newest 16 pages of issues
and pull requests, without the AI marks that the study filters on. "Spread" means more than 40 words in both Current and
Wanted Behaviour; the size is that of the description and these two sections.

| Size              | Spread   | By author |
| ----------------- | -------- | --------- |
| 400 words or more | 8 of 9   | hatzlj 4/4, MateuszNaKodach 2/2, smcvb 1/1, hjohn 1/2 |
| 250 words or more | 16 of 27 | hatzlj 8/10, MateuszNaKodach 5/6, hjohn 1/2, smcvb 2/9 |

The SUMMARY quotes the first row correctly. The word "mostly" fits both rows.

### Plan Comparison

The comparison of the plan's texts against `8d0b0701` differs for `writing-for-readers` in exactly the two places that
the SUMMARY names. `upstream-contribution`, `contribute-to-axoniq`, the work plan and UP-0020 match.

### Behavioral Spot-Checks

| Check | Result | Status |
| ----- | ------ | ------ |
| Lint and `spotlessCheck` on `b293ba4f` | run by the orchestrator beside this run | not repeated |
| 12 lint steps that read the skills, on `baad51a6` | 12 passed | PASS |
| 11 linked quotes against their comments | first run; no quoted line changed | PASS |

### Requirements Coverage

UPS-03: satisfied for this task. The approval gate of ADR-0030 is unchanged.

## Findings

No open warning.

Notes kept from earlier runs, none of them a gap of this task:

- **IN-02.** The description of `contribute-to-axoniq` is unchanged on purpose.
- **IN-03.** The dropped list of U4 matches the author's decision.
- **IN-04.** The two-way use between `upstream-contribution` and the project skills, and its "body words" budget, are
  older than this task.

## Review questions of ADR-0029, whole artifacts

| Artifact                  | 1 one purpose | 2 one owner | 3 links | 4 name |
| ------------------------- | ------------- | ----------- | ------- | ------ |
| `writing-for-readers`     | yes           | no, older: point 5, check question 5 and the triage restate ADR-0044 (todo of 2026-12-23) | yes | yes |
| `upstream-contribution`   | yes           | yes         | yes by the check; see IN-04 | yes |
| `contribute-to-axoniq`    | yes           | yes         | yes     | yes    |
| Work plan U4              | yes           | yes         | yes     | yes    |
| Record UP-0020            | yes           | yes         | yes     | yes    |

## Human Verification Required

None. The author approved the wording, and clarity is the author's to confirm (ADR-0044). The wording of `baad51a6` and
`b293ba4f` is newer than that approval as this verifier knows it. How a later agent reads the rules (SUMMARY coverage
D4) has no test.

---

_Verified: 2026-12-26T05:24:29Z_
_Verifier: Claude (gsd-verifier)_
