---
phase: quick-261227-m9k
plan: 01
subsystem: docs
tags: [upstream-contribution, skills, adr-0030, detekt, gsd-core, axon-framework]

requires: []
provides:
  - a section "How people write there" in the skills for detekt, gsd-core and AxonIQ, with real examples
  - one rule in upstream-contribution to start a draft from that section and to compare it before the author sees it
  - the decision in ADR-0030 that a gap in a project skill is reported to the author, and the steps in the skill
  - questions about style, place and unsupported choices in the briefs of the fact pass and of Codex
affects: [upstream drafts and patches, refresh of a project skill, a skill for a further upstream project]

actuals:
  tokens: 10282
  tasks: 2
  commits: 2
commits: 2
plan_head_before: a66e516b02482d2cd9f6e19fef750a51abb27af8
plan_head_after: 38572311d1d197bde439fa3a2ef4a84e4ca8ba89

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .claude/skills/upstream-contribution/SKILL.md
    - .claude/skills/contribute-to-detekt/SKILL.md
    - .claude/skills/contribute-to-gsd-core/SKILL.md
    - .claude/skills/contribute-to-axoniq/SKILL.md
    - .claude/skills/independent-reviews/SKILL.md
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md

key-decisions:
  - "Corrected one sentence of T10, because its example asks only for the reason: 'A reviewer asks for the reason when it is missing'"

requirements-completed: [UPS-03]

coverage:
  - id: D1
    description: "upstream-contribution holds the rule for every text, the place of a documentation change, the steps for a gap, the content of the section and its refresh"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "check.py of the plan, detekt gsd-core axoniq (required passages present)"
        status: pass
      - kind: other
        ref: "byte comparison of the plan blocks T1-T5 and T11-T13 with the file"
        status: pass
    human_judgment: false
  - id: D2
    description: "ADR-0030 decides that a gap is reported to the author and decided together, and that a clear answer in the project does not stop the work"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "./gradlew checkAdrs"
        status: pass
    human_judgment: true
    rationale: "The paragraph records a decision of the author, so only the author can confirm that it says what was decided"
  - id: D3
    description: "The skills for detekt, gsd-core and AxonIQ say how people write there, with 18, 7 and 19 quotes that stand in their linked texts"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "check.py of the plan, detekt gsd-core axoniq (quotes, groups, permalinks, no bot or own example)"
        status: pass
    human_judgment: true
    rationale: "The statements without a quote were compared with their examples by reading, and no check can do that"
  - id: D4
    description: "The fact pass and the Codex request ask about places that do not fit, the place of a documentation text and choices without a source"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "check.py of the plan (passages of independent-reviews)"
        status: pass
    human_judgment: false

duration: 23min
completed: 2026-12-27
status: complete
---

# Quick Task 261227-m9k: How people of each upstream project write Summary

**The skills for detekt, gsd-core and Axon Framework now say how people there write, a draft starts from that and is
compared with real examples, and every gap in such a skill reaches the author (ADR-0030).**

## Performance

- **Duration:** 23 min
- **Started:** 2026-12-27T11:42:50Z
- **Completed:** 2026-12-27T12:06:36Z
- **Tasks:** 2
- **Files modified:** 6

## Accomplishments

- One rule in `upstream-contribution`: start from the section of the project, take the place of a documentation change
  first, compare before the author sees the text or the patch.
- ADR-0030 holds the decision on a gap, and the new section "When the project gives no clear answer" holds its steps.
- Three project skills describe the four kinds of text with linked examples.
- The briefs of the fact pass and of Codex ask about the same things.

## Task Commits

1. **Task 1: The whole path for detekt** - `abd31bd05bb2e33de7fea40355758ed024472e34` (docs). Tracer verify passed again on the commit before Task 2.
2. **Task 2: The sections for gsd-core and AxonIQ** - `38572311` (docs)

SUMMARY.md, STATE.md and PLAN.md are not committed here; the orchestrator does that.

## Quotes per project

| Project | Quotes | Minimum of the plan |
| ------- | ------ | ------------------- |
| detekt  | 18     | 16                  |
| gsd-core | 7     | 6                   |
| axoniq  | 19     | 17                  |

## Statements compared by reading

Every example that T6, T9, T10 and T17 link was opened.

