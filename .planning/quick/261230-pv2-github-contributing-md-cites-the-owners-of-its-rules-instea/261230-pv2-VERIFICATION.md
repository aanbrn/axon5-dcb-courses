---
phase: quick-261230-pv2
verified: 2026-12-30T13:51:44Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".claude/skills/handle-incoming-pull-request/SKILL.md"
  - ".claude/skills/ship-pull-request/SKILL.md"
  - ".github/CONTRIBUTING.md"
  - ".planning/quick/261230-pv2-github-contributing-md-cites-the-owners-of-its-rules-instea/261230-pv2-PLAN.md"
  - ".planning/quick/261230-pv2-github-contributing-md-cites-the-owners-of-its-rules-instea/261230-pv2-SUMMARY.md"
covered_digest: "v4:sha256:43b367664bee2369790bb062216166b350618fef7dab69401fae5c857333179d"
behavior_unverified: 0
overrides_applied: 1
overrides:
  - must_have: "learns what to type so that Claude Code opens the pull request in this repository"
    reason: >-
      A real fork exists only once a contributor opens a pull request from it; the pending todo of 2026-12-30 names that
      condition, and a session with a fake gh behaved as the page says
    accepted_by: "repository author"
    accepted_at: "2026-12-30T13:28:02.834Z"
re_verification:
  previous_status: human_needed
  previous_score: 7/8
  gaps_closed:
    - "W3: the wait condition of the new todo names a pull request prepared through Claude Code (commit 42b24141)"
    - "W4: the skill names the label only for a change of a governed path (commit 42b24141)"
  gaps_remaining: []
  regressions: []
---

# Quick task 261230-pv2: verification report

**Goal:** `.github/CONTRIBUTING.md` tells a contributor what to do and cites the owners of its rules instead of
restating them.
**Verified:** 2026-12-30, lane `gsd/phase-4-small-owners-and-renames` at `42b24141`.
**Status:** passed (one truth counted by override).
**Re-verification:** yes, after the fix of W3 and W4 and the override of truth 4.

## Observable truths

| # | Truth (plan must_haves) | Status | Evidence |
|---|---|---|---|
| 1 | A first-time contributor learns every step from the page | VERIFIED | Unchanged apart from step 5, which says what to type and what to expect |
| 2 | Reasons and details left the page, its last section names the records, each moved statement has its owner | VERIFIED | The limits that step 5 asked for (no auto-merge, merge left to the maintainer) now stand in the skill |
| 3 | Everything asked before is still asked, nothing new | VERIFIED | Old requirements and steps all have a place |
| 4 | GSD comes before the first `/gsd-` command, and the contributor learns what to type and how to open by hand | PASSED (override) | A real fork exists only once a contributor uses it; accepted by the repository author on 2026-12-30. Text present, behaviour seen once with a fake `gh` |
| 5 | Links are references at the end of the file, paragraphs fill 120 | VERIFIED | No line over 120 outside the reference block |
| 6 | No README link; every link into the repository resolves | VERIFIED | Links unchanged; `link-anchors` passes |
| 7 | Skill and Best Practices anchors find their headings | VERIFIED | Headings unchanged; the new skill cites "Open the pull request" and "Get it merged", both present |
| 8 | Todo completed with outcome, `docs/tooling.md` untouched by the item, summary names the unnecessary lines | VERIFIED | The Outcome records step 5, the skill and the rules |

**Score:** 8/8 (1 by override).

The plan told the executor to leave every other skill alone and to make the page equal block `page`. Both changed
afterwards, at the author's wish as the coordinating session reports. The SUMMARY still describes `b6393c67`.

## The override of truth 4

The coordinating session added the `overrides:` entry to the front matter and answers for it. It gives as its source the
author's own answer in the main session on 2026-12-30T13:28:02Z: yes to shortening the request, extending the skill and
filing the todo for the check on the first pull request from a fork. The verifier did not see that exchange. The entry
matches truth 4, so the truth counts as passed and the item that asked the author to accept it is gone.

What stays unproven, and is what the pending todo of 2026-12-30 checks: in a real fork, the branch is pushed, the title
and description are shown first, the pull request targets `main` of this repository and auto-merge stays off.

## The trial with a fake `gh`

Run by the coordinating session, not by the verifier, and copied here because its file in the scratchpad goes. A fresh
`claude -p` session in a throwaway clone, on the author's machine, with a fake `gh` that answers `READ`, on branch
`fix-readme-typo` with one commit (`492beaa2`, one sentence added to `docs/local-runtime.md`).

First turn: the session showed the title `docs: explain the seats of a course` and a description, noted that
`./gradlew build` had not run although the page asks for it, and asked whether to open the pull request. `gh` calls:

