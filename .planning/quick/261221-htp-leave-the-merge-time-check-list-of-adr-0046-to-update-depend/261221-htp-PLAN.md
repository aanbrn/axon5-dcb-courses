---
phase: quick-261221-htp
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
  - .planning/todos/completed/2026-12-20-leave-the-merge-time-check-list-of-adr-0046-to-update-depend.md
files_deleted:
  - .planning/todos/pending/2026-12-20-leave-the-merge-time-check-list-of-adr-0046-to-update-depend.md
autonomous: true
requirements: [CICD-04]

estimate:
  tokens: 20000
  raw_tokens: 40000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "The bullet on Renovate's own check in the lock file maintenance part of ADR-0046 keeps the decision (the hold moved and was not waived, the pull request is never automerged, and Claude Code merges it only after a check of `mise.lock`) and names the update-dependencies skill as the holder of that check, without naming what the check confirms"
    - "The Bad consequence on mise safe mode keeps its reason (the 24-hour default of mise drops both entries) and ends with the decision and the check, no longer saying that the note of the pull request asks for the checks"
    - "The update-dependencies skill is unchanged, and its section Lock file maintenance of mise still holds both checks of the merge, so nothing of the list is lost"
    - "Everything else of ADR-0046 is byte-identical to HEAD, the front matter date is 2026-12-21, and a dated note of quick task 261221-htp is the last bullet of More Information, right after the note of 261219-p71"
    - "Every live text that cites ADR-0046 or the skill on the lock file pull request still reads true"
    - "The todo is in .planning/todos/completed/ with an Outcome section, closed through the GSD todo verb, and .planning/STATE.md is not edited"
    - "checkAdrs, spotlessCheck, both architecture suites and the full `mise x -- scripts/lint.sh` pass; no Kotlin or Gradle file changes, so Qodana does not run"
  artifacts:
    - path: "docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md"
      provides: "The lock file maintenance decision of mise without the check list, the corrected Bad consequence and the dated note"
      contains: "Update of 2026-12-21 (quick task 261221-htp)"
    - path: ".planning/todos/completed/2026-12-20-leave-the-merge-time-check-list-of-adr-0046-to-update-depend.md"
      provides: "The closed todo with its Outcome"
      contains: "## Outcome"
  key_links:
    - from: "docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md"
      to: ".claude/skills/update-dependencies/SKILL.md"
      via: "the bullet on Renovate's own check names the update-dependencies skill as the holder of the check of `mise.lock` before the merge; the section Lock file maintenance of mise of the skill holds the checks"
      pattern: "that the update-dependencies skill holds"
    - from: ".claude/skills/update-dependencies/SKILL.md"
      to: "docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md"
      via: "the section Lock file maintenance of mise cites ADR-0046 for the reason of the checks (mise safe mode and the 24-hour default), which stays in the Bad consequence of the ADR"
      pattern: "drops both entries \\(ADR-0046\\)"
---

<objective>
Make ADR-0046 state the decision on the lock file maintenance pull request of mise and leave the checks before its
merge to the update-dependencies skill. The ADR keeps that the pull request is never automerged and that a check of
`mise.lock` guards its merge, and it names the skill for that check instead of listing what the check confirms. The
skill already holds both checks and stays unchanged. A dated note records the change, and the todo is closed with an
Outcome.

Purpose: a decision record that carries a procedure copies its owner (ADR-0029, question 2 of Confirmation; audit
finding T-22), and ADR-0048 says that an ADR holds the decision and a skill holds the procedure that carries it out.
Output: the edited ADR-0046 and the completed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-leave-the-merge-time-check-list-of-adr-0046-to-update-depend.md
@docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
@.claude/skills/update-dependencies/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-before-commit/SKILL.md

The todo cites lines 78-80 of ADR-0046 and line 192 of the skill. At HEAD 21dac406 both are accurate: the bullet on
Renovate's own check spans lines 77-80 of the ADR, the Bad consequence on mise safe mode lines 102-106, the note of
261219-p71 lines 137-138 (the end of the file), and the skill's section Lock file maintenance of mise lines 187-196.
Read the review questions in section Confirmation of `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md`
(lines 258-274) for Task 2.