- **detekt:** the closing line of #9691 and #9871; prose for a complex change (#9911); the Kotlin snippet (#9829); the
  Problem and Fix headings (#9894); the folded trace (#9847); the quote and answer form of #9881; the first and last
  words of the #10018 answer; the Gradle issue behind the `Detekt.kt` comment; "Code Conventions" in `AGENTS.md`; the
  KDoc of `GradleCompat.kt`; the squash message of #9987 and `d49148d`; the autogenerated sidebar; the linked lines of
  `configurations.mdx`, `function-signatures.mdx`, `gradle.mdx` and `memory.mdx`; the migration guide diff of #9672;
  the `diff` blocks and the admonitions of the pages at `b79d997b`; `bots/dangerfile.js`.
- **gsd-core:** the marker of trek-e; the fix template and the headings of #7499; "Contributor requirements",
  "Pre-work requirements" and "CR-loop discipline" in `docs/contributor-standards.md` (the last one asks for no reply
  when a thread is resolved); "Code Style" and "Documentation Updates" in `CONTRIBUTING.md`; `docs/README.md`; the
  answers on #7092 and #5454; the four code and test lines; the squash message `fa6d574`; the doc diffs of #6882 and
  #7477; the how-to page and the changeset.
- **Axon Framework:** the shape of #5318, #5342, #5396, #5302; the answers on #5310 and #5337; the table of
  measurements that smcvb answered on #5302; the private methods of `AnnotationBasedTagResolver` (one has Javadoc);
  the comment in `InMemoryEventStorageEngine`; `61e89c7`; the three sections of `AGENTS.md`, the rule file and
  "Writing Style" in `docs/AGENTS.md`; the two pages; the documentation files of #5172, #5153, #5219, #5302 and #5057.

The rule files of gsd-core and Axon Framework were read on `next` and `main`.

## Sentences that differ from the plan's texts

The executor changed one, in `contribute-to-axoniq` (T10). The corrections after the merge are under Issues Encountered.

- **Plan:** "A reviewer asks for them when they are missing"
- **File:** "A reviewer asks for the reason when it is missing"
- **Reason:** the linked comment on AxonIQ/AxonFramework#5396 quotes a reviewer who asks why, and nobody there asks
  where the problem surfaced.

## Review questions of ADR-0029

| Artifact | One purpose | Each rule once | Links | Name |
| -------- | ----------- | -------------- | ----- | ---- |
| `upstream-contribution` | yes, the steps for every upstream text or patch | yes: the comparison is told in "Writing the text", the body bullet and step 4 point to it | to the owners; project skills by pattern only | fits |
| ADR-0030 | yes | yes: the decision here, the steps in the skill | none added | fits |
| `contribute-to-detekt` | yes | yes: the rule on the copies stands in "The documentation" alone, and the new section points there | none added | fits |
| `contribute-to-gsd-core` | yes | yes | to rule files of the target | fits |
| `contribute-to-axoniq` | yes | yes | to rule files and the docs skill of the target | fits |
| `independent-reviews` | yes | yes: it owns the questions, the style stays with the project skill | names no upstream skill, no cycle (`link-cycles`) | fits |

One overlap remains as the plan designed it: step 1 of "When the project gives no clear answer" and "Approval and
publication" both say that the approval message names a gap.

## Verification

Commit `38572311d1d197bde439fa3a2ef4a84e4ca8ba89` unless named.

| Command | Result |
| ------- | ------ |
| `python3 -I check.py detekt gsd-core axoniq` | exit 0; 18, 7, 19 quotes |
| file list of `origin/main...HEAD` without `.planning`, and no changed `description:` or `Last refresh:` line | exit 0; the six files |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 17 steps, 17 passed |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 step, 1 passed |
| `mise x -- ./gradlew spotlessCheck checkAdrs checkUpstreamRecords :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL; the named tasks up-to-date or from the cache |
| Task 1 verify (check script for detekt, eight lint steps, Gradle without `checkUpstreamRecords`) on `abd31bd05bb2e33de7fea40355758ed024472e34` | passed |

No Qodana run: no Kotlin or Gradle file changed.

## Decisions Made

- The commit trailer is `Co-Authored-By: Claude Sonnet 5.6`, the model that made the commits, as the attribution
  instruction of the harness says. The task prompt named Opus 5.6.

## Deviations from Plan

**1. [Rule 1 - Bug] A statement of T10 went beyond its example** - see "Sentences that differ from the plan's texts".
Found during Task 2, committed in `38572311`.

**Total deviations:** 1 auto-fixed, plus the trailer noted under Decisions Made.

## Issues Encountered

The executor reported five statements that said more than their examples. The orchestrator corrected them after the merge
of the executor's branch: when a closing line stands first and what a description opens with, what #9871 shows and why
`website/sidebars.js` stays unchanged (detekt), what the template of gsd-core asks for, and that only the recent reviews
of trek-e carry the mark.

The same commit adds two requests of the review of 2026-12-27 on detekt/detekt#9993 to "What the maintainers keep asking
for": a functional test for a promise about what detekt does when it runs, and documentation in a pull request of its own.

The verifier then found three statements that turned one example into a habit of the project: the names of tests and the
comments of gsd-core, and the headings of abuijze. They now say how common each form is, and the subject of a commit in
gsd-core follows the imperative mood that `CONTRIBUTING.md` asks for, against the practice there.

Its second pass found more statements of that kind in all three skills. They are corrected as well, and
`upstream-contribution` now says that a statement about a habit rests on a count of recent texts, not on one example.

## Known Stubs

None.

## User Setup Required

None.

## Next Step Readiness

The orchestrator merges the two commits and commits SUMMARY.md and STATE.md. The next upstream draft, the reply for
detekt/detekt#9993 included, can start from the new sections.

## Self-Check: PASSED

The six changed files and the SUMMARY exist, and both task commits are ancestors of HEAD.
