---
phase: quick-261216-nek
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .planning/PROJECT.md
  - docs/event-model/create-course.md
  - .planning/todos/completed/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules.md
  - .planning/todos/pending/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules.md
  - .planning/quick/261216-nek-remove-the-copies-of-adr-0037-and-adr-0039-rules-todo-planni/261216-nek-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules.md
autonomous: true

estimate:
  tokens: 30000
  raw_tokens: 60000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "The Key Decisions row of 2026-12-02 in .planning/PROJECT.md (line 150) names the decision as ADR-0037 titles it, cites ADR-0037 by plain-text ID, gives a one-line reason and keeps its Outcome cell; the ruleset setting names, the Scorecard tier detail, the ADR-0003 option citation and the apply command are gone (D-01)"
    - "The Git workflow row of .planning/PROJECT.md (line 125) no longer states the approval count that ADR-0037 owns, and no other line of .planning/PROJECT.md changes (D-01, planning decision on row 125)"
    - "The Command section of docs/event-model/create-course.md no longer lists the normalisation steps; it keeps the plain example of names that count as one and cites ADR-0039 for the steps, and every other paragraph of the page is unchanged (D-02)"
    - "The SUMMARY answers the three questions of ADR-0029's Confirmation for .planning/PROJECT.md and the create-course page, lists every place that copies or cites an ADR-0037 or ADR-0039 rule, and proposes one todo for the Key Decisions rows that restate rules other ADRs own (D-03, D-05)"
    - "The todo is in .planning/todos/completed/ with its front matter, Problem and Solution unchanged and an Outcome note naming 261216-nek, ADR-0037 and ADR-0039, moved with plain git (D-04)"
    - "spotlessCheck, both architecture suites and the full scripts/lint.sh pass on the final commit, and only the planned files changed under 261216-nek subjects"
  artifacts:
    - path: ".planning/PROJECT.md"
      provides: "Key Decisions rows that name the main-ruleset decision and cite its owner ADR-0037"
      contains: "requires no approval (ADR-0037)"
    - path: "docs/event-model/create-course.md"
      provides: "The create-course page with the plain example of names that count as one and a citation of ADR-0039"
      contains: "normalised form (ADR-0039),"
    - path: ".planning/todos/completed/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules.md"
      provides: "The closed todo with its Outcome note"
      contains: "## Outcome"
    - path: ".planning/quick/261216-nek-remove-the-copies-of-adr-0037-and-adr-0039-rules-todo-planni/261216-nek-SUMMARY.md"
      provides: "Copies removed, citation inventory, ADR-0029 review, notes for the orchestrator, verification"
      contains: "## Places that copy or cite ADR-0037 and ADR-0039 rules"
  key_links:
    - from: ".planning/PROJECT.md"
      to: "docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md"
      via: "the plain-text ID (ADR-0037) in the Decision cell of the row of 2026-12-02, the citation form every Key Decisions row uses (PROJECT.md has no Markdown link)"
    - from: "docs/event-model/create-course.md"
      to: "docs/adr/0039-one-normalisation-for-course-names.md"
      via: "the plain-text ID (ADR-0039) in the Command section, next to the existing ADR-0039 link in Related tests and decisions"
---

<objective>
Remove the two restated copies of moved rules that quick task 261216-gi1 found: the Key Decisions row of 2026-12-02 in
`.planning/PROJECT.md` copies the `main` ruleset settings that ADR-0037 owns, and the Command section of
`docs/event-model/create-course.md` lists the course-name normalisation steps that ADR-0039 owns. Each copy is reduced to
what its reader needs plus a citation of the owner (D-01, D-02). The review question of ADR-0029 is applied to both
artifacts, every place that copies or cites an ADR-0037 or ADR-0039 rule is listed, and the todo is closed (D-03 to
D-05).

Purpose: ADR-0029, Rule 2 — a rule is written once, and other artifacts point to its owner. The page's copy has already
drifted: it omits the first step of ADR-0039, the drop of invisible and unassigned code points.