The planner was asked to load the spike-findings, DCB and `axoniq-app-dev` skills. This item changes one ADR and one
todo and touches no Axon, DCB or Kotlin code, so none of them applies, and the executor does not need them.
</context>

<planning_decisions>
1. **What the bullet on Renovate's own check keeps and drops** (the todo's Solution: keep the decision, name the skill
   in plain words for the steps). It keeps its first two sentences unchanged: the package rule removes Renovate's own
   check from lock file maintenance of the mise manager only, and the hold moved and was not waived, so this is not an
   exception. It keeps the decision that the pull request is never automerged and that Claude Code merges it only after
   a check of `mise.lock`. It drops the two things the check confirms (that the lock keeps the entries of Node.js and
   Java, and the age of every version the pull request adds). The skill name stays in plain words, as the todo asks,
   and as the ADR already wrote it, so no new Markdown link or skill-name code span enters the record.
2. **The Bad consequence on mise safe mode changes in its last clause only.** Its last clause names "both checks", which
   points at the list that leaves the bullet, and says that the note of the pull request asks for them. That has not
   been true since quick task 261219-p71 (2026-12-19): the note in `renovate.json5` now tells a person to ask Claude
   Code, and the skill checks `mise.lock`. The new clause keeps the decision and the check, and the reason before it
   (the 24-hour default of mise drops both entries) stays word for word.
3. **The skill stays byte-identical.** Its section Lock file maintenance of mise already holds both checks of the ADR
   and how to read them (`gh pr diff <N>`, before the merge), and it cites ADR-0046 for the reason. Nothing of the ADR
   list is missing there, so the end state "unchanged or completed from the ADR" is met by "unchanged". The other
   restatements in that section and at line 8 (where the cooldown of mise lives and its value) are the scope of the
   pending todo `2026-12-20-make-adr-0046-the-one-owner-of-the-seven-day-cooldown.md` (audit finding T-23), not of this
   item. The pending todo `2026-12-20-make-an-adr-0046-amendment-the-owner-of-the-renovate-rebase.md` (T-25) will amend
   ADR-0046 later; this item leaves room for it and does not start it.
4. **Front matter date and note.** The note of 261219-p71 moved the `date` from 2026-12-17 to 2026-12-19 with its note,
   so this item moves it to 2026-12-21 and appends its note as the new last bullet of More Information, in the same
   "Update of <date> (quick task <id>): no decision changed." form. `decision-makers` stays, because no decision
   changed.
5. **Scope of the edit.** Four places change: the `date` line, the bullet of planning decision 1, the last clause of
   the Bad consequence of planning decision 2, and the new note. The rest of the file stays byte-identical, and a
   `cksum` guard over the file without those four places proves it.
6. **Citers checked at planning (HEAD 21dac406).** None of them depends on the list in the ADR, so none of them changes:
   `docs/tooling.md` lines 982-986 (Claude Code checks `mise.lock` before it merges, as the skill says), the note of the
   lock file maintenance rule in `renovate.json5` line 174 (ask Claude Code, the skill checks `mise.lock` first), the
   skill at lines 8, 79 and 190-196, ADR-0045 line 282, UP-0030 lines 35, 95 and 130, and `.planning/PROJECT.md` line
   147. A search at planning found the list of the two checks only in the ADR (lines 79-80) and in the skill (lines
   192-193). Task 2 re-reads the citers on the executor's tree.
7. **Checks.** `checkAdrs` reads `docs/adr/`. `spotlessCheck` runs Prettier on `docs/*.md` with `proseWrap: preserve`,
   so the hand wrapping of the target text stays. The verify-before-commit skill requires both architecture suites when
   `docs/adr/` changes. The full `mise x -- scripts/lint.sh` runs before the end. No Kotlin or Gradle file changes, so
   Qodana does not run. Vale and typos passed on a copy of the file with the target text applied, at planning, and a
   planted Vale finding in that copy proved that the rules of `docs/**/*.md` applied to it.
