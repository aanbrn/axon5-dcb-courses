---
phase: quick-261227-m9k
verified: 2026-12-27T12:54:24Z
status: passed
score: 10/10 must-haves verified
covered_files:
  - .claude/skills/contribute-to-axoniq/SKILL.md
  - .claude/skills/contribute-to-detekt/SKILL.md
  - .claude/skills/contribute-to-gsd-core/SKILL.md
  - .claude/skills/independent-reviews/SKILL.md
  - .claude/skills/upstream-contribution/SKILL.md
  - .planning/quick/261227-m9k-start-upstream-pull-request-descriptions/261227-m9k-PLAN.md
  - .planning/quick/261227-m9k-start-upstream-pull-request-descriptions/261227-m9k-SUMMARY.md
  - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
covered_digest: "v4:sha256:1d75b0b4968308d89c98e0ecdfcd91b2af1075535dbe720083dd4b2306afd635"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 10/10
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick Task 261227-m9k Verification Report

**Task goal:** Every upstream project's skill holds how texts are written there (style, not character counts): pull
request descriptions, comments and answers to reviews, what a patch writes into the files, and the documentation. Drafts
start from that section and are compared with it before the author sees them, and a gap in a skill is always reported to
the author and decided together.

**Verified:** 2026-12-27T12:54:24Z, at `24cfe1d9`, with the present `SUMMARY.md`
**Status:** passed
**Re-verification:** Yes, after `24cfe1d9`, which changes one sentence on the backport comment in `contribute-to-axoniq`

The changed sentence holds against the counts, so the first note of the previous report is settled. On the caller's
instruction this pass reran only the plan's check script and the typos, vale, editorconfig and link steps of
`scripts/lint.sh`. The rest of truth 10 is carried over from `ee08ef93`.

## Goal Achievement

### Observable Truths

| #  | Truth (from the plan) | Status | Evidence |
| -- | --------------------- | ------ | -------- |
| 1  | Each project skill says how each kind of text is written there, with examples; gsd-core says there is no human style | VERIFIED | All three sections have the four groups with links; gsd-core states no human style; the two false statements are corrected |
| 2  | `upstream-contribution` makes every draft start from the section and compares text and patch before the author sees them; one place, two pointers | VERIFIED (regression check) | Those passages are unchanged |
| 3  | A documentation change begins with its place; the approval message names it with its reason | VERIFIED (regression check) | Unchanged |
| 4  | ADR-0030 decides that a gap is reported and decided together; the skill holds the steps; a subagent names every gap | VERIFIED (regression check) | Unchanged |
| 5  | The list of what a project skill holds names the section, and the refresh renews it | VERIFIED | The list now also says that a statement about a habit rests on a count; the refresh step is unchanged |
| 6  | Fact pass and Codex are asked about misfits, the place of a documentation text and choices without a source | VERIFIED (regression check) | Unchanged |
| 7  | What was agreed on 2026-12-27 stands in the skill of each project as a plain rule | VERIFIED | The corrections keep the agreed rules |
| 8  | Every quote of the three sections stands in its linked public source; no example by a bot or by us | VERIFIED | Plan's check script at `24cfe1d9`: exit 0, 18 detekt, 6 gsd-core, 19 axoniq quotes |
| 9  | No section sets a length, and no rule of ours is presented as a target's rule | VERIFIED | No counts of words or lines added |
| 10 | Full `scripts/lint.sh`, `checkAdrs`, `checkUpstreamRecords`, `spotlessCheck` and the architecture suites pass on the last commit | VERIFIED | Full lint (18 of 18 steps) and the Gradle checks passed at `ee08ef93`. The only later change is one sentence in one skill: the 5 selected lint steps pass at `24cfe1d9`. The full lint and the Gradle checks, `spotlessCheck` included, were not rerun |

**Score:** 10/10 truths verified (0 present, behavior-unverified)

### The corrections of `ee08ef93` and `24cfe1d9`