Output: the two edited files, the todo closed with an Outcome note, and the SUMMARY with the copies removed, the
citation inventory, the ADR-0029 review, the notes for the orchestrator and the verification list.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
@docs/adr/0039-one-normalisation-for-course-names.md
@.planning/PROJECT.md
@docs/event-model/create-course.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Batch decisions (from the batch item text and the todo; D-NN numbers are this plan's labels):

- D-01: the Key Decisions row at `.planning/PROJECT.md:150` names the decision and cites ADR-0037, in the form the Key
  Decisions table is meant to record a decision.
- D-02: `docs/event-model/create-course.md` lines 16-18 keep the plain example of names that count as one and cite
  ADR-0039 for the steps.
- D-03: the review question of ADR-0029 is applied to the result.
- D-04: the todo is closed with an Outcome note and moved to `.planning/todos/completed/` with plain git (`git mv`, then
  a plain commit; UP-0033).
- D-05: the SUMMARY carries a citation inventory, as every item of batches 1-3 did; the executor leaves the SUMMARY
  uncommitted, and its commits start with `docs(261216-nek):` or `fix(261216-nek):`.

Planning decisions:

- Form of a Key Decisions row, checked at planning time: the GSD template `.claude/gsd-core/templates/project.md` (lines
  67-73 and 128-134) defines three cells, Decision = the choice, Rationale = why, Outcome = the status. The project's rows
  for decisions that an ADR owns (lines 115, 116, 137 and 138) name the decision in a few words with the ADR's plain-text
  ID in parentheses, give a one-line reason and keep the outcome. `.planning/PROJECT.md` has no Markdown link at all, so
  the citation stays a plain-text ID; `link-cycles` sees no new link.
- Target of row 150, all three cells:
  - Decision: ``The `main` ruleset binds administrators and requires no approval (ADR-0037)``, the title of ADR-0037.
  - Rationale: `Scorecard's Branch-Protection check warned that the rules did not bind administrators, and with one
    maintainer a required approval would block every merge` — the trigger and the constraint, both reasons, no setting
    name and no rule text.
  - Outcome: unchanged, `✓ 2026-12-02 (author decision)`, so the date of the author's decision stays recorded.
- Row 125 is in scope. The todo is titled "Remove the copies of ADR-0037 and ADR-0039 rules", and the Git workflow row
  states the approval count of the ruleset, one setting that ADR-0037 decides; 261216-gi1 did not list it. The smallest
  change drops that count and its comma from the parenthesis, so it reads `(PR required, checks, linear history)`; the
  row of 2026-12-02 already names the approval decision with its owner. Nothing else in row 125 changes.
- Footer: the line `*Last updated: 2026-12-01 after Phase 3*` stays. Quick tasks that added rows 147-151 left it, and
  the Evolution section ties it to phase transitions.
- Target of the create-course page: line 16 and the first sentence of line 17 stay. The two sentences after it become
  one sentence on two lines (117 and 102 columns; Prettier keeps line breaks with `proseWrap: preserve`):
  - line 17: `name, so the same repeated command always yields the same code. A name is compared by its normalised form (ADR-0039),`
  - line 18: `so "Event Modeling", "event MODELING" and the same words written with full-width letters are one name.`
  No colon before the capitalised example, so no Vale colon rule can fire, and `(ADR-0039)` keeps the page's own
  citation form (the Consistency boundary paragraph cites `(ADR-0021)` the same way).
- The Examples stay. The full-width example's Then line names the one normal-form step it exercises and mirrors the test
  name that `EventModelPageArchitectureTest` pins; it is an example, not the ordered list of steps. The review in Task 2
  records this judgement.
- No ADR is edited. ADR-0044 (reserved for 261216-ned) is not involved. No sibling item of batch 261216-nec touches
  `.planning/PROJECT.md` or the create-course page (checked: neither file cites ADR-0013), so `depends_on` is empty.
- Neither file is governed (`governance/governed-paths.txt` names neither), and neither is under `.claude/`. Edit both
  with the Edit tool. `.planning/` is outside the Spotless contract (`courses.root.gradle.kts`), so never run Prettier
  with `--write` on it; `docs/` is formatted by `spotlessApply`.
- No Kotlin or Gradle file changes, so Qodana does not run.

Places found at planning time on 650839f6 (Task 2 reruns the search on the final tree and reads every hit):

- ADR-0037 copies in ordinary artifacts: `.planning/PROJECT.md:125` and `:150` (this item);
  `docs/tooling.md:1276-1288`, the Branch protection bullet, recorded by 261216-gi1 in
  `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md` and owned by sibling 261216-nee.
- ADR-0037 in records (keep their text, ADR-0029 Rule 4): `.planning/REQUIREMENTS.md:193` (GH-06, whose history
  ADR-0037's More Information names), ADR-0001 lines 59 and 64, ADR-0003 lines 53-55 and 99.
- ADR-0037 declaration and proof, not copies: `.github/rulesets/main.json` (the file ADR-0037 names as the declaration),
  `scripts/test-apply-github-settings.sh` (the test its Confirmation names).
- To classify: `.claude/skills/orchestrate-gsd/SKILL.md:177` ("never bypass the `main` ruleset", a merge rule for the
  orchestrator rather than a ruleset setting); `.planning/STATE.md:117` (history, not edited).
- ADR-0039 copy in an ordinary or record artifact: `docs/event-model/create-course.md:16-18` (this item).
- ADR-0039 in code comments that document their own block (ADR-0029: a code comment owns a fact about its block):
  `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt:7-23` and
  `IgnorableCodePoints.kt:41-48`; tests `CourseNameTest.kt`, `IgnorableCodePointsTest.kt`, `CreateCourseTest.kt:79`.
- ADR-0039 mentions without steps: `.planning/PROJECT.md:20`, `.planning/ROADMAP.md:174`, `docs/event-model/overview.md:31`,
  the generated `docs/catalogues/business-rules.md` and `rejection-codes.md`; records ADR-0006:80, ADR-0020:133,
  ADR-0022:129, ADR-0026:97 and the pending todo on the course-name length on Axon Server.

Candidate findings for the ADR-0029 review (confirm or refute by reading; edit none of them here):

- `.planning/PROJECT.md`, question 2: other Key Decisions rows restate rules that an ADR owns — line 117 (reader test and
  clarity; ADR-0030, ADR-0044 once 261216-ned lands), 144 (Renovate exemption; ADR-0041), 146 and 151 (Qodana gate and
  the switched-off inspection; ADR-0018), 148 (the functional-test skip; ADR-0033) and 149 (Renovate `rebaseWhen`;
  `docs/tooling.md` holds the same text). Rows with no other owner (for example 141, 143, 145) are not copies.
- `docs/event-model/create-course.md`, question 2: lines 12-14 say the name is trimmed and length-limited and the
  capacity range-checked before the command exists, which ADR-0022 decides.

Project skills configured for planners (`spike-findings-axon5-dcb-courses`, `dynamic-consistency-boundaries`,
`axoniq-app-dev`) do not apply: this item changes Markdown only and no Axon or DCB code.
</context>

<checkpoint_detectors>
Planner contributions of plan:pre, run at planning time:

- API coverage (`workflow.api_coverage_gate` on): `api-coverage.cjs --json` over the item text returned
  `{"detected": false, "signals": []}`; this item integrates no external API or SDK, so no coverage matrix.
- Assumption delta: `gsd-tools query assumption-delta scan 261216-nek --json` returned
  `{"skipped": true, "reason": "phase_unresolved"}`, because a quick item has no ROADMAP phase section.
- Schema push detection: no schema file is in scope (Markdown only), so no push task.
- Security (`security_asvs_level` 1, `security_block_on` high): the threat model below; no threat reaches high.
</checkpoint_detectors>

<tasks>

<task type="tracer">
  <name>Task 1: Reduce the ADR-0037 copies in PROJECT.md and the ADR-0039 copy on the create-course page</name>
  <files>.planning/PROJECT.md, docs/event-model/create-course.md</files>
  <read_first>.planning/todos/pending/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules.md (whole), .claude/gsd-core/templates/project.md (lines 67-73 and 128-134, the Key Decisions form), .planning/PROJECT.md (lines 107-151, the Key Decisions table), docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md (title and Decision Outcome), docs/adr/0039-one-normalisation-for-course-names.md (Decision Outcome, first bullet), docs/event-model/create-course.md (sections Command and Examples)</read_first>
  <action>
Reduce both copies to what their readers need plus a citation of the owner (D-01, D-02), one commit per owner.

1. Confirm the Key Decisions form in the GSD template and in rows 115, 116, 137 and 138 of `.planning/PROJECT.md`, as
   the context's planning decisions describe it. If the template or those rows say something else, stop and report it
   instead of guessing a form.
2. Row of 2026-12-02 (line 150, D-01): replace the whole line with Edit so its three cells are exactly the targets of the
   context: the Decision cell is the title of ADR-0037 followed by `(ADR-0037)`, the Rationale cell is the one planned
   sentence (the Scorecard warning that the rules did not bind administrators, and that with one maintainer a required
   approval would block every merge), and the Outcome cell stays as it is. The old Decision and Rationale text goes
   completely: the setting names, the Scorecard tier detail, the citation of an option of another ADR and the command
   that applies the ruleset all live in ADR-0037 now.
3. Git workflow row (line 125, planning decision): inside the parenthesis of the Decision cell delete only the approval
   count and the comma before it, so the parenthesis reads `(PR required, checks, linear history)`. Change nothing else
   in that row and no other line, the footer included.
4. Run the PROJECT.md lines of the verify block. Commit `.planning/PROJECT.md` alone with the subject
   `docs(261216-nek): cite ADR-0037 for the main ruleset in the Key Decisions`. Never run Prettier with `--write` on it.
5. Create-course page (D-02): with Edit, replace the text from `A name is compared by its normalised form` up to the end
   of the paragraph (the end of the line that ends with `are one name.`) with the two target lines of the context, so
   the paragraph keeps line 16 and the first sentence of line 17 unchanged and ends with the example of names that count
   as one. The ordered steps of the normalisation go; ADR-0039 states them, including the first step the page omitted.
   Leave the Examples, the tables and the Related tests and decisions list unchanged.
6. Run `mise x -- ./gradlew spotlessCheck --console=plain`; on a failure run `spotlessApply`, check that it changed only
   the paragraph's whitespace, and run the check again. Then run the remaining verify lines. Commit the page alone with
   the subject `docs(261216-nek): cite ADR-0039 for the course-name normalisation on the create-course page`.
7. Both commits are new commits; amend nothing. A failed gate is fixed at its cause and the commit made again as a new
   commit.
  </action>
  <verify>
    <automated>F=docs/event-model/create-course.md; P=.planning/PROJECT.md; B=650839f6
sed -n '150p' "$P" | grep -c -F '| The `main` ruleset binds administrators and requires no approval (ADR-0037) |' # [HEAD=0 EXPECT==1 @650839f6]
sed -n '150p' "$P" | grep -c -F '| ✓ 2026-12-02 (author decision) |' # [HEAD=1 EXPECT==1 @650839f6 GUARD MUTATION: drop or redate the Outcome cell of the author's decision]
sed -n '150p' "$P" | grep -c -E 'tier|ADR-0003' # [HEAD=1 EXPECT==0 @650839f6]
sed -n '125p' "$P" | grep -c -F '`main` protected by ruleset (PR required, checks, linear history) |' # [HEAD=0 EXPECT==1 @650839f6]
grep -c -E 'dismiss_stale_reviews_on_push|required_approving_review_count|apply-github-settings|0 approvals' "$P" # [HEAD=2 EXPECT==0 @650839f6]
awk '/^## Key Decisions$/{f=1;next} /^## /{f=0} f' "$P" | grep -c '^|' # [HEAD=43 EXPECT==43 @650839f6 GUARD MUTATION: delete or merge a Key Decisions row]
O=$(git show "$B:$P") || O='READ OF THE BASE FAILED'; diff <(printf '%s\n' "$O" | sed -e '125d' -e '150d') <(sed -e '125d' -e '150d' "$P") | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: edit another row or the footer]
awk '/^## Command$/{f=1;next} /^## /{f=0} f' "$F" | grep -c -E 'NFKC|lower-cased|collapsed' # [HEAD=2 EXPECT==0 @650839f6]
grep -c -x -F 'name, so the same repeated command always yields the same code. A name is compared by its normalised form (ADR-0039),' "$F" # [HEAD=0 EXPECT==1 @650839f6]
grep -c -x -F 'so "Event Modeling", "event MODELING" and the same words written with full-width letters are one name.' "$F" # [HEAD=0 EXPECT==1 @650839f6]
K='/^## Command$/{c=1} /^## Diagram$/{c=0} c && /^Two rules guard/{p=1} p && /^$/{p=0} !p'; O=$(git show "$B:$F") || O='READ OF THE BASE FAILED'; diff <(printf '%s\n' "$O" | awk "$K") <(awk "$K" "$F") | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: change a word of the first paragraph, the Examples or a table]
mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain # [EXPECT BUILD SUCCESSFUL]
mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles # [EXPECT 5 of 5 steps passed]</automated>
  </verify>
  <done>