8. **ADR-0029 review.** In Task 2 the executor asks the four questions of ADR-0029 Confirmation about ADR-0046 as a
   whole and about the completed todo. A "no" that this change causes is fixed here. Any other "no" goes into the
   SUMMARY with the artifact, the question, the evidence and the pending todo that covers it, if one does. It is not
   fixed here, and no todo is filed. Two candidates were seen at planning:
   - The skill (lines 8 and 189-191) and `docs/tooling.md` (lines 982-985) restate where the cooldown of mise lives and
     its value. The pending todo T-23 named in planning decision 3 covers them.
   - The Renovate rebase rule has no ADR owner yet. The pending todo T-25 named in planning decision 3 makes it an
     amendment of ADR-0046.
9. **Worktree and records.** `$T` below is `.claude/gsd-core/bin/gsd-tools.cjs` of the checkout when it exists.
   Otherwise it is the same path under the main checkout, read from the `gitdir:` line of the worktree's `.git` file.
   Run each git command on its own, never inside a loop, an `&&` chain, a pipe or a redirect. Stage the todo move with
   plain `git add`, because the GSD commit helper drops deletions (UP-0033). Do not edit `.planning/STATE.md`, because
   the coordinator of quick batch 261221-htk owns it, Pending Todos included. Run no Prettier `--write` on `.planning/`
   or `.claude/`. No governed path changes (`governance/governed-paths.txt` lists none of the touched files), so the
   pull request needs no `governance-approved` label for this item.
10. **Line width.** Every line of the changed bullet, the changed Bad consequence and the new note is at most 120
    columns, with the indent of its list level for continuation lines, like the rest of the ADR. Lines 6, 92, 109, 128,
    129 and 133 of HEAD are longer; they are outside this change and stay as they are.
</planning_decisions>

<target_text>
Change 1, the front matter line 3 of HEAD:

date: "2026-12-21"

Change 2, the bullet on Renovate's own check. Its first line stays as it is, and its last three lines of HEAD (lines
78-80, from "was not waived" to the end of the bullet) become these two lines, indented by four spaces:

    was not waived, so this is not an exception. The pull request is never automerged, and Claude Code merges it only
    after the check of `mise.lock` that the update-dependencies skill holds.

Change 3, the Bad consequence that starts `- Bad, because the hold of mise applies only`. Its first four lines stay as
they are, and its last line of HEAD (line 106, from "is why" to the end of the bullet) becomes this line, indented by
two spaces:

  is why the pull request is never automerged and waits for the check of `mise.lock` before the merge.

Change 4, the new last bullet of More Information, right after the bullet that starts `- Update of 2026-12-19 (quick
task 261219-p71)` and ends the file today:

- Update of 2026-12-21 (quick task 261221-htp): no decision changed. The lock file maintenance part of mise keeps the
  decision that the pull request is never automerged and waits for a check of `mise.lock` before the merge. What the
  check confirms is left to the update-dependencies skill, because a record holds the decision and a skill the
  procedure (ADR-0048; ADR-0029, question 2 of Confirmation; audit finding T-22). The Bad consequence on mise safe mode
  no longer says that the note of the pull request asks for the checks, which the note has not done since the update
  of 2026-12-19.
</target_text>

<detector_outcomes>
- API coverage (`workflow.api_coverage_gate` true): the detector `.claude/gsd-core/bin/lib/api-coverage.cjs`, run over
  this plan, returned `detected: false` (exit 1, no signals). The item integrates no external API, so no `COVERAGE.md`
  is written.
- Assumption delta (`workflow.assumption_delta` true): `query assumption-delta scan 261221-htp --json` returned
  `skipped: true, reason: phase_unresolved`, because a quick item has no ROADMAP section. The checkpoint does not fire,
  and no decision is recorded.
