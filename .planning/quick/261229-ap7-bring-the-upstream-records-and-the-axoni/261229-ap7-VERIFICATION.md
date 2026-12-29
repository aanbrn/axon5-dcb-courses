---
phase: quick-261229-ap7
verified: 2026-12-29T06:17:27Z
status: passed
score: 11/11 must-haves verified
covered_files:
  - ".claude/skills/contribute-to-axoniq/SKILL.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261229-ap7-bring-the-upstream-records-and-the-axoni/261229-ap7-PLAN.md"
  - ".planning/quick/261229-ap7-bring-the-upstream-records-and-the-axoni/261229-ap7-SUMMARY.md"
  - ".planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md"
  - ".planning/todos/pending/2026-12-28-report-that-a-decorator-bean-can-get-lost-silently-to-axonfr.md"
  - "docs/upstream/0001-decision-capture-extension-point.md"
  - "docs/upstream/0002-conflict-diagnosis-completion-exception.md"
  - "docs/upstream/0004-tag-resolver-value-classes.md"
  - "docs/upstream/0020-record-component-tag-resolved-twice.md"
  - "docs/upstream/0032-tag-resolver-contract.md"
  - "docs/upstream/0036-gsd-quick-validate-default.md"
covered_digest: "v4:sha256:256651f547853de525d9ba1b274c014defa069794d1c1fa82bdeacaccfa56cd5"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 11/11
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261229-ap7: Upstream records and the Axoniq skill, Verification Report

**Goal:** the six upstream records, the work plan, the pending todos and the skill `contribute-to-axoniq` state what is
published and merged up to 2026-12-29.
**Verified:** 2026-12-29T06:17:27Z
**Status:** passed
**Re-verification:** yes, after `c2fc9733` (records) and `8f3447c3` (two new sections of the skill)
**Head verified:** `8f3447c3` on `gsd/phase-4-upstream-records-december`, base `47344b45`, clean tree apart from this
report

## Observable truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | UP-0001 tells the rework of #5338: review, replies, checks, local CodeRabbit runs, open questions | VERIFIED | The entry on the three runs of 2026-12-25 now names the mode, says which heads were not recorded and who declined the finding; the four saved logs carry "Free OSS limits apply" |
| 2 | `DECORATION_ORDER`, the logging fallback and the `registerDecorator` call appear only as the past | VERIFIED | Not changed |
| 3 | UP-0002 and UP-0020 name both merge commits and milestone 5.5.0 | VERIFIED | UP-0020 now names `1f080bdd91` where it said "that commit" |
| 4 | UP-0004 tells the hook rework of #5387 and its two known limits | VERIFIED | Not changed |
| 5 | UP-0032 records searches, reviews and publication of #5432 to #5437 and what they wait for | VERIFIED | Not changed |
| 6 | The quoted bodies and titles of #5338, #5387 and #7675 are the published ones | VERIFIED | `check.py` reports no body or title |
| 7 | Work plan and pending todos agree with the records | VERIFIED | Not changed |
| 8 | The skill names date and commit of its refresh and holds the new remarks with links | VERIFIED | The additions remove nothing; the three renames they cite were read by GET |
| 9 | No passage of a changed record states as current what the new state has made untrue | VERIFIED | The two record changes add facts only |
| 10 | The records keep the template shape, publications logged | VERIFIED | `checkUpstreamRecords` passes |
| 11 | No hot file changed, nothing written to GitHub | VERIFIED | The two commits change the skill, the SUMMARY, UP-0001 and UP-0020; a skill is not on the list of hot files |

**Score:** 11/11

## The two new sections of the skill

**Title claim.** The `renamed` events confirm it. `smcvb` renamed #5384 (2026-12-08), #5387 and #5423 (2026-12-28), and
each new title has the issue number in brackets, a verb and backticks. Recently merged titles without an issue have no
brackets. `AGENTS.md` and `CONTRIBUTING.md` of the target hold no title rule.

**Contradictions.** ADR-0030 has no rule that the findings section breaks. Step "Inspection" of
`upstream-contribution` accepts reflection-only fixtures "only by the author's decision", and the new section records
such a standing decision. Inside `contribute-to-axoniq` one tension exists, finding 1 below.

**ADR-0029, the skill as a whole.**

1. One purpose: yes, what work in an AxonIQ repository needs on top of `upstream-contribution`.
2. Rules written only here: yes. The accepted kinds are particular to Axon Framework; the general rule stays in
   `upstream-contribution`.
3. Links point to owners: yes. The inspection steps point to `upstream-contribution`.
4. Name and description state the purpose: yes. Titles fall under how people write there, the accepted findings under
   the checks.
5. Placed where it belongs, with its facts: yes. The title stands beside the description of a pull request, and the
   findings after the inspection under Checks.

## Merge gate, not a gap

ADR-0030 has the author confirm the sections Contract (UP-0001, UP-0004) and Local CodeRabbit review (UP-0001, UP-0004,
UP-0032). The orchestrator shows them when it asks for the merge. Neither the goal nor the must-haves of the plan hold
this confirmation.

## Checks run at `8f3447c3`

| Command | Result |
|---------|--------|
| `check.py` (extracted as the plan does, `python3 -I`, without `--fill`) | exit 1 with two lines: UP-0001 does not hold blocks `0001-contract` and `0001-copy`. Both expected: the Contract and the sentence on the declined finding differ from the plan on purpose |
| `mise x -- ./gradlew spotlessCheck checkUpstreamRecords --console=plain` | exit 0 |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | exit 0, 17 of 17 steps, 5 Vale warnings as before |

## Open findings, none with an effect on the status

1. **Warning, skill line 226 against lines 322-333.** The block on the Javadoc check still says "Fix every warning on a
   line that the change adds", while the new section lets two kinds of that check stay (a default constructor without a
   comment, a missing `@param` on a record constructor). The title of the new section names the Javadoc check, so a
   reader can tell it is the exception, but the first sentence does not point to it. Fix: end the sentence with
   ", apart from the kinds of 'Findings of the Javadoc check and the inspection that may stay'". This should be done
   before the pull request merges.
2. **Minor, skill line 325.** It says the author decided after accepting the kinds "on #5338, #5387 and #5437". The
   records of #5338 and #5387 hold such an acceptance. UP-0032 only says that Qodana ran on `3eb7deef9c`, with no
   finding and no acceptance, and the SUMMARY says "both pull requests". Either UP-0032 records it or #5437 leaves the
   sentence.
3. **Minor, the title section.** "renamed three pull requests to this form" is true but not all of them: `smcvb` also
   renamed #5208 to this form on 2026-12-28, and gave #5392 the brackets without backticks. The parent section says
   "Read on 2026-12-27", and two of the three renames are of 2026-12-28.
4. **Info.** The title of #5338, "Report append outcomes to an AppendObserver", does not meet the new rule. Changing it
   is a change on GitHub that needs the author's approval and is outside this task.
5. **Minor, work plan, unit G1.** "a second quick task" in the same pull request is not in the unit or quick-task
   counts. The orchestrator states that no count changes.

The three other findings of the previous report are settled by `c2fc9733`.

## Not verified

Search queries and their times, what Codex and Opus reported, module test counts, Qodana and Javadoc results of #5437,
the "test helper" finding of #5338 (not in the saved Qodana logs), and the heads and base of some local CodeRabbit runs.
The author's decisions of 2026-12-28 and 2026-12-29 stand as reported by the orchestrator.

---

_Verifier: Claude (gsd-verifier)_