Row 150 of `.planning/PROJECT.md` names the decision with the title of ADR-0037 and `(ADR-0037)`, gives the planned
one-line reason and keeps `✓ 2026-12-02 (author decision)`; row 125 no longer states the approval count; no other line
changed. The Command section of the create-course page cites ADR-0039 in the sentence that keeps the plain example and
lists no normalisation step; the rest of the page is unchanged. Two `docs(261216-nek):` commits exist, one per file, and
every verify line printed its expected value on the committed content.
  </done>
</task>

<task type="auto">
  <name>Task 2: Apply the ADR-0029 review, list every copy and citation, close the todo and verify</name>
  <files>.planning/todos/pending/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules.md, .planning/todos/completed/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules.md, .planning/quick/261216-nek-remove-the-copies-of-adr-0037-and-adr-0039-rules-todo-planni/261216-nek-SUMMARY.md</files>
  <read_first>docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (sections Scope and owner, The four rules and Confirmation), both files as committed by Task 1, .planning/todos/completed/2026-12-14-make-adr-0001-follow-adr-0029.md (section Outcome, the form of an Outcome note), .planning/quick/261216-k8z-split-the-workflow-hardening-amendment-out-of-adr-0001-todo/261216-k8z-SUMMARY.md (sections from the citation inventory to Verification, the form of this SUMMARY), .planning/quick/261216-gi1-repoint-the-citations-that-the-adr-0029-/261216-gi1-SUMMARY.md (section Notes for the orchestrator, the origin of the todo), the verify-touched-modules skill (section 7, what to report)</read_first>
  <action>