- Schema push gate (`workflow.schema_push_detection` true): no Payload, Prisma, Drizzle, Supabase or TypeORM file is in
  scope, so it is skipped.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): see the `<threat_model>` below. It
  has no high threat.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "a reader of ADR-0046 is sent to the update-dependencies skill for the merge check of the mise lock pull request": edit the ADR, prove the skill holds the check, pass the ADR gates and commit</name>
  <files>docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md</files>
  <read_first>
    - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md (whole; lines 3, 77-80, 102-106 and 137-138 of HEAD 21dac406)
    - .claude/skills/update-dependencies/SKILL.md, section Lock file maintenance of mise (lines 187-196)
    - .planning/todos/pending/2026-12-20-leave-the-merge-time-check-list-of-adr-0046-to-update-depend.md
    - .claude/skills/writing-for-readers/SKILL.md (an ADR section for readers)
    - .claude/skills/verify-before-commit/SKILL.md, sections 2, 5 and 6
    - the planning_decisions and target_text blocks of this plan
  </read_first>
  <action>
1. With the Edit tool, apply the four changes of the target_text block to ADR-0046, each as a scoped replacement:
   the front matter `date`, the end of the bullet on Renovate's own check (planning decision 1), the last clause of
   the Bad consequence on mise safe mode (planning decision 2) and the new last bullet of More Information (planning
   decision 4). This implements the todo's Solution and the end state of the batch item: the ADR states the decision
   and names the update-dependencies skill for the check before the merge instead of listing what it confirms. Use
   the target text exactly as written, unless Vale, typos or a writing-for-readers check finds a problem in it. In that
   case change only the wording the finding names, and still meet every gate below: the decision that the pull request
   is never automerged stays in both places, the skill is named in the bullet and in the note, and every changed line
   is at most 120 columns (planning decision 10).
2. Change nothing else in the file (planning decision 5) and nothing in `.claude/skills/update-dependencies/SKILL.md`
   (planning decision 3). The verify block below proves that the skill's section Lock file maintenance of mise holds
   both checks of the merge. When that gate fails on the executor's tree, stop and report, because the list would then
   be lost.
