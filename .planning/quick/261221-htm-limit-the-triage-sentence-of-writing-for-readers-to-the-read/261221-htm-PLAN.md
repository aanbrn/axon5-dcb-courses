---
phase: quick-261221-htm
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/writing-for-readers/SKILL.md
  - .planning/todos/pending/2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md
  - .planning/todos/completed/2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md
  - .planning/quick/261221-htm-limit-the-triage-sentence-of-writing-for-readers-to-the-read/261221-htm-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md
autonomous: true

must_haves:
  truths:
    - "The triage sentence of the section Reader pass in the reviews of the writing-for-readers skill covers the findings of the reader pass only and still cites the meaning rule of ADR-0044 (D-A)"
    - "The section Not this skill ends with a bullet that leaves the triage of the fact pass to ADR-0030 and ADR-0044, cited as plain-text IDs, so the skill states no rule for the fact pass and gains no link that points back to a skill that uses it (D-B)"
    - "Against 21dac406 the skill differs by exactly those two lines; its description is byte-identical, so .claude/CLAUDE.md needs no regeneration and the claude-md lint step passes (D-C)"
    - "Every text that cites the triage sentence still reads true and is unchanged: independent-reviews lines 16-17 and 91-92 (the triage of the reader pass), lines 51 and 84-85 (the fact pass by ADR-0030 and ADR-0044), and the ADR-0043 entries of both skills; the SUMMARY records the check (D-C)"
    - "The todo is in .planning/todos/completed/ with status completed and an Outcome section, gone from .planning/todos/pending/, in the same commit as the skill edit (D-D)"
    - "The link-cycles step finds no cycle, the full mise x -- scripts/lint.sh and spotlessCheck pass on the item commit, and the SUMMARY records the four ADR-0029 review questions for the whole skill"
  artifacts:
    - path: ".claude/skills/writing-for-readers/SKILL.md"
      provides: "The writing discipline for texts people read, with a triage rule for the reader pass only"
      contains: "The author's agent judges every finding of the reader pass by the meaning rule of ADR-0044:"
    - path: ".planning/todos/completed/2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md"
      provides: "The closed todo with its Outcome section"
      contains: "## Outcome"
    - path: ".planning/quick/261221-htm-limit-the-triage-sentence-of-writing-for-readers-to-the-read/261221-htm-SUMMARY.md"
      provides: "The citer check, the ADR-0029 review and the verification of the item"
      contains: "## ADR-0029 review"
  key_links:
    - from: ".claude/skills/writing-for-readers/SKILL.md"
      to: "docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md"
      via: "the plain-text ID ADR-0044 in the triage sentence of Reader pass in the reviews and in the last bullet of Not this skill"
    - from: ".claude/skills/writing-for-readers/SKILL.md"
      to: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      via: "the plain-text ID ADR-0030 in the last bullet of Not this skill, for the triage of the fact pass"
    - from: ".claude/skills/independent-reviews/SKILL.md"
      to: ".claude/skills/writing-for-readers/SKILL.md"
      via: "the code spans of lines 16 and 91 that cite the brief, the reader line and the triage of the reader pass; the one direction of the link, unchanged"
---

<objective>
Limit the triage sentence of the writing-for-readers skill to the reader pass (todo
`.planning/todos/pending/2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md`, ADR-0029 audit
T-11). Line 111 of `.claude/skills/writing-for-readers/SKILL.md` says that the author's agent judges every finding "of
the fact pass and of the reader pass" by the meaning rule of ADR-0044, while line 126 says the skill holds how to write
only. The triage of fact-pass findings belongs to ADR-0030 (part Reviews) and ADR-0044, which the independent-reviews
skill cites at lines 51 and 84-85 for the fact pass. That breaks questions 1 and 2 of ADR-0029: the skill gets a second
reason to change and states a rule it does not own.

Decisions that bind this plan (exact texts in the context block):

- D-A (the triage sentence): line 111 becomes "The author's agent judges every finding of the reader pass by the meaning
  rule of ADR-0044:". The four bullets under it stay: they are the skill's own working detail for the reader pass,
  re-judged and kept by quick task 261217-kf0, and the audit of 2026-12-20 found nothing else in this skill.