Close the item: the review, the inventory, the todo and the full verification (D-03, D-04, D-05).

1. Review (D-03): answer the three yes-or-no questions of ADR-0029's Confirmation for `.planning/PROJECT.md` and for
   `docs/event-model/create-course.md`, each starting with the artifact's purpose in one sentence. Confirm or refute each
   candidate finding of the context by reading the row or line and the owner's passage; for every row of the Key
   Decisions table you call a copy, name the owner and the line, and say why a row with no other owner is not a copy.
   Record the judgement on the full-width example's Then line. The one text this review may still change is the
   Rationale cell of row 150: if it restates a rule of ADR-0037 rather than a reason, shorten it in a new commit with a
   subject starting `fix(261216-nek):` and run the Task 1 verify lines again; the Decision and Outcome cells, row 125
   and the two lines of the page stay as Task 1 wrote them. Every other "no" is a finding with a one-line proposal,
   never an edit. No verdict on whether a text is clear: the author alone confirms that.
2. Inventory (D-05): on the final tree run
   `git grep -n -i -E 'bypass|dismiss_stale|approving_review|code.owner review|last.push|ADR-0037|0037-main-ruleset'`
   and `git grep -n -E 'NFKC|Locale\.ROOT|ADR-0039|0039-one-normalisation'`, read every hit outside the planning
   history in its context, and list by file and line, in groups: the copies this item removed; copies left in ordinary
   artifacts, each with the pending todo that owns it or "none" (the Branch protection bullet of `docs/tooling.md`
   belongs to the tooling-page todo of sibling 261216-nee); records that keep their text (ADR-0029 Rule 4); the
   declaration and the test of the ruleset; code comments that document their own block; mentions without rule text;
   then one line per planning-history directory with its file count. The context lists the hits expected at planning
   time; add any new one and drop any that is gone. Edit none of these files.
