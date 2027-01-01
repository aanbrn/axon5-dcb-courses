---
phase: quick-270101-ka5
verified: 2027-01-01T08:07:50Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - ".claude/skills/contribute-to-gsd-core/SKILL.md"
  - ".planning/quick/270101-ka5-the-skill-contribute-to-gsd-core-says-ho/270101-ka5-PLAN.md"
  - ".planning/quick/270101-ka5-the-skill-contribute-to-gsd-core-says-ho/270101-ka5-SUMMARY.md"
covered_digest: "v4:sha256:d52b0df1e538fb1e700c6ac589a2497939c016d9ced2fb2c99999b1c178615e1"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 4/5
  gaps_closed:
    - "Each linked report shows what the sentence beside its link says"
  gaps_remaining: []
  regressions: []
---

# Quick Task 270101-ka5: Verification Report

**Task goal:** the skill `contribute-to-gsd-core` says how a bug report for open-gsd/gsd-core is written, so that nobody
has to work it out from the form again.
**Verified:** 2027-01-01T08:07:50Z, on `ac94193c` (`origin/main` at `edb9f49e` merged)
**Status:** passed
**Re-verification:** Yes, after the edit `9609c3ec` that closes the gap

## The closed gap

The section now says "Each field that you fill in is a section under its label ... Only an optional field may stay out."
Checked against the form on `next`, which has 19 fields, 12 of them required:

| Report | Required fields missing | Optional fields left out | Against the sentence |
|--------|-------------------------|--------------------------|----------------------|
| #7321 (the example) | none | GSD Configuration, GSD State, Runtime settings.json, Workaround, Additional context | holds |
| #7162 | none | none, three hold `_No response_` | holds |
| #8167 | none | GSD Configuration, GSD State, Runtime settings.json | holds |

The count now reads 97 of 125, which the earlier recount and the plan check both reached. The other sentences of the
section are unchanged and were checked in the first run.

## Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | A writer of a bug report with `gh` learns from the skill, before its checks, how fields and title are written and what to name when the problem shows in another program | VERIFIED | The section stands before `## Checks`; optional fields are now answered |
| 2 | What the section asks for follows from `CONTRIBUTING.md` and the form; a habit is claimed only for the title, with the count and the two people left out | VERIFIED | Required and optional follow the form; 97 of 125. Our reports are left out too, as `upstream-contribution` asks |
| 3 | Each linked report shows what the sentence beside its link says | VERIFIED | #7321 as above and its title; #7777 and the comment on #3366 as in the first run |
| 4 | The section names the form as owner, lists no field or choice, sets no length, repeats no rule of `upstream-contribution`, `writing-for-readers` or ADR-0030 | VERIFIED | The edit adds no list and no rule of the others |
| 5 | The rest of the skill is as before, and no other file outside `.planning/` changes | VERIFIED | SHA-256 without the section equals that of `ba70a7d6`; against `origin/main` only the skill and the PLAN differ |

**Score:** 5/5 truths verified (0 present, behavior-unverified)

## The two corrections of the task description

Both are carried by the evidence, as in the first run. Of 125 reports, 46 have all 12 required labels as headings and 3
have all 19, and among the 46, 32 have every dropdown answer word for word: an instruction, not a habit. The 16 reports
about another program mostly give no sentence on why they go to GSD, and their bodies name GSD files or commands.

## Checks of this run

| Check | Result |
|-------|--------|
| Plan check 1, section against the text of the PLAN | fails on purpose: the SUMMARY records the two corrected statements, and `9609c3ec` changes nothing else |
| Plan check 2, skill without the section against `ba70a7d6` | pass |
| Plan check 3, no other file against `origin/main` | pass |
| `scripts/lint.sh` with `claude-md`, `claude-md-citations`, `claude-tracking`, `link-cycles`, `link-anchors`, `vale`, `typos`, `latin-script`, `editorconfig`, `reuse`, `eol` | 11 passed, 0 failed |
| Prettier 3.10.3 `--check` on the skill | pass |

No full lint and no Gradle build. `spotlessCheck` does not read `.claude/`, as the SUMMARY says.

## Artifacts and Key Links

| Item | Status | Details |
|------|--------|---------|
| Section "Write an issue" of the skill | VERIFIED | In place, between the rules of the target and the checks |
| `upstream-contribution` loads the skill of the target | WIRED (manual) | "Load the skill of the project, `contribute-to-<project>`". `verify.key-links` fails only because the pattern of the PLAN, "project skill", is not in that file |

## Review questions of ADR-0029, about the whole skill

1. One purpose: yes.
2. One owner per rule: yes for the section. Older than this task: the gates restate rules of the target with quotes, and
   one sentence restates the approval gate of ADR-0030, as `contribute-to-detekt` does.
3. Links point to owners: yes.
4. Name: yes.
5. Place: yes. Compared with "How people write there", whose groups are pull request texts, patches and documentation,
   and with `upstream-contribution`, read for every project. Precedent: "Write an issue" of `contribute-to-axoniq`.

ADR-0043, ADR-0044 and ADR-0048 are met. UPS-03 is supported and already Complete. No `TBD`, `FIXME`, `XXX` or `TODO`.

## For the Author (information, not held against the status)

- Clarity of the section is confirmed by the author alone (ADR-0044), with the pull request. It is not a must-have of
  this task.
- The SUMMARY describes the correction but names neither its commit `9609c3ec` nor counts it.
- #7321, the example, was closed as a duplicate. It still shows the layout and the title.
- The description of the skill does not name reporting a bug; the task ruled out a change of it.

---

_Verified: 2027-01-01T08:07:50Z_
_Verifier: Claude (gsd-verifier)_