3. Run the verify block below. Fix every finding at its root, with no suppression, baseline, skipped step or Vale or
   typos exception, as section 5 of the verify-before-commit skill orders the fixes of a prose finding. Then commit the
   ADR on its own: `docs(quick-261221-htp): leave the merge check of the mise lock pull request to update-dependencies`.
   The pre-commit hook runs on the staged file. When the hook reformats or rejects the file, fix the file and commit
   again; never bypass the hook.
  </action>
  <verify>
    <automated>A=docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md; S=.claude/skills/update-dependencies/SKILL.md; B=$(awk '/^ *- |^[^ ]/{k = ($0 ~ /^  - A package rule removes Renovate/)} k' "$A" | tr '\n' ' ' | tr -s ' '); C=$(awk '/^ *- |^[^ ]/{k = ($0 ~ /^- Bad, because the hold of mise applies/)} k' "$A" | tr '\n' ' ' | tr -s ' '); N=$(awk '/^ *- |^[^ ]/{k = ($0 ~ /^- Update of 2026-12-21 \(quick task 261221-htp\)/)} k' "$A" | tr '\n' ' ' | tr -s ' '); L=$(awk '/^## Lock file maintenance of mise$/{p=1;next} /^## /{p=0} p' "$S" | tr '\n' ' ' | tr -s ' '); test "$(grep -c -F 'still lists' "$A")" = 0 && test "$(grep -c -F 'younger than seven days' "$A")" = 0 && test "$(grep -c -F 'asks for both checks' "$A")" = 0 && test "$(printf '%s' "$B" | grep -o -E '`node`|`java`|seven days' | grep -c .)" = 0 && test "$(printf '%s' "$B" | grep -o -F 'The hold moved and was not waived, so this is not an exception.' | grep -c .)" = 1 && test "$(printf '%s' "$B" | grep -o -F 'never automerged' | grep -c .)" = 1 && test "$(printf '%s' "$B" | grep -o -F 'update-dependencies skill' | grep -c .)" = 1 && test "$(printf '%s' "$B" | grep -o -F '`mise.lock`' | grep -c .)" -ge 1 && test "$(printf '%s' "$C" | grep -o -F '24-hour default and drops both' | grep -c .)" = 1 && test "$(printf '%s' "$C" | grep -o -F 'never automerged' | grep -c .)" = 1 && test "$(printf '%s' "$C" | grep -o -F 'note asks' | grep -c .)" = 0 && test "$(grep -c '^date: "2026-12-21"$' "$A")" = 1 && awk '/^- Update of 2026-12-19 \(quick task 261219-p71\)/{p=NR} /^- Update of 2026-12-21 \(quick task 261221-htp\)/{h=NR} /^ *- /{last=NR} END{exit !(p && h && p < h && h == last)}' "$A" && test "$(printf '%s' "$N" | grep -o -E 'no decision changed|update-dependencies skill|T-22' | grep -c .)" -ge 3 && test "$(awk '/^ *- |^[^ ]|^$/{k = ($0 ~ /^  - A package rule removes Renovate/ || $0 ~ /^- Bad, because the hold of mise applies/ || $0 ~ /^- Update of 2026-12-21 \(quick task 261221-htp\)/)} k && length > 120' "$A" | grep -c .)" = 0 && test "$(awk '/^date:/{next} /^ *- |^[^ ]|^$/{k = ($0 ~ /^  - A package rule removes Renovate/ || $0 ~ /^- Bad, because the hold of mise applies/ || $0 ~ /^- Update of 2026-12-21 \(quick task 261221-htp\)/)} !k' "$A" | cksum)" = '3247321803 9461' && test "$(printf '%s' "$L" | grep -o -F 'still lists `node` and `java`' | grep -c .)" = 1 && test "$(printf '%s' "$L" | grep -o -F 'younger than seven days' | grep -c .)" = 1 && mise x -- scripts/lint.sh vale typos latin-script editorconfig link-cycles && mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <!-- ADR lines with the first check of the list: [HEAD=1 EXPECT==0 @21dac406] -->
    <!-- ADR lines with the age check of the list: [HEAD=1 EXPECT==0 @21dac406] -->
    <!-- ADR lines with the stale "both checks" clause: [HEAD=1 EXPECT==0 @21dac406] -->
    <!-- the two entries and the age named in the bullet on Renovate's own check, matches: [HEAD=3 EXPECT==0 @21dac406] -->
    <!-- the sentence that the hold moved and was not waived, in the bullet: [HEAD=1 EXPECT==1 @21dac406 GUARD MUTATION: the not-an-exception decision dropped with the list] -->
    <!-- never automerged, in the bullet: [HEAD=1 EXPECT==1 @21dac406 GUARD MUTATION: the no-automerge decision dropped with the list] -->
    <!-- update-dependencies skill, in the bullet: [HEAD=1 EXPECT==1 @21dac406 GUARD MUTATION: the citation of the owner dropped] -->
    <!-- mise.lock code span, in the bullet: [HEAD=1 EXPECT>=1 @21dac406 GUARD MUTATION: the object of the check dropped] -->
    <!-- the 24-hour reason, in the Bad consequence: [HEAD=1 EXPECT==1 @21dac406 GUARD MUTATION: the reason of the decision dropped] -->
    <!-- never automerged, in the Bad consequence: [HEAD=1 EXPECT==1 @21dac406 GUARD MUTATION: the decision dropped from the consequence] -->
    <!-- the claim that the note asks for the checks, in the Bad consequence: [HEAD=1 EXPECT==0 @21dac406] -->
    <!-- front matter date 2026-12-21: [HEAD=0 EXPECT==1 @21dac406] -->
    <!-- note of 261221-htp after the note of 261219-p71 and the last bullet of the file: [HEAD=absent EXPECT==present @21dac406] -->
    <!-- the note names no decision change, the skill and T-22, matches: [HEAD=0 EXPECT>=3 @21dac406] -->
    <!-- changed lines over 120 columns: [HEAD=0 EXPECT==0 @21dac406 GUARD MUTATION: a rewrapped line too long] -->
    <!-- the file without the date line, the two changed bullets and the new note, cksum CRC (9461 bytes): [HEAD=3247321803 EXPECT==3247321803 @21dac406 GUARD MUTATION: any other part of the ADR edited] -->
    <!-- the first check, in the skill's section Lock file maintenance of mise: [HEAD=1 EXPECT==1 @21dac406 GUARD MUTATION: the list lost from its owner] -->
    <!-- the age check, in the same section: [HEAD=1 EXPECT==1 @21dac406 GUARD MUTATION: the list lost from its owner] -->
    <!-- every gate above was run at planning on HEAD (fails, as expected) and on a copy of the file with the target text applied (all pass); Vale and typos passed on that copy -->
  </verify>
  <done>The bullet on Renovate's own check keeps the decision and names the update-dependencies skill for the check of
  `mise.lock` before the merge, with no list of what it confirms. The Bad consequence on mise safe mode keeps its
  reason and no longer claims that the Renovate note requests the checks. The date is 2026-12-21, the note of 261221-htp ends
  the file, and the rest of the file is byte-identical to HEAD. The skill still holds both checks. The lint steps and
  the Gradle checks of the verify block pass, and the ADR is committed.</done>