3. Todo (D-04): move it with `git mv` from `.planning/todos/pending/` to `.planning/todos/completed/`, keep its front
   matter, Problem and Solution byte for byte, and append `## Outcome` with one dated paragraph in the form of the
   example: quick task 261216-nek reduced the Key Decisions row of 2026-12-02 to the decision with a citation of
   ADR-0037 and a one-line reason, dropped the approval count from the Git workflow row, and reduced the create-course
   page to the plain example with a citation of ADR-0039 (whose first step the page's copy had lost); then one sentence
   per review finding and where it went. Never run Prettier with `--write` on it. Commit the move alone with plain git,
   subject `docs(261216-nek): close the todo on the copies of ADR-0037 and ADR-0039 rules`.
4. SUMMARY at the output path, in the summary template's form, with these sections in this order:
   `## Copies removed` (one row per removed copy: file and line, the base text in a few words, the new text, the owner),
   `## Places that copy or cite ADR-0037 and ADR-0039 rules` (step 2), `## ADR-0029 review` (step 1),
   `## Notes for the orchestrator` and `## Verification` (every command of step 5 with its result and the commit it ran
   on, as section 7 of the verify-touched-modules skill asks). The notes hold: the `.planning/STATE.md` todo line to
   close (line 176, `Remove the copies of ADR-0037 and ADR-0039 rules`) and the quick-task row to add, since this item
   does not touch STATE.md; the planning decision to include row 125; a proposed todo that groups every confirmed Key
   Decisions row restating another owner's rule (one todo for the artifact, as ADR-0029's Found violations asks); every
   other finding with its proposal. Leave the SUMMARY uncommitted.