- D-B (the citation of the fact-pass owners): one new bullet closes the section Not this skill, "It does not triage the
  findings of the fact pass: ADR-0030 and ADR-0044 own that triage.", with both IDs as plain text, the form the skill
  already uses for ADR-0044. The item description also lists the independent-reviews skill among the owners to cite.
  This plan cites ADR-0030 and ADR-0044 only, for three reasons: those two ADRs state the triage rules and the review
  skill only cites them (its lines 51 and 84-85); the review skill already links to writing-for-readers through the
  code spans on its lines 16 and 91, so a code span back makes a two-artifact cycle, which a dry run proved (see the
  context), and a plain-text mention back is a link "only mentioning another artifact", against question 3 of ADR-0029;
  and ADR-0043 line 85 states that writing-for-readers is self-contained, which a skill link would make false.
- D-C (nothing else changes): every other line of the skill, the front matter and its `description` included, stays
  byte-identical to 21dac406. The texts that cite the triage sentence keep reading true without an edit (the expected
  answers are in the context), so no other file changes. If the citer check or the ADR-0029 review finds a "no" that
  needs a change outside the two lines of D-A and D-B, do not edit further and do not commit: stop and report the
  finding with a one-line proposal.
- D-D (closing and scope): the todo is closed through GSD with `todo complete` plus an Outcome section, in the same
  commit as the skill edit, staged with plain git because the GSD commit helper can drop a deletion (UP-0033). The
  SUMMARY stays uncommitted for the batch coordinator. `.planning/STATE.md` is not edited: the coordinator owns it.

Sibling items of batch 261221-htk: none edits this skill or this todo, so `depends_on` is empty. Sibling 261221-hto edits
`.claude/skills/independent-reviews/SKILL.md`, but its todos name lines 12-13, 55, 108 and the Codex command blocks, not
the citing lines 16-17 and 91-92; sibling 261221-htl rewrites the admitted-skills entries of ADR-0043. Neither touches a
file of this plan, and the D-A and D-B texts keep their citing lines true in either version. `.claude/skills/**` and
`.planning/todos/**` are outside `governance/governed-paths.txt`, so no governed-path prompt and no label is involved.

Purpose: one owner per triage rule (ADR-0029, rule 2): the reader-pass triage in this skill, the fact-pass triage in
ADR-0030 and ADR-0044.

Output: the edited skill, the todo in `completed/` with an Outcome section, and the SUMMARY.
</objective>

<planner_contributions>
- API Coverage Decision Checkpoint (`workflow.api_coverage_gate` true): detected false. The detector
  (`.claude/gsd-core/bin/lib/api-coverage.cjs --json`) ran on this item's description and on this PLAN body and returned
  `{"detected":false}` with exit 1 both times, a real negative. The item edits one skill and one todo and integrates no external
  API or SDK. No coverage matrix.
- Assumption-Delta Architecture Checkpoint (`workflow.assumption_delta` true): not evaluated.
  `gsd-tools query assumption-delta scan 261221-htm --json` returned `{"skipped":true,"reason":"phase_unresolved"}`,
  because a quick-batch item has no ROADMAP phase section. Not raised.
- Schema Push Detection Gate (`workflow.schema_push_detection` true): no ORM schema file is in scope. Skipped.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): the threat model below has no open
  `high` threat.
- Gates: the text parts of both gates were dry-run in bash and in zsh (the shell of the Bash tool) in scratch clones
  at 21dac406: unchanged, they failed with one message per missing change; on a simulated result (the two edits, the
  todo closed with `todo complete` and an Outcome section, one commit, an untracked SUMMARY with the four sections) they
  passed; the six targeted lint steps and spotlessCheck passed on the simulated result, and the full lint run passed at
  21dac406; every mutation under the baselines was caught.
</planner_contributions>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/independent-reviews/SKILL.md
@docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-before-commit/SKILL.md

Base commit of the plan: 21dac406 (`base_revision` of `.planning/quick-batches/261221-htk/BATCH.json`). Line numbers
below are those at 21dac406.

Places in `.claude/skills/writing-for-readers/SKILL.md`:

- Lines 1-4: the front matter with the `description`, unchanged (D-C).
- Line 9: "It holds the order of a text for readers and the reader pass of the reviews. Facts and publication rules live
  elsewhere." Unchanged; D-A and D-B make the rest of the skill agree with it.