</task>

<task type="auto">
  <name>Task 2: Confirm every citer still reads true, review ADR-0046 against ADR-0029, close the todo with its Outcome and run the full lint</name>
  <files>.planning/todos/completed/2026-12-20-leave-the-merge-time-check-list-of-adr-0046-to-update-depend.md, .planning/todos/pending/2026-12-20-leave-the-merge-time-check-list-of-adr-0046-to-update-depend.md</files>
  <precondition>Task 1 is committed.</precondition>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, section Confirmation (lines 248-274)
    - the citing lines of planning decision 6
    - .planning/todos/completed/2026-12-20-make-gitignore-the-one-list-of-tracked-project-skills.md, section Outcome (the form)
  </read_first>
  <action>
1. Citers: run `git grep -n 'ADR-0046\|0046-seven-day'` on its own, then
   `git grep -n -i 'lock file maintenance'` on its own. Every hit outside the record class of ADR-0029 (`docs/adr/`,
   `docs/upstream/`, `docs/event-model/`, the planning history under `.planning/` and `.planning/REQUIREMENTS.md`) must
   still read true. The hits inside `docs/adr/` and `docs/upstream/` are checked too, because they are live decisions
   and records that a reader follows. A citer that relied on the list in the bullet, or on the note asking for checks,
   would read false now. Planning decision 6 lists the citers that were known at planning, and none of them relies on
   it. A citer that reads false is a "no" that this change causes: stop and report it with the file and line, because
   fixing it would widen this item beyond its files.
2. ADR-0029 review (planning decision 8): ask the four questions of Confirmation about ADR-0046 as a whole and about
   the completed todo. Record every answer for the SUMMARY.
3. Close the todo through GSD. Resolve `$T` as planning decision 9 says, then run
   `node "$T" todo complete 2026-12-20-leave-the-merge-time-check-list-of-adr-0046-to-update-depend.md`. With the Edit
   tool, append a section `## Outcome` in the form of the completed todo named in read_first. It says: done in quick
   task 261221-htp (2026-12-21) in quick batch 261221-htk on the branch `gsd/phase-4-skill-texts-and-back-links`; the
   lock file maintenance part of ADR-0046 keeps the decision (never automerged, merged only after a check of
   `mise.lock`) and names the update-dependencies skill for that check; the skill already held both checks and is
   unchanged; the Bad consequence on mise safe mode no longer claims that the Renovate note requests the checks; and a dated
   note records the change. Name the plan and summary directory
   `.planning/quick/261221-htp-leave-the-merge-time-check-list-of-adr-0046-to-update-depend/` in a code span. Do not
   edit `.planning/STATE.md`.
4. Stage the deletion of the pending todo and the new completed todo with plain `git add` on the two paths, each git
   command on its own (UP-0033). Commit: `docs(quick-261221-htp): close the todo on the merge-time check list of
   ADR-0046`.
5. Run the verify block below: the full `mise x -- scripts/lint.sh` and the Gradle checks, then each git command on its
   own line. Fix each finding at its root with no suppression, baseline or skipped step, and commit each fix with a
   message that starts `docs(quick-261221-htp):`. Qodana does not run, because no Kotlin or Gradle file changed.
