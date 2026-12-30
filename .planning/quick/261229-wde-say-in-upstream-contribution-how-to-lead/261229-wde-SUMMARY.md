---
phase: quick-261229-wde
plan: 01
subsystem: docs
tags: [upstream, skill, adr]

requires: []
provides:
  - The section "Replying in a thread" of the upstream-contribution skill, six points with their examples
  - The permission of ADR-0030 to follow an answer with a later thought in a further reply
affects: [upstream replies, upstream-contribution, ADR-0030]

actuals:
  tokens: 4600
  tasks: 2
  commits: 1
plan_head_before: 82ddedcc7145016406a741ccd67dcaad89073d95
plan_head_after: 7f3975d81f0a55ffbaab501380cf51d20772468d

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - .planning/quick/261229-wde-say-in-upstream-contribution-how-to-lead/261229-wde-SUMMARY.md
  modified:
    - .claude/skills/upstream-contribution/SKILL.md
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md

key-decisions:
  - "How to answer a maintainer stands in one section of upstream-contribution; the bullet of After publication keeps only the record log"
  - "ADR-0030 allows a later thought in a further reply (author decision of 2026-12-29)"
  - "The condition that an edit is made only while nobody has answered is a proposal of the plan"
  - "No point says which words agree with a remark, or whether to reply in a thread whose code is gone"

requirements-completed: [UPS-03]

coverage:
  - id: D1
    description: "The skill says in six points, each with an example, what an answer in an upstream thread contains and how it reads"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "reverse apply check of the plan's patch block against 7f3975d8"
        status: pass
    human_judgment: true
    rationale: "The author judges whether the sentences say what was meant"
  - id: D2
    description: "Every example of the section says what the published reply behind its link says"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "check.py block of the plan, 12 ok and 0 FAIL on 7f3975d8, exit 1 at the base 82ddedcc"
        status: pass
    human_judgment: false
  - id: D3
    description: "ADR-0030 allows a further reply for a later thought and records it in an update note"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "./gradlew checkAdrs on 7f3975d8"
        status: pass
    human_judgment: true
    rationale: "Whether the bullet no longer reads as if it forbade the reply is a matter of reading"
  - id: D4
    description: "Each of the six points stops one text of the dry read and lets the published one through"
    requirement: UPS-03
    verification:
      - kind: manual_procedural
        ref: "section Dry read of this SUMMARY"
        status: pass
    human_judgment: true
    rationale: "The verdicts are an agent's reading of the points; point 4 stops its text on weak footing"

duration: 31min
completed: 2026-12-30
status: complete
---

# Quick Task 261229-wde: Replies in upstream threads Summary

**The upstream-contribution skill now says in six points, each with an example, how to answer in an upstream thread, and
ADR-0030 allows a later thought in a further reply.**

## Performance

- **Duration:** about 31 min, of which the shell test half of the lint took 1583 s
- **Started:** 2026-12-29T23:15:33Z
- **Tasks:** 2
- **Files modified:** 2, and this SUMMARY

## Accomplishments

- The section "Replying in a thread" stands between "Writing the text" and "Size and scope of a fix pull request".
- The two sentences on what an answer contains moved word for word to its introduction.
- ADR-0030 has one sentence more, an update note of 2026-12-29 and that date in its front matter.

## Task Commits

1. **Task 1: Add the section to the skill and the amendment to ADR-0030** - `7f3975d8` (docs)
2. **Task 2: Dry read, SUMMARY and whole lint** - the commit of this file

The patch of the plan applied unchanged. After the commit, the tracer gate ran the verification of Task 1 again and it
passed.

## Dry read

The five replies were read on GitHub with GET requests. The first version of the reply on #5437 comes from row 6 of the
plan's dry read table, because the REST call returns the current text only. Each verdict was taken from the words of the
point.

