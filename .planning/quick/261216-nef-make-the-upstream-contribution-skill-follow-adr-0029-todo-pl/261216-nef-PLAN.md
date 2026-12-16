---
phase: quick-261216-nef
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/upstream-contribution/SKILL.md
  - .claude/CLAUDE.md
  - .planning/todos/completed/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md
  - .planning/quick/261216-nef-make-the-upstream-contribution-skill-follow-adr-0029-todo-pl/261216-nef-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md
autonomous: true

estimate:
  tokens: 30000
  raw_tokens: 60000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "The skill names its current owners in Start here: ADR-0030 (with its path in a code span) for the upstream process in its six parts, ADR-0044 by plain-text ID for the rules on every text people read (findings judged by their meaning, clarity confirmed by the author alone), and ADR-0013 for the upstream records; the description and the introduction say the skill works on top of ADR-0030"
    - "Every rule of the skill that ADR-0030 or ADR-0044 states is replaced by a citation at the lifecycle step where it applies (the search, the plain issue text, the fact pass and the reader pass with the brief of an upstream issue draft, self-containment and verification, the section Contract, behaving as core, the scope of a fix, pull request step 4, local CodeRabbit findings, triage against the contract, widening the contract, the Discourse forum, answers to maintainers); the skill holds no dated locator of the old ADR and cites ADR-0013 on one line only"
    - "Every working detail the skill owns stays word for word with its reason: the pacing of the GitHub search API, an intentional-looking defect asked first as a question, the CLA or DCO step, the forum topic shape, the exact footer and the ban on the Claude Code line upstream, the @login mention, the rough budget, the Contract written from the brief and kept current, the documented limitation, asking before adding behaviour, table-driven tests, the parts and first paragraph of a pull request body with the detail tree, the plain reproduction, the throwaway resource, the endgame stopping rule, the approval message checklist, joined paragraphs before gh, the forum post check, drafts first in a status report and short watches"
    - "The Project Skills row of .claude/CLAUDE.md carries the new description because generate-claude-md wrote it; no other line of .claude/CLAUDE.md changed, and the claude-md lint step passes"
    - "ADR-0044 appears as a plain-text ID only, with no path and no Markdown link, so the link checks pass in this worktree before sibling 261216-ned merges; link-cycles finds no cycle; the skill stays Prettier-clean with no body line over 120 columns and keeps its seven section headings"
    - "The todo is in .planning/todos/completed/ with one Outcome note naming ADR-0030, ADR-0044, ADR-0013 and the SUMMARY, with ADR-0030 and .claude/CLAUDE.md added to its files list and no existing line changed, and it is gone from .planning/todos/pending/"
    - "The SUMMARY holds the citation inventory (every citation of the base skill with its new form and owner, and the citations of the skill elsewhere), the removed copies with their owners, the kept working details, the three answers of the ADR-0029 review question, the notes for the orchestrator and the Verification list; spotlessCheck and the full scripts/lint.sh pass on the committed tree"
  artifacts:
    - path: ".claude/skills/upstream-contribution/SKILL.md"
      provides: "The working details of every upstream text or patch, on top of ADR-0030, with citations of ADR-0030, ADR-0044 and ADR-0013 instead of copies"
      contains: "- ADR-0030 (`docs/adr/0030-upstream-publication-after-reviews-and-approval.md`) is the rule:"
    - path: ".claude/CLAUDE.md"
      provides: "The regenerated Project Skills row of the skill"
      contains: "| upstream-contribution | Working details for every text or patch that leaves this repository for an upstream project, on top of ADR-0030."
    - path: ".planning/todos/completed/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md"
      provides: "The closed todo with its Outcome note"
      contains: "## Outcome"
    - path: ".planning/quick/261216-nef-make-the-upstream-contribution-skill-follow-adr-0029-todo-pl/261216-nef-SUMMARY.md"
      provides: "The citation inventory, the removed copies, the kept details, the ADR-0029 answers, the notes and the Verification list"
      contains: "## Citations in the skill"
  key_links:
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      via: "the code-span path in the second bullet of Start here and the plain-text citations of ADR-0030 with part and bullet names at each lifecycle step"
    - from: ".claude/CLAUDE.md"
      to: ".claude/skills/upstream-contribution/SKILL.md"
      via: "generate-claude-md copies the front-matter description into the Project Skills table between the GSD markers (ADR-0028)"
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: ".claude/skills/writing-for-readers/SKILL.md"
      via: "the skill-name code spans of Start here (the pattern, the check and the reader pass) and of the pull request body bullet (the detail tree)"
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: "docs/tooling.md"
      via: "Start here names sections Reviews and Upstream pull request review for the commands; the approval message bullet names section Reviews"
---

<objective>
Make the skill `.claude/skills/upstream-contribution/SKILL.md` follow ADR-0029 (todo
`.planning/todos/pending/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md`). Rule 2 (one owner, no
copy): the skill says it never repeats the documents it points to, but it restates about a dozen rules that ADR-0030 now
owns (batch 1 moved the section Publication of ADR-0013 there) and the two rules on every text people read that sibling
261216-ned moves into ADR-0044, and it cites them as dated locators of ADR-0013 that no longer hold the rules. Replace
each restated rule with a citation of its current owner at the lifecycle step where it applies: ADR-0030 for the
upstream process, ADR-0044 by plain-text ID for findings judged by their meaning and clarity confirmed by the author
alone, ADR-0013 for the records. Keep every working detail the skill owns, word for word, with its reason. Repoint the
description, so the Project Skills row of `.claude/CLAUDE.md` is regenerated. Close the todo with an Outcome note and
answer the review question of ADR-0029.

Purpose: a reader who asks where an upstream rule is written gets one answer (ADR-0029 rule 2), and the skill keeps
only what no other artifact holds, so a change of ADR-0030 cannot leave a stale copy in the skill.

Output: the edited skill, the regenerated `.claude/CLAUDE.md` row, the todo in `completed/` with its Outcome note, and
the SUMMARY with the citation inventory, the removed copies, the kept details, the ADR-0029 answers, the notes for the
orchestrator and the Verification list.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/adr/0030-upstream-publication-after-reviews-and-approval.md
@.claude/skills/upstream-contribution/SKILL.md
@.planning/todos/pending/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md
@.planning/quick/261215-vhm-keep-only-the-skill-s-own-rules-in-writi/261215-vhm-SUMMARY.md

Facts gathered at planning time (HEAD 650839f6, 2026-12-16; line numbers are those of the skill at that commit, which the
plan commit does not change):

- Governed paths: none of this plan's files is governed (`governance/governed-paths.txt` lists only
  `.claude/settings.json` under `.claude/`). The skill and the todo are edited with the Edit tool. The managed sections
  of `.claude/CLAUDE.md` are never edited by hand; the deny hook of ADR-0028 refuses that, and only `generate-claude-md`
  writes them.