- Lines 90-119: the section Reader pass in the reviews. Line 111 is the triage sentence; lines 113-119 hold its four
  bullets (accept an addition, decline an addition, accept a cut, accept a regrouping), unchanged.
- Lines 121-126: the section Not this skill. Line 126, "- It holds how to write only, not facts, publication steps or
  form rules.", is its last bullet and stays; the D-B bullet follows it directly.

The old line 111:

```markdown
The author's agent judges every finding of the fact pass and of the reader pass by the meaning rule of ADR-0044:
```

The D-A line, which replaces it (91 columns):

```markdown
The author's agent judges every finding of the reader pass by the meaning rule of ADR-0044:
```

The D-B bullet, a new line directly after line 126 (90 columns, so it needs no wrap):

```markdown
- It does not triage the findings of the fact pass: ADR-0030 and ADR-0044 own that triage.
```

Spotless and editorconfig-checker exclude `.claude/`, and Vale does not lint it, so both lines stay exactly as written
here. The gate compares the whole file with 21dac406 plus these two edits.

Owners of the fact-pass triage, as the review skill cites them at 21dac406:

- `.claude/skills/independent-reviews/SKILL.md:51`: "How the findings of this pass count is decided by ADR-0044."
- `.claude/skills/independent-reviews/SKILL.md:84-85`: "Triage follows ADR-0030 (a finding is fixed or answered with a
  reason) and ADR-0044 (a finding counts by its meaning)."
- ADR-0030, part Reviews, bullet Codex second opinion: "Every finding is fixed or answered with a reason."
- ADR-0044, bullet Findings judged by their meaning, and its Confirmation: the author's agent applies the meaning rule
  to each finding that a review returns.

Texts that cite the triage sentence, with the planner's expected answers (the executor confirms each one on the item
commit, Task 2):

- `.claude/skills/independent-reviews/SKILL.md:16-17`: "The `writing-for-readers` skill owns the brief, the reader line
  and the triage of the reader pass (section "Reader pass in the reviews")." True after D-A: the skill still owns
  exactly that triage, in that section.
- `.claude/skills/independent-reviews/SKILL.md:91-92`: the section "Reader pass in the reviews" "holds the request (the
  brief and the reader line) and the triage rule". True after D-A: the triage rule there is the rule of the reader pass.
- `.claude/skills/independent-reviews/SKILL.md:51` and `:84-85`: the fact pass counts by ADR-0044 and is triaged by
  ADR-0030 and ADR-0044. True, and now the only statement of where the fact-pass triage lives besides the D-B
  citation, which names the same two owners.
- `.claude/skills/independent-reviews/SKILL.md:109-111`: "Judge the findings of both passes by their meaning (ADR-0044)"
  for the two reader-pass runs. Independent of the skill; true.
- `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md:70-71`: writing-for-readers holds "the
  reader pass of the fresh-agent and Codex reviews"; `:85`: it "holds how to write only and is self-contained". True:
  D-B adds plain-text record IDs only, no link.
- `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md:54`: "The author's agent still judges each finding by
  the meaning rule above." The owner; true.
- Records that quote the old sentence, the todo itself and `.planning/notes/2026-12-20-adr-0029-audit-decisions.md`
  among them, keep their text (ADR-0029, rule 4).

Found with `git grep -n -i -e 'writing-for-readers' -e 'Reader pass in the reviews' -e 'triage'` over `.claude/skills`,
`docs`, `AGENTS.md`, `.github` and `.claude/CLAUDE.md`. The Project Skills table of `.claude/CLAUDE.md` copies only the
`description`, which D-C keeps.

Why the D-B bullet names no skill (measured in a scratch clone at 21dac406 on 2026-12-21): with the review skill added
to the D-B bullet as a code span, the `link-cycles` step failed with "cycle of 2 artifacts" between
`.claude/skills/independent-reviews/` (its lines 16 and 91) and `.claude/skills/writing-for-readers/` (the new line
127). A plain-text mention escapes that lexical check, and the exact-file comparison of the Task 1 gate catches it.

Expected answers of the ADR-0029 review for the whole skill after the edit (the four questions of Confirmation):

