---
created: 2026-12-23T07:59:08.035Z
title: Keep the meaning rule of ADR-0044 only in ADR-0044
area: docs
severity: minor
files:
  - .claude/skills/independent-reviews/SKILL.md:46-51
  - .claude/skills/writing-for-readers/SKILL.md:56-58
  - .claude/skills/writing-for-readers/SKILL.md:85
  - .claude/skills/writing-for-readers/SKILL.md:113-116
  - docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md:41-48
completed: 2027-01-01
status: completed
---

## Problem

ADR-0044 owns the rule that a finding on a text counts when the change makes the meaning fuller or clearer, with no
length norm. It is restated (question 2 of ADR-0029) in:

- `.claude/skills/independent-reviews/SKILL.md:47-49`, the brief of the fact pass, although `:14` and `:51` cite the ADR
- `.claude/skills/writing-for-readers/SKILL.md:56-58`, point 5 of the pattern
- `.claude/skills/writing-for-readers/SKILL.md:85`, check question 5
- `.claude/skills/writing-for-readers/SKILL.md:113-116`, the triage bullets, to the extent that they repeat the rule
  and add no case of their own

A completed todo of 2026-12-18 judged the short glosses in `upstream-contribution` and `docs/tooling.md`; it did not
cover these places.

## Solution

End state: the rule is written in ADR-0044 alone. A skill keeps what is its own, a writing instruction, a check
question or a triage case, and cites the ADR where the finding rule is meant. A brief that goes to a reviewer who
cannot read the repository may need the words; decide that case and record why it is or is not a copy. Proof: each
listed place is either a citation or a named instruction of the skill, and `mise x -- scripts/lint.sh` passes. Size S.

## Outcome

Done in quick task 270101-fvt. ADR-0044 did not change, and no `description` of a skill did. The line numbers above are
those of 2026-12-23; the places are named here by what they are.

- The brief of the fact pass (`independent-reviews`) was a copy. The skill now cites the ADR and has the brief quote it.
  The agent that writes the brief can read the ADR, so the words belong in the brief and not in the skill.
- Of the triage bullets (`writing-for-readers`) one was a copy, the one on a declined addition. It now names points 4
  and 5 of the pattern. It had already drifted: on 2026-12-30 point 5 gained two kinds of addition that do not belong,
  and the bullet did not. The other three bullets are cases of their own and stay.
- Point 5 of the pattern and check question 5 stay. They tell the writer what to put into a text before any finding
  exists, while the ADR judges findings. The same holds for point 4, which this todo did not list.