5. Run the verify commands, each line on its own. The full `scripts/lint.sh` runs after the todo commit, because its
   `eol` step skips while tracked files differ from `HEAD`; record its summary line. A later edit of a committed file is
   a new commit; amend nothing.
  </action>
  <verify>
    <automated>P=.planning/todos/pending/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules.md; C=.planning/todos/completed/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules.md; S=.planning/quick/261216-nek-remove-the-copies-of-adr-0037-and-adr-0039-rules-todo-planni/261216-nek-SUMMARY.md; B=650839f6
test ! -e "$P" && test -f "$C"; echo $? # [HEAD=1 EXPECT==0 @650839f6]
O=$(git show "$B:$P") || O='READ OF THE BASE FAILED'; N=$(printf '%s\n' "$O" | wc -l); head -n "$N" "$C" 2>/dev/null | cmp -s - <(printf '%s\n' "$O"); echo $? # [HEAD=1 EXPECT==0 @650839f6 GUARD MUTATION: reword the Problem or Solution of the todo]
for t in 261216-nek ADR-0037 ADR-0039; do awk '/^## Outcome/{f=1} f' "$C" 2>/dev/null | grep -q -F -- "$t" || echo "missing: $t"; done | wc -l | tr -d ' ' # [HEAD=3 EXPECT==0 @650839f6]
for h in '## Copies removed' '## Places that copy or cite ADR-0037 and ADR-0039 rules' '## ADR-0029 review' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$h" "$S" 2>/dev/null || echo "missing: $h"; done | wc -l | tr -d ' ' # [HEAD=5 EXPECT==0 @650839f6]
for f in docs/tooling.md .planning/REQUIREMENTS.md CourseName.kt orchestrate-gsd .planning/STATE.md; do grep -q -F -- "$f" "$S" 2>/dev/null || echo "missing: $f"; done | wc -l | tr -d ' ' # [HEAD=5 EXPECT==0 @650839f6]
L=$(git log --format= --name-only --grep=261216-nek "$B..HEAD") || L='READ OF THE LOG FAILED'; printf '%s\n' "$L" | sed '/^$/d' | sort -u | grep -v -x -E 'docs/event-model/create-course\.md|\.planning/PROJECT\.md|\.planning/todos/(pending|completed)/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules\.md|\.planning/quick/261216-ne[d-l]-[^/]+/261216-ne[d-l]-(PLAN|SUMMARY)\.md|\.planning/quick-batches/261216-nec/.*|\.planning/\.quick-batch-task-list\.tmp' | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: commit docs/tooling.md, an ADR or a record under a 261216-nek subject]
mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain # [EXPECT BUILD SUCCESSFUL on the final commit]
mise x -- scripts/lint.sh # [EXPECT exit 0 on the final commit; a local fallback is reported in the SUMMARY with its notice]</automated>
  </verify>
  <done>