1. Purpose in one sentence: how to write a text that a person reads, from the first draft to the reader pass of the
   reviews, with one reason to change. Yes, now that the fact-pass triage is gone.
2. Every rule written only here: yes. The reader-pass triage is stated only here and cited by the review skill; the
   fact-pass triage is left to ADR-0030 and ADR-0044 (D-B); the meaning rule and the length rule are cited to ADR-0044.
3. Every link points to the owner of something it uses: yes. The skill has no link in any form that ADR-0029 defines
   (Markdown link, path code span, skill-name code span); its ADR and UP citations are plain-text record IDs, and
   ADR-0030 and ADR-0044 name no skill, so nothing points back.
4. The name `writing-for-readers` states its one purpose: yes; the audit of 2026-12-20 proposed no rename.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Limit the triage sentence to the reader pass, cite the fact-pass owners, close the todo in one commit</name>
  <files>.claude/skills/writing-for-readers/SKILL.md, .planning/todos/pending/2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md, .planning/todos/completed/2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md</files>
  <read_first>
    - .claude/skills/writing-for-readers/SKILL.md, whole
    - .claude/skills/independent-reviews/SKILL.md, lines 8-20, 47-51 and 83-92, to confirm the citing lines and the
      owners of the fact-pass triage that the context quotes
    - docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md, Decision Outcome and Confirmation
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md, part Reviews (lines 124-133)
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, sections The four rules, Choosing the direction
      of a link and Confirmation
    - .planning/todos/pending/2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md, whole
    - .planning/todos/completed/2026-12-20-rename-the-verify-touched-modules-skill-to-verify-before-com.md, section
      Outcome, as the form
    - the context block of this plan: the places, the old line, the D-A line, the D-B bullet and why it names no skill
  </read_first>
  <action>
Make the two edits of D-A and D-B with the Edit tool, close the todo through GSD and commit the skill and the todo move
in one commit.

1. Per D-A, in `.claude/skills/writing-for-readers/SKILL.md` replace line 111 (the old line of the context) with the D-A
   line of the context, word for word. Use the Edit tool, not a shell write, and do not run Prettier with write on
   `.claude/`.
2. Per D-B, insert the D-B bullet of the context as a new line directly after line 126, the bullet that starts "It
   holds how to write only", so it becomes the last bullet of Not this skill before the blank line and the section
   Sources. Write the two ADR IDs as plain text, with no backticks and no Markdown link, and name no other skill in the
   bullet (the context says why). No other line changes (D-C).
3. Per D-D, close the todo through GSD. Resolve the tool first, because `.claude/gsd-core/` is untracked and a linked
   worktree lacks it: `T=.claude/gsd-core/bin/gsd-tools.cjs; test -f "$T" || T="$(sed -n 's|^gitdir: \(.*\)/\.git/worktrees/.*$|\1|p' .git)/$T"`.
   Then run `node "$T" todo complete 2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md --cwd "$PWD"`.
   It writes the file to `.planning/todos/completed/` with `completed:` and `status: completed` in its front matter and
   removes the pending copy. If the completed file does not appear under the current checkout, or the pending copy is
   still there, stop and report: the verb used another planning root.
4. Append, with the Edit tool, a section `## Outcome` at the end of the completed todo, in the form of the completed
   rename todo named in read_first. It starts "Done in quick task 261221-htm (<day>)." with `<day>` the output of
   `date +%F`, and says: the triage sentence of the section Reader pass in the reviews now covers the reader pass only
   and still cites ADR-0044; a new last bullet of Not this skill leaves the triage of the fact pass to ADR-0030 and
   ADR-0044; the review skill that already links to writing-for-readers is not cited there, because a link back would
   form a cycle (ADR-0029, rule 3) and the two ADRs own the rules it only cites; the texts that cite the sentence still
   read true and did not change; the plan and the summary are in
   `.planning/quick/261221-htm-limit-the-triage-sentence-of-writing-for-readers-to-the-read/` (a code span). Do not run
   Prettier with write on `.planning/`.