6. In the SUMMARY: report the result of step 1 with the number of live citers. List the ADR-0029 answers of step 2,
   with the two candidates of planning decision 8 and the pending todo that covers each one. Name the measured gate
   values.
  </action>
  <verify>
    <automated>TODO=2026-12-20-leave-the-merge-time-check-list-of-adr-0046-to-update-depend.md; C=.planning/todos/completed/$TODO; test -f "$C" && test ! -e ".planning/todos/pending/$TODO" && test "$(awk '/^## Outcome$/{p=1;next} /^## /{p=0} p' "$C" | grep -c -F '261221-htp')" -ge 1 && test "$(grep -c -F 'leave-the-merge-time-check-list' .planning/STATE.md)" -ge 1 && mise x -- scripts/lint.sh && mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain
git status --porcelain
git log --format=%h -F --grep=quick-261221-htp -- docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
git log --format=%h -F --grep=quick-261221-htp -- .claude/skills/update-dependencies/SKILL.md .planning/STATE.md</automated>
    <!-- completed todo with an Outcome that names 261221-htp: [HEAD=absent EXPECT==present @21dac406] -->
    <!-- pending copy of the todo: [HEAD=present EXPECT==absent @21dac406] -->
    <!-- STATE.md still lists the todo, because the coordinator owns that edit: [HEAD=1 EXPECT>=1 @21dac406 GUARD MUTATION: the executor refreshed Pending Todos itself] -->
    <!-- git status --porcelain: [EXPECT==empty output] -->
    <!-- commits of this item that change ADR-0046, one hash per line: [HEAD=absent EXPECT==present @21dac406] -->
    <!-- commits of this item that change the skill or STATE.md, empty output: [HEAD=absent EXPECT==absent @21dac406 GUARD MUTATION: the skill or STATE.md edited by this item] -->
  </verify>
  <done>Every live citer of ADR-0046 still reads true. The ADR-0029 answers are recorded for the SUMMARY. The todo is
  completed with an Outcome and committed, and STATE.md and the skill are untouched by this item. The full lint run and
  the Gradle checks pass on the committed tree.</done>
</task>

</tasks>

<source_audit>
| Source item (batch item 261221-htp, its todo, constraints) | Plan coverage |
|---|---|
| `docs/adr/0046` states the decision (never automerged, a reviewed check guards the merge) | Task 1 step 1, target_text changes 2 and 3, planning decisions 1-2; Task 1 guards (not-an-exception sentence, no automerge in both places, `mise.lock`) |
| It cites the update-dependencies skill for the checks before a merge instead of listing them | target_text change 2; Task 1 gates (skill named in the bullet, no entry or age named in it, no list line left in the file) |
| The skill holds the list, unchanged or completed so nothing is lost | Planning decision 3 (unchanged, complete at HEAD); Task 1 gates on the skill's section; Task 2 guard that no commit of this item touches the skill |
| The ADR carries a dated update note | target_text changes 1 and 4, planning decision 4; Task 1 date, order and content gates |
| `checkAdrs` and `mise x -- scripts/lint.sh` pass | Task 1 verify (lint steps, `checkAdrs`, `spotlessCheck`, architecture suites), Task 2 verify (full lint, same Gradle checks) |
| The todo is closed with an Outcome | Task 2 steps 3-4 and verify |
| Todo Solution: keep the decision and name the skill in plain words for the steps | Planning decision 1 (plain words, no link or skill-name code span) |
| Todo Verification: `./gradlew checkAdrs`; `mise x -- scripts/lint.sh` (link-cycles, Vale, typos) | Task 1 and Task 2 verify |
| ADR-0029 question 2 (the reason of the todo, audit T-22), review questions on every touched artifact | Planning decision 8, Task 2 step 2 |
| ADR-0048: an ADR holds the decision and a skill the procedure | The objective, the note of target_text change 4 |
| Every text that cites ADR-0046 or the skill on this pull request still reads true | Planning decision 6, Task 2 step 1 |
| The stale clause that the note asks for both checks (found at planning) | Planning decision 2, target_text change 3, Task 1 gates |
| Constraint: the todo is closed with the GSD todo verb and an Outcome, and STATE.md is not edited | Task 2 step 3, planning decision 9, Task 2 STATE.md and commit guards |
| Constraint: governed paths with the file tools only; no Prettier `--write` on `.planning/` or `.claude/` | No governed path changes (planning decision 9); the Edit tool for the ADR and the Outcome |
| Constraint: depends_on only on catalog siblings whose files overlap | `depends_on` is empty: no sibling item touches ADR-0046, the skill or this todo |
| Constraint: shell tests follow the `env -i` Build Rule | No shell test is added or changed |
| REQ CICD-04 | ADR-0046 is the record of the cooldown of CICD-04; the requirement text and the decision do not change |
| Out of scope: the cooldown restatements (T-23) and the rebase rule amendment (T-25) | Planning decision 3 names their pending todos; neither is started here |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| ADR-0046 to the agent that merges the lock file maintenance pull request of mise | The agent learns from the ADR that the pull request is never automerged and from the skill what to check; a lost decision or a lost check lets an unchecked lock reach `main` |
| ADR-0046 to readers of the decision history | The dated notes and the Consequences record why the pull request waits for a check; a lost reason cannot be recovered from the ADR |
| live citers to ADR-0046 and the skill | `docs/tooling.md`, `renovate.json5`, other ADRs and UP-0030 cite this ADR; a citer that relied on removed text would mislead a person or an agent |