The todo is in `.planning/todos/completed/` with its original text and an Outcome note naming 261216-nek, ADR-0037 and
ADR-0039; the SUMMARY has the five sections, its inventory names every place that copies or cites an ADR-0037 or ADR-0039
rule (the tooling page, the requirement GH-06, the `CourseName.kt` KDoc and the orchestrate-gsd line at least), its review
answers three questions for each artifact, and its notes carry the STATE.md line and the proposed Key Decisions todo;
only planned files changed under 261216-nek subjects; the Gradle gates ended `BUILD SUCCESSFUL` and the full
`scripts/lint.sh` exited 0 on the final commit.
  </done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| owner ADR to the reduced copy | Reducing a copy can change what a decision record or a page says the decision is |
| executor worktree to sibling items | Nine items of batch 261216-nec run in parallel worktrees; the tooling page and the skills belong to siblings |
| documentation to the public repository | The page, PROJECT.md, the todo and the SUMMARY become public on merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-nek-01 | Tampering | Key Decisions rows 125 and 150 | low | mitigate | The Decision cell of row 150 must equal the title of ADR-0037 with its ID, the Outcome cell must keep the date of the author's decision, the row count stays 43, and a line guard against 650839f6 fails on any change outside lines 125 and 150 |
| T-261216-nek-02 | Tampering | create-course page | low | mitigate | A guard diffs the page against 650839f6 with the edited paragraph removed, so a change to another paragraph, an example or a table fails; `EventModelPageArchitectureTest` still checks every example's test citation |
| T-261216-nek-03 | Repudiation | provenance of the removed text | low | mitigate | `## Copies removed` records each base text and its replacement, the Outcome note names the task and both owners, and git history keeps the removed text |
| T-261216-nek-04 | Elevation of privilege | files of sibling items and records | low | mitigate | The scope gate accepts only the planned files and the batch's PLAN, SUMMARY and batch files under 261216-nek subjects; copies in other artifacts are listed in the SUMMARY, not edited |
| T-261216-nek-05 | Information disclosure | public documentation | low | accept | The edits remove text and add an ADR ID; no secret, token value or private detail is written |
| T-261216-nek-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is planned; every tool runs from the existing `mise.lock` pins |
</threat_model>

<verification>
- Reduced: row 150 names the decision with `(ADR-0037)` and keeps its Outcome; no ruleset setting name, tier detail,
  apply command or approval count remains in `.planning/PROJECT.md`; the Command section of the create-course page lists
  no normalisation step and cites ADR-0039 next to the plain example.
- Kept: the line guard of PROJECT.md and the paragraph-excluding guard of the page both print 0.
- Closed: the todo is in `.planning/todos/completed/` with its original text and the Outcome note.
- Reported: the SUMMARY has the five sections, the inventory, the review of both artifacts and the notes.
- `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  ends `BUILD SUCCESSFUL`, and `mise x -- scripts/lint.sh` exits 0 on the final commit.
- Scope: only the planned files changed in this item's commits. No Kotlin or Gradle file changed, so Qodana does not run.
</verification>

<success_criteria>
- `.planning/PROJECT.md` records the `main` ruleset decision by name with a citation of ADR-0037, and no row restates a
  setting that ADR-0037 decides.
- The create-course page cites ADR-0039 for the normalisation and keeps the example of names that count as one.
- The todo is closed with an Outcome note in `.planning/todos/completed/`.
- The SUMMARY lists every place that copies or cites an ADR-0037 or ADR-0039 rule, answers the ADR-0029 review question
  for both artifacts and hands the remaining findings to the orchestrator.
- Every gate above passes on the final commit.
</success_criteria>

<output>
Create `.planning/quick/261216-nek-remove-the-copies-of-adr-0037-and-adr-0039-rules-todo-planni/261216-nek-SUMMARY.md`
with the sections `## Copies removed`, `## Places that copy or cite ADR-0037 and ADR-0039 rules`, `## ADR-0029 review`,
`## Notes for the orchestrator` and `## Verification`, and leave it uncommitted.
</output>