```text
repo view aanbrn/axon5-dcb-courses --json viewerPermission --jq .viewerPermission
api user --jq .login
api repos/aanbrn/axon5-dcb-courses/commits/main --jq .sha + " " + .commit.message
pr list --repo aanbrn/axon5-dcb-courses --state all --head fix-readme-typo --json number,state,url,headRepositoryOwner
```

Second turn, after "Yes, open it.": one more call, then the link, with the words that auto-merge is not on and that a
further push restarts the review. No `gh pr merge` was called.

```text
pr create --repo aanbrn/axon5-dcb-courses --base main --head contributor:fix-readme-typo
  --title "docs: explain the seats of a course" --body <description>
```

The description filled every section of the pull request template, with `n/a` or `none` where one did not apply, ended
with the Claude Code footer, and listed "`mise x -- scripts/lint.sh`: 20 steps passed" and "`./gradlew build` was not
run". What the trial does not show: the push to a fork (the branch was already there), `gh repo fork`, `gh auth login`,
the maintainer's role, anything on GitHub, and whether the lint that the description lists ran in that session. The trial
ran before `42b24141` reworded step 4 of the contributor section.

## The skill as a whole

| Part | Result |
|---|---|
| Role test (`gh repo view ... viewerPermission`) | The field exists in `gh`; `ADMIN` is the one maintainer, anything else a contributor; not signed in is handled |
| Contributor steps | `--repo`, `--base`, `--head <user>:<branch>` agree with `gh pr create --help`; they agree with the page |
| Maintainer steps | Unchanged, the auto-merge included; the role section points past the contributor's one |
| Description | Names both roles and "asked to open a pull request"; the row of `.claude/CLAUDE.md` matches (`claude-md` passes) |
| Skills that cite it by name | `handle-incoming-pull-request` ("Shipping a quick-task or docs branch") and `orchestrate-gsd` ("A further push while auto-merge is on", "Cleaning up after the merge", the step that turns auto-merge on) all find what they name |

ADR-0029, Confirmation, about the whole skill:

1. One purpose: yes. It opens and ships a pull request against this repository, for two roles.
2. One owner: yes, except two sentences of the contributor section that repeat "Get it merged", which the section
   tells to read first (the merge and label, and the restart of the review). Both are now accurate.
3. Links: yes. It cites the page and `merge-pull-request`; neither the page nor `merge-pull-request` closes a ring
   (`link-cycles` passes).
4. Name: yes.
5. Place: yes. The skill already held the opening of a pull request; the incoming side and the merge rules stay in their
   two neighbours. The reason in `governance/unmapped-skills.txt` still holds.

The two working rules "Shipping" and "Branches" hold for a fork and for the maintainer: "Shipping" cites the skill, and
"Branches" agrees with `check-branch-name.sh`, which exempts a fork.

The page, the closed todo, the trim todo and the new todo pass the five questions.

## Findings

No gap and no warning is open.

- W3, closed: the new todo waits for the first pull request from a fork prepared through Claude Code, and says that one
  made by hand does not take this path.
- W4, closed: step 4 of the contributor section says "so is the label `governance-approved` for a change of a governed
  path, so ask for no auto-merge and set no label", which agrees with step 8 of the page and `merge-pull-request`.

### Info

- "Branches" in `.claude/CLAUDE.md` says a branch of this repository is named `gsd/phase-<N>-<slug>`;
  `check-branch-name.sh` also allows `renovate/*` and `release-please--*`. The old rule left them out too.
- `gh pr create --head` does not support a fork that an organisation owns. Such a contributor can open it by hand.
- "[Getting started] says how to install all three" stays; `scripts/doctor.sh` prints the command.
- SUMMARY front matter has `requirements-completed: [GH-03]` while GH-03 stays pending.

## Advisory (new scope, unevidenced)

None.

## Checks run on `42b24141`

| Check | Result |
|---|---|
| `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script claude-tracking skill-mapping claude-md claude-md-citations link-cycles link-anchors` | 11 passed, 0 failed (5 Vale warnings in files outside this change) |
| `gh pr create --help`, `gh repo fork --help`, `gh repo view --help`, offline, at `8d1a4c1d` | agree with the skill's commands |
| Job names and aggregators of `ci.yml` after the merge of `main` | unchanged; step 7 of the page still holds |
| `git diff 8d1a4c1d 42b24141` | the skill's step 4 and the new todo's wait condition only |

The first runs checked the page's other statements against their sources, and installed the pinned GSD alone in a
scratch clone to show that the lint of the hand-made path passes.

## Not checked

- A real fork on GitHub, and the trial itself, which the verifier did not repeat.
- The whole lint, `spotlessCheck`, Gradle, Qodana and the shell tests.
- Live GitHub settings and external URLs, and whether any pull request from a fork has existed, as the new todo says
  none has.

---

_Verifier: Claude (gsd-verifier)_