5. Stage with plain git, one git command per call and no `&&` chain: `git add -- .claude/skills/writing-for-readers/SKILL.md`,
   then `git add -- .planning/todos/completed/2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md`,
   then `git add -- .planning/todos/pending/2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md`
   (this stages the deletion). Commit with the message
   `docs(quick-261221-htm): limit the triage sentence of writing-for-readers to the reader pass` and the Co-Authored-By
   trailer of your attribution instructions. Do not use `gsd-tools query commit` here (UP-0033). Then run the verify
   command.
  </action>
  <verify>
    <automated>K=.claude/skills/writing-for-readers/SKILL.md; F=2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md; P=.planning/todos/pending/$F; C=.planning/todos/completed/$F; B=$(git show 21dac406:"$K") || { echo "no base skill"; false; } && E=$(printf '%s\n' "$B" | awk -v a="The author's agent judges every finding of the reader pass by the meaning rule of ADR-0044:" -v b='- It does not triage the findings of the fact pass: ADR-0030 and ADR-0044 own that triage.' 'NR==111{print a; next} {print} NR==126{print b}') && m=0 && { test "$(cat "$K")" = "$E" || { echo "the skill is not the base with the two planned edits:"; diff <(printf '%s\n' "$E") "$K"; m=1; }; } && { test ! -e "$P" || { echo "todo still pending"; m=1; }; } && for l in 'title: Limit the triage sentence of writing-for-readers to the reader pass' 'status: completed' '## Outcome'; do grep -q -x -F -- "$l" "$C" 2>/dev/null || { echo "completed todo lacks the line: $l"; m=1; }; done && { O=$(sed -n '/^## Outcome$/,$p' "$C" 2>/dev/null) || O=''; for l in '261221-htm' 'ADR-0030' 'ADR-0044'; do case "$O" in *"$l"*) ;; *) echo "Outcome lacks: $l"; m=1 ;; esac; done; } && { H=$(git show --name-only --no-renames --format= HEAD) || { echo "listing the HEAD commit failed"; m=1; }; } && { test "$(printf '%s\n' "$H" | LC_ALL=C sort | tr '\n' ' ')" = "$K $C $P " || { echo "HEAD commit is not the skill edit plus the todo move: $H"; m=1; }; } && { W=$(git status --porcelain -- .claude/skills .planning/todos) || { echo "listing the work tree status failed"; m=1; }; } && { test -z "$W" || { echo "uncommitted changes under .claude/skills or .planning/todos: $W"; m=1; }; } && test "$m" = 0 && mise x -- scripts/lint.sh typos latin-script claude-tracking claude-md link-cycles eol</automated>
    Baselines, measured at 21dac406 on 2026-12-21 in scratch clones, in gate order. The text part was dry-run in bash and
    zsh: unchanged at 21dac406 it failed with one message per missing change, and on the simulated result it passed.
    - the skill equal to 21dac406 with the D-A line at 111 and the D-B bullet after 126: [HEAD=0 EXPECT==1 GUARD MUTATION: the review skill named as a code span in the D-B bullet; caught here and by link-cycles]
    - the pending todo: [HEAD=present EXPECT==absent]
    - the title, `status: completed` and `## Outcome` lines in the completed todo: [HEAD=absent EXPECT==present]
    - each of the literals 261221-htm, ADR-0030 and ADR-0044 inside the Outcome section: [HEAD=absent EXPECT>=1]
    - the paths of the HEAD commit equal to the skill, the completed todo and the pending todo: [HEAD=0 EXPECT==1]
    - uncommitted changes under .claude/skills and .planning/todos: [HEAD=0 EXPECT==0 GUARD MUTATION: an uncommitted edit of another pending todo; caught]
    - exit status of the six lint steps, at 21dac406 in the main checkout and on the simulated result: [HEAD=0 EXPECT==0 GUARD MUTATION: the code span of the review skill in the D-B bullet failed link-cycles with "cycle of 2 artifacts"]
  </verify>
  <done>Line 111 is the D-A line (D-A); the D-B bullet closes Not this skill and names the two ADRs as plain text (D-B);
  the rest of the skill, its description included, is byte-identical to 21dac406 (D-C); the todo is closed with an
  Outcome section in the same commit (D-D); the six lint steps pass, link-cycles with no cycle.</done>
</task>