| Statement | Against the counts |
| --------- | ------------------ |
| Axon, older branches: smcvb often names them; for a fix of abuijze the maintainers mostly ask for the backport in a comment to the bot | Holds: 23 of 40 backported fixes of smcvb name a branch. All six backported fixes of abuijze (#5050, #5063, #5156, #5159, #5322, #5410) carry a `/backport` comment by him or smcvb, and none names a branch |
| Axon, "Changes:" list can be used | Holds: #5318 and #5337 |
| Axon, headings example #5175 | Holds: it has Problem, Solution and Behaviour change |
| Axon, disagreement: the reason, and what the reviewer is right about when there is something | Holds |
| Axon, Javadoc says what the class does and how it is used | Holds as worded in most of a small sample; no longer claims a code example |
| Axon, commit body: for a fix follow abuijze | Holds: 37 of 51 of his commits with a body mention an earlier state; `61e89c7` is his |
| detekt, voice and stack trace | Hold as now worded |
| detekt, a section on a feature opens with what the reader can do | Not false by the counts, see the info below |
| gsd-core, for a fix the body says what a user met | Holds: 105 of 160 recent fix bodies mention an earlier state, 64 open with it |
| `upstream-contribution`, a habit rests on a count, one example shows only a good way | Present, stated once |

### Advisory (New Scope, Unevidenced)

None.

### Required Artifacts

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `.claude/skills/upstream-contribution/SKILL.md` | VERIFIED | Holds the gap section, the section description and the count rule |
| `docs/adr/0030-upstream-publication-after-reviews-and-approval.md` | VERIFIED | Unchanged |
| `.claude/skills/contribute-to-detekt/SKILL.md` | VERIFIED | Section substantive and linked |
| `.claude/skills/contribute-to-gsd-core/SKILL.md` | VERIFIED | Section substantive and linked |
| `.claude/skills/contribute-to-axoniq/SKILL.md` | VERIFIED | Section substantive and linked; both gaps closed |
| `.claude/skills/independent-reviews/SKILL.md` | VERIFIED | Unchanged |

### Key Link Verification

| From | To | Status | Details |
| ---- | -- | ------ | ------- |
| `upstream-contribution` | "How people write there" of each project skill | WIRED | The heading exists in all three project skills |
| `upstream-contribution` | ADR-0030 (part Pull requests) | WIRED | Cited for the template and for the gap |
| `upstream-contribution` | `writing-for-readers`, point 4 of the pattern | WIRED | Unchanged |

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Quotes, groups, permalinks and passages, at `24cfe1d9` | `python3 -I check.py detekt gsd-core axoniq` | exit 0 | PASS |
| Gradle checks, at `ee08ef93` | `./gradlew spotlessCheck checkAdrs checkUpstreamRecords :architecture-rules:architectureTest :code-rules:architectureTest` | BUILD SUCCESSFUL | PASS |
| Full lint, at `ee08ef93` | the two logs of the two halves | 18 of 18 steps | PASS |
| Selected lint steps, at `24cfe1d9` | `scripts/lint.sh editorconfig typos vale link-cycles link-anchors` | 5 of 5 steps | PASS |
| Files changed against the base, without `.planning` | `git diff --name-only 0d1f9f48..HEAD` | the six files; no `description:` or `Last refresh:` line changed | PASS |

Probe Execution and Data-Flow Trace: not applicable, documentation only. No Kotlin or Gradle file changed, so Qodana
does not apply.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| UPS-03 | SATISFIED | The approval gate is unchanged, and the approval message also names gaps and the place of a documentation change |

### Anti-Patterns and Notes

No `TBD`, `FIXME`, `XXX` or `TODO` in the added lines.

| File | Finding | Severity | Impact |
| ---- | ------- | -------- | ------ |
| `contribute-to-axoniq` | "The text names the older branches" reads as universal before the next sentences narrow it | Info | Wording |
| `contribute-to-detekt` | "A section on a feature opens with what the reader can do": the count of the second pass (33 of 83) covered all sections, not the ones on features | Info | The narrower statement has no count here |
| `upstream-contribution` | Steps 1 and 2 of the gap section follow the second ADR paragraph closely | Info | Left on purpose |
| `contribute-to-gsd-core` | "A subject keeps to its 72 characters" copies a number of the target's rule file | Info | Agreed rule of the plan |

### ADR-0029 Review Questions (whole artifacts)

| Artifact | 1. One purpose | 2. Each rule once | 3. Links to owners, no ring | 4. Name states the purpose |
| -------- | -------------- | ----------------- | --------------------------- | -------------------------- |
| `upstream-contribution` | yes | yes, with the close paraphrase of ADR-0030 noted above; the gap in the approval message is named twice within the file | yes | yes |
| ADR-0030 | yes; the gap paragraph stands under "Pull requests" although it also covers a lone issue or comment | yes | yes | yes |
| `contribute-to-detekt` | yes | yes across artifacts; within the file the comment bullet overlaps "Write few comments in the code" | yes | yes |
| `contribute-to-gsd-core` | yes | yes | yes, to the rule files of the target | yes |
| `contribute-to-axoniq` | yes | yes | yes | yes |
| `independent-reviews` | yes | yes, it owns the questions only | yes | yes |

### Human Verification Required

None.

### Gaps Summary

No gaps. The rule that a gap is reported, the steps, the start of drafts from the section, the review questions and the
three sections exist and are wired, and the statements found false in the earlier passes are corrected.

---

_Verified: 2026-12-27T12:54:24Z_
_Verifier: Claude (gsd-verifier)_