| Point | Stops                | Deciding phrase of the stopped text                                                                                                                                                 | The stopped text is                                                                                                | Lets through                                                                                                                  | Deciding phrase of that text                                                                         |
| ----- | -------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------- |
| 1     | Yes                  | "`box-impl` isn't documented, but other code depends on it"                                                                                                                         | published, but its position as a second reply is hypothetical                                                      | Yes, [second reply on `box-impl`](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5084410954)                   | "I did some more digging on `box-impl` and learned two new things"                                   |
| 2     | Yes                  | an edit of the [first answer on #5338](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5087450360) that weighs the extra read anew, against "never for a new thought" | hypothetical                                                                                                       | Yes, [second reply on #5338](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5087733955), and the edit on #5437 | "I kept thinking about this one"; the edit added a person before anybody had answered                |
| 3     | Yes                  | a second reply that calls the reason of the first one wrong                                                                                                                         | hypothetical                                                                                                       | Yes, second reply on #5338                                                                                                    | "I gave the extra read too much weight"                                                              |
| 4     | Yes, on weak footing | "Kotlin compiles calls to it into every class that boxes the value class", with no sentence on what `box-impl` is                                                                   | published ([first answer on `box-impl`](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5080443238)) | Yes, second reply on `box-impl`                                                                                               | "It is the static method that turns the underlying value back into the value class", before the link |
| 5     | Yes                  | "I'd keep `ConflictDiagnosingEventStorageEngine` out of the guide", with no question                                                                                                | published (first answer on #5338)                                                                                  | Yes, second reply on #5338                                                                                                    | "What do you think?"                                                                                 |
| 6     | Yes                  | "an empty string does result in a tag today, with an empty value", with no word on who confirmed it                                                                                 | published (first version of the reply on #5437)                                                                    | Yes, [current reply on #5437](https://github.com/AxonIQ/AxonFramework/pull/5437#discussion_r5084534236)                       | "Mateusz confirmed on the forum that this is expected"                                               |

Two limits of the dry read, with no wording changed:

- **Point 4.** Its headline and its second sentence are about links, and the stopped reply carries none apart from a
  commit hash. The verdict rests on "Explain enough" and on the example, which says that the good reply tells what the
  method does.
- **Point 5.** "Propose and ask", read literally, asks every reply to end with a question. The second reply on
  `box-impl` and the reply on #5437 ask nothing, and they are not in the pair of point 5.

On #5437 the thread holds the maintainer's comment of 09:42:46Z and the reply of 10:14:12Z, edited at 10:15:37Z, so the
edit came before any answer.

## Evidence of the study

Taken over from the plan. The replies of the maintainers were read from GitHub on 2026-12-29, from 2025-12-29 on. In
AxonIQ/AxonFramework these are 5018 comments of smcvb, MateuszNaKodach, hatzlj, abuijze and schananas. They were
searched by phrases, and the 304 places where one of them wrote twice in a row in one thread were read, with the edit
histories. In detekt/detekt it is 536 comments of 3flex and cortinico, searched the same way, and their 30 places. In
open-gsd/gsd-core about 30 comments and reviews of trek-e were read, most of them marked as assisted by an AI. The
counts are matches of phrases, and the sorting of replies into kinds is the planner's. This execution did not repeat the
study.

| Point                             | Practice                                                                                                                                                                                                                                                   | Example                                                                              | Verdict                     |
| --------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------ | --------------------------- |
| 1. Say what you did since         | At least 15 later replies in Axon Framework and two in detekt open with "Thought about it a bit more", "I had a quick look", "I've had a closer look" and the like. gsd-core writes reports with headings instead                                          | [smcvb](https://github.com/AxonIQ/AxonFramework/pull/5251#discussion_r4612803258)    | Holds                       |
| 2. A later thought is a new reply | More than 30 came as a reply of their own. Of about 24 comments edited later than 15 minutes, about eight gained a new thought. In detekt five comments carry a marked "EDIT". Corrections come both ways, as a reply that says "Correction" or as an edit | [smcvb](https://github.com/AxonIQ/AxonFramework/pull/5153#discussion_r4294745509)    | Holds                       |
| 3. Not categorical                | "I was wrong" does not occur in the 5018 comments. An opinion moves with "nicer", "leaning towards" or "revert my words a little". A slip is owned lightly, such as "My bad", in 27 comments                                                               | [smcvb](https://github.com/AxonIQ/AxonFramework/issues/4797#issuecomment-5217308355) | Holds                       |
| 4. Clear without the links        | 418 of 506 replies with a reference say more than six words of their own. The other 88 are notes such as "Done in" with a commit                                                                                                                           | [smcvb](https://github.com/AxonIQ/AxonFramework/pull/4835#issuecomment-5216902892)   | Holds for explanations      |
| 5. Leave the decision             | 95 comments ask back, 75 say that the other person may decide. About four remind somebody of an open question, always a reviewer the author of a pull request                                                                                              | [smcvb](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5075871551)    | Holds                       |
| 6. Who said what                  | 13 comments name a third person for what that person said. No counter-example was found                                                                                                                                                                    | [smcvb](https://github.com/AxonIQ/AxonFramework/pull/4385#discussion_r3040357018)    | Holds, with little evidence |

## Decisions Made

- **Open question.** No point says which words agree with a remark, or whether to reply in a thread whose code is gone.
  Each rests on one reply on detekt/detekt#9993. Words of agreement belong to the style of each project, which its own
  skill holds, and on threads whose code is gone the practice is mixed.
- **"While nobody has answered it" is a proposal of the plan**, not a decision of the author. It stands in point 2 as a
  plain rule that names nobody. Its reason: a maintainer of gsd-core edited a review comment three times while another
  person was answering it, the answer then rested on advice that was gone, and he wrote that follow-ups go into new
  comments from then on
  ([his comment](https://github.com/open-gsd/gsd-core/issues/4629#issuecomment-5639063106)).

## Verification

| Command                                                                                                                                       | Result                                                                                                          | Commit                                        |
| --------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------- | --------------------------------------------- |
| `git apply --reverse --check` of the plan's patch block                                                                                       | exit 0                                                                                                          | the worktree before the commit, then 7f3975d8 |
| `python3 -I` on the plan's `check.py` block                                                                                                   | exit 1 with 7 FAIL at the base; exit 0 with 12 ok after the patch                                               | 82ddedcc, then 7f3975d8                       |
| `mise x -- npx --yes prettier@<catalog version> --check` on the two files                                                                     | exit 0                                                                                                          | the worktree before the commit, then 7f3975d8 |
| `mise x -- ./gradlew --no-watch-fs spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | `BUILD SUCCESSFUL`; the first run took both architecture suites from the build cache, the second was up to date | the content of 7f3975d8, both runs            |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation`                                                                                  | `lint summary: 18 steps, 18 passed, 0 failed, 0 skipped, 0 partial`                                             | 7f3975d8                                      |
| `mise x -- scripts/lint.sh shell-tests-and-isolation`                                                                                         | `lint summary: 1 step, 1 passed, 0 failed, 0 skipped, 0 partial`                                                | 7f3975d8                                      |

The two halves ran side by side and together are the whole lint. No Kotlin, Gradle or build-logic file changed, so
neither a module check nor a Qodana run is due.

## Deviations from Plan

No change to the texts of the plan. Two commands ran in another form, as the dispatch asked: Gradle got `--no-watch-fs`,
and the lint ran in two halves. One GET request beyond the five replies listed the thread on #5437.

## Issues Encountered

None that stops the task. The pre-commit hook printed one Vale warning on line 84 of ADR-0030 (`Google.We`, "our"),
a line of commit b69be943f that this task did not touch, with 0 errors.

## Known Stubs

None.

## Next Phase Readiness

The pull request asks the author no question and names the one condition that the plan proposes itself.

## Self-Check: PASSED

The SUMMARY, the two files of `files_modified` and commit 7f3975d8 exist.