- The owners. ADR-0030 (`docs/adr/0030-upstream-publication-after-reviews-and-approval.md`) has six parts: The approval
  gate (bullets Approval, Self-contained, Verified, Disclosure), Search first, Texts for maintainers (Plain issue texts,
  The Discourse forum, Answers to maintainer responses, Answer to an approach suggestion, Re-requested review), Reviews
  (Fresh agent, Codex second opinion, Local CodeRabbit review, The CodeRabbit CLI and its version, Local CodeRabbit
  findings, and today the two bullets that 261216-ned moves), Pull request steps 1 to 7 (step 4 Inspection) and The
  contract of a fix (The section Contract, Scope of a fix, Shared code first, Stop and ask about scope, Triage against
  the contract, Widening the contract, Behaves as core). Sibling 261216-ned moves the bullets Findings judged by their
  meaning and Clarity confirmed by the author alone into ADR-0044, keeps both bold labels there, and leaves in ADR-0030
  part Reviews a bullet on what the brief of a fact pass on an upstream issue draft asks. So this plan cites the brief as
  "ADR-0030 (part Reviews)" without a bullet name, and ADR-0044 by plain-text ID only, because the file does not exist
  in this worktree and a path or link to it would fail the link checks (batch fact). ADR-0031 owns the
  dependency-update advisory, which the skill does not state, so it gets no citation. ADR-0013 keeps the records and
  workaround markers.
- The citations of the base skill: 19 lines cite ADR-0013 (3, 9, 16, 24, 38, 47, 53, 62, 72, 75, 82, 86, 93, 111, 124,
  126, 131, 132, 146) and line 103 cites a dated locator without the ID; 16 lines carry a dated locator.