<task type="auto">
  <name>Task 2: Check the citers, review the skill against ADR-0029, write the SUMMARY and run the full verification</name>
  <files>.planning/quick/261221-htm-limit-the-triage-sentence-of-writing-for-readers-to-the-read/261221-htm-SUMMARY.md</files>
  <read_first>
    - .claude/skills/writing-for-readers/SKILL.md and the completed todo, as committed by Task 1
    - .claude/skills/independent-reviews/SKILL.md, whole
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md, lines 70-74 and 81-88
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, section Confirmation (the four questions)
    - .claude/skills/verify-before-commit/SKILL.md, section 2 (the checks for every change and for a file outside every
      module) and the section on what to report
    - the context block of this plan: the citers with their expected answers and the expected ADR-0029 answers
  </read_first>
  <action>
Confirm that every citer of the triage sentence still reads true, review the whole skill against ADR-0029, write the
SUMMARY and prove the item commit with every check that covers it.

1. Per D-C, re-run the citer search of the context:
   `git grep -n -i -e 'writing-for-readers' -e 'Reader pass in the reviews' -e 'triage' -- .claude/skills docs AGENTS.md .github .claude/CLAUDE.md`.
   For each hit that cites the triage sentence or the reader-pass triage, read it against the committed skill and
   record it in the SUMMARY with its answer: true as written, or a "no" with the reason. The context holds the expected
   answers (all true, none edited). Hits in records (ADRs and the planning history) that only give a reason or a date
   are listed as records. If a citer reads false, do not edit it: stop and report it with a one-line proposal (D-C).
2. Ask the four questions of ADR-0029, Confirmation, about the whole skill, not only about the two changed lines, and
   record the purpose sentence and each answer with its reason. The context holds the expected answers (all yes). A
   "no" outside the two lines of D-A and D-B is reported, not fixed (D-C).
3. Write the SUMMARY with `status: complete` in its front matter and the sections of the output block. In Notes for the
   orchestrator, say that `.planning/STATE.md` still lists this todo at its pending path under Pending Todos (line 190
   at 21dac406) for the coordinator to refresh; that the description did not change, so `.claude/CLAUDE.md` needs no
   regeneration; that the item description listed the review skill among the owners to cite and the plan cited
   ADR-0030 and ADR-0044 only, with the cycle measurement of the context as the reason; that sibling 261221-hto edits
   the review skill but not its citing lines 16-17 and 91-92, which must keep naming only the reader-pass triage after
   that merge; and that no governed path changed. Leave the SUMMARY uncommitted: the batch coordinator commits it.
4. Run the verify command and record each command with its result and the commit it ran on in the section
   Verification. No Kotlin or Gradle file changed, so Qodana and the architecture suites do not run. A step of
   `scripts/lint.sh` that a local fallback skips or runs partly (zizmor without a token) is reported with the notice it
   printed. Fix a failing check at its root with no suppression, baseline or skipped step; if the fix would change a
   file of the item commit, stop and report instead (D-C).
  </action>
  <verify>
    <automated>S=.planning/quick/261221-htm-limit-the-triage-sentence-of-writing-for-readers-to-the-read/261221-htm-SUMMARY.md; K=.claude/skills/writing-for-readers/SKILL.md; F=2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md; P=.planning/todos/pending/$F; C=.planning/todos/completed/$F; m=0; for s in '## Citers of the triage sentence' '## ADR-0029 review' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$s" "$S" 2>/dev/null || { echo "SUMMARY lacks section: $s"; m=1; }; done; grep -q -x 'status: complete' "$S" 2>/dev/null || { echo "SUMMARY lacks status: complete"; m=1; }; H=$(git show --name-only --no-renames --format= HEAD) || { echo "listing the HEAD commit failed"; m=1; }; test "$(printf '%s\n' "$H" | LC_ALL=C sort | tr '\n' ' ')" = "$K $C $P " || { echo "HEAD is not the item commit: $H"; m=1; }; W=$(git status --porcelain --untracked-files=no) || { echo "listing the work tree status failed"; m=1; }; test -z "$W" || { echo "uncommitted changes to tracked files: $W"; m=1; }; test "$m" = 0 && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh</automated>
    Baselines, measured at 21dac406 on 2026-12-21 (no SUMMARY exists there).
    - SUMMARY sections missing: [HEAD=4 EXPECT==0]; the `status: complete` line: [HEAD=absent EXPECT==present]
    - the paths of the HEAD commit equal to the skill and the two todo paths: [HEAD=0 EXPECT==1 GUARD MUTATION: the SUMMARY committed on top; caught]
    - changes to tracked files in the work tree: [HEAD=0 EXPECT==0 GUARD MUTATION: an edit of .planning/STATE.md; caught]
    - exit status of the full lint run, all 15 steps passed at 21dac406 in the main checkout: [HEAD=0 EXPECT==0 GUARD MUTATION: an edit of the skill description failed the claude-md step; caught]
    - exit status of spotlessCheck, which formats nothing under .claude or .planning and runs because verify-before-commit asks it for every change: [HEAD=0 EXPECT==0 GUARD MUTATION: a README list item with an asterisk marker failed spotlessPrettierCheck; caught]
  </verify>
  <done>The SUMMARY records every citer of the triage sentence with its answer, the four ADR-0029 answers for the whole
  skill, the notes for the orchestrator and the Verification list; the item commit is the only change to tracked files;
  spotlessCheck and the full `scripts/lint.sh` pass on it.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| The skill text to the agents that review texts | Agents load writing-for-readers by its description and triage findings as it says; a changed description or a lost reader-pass rule changes what they do |