## STRIDE Threat Register

Security level: ASVS 1, block on `high`. No threat here is high.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261221-htp-01 | Tampering | the decision that the pull request is never automerged, dropped together with the list | medium | mitigate | Task 1 guards count the no-automerge decision in the bullet and in the Bad consequence, the not-an-exception sentence and the `mise.lock` check |
| T-261221-htp-02 | Tampering | the list of the merge checks lost from every owner, so a lock that dropped Node.js and Java or took a young version gets merged | medium | mitigate | Planning decision 3 keeps the skill byte-identical; Task 1 gates prove both checks in the skill's section; the Task 2 commit guard proves that no commit of this item touches the skill |
| T-261221-htp-03 | Repudiation | the reason for the check (mise safe mode, the 24-hour default) removed from the record | low | mitigate | Task 1 guard on the 24-hour clause of the Bad consequence; the `cksum` guard over the rest of the file |
| T-261221-htp-04 | Tampering | another part of ADR-0046 edited by mistake | low | mitigate | The `cksum` guard over the file without the four changed places; the date and note order gates |
| T-261221-htp-05 | Tampering | `.planning/STATE.md` edited by the item while the coordinator owns it | low | mitigate | Planning decision 9; the Task 2 guard that STATE.md still lists the todo; the commit guard on STATE.md |
| T-261221-htp-06 | Information disclosure | text printed by the gates | low | accept | Only public tracked text and checksums are printed |
| T-261221-htp-SC | Tampering | npm, pip or cargo installs | low | accept | No package is installed; the gates run the tools pinned by `mise.toml` and `gradle/libs.versions.toml` |
</threat_model>

<verification>
- Task 1 verify: the decision kept and the list gone in the ADR, the corrected Bad consequence, the date and the dated
  note, the byte-identity guard, both checks in the skill, the Vale, typos, latin-script, editorconfig and link-cycles
  steps, `checkAdrs`, `spotlessCheck` and both architecture suites.
- Task 2 verify: the todo move with its Outcome, STATE.md untouched, the full `mise x -- scripts/lint.sh`, the same
  Gradle checks on the final tree, a clean working tree, and the commits of this item limited to the ADR and the todo
  (none touching the skill or STATE.md).
</verification>

<success_criteria>
- A reader of ADR-0046 learns that the lock file maintenance pull request of mise is never automerged and waits for a
  check of `mise.lock`, and is sent to the update-dependencies skill for that check. The ADR no longer lists it.
- The skill holds the check unchanged, so it is written once, in its owner.
- Nothing else in ADR-0046 changed, every citer still reads true, the todo is completed with an Outcome, and every gate
  passes.
</success_criteria>

<output>
Create `.planning/quick/261221-htp-leave-the-merge-time-check-list-of-adr-0046-to-update-depend/261221-htp-SUMMARY.md` when done
</output>
