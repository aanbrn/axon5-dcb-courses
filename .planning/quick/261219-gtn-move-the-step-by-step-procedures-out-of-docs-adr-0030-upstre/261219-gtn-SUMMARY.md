---
phase: quick-261219-gtn
plan: 01
subsystem: docs
tags: [adr, skills, upstream, documentation-boundary]
requires:
  - phase: quick-261219-gtk
    provides: the independent-reviews skill and the Local CodeRabbit review section of upstream-contribution
provides:
  - ADR-0030 with the decisions and their reasons only
  - the steps of ADR-0030 in the upstream-contribution and independent-reviews skills, each once
affects: [docs/adr, .claude/skills, docs/tooling.md]
actuals:
  tokens: 13500
  tasks: 3
  commits: 2
plan_head_before: eab857c8eeb0cc027ef4c156197b609927a4f660
plan_head_after: 23a02f318f1f7eb49c27ca1d5d08e4f8b5aec634
tech-stack:
  added: []
  patterns: [an ADR holds the decision, a skill holds the procedure (ADR-0048)]
key-files:
  created: []
  modified:
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
    - .claude/skills/upstream-contribution/SKILL.md
    - .claude/skills/independent-reviews/SKILL.md
    - docs/tooling.md
key-decisions:
  - "No decision of ADR-0030 changed; the move map accounts for every bullet"
  - "The review steps sit where 261219-gtk left their procedure: the fresh-agent and issue-draft brief in independent-reviews, the CodeRabbit steps in the Local CodeRabbit review section of upstream-contribution"
requirements-completed: []
duration: 40min
completed: 2026-12-19
status: complete
---

# Phase quick-261219-gtn Plan 01: Move the step-by-step procedures out of ADR-0030 Summary

**ADR-0030 keeps its 19 decision bullets with their dated reasons and one Pull requests paragraph, while the seven pull request steps, the search steps, the issue-draft brief, the triage table and the other steps live once in the upstream-contribution and independent-reviews skills.**

## Performance

- **Tasks:** 3 (Task 3 is this SUMMARY and the gates)
- **Files modified:** 4 (ADR-0030, two skills, the tooling page)

## Accomplishments

- ADR-0030 has the date 2026-12-19, one update note naming quick task 261219-gtn and one paragraph for people that names
  the upstream-contribution skill in plain words and says the author starts the work with a GSD quick task.
- The upstream-contribution skill has a section "Pull request steps" with the seven labelled steps, search steps in
  "Before drafting", the end-to-end check in "Writing the text", the triage table, the finding disposition, the mark of
  a widening, the re-request of a review and the answer content with its log.
- The independent-reviews skill holds what the fresh agent gets and the brief of the fact pass on an upstream issue
  draft, which its Codex request refers to.
- No skill description changed, so the generated Project Skills table of `.claude/CLAUDE.md` is untouched.

## Task Commits

1. **Task 1 (tracer): pull request steps, date, note, line for people** - `e6980283` (docs)
2. **Task 2: remaining steps, copies removed, references repointed** - `23a02f31` (docs)
3. **Task 3: this SUMMARY and the gates** - no commit (the orchestrator commits planning artifacts)

The tracer gate had an automated-only `<verify>`; its lines and the gates were run before Task 2 and passed.

## Move map

Base: ADR-0030 at `eab857c8`. "Skill" is upstream-contribution unless the row says independent-reviews. A part
paragraph without a label is listed after the bullets.