| The skill to ADR-0030 and ADR-0044 | The skill now leaves the fact-pass triage to these two records; both are unchanged |
| The review skill to writing-for-readers | independent-reviews relies on this skill for the reader-pass triage through the code spans of its lines 16 and 91 |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261221-htm-01 | Tampering | the skill's description and its reader-pass triage bullets | low | mitigate | The Task 1 gate compares the whole skill with 21dac406 plus the two planned lines, and the `claude-md` lint step fails when the description would change the generated Project Skills table |
| T-261221-htm-02 | Tampering | the one-way dependency between the two skills | low | mitigate | The D-B bullet names no skill; the `link-cycles` step fails on a code-span link back (measured), and the exact-file comparison catches a plain-text mention |
| T-261221-htm-03 | Repudiation | readers of the citing texts | low | mitigate | Task 2 checks every citer of the triage sentence against the committed skill and records each answer in the SUMMARY; the Outcome section names what changed |
| T-261221-htm-04 | Elevation of privilege | governed files and STATE.md | low | mitigate | Neither the skill nor the todo is a governed path; the Task 2 gate fails on any tracked change besides the item commit, and no command writes to GitHub |
| T-261221-htm-05 | Information disclosure | repository text | low | accept | The edit narrows one sentence and adds one citation; it adds no fact, path, account or secret |
| T-261221-htm-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed; the lint tools come from the pinned `mise.lock` |
</threat_model>

<verification>
- The Task 1 gate passes on the item commit; the Task 2 gate passes on the same commit with only the SUMMARY untracked.
- `mise x -- ./gradlew spotlessCheck --console=plain` ends `BUILD SUCCESSFUL`, and `mise x -- scripts/lint.sh` passes
  with every step; a step that a local fallback skips or runs partly is reported in the SUMMARY with the notice it
  printed.
- No Kotlin or Gradle file changes, so Qodana and the architecture suites do not run.
</verification>

<success_criteria>
- The skill states its triage rule for the reader pass only and leaves the fact-pass triage to ADR-0030 and ADR-0044,
  so each triage rule has one owner (ADR-0029, rule 2); the rest of the skill, its description included, is unchanged.
- No link cycle and no back-mention: the skill names no other skill.
- Every text that cites the triage sentence reads true, checked and recorded in the SUMMARY.
- The todo is closed with an Outcome section in the item commit; only the declared files changed; every gate passes.
</success_criteria>

<output>
Create `.planning/quick/261221-htm-limit-the-triage-sentence-of-writing-for-readers-to-the-read/261221-htm-SUMMARY.md`
with `status: complete` in its front matter and the sections `## Citers of the triage sentence` (each citer with its
answer), `## ADR-0029 review` (the purpose sentence and questions 1 to 4 for the whole skill, with findings),
`## Notes for the orchestrator` (the STATE.md line that lists this todo, no regeneration of `.claude/CLAUDE.md`, the
cited owners against the item description, sibling 261221-hto, no governed path changed) and `## Verification` (each
command with its result and commit).
</output>