- Line map with verdicts (copy = a rule that ADR-0030 or ADR-0044 states, kept = a working detail no other artifact
  holds, so it stays word for word):
  - 3, 9: the description and the introduction say "on top of" ADR-0013. Repoint to ADR-0030 (Task 1).
  - 14-15 (`writing-for-readers` first), 18-19 (tooling commands, the two templates), 20 (never repeats): kept (D-L).
  - 16-17: ADR-0013 with its file path as "the rule", steps 1 to 7 and every dated change. Replaced (Task 1).
  - 24-27: search first and joining an existing report: copy of ADR-0030 part Search first. The API pacing with its
    reason (plan 02-16): kept.
  - 28-30 (an intentional-looking defect goes first as a question, UP-0018) and 31-33 (CLA or DCO): kept.
  - 37-39: plain issue text: copy of ADR-0030 Plain issue texts; its closing sentence test is owned by question 3 of
    the check of `writing-for-readers` (D-F).
  - 40-42: forum topic shape (topic 6865 of UP-0032): kept; quick task 261215-vhm moved it here because no document
    stated it.
  - 43-50: the brief of a fact pass on an upstream issue draft and the rule that judges findings by meaning, with the
    UP-0031 and UP-0032 reasons: copies of ADR-0030 part Reviews and of ADR-0044 (D-A, D-E).
  - 51-53: the reader pass as a separate run, findings without a verdict, the author alone confirms clarity: copies of
    ADR-0044 (after 261216-ned) and of the commands paragraph of `docs/tooling.md` "Reviews".
  - 54: self-contained text: copy of ADR-0030 The approval gate, bullet Self-contained (D-C).
  - 55-58: the exact footer, only AI line, shown in the approved draft, no Claude Code line upstream (#5338, #5359):
    kept; ADR-0030 bullet Disclosure only requires a disclosure "in the form that the already published texts use" (D-D).
  - 59-61: intentional `@login` mention at draft stage: kept.
  - 62: verified statements and no answer that states the obvious: copies of ADR-0030 bullets Verified and Answers to
    maintainer responses.
  - 66-67 (the measure of a pull request), 69-70 (budget as rough guidance): kept.
  - 71-73: the section Contract: its existence and timing are ADR-0030 The section Contract; written from the brief,
    the record template shape, kept current, and the documented limitation: kept.
  - 74-78: checking a behaviour of core for intent, with the UP-0004 reason: copy of ADR-0030 Behaves as core.
  - 79 (ask before adding behaviour) and 80 (table-driven tests): kept.
  - 81-85: the body parts, the first paragraph, the detail tree, UP-0035: kept; the clause on meaning with its
    citation on line 82 is a copy of the writing rule of `writing-for-readers` (point 5) and of ADR-0044 (D-G).
  - 86: scope of a fix: citation repointed to ADR-0030 Scope of a fix. 88-89 (UP-0004 resolver reason): kept.
  - 93-95: Qodana with the upstream profile and a probe: copy of ADR-0030 step 4.
  - 96-99 (plain reproduction, UP-0002) and 100-102 (throwaway resource, plan 02-26): kept.
  - 103-106: local CodeRabbit findings: copy of ADR-0030 Local CodeRabbit findings.
  - 107-109: checking a finding before calling it out of scope, and triage entries: copies of ADR-0030 Triage against
    the contract and Local CodeRabbit findings.
  - 110-114: the findings table and the boundary: copy of ADR-0030 Triage against the contract.
  - 115-117 (endgame stopping rule, UP-0004): kept.
  - 121-124: the approval message checklist: kept, because no other artifact lists what the message carries; its
    dated citation goes, and it absorbs the widening item as a citation (D-H).
  - 125-127: an item that widens the contract: copy of ADR-0030 Widening the contract (D-H).
  - 128-130 (join hand-wrapped paragraphs before `gh`, #5372): kept.
  - 131: Discourse: citation repointed to ADR-0030 The Discourse forum.
  - 132-133: answer to an approach suggestion: copy of ADR-0030; folded into the pointer of line 146 (D-I).
  - 137-140 (forum post check), 141-143 (drafts first, `gh pr ready`), 144-145 (short watches): kept.
  - 146: answers to maintainer responses: copy of ADR-0030 Answers to maintainer responses (D-I).
- Copies of the kept details elsewhere (ADR-0029 question 2, reverse direction): `git grep -F` of their distinctive
  phrases outside the skill, the planning history (`.planning/quick`, `.planning/quick-batches`, `.planning/phases`,
  `.planning/todos`, `.planning/debug`) and `docs/upstream/` finds only `.claude/skills/writing-for-readers/SKILL.md:32`
  (forum topic 6865 as an example of a text that works, kept as a reason by 261215-vhm) and
  `.planning/notes/explain-from-simple-to-complex.md:32` (a record).
- Links (ADR-0029 question 3): the skill uses `writing-for-readers` (pattern, check, reader pass, detail tree),
  `docs/tooling.md` (commands), the two templates (shapes) and ADR-0030 (a record). None of `docs/tooling.md`,
  `docs/templates/` or `writing-for-readers` names this skill, so no link points back. `mise x -- scripts/lint.sh
  claude-md link-cycles` passes at HEAD ("7 sections equal what generate-claude-md writes (GSD 1.24.0)"; "117
  dependencies from 194 links between 72 artifacts, no cycle").
- Citations of the skill outside the planning history (`git grep -n -F upstream-contribution`): `.claude/CLAUDE.md:443`
  (the generated row, regenerated here), `.gitignore:23-27`, `scripts/doctor.sh:934`, `:945`, `:952` and
  `scripts/test-doctor.sh:1379` (the tracked-path allow-list, unchanged by this plan), `.planning/REQUIREMENTS.md:213`,
  `.planning/RETROSPECTIVE.md:132`, `.planning/STATE.md:163`, `:382`, `:415`, `.planning/knowledge-reconciliation.md:12`,
  ADR-0029:18, ADR-0043:28, :35, :60-61 (line 61 says the skill works "on top of ADR-0013"; sibling 261216-nel lists
  ADR-0043 in its files and owns that repoint), :120, :124, and `docs/upstream/0035-detekt-plugin-default-language-version.md:550`,
  `:605`, `:701` (a record).
- The description reaches `.claude/CLAUDE.md` only through `generate-claude-md` (ADR-0028). The `claude-md` lint step
  fails when a managed section differs from a regeneration. A worktree has no GSD installation; the step then uses the
  one of the main checkout, and so does the regeneration below. A dry run on a scratch clone at 650839f6 with the
  planned skill text: the regeneration printed `"action": "updated"` with no fallback section and changed exactly one
  line of `.claude/CLAUDE.md` (the upstream-contribution row); `git status --short` showed only the two files.
- Sibling interplay: 261216-nei edits the hand-written part of `.claude/CLAUDE.md`, far from the row; 261216-neg keeps
  the description of its skill; 261216-ned edits ADR-0030 (the target of the code-span path) and the writing skill;
  261216-nee and 261216-neh own the copies of ADR-0030 rules in `docs/tooling.md` and the two upstream templates;
  261216-nel owns ADR-0043:61.
- Formatting: Spotless excludes `.claude` and `.planning`, and vale does not lint them. The skill at HEAD is Prettier
  clean (Prettier 3.10.2, the catalog pin, run on standard input, never with `--write`) and has no body line over 120
  columns (only the front-matter description is longer). The lint steps that read the skill are typos, editorconfig,
  latin-script, claude-md, link-cycles, reuse and eol.
- Every gate below was dry-run in zsh and in bash on that scratch clone with the planned edits: each passes on the
  edited tree, fails at HEAD, and the guard mutations named in its comments turn it red. The full `scripts/lint.sh` passed
  there (14 steps) together with `spotlessCheck`.

Decisions taken at planning (Claude's discretion, each with its reason):

- D-A. ADR-0030 (part Reviews) is the one owner of the review brief of an upstream issue draft, the choice the todo
  asked for among its five holders: batch 1 moved it there, and 261216-ned keeps it there. The other holders
  (`docs/tooling.md`, `docs/templates/upstream-issue.md`) belong to siblings 261216-nee and 261216-neh.
- D-B. ADR-0044 is cited by plain-text ID only, and its two rules are named by the bold labels that 261216-ned keeps.
- D-C. The self-contained text rule becomes a citation. The todo (2026-12-14) listed it among the skill's own details,
  but 261216-ano merged it from ADR-0013 into the bullet Self-contained of the approval gate of ADR-0030, so the skill
  would copy it. The same holds for the verified statements and the obvious answers of line 62.
- D-D. The footer stays, tied to the bullet Disclosure of ADR-0030: the exact text, the only-AI-line rule and its reason
  are the skill's working detail.
- D-E. A reason follows its rule: a rule that becomes a citation leaves its reason to the owner, which carries it
  (UP-0031, UP-0032, the boxed getter of UP-0004, option b of F-05, run 18). Kept rules keep their reasons.
- D-F. The sentence test of lines 38-39 goes: it restates the plain issue text as a question, and the check before a
  draft in `writing-for-readers` (question 3) owns the sentence test.
- D-G. The meaning clause of the pull request body bullet goes; the parts, the first paragraph and the detail tree stay.
- D-H. The approval message bullet keeps its checklist and names the widening item with a citation of ADR-0030; the
  separate widening bullet goes.
- D-I. Answers to maintainer responses and to an approach suggestion become one pointer in After publication.
- D-J. Pointers cite a part of ADR-0030, and a bullet name where the bullet is outside the two that 261216-ned moves.
- D-K. The description changes only its ID, so `generate-claude-md` must rewrite the Project Skills row;
  `.claude/CLAUDE.md` is in `files_modified` for that one row.
- D-L. The first bullet of Start here stays: it uses the pattern, the check and the reader pass of `writing-for-readers`
  as the layer this skill builds on, which is a use and not a routing line (ADR-0029, choosing the direction of a link),
  and `writing-for-readers` does not link back.
- D-M. The seven section headings stay, so the lifecycle order (ADR-0029 rule 1) is unchanged.
- D-N. The todo is closed with `git mv` and a plain `git commit`, not `gsd-tools query commit`, which can drop the
  deletion (UP-0033); ADR-0030 and `.claude/CLAUDE.md` are added to its `files:` list.
</context>

<planner_contributions>
- API Coverage Decision Checkpoint (`workflow.api_coverage_gate: true`): `api-coverage.cjs --json` over the item text
  on standard input returned `detected: false` (exit 1, no signal). The item integrates no external API, so no coverage
  matrix is written.
- Assumption-Delta Architecture Checkpoint (`workflow.assumption_delta: true`, advisory): a quick-batch item has no
  ROADMAP phase; `assumption-delta.cjs --json` over the item text returned `detected: false` (exit 1). The decision
  below is no-change.
- Schema Push Detection Gate (`workflow.schema_push_detection: true`): no schema file is in scope (one skill, one
  generated row, one todo and a SUMMARY), so no push task is injected.
- Security (`workflow.security_enforcement: true`, ASVS level 1, block on high): the `<threat_model>` block below; no
  threat is rated high, so none blocks.
</planner_contributions>

<assumption_delta_decision>
- Primary noun: the owner of a rule (one artifact per rule, ADR-0029), unchanged.
- Decision: no-change. Restated rules become citations of owners that already exist (ADR-0030, ADR-0013) or that the
  sibling 261216-ned creates (ADR-0044); no identity model, key or abstraction gains a second case.
</assumption_delta_decision>

<tasks>

<!-- plan-criteria-allow: R4 - every git call in the gates runs inside a command substitution whose result is checked with && or compared by test before use; the pipes that the rule sees after it belong to later commands of the same one-line gate -->

<task type="tracer">
  <name>Task 1: Name ADR-0030 as the skill's base end to end: description, introduction, Start here, and the regenerated Project Skills row</name>
  <files>.claude/skills/upstream-contribution/SKILL.md, .claude/CLAUDE.md</files>
  <read_first>
    - .claude/skills/upstream-contribution/SKILL.md lines 1-21
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md lines 52-75
    - .claude/CLAUDE.md lines 431-446
    - scripts/lint.sh lines 351-365 and 459-500 (how the claude-md step finds and isolates the generator)
  </read_first>
  <action>
One owner goes the whole way first, from the skill's front matter through the generator into `.claude/CLAUDE.md` and
the lint steps that read both, before Task 2 changes the body. Change only the three places below in the skill. Use the
Edit tool for the skill (it is not governed). Start every commit subject of this item with `docs(261216-nef):` (or
`fix(261216-nef):` for a fix), because the gates find the starting commit by that prefix.

1. Front matter, `description` (line 3): replace "on top of ADR-0013." with "on top of ADR-0030." and change no other
   character of the line (D-K).
2. Introduction (lines 8-10): in "on top of the rules of ADR-0013." replace the ID with ADR-0030.
3. Start here, second bullet (lines 16-17): replace the whole bullet with this text, wrapped at 120 columns with a
   two-space continuation indent: "- ADR-0030 (`docs/adr/0030-upstream-publication-after-reviews-and-approval.md`) is the
   rule: the approval gate, the search that comes first, the texts that maintainers read, the reviews, the pull request
   steps 1 to 7 and the contract of a fix. ADR-0044 holds the rules for every text people read: findings judged by their
   meaning, and clarity confirmed by the author alone. ADR-0013 holds the upstream records and their workaround markers."
   Write ADR-0044 as a plain-text ID only, with no code-span path and no Markdown link (D-B). Leave the other three
   bullets of Start here as they are (D-L).
4. Regenerate `.claude/CLAUDE.md` from the worktree root with the pinned GSD and the isolation of the `claude-md` lint
   step, never by hand and never with `--auto`: take `.claude/gsd-core/bin/gsd-tools.cjs` of this checkout when it
   exists, otherwise the same path under the main checkout (the output of
   `git rev-parse --path-format=absolute --git-common-dir` without its trailing `/.git`), and run
   `env -i PATH="$PATH" HOME="$HOME" GSD_HOME="<a new empty directory from mktemp -d>" node "<that gsd-tools.cjs>" generate-claude-md`.
   It must print a JSON report with `"action": "updated"` and an empty `sections_fallback`. Then `git status --short`
   must show exactly the two files of this task, and `git diff -- .claude/CLAUDE.md` exactly one changed line, the
   upstream-contribution row of the Project Skills table. If any other line or section changes, stop and report it as
   blocked with the diff.
5. Run the gate below (per `verify-touched-modules`: `spotlessCheck` for every change, and the lint steps that read the
   skill and `.claude/CLAUDE.md`). Never run Prettier with `--write` on `.claude/` or `.planning/`; the gate pipes the
   skill through Prettier on standard input. Fix a failure at its cause, never with a suppression or a skipped step.
   Commit the two files: `docs(261216-nef): name ADR-0030 as the base of the upstream-contribution skill`.
  </action>
  <verify>
    <automated>export LC_ALL=C; BASE=$(git log --format=%H -E --invert-grep --grep='^docs\(261216-nef\)' --grep='^fix\(261216-nef\)' -n 1); F=.claude/skills/upstream-contribution/SKILL.md; C=.claude/CLAUDE.md; n() { grep -c -F -- "$1" "$2"; }; j() { tr '\n' ' ' < "$2" | tr -s ' ' | grep -c -F -- "$1"; }; e() { test "$1" -eq "$2" || { echo "gate: $3 is $1, expected $2"; return 1; }; }; W=$(git show "$BASE:$F") && W=$(printf '%s\n' "$W" | sed -n 3p | sed 's/on top of ADR-0013\./on top of ADR-0030./') && { test "$(sed -n 3p "$F")" = "$W" || { echo 'gate: the description is not the base description with ADR-0030'; false; }; } && e "$(n 'on top of ADR-0030.' "$F")" 1 'ADR-0030 in the description' && e "$(j 'follows this skill, on top of the rules of ADR-0030.' "$F")" 1 'ADR-0030 in the introduction' && e "$(n '- ADR-0030 (`docs/adr/0030-upstream-publication-after-reviews-and-approval.md`) is the rule:' "$F")" 1 'ADR-0030 bullet of Start here' && e "$(j 'ADR-0044 holds the rules for every text people read' "$F")" 1 'ADR-0044 in Start here' && e "$(j 'ADR-0013 holds the upstream records and their workaround markers.' "$F")" 1 'ADR-0013 in Start here' && e "$(n '0013-upstream-records' "$F")" 0 'path of the ADR-0013 file' && e "$(n '0044-' "$F")" 0 'path or link of ADR-0044' && e "$(n '| upstream-contribution | Working details for every text or patch that leaves this repository for an upstream project, on top of ADR-0030.' "$C")" 1 'regenerated skill row in CLAUDE.md' && { test "$(git diff --numstat "$BASE" -- "$C")" = "$(printf '1\t1\t%s' "$C")" || { echo 'gate: CLAUDE.md changed in more than the skill row'; false; }; } && { test "$(awk 'NR>4 && length>120' "$F" | wc -l | tr -d ' ')" -eq 0 || { echo 'gate: a body line is longer than 120 columns'; false; }; } && v=$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml) && mise x -- npx --yes "prettier@$v" --stdin-filepath "$F" < "$F" | diff "$F" - && mise x -- ./gradlew spotlessCheck --console=plain -q && mise x -- scripts/lint.sh claude-md link-cycles typos latin-script editorconfig</automated>
    <!-- exit status of the test that the description is the base line with ADR-0030 [HEAD=1 EXPECT==0 @650839f6] -->
    <!-- lines with 'on top of ADR-0030.' [HEAD=0 EXPECT==1 @650839f6] -->
    <!-- ADR-0030 in the introduction, joined text [HEAD=0 EXPECT==1 @650839f6] -->
    <!-- ADR-0030 bullet of Start here [HEAD=0 EXPECT==1 @650839f6] -->
    <!-- ADR-0044 in Start here, joined text [HEAD=0 EXPECT==1 @650839f6] -->
    <!-- ADR-0013 records sentence in Start here, joined text [HEAD=0 EXPECT==1 @650839f6] -->
    <!-- path of the ADR-0013 file in the skill [HEAD=1 EXPECT==0 @650839f6] -->
    <!-- path or link of ADR-0044 in the skill [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a code-span path or Markdown link to the ADR-0044 file turns the gate red] -->
    <!-- regenerated row in CLAUDE.md [HEAD=0 EXPECT==1 @650839f6] -->
    <!-- exit status of the test that CLAUDE.md differs from the start in one line [HEAD=1 EXPECT==0 @650839f6 GUARD MUTATION: a hand edit of any other CLAUDE.md line turns the gate red, dry-run on a scratch clone] -->
    <!-- body lines over 120 columns [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: an unwrapped replacement bullet turns the gate red] -->
    <!-- exit status of the Prettier diff on standard input [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a mis-indented continuation line makes the diff exit 1] -->
    <!-- exit status of spotlessCheck and the five lint steps [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a skipped regeneration makes the claude-md step exit 1] -->
  </verify>
  <done>The description and the introduction say "on top of ADR-0030"; Start here names ADR-0030 with its path, ADR-0044
  by plain-text ID and ADR-0013 for the records; `generate-claude-md` rewrote exactly the upstream-contribution row of
  `.claude/CLAUDE.md`; Prettier, `spotlessCheck` and the claude-md, link-cycles, typos, latin-script and editorconfig
  steps pass; one `docs(261216-nef)` commit holds the two files.</done>
</task>

<task type="auto">
  <name>Task 2: Replace the restated ADR-0030 and ADR-0044 rules in the body with citations and keep the working details word for word</name>
  <files>.claude/skills/upstream-contribution/SKILL.md</files>
  <read_first>
    - .claude/skills/upstream-contribution/SKILL.md (the whole file, 146 lines at the base)
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md lines 61-287 (the six parts, to confirm each part and bullet name before citing it)
  </read_first>
  <action>
Change only the body below Start here, with the Edit tool, section by section. Line numbers are those of the base skill
(the context's line map gives each verdict). Every quoted replacement is the exact new text; wrap it at 120 columns with
a two-space continuation indent, moving line breaks only. Keep every kept bullet and every kept sentence word for word,
and keep the seven section headings (D-M). Cite ADR-0044 by plain-text ID only (D-B). Commit subjects start with
`docs(261216-nef):`.

1. Before drafting. Replace the first bullet (lines 24-27) with: "- The search of ADR-0030 (part Search first) often
   takes a series of GitHub searches. The GitHub search API allows 30 requests a minute for issues and pull requests and
   10 requests a minute for code, so pace a series of searches below that and lose no result. Reason: plan 02-16, where
   the limit ran out once." Keep the other two bullets.
2. Writing the text:
   a. Replace the issue-text bullet (lines 37-39) with: "- An issue text follows ADR-0030, part Texts for maintainers,
      bullet Plain issue texts." (D-F)
   b. Keep the forum topic bullet (lines 40-42).
   c. Replace the two bullets on the review brief of an upstream issue draft and on the reader pass (lines 43-53) with
      one bullet: "- The fact pass and the reader pass of the fresh agent and Codex follow ADR-0030 (part Reviews), which
      also says what the brief of the fact pass on an upstream issue draft asks, and ADR-0044, which says how their
      findings are judged and who confirms that a text is clear." (D-A, D-E)
   d. Replace the one-line bullet that makes an upstream text self-contained (line 54) and the footer bullet (lines
      55-58) with one bullet: "- Self-containment, verification and the AI-assistance disclosure are parts of the
      approval gate of ADR-0030. The disclosure is the footer `_Prepared with an AI coding agent; I reviewed and approved
      the text before posting._`, the only AI line. It is shown in the draft that the author approves. No "Generated
      with Claude Code" line goes upstream. Reason: it was removed from AxonIQ/AxonFramework#5338 and #5359 on 2026-12-01
      as repetition. Pull requests of this repository keep that line." Keep the footer text inside its code span on one
      line. (D-C, D-D)
   e. Keep the `@login` bullet (lines 59-61). Delete the one-line bullet on unverified statements (line 62) without a
      replacement: the pointer of step 2d and the pointer of step 6b cover its two rules (D-C).
3. Size and scope of a fix pull request:
   a. Keep the opening paragraph (lines 66-67) and the budget bullet (lines 69-70).
   b. Replace the Contract bullet (lines 71-73) with: "- Write the section Contract that ADR-0030 requires (part The
      contract of a fix) from the brief, in the shape of `docs/templates/upstream-record.md`, and keep it current with
      every author decision that changes it. Prefer a documented limitation under its boundary rule over support for an
      exotic case."
   c. Replace the bullet on matching a behaviour of core (lines 74-78) with: "- Before the fix's own code path matches a
      behaviour of core, check that behaviour as ADR-0030 says (part The contract of a fix, bullet Behaves as core)."
   d. Keep lines 79 and 80.
   e. In the body bullet (lines 81-85), delete the clause that follows "one paragraph on the alternative and the
      verification" up to and including the parenthesised citation on line 82, so that sentence ends "... one paragraph
      on the alternative and the verification." Keep the rest of the bullet word for word (D-G).
   f. Replace line 86 with: "- The scope of a fix follows ADR-0030 (part The contract of a fix, bullet Scope of a fix)."
   g. Keep the reason paragraph (lines 88-89).
4. Verification:
   a. Replace the Qodana bullet (lines 93-95) with: "- Qodana runs as ADR-0030 says in step 4 of its pull request
      steps."
   b. Keep the plain-reproduction bullet (lines 96-99) and the throwaway-resource bullet (lines 100-102).
   c. Replace the bullet on local CodeRabbit runs and the bullet that follows it (lines 103-109) with one bullet:
      "- Local CodeRabbit findings are handled as ADR-0030 says (part Reviews, bullet Local CodeRabbit findings)."
   d. Replace the bullet on the findings table (lines 110-114) with: "- Every finding on an upstream fix, from any
      review, is triaged against the contract as ADR-0030 says (part The contract of a fix, bullet Triage against the
      contract)."
   e. Keep the endgame bullet (lines 115-117).
5. Approval and publication:
   a. Replace the approval message bullet and the bullet on an item that widens the contract (lines 121-127) with one
      bullet: "- The approval message carries the final diff and text, the findings of the independent reviews, fact
      pass and reader pass (fresh agent and Codex, `docs/tooling.md` "Reviews"), every local CodeRabbit finding that is
      not fixed in code with its trade-off and the decision asked (or the sentence that all local findings are fixed),
      every item that widens the contract, listed on its own as ADR-0030 says (part The contract of a fix, bullet
      Widening the contract), and the publication plan: push, pull request, body edit, reply and the re-requested
      review." (D-H)
   b. Keep the bullet on joining hand-wrapped paragraphs (lines 128-130).
   c. Replace line 131 with: "- Forum posts are entered as ADR-0030 says (part Texts for maintainers, bullet The
      Discourse forum)."
   d. Delete the bullet on an approach suggestion (lines 132-133); step 6b covers it (D-I).
6. After publication:
   a. Keep the three bullets of lines 137-145.
   b. Replace the last bullet (line 146) with: "- Maintainer responses, an approach suggestion among them, are answered
      as ADR-0030 says (part Texts for maintainers)." (D-I)
7. Read the whole file once against the line map of the context: no sentence may state a rule of ADR-0030 or ADR-0044
   in its own words, and every kept detail must still carry its reason. Run the gate below (per
   `verify-touched-modules`: the lint steps that read the skill; Spotless does not cover `.claude`). Fix a failure at
   its cause. Commit the skill: `docs(261216-nef): cite ADR-0030 and ADR-0044 instead of restating their rules in the
   upstream-contribution skill`.
  </action>
  <verify>
    <automated>export LC_ALL=C; BASE=$(git log --format=%H -E --invert-grep --grep='^docs\(261216-nef\)' --grep='^fix\(261216-nef\)' -n 1); F=.claude/skills/upstream-contribution/SKILL.md; n() { grep -c -F -- "$1" "$2"; }; j() { tr '\n' ' ' < "$2" | tr -s ' ' | grep -c -F -- "$1"; }; e() { test "$1" -eq "$2" || { echo "gate: $3 is $1, expected $2"; return 1; }; }; e "$(n 'amendment' "$F")" 0 'dated locators of the old ADR' && e "$(grep -c -w -F 'ADR-0013' "$F")" 1 'lines citing ADR-0013' && e "$(grep -c -w -F 'ADR-0044' "$F")" 2 'lines citing ADR-0044' && ( for p in 'The search of ADR-0030 (part Search first)' 'An issue text follows ADR-0030, part Texts for maintainers, bullet Plain issue texts.' 'follow ADR-0030 (part Reviews), which also says what the brief of the fact pass on an upstream issue draft asks, and ADR-0044,' 'are parts of the approval gate of ADR-0030.' 'Write the section Contract that ADR-0030 requires (part The contract of a fix)' '(part The contract of a fix, bullet Behaves as core)' 'The scope of a fix follows ADR-0030 (part The contract of a fix, bullet Scope of a fix).' 'Qodana runs as ADR-0030 says in step 4 of its pull request steps.' '(part Reviews, bullet Local CodeRabbit findings)' '(part The contract of a fix, bullet Triage against the contract)' 'every item that widens the contract, listed on its own as ADR-0030 says (part The contract of a fix, bullet Widening the contract)' '(part Texts for maintainers, bullet The Discourse forum)' 'are answered as ADR-0030 says (part Texts for maintainers).' '30 requests a minute for issues and pull requests and 10 requests a minute for code' 'Reason: plan 02-16, where the limit ran out once.' 'framed as a question with the verified inconsistencies' 'Reason: UP-0018 on 2026-11-29.' 'Contributor License Agreement (CLA)' 'ends with one clear question. Reason: forum topic 6865 of UP-0032' '`_Prepared with an AI coding agent; I reviewed and approved the text before posting._`' 'No "Generated with Claude Code" line goes upstream.' 'intentional `@login` mention' 'is rough guidance, not a gate.' 'Prefer a documented limitation under its boundary rule over support for an exotic case.' 'Ask the author before adding behaviour that the brief did not ask for.' 'Collapse characterisation tests into compact table-driven ones.' 'Its first paragraph says what a user of the project gains.' 'the detail tree of `writing-for-readers`. Reason: UP-0035 on 2026-12-14' 'Reason: the UP-0004 resolver grew to about 1900 lines' 'prove the mechanism with a plain reproduction outside it' 'runs on a throwaway resource.' 'Set the stopping rule of an endgame before the review rounds start' 'join every hand-wrapped paragraph and list item into one line.' 'https://discuss.axoniq.io/raw/<topic id>/1' 'recommend `gh pr ready` unprompted' 'Watch only short expected events' 'and the publication plan: push, pull request, body edit, reply and the re-requested review.'; do e "$(j "$p" "$F")" 1 "presence of: $p" || exit 1; done ) && ( for p in 'near-certain' 'Inside contract?' 'planted probe' 'evidence chains' 'incidental' 'silent wrong' 'no links to this' 'obvious answers' 'Test each sentence' 'recommended bundle' 'in the thread itself' 'makes the meaning fuller' 'by design' 'findings only, never a verdict' 'add to it instead'; do e "$(j "$p" "$F")" 0 "presence of: $p" || exit 1; done ) && HB=$(git show "$BASE:$F") && { test "$(grep '^## ' "$F")" = "$(printf '%s\n' "$HB" | grep '^## ')" || { echo 'gate: the section headings changed'; false; }; } && { test "$(awk 'NR>4 && length>120' "$F" | wc -l | tr -d ' ')" -eq 0 || { echo 'gate: a body line is longer than 120 columns'; false; }; } && v=$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml) && mise x -- npx --yes "prettier@$v" --stdin-filepath "$F" < "$F" | diff "$F" - && mise x -- scripts/lint.sh link-cycles typos latin-script editorconfig</automated>
    <!-- lines with a dated locator [HEAD=16 EXPECT==0 @650839f6] -->
    <!-- lines citing ADR-0013 [HEAD=19 EXPECT==1 @650839f6] -->
    <!-- lines citing ADR-0044 [HEAD=0 EXPECT==2 @650839f6] -->
    <!-- exit status of the loop over the thirteen new citations and the kept working details, joined text; at HEAD the first new citation is missing, and every kept detail but the tail of the approval checklist is present [HEAD=1 EXPECT==0 @650839f6 GUARD MUTATION: deleting the table-driven tests bullet turns the gate red, dry-run on a scratch clone] -->
    <!-- exit status of the loop over the removed copies, joined text; each is present at HEAD [HEAD=1 EXPECT==0 @650839f6 GUARD MUTATION: leaving the local CodeRabbit copy in place turns the gate red] -->
    <!-- exit status of the comparison of the section headings with the base [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: renaming or adding a section heading makes it exit 1] -->
    <!-- body lines over 120 columns [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: an unwrapped replacement bullet turns the gate red] -->
    <!-- exit status of the Prettier diff on standard input [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a mis-indented continuation line makes the diff exit 1] -->
    <!-- exit status of the four lint steps [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a misspelled word in a replacement bullet makes the typos step exit 1] -->
  </verify>
  <done>The body cites ADR-0030 (with part and bullet) at each lifecycle step where it restated a rule, and ADR-0044 for
  the judging of findings and the author's confirmation of clarity; no dated locator remains and ADR-0013 is cited on
  one line; every kept working detail and its reason is unchanged; the seven headings stand; Prettier and the four lint
  steps pass; one `docs(261216-nef)` commit holds the skill.</done>
</task>

<task type="auto">
  <name>Task 3: Answer the ADR-0029 review question, close the todo with an Outcome note, run every gate and write the SUMMARY</name>
  <files>.planning/todos/completed/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md, .planning/todos/pending/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md, .planning/quick/261216-nef-make-the-upstream-contribution-skill-follow-adr-0029-todo-pl/261216-nef-SUMMARY.md</files>
  <read_first>
    - .planning/todos/pending/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (sections The four rules, Choosing the direction of a link, and Confirmation)
    - .planning/todos/completed/2026-12-14-make-adr-0014-follow-adr-0029.md (the form of an Outcome note)
    - .planning/quick/261216-k8y-make-adr-0014-follow-adr-0029-todo-planning-todos-pending-20/261216-k8y-SUMMARY.md (the form of a SUMMARY of this series)
  </read_first>
  <action>
1. Re-check the citations: run `git grep -n -F upstream-contribution -- . ':!.claude/skills/upstream-contribution' ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/todos'`
   and classify every hit against the context's list. If a hit cites this skill for a rule that now has another owner
   and is not in that list (for example from a commit that landed after planning), record it in the SUMMARY notes with
   its file, line and owner; do not edit it.
2. Answer the three review questions of ADR-0029 (its Confirmation) for the skill, yes or no, each with one sentence:
   (1) purpose in one sentence with one reason to change; (2) every rule written only here, copied from no owner and
   copied by no other artifact: run `git grep -n -F` for these phrases of the kept details, outside the skill, the
   planning history and `docs/upstream/`: "30 requests a minute", "Contributor License Agreement", "one clear question",
   "Prepared with an AI coding agent", "gh pr ready", "stopping rule", "hand-wrapped", "framed as a question",
   "Collapse characterisation", "what a user of the project gains", and compare with the context (expected: only the
   example of topic 6865 in `writing-for-readers` and a record); (3) every link points to the owner of something the
   skill uses, none back to a user and none a mere mention, with the D-L reasoning for the first bullet of Start here
   and the `link-cycles` result. A "no" that this plan caused (a copy left in the skill, a rule stated twice, a link to
   ADR-0044, a link back) is fixed in a new `fix(261216-nef): <what it fixes>` commit before the SUMMARY, and the gates
   of Tasks 1 and 2 run again. A "no" that predates the plan is reported with its owner, unfixed. A "no" is a finding,
   never a verdict on clarity.
3. Close the todo: `git mv .planning/todos/pending/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md .planning/todos/completed/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md`.
   With the Edit tool, add `  - docs/adr/0030-upstream-publication-after-reviews-and-approval.md` and
   `  - .claude/CLAUDE.md` as the last two items of its front-matter `files:` list, and append one section `## Outcome`
   after the last section, in the form of the note of the ADR-0014 todo: the day and quick task 261216-nef; that the
   skill now cites ADR-0030 for the upstream process, ADR-0044 (by plain-text ID, created by sibling 261216-ned) for the
   rules on every text people read and ADR-0013 for the records, and that its description, and so the regenerated row
   of `.claude/CLAUDE.md`, says it works on top of ADR-0030; the owner chosen for the review brief of an upstream issue
   draft and why (D-A); which restated rules became citations (by subject, as in the line map); the kept working details
   (by subject); why the self-contained rule became a citation although this todo listed it as the skill's own (D-C);
   that ADR-0031 owns no rule the skill states; the answers of step 2; and that the SUMMARY lists every citation. Change
   no existing line of the todo. Never run Prettier with `--write` on `.planning/`. Stage it and commit with plain git
   (`git add` on both paths, then `git commit`), not `gsd-tools query commit`, which can drop the deletion (UP-0033):
   `docs(261216-nef): close the todo that makes the upstream-contribution skill follow ADR-0029`. Do not edit
   `.planning/STATE.md`; the batch completion updates its todo line.
4. Write the SUMMARY in the form of the summaries of this series, with `status: complete` in its front matter and these
   sections, besides the usual ones of the summary template (step 5 fills in the Verification results):
   - `## Citations in the skill`: a table with one row for each citation of the base skill (lines 3, 9, 16, 24, 38, 47,
     53, 62, 72, 75, 82, 86, 93, 103, 111, 124, 126, 131, 132 and 146): the base line, the old citation, the new
     citation (or "removed with its copy" and the pointer that covers it), and the owner and rule now cited. Then a
     subsection `### Outside the skill` with the hits of step 1, each classified (regenerated here, unchanged allow-list,
     record, or the sibling that owns the repoint, such as 261216-nel for ADR-0043:61).
   - `## Removed copies and their owners`: a table of every removed copy (base lines, the rule by subject, the owner and
     the place where the owner states it, what replaced it in the skill).
   - `## Kept working details`: every kept detail with its base lines and reason, and why no other artifact holds it.
   - `## ADR-0029 review`: the three answers of step 2.
   - `## Notes for the orchestrator`: `.claude/CLAUDE.md` changed in one generated row only, written by
     `generate-claude-md`; sibling 261216-nei edits the hand-written part of the same file, and the claude-md step should
     run again on the merged tree; the ADR-0044 citations are correct once 261216-ned merges, and the citation of
     "ADR-0030 (part Reviews)" for the brief matches the bullet that 261216-ned keeps there; the ADR-0030 copies in
     `docs/tooling.md` and the two upstream templates belong to 261216-nee and 261216-neh; ADR-0043:61 belongs to
     261216-nel; no governed path changed; STATE.md is unchanged.
   - `## Verification`: in the form of section 7 of `verify-touched-modules` (command, result, commit).
   Do not commit the SUMMARY: the orchestrator commits it.
5. Run the gate below on the committed tree (the `eol` step needs committed tracked files; the untracked SUMMARY does not
   stop it, and the gate checks its headings). The full `scripts/lint.sh` takes about ten minutes (its shell-tests step
   about seven): give the call a tool timeout that covers it, up to 30 minutes, and send the output to a log in a
   directory of your own, as section 4 of `verify-touched-modules` says. No Kotlin or Gradle file changes, so Qodana
   does not run (section 3). A failure is fixed at its cause in a new `fix(261216-nef)` commit, never with a
   suppression, a baseline or a skipped step. Then write the results into the Verification section of the SUMMARY.
  </action>
  <verify>
    <automated>export LC_ALL=C; BASE=$(git log --format=%H -E --invert-grep --grep='^docs\(261216-nef\)' --grep='^fix\(261216-nef\)' -n 1); F=.claude/skills/upstream-contribution/SKILL.md; C=.claude/CLAUDE.md; TP=.planning/todos/pending/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md; TC=.planning/todos/completed/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md; D=.planning/quick/261216-nef-make-the-upstream-contribution-skill-follow-adr-0029-todo-pl; SM=$D/261216-nef-SUMMARY.md; e() { test "$1" -eq "$2" || { echo "gate: $3 is $1, expected $2"; return 1; }; }; oc() { awk '/^## Outcome$/{m=1} m' "$TC" | tr '\n' ' ' | tr -s ' ' | grep -c -F -- "$1"; }; test ! -e "$TP" && test -f "$TC" && e "$(grep -c -x '## Outcome' "$TC")" 1 'Outcome sections in the closed todo' && ( for p in '261216-nef' 'ADR-0030' 'ADR-0044' 'ADR-0013' 'SUMMARY'; do e "$(oc "$p")" 1 "presence of $p in the Outcome note" || exit 1; done ) && e "$(grep -c -x -F '  - docs/adr/0030-upstream-publication-after-reviews-and-approval.md' "$TC")" 1 'ADR-0030 in the files of the todo' && e "$(grep -c -x -F '  - .claude/CLAUDE.md' "$TC")" 1 'CLAUDE.md in the files of the todo' && NS=$(git diff -M --numstat "$BASE" HEAD -- "$TP" "$TC") && e "$(printf '%s\n' "$NS" | sed '/^$/d' | wc -l | tr -d ' ')" 1 'numstat lines of the todo rename' && e "$(printf '%s\n' "$NS" | awk '{print $2}')" 0 'deleted lines of the moved todo' && LG=$(git log --format=%H -E --grep='^docs\(261216-nef\)' --grep='^fix\(261216-nef\)' "$BASE"..HEAD) && { test "$(printf '%s\n' "$LG" | sed '/^$/d' | wc -l | tr -d ' ')" -ge 3 || { echo 'gate: fewer than 3 commits of this item'; false; }; } && CH=$(git diff --name-only "$BASE") && UT=$(git ls-files --others --exclude-standard) && OUT=$(printf '%s\n%s\n' "$CH" "$UT" | sed '/^$/d' | sort -u | grep -v -x -F -e "$F" -e "$C" -e "$TP" -e "$TC" -e "$SM" || true) && { test -z "$OUT" || { echo "gate: changed outside the plan: $OUT"; false; }; } && test -f "$SM" && e "$(grep -c -x 'status: complete' "$SM")" 1 'status line of the SUMMARY' && ( for h in '## Citations in the skill' '## Removed copies and their owners' '## Kept working details' '## ADR-0029 review' '## Notes for the orchestrator' '## Verification'; do e "$(grep -c -x -F -- "$h" "$SM")" 1 "SUMMARY heading $h" || exit 1; done ) && W=$(git show "$BASE:$F") && W=$(printf '%s\n' "$W" | sed -n 3p | sed 's/on top of ADR-0013\./on top of ADR-0030./') && { test "$(sed -n 3p "$F")" = "$W" || { echo 'gate: the description is not the base description with ADR-0030'; false; }; } && { test "$(git diff --numstat "$BASE" -- "$C")" = "$(printf '1\t1\t%s' "$C")" || { echo 'gate: CLAUDE.md changed in more than the skill row'; false; }; } && mise x -- ./gradlew spotlessCheck --console=plain -q && mise x -- scripts/lint.sh</automated>
    <!-- the todo in pending/ [HEAD=present EXPECT==absent @650839f6] -->
    <!-- Outcome sections in the closed todo [HEAD=error:2 EXPECT==1 @650839f6] -->
    <!-- exit status of the loop over 261216-nef, ADR-0030, ADR-0044, ADR-0013 and SUMMARY in the Outcome note [HEAD=1 EXPECT==0 @650839f6] -->
    <!-- ADR-0030 entry in the files of the todo [HEAD=error:2 EXPECT==1 @650839f6] -->
    <!-- CLAUDE.md entry in the files of the todo [HEAD=error:2 EXPECT==1 @650839f6] -->
    <!-- numstat lines of the todo rename [HEAD=0 EXPECT==1 @650839f6] -->
    <!-- deleted lines of the moved todo [HEAD=absent EXPECT==0 @650839f6 GUARD MUTATION: rewording an existing line of the todo makes it 1] -->
    <!-- commits of this item [HEAD=0 EXPECT>=3 @650839f6] -->
    <!-- exit status of the scope check [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a stray file turns the gate red, dry-run on a scratch clone] -->
    <!-- status line of the SUMMARY [HEAD=error:2 EXPECT==1 @650839f6] -->
    <!-- exit status of the loop over the six SUMMARY headings [HEAD=1 EXPECT==0 @650839f6] -->
    <!-- exit status of the description test and of the CLAUDE.md test, as in Task 1 [HEAD=1 EXPECT==0 @650839f6] -->
    <!-- exit status of spotlessCheck and the full lint, 14 steps on the dry-run clone [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a hand edit of the generated row makes the claude-md step exit 1] -->
  </verify>
  <done>The todo is in `completed/` with one Outcome note and two new `files:` entries and no changed line, and is gone
  from `pending/`; at least three `docs(261216-nef)` or `fix(261216-nef)` commits exist and nothing outside the plan's
  files changed; the SUMMARY holds the citation inventory, the removed copies, the kept details, the three ADR-0029
  answers, the notes and the Verification list with `status: complete` and stays uncommitted; `spotlessCheck` and the
  full `scripts/lint.sh` pass on the committed tree.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| skill to owner | An agent that drafts an upstream text follows the skill's citation to the rule; a wrong target or a dropped working detail sends it to publish without a step |
| skill source to generated CLAUDE.md | The description reaches every session through the Project Skills table, written only by `generate-claude-md` (ADR-0028) |
| executor worktree to excluded paths | The item may not edit ADR-0030 or ADR-0044 (261216-ned), `docs/tooling.md` (261216-nee), the templates (261216-neh), ADR-0043 (261216-nel), the hand-written part of `.claude/CLAUDE.md` (261216-nei) or STATE.md |
| repository to public | The skill and the todo become public on merge; the skill shapes texts that leave the repository under the author's name |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-nef-01 | Tampering | kept working details of the skill | medium | mitigate | Task 2's gate requires every kept detail and its reason by phrase, the seven headings and the absence of every removed copy; the line map in the context gives each line its verdict and owner |
| T-261216-nef-02 | Tampering | managed sections of `.claude/CLAUDE.md` | medium | mitigate | Only `generate-claude-md` writes them, run under `env -i` with an empty `GSD_HOME` and without `--auto`; the claude-md lint step proves the pinned GSD version; the numstat gate allows exactly one changed line |
| T-261216-nef-03 | Repudiation | citations of ADR-0044 before it exists | low | mitigate | Plain-text ID only, gated by the absence of a path or link; the SUMMARY notes that the citations hold once 261216-ned merges; link-cycles and the full lint run |
| T-261216-nef-04 | Elevation of privilege | excluded paths | low | mitigate | Task 3's scope gate fails on any changed or untracked file outside `files_modified` and `files_deleted` |
| T-261216-nef-05 | Information disclosure | upstream footer and texts | low | accept | The skill holds no secret and the footer text is already public; gitleaks runs in the pre-commit hook and in `scripts/lint.sh` |
| T-261216-nef-SC | Tampering | package installs | low | accept | Nothing is installed: Prettier runs at the catalog pin that Spotless uses, the generator is the GSD pinned in `governance/gsd-version`, and the lint tools are the mise pins |
</threat_model>

<verification>
- Task gates: each task's automated verify passes on its commit; Task 3's on the final commit.
- Content: every restated rule of ADR-0030 or ADR-0044 in the skill is a citation of its owner at the lifecycle step
  where it applies; every working detail and its reason is unchanged; the description and the regenerated row say "on
  top of ADR-0030"; ADR-0044 is a plain-text ID.
- Gates on the committed tree, per `verify-touched-modules`: `mise x -- ./gradlew spotlessCheck --console=plain` ends
  `BUILD SUCCESSFUL`, and `mise x -- scripts/lint.sh` passes every step (claude-md and link-cycles included).
- Scope: only the files of `files_modified` and `files_deleted` change.
</verification>

<success_criteria>
- A reader of the skill who asks where an upstream rule is written is sent to ADR-0030, ADR-0044 or ADR-0013, and the
  skill states only the details no other artifact holds.
- The Project Skills row of `.claude/CLAUDE.md` matches the new description, written by the generator.
- The todo is closed with an Outcome note, and the SUMMARY carries the citation inventory and the ADR-0029 answers.
- Every gate passes on the committed tree.
</success_criteria>

<output>
Create `.planning/quick/261216-nef-make-the-upstream-contribution-skill-follow-adr-0029-todo-pl/261216-nef-SUMMARY.md` when done
</output>