| Part, bullet                              | Kind                 | Stayed in ADR-0030                                                                     | Went to the skill                                                                                                    | Task |
| ----------------------------------------- | -------------------- | -------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------- | ---- |
| The approval gate: Approval               | decision             | whole                                                                                  | nothing                                                                                                              | none |
| The approval gate: Self-contained         | decision             | whole                                                                                  | nothing                                                                                                              | none |
| The approval gate: Verified               | decision             | whole                                                                                  | nothing                                                                                                              | none |
| The approval gate: Disclosure             | decision             | whole                                                                                  | nothing                                                                                                              | none |
| Search first: Scope                       | decision and steps   | the search comes before every text, pull request and code of a fix                     | "Before drafting": where it runs, pull requests in every state, same-code pull requests                              | 2    |
| Search first: Again before each text      | decision and steps   | the repeat right before each text goes to the author                                   | "Before drafting": competing pull requests included, even with an earlier search                                     | 2    |
| Search first: Record                      | copy                 | a citation of Prior reports as ADR-0013 defines it                                     | "Before drafting": a pointer to ADR-0013 (Lifecycle)                                                                 | 2    |
| Search first: An existing report          | decision and steps   | join, never duplicate; the link counts for `reported` (ADR-0013)                       | "Before drafting": a comment on the issue or on the existing draft pull request                                      | 2    |
| Plain issue texts                         | decision and steps   | the user-report form and the Why of #5379 and UP-0031                                  | "Writing the text": the end-to-end check, the entry point, the reasons (#5379 narrower scenario, `--auto` on #7040)  | 2    |
| The Discourse forum                       | decision             | whole                                                                                  | nothing                                                                                                              | none |
| Answers to maintainer responses           | decision and steps   | when to answer, the acknowledgment, no obvious posts, the Why                          | "After publication": what the answer says, the log of the response and each answer                                   | 2    |
| Answer to an approach suggestion          | decision             | whole, without its pointer to "the steps below"                                        | nothing                                                                                                              | 1    |
| Re-requested review                       | steps                | nothing                                                                                | "Approval and publication": the re-request in the publication plan, with the reason (#7075, UP-0024)                 | 1    |
| Fresh agent                               | decision and steps   | an independent fresh agent, seeing no earlier conclusions, read-only, before the author | independent-reviews "Fact pass": what it gets (text or diff, and the issue) and that it verifies with probes         | 2    |
| Codex second opinion                      | decision and steps   | every text and patch, another model family, read-only, in addition, before the author  | order among the steps: "Pull request steps", step 5 (Task 1); the command stays in independent-reviews (Task 2)     | 1, 2 |
| Local CodeRabbit review                   | decision and steps   | condition, in addition, under the upstream configuration, again after fixes, the Why   | order: step 5 (Task 1); place and base were already in "Local CodeRabbit review" (Task 2)                            | 1, 2 |
| The CodeRabbit CLI and its version        | decision and copy    | CLI alone, opt-in pin, login, no update, version check before each review, the Why    | the command-level comparison was already in "Local CodeRabbit review"; the logged version is cited to the template   | 2    |
| Local CodeRabbit findings                 | decision and steps   | every finding public, none declined by the agent, fix or show the author, the Why      | "Local CodeRabbit review": fold a fix into its commit, answer kept code, a triage entry is no disposition            | 2    |
| Review brief for an issue draft           | steps                | nothing                                                                                | independent-reviews "Fact pass": the whole brief with its reason (UP-0031, 2026-12-11), citing ADR-0044              | 2    |
| Pull request steps: Fork                  | steps                | in the decision paragraph under Pull requests                                          | "Pull request steps" 1                                                                                               | 1    |
| Pull request steps: Search first          | steps                | nothing                                                                                | "Pull request steps" 2, with the search of "Before drafting"                                                         | 1    |
| Pull request steps: Code style            | steps                | the decision that the upstream style judges                                            | "Pull request steps" 3                                                                                               | 1    |
| Pull request steps: Inspection            | decision and steps   | the upstream IntelliJ profile and the Why (qodana.recommended, planted function)       | "Pull request steps" 4: options, worktree, probe, fixtures that only reflection reads                                | 1    |
| Pull request steps: Review rounds         | steps                | the rounds and a last review, in the decision paragraph                                | "Pull request steps" 5                                                                                               | 1    |
| Pull request steps: Final review          | steps                | in the decision paragraph                                                              | "Pull request steps" 6                                                                                               | 1    |
| Pull request steps: Publication           | steps                | published only after the approved final diff and text, the disclosure                  | "Pull request steps" 7                                                                                               | 1    |
| The section Contract                      | decision             | whole                                                                                  | nothing                                                                                                              | none |
| Scope of a fix                            | decision             | whole                                                                                  | nothing                                                                                                              | none |
| Shared code first                         | steps                | nothing                                                                                | "Pull request steps" 2, with the reason (UP-0023, UP-0028)                                                           | 1    |
| Stop and ask about scope                  | decision             | whole                                                                                  | nothing                                                                                                              | none |
| Triage against the contract               | decision and steps   | triage first, inside is a defect, outside is documentation, the Why                    | "Verification": the findings table with the column, the check of what the code does with an input                    | 2    |
| Widening the contract                     | decision and steps   | a separate author decision, never in a recommended bundle, the Why                     | "Approval and publication": the item listed on its own with the mark                                                 | 2    |
| Behaves as core                           | decision             | whole                                                                                  | nothing                                                                                                              | none |

Sentences moved from a part paragraph without a label:

| Paragraph                                | Went to the skill                                                                      | Task |
| ---------------------------------------- | -------------------------------------------------------------------------------------- | ---- |
| Pull request steps intro                 | one decision paragraph and the Why stay under Pull requests; the steps leave (Task 1)   | 1    |
| Search first (four bullets)              | one decision paragraph; the Why paragraph is unchanged                                  | 2    |
| Decision Outcome, list of the six parts  | the fifth part is named "pull requests"; one paragraph for people follows               | 1    |

## References

Every tracked file outside the records and the planning history that names ADR-0030 at the end of the work:

| File                                                  | Disposition                                                                                         |
| ----------------------------------------------------- | --------------------------------------------------------------------------------------------------- |
| `.claude/CLAUDE.md`                                   | unchanged: the generated skill table cites ADR-0030 in a description that did not change            |
| `.claude/skills/upstream-contribution/SKILL.md`       | changed: the steps now live here, and its pointers name existing parts and bullets                  |
| `.claude/skills/independent-reviews/SKILL.md`         | repointed (outside the plan's files, named here): the brief is its own text now, see Deviations     |
| `.github/SECURITY.md`                                 | unchanged: cites the publication decision, which stays                                              |
| `.planning/PROJECT.md`                                | unchanged: a Key Decisions row citing the decision                                                  |
| `.planning/STATE.md`                                  | unchanged: history, and read only for this item                                                     |
| `docs/adr/0004-gsd-configuration.md`                  | unchanged: cites the approval of what goes to OpenAI, a decision that stays                         |
| `docs/adr/0013-upstream-records-and-workaround-markers.md` | unchanged: points at the publication decision                                                  |
| `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md` | unchanged: names the skill and its base                                         |
| `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md` | unchanged: a statement of history                                                         |
| `docs/adr/0048-documentation-for-people-and-skills-for-agents.md` | unchanged: the Bad consequence naming ADR-0030 is a statement of the time of that decision; the batch close decides on it |
| `docs/templates/upstream-issue.md`                    | unchanged: cites how the draft reads, a decision that stays                                         |
| `docs/templates/upstream-record.md`                   | unchanged: cites the publication, the Contract and the Local CodeRabbit review decisions            |
| `docs/tooling.md`                                     | repointed: the sentence that placed the issue-draft brief in ADR-0030 now names the skill for independent reviews in plain words; the citations of kept decisions are unchanged |
| `mise.upstream.toml`                                  | unchanged: cites the CodeRabbit decision                                                            |
| `renovate.json5`                                      | unchanged: cites the CodeRabbit decision                                                            |

## Duplications removed

- The ADR's restatement of what Prior reports holds ("where and with which queries it ran, on which day and what it
  found"): ADR-0013 (Lifecycle) owns it, and the ADR and the skill cite it.
- The ADR's sentence that the record logs the CLI version before each run: `docs/templates/upstream-record.md` owns the
  fields of a run entry, and the skill cites it.
- The skill's "Start here" bullet that listed the pull request steps as a part of ADR-0030, and its Verification pointer
  to "step 4 of its pull request steps": the steps are in the skill now.
- The skill's pointer to the bullet Local CodeRabbit findings is merged into the disposition bullet of "Local CodeRabbit
  review"; the re-request of a review appears once, in "Approval and publication", and step 7 points to it.
- independent-reviews no longer says that ADR-0030 holds the brief; it holds the brief itself, and upstream-contribution
  points to it.

## ADR-0029 review

Each answer starts with the purpose in one sentence. No verdict on whether any text is clear: the author alone
confirms that (ADR-0044).

- **ADR-0030**: it decides how an upstream text or patch is searched for, reviewed, approved and published.
  1. Yes: one reason to change, the publication decision. 2. Yes: a `git grep` of a distinctive phrase of each moved step
  (`Inside contract?`, `--diff-start`, `CHANGES_REQUESTED`, `axon_code_style`, `verifies its findings with probes`) finds
  it in a skill only, and of each kept decision (`min_first_post_typing_time`, `qodana.recommended`, `Resolves #N`) in
  ADR-0030 only. 3. Yes: its links name ADR-0013 for what it owns, and none points to a skill (plain words only).
- **upstream-contribution skill**: it holds the steps that carry out ADR-0030.
  1. Yes. 2. Yes: it cites ADR-0030, ADR-0013, ADR-0044 and the record template for the rules they own, and the one
  `widens the contract` mark is also a template field name, not a copy of a rule. 3. Yes: it links the tooling page and the
  templates, and none of them links it back (`link-cycles` passes).
- **independent-reviews skill**: it holds the commands and briefs of the independent reviews.
  1. Yes. 2. Yes. 3. Yes, after one fix inside this item: a first version named the upstream-contribution skill in a code
  span and closed a cycle between the two skills, so it now says "the skill for upstream contributions" in plain words.
- **docs/tooling.md**: reference page of the tools. 1. Yes. 2. Yes: the one repointed sentence names the skill in plain
  words and holds no step. 3. Yes: it links no skill.

No finding outside this item.

## Deviations from Plan

**1. [Plan adaptation, batch] Review steps placed in independent-reviews**
- **Found during:** Task 2 (261219-gtk had created independent-reviews before this item ran)
- **Issue:** the plan put the review steps (what the fresh agent gets, the issue-draft brief) in a new "Reviews" section
  of upstream-contribution. After 261219-gtk the fresh-agent and Codex steps live in independent-reviews, and the
  CodeRabbit run in the section "Local CodeRabbit review".
- **Fix:** each step went where its procedure now lives (the brief and what the fresh agent gets in independent-reviews,
  the disposition of a CodeRabbit finding in "Local CodeRabbit review"), and independent-reviews' two pointers that said
  ADR-0030 holds the brief now point to its own text. The plan's `evidence chain` gate for the skill therefore holds in
  independent-reviews (1 hit), not in upstream-contribution (0 hits).
- **Files modified:** `.claude/skills/independent-reviews/SKILL.md`
- **Commit:** `23a02f31`

**2. [Rule 3 - Blocking] A link cycle between the two skills**
- **Found during:** Task 2 (`link-cycles` step)
- **Issue:** independent-reviews named upstream-contribution in a code span, which closed a ring with the existing
  references from upstream-contribution.
- **Fix:** plain words ("the skill for upstream contributions"), as ADR-0048 asks for a pointer back.
- **Commit:** `23a02f31` (fixed before it)

**Total deviations:** 2 (1 plan adaptation, 1 blocking fix). **Impact:** none on the decisions; the steps have one home each.

## Notes for the orchestrator

- The shared todo "Move agent procedures from the docs into skills" stays pending for the batch close; this item's
  part of it (ADR-0030) is done.
- STATE.md quick-task row: "Move the step-by-step procedures out of ADR-0030 into the skills", 2026-12-19, commits
  `e6980283` and `23a02f31`.
- No governed path changed: no label, no merge prompt. The files are docs, skills and an ADR.
- For the author's approval at the end: the move map above (no decision changed); the unchanged skill descriptions
  (so the generated table of `.claude/CLAUDE.md` is untouched); the paragraph for people in ADR-0030; the placement of
  the issue-draft brief in independent-reviews.
- What 261219-gtk left: independent-reviews (fact pass, Codex, reader pass), a "Local CodeRabbit review" section in
  upstream-contribution, and a trimmed tooling page. This item merged into those and kept their text.
- The Bad consequence of ADR-0048 that says ADR-0030 still holds procedures stays as it is, for the batch close.
- No finding outside this item.

## Verification

All commands ran in the worktree from its root; "on `23a02f31`" is the last commit of the item.

- `mise x -- ./gradlew spotlessApply --console=plain`: BUILD SUCCESSFUL, before each commit.
- `mise x -- ./gradlew checkAdrs --console=plain`: BUILD SUCCESSFUL, report `build/reports/governance/adrs.txt` has 0
  lines, on `23a02f31`.
- `mise x -- ./gradlew spotlessCheck checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  BUILD SUCCESSFUL, on `23a02f31`.
- `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script claude-md link-cycles`: 7 steps, 7 passed, on
  `23a02f31` (after the cycle fix).
- Token and guard gates of Tasks 1 to 3 (steps gone from the ADR, present in the skill, 19 decision labels once each,
  pointers resolve, descriptions unchanged, templates and `.github/SECURITY.md` unchanged, no brief placed in ADR-0030):
  all at their expected values on `23a02f31`, except the one noted in Deviations.
- `mise x -- scripts/lint.sh`: `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`, exit 0, on
  `23a02f31` with a clean tracked tree (link-cycles included).

## Self-Check: PASSED

Commits `e6980283` and `23a02f31` are ancestors of HEAD; the four modified files exist.
